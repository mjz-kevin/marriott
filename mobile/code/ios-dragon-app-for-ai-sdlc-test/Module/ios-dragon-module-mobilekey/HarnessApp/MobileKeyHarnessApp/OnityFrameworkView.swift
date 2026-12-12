//
//  OnityFrameworkView.swift
//  MarriottMobileKey
//
//  Created by James Kennedy on 12/10/25.
//

import SwiftUI
import OSLog
@preconcurrency import TRFramework
@testable import MarriottMobileKey
import Common
import UXL
import Apollo

private let onityViewLog = Logger(subsystem: "com.marriott.mobilekey.harness", category: "OnityView")

enum KeyError: Error {
    case notInitialized
    case authCodeBad
    case noLSN
    case loginFailed
    case noToken
    case syncFailed
}

enum KeyManagerState {
    case syncing
    case scanning
    case unlocking
    case unlocked
    case failed
    case idle
}

struct OnityFrameworkView: View {
    let deviceId = BaseFoundation.deviceIdentifier

    // Shared services
    @State private var apolloService: ApolloGQLService?
    @State private var credentialManager: UXLCredentialManager?

    // Plugin
    @State private var plugin: MobileKeyPluginOnity?
    @State private var pluginState: PluginState = .idle

    // State for each step
    @State private var framework: TRFramework?
    @State private var credentialCodable: CredentialCodable?
    @State private var registrationToken: String?
    @State private var lsn: String?
    @State private var registrationConfirmed: Bool = false
    @State private var mobileKeyRequested: Bool = false
    @State private var keyCount: Int?
    @State private var authorizedDevices: [TRDevice] = []
    @State private var errorMessage: String?
    @State private var isLoading = false

    @State private var managerState: KeyManagerState = .idle

    // Discovery state
    @State private var nearbyLocks: [LockInfo] = []
    @State private var scanningTask: Task<Void, Never>?

