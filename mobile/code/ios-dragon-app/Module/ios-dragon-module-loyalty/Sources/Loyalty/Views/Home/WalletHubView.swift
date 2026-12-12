//
//  WalletHubView.swift
//  Loyalty
//
//  Created by mhou516 on 2026/4/28.
//

import SwiftUI
import Common
import CommonData
import CommonUI
import MBoxes

struct WalletHubView: View {
    @Environment(LoyaltyEnvironment.self) private var loyaltyEnvironment
    @Environment(\.locale) private var locale
    @Environment(\.appConfig) private var appConfig
    @Environment(\.openURL) private var openURL
    @Environment(\.analytics) private var analytics
    
    enum Constants {
        static let titleRowIconWidthHeight: CGFloat = 20
        static let walletCardLimitLine: Int = 1
        static let walletSectionDividerHeight: CGFloat = 54
        static let walletCardCornerRadius = BorderStyleModifier.BorderRadius.borderRadiusLarge.radius
    }

    @State private var showPointsExpirationSheet = false
    @State private var cobrandModel: CobrandModel?
    @State private var webURL: URL?

    private var totalPoints: Int {
        loyaltyEnvironment.totalPoints
    }

    private var pointsExpirationDate: Date? {
        loyaltyEnvironment.pointsExpirationDate
    }

    private var rewardsCount: Int {
        loyaltyEnvironment.guestInformation?.loyaltyInformation.awardsCount ?? 0
    }

    private var awardStatusTag: WalletAwardStatusTag? {
        loyaltyEnvironment.walletAwardStatusTag
    }

    private var giftCardWalletSummary: GiftCardWalletSummary {
        loyaltyEnvironment.giftCardWalletSummary
    }

    private var giftCardCount: Int {
        giftCardWalletSummary.totalCount
    }

    private var giftCardStatusTag: WalletAwardStatusTag? {
        if loyaltyEnvironment.hasNewGiftCards {
            return .new
        }
        
        if giftCardWalletSummary.expiringSoonCount > 0 {
            return .expiringSoon
        }
        
        return nil
    }

    private var showsPointsExpiration: Bool {
        totalPoints > 0 && pointsExpirationDate != nil && !loyaltyEnvironment.hasAchievedLifetimeLevel
    }

    var body: some View {
        StandardCard(cardType: .type3) {
            VStack(alignment: .leading, spacing: .space.demiXLarge) {
                titleRow
                walletCard
                actionCards
                if let cobrandModel {
                    CreditCardSmallView(
                        imageURL: cobrandModel.imageURL,
                        headlineTitle: cobrandModel.headlineText ?? "",
                        caption: cobrandModel.bodyText,
                        vertical: true
                    ) {
                        analytics.track(event: LoyaltyAnalytics.AccountLanding.coBrandCardPlacementCTA)
                        if let destination = cobrandModel.destinationURL.flatMap(URL.init(string:)) {
                            openLink(destination)
                        }
                    }
                    .tint(loyaltyEnvironment.currentTier?.tintColor())
                    .accessibilityIdentifier("creditCardSmallView")
                }
            }
            .padding(.space.xLarge)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(.theme.background.card)
        }
        .accessibilityIdentifier("walletHubView")
        .task {
            guard cobrandModel == nil else { return }
            cobrandModel = try? await loyaltyEnvironment.delegate?.cobrand(
                Mbox.Name.CNAPP_AccountLoyaltyCoBrand,
                mboxParameters: [:],
                prequalFilter: CobrandModel.PrequalFilter.nonrespath
            )
        }
        .sheet(isPresented: $showPointsExpirationSheet) {
            NavigationStack {
                if let pointsExpirationDate {
                    PointsExpirationTooltipView(validUntil: pointsExpirationDate)
                } else {
                    EmptyView()
                }
            }
        }
        .sheet(item: $webURL) { url in
            WrappedWebView(url: url)
        }
    }

    private var titleRow: some View {
        HStack(alignment: .center, spacing: .space.medium) {
            Image.icon(.loyalty(type: .points_wallet))
                .renderingMode(.template)
                .resizable()
                .scaledToFit()
                .frame(width: Constants.titleRowIconWidthHeight, height: Constants.titleRowIconWidthHeight)
                .foregroundStyle(.theme.text.default)

            Text(.Loyalty.walletHubSectionTitle)
                .textStyle(.subtitleLarge)
                .foregroundStyle(.theme.text.default)
        }
    }

