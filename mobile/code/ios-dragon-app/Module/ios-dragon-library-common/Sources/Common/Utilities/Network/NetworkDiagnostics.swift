//
//  NetworkDiagnostics.swift
//  Common
//

import CoreTelephony
import Foundation
import Synchronization
import UIKit

/// Embrace-oriented network diagnostics built on top of `NetworkPath`.
public enum NetworkDiagnostics {
    /// Same key written by `LaunchTasks.SetupPropertyDB` after the first successful DB copy.
    static let propertyDBKey = "PropertyDBKey"

    /// `PropertyDBKey == nil` at process start ≈ first install. Captured once before SetupPropertyDB can write it.
    private static let isFirstLaunchAtProcessStart = Mutex<Bool?>(nil)

    /// Call once at app launch, before `SetupPropertyDB` may persist `PropertyDBKey`.
    public static func captureLaunchState() {
        isFirstLaunchAtProcessStart.withLock { value in
            guard value == nil else { return }
            value = UserDefaults.standard.string(forKey: propertyDBKey) == nil
        }
    }

    /// Starts path monitoring and cellular-restriction tracking for failure logs.
    public static func prepare() {
        captureLaunchState()
        NetworkPath.prepare()
        _ = CellularDataRestrictionMonitor.shared
    }

    /// Captures the current network path plus related device / consent context for Embrace logs.
    public static func diagnosticAttributes(
        consentAcceptedKey: String = "ConsentAcceptedKey"
    ) async -> [AnyHashable: Any] {
        prepare()
        var attributes = NetworkPath.logAttributes(from: NetworkPath.currentSnapshot())

        attributes["cellular_data_restricted_state"] = CellularDataRestrictionMonitor.shared.currentStateDescription()
        attributes["consent_accepted"] = UserDefaults.standard.bool(forKey: consentAcceptedKey)
        attributes["is_first_launch"] = isFirstLaunchAtProcessStart.withLock { $0 } ?? false

        let applicationState = await MainActor.run { UIApplication.shared.applicationState }
        attributes["application_state"] = applicationStateDescription(applicationState)

        return attributes
    }

    // MARK: - Cellular Data Restriction (China WLAN / Cellular permission)

    /// CoreTelephony only resolves `restrictedState` after `cellularDataRestrictionDidUpdateNotifier` is set.
    private final class CellularDataRestrictionMonitor: @unchecked Sendable {
        static let shared = CellularDataRestrictionMonitor()

        private let cellularData = CTCellularData()
        private let lock = NSLock()
        private var latestState: CTCellularDataRestrictedState = .restrictedStateUnknown

        private init() {
            cellularData.cellularDataRestrictionDidUpdateNotifier = { [weak self] state in
                guard let self else { return }
                self.lock.withLock {
                    self.latestState = state
                }
            }
            lock.withLock {
                latestState = cellularData.restrictedState
            }
        }

        func currentStateDescription() -> String {
            let state = lock.withLock { latestState }
            switch state {
            case .restricted: return "restricted"
            case .notRestricted: return "notRestricted"
            case .restrictedStateUnknown: return "unknown"
            @unknown default: return "unknown"
            }
        }
    }

    // MARK: - Misc

    private static func applicationStateDescription(_ state: UIApplication.State) -> String {
        switch state {
        case .active: return "active"
        case .inactive: return "inactive"
        case .background: return "background"
        @unknown default: return "unknown"
        }
    }
}
