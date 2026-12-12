//
//  MockTrackingProvider.swift
//  CommonTests
//

import Foundation
@testable import Common

final class MockTrackingProvider: TrackingProvider, @unchecked Sendable {
    private let lock = NSLock()

    private(set) var trackedEvents: [(event: String, attributes: TrackingAttributes)] = []
    private(set) var enteredPages: [(pageName: String, attributes: TrackingAttributes)] = []
    private(set) var exitedPages: [(pageName: String, attributes: TrackingAttributes)] = []
    private(set) var configuredGlobalAttributes: [TrackingAttributes] = []
    private(set) var clearedGlobalAttributeKeys: [[AnyHashable]] = []
    private(set) var profileSignIns: [(altCustomerId: String, attributes: TrackingAttributes)] = []
    private(set) var profileSignOffCount = 0
    private(set) var locations: [(latitude: Double, longitude: Double)] = []

    func track(_ event: String, pageName: String, attributes: TrackingAttributes, file: String, function: String, line: UInt) {
        lock.withLock {
            trackedEvents.append((event, attributes))
        }
    }

    func enterPage(_ pageName: String, attributes: TrackingAttributes, file: String, function: String, line: UInt) {
        lock.withLock {
            enteredPages.append((pageName, attributes))
        }
    }

    func exitPage(_ pageName: String, attributes: TrackingAttributes, file: String, function: String, line: UInt) {
        lock.withLock {
            exitedPages.append((pageName, attributes))
        }
    }

    func configGlobalAttributes(_ attributes: TrackingAttributes) {
        lock.withLock {
            configuredGlobalAttributes.append(attributes)
        }
    }

    func clearGlobalAttributes(_ keys: [AnyHashable]) {
        lock.withLock {
            clearedGlobalAttributeKeys.append(keys)
        }
    }

    func profileSignIn(_ altCustomerId: String, attributes: TrackingAttributes, file: String, function: String, line: UInt) {
        lock.withLock {
            profileSignIns.append((altCustomerId, attributes))
        }
    }

    func profileSignOff(file: String, function: String, line: UInt) {
        lock.withLock {
            profileSignOffCount += 1
        }
    }

    func setLatitude(_ latitude: Double, longitude: Double) {
        lock.withLock {
            locations.append((latitude, longitude))
        }
    }
}

private extension NSLock {
    func withLock<T>(_ body: () -> T) -> T {
        lock()
        defer { unlock() }
        return body()
    }
}