    private var walletCard: some View {
        StandardCard(cardType: .type1) {
            VStack(spacing: .zero) {
                HStack(alignment: .walletHubPointsValue, spacing: .space.large) {
                    VStack(alignment: .leading, spacing: .space.small) {
                        HStack(alignment: .center, spacing: .space.small) {
                            Text(.Loyalty.walletHubPointsLabel)
                                .textStyle(.subtitleSmall)
                                .foregroundStyle(.theme.text.default)
                                .accessibilityIdentifier("totalPointsLabel")

                            if showsPointsExpiration, let pointsExpirationDate {
                                Button {
                                    showPointsExpirationSheet.toggle()
                                } label: {
                                    HStack(alignment: .center, spacing: .space.small) {
                                        Text(.Loyalty.walletHubPointsExpiration(pointsExpirationDate.formattedLongStyle(for: locale)))
                                            .textStyle(.bodySmall)
                                            .foregroundStyle(.theme.text.alternate)
                                            .lineLimit(Constants.walletCardLimitLine)
                                            .minimumScaleFactor(0.75)
                                            .allowsTightening(true)
                                        Image.icon(.system(type: .information))
                                            .renderingMode(.template)
                                            .resizable()
                                            .scaledToFit()
                                            .frame(width: .spaceRole.iconSmall, height: .spaceRole.iconSmall)
                                            .foregroundStyle(.theme.text.alternate)
                                    }
                                }
                                .buttonStyle(.plain)
                                .accessibilityIdentifier("validityDate")
                            }
                        }

                        Text(totalPoints.stringValue)
                            .textStyle(.priceActive)
                            .foregroundStyle(.theme.text.default)
                            .lineLimit(Constants.walletCardLimitLine)
                            .minimumScaleFactor(0.6)
                            .alignmentGuide(.walletHubPointsValue) { dimensions in
                                dimensions[VerticalAlignment.center]
                            }
                            .accessibilityIdentifier("totalPoints")
                    }

                    Spacer(minLength: 0)

                    NavigationLink(value: AccountRootNavigation.accountActivity) {
                        HStack(alignment: .center, spacing: .space.small) {
                            Text(.Loyalty.walletHubAccountActivity)
                                .textStyle(.buttonSmall)
                            Image(icon: .system(type: .arrow_right))
                                .renderingMode(.template)
                                .resizable()
                                .scaledToFit()
                                .frame(width: .spaceRole.iconSmall, height: .spaceRole.iconSmall)
                        }
                        .foregroundStyle(.theme.text.default)
                    }
                    .buttonStyle(.plain)
                    .trackInteractionAnalytics(for: .onTap) {
                        LoyaltyAnalytics.AccountLanding.walletAccountActivityCTA
                    }
                    .alignmentGuide(.walletHubPointsValue) { dimensions in
                        dimensions[VerticalAlignment.center]
                    }
                    .accessibilityIdentifier("walletHubAccountActivityButton")
                }
                .padding(SpaceToken.spaceLarge.size)
                .background(
                    (loyaltyEnvironment.currentTier ?? .member).bannerGradient().opacity(0.1),
                    in: UnevenRoundedRectangle(
                        topLeadingRadius: Constants.walletCardCornerRadius,
                        bottomLeadingRadius: 0,
                        bottomTrailingRadius: 0,
                        topTrailingRadius: Constants.walletCardCornerRadius
                    )
                )
                
                HorizontalDivider()
                
                HStack(spacing: 0) {
                    Button {
                        loyaltyEnvironment.navigationControl.push(AccountRootNavigation.rewards)
                    } label: {
                        WalletHubStatView(
                            title: .Loyalty.walletHubRewardsLabel,
                            value: rewardsCount,
                            accessibilityPrefix: "walletHubRewards",
                            statusTag: awardStatusTag
                        )
                        .padding(SpaceToken.spaceLarge.size)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .contentShape(Rectangle())
                    .trackInteractionAnalytics(for: .onTap) {
                        LoyaltyAnalytics.AccountLanding.walletAwardsCTA
                    }
                    
                    VerticalDivider()
                        .frame(height: Constants.walletSectionDividerHeight)
                    Button {
                        loyaltyEnvironment.navigateToGiftCards(true)
                    } label: {
                        WalletHubStatView(
                            title: .Loyalty.walletHubGiftCardsLabel,
                            value: giftCardCount,
                            accessibilityPrefix: "walletHubGiftCards",
                            leadingInset: SpaceToken.spaceLarge.size,
                            statusTag: giftCardStatusTag
                        )
                        .padding(.vertical, SpaceToken.spaceLarge.size)
                        .padding(.trailing, SpaceToken.spaceLarge.size)
                    }
                }

                HorizontalDivider()

                NavigationLink(value: MyProfileNavigation.wallet) {
                    HStack(alignment: .center, spacing: .space.small) {
                        Spacer()
                        Text(.Loyalty.walletHubViewWallet)
                            .textStyle(.buttonSmall)
                        Image(icon: .system(type: .arrow_right))
                            .renderingMode(.template)
                            .resizable()
                            .scaledToFit()
                            .frame(width: .spaceRole.iconSmall, height: .spaceRole.iconSmall)
                        Spacer()
                    }
                    .foregroundStyle(.theme.text.default)
                    .padding(.vertical, .space.large)
                }
                .buttonStyle(.plain)
                .trackInteractionAnalytics(for: .onTap) {
                    LoyaltyAnalytics.AccountLanding.walletViewWalletCTA
                }
                .accessibilityIdentifier("walletHubViewWalletButton")
            }
        }
        .accessibilityIdentifier("walletHubCard")
    }

    private var actionCards: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            LazyHStack(alignment: .top, spacing: .space.large) {
                ForEach(WalletHubAction.allCases, id: \.self) { action in
                    Button {
                        guard let url = action.url(from: appConfig) else { return }
                        openLink(url)
                    } label: {
                        WalletHubActionCard(action: action)
                    }
                    .buttonStyle(.plain)
                    .trackInteractionAnalytics(for: .onTap) {
                        action.analyticsEvent
                    }
                    .accessibilityIdentifier(action.accessibilityIdentifier)
                }
            }
            .scrollTargetLayout()
            .padding(.vertical, .space.small)
            .padding(.horizontal, .space.xLarge)
        }
        .scrollTargetBehavior(.viewAligned)
        .scrollClipDisabled()
        .scrollIndicators(.hidden)
        .background(.clear)
        .padding(.horizontal, -.space.xLarge)
    }

    private func openLink(_ url: URL) {
        if url.isWebURL {
            webURL = url
        } else {
            openURL(url)
        }
    }
}

