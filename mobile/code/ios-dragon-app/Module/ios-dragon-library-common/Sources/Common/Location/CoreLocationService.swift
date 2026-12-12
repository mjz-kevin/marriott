//
//  CoreLocationService.swift
//  MarriottShop
//
//  Created by Bain Kennedy on 8/5/25.
//

import Foundation
import CoreLocation
import Synchronization

enum CoreLocationError: Error {
    case locationServicesDisabled
}

/// Actor-based location provider using CLLocationManager for Swift 6 thread safety
@Observable
public final class CoreLocationService: LocationService, @unchecked Sendable {
    nonisolated(unsafe) static let runloop: RunLoop = {
        var result: RunLoop? = nil
        let semaphore = DispatchSemaphore(value: 0)
        let t = Thread {
            let keepAlivePort = Port()
            RunLoop.current.add(keepAlivePort, forMode: .default)
            result = RunLoop.current
            semaphore.signal()
            RunLoop.current.run()
        }
        t.qualityOfService = .userInitiated
        t.name = "com.marriott.china.ios.CoreLocationService"
        
        t.start()
        semaphore.wait(timeout: .now() + 3)
        if result == nil {
            Log.error("Failed to init CoreLocationService runloop", attributes: [
                "thread": Thread.current.name
            ])
        }
        return result ?? RunLoop.main
    }()
    
    public static let `default` = CoreLocationService()
    
    // MARK: - Properties
    private let locationManager: CLLocationManager
    private let locationManagerDelegate: LocationManagerDelegate
    private let timeoutInterval: TimeInterval
    
    public var authorizationStatus: CLAuthorizationStatus {
        _$observationRegistrar.access(self, keyPath: \.authorizationStatus)
        return locationManager.authorizationStatus
    }
    
    public var location: CLLocation? {
        _$observationRegistrar.access(self, keyPath: \.location)
        return locationManager.location
    }
    
    /// Initialize with custom timeout interval
    /// - Parameter timeoutInterval: Maximum time to wait for location (default: 10 seconds)
    public init(timeoutInterval: TimeInterval = 3.0) {
        self.timeoutInterval = timeoutInterval
        
        func initialize() -> (CLLocationManager, LocationManagerDelegate) {
            let manager = CLLocationManager()
            let delegate = LocationManagerDelegate()
            manager.delegate = delegate
            manager.desiredAccuracy = kCLLocationAccuracyHundredMeters
            return (manager, delegate)
        }
        
        if Thread.current.isMainThread {
            (self.locationManager, self.locationManagerDelegate) = initialize()
        } else {
            var manager: CLLocationManager!
            var delegate: LocationManagerDelegate!
            let semaphore = DispatchSemaphore(value: 0)
            CoreLocationService.runloop.perform {
                (manager, delegate) = initialize()
                semaphore.signal()
            }
            semaphore.wait()
            if manager == nil {
                Log.error("Failed to init CLLocationManager", attributes: [
                    "thread": Thread.current.name
                ])
            }
            (self.locationManager, self.locationManagerDelegate) = (manager, delegate)
        }
    }
    
    @discardableResult
    public func requestLocationAccess() async throws -> CLAuthorizationStatus {
        let currentStatus = authorizationStatus
        defer {
            if currentStatus != locationManager.authorizationStatus {
                Task { @MainActor in
                    _$observationRegistrar.willSet(self, keyPath: \.authorizationStatus)
                    _$observationRegistrar.didSet(self, keyPath: \.authorizationStatus)
                }
            }
        }
        guard currentStatus == .notDetermined else { return currentStatus }
        let mutex = Mutex<LocationManagerDelegate.CancelObservation?>(nil)
        defer {
            if locationManager.authorizationStatus.isLocationAuthorized {
                Task { try await updateCurrentLocation() }
            }
        }
        return await withCheckedContinuation { continuation in
            let cancelObservation = locationManagerDelegate.observeChangeAuthorization { status in
                mutex.withLock { action in
                    defer { action = nil }
                    guard let action else { return }
                    
                    continuation.resume(returning: status)
                    action()
                }
            }
            mutex.withLock { action in action = cancelObservation }
            
            locationManager.requestWhenInUseAuthorization()
        }
    }
    
    public func updateCurrentLocation() async throws -> CLLocation {
        // First ensure we have permission
        try await requestLocationAccess()
        
        // Check if location services are enabled
        guard CLLocationManager.locationServicesEnabled() else {
            // Fall back to Shanghai Center if location services are disabled
            throw CoreLocationError.locationServicesDisabled
        }
        
        // Race between location and timeout
        let location = try await withThrowingTaskGroup(of: CLLocation.self) { group in
            group.addTask {
                try await self.requestLocation()
            }
            group.addTask {
                try await self.performTimeout()
            }
            
            defer { group.cancelAll() }
            return try await group.next() ?? { throw LocationError.timeout }()
        }
        
        Task { @MainActor in
            _$observationRegistrar.willSet(self, keyPath: \.location)
            _$observationRegistrar.didSet(self, keyPath: \.location)
        }
        
        return location
    }
    
