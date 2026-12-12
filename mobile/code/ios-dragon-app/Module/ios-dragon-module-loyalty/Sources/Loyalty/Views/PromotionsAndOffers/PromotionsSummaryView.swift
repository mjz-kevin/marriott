//
//  PromotionsSummaryView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/14/24.
//

import SwiftUI
import CommonData
import CommonUI
import MBoxes
import Common

struct PromotionsSummaryView: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnviroment
    @Environment(\.analytics) var analytics
    @State var moreExperiences: [MoreExperiencesItem]?

    private enum Constants {
        static let sectionHorizontalPadding = SpaceToken.appMargin.size
        static let sectionTopPadding = SpaceToken.demiXLarge.size
        static let sectionBottomPadding = SpaceToken.spaceXLarge.size
        static let dividerSpacing = SpaceToken.spaceLarge.size
        static let accountHubPageName = LoyaltyAnalytics.AccountLanding.screenViewed.pageName
        static let merchandisingLane = LoyaltyMBoxName.moreExperiences.name.rawValue
    }

    private var hasPromotionContent: Bool {
        let promotionModel = loyaltyEnviroment.promotionsModel
        return !(promotionModel?.newPromotions ?? []).isEmpty
            || !(promotionModel?.registeredPromotions ?? []).isEmpty
    }

    private var hasMoreExperiencesContent: Bool {
        guard let moreExperiences else { return false }
        return !moreExperiences.isEmpty
    }

    private var shouldShowDivider: Bool {
        hasPromotionContent && hasMoreExperiencesContent
    }
    
    var body: some View {
        StandardCard(cardType: .type3) {
            VStack(alignment: .leading) {
                PromotionsAndOffersScreen(isHomeScreen: true)
                
                if let moreExperiences, hasMoreExperiencesContent {
                    if shouldShowDivider {
                        Divider()
                            .padding(.vertical, Constants.dividerSpacing)
                    }

                    ScrollableHStack(type: .fullWidthResponsive(margin: Constants.sectionHorizontalPadding)) {
                        ForEach(Array(moreExperiences.enumerated()), id: \.offset) { offset, item in
                            MoreExpiriencesTileCard(item: item) {
                                analytics.track(
                                    event: LoyaltyAnalytics.Content.merchandising(
                                        pageName: Constants.accountHubPageName,
                                        lane: Constants.merchandisingLane,
                                        tracking: item.tracking,
                                        position: offset + 1,
                                        type: .click
                                    )
                                )
                            }
                            .containerRelativeFrame(.horizontal)
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("imageTileCard2")
                            .trackViewAnalytics(for: .onAppear) {
                                LoyaltyAnalytics.Content.merchandising(
                                    pageName: Constants.accountHubPageName,
                                    lane: Constants.merchandisingLane,
                                    tracking: item.tracking,
                                    position: offset + 1,
                                    type: .load
                                )
                            }
                        }
                    }
                }
            }
            .safeAreaPadding(.horizontal, Constants.sectionHorizontalPadding)
            .padding(.top, Constants.sectionTopPadding)
            .padding(.bottom, Constants.sectionBottomPadding)
        }
        .task {
            moreExperiences = try? await loyaltyEnviroment.contentService.fetchMoreExperiences()
        }
    }

    struct Localizable {
        static var newPromotionTagTitle: LocalizedStringResource {
            .init(
                "home_overlay_new_promotion",
                defaultValue: "New Promotion",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "New Promotion - styled overlay label"
            )
        }
    }
}

struct BonvoyImageTileCard<Content: View>: View {
    @Environment(\.colorTheme) var colorTheme
    
    var bottomLeading: () -> Content
    
    var body: some View {
        Image("Preview/Golf", bundle: .module)
            .resizable()
            .scaledToFill()
            .frame(height: 187)
            .shadeImageOverlay()
            .containerRelativeFrame(.horizontal)
            .clipShape(RoundedRectangle(cornerRadius: 10))
            .shadow(type: .shadow05)
            .overlay(alignment: .bottomLeading) { bottomLeading() }
            .foregroundStyle(colorTheme.textColor.defaultTextInverse.colorValue)
            .padding(.vertical, 20)
    }
}


