//
//  PluginFlowTestView.swift
//  MobileKeyHarnessApp
//
//  Step-by-step flow testing view
//

import CommonUI
import MarriottMobileKey
import SwiftUI

struct PluginFlowTestView: View {
    @Environment(\.colorTheme) var colorTheme
    
    @State private var viewModel: PluginFlowTestViewModel

    init(plugin: MobileKeyPlugin, pluginType: PluginType, mobileKeyService: MobileKeyService?) {
        _viewModel = State(
            initialValue: PluginFlowTestViewModel(
                plugin: plugin,
                pluginType: pluginType,
                mobileKeyService: mobileKeyService
            )
        )
    }

    var body: some View {
        NavigationStack {
            List {
                ForEach(MobileKeyFlowStep.allCases) { step in
                    stepRow(step)
                }
            }
            .navigationTitle("Plugin Flow Test")
            .toolbar {
                ToolbarItem(placement: .primaryAction) {
                    Button("Reset") {
                        viewModel.resetFlow()
                    }
                }
            }
            .sheet(isPresented: $viewModel.showingInputSheet) {
                if let step = viewModel.selectedStep {
                    inputSheet(for: step)
                }
            }
        }
    }

    // MARK: - Step Row

    @ViewBuilder
    private func stepRow(_ step: MobileKeyFlowStep) -> some View {
        let status = viewModel.status(for: step)
        let canExecute = viewModel.canExecute(step: step)

        Button(action: {
            if step.requiresInput {
                viewModel.showInput(for: step)
            } else {
                Task {
                    await viewModel.executeStep(step)
                }
            }
        }) {
            HStack(spacing: .space.medium) {
                // Status icon
                Image(systemName: status.systemImage)
                    .foregroundStyle(colorForStatus(status))
                    .font(.title3)
                    .frame(width: 24)

                // Step info
                VStack(alignment: .leading, spacing: .space.small) {
                    Text(step.rawValue)
                        .textStyle(.bodyMedium)
                        .foregroundStyle(.theme.text.default)

                    Text(step.description)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)
                        .lineLimit(2)

                    if case .success(let message) = status, let msg = message {
                        Text(msg)
                            .textStyle(.labelSmall)
                            .foregroundStyle(.theme.text.success)
                            .padding(.top, .space.small)
                    }

                    if case .failed(let error) = status {
                        Text(error)
                            .textStyle(.labelSmall)
                            .foregroundStyle(.theme.text.error)
                            .padding(.top, .space.small)
                    }
                }

                Spacer()

                // Action indicator
                if case .inProgress = status {
                    ProgressView()
                } else if step.requiresInput {
                    Image(systemName: "chevron.right")
                        .foregroundStyle(.theme.icon.alternate)
                }
            }
            .padding(.vertical, .space.small)
        }
        .disabled(!canExecute)
        .opacity(canExecute ? 1.0 : 0.5)
    }

    // MARK: - Input Sheets

    @ViewBuilder
    private func inputSheet(for step: MobileKeyFlowStep) -> some View {
        switch step {
        case .fetchToken:
            FetchTokenSheet(viewModel: viewModel)
        case .confirmRegistration:
            ConfirmRegistrationSheet(viewModel: viewModel)
        case .syncKeys:
            SyncKeysSheet(viewModel: viewModel)
        case .unlockDoor:
            UnlockDoorSheet(viewModel: viewModel)
        default:
            EmptyView()
        }
    }

    // MARK: - Helpers

    private func colorForStatus(_ status: StepStatus) -> Color {
        switch status {
        case .notStarted:
            return  colorTheme.iconColor.iconAlt.colorValue
        case .inProgress:
            return colorTheme.iconColor.iconAction.colorValue
        case .success:
            return colorTheme.errorAttentionSuccessColor.iconActionSuccess.colorValue
        case .failed:
            return colorTheme.errorAttentionSuccessColor.errorText.colorValue
        }
    }
}

// MARK: - Input Sheets

