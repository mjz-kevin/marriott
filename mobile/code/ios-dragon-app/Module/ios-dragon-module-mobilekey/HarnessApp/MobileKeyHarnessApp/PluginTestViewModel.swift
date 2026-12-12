import Foundation
import MarriottMobileKey
import Observation

@MainActor
@Observable
class PluginTestViewModel {
    // MARK: - Properties
    let plugin: MobileKeyPlugin
    let pluginType: PluginType
    let mobileKeyService: MobileKeyService?

    var statusMessage: String = "Not initialized"
    var isInitialized: Bool = false
    var isRegistered: Bool = false
    var keys: [MobileKey] = []
    var discoveredLocks: [LockInfo] = []
    var isScanning: Bool = false
    var unlockResult: UnlockResult?
    var deviceIdentifier: String?
    var registrationCredential: String = ""
    var capabilities: PluginCapabilities?
    var selectedTestProperty: TestProperty?
    var isFetchingToken: Bool = false

    private var scanTask: Task<Void, Never>?

    // MARK: - Initialization
    init(plugin: MobileKeyPlugin, pluginType: PluginType, mobileKeyService: MobileKeyService? = nil) {
        self.plugin = plugin
        self.pluginType = pluginType
        self.mobileKeyService = mobileKeyService

        // Load capabilities asynchronously
        Task { @MainActor in
            self.capabilities = await plugin.capabilities()
        }
    }

    // MARK: - Plugin Operations
    func initialize() async {
        statusMessage = "Initializing \(pluginType.rawValue)..."

        do {
            try await plugin.initialize()
            isInitialized = await plugin.isInitialized()

            // For Onity, get device identifier
            if pluginType == .onity {
                deviceIdentifier = await plugin.deviceIdentifier
            }

            statusMessage = "\(pluginType.rawValue) initialized ✓"
        } catch {
            statusMessage = "Initialization failed: \(error.localizedDescription)"
        }
    }

    func registerDevice() async {
        guard !registrationCredential.isEmpty else {
            statusMessage = "Please enter \(credentialLabel)"
            return
        }

        statusMessage = "Registering device..."

        do {
            try await plugin.registerDevice(token: registrationCredential)
            isRegistered = await plugin.isDeviceRegistered()
            statusMessage = "Device registered ✓"
        } catch {
            statusMessage = "Registration failed: \(error.localizedDescription)"
        }
    }

    func unregisterDevice() async {
        statusMessage = "Unregistering device..."

        do {
            try await plugin.unregisterDevice()
            isRegistered = await plugin.isDeviceRegistered()
            statusMessage = "Device unregistered ✓"
        } catch {
            statusMessage = "Unregister failed: \(error.localizedDescription)"
        }
    }

    func fetchRegistrationToken() async {
        guard let property = selectedTestProperty else {
            statusMessage = "Please select a test property first"
            return
        }

        guard property.vendor == pluginType else {
            statusMessage = "Selected property (\(property.vendorName)) doesn't match plugin (\(pluginType.rawValue))"
            return
        }

        isFetchingToken = true
        statusMessage = "Fetching registration token..."

        do {
            guard let service = mobileKeyService else {
                throw MobileKeyError.initializationFailed(reason: "Mobile key service not available")
            }

            guard let deviceId = await plugin.deviceIdentifier else {
                throw MobileKeyError.initializationFailed(reason: "Device identifier not available. Initialize plugin first.")
            }

            let vendorId = await plugin.vendorId

            // Use the service to fetch registration token
            let result = try await service.fetchRegistrationToken(
                deviceId: deviceId,
                vendorId: vendorId,
                propertyCode: property.propertyCode
            )

            registrationCredential = result.token
            statusMessage = "Token fetched for \(pluginType.rawValue) ✓"
        } catch {
            statusMessage = "Token fetch failed: \(error.localizedDescription)"
        }

        isFetchingToken = false
    }

    func syncKeys() async {
        statusMessage = "Syncing keys..."

        do {
            try await plugin.syncKeys()
            keys = try await plugin.getKeys()
            statusMessage = "Synced \(keys.count) keys ✓"
        } catch {
            statusMessage = "Sync failed: \(error.localizedDescription)"
        }
    }

    func startScanning() async {
        scanTask?.cancel()
        discoveredLocks.removeAll()
        isScanning = true
        statusMessage = "Scanning for locks..."

        scanTask = Task {
            do {
                let lockStream = try await plugin.scanForLocks()
                for await lock in lockStream {
                    guard !Task.isCancelled else { break }
                    discoveredLocks.append(lock)
                    statusMessage = "Found \(discoveredLocks.count) locks"
                }
                isScanning = false
                statusMessage = "Scan complete. Found \(discoveredLocks.count) locks"
            } catch {
                isScanning = false
                statusMessage = "Scan failed: \(error.localizedDescription)"
            }
        }
    }

    func stopScanning() {
        scanTask?.cancel()
        isScanning = false
        statusMessage = "Scan stopped"
    }

    func unlock(confirmationNumber: String) async {
        // CRITICAL: Onity requires stopping scan before unlock
        if pluginType == .onity && isScanning {
            stopScanning()
            // Give it a moment to fully stop
            try? await Task.sleep(for: .milliseconds(100))
        }

        statusMessage = "Unlocking..."

        do {
            let result = try await plugin.unlock(confirmationNumber: confirmationNumber)
            unlockResult = result
            statusMessage = result.success ? "Unlock successful ✓" : "Unlock failed ✗"
        } catch {
            statusMessage = "Unlock error: \(error.localizedDescription)"
            unlockResult = UnlockResult(
                success: false,
                lockId: "",
                timestamp: Date(),
                error: .unlockFailed(reason: error.localizedDescription)
            )
        }
    }

    // MARK: - Helpers
    var credentialLabel: String {
        switch pluginType {
        case .onity:
            return "Registration Token"
        case .ving:
            return "Invitation Code"
        case .saflok:
            return "Registration Code"
        case .mock:
            return "Token"
        }
    }

    var credentialPlaceholder: String {
        switch pluginType {
        case .onity:
            return "Enter registration token"
        case .ving:
            return "XXXX-XXXX-XXXX-XXXX"
        case .saflok:
            return "Enter registration code"
        case .mock:
            return "test-token-12345"
        }
    }

    var supportsUnregister: Bool {
        pluginType == .ving
    }

    var showsDeviceId: Bool {
        pluginType == .onity
    }
}