struct MoreExpiriencesTileCard: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.openURL) var openURL
    @State private var webURL: URL?

    var item: MoreExperiencesItem
    var onTap: (() -> Void)?

    var body: some View {
        Button(action: {
            onTap?()
            if let url = item.destinationURL {
                openLink(url)
            }
        }, label: {
            AsyncImageView(url: item.imageURL)
                .frame(height: 184)
                .shadeImageOverlay()
                .accessibilityIdentifier("imageTile")
                .overlay(alignment: .topLeading) {
                    if let tag = tagLabel {
                        HStack(alignment: .center, space: .spaceMedium) {
                            if let icon = tagIcon {
                                Image.icon(icon, size: .extraSmall, color: .defaultInverse)
                            }
                            Text(tag)
                                .textStyle(.bodyExtraSmall)
                                .foregroundStyle(.theme.text.defaultInverse)
                        }
                        .padding(with: .spaceMedium)
                        .backgroundStyle(.theme.solidOverlay.solid)
                        .clipShape(RoundedRectangle(cornerRadius: 8))
                    }
                }
                .overlay(alignment: .bottomLeading) {
                    VStack(alignment: .leading, space: .spaceSmall) {
                        if let headline = item.headlineText {
                            Text(headline)
                                .textStyle(.subtitleExtraLarge)
                                .fontWeight(.medium)
                                .accessibilityIdentifier("imageSubtitle")
                        }
                        if let body = item.bodyText {
                            Text(body)
                                .textStyle(.bodySmall)
                                .accessibilityIdentifier("imageBody")
                        }
                        if let cta = item.callToActionText, !cta.isEmpty {
                            HStack(spacing: 0) {
                                Text(cta)
                                    .textStyle(.buttonSmall)
                                Image(icon: .system(type: .arrow_right))
                                    .resizable()
                                    .frame(width: .space.large, height: .space.large)
                            }
                            .accessibilityIdentifier("imageCTA")
                        }
                    }
                    .foregroundStyle(colorTheme.textColor.defaultTextInverse.colorValue)
                    .padding()
                }
        })
        .sheet(item: $webURL) { url in
            WrappedWebView(url: url)
        }
    }
    
    private func openLink(_ url: URL) {
        if url.isWebURL {
            webURL = url
        } else {
            openURL(url)
        }
    }
    
    private var tagIcon: Icon? {
        switch item.offerTag {
        case "newPromotion":
            return Icon.hospitality(type: .promotion_achieved)
        case "memberExclusive":
            return Icon.system(type: .lock)
        case "limitedTimeOffer":
            return Icon.hospitality(type: .alarm)
        default:
            return nil
        }
    }
    
    private var tagLabel: LocalizedStringResource? {
        switch item.offerTag {
        case "newPromotion":
            return .Loyalty.promotionsMoreExpierencesTagNewPromotion
        case "memberExclusive":
            return .Loyalty.promotionsMoreExpierencesTagMemberExclusive
        case "limitedTimeOffer":
            return .Loyalty.promotionsMoreExpierencesTagLimitedTimeOffer
        default:
            return nil
        }
    }
}

#Preview(traits: .loyalty, .chinese, .wishlist) {
    ScrollView {
        PromotionsSummaryView()
    }
}


#Preview("More Experiences", traits: .loyalty, .chinese, .wishlist) {
    VStack {
        MoreExpiriencesTileCard(item: MoreExperiencesItem(
            headlineText: "这一刻，恰如其分",
            bodyText: "享低至8折餐饮优惠并赚取积分",
            imageURL: URL(string: AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/jw-shajw-hotel-exterior-26855:Classic-Hor"),
            destinationURL: URL(string: "https://www.marriott.com"),
            offerTag: "newPromotion"
        ))
    }
}
