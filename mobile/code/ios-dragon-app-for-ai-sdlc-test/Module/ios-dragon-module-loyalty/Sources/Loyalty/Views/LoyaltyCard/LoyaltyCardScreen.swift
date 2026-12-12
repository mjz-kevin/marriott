//
//  LoyaltyCardScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/4/24.
//

import SwiftUI
import CommonUI
import Common
import UXL

struct LoyaltyCardScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    @Environment(\.appConfig) var appConfig
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment

    @State private var qrCodeString: String? = nil
    @State private var qrCodeErrorMessage: String? = nil

    private var faqURL: URL? {
        appConfig
            .link(for: .earnAndRedeemPointsFAQsUrl)
            .flatMap(URL.init(string:))
    }

    private var currentTier: LoyaltyTier { loyaltyEnvironment.currentTier ?? .member }

    var body: some View {
        Group {
            if let guestInformation = loyaltyEnvironment.guestInformation {
                LoyaltyCardSheetContent(
                    profile: guestInformation.guestProfile,
                    guestName: guestInformation.displayName,
                    currentTier: currentTier,
                    qrCodeString: qrCodeString,
                    onDismiss: { dismiss() },
                    onFAQ: openFAQ,
                    onProgramDetails: openProgramDetails
                )
            } else {
                ProgressView()
                    .tint(colorTheme.textColor.defaultTextInverse.colorValue)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .background {
                        LoyaltyCardBackground(tier: currentTier)
                    }
            }
        }
        .task { await fetchQRCode() }
        .presentationBackground {
            currentTier.backView(for: .all, animationEnabled: false)
                .overlay(Color.black.opacity(0.08))
        }
        .showToast($qrCodeErrorMessage)
    }

    private func fetchQRCode() async {
        let service = loyaltyEnvironment.uxlService
        guard let altCustomerId = loyaltyEnvironment.altCustomerId else { return }

        let resultStream = service.guestQRCodeStream(altCustomerId: altCustomerId)

        do {
            for try await qrCodeString in resultStream {
                self.qrCodeString = qrCodeString
            }
        } catch is CancellationError {
            return
        } catch {
            guard !Task.isCancelled else { return }
            qrCodeErrorMessage = LocalizedStringResource.Loyalty.loyaltyCardQrCodeErrorMessage.toString()
        }
    }

    private func openFAQ() {
        guard let targetURL = faqURL else { return }

        dismiss()

        Task { @MainActor in
            try? await Task.sleep(for: .milliseconds(350))
            loyaltyEnvironment.navigationControl.push(AccountRootNavigation.wrapWebview(targetURL, useFragmentWebView: false))
        }
    }

    private func openProgramDetails() {
        dismiss()

        Task { @MainActor in
            try? await Task.sleep(for: .milliseconds(350))
            await loyaltyEnvironment.launchProgramBenefits(true)
        }
    }
}

private struct LoyaltyCardSheetContent: View {
    @Environment(\.colorTheme) var colorTheme

    let profile: GuestProfile
    let guestName: String
    let currentTier: LoyaltyTier
    let qrCodeString: String?
    let onDismiss: () -> Void
    let onFAQ: () -> Void
    let onProgramDetails: () -> Void

    var body: some View {
        VStack(spacing: 0) {
            LoyaltyCardSheetHeader(onDismiss: onDismiss)

            ScrollView(showsIndicators: false) {
                VStack(spacing: 22) {
                    LoyaltyMemberCodeCard(
                        profile: profile,
                        guestName: guestName,
                        currentTier: currentTier,
                        qrCodeString: qrCodeString
                    )

                    Text(.Loyalty.loyaltyCardEligibilityMessage)
                        .textStyle(.bodySmall)
                        .foregroundStyle(colorTheme.textColor.defaultTextInverse.colorValue.opacity(0.82))
                        .multilineTextAlignment(.center)
                        .padding(.horizontal, .spaceRole.appMargin)
                        .accessibilityIdentifier("loyaltyCardEligibilityMessage")

                    HStack(spacing: 34) {
                        LoyaltyCardTextButton(
                            .Loyalty.loyaltyCardFaqButton,
                            action: onFAQ
                        )
                        .accessibilityIdentifier("loyaltyCardFAQButton")

                        LoyaltyCardTextButton(
                            .Loyalty.loyaltyCardProgramDetailsButton,
                            action: onProgramDetails
                        )
                        .accessibilityIdentifier("loyaltyCardProgramDetailsButton")
                    }
                }
                .padding(.horizontal, .spaceRole.appMargin)
                .padding(.bottom, 28)
            }
        }
        .safeAreaInset(edge: .bottom, spacing: 0) {
            LoyaltyCardActionBar(currentTier: currentTier, onDismiss: onDismiss)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background {
            LoyaltyCardBackground(tier: currentTier)
                .ignoresSafeArea(edges: .bottom)
        }
        .clipShape(.rect(topLeadingRadius: 30, topTrailingRadius: 30))
        .ignoresSafeArea(edges: .bottom)
        .navigationBarBackButtonHidden(true)
        .accessibilityIdentifier("loyaltyCardSheet")
    }
}

private struct LoyaltyCardActionBar: View {
    private let actionBarHeight: CGFloat = 97
    private let actionBarTopPadding = SpaceToken.spaceLarge.size

    let currentTier: LoyaltyTier
    let onDismiss: () -> Void

