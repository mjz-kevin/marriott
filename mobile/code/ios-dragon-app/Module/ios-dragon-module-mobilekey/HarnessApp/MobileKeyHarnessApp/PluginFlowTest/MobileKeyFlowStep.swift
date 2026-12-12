//
//  MobileKeyFlowStep.swift
//  MobileKeyHarnessApp
//
//  Step-by-step flow for testing mobile key integration
//

import Foundation

/// Represents each step in the mobile key flow
enum MobileKeyFlowStep: String, CaseIterable, Identifiable {
    case initialize = "Initialize Plugin"
    case checkRegistration = "Check Registration Status"
    case fetchToken = "Fetch Registration Token"
    case registerDevice = "Register Device with Vendor SDK"
    case confirmRegistration = "Confirm Registration with Backend"
    case syncKeys = "Sync/Download Keys"
    case unlockDoor = "Unlock Door"

    var id: String { rawValue }

    var description: String {
        switch self {
        case .initialize:
            return "Initialize the vendor SDK and verify it's ready"
        case .checkRegistration:
            return "Check if this device is already registered with the vendor"
        case .fetchToken:
            return "Get registration token from backend (DTT/UXL)"
        case .registerDevice:
            return "Register device with vendor SDK using token"
        case .confirmRegistration:
            return "Confirm successful registration with backend"
        case .syncKeys:
            return "Download keys from vendor cloud"
        case .unlockDoor:
            return "Use BLE to unlock door with downloaded key"
        }
    }

    var requiresInput: Bool {
        switch self {
        case .initialize, .checkRegistration, .registerDevice:
            return false
        case .fetchToken, .confirmRegistration, .syncKeys, .unlockDoor:
            return true
        }
    }

    var systemImage: String {
        switch self {
        case .initialize:
            return "power"
        case .checkRegistration:
            return "checkmark.circle"
        case .fetchToken:
            return "cloud.fill"
        case .registerDevice:
            return "lock.shield"
        case .confirmRegistration:
            return "checkmark.seal"
        case .syncKeys:
            return "arrow.down.circle"
        case .unlockDoor:
            return "lock.open"
        }
    }
}

/// Status of each step execution
enum StepStatus: Equatable {
    case notStarted
    case inProgress
    case success(message: String?)
    case failed(error: String)

    var systemImage: String {
        switch self {
        case .notStarted:
            return "circle"
        case .inProgress:
            return "arrow.clockwise"
        case .success:
            return "checkmark.circle.fill"
        case .failed:
            return "xmark.circle.fill"
        }
    }

    var color: String {
        switch self {
        case .notStarted:
            return "gray"
        case .inProgress:
            return "blue"
        case .success:
            return "green"
        case .failed:
            return "red"
        }
    }
}

/// Result data from each step
struct StepResult {
    let step: MobileKeyFlowStep
    let status: StepStatus
    let timestamp: Date
    let data: [String: Any]?

    init(step: MobileKeyFlowStep, status: StepStatus, data: [String: Any]? = nil) {
        self.step = step
        self.status = status
        self.timestamp = Date()
        self.data = data
    }
}
