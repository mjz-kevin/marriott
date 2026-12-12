//
//  ForceUpdateModifier.swift
//  Common
//
//  Created by mhou516 on 2026/2/2.
//


import SwiftUI
import Common

public struct ForceUpdateModifier: ViewModifier {
    @Environment(\.mobileConfig) private var mobileConfig
    @State private var showUpdateAlert = false

    public init() {}

    public func body(content: Content) -> some View {
        content
            .onChange(of: mobileConfig.enhancedUrgentUpdateVersion, initial: true) { _, version in
                if !version.isEmpty {
                    checkForUpdate()
                }
            }
            .overlay {
                if showUpdateAlert {
                    updateOverlay
                }
            }
    }
}

// MARK: - Private Methods

extension ForceUpdateModifier {

    private func checkForUpdate() {
        let minimumVersion = mobileConfig.enhancedUrgentUpdateVersion
        guard !minimumVersion.isEmpty else { return }

        let currentVersion = currentAppVersion()
        if (VersionComparator.compare(currentVersion, minimumVersion) ?? 0) < 0 {
            showUpdateAlert = true
        }
    }

    private func currentAppVersion() -> String {
        Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "0.0.0"
    }

    private func openAppStore() {
        guard let url = URL(string: mobileConfig.enhancedUrgentUpdateStoreURL),
              UIApplication.shared.canOpenURL(url) else { return }
        UIApplication.shared.open(url)
    }
}

// MARK: - View Components

extension ForceUpdateModifier {

    @ViewBuilder
    private var updateOverlay: some View {
        ZStack {
            Color.black.opacity(0.4)
                .ignoresSafeArea()

            ForceUpdateView(
                title: mobileConfig.enhancedUrgentUpdateTitle,
                message: mobileConfig.enhancedUrgentUpdateMessage,
                buttonTitle: LocalizedStringResource.forceUpdateDownloadNow.toString(),
                onUpdate: openAppStore
            )
        }
    }
}

// MARK: - View Extension

public extension View {
    func checkForceUpdate() -> some View {
        modifier(ForceUpdateModifier())
    }
}
