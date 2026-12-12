//
//  PushOptInDualNotification.swift
//  DragonApp
//
//  Created by czhan767 on 2026/04/03.
//

import SwiftUI
import CommonUI
import Common

struct PushOptInDualNotification: View {
    @Environment(MainEnvironment.self) var mainEnvironment
    @Environment(\.colorTheme) var colorTheme

    var countryCode: String
    var presentation: PushOptInDualPresentation
    @State private var marketingOptIn: Bool
    @State private var showSheet: Bool = false
    @State private var showAllElements: Bool = false

    init(countryCode: String, presentation: PushOptInDualPresentation, marketingOptIn: Bool) {
        self.countryCode = countryCode
        self.presentation = presentation
        _marketingOptIn = State(initialValue: marketingOptIn)
    }

    var body: some View {
        switch presentation {
        case .bottomSheet:
            bottomSheetBody
        case .fullScreenJoin:
            fullScreenBody
        }
    }
    
    private var bottomSheetBody: some View {
        @Bindable var notificationNudgeManager = mainEnvironment.notificaitonNudgeManager
        return Rectangle()
            .fill(.theme.solidOverlay.modal)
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
                            closeHeader(notificationNudgeManager: notificationNudgeManager)
                            bottomSheetBody(notificationNudgeManager: notificationNudgeManager,
                                            heroMaxHeight: 180)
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

    private var fullScreenBody: some View {
        @Bindable var notificationNudgeManager = mainEnvironment.notificaitonNudgeManager
        return Rectangle()
            .fill(Color.clear)
            .overlay {
                if showSheet {
                    VStack(spacing: 0) {
                        closeHeader(notificationNudgeManager: notificationNudgeManager)
                        Spacer()
                        ScrollView {
                            VStack(alignment: .center, spacing: 0) {
                                onboardingImage(with: 200)
                                    .padding(.top, with: .spaceXXLarge)
                                    .padding(.bottom, with: .spaceXXLarge)

                                contentTitle
                                    .padding(.horizontal, with: .spaceXLarge)

                                contentSubtitle
                                    .padding(.horizontal, with: .spaceXLarge)
                                    .padding(.top, with: .spaceMedium)
                            }
                            .frame(maxWidth: .infinity)
                            .padding(.bottom, with: .spaceXLarge)
                        }

                        Spacer()
                        VStack(alignment: .leading, spacing: 0) {
                            HorizontalDivider()
                                .frame(height: 0.5)

                            contentCheckbox
                                .padding(.vertical, with: .spaceLarge)
                                .padding(.horizontal, with: .spaceXLarge)
                                .accessibilityIdentifier("pushOptInDualMarketingRow_\(countryCode)")
                            
                            contentPrimaryButton(notificationNudgeManager: notificationNudgeManager)
                                .padding(.top, with: .spaceLarge)
                                .padding(.horizontal, with: .spaceXLarge)
                                .padding(.bottom, with: .spaceMedium)
                        }
                        .background(colorTheme.backgroundColor.contentBackground.colorValue)
                    }
                    .opacity(showAllElements ? 1.0 : 0.0)
                    .foregroundStyle(.theme.text.default)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .background(colorTheme.backgroundColor.contentBackground.colorValue.ignoresSafeArea())
                    .transition(.move(edge: .bottom))
                }
            }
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
    
    @ViewBuilder
    private func bottomSheetBody(notificationNudgeManager: NotificationNudgeManager, heroMaxHeight: CGFloat) -> some View {
        onboardingImage(with: heroMaxHeight)
            .padding(.bottom, with: .spaceMedium)
        contentTitle
        contentSubtitle
            .padding(.horizontal, with: .demiXLarge)

        HorizontalDivider()
            .frame(height: 0.5)
            .padding(.horizontal, with: .demiXLarge)
            .padding(.top, with: .spaceSmall)

        contentCheckbox
        .padding(.horizontal, with: .demiXLarge)
        .accessibilityIdentifier("pushOptInDualMarketingRow_\(countryCode)")

        contentPrimaryButton(notificationNudgeManager: notificationNudgeManager)
            .padding(.top, with: .spaceMedium)
            .padding(.horizontal, with: .demiXLarge)
    }

    
    private func onboardingImage(with maxHeight: CGFloat) -> some View {
        Image("Onboarding - Stay in the Know", bundle: .main)
            .resizable()
            .scaledToFit()
            .frame(maxWidth: .infinity)
            .frame(maxHeight: maxHeight)
            .padding(.horizontal, with: .spaceXLarge)
            .accessibilityHidden(true)
    }
    
    @ViewBuilder
    var closeButtonView: some View {
        if presentation == .bottomSheet {
            Image(icon: .system(type: .clear))
        } else {
            Text(.Main.nudgePushOptInDualSkip)
                .textStyle(.bodyMedium)
        }
    }

    @ViewBuilder
    private func closeHeader(notificationNudgeManager: NotificationNudgeManager) -> some View {
        HStack(spacing: 0) {
            Spacer()
            closeButtonView
                .onTapGesture {
                    Task { @MainActor in
                        await dismissAnimated(notificationNudgeManager: notificationNudgeManager)
                    }
                }
                .accessibilityAddTraits(.isButton)
        }
        .padding(EdgeInsets(
            top: .space.xLarge,
            leading: .space.demiXLarge,
            bottom: 0,
            trailing: .space.demiXLarge)
        )
    }

    @ViewBuilder
    var contentTitle: some View {
        Text(.Main.nudgePushOptInDualTitle)
            .textStyle(.titleSmall)
            .multilineTextAlignment(.center)
    }
    
    @ViewBuilder
    var contentSubtitle: some View {
        Text(.Main.nudgePushOptInDualMessage)
            .textStyle(.bodyMedium)
            .multilineTextAlignment(.center)
    }
    
    @ViewBuilder
    var contentCheckbox: some View {
        HStack(alignment: .center, spacing: .space.medium) {
            Checkbox(isChecked: $marketingOptIn)
            Text(.Main.nudgePushOptInDualMarketingLabel)
                .textStyle(.bodyMedium)
                .multilineTextAlignment(.leading)
                .frame(maxWidth: .infinity, alignment: .leading)
                .contentShape(Rectangle())
                .onTapGesture {
                    marketingOptIn.toggle()
                }
        }
    }
    
    @ViewBuilder
    private func contentPrimaryButton(notificationNudgeManager: NotificationNudgeManager) -> some View{
        PrimaryButton(.Main.nudgePushOptInDualCta) {
            Task { @MainActor in
                await applyOptIn(notificationNudgeManager: notificationNudgeManager)
            }
        }
    }

    @MainActor
    private func applyOptIn(notificationNudgeManager: NotificationNudgeManager) async {
        await dismissAnimated(notificationNudgeManager: notificationNudgeManager)
        do {
            try await mainEnvironment.loyaltyModule?.applyPreliminaryPushOptIn(
                updateTransactional: true,
                marketingOptIn: marketingOptIn
            )
        } catch { }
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
