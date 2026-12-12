//
//  PluginFlowTestViewModel.swift
//  MobileKeyHarnessApp
//
//  View model for step-by-step plugin testing
//

import Foundation
import MarriottMobileKey
import Observation

@MainActor
@Observable
class PluginFlowTestViewModel {
    // MARK: - Properties

    let plugin: MobileKeyPlugin
    let pluginType: PluginType
    let mobileKeyService: MobileKeyService?

    // Step tracking
    private(set) var stepStatuses: [MobileKeyFlowStep: StepStatus] = [:]
    private(set) var stepResults: [MobileKeyFlowStep: StepResult] = [:]

    // Current state
    var selectedStep: MobileKeyFlowStep?
    var showingInputSheet = false

    // Step data storage
    var registrationToken: String?
    var deviceId: String?
    var isDeviceRegistered: Bool = false

    // MARK: - Initialization

    init(plugin: MobileKeyPlugin, pluginType: PluginType, mobileKeyService: MobileKeyService?) {
        self.plugin = plugin
        self.pluginType = pluginType
        self.mobileKeyService = mobileKeyService

        // Initialize all steps as not started
        for step in MobileKeyFlowStep.allCases {
            stepStatuses[step] = .notStarted
        }
    }

    // MARK: - Step Execution

    /// Check if a step can be executed (prerequisites met)
    func canExecute(step: MobileKeyFlowStep) -> Bool {
        switch step {
        case .initialize:
            return true // Always can initialize
        case .checkRegistration:
            return stepStatuses[.initialize] == .success(message: nil) ||
                   (stepStatuses[.initialize].map { if case .success = $0 { return true }; return false } ?? false)
        case .fetchToken:
            guard case .success = stepStatuses[.checkRegistration] else { return false }
            return !isDeviceRegistered // Only if not registered
        case .registerDevice:
            return registrationToken != nil
        case .confirmRegistration:
            guard case .success = stepStatuses[.registerDevice] else { return false }
            return true
        case .syncKeys:
            guard case .success = stepStatuses[.confirmRegistration] else { return false }
            return true
        case .unlockDoor:
            guard case .success = stepStatuses[.syncKeys] else { return false }
            return true
        }
    }

    /// Execute a step (for steps that don't require input)
    func executeStep(_ step: MobileKeyFlowStep) async {
        stepStatuses[step] = .inProgress

        switch step {
        case .initialize:
            await executeInitialize()
        case .checkRegistration:
            await executeCheckRegistration()
        case .registerDevice:
            await executeRegisterDevice()
        default:
            // These require input, should go through sheet
            break
        }
    }

    /// Show input sheet for steps that need it
    func showInput(for step: MobileKeyFlowStep) {
        selectedStep = step
        showingInputSheet = true
    }

    // MARK: - Individual Step Implementations

    private func executeInitialize() async {
        do {
            try await plugin.initialize()
            let initialized = await plugin.isInitialized()

            if initialized {
                // Get device ID if available
                deviceId = await plugin.deviceIdentifier

                stepStatuses[.initialize] = .success(
                    message: deviceId != nil ? "Device ID: \(deviceId!)" : nil
                )
                stepResults[.initialize] = StepResult(
                    step: .initialize,
                    status: .success(message: "Initialized"),
                    data: ["deviceId": deviceId as Any]
                )
            } else {
                stepStatuses[.initialize] = .failed(error: "Plugin not initialized")
            }
        } catch {
            stepStatuses[.initialize] = .failed(error: error.localizedDescription)
            stepResults[.initialize] = StepResult(
                step: .initialize,
                status: .failed(error: error.localizedDescription)
            )
        }
    }

    private func executeCheckRegistration() async {
        isDeviceRegistered = await plugin.isDeviceRegistered()

        stepStatuses[.checkRegistration] = .success(
            message: isDeviceRegistered ? "Already Registered" : "Not Registered"
        )
        stepResults[.checkRegistration] = StepResult(
            step: .checkRegistration,
            status: .success(message: isDeviceRegistered ? "Registered" : "Not Registered"),
            data: ["isRegistered": isDeviceRegistered]
        )
    }

    private func executeRegisterDevice() async {
        guard let token = registrationToken else {
            stepStatuses[.registerDevice] = .failed(error: "No token available")
            return
        }

        do {
            try await plugin.registerDevice(token: token)
            isDeviceRegistered = await plugin.isDeviceRegistered()

            if isDeviceRegistered {
                stepStatuses[.registerDevice] = .success(message: "Device registered")
                stepResults[.registerDevice] = StepResult(
                    step: .registerDevice,
                    status: .success(message: "Registered"),
                    data: ["token": token]
                )
            } else {
                stepStatuses[.registerDevice] = .failed(error: "Registration did not complete")
            }
        } catch {
            stepStatuses[.registerDevice] = .failed(error: error.localizedDescription)
            stepResults[.registerDevice] = StepResult(
                step: .registerDevice,
                status: .failed(error: error.localizedDescription)
            )
        }
    }

    // MARK: - Step Execution with Input (called from sheets)