private enum WalletHubAction: CaseIterable, Hashable {
    case redeemPoints
    case earnPoints
    case buyPoints
    case giftPoints

    var appLinkName: AppLinkName {
        switch self {
        case .redeemPoints: .pointCentralRedeemPointsUrl
        case .earnPoints: .pointCentralEarnPointsUrl
        case .buyPoints: .pointsProgramBuyPointsForWallet
        case .giftPoints: .pointsProgramGiftPointsForWallet
        }
    }

    func url(from appConfig: AppConfiguration) -> URL? {
        switch self {
        case .redeemPoints: Deeplink.redeem
        case .earnPoints: Deeplink.earn
        case .buyPoints, .giftPoints: appConfig.link(for: appLinkName).flatMap(URL.init(string:))
        }
        
    }

    var title: LocalizedStringResource {
        switch self {
        case .redeemPoints: .Loyalty.walletHubRedeemPointsTitle
        case .earnPoints: .Loyalty.walletHubEarnPointsTitle
        case .buyPoints: .Loyalty.walletHubBuyPointsTitle
        case .giftPoints: .Loyalty.walletHubGiftPointsTitle
        }
    }

    var subtitle: LocalizedStringResource {
        switch self {
        case .redeemPoints: .Loyalty.walletHubRedeemSubtitle
        case .earnPoints: .Loyalty.walletHubEarnSubtitle
        case .buyPoints: .Loyalty.walletHubBuyPointsSubtitle
        case .giftPoints: .Loyalty.walletHubGiftPointsSubtitle
        }
    }

