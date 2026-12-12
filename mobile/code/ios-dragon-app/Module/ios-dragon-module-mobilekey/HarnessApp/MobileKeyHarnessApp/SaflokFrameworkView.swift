//
//  SaflokFrameworkView.swift
//  MobileKeyHarnessApp
//
//  Created by Bain Kennedy on 2025-12-24.
//

import SwiftUI
import OSLog
@preconcurrency import LegicMobileSdk
@testable import MarriottMobileKey
import Common
import UXL
import Apollo

private let saflokViewLog = Logger(subsystem: "com.marriott.mobilekey.harness", category: "SaflokView")

struct SaflokFrameworkView: View {
    let deviceId = BaseFoundation.deviceIdentifier

    // Shared services
    @State private var apolloService: ApolloGQLService?
    @State private var credentialManager: UXLCredentialManager?

    // Plugin
    @State private var plugin: MobileKeyPluginSaflok?
    @State private var pluginState: PluginState = .idle

    // State for each step
    @State private var sdkManager: LegicMobileSdkManager?
    @State private var credentialCodable: CredentialCodable?
    @State private var registrationToken: String?
    @State private var isRegistered: Bool = false
    @State private var registrationConfirmed: Bool = false
    @State private var mobileKeyRequested: Bool = false
    @State private var keyCount: Int?
    @State private var deployedKeys: [MobileKey] = []
    @State private var errorMessage: String?
    @State private var isLoading = false

    @State private var managerState: KeyManagerState = .idle

    // Discovery state
    @State private var nearbyLocks: [LockInfo] = []
    @State private var scanningTask: Task<Void, Never>?

    // Configuration
    let propertyCode = "SAMPLE" // Update with actual Saflok property
    let confirmationNumber = "12345678" // Update with actual confirmation number
    let arrivalDate = "2025-12-24"

    // Saflok specific configuration
    @State private var techPassword: String = ""
    @State private var legicBaseUrl: String = SaflokConfiguration.developmentUrl

    // MARK: - Computed Properties

    var managerStateDescription: String {
        switch managerState {
        case .idle: return "Idle"
        case .syncing: return "Syncing"
        case .scanning: return "Scanning"
        case .unlocking: return "Unlocking"
        case .unlocked: return "Unlocked"
        case .failed: return "Failed"
        }
    }

    var managerStateColor: Color {
        switch managerState {
        case .idle: return .green
        case .syncing, .scanning: return .blue
        case .unlocking: return .orange
        case .unlocked: return .green
        case .failed: return .red
        }
    }

    var shouldBeScanning: Bool {
        guard isRegistered, plugin != nil, keyCount ?? 0 > 0 else { return false }
        switch managerState {
        case .idle, .scanning:
            return true
        case .syncing, .unlocking, .unlocked, .failed:
            return false
        }
    }

