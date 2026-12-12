//
//  PluginStatusView.swift
//  MobileKeyHarnessApp
//
//  Created by Bain Kennedy on 2025-12-23.
//

import CommonUI
import MarriottMobileKey
import SwiftUI

struct PluginStatusView: View {
    @Environment(MainEnvironment.self) private var mainEnvironment

    @State private var pluginStatuses: [PluginStatusInfo] = []
    @State private var isLoading = false
    @State private var lastRefresh: Date?

    var body: some View {
        BonvoyNavigationStack {
            ScrollView {
                VStack(spacing: .space.large) {
                    headerSection
                    pluginListSection
                }
                .padding(.space.large)
            }
            .navigationTitle("Plugin Status")
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button {
                        Task { await refreshStatuses() }
                    } label: {
                        if isLoading {
                            ProgressView()
                        } else {
                            Image(systemName: "arrow.clockwise")
                        }
                    }
                    .disabled(isLoading)
                }
            }
            .task {
                await refreshStatuses()
            }
        }
    }

    // MARK: - Header Section

    @ViewBuilder
    private var headerSection: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            Text("Registered Plugins")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            if let lastRefresh {
                Text("Last updated: \(lastRefresh, format: .dateTime.hour().minute().second())")
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    // MARK: - Plugin List Section

    @ViewBuilder
    private var pluginListSection: some View {
        if pluginStatuses.isEmpty && !isLoading {
            Text("No plugins registered")
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.alternate)
                .padding(.space.medium)
                .frame(maxWidth: .infinity)
                .background(.theme.background.card)
                .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        } else {
            VStack(spacing: .space.small) {
                ForEach(pluginStatuses) { status in
                    PluginStatusDetailCard(status: status) {
                        await initializePlugin(vendorId: status.vendorId)
                    }
                }
            }
        }
    }

    // MARK: - Actions

    private func refreshStatuses() async {
        isLoading = true

        var statuses: [PluginStatusInfo] = []

        for pluginType in PluginType.allCases {
            if let viewModel = mainEnvironment.viewModel(for: pluginType) {
                await viewModel.refreshState()

                let status = PluginStatusInfo(
                    vendorId: viewModel.vendorId,
                    isInitialized: viewModel.isInitialized,
                    isRegistered: viewModel.isRegistered,
                    deviceIdentifier: viewModel.deviceIdentifier,
                    statusMessage: viewModel.statusMessage,
                    capabilities: viewModel.capabilities
                )
                statuses.append(status)
            }
        }

        pluginStatuses = statuses
        lastRefresh = Date()
        isLoading = false
    }

    private func initializePlugin(vendorId: String) async {
        guard let pluginType = PluginType.allCases.first(where: { $0.rawValue == vendorId }),
              let viewModel = mainEnvironment.viewModel(for: pluginType) else {
            return
        }

        await viewModel.initialize()
        await refreshStatuses()
    }
}

// MARK: - Plugin Status Info Model

struct PluginStatusInfo: Identifiable {
    var id: String { vendorId }
    let vendorId: String
    let isInitialized: Bool
    let isRegistered: Bool
    let deviceIdentifier: String?
    let statusMessage: String
    let capabilities: PluginCapabilities?
}

// MARK: - Plugin Status Detail Card

struct PluginStatusDetailCard: View {
    let status: PluginStatusInfo
    let onInitialize: () async -> Void

    @State private var isInitializing = false

    var body: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            // Header with badge
            HStack {
                Text(status.vendorId)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)

                Spacer()

                overallStatusBadge
            }

            // Status indicators
            VStack(alignment: .leading, spacing: .space.small) {
                StatusIndicator(isActive: status.isInitialized, label: "Initialized")
                StatusIndicator(isActive: status.isRegistered, label: "Registered")
            }

            // Device ID (if available)
            if let deviceId = status.deviceIdentifier {
                VStack(alignment: .leading, spacing: .space.small) {
                    Text("Device ID")
                        .textStyle(.labelSmall)
                        .foregroundStyle(.theme.text.alternate)

                    Text(deviceId)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                        .lineLimit(1)
                        .truncationMode(.middle)
                }
            }

            // Capabilities (if available)
            if let capabilities = status.capabilities {
                VStack(alignment: .leading, spacing: .space.small) {
                    Text("Capabilities")
                        .textStyle(.labelSmall)
                        .foregroundStyle(.theme.text.alternate)

                    HStack(spacing: .space.small) {
                        capabilityBadge("Proximity", enabled: capabilities.supportsProximityUnlock)
                        capabilityBadge("Seamless", enabled: capabilities.supportsSeamlessUnlock)
                        capabilityBadge("BLE", enabled: capabilities.supportsBLEBeacons)
                    }
                }
            }

            // Status message
            Text(status.statusMessage)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)

            // Initialize button (if not initialized)
            if !status.isInitialized {
                Button {
                    Task {
                        isInitializing = true
                        await onInitialize()
                        isInitializing = false
                    }
                } label: {
                    HStack {
                        if isInitializing {
                            ProgressView()
                                .scaleEffect(0.8)
                        }
                        Text("Initialize")
                    }
                    .frame(maxWidth: .infinity)
                }
                .buttonStyle(.borderedProminent)
                .disabled(isInitializing)
            }
        }
        .padding(.space.medium)
        .background(.theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
    }

    @ViewBuilder
    private var overallStatusBadge: some View {
        let (text, color) = overallStatus
        Text(text)
            .textStyle(.labelSmall)
            .foregroundStyle(.white)
            .padding(.horizontal, .space.small)
            .padding(.vertical, .space.small)
            .background(color)
            .clipShape(Capsule())
    }

    private var overallStatus: (String, Color) {
        if status.isRegistered {
            return ("Ready", .green)
        } else if status.isInitialized {
            return ("Initialized", .orange)
        } else {
            return ("Not Ready", .gray)
        }
    }

    @ViewBuilder
    private func capabilityBadge(_ label: String, enabled: Bool) -> some View {
        Text(label)
            .textStyle(.labelSmall)
            .foregroundStyle(enabled ? .theme.text.default : .theme.text.alternate)
            .padding(.horizontal, .space.small)
            .padding(.vertical, .space.small)
            .background(.theme.background.card)
            .clipShape(Capsule())
            .overlay(
                Capsule()
                    .stroke(.theme.border.default, lineWidth: 1)
            )
    }
}

#Preview {
    PluginStatusView()
        .environment(MainEnvironment())
}
