//
//  GiftCardsFAQSection.swift
//  Loyalty
//

import SwiftUI
import Common
import CommonUI
import CommonData

struct GiftCardsFAQSection: View {
    @Environment(LoyaltyEnvironment.self) private var loyaltyEnvironment
    @Environment(\.colorTheme) private var colorTheme
    @Environment(\.appConfig) private var appConfig
    @Environment(\.openURL) private var openURL

    @State private var expandedFAQIDs: Set<GiftCardFAQ.ID> = []
    @State private var giftCardFAQs: [GiftCardFAQ] = []
    @State private var hasLoadedGiftCardFAQs = false
    @State private var webURL: URL?

    var body: some View {
        VStack(alignment: .leading, spacing: SpaceToken.spaceLarge.size) {
            Text(.GiftCards.giftCardsFaqSectionTitle)
                .textStyle(.subtitleLarge)
                .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                .accessibilityIdentifier("giftCardsFaqSectionTitle")

            if hasLoadedGiftCardFAQs {
                if giftCardFAQs.isEmpty {
                    faqWebLinkRow
                } else {
                    faqAccordion
                }
            }
        }
        .accessibilityIdentifier("giftCardsFaqSection")
        .padding(.top, with: .spaceXLarge)
        .task {
            await loadGiftCardFAQs()
        }
        .sheet(item: $webURL) { url in
            WrappedWebView(url: url)
        }
    }

    private var faqAccordion: some View {
        VStack(spacing: 0) {
            ForEach(Array(giftCardFAQs.enumerated()), id: \.element.id) { index, faq in
                GiftCardsFAQRow(
                    faq: faq,
                    isExpanded: expandedFAQIDs.contains(faq.id),
                    onToggle: { toggle(faq) }
                )

                if index < giftCardFAQs.count - 1 {
                    HorizontalDivider()
                }
            }
        }
    }

    private var faqWebLinkRow: some View {
        Button(action: openGiftCardBrowsingURL) {
            HStack(alignment: .center, spacing: SpaceToken.spaceLarge.size) {
                Text(.Loyalty.loyaltyCardFaqButton)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                    .multilineTextAlignment(.leading)
                    .frame(maxWidth: .infinity, alignment: .leading)

                Image(icon: .system(type: .arrow_right))
                    .resizable()
                    .frame(width: 24, height: 24)
                    .foregroundStyle(colorTheme.iconColor.iconDefault.colorValue)
                    .accessibilityIdentifier("giftCardsFaqWebLinkChevron")
            }
            .contentShape(Rectangle())
            .padding(.vertical, SpaceToken.spaceLarge.size)
        }
        .buttonStyle(.plain)
        .trackInteractionAnalytics(for: .onTap) {
            LoyaltyAnalytics.GiftCardHomepage.faqCTA
        }
        .accessibilityIdentifier("giftCardsFaqWebLink")
    }

    private func loadGiftCardFAQs() async {
        guard !hasLoadedGiftCardFAQs else { return }
        giftCardFAQs = (try? await loyaltyEnvironment.fetchGiftCardFAQs()) ?? []
        hasLoadedGiftCardFAQs = true
    }

    private func toggle(_ faq: GiftCardFAQ) {
        withAnimation(.easeInOut(duration: 0.2)) {
            if expandedFAQIDs.contains(faq.id) {
                expandedFAQIDs.remove(faq.id)
            } else {
                expandedFAQIDs.insert(faq.id)
            }
        }
    }

    private func openGiftCardBrowsingURL() {
        let urlString = appConfig.link(for: .marriottGiftCardFAQUrl) ?? "https://help.marriott.com/s/article/purchase-marriott-gift-cards"
        guard let url = URL(string: urlString) else { return }
        if url.isWebURL {
            webURL = url
        } else {
            openURL(url)
        }
    }
}

private struct GiftCardsFAQRow: View {
    @Environment(\.colorTheme) private var colorTheme

    let faq: GiftCardFAQ
    let isExpanded: Bool
    let onToggle: () -> Void

    private var accessibilityIdentifierPrefix: String {
        "giftCardsFaq\(faq.order)"
    }

    var body: some View {
        VStack(alignment: .leading, spacing: SpaceToken.spaceLarge.size) {
            Button(action: onToggle) {
                HStack(alignment: .top, spacing: SpaceToken.spaceLarge.size) {
                    Text(faq.question)
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                        .multilineTextAlignment(.leading)
                        .frame(maxWidth: .infinity, alignment: .leading)

                    Image(icon: .system(type: isExpanded ? .minus : .plus))
                        .renderingMode(.template)
                        .resizable()
                        .scaledToFit()
                        .frame(width: 16, height: 16)
                        .foregroundStyle(colorTheme.iconColor.iconDefault.colorValue)
                        .accessibilityIdentifier("\(accessibilityIdentifierPrefix)ToggleIcon")
                }
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .trackInteractionAnalytics(for: .onTap) {
                LoyaltyAnalytics.GiftCardHomepage.faqCTA
            }
            .accessibilityIdentifier("\(accessibilityIdentifierPrefix)Question")

            if isExpanded {
                Text(faq.answer)
                    .textStyle(.bodySmall)
                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                    .multilineTextAlignment(.leading)
                    .fixedSize(horizontal: false, vertical: true)
                    .accessibilityIdentifier("\(accessibilityIdentifierPrefix)Answer")
            }
        }
        .padding(.vertical, SpaceToken.spaceLarge.size)
        .accessibilityIdentifier(accessibilityIdentifierPrefix)
    }
}

#Preview("Gift Cards FAQ", traits: .loyalty, .chinese) {
    ScrollView {
        GiftCardsFAQSection()
            .padding(.horizontal, SpaceToken.spaceXLarge.size)
            .padding(.vertical, SpaceToken.spaceLarge.size)
    }
}
