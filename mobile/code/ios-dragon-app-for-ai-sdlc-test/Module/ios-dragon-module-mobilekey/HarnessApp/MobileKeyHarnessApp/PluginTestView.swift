//
//  PluginTestView.swift
//  MobileKeyHarnessApp
//
//  Created by Bain Kennedy on 12/3/25.
//
//  NOTE: This file is preserved as a reference implementation.
//  The actual harness app now uses UnifiedPluginTestView.swift
//

import CommonUI
import MarriottMobileKey
import SwiftUI

struct PluginTestView: View {
    @State private var viewModel: PluginTestViewModel

    init() {
        let mockPlugin = MobileKeyPluginMock(vendorId: "MockVendor")
        _viewModel = State(initialValue: PluginTestViewModel(plugin: mockPlugin, pluginType: .mock))
    }

    var body: some View {
        NavigationStack {
            List {
                // Status Section
                Section("Status") {
                    Text(viewModel.statusMessage)
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)

                    HStack {
                        Text("Initialized:")
                            .textStyle(.bodyMedium)
                            .foregroundStyle(.theme.text.default)
                        Spacer()
                        Image(systemName: viewModel.isInitialized ? "checkmark.circle.fill" : "circle")
                            .foregroundStyle(viewModel.isInitialized ? .theme.icon.actionSuccess : .theme.icon.alternate)
                    }

                    HStack {
                        Text("Registered:")
                            .textStyle(.bodyMedium)
                            .foregroundStyle(.theme.text.default)
                        Spacer()
                        Image(systemName: viewModel.isRegistered ? "checkmark.circle.fill" : "circle")
                            .foregroundStyle(viewModel.isRegistered ? .theme.icon.actionSuccess : .theme.icon.alternate)
                    }
                }

                // Actions Section
                Section("Actions") {
                    Button("Initialize Plugin") {
                        Task { await viewModel.initialize() }
                    }
                    .disabled(viewModel.isInitialized)

                    Button("Register Device") {
                        Task { await viewModel.registerDevice() }
                    }
                    .disabled(!viewModel.isInitialized || viewModel.isRegistered)

                    Button("Sync Keys") {
                        Task { await viewModel.syncKeys() }
                    }
                    .disabled(!viewModel.isRegistered)

                    if viewModel.isScanning {
                        Button("Stop Scanning") {
                            viewModel.stopScanning()
                        }
                    } else {
                        Button("Start Scanning") {
                            Task { await viewModel.startScanning() }
                        }
                        .disabled(!viewModel.isRegistered)
                    }
                }

                // Keys Section
                if !viewModel.keys.isEmpty {
                    Section("Keys (\(viewModel.keys.count))") {
                        ForEach(viewModel.keys) { key in
                            VStack(alignment: .leading, spacing: .space.small) {
                                Text("Room \(key.roomNumber ?? "Unknown")")
                                    .textStyle(.subtitleMedium)
                                    .foregroundStyle(.theme.text.default)
                                Text("Confirmation: \(key.confirmationNumber)")
                                    .textStyle(.bodySmall)
                                    .foregroundStyle(.theme.text.alternate)
                                Text("Vendor: \(key.vendorId)")
                                    .textStyle(.labelSmall)
                                    .foregroundStyle(.theme.text.alternate)

                                Button("Unlock") {
                                    Task {
                                        await viewModel.unlock(confirmationNumber: key.confirmationNumber)
                                    }
                                }
                                .buttonStyle(.borderedProminent)
                                .controlSize(.small)
                            }
                            .padding(.vertical, .space.small)
                        }
                    }
                }

                // Discovered Locks Section
                if !viewModel.discoveredLocks.isEmpty {
                    Section("Discovered Locks (\(viewModel.discoveredLocks.count))") {
                        ForEach(viewModel.discoveredLocks) { lock in
                            VStack(alignment: .leading, spacing: .space.small) {
                                Text(lock.name)
                                    .textStyle(.subtitleMedium)
                                    .foregroundStyle(.theme.text.default)
                                HStack {
                                    Text("RSSI: \(lock.rssi) dBm")
                                        .textStyle(.bodySmall)
                                        .foregroundStyle(.theme.text.alternate)
                                    Spacer()
                                    Text("Distance: \(distanceText(lock.distance))")
                                        .textStyle(.bodySmall)
                                        .foregroundStyle(distanceColor(lock.distance))
                                }
                            }
                        }
                    }
                }

                // Unlock Result Section
                if let result = viewModel.unlockResult {
                    Section("Last Unlock Result") {
                        HStack {
                            Image(systemName: result.success ? "lock.open.fill" : "lock.fill")
                                .foregroundStyle(result.success ? .theme.icon.actionSuccess : .theme.icon.actionInverse)
                            Text(result.success ? "Success" : "Failed")
                                .textStyle(.subtitleMedium)
                                .foregroundStyle(result.success ? .theme.text.success : .theme.text.error)
                        }
                        Text("Lock ID: \(result.lockId)")
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.alternate)
                        Text("Time: \(result.timestamp.formatted())")
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.alternate)
                    }
                }
            }
            .navigationTitle("Plugin Test")
        }
    }

    private func distanceText(_ distance: LockDistance) -> String {
        switch distance {
        case .immediate: return "Immediate"
        case .near: return "Near"
        case .far: return "Far"
        }
    }

    private func distanceColor(_ distance: LockDistance) -> ThemeStyle {
        switch distance {
        case .immediate: return .theme.icon.actionSuccess
        case .near: return .theme.icon.actionAlternate
        case .far: return .theme.icon.actionInverse
        }
    }
}

#Preview {
    PluginTestView()
}
