//
//  PushOptInMarketingNotification.swift
//  DragonApp
//
//  Created by czhan767 on 2026/04/03.
//

import SwiftUI
import CommonUI
import Common

struct PushOptInMarketingNotification: View {
    @Environment(MainEnvironment.self) var mainEnvironment
    @Environment(\.colorTheme) var colorTheme

    @State private var showSheet: Bool = false
    @State private var showAllElements: Bool = false

    var body: some View {
        @Bindable var notificationNudgeManager = mainEnvironment.notificaitonNudgeManager
        Rectangle()
            .fill(Color.clear)
            .background {
                if showSheet {
                    Rectangle()
                        .fill(.theme.solidOverlay.modal)
                        .transition(.opacity)
                }
            }
            .overlay(alignment: .bottom) {
                if showSheet {
                    VStack(spacing: 0) {
                        Spacer()
                        VStack(alignment: .center, space: .spaceLarge) {
                            HStack(spacing: 0) {
                                Spacer()
                                Button {
                                    Task { @MainActor in
                                        await dismissAnimated(notificationNudgeManager: notificationNudgeManager)
                                    }
                                } label: {
                                    Image(icon: .system(type: .clear))
                                }
                                .buttonStyle(.plain)
                                .accessibilityIdentifier("pushOptInMarketingDismiss")
                                .padding([.top, .trailing], with: .spaceXLarge)
                            }
                            Image("Marketing Promotion", bundle: .main)
                                .resizable()
                                .scaledToFit()
                                .frame(maxWidth: .infinity)
                                .frame(maxHeight: 120)
                                .padding(.horizontal, with: .demiXLarge)
                                .accessibilityHidden(true)
                            Text(.Main.nudgePushOptInMarketingTitle)
                                .textStyle(.titleSmall)
                                .multilineTextAlignment(.center)
                            Text(.Main.nudgePushOptInMarketingMessage)
                                .textStyle(.bodyMedium)
                                .multilineTextAlignment(.center)
                                .padding(.horizontal, with: .demiXLarge)

                            PrimaryButton(.Main.nudgePushOptInMarketingCta) {
                                Task { @MainActor in
                                    await dismissAnimated(notificationNudgeManager: notificationNudgeManager)
                                    do {
                                        try await mainEnvironment.loyaltyModule?.applyPreliminaryPushOptIn(
                                            updateTransactional: false,
                                            marketingOptIn: true
                                        )
                                    } catch { }
                                }
                            }
                            .padding(.top, with: .spaceLarge)
                            .padding(.horizontal, with: .demiXLarge)
                        }
                        .opacity(showAllElements ? 1.0 : 0.0)
                        .padding(.bottom, getSafeArea().bottom)
                        .frame(maxWidth: .infinity)
                        .background(
                            colorTheme.backgroundColor.contentBackground.colorValue
                                .clipShape(.rect(
                                    topLeadingRadius: BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius,
                                    bottomLeadingRadius: 0,
                                    bottomTrailingRadius: 0,
                                    topTrailingRadius: BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius
                                ))
                        )
                    }
                    .padding(.top, getSafeArea().top)
                    .transition(.move(edge: .bottom))
                }
            }
            .foregroundStyle(.theme.text.default)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .ignoresSafeArea()
            .onAppear {
                withAnimation {
                    showSheet = true
                } completion: {
                    showAllElements = true
                }
            }
    }

    @MainActor
    private func dismissAnimated(notificationNudgeManager: NotificationNudgeManager) async {
        await withCheckedContinuation { (continuation: CheckedContinuation<Void, Never>) in
            withAnimation {
                showAllElements = false
                showSheet = false
            } completion: {
                notificationNudgeManager.dismissNotification()
                continuation.resume()
            }
        }
    }
}
