//
//  GiftCardNudgeView.swift
//  Loyalty
//
//  Created by iwang632 on 2026/6/9.
//

import SwiftUI
import Common
import CommonUI

struct GiftCardNudgeView: View {
    let giftCard: GiftCard
    let onConfirm: () -> Void

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: .space.xLarge) {
                giftCardHero
                    .padding(.top, .space.xxLarge)

                headerSection

                detailsPanel
            }
            .appMargin()
            .padding(.bottom, .space.large)
        }
        .background(.theme.background.content)
        .safeAreaInset(edge: .bottom, spacing: 0) {
            VStack(spacing: 0) {
                HorizontalDivider()

                PrimaryButton(.GiftCards.giftCardsNudgeConfirmButton, type: .large) {
                    onConfirm()
                }
                .appMargin()
                .padding(.vertical, .space.large)
                .accessibilityIdentifier("giftCardNudgeConfirmButton")
            }
            .background(.theme.background.content)
        }
        .accessibilityIdentifier("giftCardNudgeContainer")
    }

    private var giftCardHero: some View {
        GiftCardPreviewView(
            giftCard: giftCard,
            mode: .detail,
            showsStatus: false,
            accessibilityIdentifierPrefix: "giftCardNudge"
        )
    }

    private var headerSection: some View {
        VStack(alignment: .center, spacing: .space.small) {
            Text(.GiftCards.giftCardsNudgeTitle)
                .textStyle(.titleSmall)
                .foregroundStyle(.theme.text.default)
                .multilineTextAlignment(.center)
                .frame(maxWidth: .infinity)
                .accessibilityIdentifier("giftCardNudgeTitle")

            if let senderName = giftCard.senderName?.nilIfBlank() {
                Text(.GiftCards.giftCardsNudgeSubtitle(senderName))
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.default)
                    .multilineTextAlignment(.center)
                    .frame(maxWidth: .infinity)
                    .accessibilityIdentifier("giftCardNudgeSubtitle")
            }
        }
    }

    private var detailsPanel: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            if let message = giftCard.message?.nilIfBlank() {
                Text(message)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.default)
                    .multilineTextAlignment(.center)
                    .frame(maxWidth: .infinity)
                    .padding(.space.large)
                    .background(.theme.background.card)
                    .clipShape(
                        RoundedRectangle(
                            cornerRadius: .borderRadius.large
                        )
                    )
                    .accessibilityIdentifier("giftCardNudgeMessage")
            }

            if let amountText = giftCard.displayAmountWithCurrencyText {
                GiftCardNudgeDetailRow(
                    label: .GiftCards.giftCardsNudgeAmountLabel,
                    value: amountText,
                    accessibilityIdentifier: "giftCardNudgeAmount"
                )
            }

            if let expirationText = giftCard.displayExpirationDateText {
                GiftCardNudgeDetailRow(
                    label: .GiftCards.giftCardsNudgeExpirationLabel,
                    value: expirationText,
                    accessibilityIdentifier: "giftCardNudgeExpiration"
                )
            }
        }
        .padding(.space.large)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(.theme.background.base)
        .clipShape(
            RoundedRectangle(
                cornerRadius: .borderRadius.large
            )
        )
        .accessibilityIdentifier("giftCardNudgeDetailsPanel")
    }
}

private struct GiftCardNudgeDetailRow: View {
    let label: LocalizedStringResource
    let value: String
    let accessibilityIdentifier: String

    var body: some View {
        HStack(alignment: .firstTextBaseline) {
            Text(label)
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("\(accessibilityIdentifier)Label")

            Spacer(minLength: .space.large)

            Text(verbatim: value)
                .textStyle(.labelSmall)
                .foregroundStyle(.theme.text.default)
                .multilineTextAlignment(.trailing)
                .accessibilityIdentifier("\(accessibilityIdentifier)Value")
        }
    }
}

private extension GiftCard {
    var displayAmountWithCurrencyText: String? {
        guard let amount = displayBalanceAmountNumberText else { return nil }
        let currency = cardCurrency?.nilIfBlank() ?? "USD"
        return "$\(amount) \(currency)"
    }
}

#Preview("Promotional Gift Card Nudge", traits: .loyalty, .chinese) {
    GiftCardNudgeView(
        giftCard: GiftCard(
            cardType: .new,
            cardCurrency: "USD",
            cardCurrencyCode: "840",
            cardISO: "603628",
            cardStatus: .active,
            certificateBalance: 50,
            certificateExpirationDate: "2026-12-10",
            hasHoldNotLost: nil,
            isStoredValue: nil,
            message: "作为万豪旅享家计划的新会员，特为您准备了一份特别礼物",
            senderName: "鲤鱼",
            serialNumber: "260620914",
            cardSeen: false
        ),
        onConfirm: {}
    )
}

#Preview("General Gift Card Nudge", traits: .loyalty, .chinese) {
    GiftCardNudgeView(
        giftCard: GiftCard(
            cardType: .new,
            cardCurrency: "USD",
            cardCurrencyCode: nil,
            cardISO: nil,
            cardStatus: .active,
            certificateBalance: 150,
            certificateExpirationDate: nil,
            hasHoldNotLost: nil,
            isStoredValue: nil,
            message: "作为万豪旅享家计划的新会员，特为您准备了一份特别礼物",
            senderName: "李玉",
            serialNumber: "260620914",
            cardSeen: false
        ),
        onConfirm: {}
    )
}
