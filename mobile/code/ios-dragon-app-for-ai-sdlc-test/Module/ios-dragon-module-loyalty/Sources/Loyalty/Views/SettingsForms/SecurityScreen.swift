//
//  SecurityScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/15/25.
//

import SwiftUI
import CommonUI
import UXL

/// This Security Screen is an expirement in not using Quick Common Components and just rebuilding the design from Figma.
/// Ordinarily I would use LinkedListItem or some other things but 'let's just see how this works for right now.
struct SecurityScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.snackbar) var snackbar
    @Environment(LoyaltyEnvironment.self) var environment
    
    @State var updating: Bool = false
    @State var toggleBioMetricID: Bool

    private var canShowBiometricView: Bool {
        BiometricStateManager.sharedStateMgr.biometricAbilityEnabled
    }

    init() {
        toggleBioMetricID = BiometricStateManager.sharedStateMgr.biometricToggledOn
    }
    
    var body: some View {
        TrackableScrollView(title: LocalizedStringResource.Settings.securityPageTitle) {
            VStack(alignment: .leading, spacing: 0) {
                changePasswordLink
                    .textStyle(.subtitleLarge)
                
                if canShowBiometricView {
                    HorizontalDivider()
                    ListSwitch(isOn: $toggleBioMetricID, heading: .Settings.enableFaceIdToggleTitle)
                        .textStyle(.subtitleLarge)
                        .padding(.vertical, with: .spaceLarge)
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("touchIdToggle")
                }
            }
            .safeAreaPadding(.horizontal, SpaceToken.appMargin.size)
        }
        .tint(colorTheme.textColor.defaultText.colorValue)
        .overlay {
            if updating {
                ZStack {
                    Rectangle()
                        .foregroundStyle(Color.gray.opacity(0.1))
                        .ignoresSafeArea()
                    ProgressView()
                }
            }
        }
        .checkBiometric(toggleBioMetricID: $toggleBioMetricID)
        .onAppear {
            toggleBioMetricID = BiometricStateManager.sharedStateMgr.biometricToggledOn
        }
        .hideBonvoyTabBar()
    }
    
    var changePasswordLink: some View {
        NavigationLink(value: Settings.changePassword) {
            HStack {
                Text(LocalizedStringResource.Settings.changePasswordLabel)
                Spacer()
                Image.icon(.system(type: .arrow_right))
            }
            .padding(.vertical, with: .spaceLarge)
        }
    }
}

#Preview("Security Screen", traits: .loyalty, .english) {
    NavigationStack {
        SecurityScreen()
            .navigationDestination(Settings.self)
    }
    
}