    // Configuration
    let propertyCode = "CAEFN" // "CHIAP" //"CAEFN"
    let confirmationNumber = "80031718" // 270TNUFIE0" // "80008584"
    let arrivalDate = "2025-12-12"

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
        guard lsn != nil, plugin != nil, keyCount ?? 0 > 0 else { return false }
        switch managerState {
        case .idle, .scanning:
            return true
        case .syncing, .unlocking, .unlocked, .failed:
            return false
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text("Onity Framework Test")
                    .font(.title)

                Divider()

                // Status Display
                VStack(alignment: .leading, spacing: 8) {
                    StatusRow(title: "Plugin State", value: pluginState.description,
                             color: pluginState == .idle ? .green : .blue)

                    StatusRow(title: "Manager State", value: managerStateDescription,
                             color: managerStateColor)

                    StatusRow(title: "Device ID", value: deviceId)
                    StatusRow(title: "Property Code", value: propertyCode)
                    StatusRow(title: "Confirmation", value: confirmationNumber)

                    if let credentialCodable {
                        StatusRow(title: "Customer ID", value: credentialCodable.alternateCustomerId)
                        StatusRow(title: "Logged In", value: "✓", color: .green)
                    }

                    if framework != nil {
                        StatusRow(title: "Framework", value: "Initialized ✓", color: .green)
                    }

                    if let token = registrationToken {
                        StatusRow(title: "Token", value: String(token.prefix(20)) + "...")
                    }

                    if let lsn {
                        StatusRow(title: "LSN", value: lsn, color: .green)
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

                // Combined Flow Button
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
                    .disabled(isLoading || registrationConfirmed)
                    .controlSize(.large)

                    Divider()

                    // Action Buttons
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
                    .disabled(isLoading || lsn == nil || registrationConfirmed)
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
                    .disabled(isLoading || lsn == nil)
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

                    Button("2. Get Registration Token") {
                        Task {
                            await getRegistrationToken()
                        }
                    }
                    .buttonStyle(.bordered)
                    .disabled(isLoading || credentialCodable == nil || registrationToken != nil)

                    Button("3. Set Authorization Code") {
                        Task {
                            await setAuthorizationCode()
                        }
                    }
                    .buttonStyle(.bordered)
                    .disabled(isLoading || framework == nil || registrationToken == nil || lsn != nil)

                    Button("4. Confirm Device Registration") {
                        Task {
                            await confirmDeviceRegistration()
                        }
                    }
                    .buttonStyle(.bordered)
                    .disabled(isLoading || lsn == nil || registrationConfirmed)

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
        .task {
            await initializeFramework()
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

    @MainActor
    func performLogin() async {
        isLoading = true
        errorMessage = nil

        do {
            // Initialize shared services once
            let config = ApolloGQLServiceConfiguration.tst1Environment
            let manager = UXLCredentialManager()
            let service = try ApolloGQLService(configuration: config, credentialManager: manager)

            let signInResult = try await service.guestSignIn(userName: "", password: "")

            if case .authenticatedUser(let credential) = signInResult {
                // Store the services and credentials for subsequent requests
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
            // Use the shared apolloService that has the auth credentials
            guard let apolloService = apolloService else {
                throw KeyError.loginFailed
            }

            let input = MobileKeyUXLGraph.HotelOpsDeviceRegistrationTokenInput(
                deviceId: deviceId,
                vendors: [.case(.onity)],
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

            // Query for key count after sync (framework.listAuthorizedDevices already called in plugin)
            if let framework = framework {
                try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<Void, Error>) in
                    Task { @MainActor in
                        framework.listAuthorizedDevices { devices, error in
                            if error == nil {
                                // Update state on the main actor to avoid sending non-Sendable values across actors
                                self.authorizedDevices = devices
                                self.keyCount = devices.count
                                onityViewLog.info("Sync completed. \(devices.count) keys available")
                                continuation.resume()
                            } else {
                                continuation.resume(throwing: KeyError.syncFailed)
                            }
                        }
                    }
                }
            }

            managerState = .idle
        } catch {
            managerState = .failed
            errorMessage = "Sync failed: \(error.localizedDescription)"
            onityViewLog.error("Sync failed: \(error.localizedDescription)")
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

    @MainActor
    func initializeFramework() async {
        // Only initialize if not already done
        guard framework == nil else {
            await updatePluginState()
            return
        }

        errorMessage = nil

        // Initialize plugin
        if plugin == nil {
            plugin = MobileKeyPluginOnity()
        }

        // Initialize framework
        let error = TRFramework.initWithPassword(OnityConfiguration.development.pinCode, options: [:])

        if let error {
            errorMessage = "Framework init failed: \(error.localizedDescription)"
        } else {
            framework = TRFramework.shared()

            // Initialize plugin
            if let plugin = plugin {
                do {
                    try await plugin.initialize()
                    await updatePluginState()
                } catch {
                    errorMessage = "Plugin init failed: \(error.localizedDescription)"
                }
            }

            // Check if we already have an LSN (device already registered)
            if let existingLSN = framework?.localDeviceSerialNumber() {
                lsn = existingLSN
                startScanningIfNeeded()
            }
        }
    }

    func updatePluginState() async {
        guard let plugin = plugin else { return }
        pluginState = await plugin.currentState()
    }

    @MainActor
    func runFullFlow() async {
        errorMessage = nil
        
        await initializeFramework()

        // Step 1: Login
        if credentialCodable == nil {
            await performLogin()
            if errorMessage != nil { return }
        }

        // Step 2: Get Registration Token (only if we don't have LSN)
        if registrationToken == nil && lsn == nil {
            await getRegistrationToken()
            if errorMessage != nil { return }
        }

        // Step 3: Set Authorization Code (only if we don't have LSN)
        if lsn == nil {
            await setAuthorizationCode()
            if errorMessage != nil { return }
        }

        // Step 4: Confirm Device Registration
        if !registrationConfirmed {
            await confirmDeviceRegistration()
        }
    }

    func setAuthorizationCode() async {
        guard let framework = framework, let token = registrationToken else {
            errorMessage = "Framework or token not available"
            return
        }

        await MainActor.run { isLoading = true }

        do {
            let result: String = try await withUnsafeThrowingContinuation { continuation in
                framework.setAuthorizationCode(token,
                                              syncUrl: OnityConfiguration.development.syncUrl,
                                              pinCode: OnityConfiguration.development.pinCode) { error in
                    if let error {
                        onityViewLog.error("Error: \(error.localizedDescription)")
                        continuation.resume(throwing: KeyError.authCodeBad)
                        return
                    }

                    guard let lsn = framework.localDeviceSerialNumber() else {
                        continuation.resume(throwing: KeyError.noLSN)
                        return
                    }

                    continuation.resume(returning: lsn)
                }
            }

            await MainActor.run {
                lsn = result
                errorMessage = nil
            }
        } catch {
            await MainActor.run {
                errorMessage = "Auth code failed: \(error.localizedDescription)"
            }
        }

        await MainActor.run { isLoading = false }
    }

    @MainActor
    func confirmDeviceRegistration() async {
        guard let apolloService = apolloService,
              let customerId = credentialCodable?.alternateCustomerId,
              lsn != nil else {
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

            let vendorType = GraphQLEnum<MobileKeyUXLGraph.HotelOpsDigitalKeyVendorType>.case(.onity)
            let vendorVersion = TRFramework.versionString()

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

            // Check if mutation was successful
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
              credentialCodable?.alternateCustomerId != nil,
              lsn != nil else {
            errorMessage = "Missing required data for mobile key request"
            return
        }

        isLoading = true
        errorMessage = nil

        do {
            let vendorType = GraphQLEnum<MobileKeyUXLGraph.HotelOpsDigitalKeyVendorType>.case(.onity)
            let vendorVersion = TRFramework.versionString()
            let vendorInput = MobileKeyUXLGraph.HotelOpsCreateDigitalKeyDigitalAccessVendorInput(
                name: vendorType,
                sdkVersion: vendorVersion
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
                onityViewLog.info("Mobile key created successfully: \(String(describing: createResult))")
                mobileKeyRequested = true
                errorMessage = nil
            } else {
                if let data = result.data, let errors = data.hotelOperations.guestServices.createDigitalKey.asHotelOpsCreateDigitalKeyErrors  {
                    errorMessage = "Errors from mobile key request"
                    onityViewLog.error("Errors: \(String(describing: errors))")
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
                framework = nil
                credentialCodable = nil
                registrationToken = nil
                lsn = nil
                registrationConfirmed = false
                mobileKeyRequested = false
                keyCount = nil
                authorizedDevices = []
                nearbyLocks = []
                errorMessage = nil
                plugin = nil
                pluginState = .idle
                managerState = .idle

                TRFramework.resetSharedFramework(true)
            }
        }
    }
}

struct StatusRow: View {
    let title: String
    let value: String
    var color: Color = .primary

    var body: some View {
        HStack {
            Text(title + ":")
            Spacer()
            Text(value)
                .foregroundColor(color)
        }
    }
}

#Preview {
    OnityFrameworkView()
}

extension MobileKeyUXLGraph.HotelOpsDeviceDetailInput {
    @MainActor static var systemDetails: Self {
        .init(
            type: "iOS",
            operatingSystem: .some(.case(.ios)),
            osVersion: .some(UIDevice.current.systemVersion)
        )
    }
}

extension MobileKeyUXLGraph.HotelOpsApplicationInput {
    static var appDetails: Self {
        .init(
            name: .some("Mobile Key China"),
            version: .some("1.0")
        )
    }
}

extension String {
    var parsedDate: Date {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.date(from: self) ?? Date()
    }
}