    public func getCurrentLocation() async -> CLLocationCoordinate2D? {
        return locationManager.location?.coordinate
    }
    
    func requestLocation() async throws -> CLLocation {
        struct Handlers {
            let cancelObservation: LocationManagerDelegate.CancelObservation
            let continuation: CheckedContinuation<CLLocation, Error>
        }
        let mutex = Mutex<Handlers?>(nil)
        return try await withTaskCancellationHandler(
            operation: {
                try Task.checkCancellation()
                return try await withCheckedThrowingContinuation { continuation in
                    let cancelObservation = locationManagerDelegate.observeUpdateLocation { result in
                        mutex.withLock { handlers in
                            guard let cancelObservation = handlers?.cancelObservation else { return }
                            defer { handlers = nil }

                            continuation.resume(with: result)
                            cancelObservation()
                        }
                    }
                    
                    mutex.withLock { handlers in
                        guard !Task.isCancelled else {
                            continuation.resume(throwing: CancellationError())
                            cancelObservation()
                            return
                        }
                        handlers = Handlers(cancelObservation: cancelObservation, continuation: continuation)
                    }
                    
                    locationManager.requestLocation()
                }
            },
            onCancel: {
                mutex.withLock { handlers in
                    guard let cancelObservation = handlers?.cancelObservation, let continuation = handlers?.continuation else { return }
                    defer { handlers = nil }
                    
                    continuation.resume(throwing: CancellationError())
                    cancelObservation()
                }
            }
        )
    }
    
    func performTimeout() async throws -> CLLocation {
        try await Task.sleep(for: .seconds(timeoutInterval))
        throw LocationError.timeout
    }
}

final class LocationManagerDelegate: NSObject, CLLocationManagerDelegate, @unchecked Sendable {
    typealias DidUpdateLocation = @Sendable (Result<CLLocation, LocationError>) -> Void
    typealias DidChangeAuthorization = @Sendable (CLAuthorizationStatus) -> Void
    typealias CancelObservation = @Sendable () -> Void
    
    let queue = DispatchQueue(label: "com.marriott.china.ios.location-manager-delegate")
    
    private var didUpdateLocation: [UUID: DidUpdateLocation] = [:]
    private var didChangeAuthorization: [UUID: DidChangeAuthorization] = [:]
    
    override init() { }
    
    public func locationManager(_ manager: CLLocationManager, didUpdateLocations locations: [CLLocation]) {
        let result: Result<CLLocation, LocationError> = {
            if let location = locations.last {
                return .success(location)
            } else {
                return .failure(LocationError.locationUnavailable)
            }
        }()
        
        queue.async { [weak self] in
            self?.didUpdateLocation.values.forEach { perform in
                perform(result)
            }
        }
    }
    
    public func locationManager(_ manager: CLLocationManager, didFailWithError error: Error) {
        let result: Result<CLLocation, LocationError> = {
            if let clError = error as? CLError {
                switch clError.code {
                case .denied:
                    return .failure(LocationError.permissionDenied)
                case .locationUnknown, .network:
                    return .failure(.locationUnavailable)
                default:
                    return .failure(LocationError.locationUnavailable)
                }
            } else {
                return .failure(LocationError.locationUnavailable)
            }
        }()
        
        queue.async { [weak self] in
            self?.didUpdateLocation.values.forEach { perform in
                perform(result)
            }
        }
    }
    
    public func locationManager(_ manager: CLLocationManager, didChangeAuthorization status: CLAuthorizationStatus) {
        queue.async { [weak self] in
            self?.didChangeAuthorization.values.forEach { perform in
                perform(status)
            }
        }
    }
    
    func observeUpdateLocation(_ callback: @escaping DidUpdateLocation) -> CancelObservation {
        let uuid = UUID()
        queue.async { [weak self] in
            self?.didUpdateLocation[uuid] = callback
        }
        
        nonisolated(unsafe) weak var weakSelf = self
        return {
            weakSelf?.queue.async {
                weakSelf?.didUpdateLocation[uuid] = nil
            }
        }
    }
    
    func observeChangeAuthorization(_ callback: @escaping DidChangeAuthorization) -> CancelObservation {
        let uuid = UUID()
        queue.async { [weak self] in
            self?.didChangeAuthorization[uuid] = callback
        }
        nonisolated(unsafe) weak var weakSelf = self
        return {
            weakSelf?.queue.async {
                weakSelf?.didChangeAuthorization[uuid] = nil
            }
        }
    }
}