    var icon: Icon {
        switch self {
        case .redeemPoints: .hospitality(type: .gift)
        case .earnPoints: .loyalty(type: .more_points_on_stays)
        case .buyPoints: .loyalty(type: .buy_points)
        case .giftPoints: .loyalty(type: .gift_points)
        }
    }

    var analyticsEvent: AnalyticsEvent {
        switch self {
        case .redeemPoints: LoyaltyAnalytics.AccountLanding.walletRedeemPointsCTA
        case .earnPoints: LoyaltyAnalytics.AccountLanding.walletEarnPointsCTA
        case .buyPoints: LoyaltyAnalytics.AccountLanding.walletBuyPointsCTA
        case .giftPoints: LoyaltyAnalytics.AccountLanding.walletBuyAndGiftPointsCTA
        }
    }

    var accessibilityIdentifier: String {
        switch self {
        case .redeemPoints: "walletHubRedeemPointsButton"
        case .earnPoints: "walletHubEarnPointsButton"
        case .buyPoints: "walletHubBuyPointsButton"
        case .giftPoints: "walletHubGiftPointsButton"
        }
    }
}

private extension VerticalAlignment {
    private struct WalletHubPointsValueAlignment: AlignmentID {
        static func defaultValue(in dimensions: ViewDimensions) -> CGFloat {
            dimensions[VerticalAlignment.center]
        }
    }

    static let walletHubPointsValue = VerticalAlignment(WalletHubPointsValueAlignment.self)
}

private struct WalletHubStatView: View {
    let title: LocalizedStringResource
    let value: Int
    let accessibilityPrefix: String
    var leadingInset: CGFloat = 0
    var statusTag: WalletAwardStatusTag? = nil

    var body: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            Text(title)
                .textStyle(.subtitleSmall)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("\(accessibilityPrefix)Label")

            Text(value.stringValue)
                .textStyle(.priceActive)
                .foregroundStyle(.theme.text.default)
                .lineLimit(1)
                .minimumScaleFactor(0.7)
                .accessibilityIdentifier("\(accessibilityPrefix)Value")
        }
        .padding(.leading, leadingInset)
        .frame(maxWidth: .infinity, alignment: .leading)
        .overlay(alignment: .topLeading) {
            if let statusTag {
                WalletAwardStatusTagView(status: statusTag, accessibilityPrefix: accessibilityPrefix)
                    .offset(x: leadingInset - .space.medium, y: -25)
            }
        }
    }
}

private struct WalletHubActionCard: View {
    @Environment(LoyaltyEnvironment.self) private var loyaltyEnvironment
    @Environment(\.colorTheme) private var colorTheme

    enum Constants {
        static let actionCardWidth: CGFloat = 151
        static let actionCardHeight: CGFloat = 100
        static let textLimitLine: Int = 2
        static let iconOpacity: CGFloat = 0.5
    }
    let action: WalletHubAction

    var body: some View {
        StandardCard(cardType: .type2) {
            VStack(alignment: .leading, spacing: .zero) {
                HStack {
                    Spacer()
                    Image(icon: action.icon)
                        .renderingMode(.template)
                        .resizable()
                        .scaledToFit()
                        .frame(width: .spaceRole.iconSmall + .spaceRole.iconDefault, height: .spaceRole.iconSmall + .spaceRole.iconDefault)
                        .foregroundStyle((loyaltyEnvironment.currentTier ?? .member).iconColor(in: colorTheme).opacity(Constants.iconOpacity))
                }

                Spacer(minLength: .zero)

                VStack(alignment: .leading, spacing: .space.small) {
                    Text(action.title)
                        .textStyle(.subtitleSmall)
                        .foregroundStyle(.theme.text.default)
                        .multilineTextAlignment(.leading)
                        .lineLimit(Constants.textLimitLine)

                    Text(action.subtitle)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                        .multilineTextAlignment(.leading)
                        .lineLimit(Constants.textLimitLine)
                }
            }
            .padding(.space.large)
            .frame(width: Constants.actionCardWidth, height: Constants.actionCardHeight, alignment: .leading)
            .background(.theme.background.card)
        }
    }
}
