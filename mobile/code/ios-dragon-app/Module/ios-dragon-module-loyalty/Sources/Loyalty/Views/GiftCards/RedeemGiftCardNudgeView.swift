//
//  RedeemGiftCardNudgeView.swift
//  Loyalty
//
//  Created by iwang632 on 2026/6/10.
//

import SwiftUI
import Common
import CommonUI

struct RedeemGiftCardNudgeView: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.dismiss) var dismiss
    
    static let dontShowAgainKey: String = "com.marriott.giftCard.redeem.nudge.notShow"
    let onContinue: (_ dontShowAgain: Bool) -> Void
    
    @State private var dontShowAgain = false

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: .space.demiXLarge) {
                heroIllustration
                    .padding(.top, .space.xxLarge)

                headerSection

                HorizontalDivider()

                VStack(alignment: .leading, spacing: .space.xLarge) {
                    RedeemGiftCardInstructionRow(
                        icon: .hospitality(type: .homes___villas),
                        title: .GiftCards.giftCardsSuccessRedeemAtHotelTitle,
                        description: .GiftCards.giftCardsSuccessRedeemAtHotelDescription
                    )
                    .accessibilityIdentifier("redeemGiftCardNudgeRedeemInstruction")

                    RedeemGiftCardInstructionRow(
                        icon: .hospitality(type: .shield),
                        title: .GiftCards.giftCardsRedeemNudgeConfirmIdentityTitle,
                        description: .GiftCards.giftCardsRedeemNudgeConfirmIdentityDescription
                    )
                    .accessibilityIdentifier("redeemGiftCardNudgeIdentityInstruction")

                    RedeemGiftCardInstructionRow(
                        icon: .loyalty(type: .ambassador),
                        title: .GiftCards.giftCardsSuccessShowStaffTitle,
                        description: .GiftCards.giftCardsSuccessShowStaffDescription
                    )
                    .accessibilityIdentifier("redeemGiftCardNudgeShowStaffInstruction")
                }

                Text(.GiftCards.giftCardsAddSuccessDisclaimer)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.default)
                    .multilineTextAlignment(.center)
                    .frame(maxWidth: .infinity)
                    .accessibilityIdentifier("redeemGiftCardNudgeDisclaimer")
            }
            .appMargin()
            .padding(.bottom, .space.large)
        }
        .safeAreaInset(edge: .bottom, spacing: 0) {
            VStack(spacing: 0) {
                HorizontalDivider()

                HStack(spacing: .space.large) {
                    Text(.GiftCards.giftCardsRedeemNudgeDontShowAgain)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .accessibilityIdentifier("redeemGiftCardNudgeDontShowAgainLabel")

                    Checkbox(isChecked: $dontShowAgain)
                        .accessibilityIdentifier("redeemGiftCardNudgeDontShowAgainCheckbox")
                }
                .appMargin()
                .padding(.vertical, .space.large)

                PrimaryButton(.GiftCards.giftCardsRedeemNudgeContinueButton, type: .large) {
                    dismiss()
                    onContinue(dontShowAgain)
                }
                .appMargin()
                .padding(.bottom, .space.large)
                .accessibilityIdentifier("redeemGiftCardNudgeContinueButton")
            }
            .background(.theme.background.content)
        }
        .onChange(of: dontShowAgain, { _, newValue in
            loyaltyEnvironment.saveRedeemGiftCardNudgeNotShow(newValue)
        })
        .background(.theme.background.content)
        .accessibilityIdentifier("redeemGiftCardNudgeContainer")
    }

    private var heroIllustration: some View {
        HStack {
            RoundedRectangle(cornerRadius: .borderRadius.large)
                .fill(.theme.background.base)
                .overlay {
                    Image("GiftCards/GiftCardsIllustration", bundle: .module)
                }
                .frame(width: 230, height: 120)
                .accessibilityIdentifier("redeemGiftCardNudgeHeroImage")
        }
        .frame(maxWidth: .infinity, alignment: .center)
    }

    private var headerSection: some View {
        VStack(alignment: .center, spacing: .space.small) {
            Text(.GiftCards.giftCardsRedeemNudgeTitle)
                .textStyle(.titleSmall)
                .foregroundStyle(.theme.text.default)
                .multilineTextAlignment(.center)
                .frame(maxWidth: .infinity)
                .accessibilityIdentifier("redeemGiftCardNudgeTitle")

            Text(.GiftCards.giftCardsRedeemNudgeSubtitle)
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.default)
                .multilineTextAlignment(.center)
                .frame(maxWidth: .infinity)
                .accessibilityIdentifier("redeemGiftCardNudgeSubtitle")
        }
    }
}

private struct RedeemGiftCardInstructionRow: View {
    let icon: Icon
    let title: LocalizedStringResource
    let description: LocalizedStringResource

    var body: some View {
        HStack(alignment: .top, spacing: .space.large) {
            RoundedRectangle(cornerRadius: .borderRadius.medium)
                .fill(.theme.background.base)
                .frame(width: .spaceRole.iconXLarge, height: .spaceRole.iconXLarge)
                .overlay {
                    Image(icon: icon)
                        .resizable()
                        .scaledToFit()
                        .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                        .foregroundStyle(.theme.icon.default)
                }
                .accessibilityIdentifier("redeemGiftCardInstructionIcon")

            VStack(alignment: .leading, spacing: .space.small) {
                Text(title)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                    .accessibilityIdentifier("redeemGiftCardInstructionTitle")

                Text(description)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
                    .fixedSize(horizontal: false, vertical: true)
                    .accessibilityIdentifier("redeemGiftCardInstructionDescription")
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
    }
}

#Preview("Redeem Gift Card Nudge", traits: .loyalty, .chinese) {
    RedeemGiftCardNudgeView { _ in }
}

extension LoyaltyEnvironment {
    var redeemNudgeNotShow: Bool {
        guard let altCustomerId else { return false }
        return (UserDefaults.forUser(altCustomerId: altCustomerId).value(forKey: RedeemGiftCardNudgeView.dontShowAgainKey) as? Bool) ?? false
    }
    
    func saveRedeemGiftCardNudgeNotShow(_ notShow: Bool) {
        guard let altCustomerId else { return }
        UserDefaults.forUser(altCustomerId: altCustomerId).set(notShow, forKey: RedeemGiftCardNudgeView.dontShowAgainKey)
    }
}
