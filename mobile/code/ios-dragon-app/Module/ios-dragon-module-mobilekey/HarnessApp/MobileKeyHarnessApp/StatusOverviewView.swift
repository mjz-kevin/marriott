import CommonUI
import MarriottMobileKey
import SwiftUI
import UIKit

struct StatusOverviewView: View {
    @Environment(MainEnvironment.self) private var mainEnvironment
    @State private var pluginStatuses: [(vendor: String, initialized: Bool, registered: Bool)] = []
    @State private var isLoading: Bool = false

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: .space.large) {
                    if pluginStatuses.isEmpty {
                        emptyState
                    } else {
                        statusCards
                    }
                }
                .padding(.space.large)
            }
            .navigationTitle("Status Overview")
            .toolbar {
                ToolbarItem(placement: .primaryAction) {
                    Button(action: {
                        Task { await refreshStatuses() }
                    }) {
                        Label("Refresh", systemImage: "arrow.clockwise")
                    }
                    .disabled(isLoading)
                }
            }
            .task {
                await refreshStatuses()
            }
        }
    }

    // MARK: - Empty State
    @ViewBuilder
    private var emptyState: some View {
        VStack(spacing: .space.large) {
            Image(systemName: "tray")
                .font(.system(size: 60))
                .foregroundStyle(.theme.icon.alternate)

            Text("No Plugins Initialized")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            Text("Initialize plugins in the Plugin Test tab to see their status here")
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)
                .multilineTextAlignment(.center)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .padding(.space.large)
    }

    // MARK: - Status Cards
    @ViewBuilder
    private var statusCards: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Plugin Status")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            ForEach(pluginStatuses, id: \.vendor) { status in
                PluginStatusCard(
                    vendor: status.vendor,
                    initialized: status.initialized,
                    registered: status.registered
                )
            }

            // Summary
            summarySection
        }
    }

    // MARK: - Summary Section
    @ViewBuilder
    private var summarySection: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Summary")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            VStack(alignment: .leading, spacing: .space.small) {
                HStack {
                    Text("Total Plugins")
                        .textStyle(.bodyMedium)
                        .foregroundStyle(.theme.text.default)

                    Spacer()

                    Text("\(pluginStatuses.count)")
                        .textStyle(.bodyMedium)
                        .foregroundStyle(.theme.text.default)
                }

                HStack {
                    Text("Initialized")
                        .textStyle(.bodyMedium)
                        .foregroundStyle(.theme.text.default)

                    Spacer()

                    Text("\(pluginStatuses.filter { $0.initialized }.count)")
                        .textStyle(.bodyMedium)
                        .foregroundStyle(.theme.text.success)
                }

                HStack {
                    Text("Registered")
                        .textStyle(.bodyMedium)
                        .foregroundStyle(.theme.text.default)

                    Spacer()

                    Text("\(pluginStatuses.filter { $0.registered }.count)")
                        .textStyle(.bodyMedium)
                        .foregroundStyle(.theme.text.success)
                }

                Divider()
                    .padding(.vertical, .space.small)

                VStack(alignment: .leading, spacing: .space.small) {
                    Text("Device ID")
                        .textStyle(.labelSmall)
                        .foregroundStyle(.theme.text.alternate)

                    Text(UIDevice.current.identifierForVendor?.uuidString ?? "Unknown")
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                        .textSelection(.enabled)
                        .lineLimit(1)
                        .truncationMode(.middle)
                }
            }
            .padding(.space.large)
            .background(.theme.background.card)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        }
    }

    // MARK: - Actions
    private func refreshStatuses() async {
        isLoading = true
        pluginStatuses = await mainEnvironment.allPluginStatuses()
        isLoading = false
    }
}

#Preview {
    StatusOverviewView()
        .environment(MainEnvironment())
}
