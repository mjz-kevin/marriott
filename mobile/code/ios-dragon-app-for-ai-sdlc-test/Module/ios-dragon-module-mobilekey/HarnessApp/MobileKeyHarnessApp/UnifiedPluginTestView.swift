import CommonUI
import MarriottMobileKey
import SwiftUI

struct UnifiedPluginTestView: View {
    @Environment(MainEnvironment.self) private var mainEnvironment
    @State private var viewModel: MobileKeyVendorViewModel?
    @State private var selectedTestProperty: TestProperty?

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: .space.large) {
                    pluginSelectionSection

                    if let viewModel {
                        testPropertySection()
                        statusSection(viewModel)
                        configurationSection(viewModel)
                        actionsSection(viewModel)
                        capabilitiesSection(viewModel)
                        keysSection(viewModel)
                        discoveredLocksSection(viewModel)
                        unlockResultSection(viewModel)
                    }
                }
                .padding(.space.large)
            }
            .navigationTitle("Plugin Test")
            .toolbar {
                ToolbarItem(placement: .primaryAction) {
                    if viewModel != nil {
                        NavigationLink(destination: {
                            PluginFlowTestView(
                                plugin: mainEnvironment.plugin(for: mainEnvironment.selectedPluginType),
                                pluginType: mainEnvironment.selectedPluginType,
                                mobileKeyService: mainEnvironment.mobileKeyService
                            )
                        }) {
                            Label("Step-by-Step Test", systemImage: "list.number")
                        }
                    }
                }
            }
            .task {
                await updateViewModel()
            }
        }
    }

    // MARK: - Plugin Selection
    @ViewBuilder
    private var pluginSelectionSection: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Select Plugin")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            PluginPicker(selectedPlugin: Bindable(mainEnvironment).selectedPluginType)
                .onChange(of: mainEnvironment.selectedPluginType) { _, _ in
                    Task {
                        await updateViewModel()
                    }
                }
        }
    }

    // MARK: - Status Section
    @ViewBuilder
    private func statusSection(_ viewModel: MobileKeyVendorViewModel) -> some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Status")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            VStack(alignment: .leading, spacing: .space.medium) {
                Text(viewModel.statusMessage)
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.default)
                    .padding(.space.medium)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(.theme.background.card)
                    .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
                

                StatusIndicator(isActive: viewModel.isInitialized, label: "Initialized")
                StatusIndicator(isActive: viewModel.isRegistered, label: "Registered")
            }
        }
    }

    // MARK: - Configuration Section
    @ViewBuilder
    private func configurationSection(_ viewModel: MobileKeyVendorViewModel) -> some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Configuration")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            VStack(alignment: .leading, spacing: .space.medium) {
                // Device ID (Onity only)
                if viewModel.showsDeviceId, let deviceId = viewModel.deviceIdentifier {
                    VStack(alignment: .leading, spacing: .space.small) {
                        Text("Device ID")
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.alternate)
                        Text(deviceId)
                            .textStyle(.bodyMedium)
                            .foregroundStyle(.theme.text.default)
                            .padding(.space.medium)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .background(.theme.background.card)
                            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
                    }
                }

                // Registration Credential
                VStack(alignment: .leading, spacing: .space.small) {
                    HStack {
                        Text(viewModel.credentialLabel)
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.alternate)

                        Spacer()

                        // Fetch Token Button
                        if !viewModel.isRegistered {
                            Button(action: {
                                Task {
                                    if let property = selectedTestProperty {
                                        await viewModel.fetchRegistrationToken(propertyCode: property.propertyCode)
                                    }
                                }
                            }) {
                                HStack(spacing: .space.small) {
                                    if viewModel.isFetchingToken {
                                        ProgressView()
                                            .controlSize(.small)
                                    } else {
                                        Image(systemName: "arrow.down.circle")
                                    }
                                    Text("Fetch Token")
                                }
                                .textStyle(.bodySmall)
                            }
                            .buttonStyle(.bordered)
                            .disabled(!viewModel.isInitialized || selectedTestProperty == nil || viewModel.isFetchingToken)
                        }
                    }

                    TextField(viewModel.credentialPlaceholder, text: Bindable(viewModel).registrationCredential)
                        .textFieldStyle(.roundedBorder)
                        .disabled(viewModel.isRegistered)
                }
            }
        }
    }

    // MARK: - Actions Section
    @ViewBuilder
    private func actionsSection(_ viewModel: MobileKeyVendorViewModel) -> some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Actions")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            VStack(spacing: .space.small) {
                Button(action: {
                    Task { await viewModel.initialize() }
                }) {
                    Label("Initialize", systemImage: "power")
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(.borderedProminent)
                .disabled(viewModel.isInitialized)

                Button(action: {
                    Task { await viewModel.registerDevice() }
                }) {
                    Label("Register Device", systemImage: "checkmark.shield")
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(.borderedProminent)
                .disabled(!viewModel.isInitialized || viewModel.isRegistered)

                // Unregister (Ving only)
                if viewModel.supportsUnregister {
                    Button(action: {
                        Task { await viewModel.unregisterDevice() }
                    }) {
                        Label("Unregister Device", systemImage: "xmark.shield")
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.bordered)
                    .disabled(!viewModel.isRegistered)
                }

                Button(action: {
                    Task { await viewModel.syncKeys() }
                }) {
                    Label("Sync Keys", systemImage: "arrow.triangle.2.circlepath")
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(.borderedProminent)
                .disabled(!viewModel.isRegistered)

                if viewModel.isScanning {
                    Button(action: {
                        viewModel.stopScanning()
                    }) {
                        Label("Stop Scanning", systemImage: "stop.circle")
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.bordered)
                    .tint(.red)
                } else {
                    Button(action: {
                        Task { await viewModel.startScanning() }
                    }) {
                        Label("Start Scanning", systemImage: "antenna.radiowaves.left.and.right")
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.borderedProminent)
                    .disabled(!viewModel.isRegistered)
                }
            }
        }
    }

    // MARK: - Capabilities Section
    @ViewBuilder
    private func capabilitiesSection(_ viewModel: MobileKeyVendorViewModel) -> some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Capabilities")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            VStack(alignment: .leading, spacing: .space.small) {
                if let capabilities = viewModel.capabilities {
                    CapabilityRow(name: "Proximity Unlock", supported: capabilities.supportsProximityUnlock)
                    CapabilityRow(name: "Seamless Unlock", supported: capabilities.supportsSeamlessUnlock)
                    CapabilityRow(name: "BLE Beacons", supported: capabilities.supportsBLEBeacons)
                    CapabilityRow(name: "Network Required", supported: capabilities.requiresNetworkForUnlock)
                } else {
                    Text("Loading capabilities...")
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)
                }
            }
            .padding(.space.medium)
            .background(.theme.background.card)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        }
    }

    // MARK: - Keys Section
    @ViewBuilder
    private func keysSection(_ viewModel: MobileKeyVendorViewModel) -> some View {
        if !viewModel.keys.isEmpty {
            VStack(alignment: .leading, spacing: .space.medium) {
                Text("Keys (\(viewModel.keys.count))")
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)

                VStack(spacing: .space.medium) {
                    ForEach(viewModel.keys) { key in
                        KeyRowView(key: key) {
                            Task {
                                await viewModel.unlock(confirmationNumber: key.confirmationNumber)
                            }
                        }
                    }
                }
            }
        }
    }

    // MARK: - Discovered Locks Section
    @ViewBuilder
    private func discoveredLocksSection(_ viewModel: MobileKeyVendorViewModel) -> some View {
        if !viewModel.discoveredLocks.isEmpty {
            VStack(alignment: .leading, spacing: .space.medium) {
                HStack {
                    Text("Discovered Locks (\(viewModel.discoveredLocks.count))")
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)

                    if viewModel.isScanning {
                        Spacer()
                        ProgressView()
                            .controlSize(.small)
                    }
                }

                VStack(spacing: .space.medium) {
                    ForEach(viewModel.discoveredLocks) { lock in
                        LockRowView(lock: lock)
                    }
                }
            }
        }
    }

    // MARK: - Unlock Result Section
    @ViewBuilder
    private func unlockResultSection(_ viewModel: MobileKeyVendorViewModel) -> some View {
        if let result = viewModel.unlockResult {
            VStack(alignment: .leading, spacing: .space.medium) {
                Text("Last Unlock Result")
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)

                VStack(alignment: .leading, spacing: .space.medium) {
                    HStack(spacing: .space.medium) {
                        Image(systemName: result.success ? "lock.open.fill" : "lock.fill")
                            .foregroundColor(result.success ? Color.green : Color.red)
                            .font(.title2)

                        VStack(alignment: .leading, spacing: .space.small) {
                            Text(result.success ? "Success" : "Failed")
                                .textStyle(.subtitleMedium)
                                .foregroundStyle(result.success ? .theme.text.success : .theme.text.error)

                            Text("Lock ID: \(result.lockId)")
                                .textStyle(.bodySmall)
                                .foregroundStyle(.theme.text.alternate)

                            Text("Time: \(result.timestamp.formatted())")
                                .textStyle(.bodySmall)
                                .foregroundStyle(.theme.text.alternate)
                        }
                    }
                }
                .padding(.space.large)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(.theme.background.card)
                .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
            }
        }
    }

    // MARK: - Test Property Section
    @ViewBuilder
    private func testPropertySection() -> some View {
        TestPropertyPicker(selectedProperty: $selectedTestProperty) { property in
            // Update the local selected property
            selectedTestProperty = property

            // Auto-select matching plugin if needed
            if property.vendor != mainEnvironment.selectedPluginType {
                mainEnvironment.selectedPluginType = property.vendor
            }
        }
    }

    // MARK: - Helper Methods
    private func updateViewModel() async {
        viewModel = mainEnvironment.viewModel(for: mainEnvironment.selectedPluginType)
    }
}

// MARK: - Capability Row Component
struct CapabilityRow: View {
    let name: String
    let supported: Bool

    var body: some View {
        HStack {
            Text(name)
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.default)

            Spacer()

            Image(systemName: supported ? "checkmark.circle.fill" : "xmark.circle.fill")
                .foregroundStyle(supported ? .theme.icon.actionSuccess : .theme.icon.alternate)
        }
    }
}

#Preview {
    UnifiedPluginTestView()
        .environment(MainEnvironment())
}