struct FetchTokenSheet: View {
    @Bindable var viewModel: PluginFlowTestViewModel
    @State private var propertyCode: String = ""
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            Form {
                Section("Property Information") {
                    TextField("Property Code", text: $propertyCode)
                        .textInputAutocapitalization(.characters)
                        .autocorrectionDisabled()
                }

                Section("Test Properties") {
                    ForEach(TestProperty.all) { property in
                        VStack {
                            
                            
                            Button(action: {
                                self.propertyCode = property.propertyCode
                            }) {
                                HStack {
                                    VStack(alignment: .leading) {
                                        
                                        Text(property.propertyCode)
                                            .font(.caption)
                                            .foregroundStyle(.secondary)
                                    }
                                    Spacer()
                                    Text(property.vendorName)
                                        .font(.caption)
                                }
                            }
                        }
                    }
                    
                }
            }
            .navigationTitle("Fetch Token")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Fetch") {
                        Task {
                            await viewModel.executeFetchToken(propertyCode: propertyCode)
                            dismiss()
                        }
                    }
                    .disabled(propertyCode.isEmpty)
                }
            }
        }
    }
}

struct ConfirmRegistrationSheet: View {
    @Bindable var viewModel: PluginFlowTestViewModel
    @State private var confirmationNumber: String = ""
    @State private var propertyCode: String = ""
    @State private var customerId: String = ""
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            Form {
                Section("Reservation Details") {
                    TextField("Confirmation Number", text: $confirmationNumber)
                        .textInputAutocapitalization(.characters)
                    TextField("Property Code", text: $propertyCode)
                        .textInputAutocapitalization(.characters)
                    TextField("Customer ID", text: $customerId)
                }

                Section("Info") {
                    Text("This confirms the registration with the backend (DTT/GraphQL)")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
            }
            .navigationTitle("Confirm Registration")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Confirm") {
                        Task {
                            await viewModel.executeConfirmRegistration(
                                confirmationNumber: confirmationNumber,
                                propertyCode: propertyCode,
                                customerId: customerId
                            )
                            dismiss()
                        }
                    }
                    .disabled(confirmationNumber.isEmpty || propertyCode.isEmpty || customerId.isEmpty)
                }
            }
        }
    }
}

struct SyncKeysSheet: View {
    @Bindable var viewModel: PluginFlowTestViewModel
    @State private var confirmationNumber: String = ""
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            Form {
                Section("Reservation") {
                    TextField("Confirmation Number", text: $confirmationNumber)
                        .textInputAutocapitalization(.characters)
                }

                Section("Info") {
                    Text("Downloads keys from vendor cloud for this reservation")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
            }
            .navigationTitle("Sync Keys")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Sync") {
                        Task {
                            await viewModel.executeSyncKeys(confirmationNumber: confirmationNumber)
                            dismiss()
                        }
                    }
                    .disabled(confirmationNumber.isEmpty)
                }
            }
        }
    }
}

struct UnlockDoorSheet: View {
    @Bindable var viewModel: PluginFlowTestViewModel
    @State private var confirmationNumber: String = ""
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            Form {
                Section("Reservation") {
                    TextField("Confirmation Number", text: $confirmationNumber)
                        .textInputAutocapitalization(.characters)
                }

                Section("Info") {
                    Text("Uses BLE to unlock door with downloaded key")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                    Text("Make sure you're near the door and Bluetooth is enabled")
                        .font(.caption)
                        .foregroundStyle(.orange)
                }
            }
            .navigationTitle("Unlock Door")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Unlock") {
                        Task {
                            await viewModel.executeUnlock(confirmationNumber: confirmationNumber)
                            dismiss()
                        }
                    }
                    .disabled(confirmationNumber.isEmpty)
                }
            }
        }
    }
}

#Preview {
    PluginFlowTestView(
        plugin: MobileKeyPluginMock(vendorId: "Mock"),
        pluginType: .mock,
        mobileKeyService: nil
    )
}
