//
//  NetworkPath.swift
//  Common
//

import Foundation
import Network
import Synchronization

/// Low-level `NWPathMonitor` wrapper: current path snapshot and live updates.
///
/// Upper layers:
/// - `NetworkDiagnostics` — adds Embrace context (consent, first launch, cellular restriction, app state)
/// - `NetworkAvailabilityGate` — on-demand availability checks for business flows
public enum NetworkPath {
    /// Typed snapshot of the current `NWPathMonitor` path.
    public struct Snapshot: Sendable, Hashable {
        public enum Status: Sendable, Hashable {
            case satisfied
            case unsatisfied(UnsatisfiedReason?)
            case requiresConnection
            case unknown
        }

        public enum UnsatisfiedReason: Sendable, Hashable {
            case notAvailable
            case cellularDenied
            case wifiDenied
            case localNetworkDenied
            case unknown
        }

        public enum Interface: Sendable, Hashable, CaseIterable {
            case wifi
            case cellular
            case wiredEthernet
            case loopback
            case other
        }

        public let status: Status
        public let interfaces: [Interface]
        public let isExpensive: Bool
        public let isConstrained: Bool

        public var isSatisfied: Bool {
            if case .satisfied = status { return true }
            return false
        }

        public var usesWiFi: Bool { interfaces.contains(.wifi) }
        public var usesCellular: Bool { interfaces.contains(.cellular) }
    }

    /// Result of an on-demand network availability check.
    public enum AvailabilityOutcome: Sendable, Equatable {
        case available(Snapshot)
        case unavailable(Snapshot?)
    }

    /// Starts path monitoring early so snapshots are ready for subscribers and diagnostics.
    public static func prepare() {
        _ = PathMonitor.shared
    }

    /// Returns the latest path snapshot, or `nil` before the first path update.
    public static func currentSnapshot() -> Snapshot? {
        prepare()
        return PathMonitor.shared.currentSnapshot()
    }

    /// `true` when the current path status is `.satisfied`.
    public static var isSatisfied: Bool {
        currentSnapshot()?.isSatisfied ?? false
    }

    /// Emits a snapshot on subscribe (when already available) and on every subsequent path change.
    public static func pathUpdates() -> AsyncStream<Snapshot> {
        prepare()
        return PathMonitor.shared.pathUpdates()
    }

    /// Waits briefly for the first path snapshot when needed, then reports availability.
    public static func validateAvailability(
        maxWaitForInitialPath: Duration = .seconds(1),
        pollInterval: Duration = .milliseconds(50)
    ) async -> AvailabilityOutcome {
        prepare()

        if let snapshot = currentSnapshot() {
            return snapshot.isSatisfied ? .available(snapshot) : .unavailable(snapshot)
        }

        let deadline = ContinuousClock.now + maxWaitForInitialPath
        while ContinuousClock.now < deadline {
            try? await Task.sleep(for: pollInterval)
            if let snapshot = currentSnapshot() {
                return snapshot.isSatisfied ? .available(snapshot) : .unavailable(snapshot)
            }
        }

        if let snapshot = currentSnapshot() {
            return snapshot.isSatisfied ? .available(snapshot) : .unavailable(snapshot)
        }
        return .unavailable(nil)
    }

    /// Path-derived attributes for structured logging (e.g. Embrace).
    public static func logAttributes(from snapshot: Snapshot?) -> [AnyHashable: Any] {
        guard let snapshot else {
            return [
                "network_status": "unknown",
                "network_status_reason": "path_not_ready"
            ]
        }

        var attributes: [AnyHashable: Any] = [
            "network_status": pathStatusDescription(snapshot.status),
            "network_interfaces": snapshot.interfaces.map(\.rawLogValue).joined(separator: ","),
            "network_is_expensive": snapshot.isExpensive,
            "network_is_constrained": snapshot.isConstrained
        ]

        if case .unsatisfied(let reason) = snapshot.status, let reason {
            attributes["network_unsatisfied_reason"] = unsatisfiedReasonDescription(reason)
        }

        return attributes
    }

    // MARK: - Mapping

