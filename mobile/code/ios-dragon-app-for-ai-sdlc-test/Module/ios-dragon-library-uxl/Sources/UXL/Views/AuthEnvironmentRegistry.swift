//
//  AuthEnvironmentRegistry.swift
//  UXL
//
//  Created by Claude on 1/7/25.
//

import OSLog
import os.lock

final class AuthEnvironmentRegistry: @unchecked Sendable {
    static let shared = AuthEnvironmentRegistry()

    private let lock = OSAllocatedUnfairLock()
    private var installedEnvironment: ObjectIdentifier? = nil
    private var installedCaller: StaticString? = nil

    private init() {}

    @discardableResult
    func install(environment: AuthEnvironment, caller: StaticString = #fileID) -> AuthEnvironmentError? {
        lock.withLock {
            let environmentId = ObjectIdentifier(environment)
            
            // If it's the same environment instance, allow it (view refresh case)
            if let existingId = installedEnvironment, existingId == environmentId {
                return nil
            }
            
            // If there's a different environment already installed, that's an error
            if installedEnvironment != nil, let firstCaller = installedCaller {
                return .alreadyInstalled(firstCaller: firstCaller, secondCaller: caller)
            }
            
            // First installation
            installedEnvironment = environmentId
            installedCaller = caller
            return nil
        }
    }

    #if DEBUG
    func reset() { 
        lock.withLock { 
            installedEnvironment = nil
            installedCaller = nil 
        } 
    }
    #endif
}