//
//  NetworkAvailabilityGate.swift
//  Common
//

import Foundation

/// Reusable on-demand network validation driven by `shouldValidate`.
///
/// Typical usage:
/// ```swift
/// @State private var networkGate = NetworkAvailabilityGate()
///
/// networkGate.requestValidation()
/// guard await networkGate.validate() else {
///     // handle `networkGate.validationState == .unavailable`
///     return
/// }
/// ```
@MainActor
@Observable
public final class NetworkAvailabilityGate {
    public enum ValidationState: Equatable {
        case idle
        case checking
        case available
        case unavailable
    }

    /// Set to `true` via `requestValidation()`; cleared when `validate()` runs.
    public private(set) var shouldValidate = false

    public private(set) var validationState: ValidationState = .idle
    public private(set) var lastSnapshot: NetworkPath.Snapshot?

    public var isNetworkUnavailable: Bool {
        validationState == .unavailable
    }

    public var isNetworkAvailable: Bool {
        validationState == .available
    }

    public init() {}

    /// Marks that the next `validate()` / `performValidationIfRequested()` should run.
    public func requestValidation() {
        shouldValidate = true
    }

    /// Runs validation when `shouldValidate` is `true`. Returns `nil` when not requested.
    @discardableResult
    public func performValidationIfRequested() async -> Bool? {
        guard shouldValidate else { return nil }
        return await validate()
    }

    /// Runs a network availability check and updates `validationState`.
    @discardableResult
    public func validate(
        maxWaitForInitialPath: Duration = .seconds(1)
    ) async -> Bool {
        shouldValidate = false
        validationState = .checking

        let outcome = await NetworkPath.validateAvailability(
            maxWaitForInitialPath: maxWaitForInitialPath
        )
        switch outcome {
        case .available(let snapshot):
            lastSnapshot = snapshot
            validationState = .available
            return true
        case .unavailable(let snapshot):
            lastSnapshot = snapshot
            validationState = .unavailable
            return false
        }
    }

    public func reset() {
        shouldValidate = false
        validationState = .idle
        lastSnapshot = nil
    }
}
