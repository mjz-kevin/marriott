//
//  AddGiftCardSuccessBottomSheet.swift
//  Loyalty
//
//  Created by czhan767 on 2026/6/1.
//

import SwiftUI
import Common
import CommonUI

struct AddGiftCardSuccessBottomSheet: View {
    @Environment(\.colorTheme) private var colorTheme

    let giftCard: GiftCard
    let onConfirm: () -> Void

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: SpaceToken.demiXLarge.size) {
                GiftCardPreviewView(
                    giftCard: giftCard,
                    mode: .detail,
                    showsStatus: false,
                    accessibilityIdentifierPrefix: "addGiftCardSuccess"
                )
                .padding(.top, SpaceToken.spaceXXLarge.size)

                VStack(alignment: .center, spacing: SpaceToken.spaceSmall.size) {
                    Text(.GiftCards.giftCardsAddSuccessTitle)
                        .textStyle(.titleSmall)
                        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                        .multilineTextAlignment(.center)
                        .frame(maxWidth: .infinity)
                        .accessibilityIdentifier("addGiftCardSuccessTitle")

                    Text(.GiftCards.giftCardsAddSuccessSubtitle)
                        .textStyle(.bodyMedium)
                        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                        .multilineTextAlignment(.center)
                        .frame(maxWidth: .infinity)
                        .accessibilityIdentifier("addGiftCardSuccessSubtitle")
                }

                HorizontalDivider()

                VStack(alignment: .leading, spacing: SpaceToken.spaceXLarge.size) {
                    GiftCardSuccessInstructionRow(
                        icon: .loyalty(type: .gift_card_success_homes_villas),
                        title: .GiftCards.giftCardsSuccessRedeemAtHotelTitle,
                        description: .GiftCards.giftCardsSuccessRedeemAtHotelDescription
                    )
                    .accessibilityIdentifier("addGiftCardSuccessRedeemInstruction")

                    GiftCardSuccessInstructionRow(
                        icon: .loyalty(type: .gift_card_success_ambassador),
                        title: .GiftCards.giftCardsSuccessShowStaffTitle,
                        description: .GiftCards.giftCardsSuccessShowStaffDescription
                    )
                    .accessibilityIdentifier("addGiftCardSuccessShowStaffInstruction")
                }

                Text(.GiftCards.giftCardsAddSuccessDisclaimer)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                    .multilineTextAlignment(.center)
                    .frame(maxWidth: .infinity)
                    .accessibilityIdentifier("addGiftCardSuccessDisclaimer")
            }
            .padding(.horizontal, SpaceToken.spaceXLarge.size)
            .padding(.bottom, SpaceToken.spaceLarge.size)
        }
        .scrollContentBackground(.hidden)
        .safeAreaInset(edge: .bottom, spacing: 0) {
            VStack(spacing: 0) {
                HorizontalDivider()

                PrimaryButton(.GiftCards.giftCardsAddSuccessConfirmButton, type: .large) {
                    onConfirm()
                }
                .padding(.horizontal, SpaceToken.spaceXLarge.size)
                .padding(.top, SpaceToken.spaceLarge.size)
                .padding(.bottom, SpaceToken.spaceLarge.size)
                .accessibilityIdentifier("addGiftCardSuccessConfirmButton")
            }
            .background(colorTheme.backgroundColor.contentBackground.colorValue)
        }
        .background(colorTheme.backgroundColor.contentBackground.colorValue)
        .styledSheetIndicatorBackgroundClear(true)
        .presentationBackground(.theme.background.content)
        .accessibilityIdentifier("addGiftCardSuccessContainer")
    }
}

private struct GiftCardSuccessInstructionRow: View {
    @Environment(\.colorTheme) private var colorTheme

    let icon: Icon
    let title: LocalizedStringResource
    let description: LocalizedStringResource

    var body: some View {
        HStack(alignment: .top, spacing: SpaceToken.spaceLarge.size) {
            RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusMedium.radius)
                .fill(colorTheme.backgroundColor.cardBackground.colorValue)
                .frame(width: 48, height: 48)
                .overlay {
                    Image(icon: icon)
                        .resizable()
                        .scaledToFit()
                        .frame(width: 24, height: 24)
                        .foregroundStyle(colorTheme.iconColor.iconDefault.colorValue)
                }
                .accessibilityIdentifier("giftCardSuccessInstructionIcon")

            VStack(alignment: .leading, spacing: SpaceToken.spaceSmall.size) {
                Text(title)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                    .accessibilityIdentifier("giftCardSuccessInstructionTitle")

                Text(description)
                    .textStyle(.bodySmall)
                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                    .fixedSize(horizontal: false, vertical: true)
                    .accessibilityIdentifier("giftCardSuccessInstructionDescription")
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
    }
}

#Preview("Add Gift Card Success", traits: .loyalty, .chinese) {
    AddGiftCardSuccessBottomSheet(
        giftCard: GiftCard(
            cardType: .existing,
            cardCurrency: "USD",
            cardCurrencyCode: "840",
            cardISO: "603628",
            cardStatus: .active,
            certificateBalance: 120,
            certificateExpirationDate: nil,
            hasHoldNotLost: nil,
            isStoredValue: true,
            message: nil,
            senderName: nil,
            serialNumber: "260620914",
            cardSeen: true
        ),
        onConfirm: {}
    )
}