    fileprivate static func snapshot(from path: NWPath) -> Snapshot {
        Snapshot(
            status: pathStatus(from: path.status, unsatisfiedReason: path.unsatisfiedReason),
            interfaces: interfaceTypes(from: path),
            isExpensive: path.isExpensive,
            isConstrained: path.isConstrained
        )
    }

    private static func pathStatus(
        from status: NWPath.Status,
        unsatisfiedReason: NWPath.UnsatisfiedReason
    ) -> Snapshot.Status {
        switch status {
        case .satisfied:
            return .satisfied
        case .unsatisfied:
            return .unsatisfied(mapUnsatisfiedReason(unsatisfiedReason))
        case .requiresConnection:
            return .requiresConnection
        @unknown default:
            return .unknown
        }
    }

    private static func mapUnsatisfiedReason(
        _ reason: NWPath.UnsatisfiedReason
    ) -> Snapshot.UnsatisfiedReason {
        switch reason {
        case .notAvailable: return .notAvailable
        case .cellularDenied: return .cellularDenied
        case .wifiDenied: return .wifiDenied
        case .localNetworkDenied: return .localNetworkDenied
        @unknown default: return .unknown
        }
    }

    private static func interfaceTypes(from path: NWPath) -> [Snapshot.Interface] {
        Snapshot.Interface.allCases.filter { interface in
            switch interface {
            case .wifi: path.usesInterfaceType(.wifi)
            case .cellular: path.usesInterfaceType(.cellular)
            case .wiredEthernet: path.usesInterfaceType(.wiredEthernet)
            case .loopback: path.usesInterfaceType(.loopback)
            case .other: path.usesInterfaceType(.other)
            }
        }
    }

    private static func pathStatusDescription(_ status: Snapshot.Status) -> String {
        switch status {
        case .satisfied: return "satisfied"
        case .unsatisfied: return "unsatisfied"
        case .requiresConnection: return "requiresConnection"
        case .unknown: return "unknown"
        }
    }

    private static func unsatisfiedReasonDescription(_ reason: Snapshot.UnsatisfiedReason) -> String {
        switch reason {
        case .notAvailable: return "notAvailable"
        case .cellularDenied: return "cellularDenied"
        case .wifiDenied: return "wifiDenied"
        case .localNetworkDenied: return "localNetworkDenied"
        case .unknown: return "unknown"
        }
    }

    // MARK: - Shared Path Monitor

    private final class PathMonitor: @unchecked Sendable {
        static let shared = PathMonitor()

        private let monitor = NWPathMonitor()
        private let lock = NSLock()
        private var latestPath: NWPath?
        private var continuations: [UUID: AsyncStream<Snapshot>.Continuation] = [:]

        private init() {
            monitor.pathUpdateHandler = { [weak self] path in
                self?.handlePathUpdate(path)
            }
            monitor.start(queue: DispatchQueue(label: "cn.com.marriott.china.ios.common.network-path"))
        }

        func currentSnapshot() -> Snapshot? {
            lock.withLock {
                latestPath.map { NetworkPath.snapshot(from: $0) }
            }
        }

        func pathUpdates() -> AsyncStream<Snapshot> {
            AsyncStream { continuation in
                let id = UUID()
                lock.withLock {
                    if let path = latestPath {
                        continuation.yield(NetworkPath.snapshot(from: path))
                    }
                    continuations[id] = continuation
                }
                continuation.onTermination = { [weak self] _ in
                    self?.lock.withLock {
                        self?.continuations.removeValue(forKey: id)
                    }
                }
            }
        }

        private func handlePathUpdate(_ path: NWPath) {
            let snapshot = NetworkPath.snapshot(from: path)
            let subscribers = lock.withLock {
                latestPath = path
                return Array(continuations.values)
            }
            for continuation in subscribers {
                continuation.yield(snapshot)
            }
        }
    }
}

private extension NetworkPath.Snapshot.Interface {
    var rawLogValue: String {
        switch self {
        case .wifi: "wifi"
        case .cellular: "cellular"
        case .wiredEthernet: "wiredEthernet"
        case .loopback: "loopback"
        case .other: "other"
        }
    }
}