    var body: some View {
        VStack(spacing: 0) {
            Rectangle()
                .fill(Color.white.opacity(0.45))
                .frame(height: .borderWidth.thin)
                .accessibilityHidden(true)

            VStack(spacing: 0) {
                PrimaryButton(.Loyalty.loyaltyCardDoneButton, inverse: true, action: onDismiss)
                    .padding(.horizontal, .spaceRole.appMargin)
                    .accessibilityIdentifier("loyaltyCardDoneButton")
                Spacer(minLength: 0)
            }
            .padding(.top, actionBarTopPadding)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        .frame(maxWidth: .infinity)
        .frame(height: actionBarHeight)
        .background {
            currentTier.tintColor()
                .ignoresSafeArea(edges: .bottom)
        }
    }
}

private struct LoyaltyCardSheetHeader: View {
    @Environment(\.colorTheme) var colorTheme

    private let titleVerticalOffset: CGFloat = 2

    let onDismiss: () -> Void

    var body: some View {
        ZStack(alignment: .top) {
            Capsule()
                .fill(colorTheme.iconColor.iconDefaultInverse.colorValue.opacity(0.55))
                .frame(width: 42, height: .space.small)
                .padding(.top, .space.medium)
                .accessibilityHidden(true)

            ZStack {
                Text(.Loyalty.loyaltyCardSheetTitle)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(colorTheme.textColor.defaultTextInverse.colorValue)
                    .accessibilityIdentifier("loyaltyCardSheetTitle")

                HStack {
                    Spacer()
                    Button(action: onDismiss) {
                        Image(systemName: "xmark")
                            .font(.system(size: 20))
                            .foregroundStyle(colorTheme.iconColor.iconDefaultInverse.colorValue)
                            .frame(width: 44, height: 44)
                    }
                    .accessibilityIdentifier("dismissButton")
                }
            }
            .frame(maxHeight: .infinity, alignment: .center)
            .offset(y: titleVerticalOffset)
            .padding(.horizontal, .spaceRole.appMargin)
        }
        .frame(height: 64)
    }
}

private struct LoyaltyMemberCodeCard: View {
    @Environment(\.colorTheme) var colorTheme

    let profile: GuestProfile
    let guestName: String
    let currentTier: LoyaltyTier
    let qrCodeString: String?

    private var guestCustomerNumber: String { profile.customerNumber }

    var body: some View {
        VStack(spacing: 0) {
            VStack(alignment: .leading, spacing: .space.small) {
                Text(guestName)
                    .textStyle(.subtitleMedium)
                    .accessibilityIdentifier("guestName")
                Text(currentTier.localizedName)
                    .textStyle(.subtitleMedium)
                    .accessibilityIdentifier("currentTier")
                Text(guestCustomerNumber)
                    .textStyle(.bodyLarge)
                    .foregroundStyle(Color.gray)
                    .accessibilityIdentifier("customerNumber")
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, .space.demiXLarge)
            .padding(.top, .space.demiXLarge)
            .padding(.bottom, 18)

            Rectangle()
                .fill(Color.standard.neutral20)
                .frame(height: .borderWidth.thin)
                .frame(maxWidth: .infinity)

            VStack(spacing: 14) {
                ZStack {
                    if let qrCodeString {
                        QRCode(data: qrCodeString)
                            .accessibilityIdentifier("qrCode")
                    } else {
                        ZStack {
                            Image(systemName: "qrcode")
                                .resizable()
                                .scaledToFit()
                                .foregroundStyle(Color.black)
                            ProgressView()
                                .tint(Color.black)
                        }
                    }
                }
                .frame(width: 194, height: 194)
                .padding(.top, .space.demiXLarge)

                VStack(spacing: .space.medium) {
                    Text(.Loyalty.loyaltyCardScanQrCodeHeading)
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(Color.standard.neutral40)
                        .multilineTextAlignment(.center)
                        .accessibilityIdentifier("scanQRCodeHeading")

                    Text(.Loyalty.loyaltyCardScanQrCodeBody)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(Color.standard.neutral40)
                        .multilineTextAlignment(.center)
                        .fixedSize(horizontal: false, vertical: true)
                        .accessibilityIdentifier("scanQRCodeMessage")
                }
                .padding(.horizontal, .space.demiXLarge)
                .padding(.bottom, .space.demiXLarge)
            }
            .frame(maxWidth: .infinity)
        }
        .foregroundStyle(Color.black)
        .background(Color.white)
        .clipShape(RoundedRectangle(cornerRadius: 12))
        .accessibilityIdentifier("loyaltyMemberCodeCard")
    }
}

private struct LoyaltyCardTextButton: View {
    @Environment(\.colorTheme) var colorTheme

    let label: LocalizedStringResource
    let action: () -> Void

    init(_ label: LocalizedStringResource, action: @escaping () -> Void) {
        self.label = label
        self.action = action
    }

    var body: some View {
        Button(action: action) {
            Text(label)
                .textStyle(.buttonSmall)
                .underline()
                .foregroundStyle(colorTheme.textColor.defaultTextInverse.colorValue)
        }
        .buttonStyle(.plain)
    }
}

private struct LoyaltyCardBackground: View {
    var tier: LoyaltyTier

    var body: some View {
        tier.backView(for: .all)
            .overlay(Color.black.opacity(0.08))
            .clipped()
    }
}

#Preview("Loyalty Card - Chinese", traits: .loyalty, .chinese) {
    LoyaltyCardScreen()
}

#Preview("Loyalty Card - English", traits: .loyalty, .english) {
    LoyaltyCardScreen()
}