    var sdkVersion: String {
        sdkManager?.getVersion() ?? "Unknown"
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text("Saflok Framework Test")
                    .font(.title)

                Divider()

                // Status Display
                VStack(alignment: .leading, spacing: 8) {
                    StatusRow(title: "Plugin State", value: pluginState.description,
                             color: pluginState == .idle ? .green : .blue)

                    StatusRow(title: "Manager State", value: managerStateDescription,
                             color: managerStateColor)

                    StatusRow(title: "Device ID", value: String(deviceId.prefix(20)) + "...")
                    StatusRow(title: "Property Code", value: propertyCode)
                    StatusRow(title: "Confirmation", value: confirmationNumber)

                    if let credentialCodable {
                        StatusRow(title: "Customer ID", value: credentialCodable.alternateCustomerId)
                        StatusRow(title: "Logged In", value: "✓", color: .green)
                    }

                    if sdkManager != nil {
                        StatusRow(title: "SDK Version", value: sdkVersion, color: .green)
                    }

                    if let token = registrationToken {
                        StatusRow(title: "Token", value: String(token.prefix(20)) + "...")
                    }

                    if isRegistered {
                        StatusRow(title: "Registered", value: "✓", color: .green)
                    }

                    if registrationConfirmed {
                        StatusRow(title: "Registration", value: "Confirmed ✓", color: .green)
                    }

                    if mobileKeyRequested {
                        StatusRow(title: "Mobile Key", value: "Requested ✓", color: .green)
                    }

                    if let keyCount {
                        StatusRow(title: "Keys Available", value: "\(keyCount)", color: keyCount > 0 ? .green : .orange)
                    }

                    if !nearbyLocks.isEmpty {
                        StatusRow(title: "Nearby Locks", value: "\(nearbyLocks.count) found", color: .blue)

                        if let nearest = nearbyLocks.first {
                            StatusRow(title: "Nearest Lock", value: "\(nearest.name) (RSSI: \(nearest.rssi))", color: .green)
                        }
                    }

                    if let error = errorMessage {
                        StatusRow(title: "Error", value: error, color: .red)
                    }
                }
                .padding()
                .background(Color.gray.opacity(0.1))
                .cornerRadius(8)

                Divider()

                // Configuration Section
                VStack(alignment: .leading, spacing: 8) {
                    Text("Saflok Configuration")
                        .font(.headline)

                    TextField("Tech Password", text: $techPassword)
                        .textFieldStyle(.roundedBorder)

                    TextField("Legic Base URL", text: $legicBaseUrl)
                        .textFieldStyle(.roundedBorder)
                        .autocapitalization(.none)
                }
                .padding()
                .background(Color.gray.opacity(0.1))
                .cornerRadius(8)

                Divider()

                // Action Buttons
                VStack(spacing: 12) {
                    Button(action: {
                        Task {
                            await runFullFlow()
                        }
                    }) {
                        Label("Run Full Registration Flow", systemImage: "play.circle.fill")
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.borderedProminent)
                    .disabled(isLoading || registrationConfirmed || techPassword.isEmpty)
                    .controlSize(.large)

                    Divider()

                    Text("Quick Actions:")
                        .font(.caption)
                        .foregroundColor(.secondary)

                    Button(action: {
                        Task {
                            await confirmDeviceRegistration()
                        }
                    }) {
                        Label("1. Confirm Device Registration", systemImage: "checkmark.circle")
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.bordered)
                    .disabled(isLoading || !isRegistered || registrationConfirmed)
                    .controlSize(.regular)

                    Button(action: {
                        Task {
                            await requestMobileKey()
                        }
                    }) {
                        Label("Request Mobile Key", systemImage: "key.fill")
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.bordered)
                    .disabled(isLoading || !registrationConfirmed || mobileKeyRequested)
                    .controlSize(.regular)

                    Button(action: {
                        Task {
                            await syncKeys()
                        }
                    }) {
                        Label("Sync Keys", systemImage: "arrow.triangle.2.circlepath")
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.bordered)
                    .disabled(isLoading || !isRegistered)
                    .controlSize(.regular)

                    Button(action: {
                        Task {
                            guard let plugin = plugin else { return }
                            managerState = .unlocking
                            do {
                                let result = try await plugin.unlock(confirmationNumber: confirmationNumber)
                                if result.success {
                                    managerState = .unlocked
                                    errorMessage = nil
                                } else {
                                    managerState = .failed
                                    errorMessage = "Unlock failed: \(result.error?.localizedDescription ?? "Unknown error")"
                                }
                            } catch {
                                managerState = .failed
                                errorMessage = "Unlock failed: \(error.localizedDescription)"
                            }
                        }
                    }) {
                        Label("Unlock Nearest Door", systemImage: "lock.open.fill")
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.bordered)
                    .disabled(nearbyLocks.isEmpty || managerState == .unlocking)
                    .controlSize(.regular)

                    Divider()

                    // Individual Step Buttons
                    Text("Individual Steps:")
                        .font(.caption)
                        .foregroundColor(.secondary)

                    Button("1. Login") {
                        Task {
                            await performLogin()
                        }
                    }
                    .buttonStyle(.bordered)
                    .disabled(isLoading || credentialCodable != nil)

                    Button("2. Initialize SDK") {
                        Task {
                            await initializeFramework()
                        }
                    }
                    .buttonStyle(.bordered)
                    .disabled(isLoading || techPassword.isEmpty || sdkManager != nil)

                    Button("3. Get Registration Token") {
                        Task {
                            await getRegistrationToken()
                        }
                    }
                    .buttonStyle(.bordered)
                    .disabled(isLoading || credentialCodable == nil || registrationToken != nil)

                    Button("4. Register Device") {
                        Task {
                            await registerDevice()
                        }
                    }
                    .buttonStyle(.bordered)
                    .disabled(isLoading || sdkManager == nil || registrationToken == nil || isRegistered)

                    Button("5. Confirm Device Registration") {
                        Task {
                            await confirmDeviceRegistration()
                        }
                    }
                    .buttonStyle(.bordered)
                    .disabled(isLoading || !isRegistered || registrationConfirmed)

                    Divider()

                    Button("Reset All") {
                        resetAll()
                    }
                    .buttonStyle(.bordered)
                    .tint(.red)
                }

                if isLoading {
                    ProgressView()
                        .padding()
                }
            }
            .padding()
        }
        .onAppear {
            startScanningIfNeeded()
        }
        .onDisappear {
            stopScanning()
        }
        .onChange(of: shouldBeScanning) { _, newValue in
            if newValue {
                startScanningIfNeeded()
            } else {
                stopScanning()
            }
        }
    }

    // MARK: - Actions

    @MainActor
    func performLogin() async {
        isLoading = true
        errorMessage = nil

        do {
            let config = ApolloGQLServiceConfiguration.tst1Environment
            let manager = UXLCredentialManager()
            let service = try ApolloGQLService(configuration: config, credentialManager: manager)

            let signInResult = try await service.guestSignIn(userName: "", password: "")

            if case .authenticatedUser(let credential) = signInResult {
                self.credentialManager = manager
                self.apolloService = service
                self.credentialCodable = credential
            } else {
                throw KeyError.loginFailed
            }
        } catch {
            errorMessage = "Login failed: \(error.localizedDescription)"
        }

        isLoading = false
    }

    @MainActor
    func getRegistrationToken() async {
        isLoading = true
        errorMessage = nil

        do {
            guard let apolloService = apolloService else {
                throw KeyError.loginFailed
            }

            let input = MobileKeyUXLGraph.HotelOpsDeviceRegistrationTokenInput(
                deviceId: deviceId,
                vendors: [.case(.kaba)],
                propertyCode: propertyCode,
                source: .case(.mobile)
            )

            let query = MobileKeyUXLGraph.IOSChinaMobileKeyDeviceRegistrationTokenQuery(input: input)
            let result = try await apolloService.fetch(query: query)

            guard let token = result.data?.hotelOperations.guestServices.deviceRegistrationToken.asHotelOpsDeviceRegistrationToken?.vendorRegistrationTokens?.first?.token else {
                throw KeyError.noToken
            }

            registrationToken = token
        } catch {
            errorMessage = "Token fetch failed: \(error.localizedDescription)"
        }

        isLoading = false
    }

    @MainActor
    func initializeFramework() async {
        guard sdkManager == nil else {
            await updatePluginState()
            return
        }

        isLoading = true
        errorMessage = nil

        // Initialize plugin with configuration
        if plugin == nil {
            let config = SaflokConfiguration.builder()
                .techPassword(techPassword)
                .backendUrl(legicBaseUrl)
                .build()

            plugin = MobileKeyPluginSaflok(configuration: config, deviceUUID: deviceId)
        }

        do {
            // Initialize plugin
            try await plugin?.initialize()

            // Get SDK manager reference for version info
            sdkManager = try LegicMobileSdkManagerFactory.getInstance()

            // Check registration status
            isRegistered = await plugin?.isDeviceRegistered() ?? false

            await updatePluginState()

            if isRegistered {
                startScanningIfNeeded()
            }
        } catch {
            errorMessage = "SDK init failed: \(error.localizedDescription)"
        }

        isLoading = false
    }

    @MainActor
    func registerDevice() async {
        guard let plugin = plugin, let token = registrationToken else {
            errorMessage = "Plugin or token not available"
            return
        }

        isLoading = true
        errorMessage = nil

        do {
            try await plugin.registerDevice(token: token)
            isRegistered = true
            await updatePluginState()
        } catch {
            errorMessage = "Registration failed: \(error.localizedDescription)"
        }

        isLoading = false
    }

    @MainActor
    func syncKeys() async {
        guard let plugin = plugin else {
            errorMessage = "Plugin not initialized"
            return
        }

        isLoading = true
        managerState = .syncing
        errorMessage = nil

        do {
            try await plugin.syncKeys()

            // Get keys after sync
            let keys = try await plugin.getKeys()
            deployedKeys = keys
            keyCount = keys.count

            saflokViewLog.info("Sync completed. \(keys.count) keys available")

            managerState = .idle
        } catch {
            managerState = .failed
            errorMessage = "Sync failed: \(error.localizedDescription)"
            saflokViewLog.error("Sync failed: \(error.localizedDescription)")
        }

        isLoading = false
    }

    @MainActor
    func startScanningIfNeeded() {
        guard shouldBeScanning, scanningTask == nil, let plugin = plugin else { return }

        managerState = .scanning

        scanningTask = Task {
            do {
                let stream = try await plugin.scanForLocks()

                for await lock in stream {
                    await MainActor.run {
                        // Keep only nearest lock (highest RSSI)
                        if nearbyLocks.isEmpty || lock.rssi > nearbyLocks[0].rssi {
                            nearbyLocks = [lock]
                        }
                    }
                }

                await MainActor.run {
                    if managerState == .scanning {
                        managerState = .idle
                    }
                }
            } catch {
                await MainActor.run {
                    errorMessage = "Scanning failed: \(error.localizedDescription)"
                    managerState = .failed
                }
            }
        }
    }

    @MainActor
    func stopScanning() {
        scanningTask?.cancel()
        scanningTask = nil
        nearbyLocks = []
        if managerState == .scanning {
            managerState = .idle
        }
    }

    func updatePluginState() async {
        guard let plugin = plugin else { return }
        pluginState = await plugin.currentState()
    }

    @MainActor
    func runFullFlow() async {
        errorMessage = nil

        // Step 1: Login
        if credentialCodable == nil {
            await performLogin()
            if errorMessage != nil { return }
        }

        // Step 2: Initialize SDK
        if sdkManager == nil {
            await initializeFramework()
            if errorMessage != nil { return }
        }

        // Step 3: Get Registration Token (only if not registered)
        if registrationToken == nil && !isRegistered {
            await getRegistrationToken()
            if errorMessage != nil { return }
        }

        // Step 4: Register Device (only if not registered)
        if !isRegistered {
            await registerDevice()
            if errorMessage != nil { return }
        }

        // Step 5: Confirm Device Registration
        if !registrationConfirmed {
            await confirmDeviceRegistration()
        }
    }

    @MainActor
    func confirmDeviceRegistration() async {
        guard let apolloService = apolloService,
              let customerId = credentialCodable?.alternateCustomerId,
              isRegistered else {
            errorMessage = "Missing required data for confirmation"
            return
        }

        isLoading = true
        errorMessage = nil

        do {
            let activeStayInput = MobileKeyUXLGraph.HotelOpsActiveStayReservationInput(
                confirmationNumber: confirmationNumber,
                propertyCode: propertyCode,
                arrivalDate: .init(date: arrivalDate.parsedDate)
            )

            let vendorType = GraphQLEnum<MobileKeyUXLGraph.HotelOpsDigitalKeyVendorType>.case(.kaba)
            let vendorVersion = sdkVersion

            let vendorInput = MobileKeyUXLGraph.HotelOpsDigitalAccessVendorInput(
                name: vendorType,
                sdkVersion: .some(vendorVersion)
            )

            let deviceInput = MobileKeyUXLGraph.HotelOpsDeviceInput(
                id: deviceId,
                detail: .some(.systemDetails),
                app: .some(.appDetails)
            )

            let profileInput = MobileKeyUXLGraph.HotelOpsProfileInput(id: customerId)

            let registrationStatus = "Success"
            let registrationInput = MobileKeyUXLGraph.HotelOpsConfirmRegistrationStatusInput(
                isDeviceRegistered: true,
                type: .some(.case(.is)),
                status: .init(status: registrationStatus)
            )

            let confirmDeviceInput = MobileKeyUXLGraph.HotelOpsConfirmDeviceRegistrationInput(
                reservation: activeStayInput,
                vendor: vendorInput,
                device: deviceInput,
                customer: profileInput,
                registration: registrationInput,
                source: .case(.mobile)
            )

            let mutation = MobileKeyUXLGraph.IOSChinaMobileKeyConfirmDeviceRegistrationMutation(input: confirmDeviceInput)
            let result = try await apolloService.perform(mutation: mutation)

            if let data = result.data, let _ = data.hotelOperations.guestServices.confirmDeviceRegistration.asHotelOpsConfirmDeviceRegistration {
                registrationConfirmed = true
            } else {
                errorMessage = "Registration confirmation returned no data"
            }
        } catch {
            errorMessage = "Registration confirmation failed: \(error.localizedDescription)"
        }

        isLoading = false
    }

    @MainActor
    func requestMobileKey() async {
        guard let apolloService = apolloService,
              isRegistered else {
            errorMessage = "Missing required data for mobile key request"
            return
        }

        isLoading = true
        errorMessage = nil

        do {
            let vendorType = GraphQLEnum<MobileKeyUXLGraph.HotelOpsDigitalKeyVendorType>.case(.kaba)
            let vendorInput = MobileKeyUXLGraph.HotelOpsCreateDigitalKeyDigitalAccessVendorInput(
                name: vendorType,
                sdkVersion: sdkVersion
            )

            let deviceInput = MobileKeyUXLGraph.HotelOpsCreateDigitalKeyDeviceInput(
                id: deviceId,
                detail: .init(
                    type: "iOS",
                    operatingSystem: .case(.ios),
                    osVersion: UIDevice.current.systemVersion
                ),
                app: .init(
                    name: "Mobile Key China",
                    version: "1.0"
                )
            )

            let reservationInput = MobileKeyUXLGraph.HotelOpsActiveStayReservationInput(
                confirmationNumber: confirmationNumber,
                propertyCode: propertyCode,
                arrivalDate: .init(date: arrivalDate.parsedDate)
            )

            let customerInput = MobileKeyUXLGraph.HotelOpsCreateDigitalKeyProfileInput(
                rewardsLevel: "MRD"
            )

            let mutation = MobileKeyUXLGraph.IOSChinaMobileKeyCreateMutation(
                input: .init(
                    reservation: reservationInput,
                    customer: customerInput,
                    vendor: vendorInput,
                    device: deviceInput,
                    isTermsAndConditionsAccepted: true,
                    source: .case(.mobile)
                )
            )

            let result = try await apolloService.perform(mutation: mutation)

            if let data = result.data, let createResult = data.hotelOperations.guestServices.createDigitalKey.asResponseStatus {
                saflokViewLog.info("Mobile key created successfully: \(String(describing: createResult))")
                mobileKeyRequested = true
                errorMessage = nil
            } else {
                if let data = result.data, let errors = data.hotelOperations.guestServices.createDigitalKey.asHotelOpsCreateDigitalKeyErrors {
                    errorMessage = "Errors from mobile key request"
                    saflokViewLog.error("Errors: \(String(describing: errors))")
                } else {
                    errorMessage = "No data returned from mobile key request"
                }
            }
        } catch {
            errorMessage = "Could not request mobile key: \(error.localizedDescription)"
        }

        isLoading = false
    }

    func resetAll() {
        Task {
            if let plugin = plugin {
                await plugin.shutdown()
            }

            await MainActor.run {
                stopScanning()

                apolloService = nil
                credentialManager = nil
                sdkManager = nil
                credentialCodable = nil
                registrationToken = nil
                isRegistered = false
                registrationConfirmed = false
                mobileKeyRequested = false
                keyCount = nil
                deployedKeys = []
                nearbyLocks = []
                errorMessage = nil
                plugin = nil
                pluginState = .idle
                managerState = .idle
            }
        }
    }
}

#Preview {
    SaflokFrameworkView()
}