    func executeFetchToken(propertyCode: String) async {
        stepStatuses[.fetchToken] = .inProgress

        do {
            guard let service = mobileKeyService else {
                throw MobileKeyError.initializationFailed(reason: "Mobile key service not available")
            }

            guard let deviceId = await plugin.deviceIdentifier else {
                throw MobileKeyError.initializationFailed(reason: "Device identifier not available. Initialize plugin first.")
            }

            let vendorId = await plugin.vendorId

            let result = try await service.fetchRegistrationToken(
                deviceId: deviceId,
                vendorId: vendorId,
                propertyCode: propertyCode
            )
            registrationToken = result.token

            stepStatuses[.fetchToken] = .success(message: "Token: \(result.token.prefix(20))...")
            stepResults[.fetchToken] = StepResult(
                step: .fetchToken,
                status: .success(message: "Token fetched"),
                data: ["token": result.token, "propertyCode": propertyCode]
            )
        } catch {
            stepStatuses[.fetchToken] = .failed(error: error.localizedDescription)
            stepResults[.fetchToken] = StepResult(
                step: .fetchToken,
                status: .failed(error: error.localizedDescription)
            )
        }
    }

    func executeConfirmRegistration(
        confirmationNumber: String,
        propertyCode: String,
        customerId: String
    ) async {
        guard let service = mobileKeyService else {
            stepStatuses[.confirmRegistration] = .failed(error: "No mobile key service available")
            return
        }

        guard let deviceId = deviceId else {
            stepStatuses[.confirmRegistration] = .failed(error: "No device ID available")
            return
        }

        stepStatuses[.confirmRegistration] = .inProgress

        do {
            let result = try await service.confirmDeviceRegistration(
                confirmationNumber: confirmationNumber,
                propertyCode: propertyCode,
                arrivalDate: Date(),
                deviceId: deviceId,
                vendorId: pluginType.rawValue,
                vendorSdkVersion: plugin.sdkVersion,
                customerId: customerId,
                isDeviceRegistered: true,
                registrationStatus: "Succeed")
            
            stepStatuses[.confirmRegistration] = .success(message: "Confirmed: \(result)")
            stepResults[.confirmRegistration] = StepResult(
                step: .confirmRegistration,
                status: .success(message: "Confirmed"),
                data: [
                    "confirmationNumber": confirmationNumber,
                    "propertyCode": propertyCode,
                    "result": result
                ]
            )
        } catch {
            stepStatuses[.confirmRegistration] = .failed(error: error.localizedDescription)
            stepResults[.confirmRegistration] = StepResult(
                step: .confirmRegistration,
                status: .failed(error: error.localizedDescription)
            )
        }
    }

    func executeSyncKeys(confirmationNumber: String) async {
        stepStatuses[.syncKeys] = .inProgress

        do {
            try await plugin.syncKeys()
            let keys = try await plugin.getKeys()

            let matchingKey = keys.first { $0.confirmationNumber == confirmationNumber }

            if let key = matchingKey {
                stepStatuses[.syncKeys] = .success(message: "Key synced: Room \(key.roomNumber ?? "?")")
                stepResults[.syncKeys] = StepResult(
                    step: .syncKeys,
                    status: .success(message: "Synced"),
                    data: [
                        "confirmationNumber": confirmationNumber,
                        "roomNumber": key.roomNumber as Any,
                        "keyCount": keys.count
                    ]
                )
            } else {
                stepStatuses[.syncKeys] = .failed(error: "No key found for confirmation: \(confirmationNumber)")
            }
        } catch {
            stepStatuses[.syncKeys] = .failed(error: error.localizedDescription)
            stepResults[.syncKeys] = StepResult(
                step: .syncKeys,
                status: .failed(error: error.localizedDescription)
            )
        }
    }

    func executeUnlock(confirmationNumber: String) async {
        stepStatuses[.unlockDoor] = .inProgress

        do {
            let result = try await plugin.unlock(confirmationNumber: confirmationNumber)

            if result.success {
                stepStatuses[.unlockDoor] = .success(
                    message: "Unlocked! Lock: \(result.lockId)"
                )
                stepResults[.unlockDoor] = StepResult(
                    step: .unlockDoor,
                    status: .success(message: "Unlocked"),
                    data: [
                        "confirmationNumber": confirmationNumber,
                        "lockId": result.lockId as Any,
                        "timestamp": result.timestamp
                    ]
                )
            } else {
                let errorMsg = result.error?.localizedDescription ?? "Unknown error"
                stepStatuses[.unlockDoor] = .failed(error: errorMsg)
            }
        } catch {
            stepStatuses[.unlockDoor] = .failed(error: error.localizedDescription)
            stepResults[.unlockDoor] = StepResult(
                step: .unlockDoor,
                status: .failed(error: error.localizedDescription)
            )
        }
    }

    // MARK: - Utilities

    func resetFlow() {
        for step in MobileKeyFlowStep.allCases {
            stepStatuses[step] = .notStarted
        }
        stepResults.removeAll()
        registrationToken = nil
        isDeviceRegistered = false
    }

    func status(for step: MobileKeyFlowStep) -> StepStatus {
        stepStatuses[step] ?? .notStarted
    }
}

