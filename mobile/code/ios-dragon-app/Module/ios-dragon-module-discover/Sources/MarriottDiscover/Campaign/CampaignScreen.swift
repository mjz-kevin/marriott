//
//  CampaignScreen.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/8/26.
//

import SwiftUI
import CommonUI
import Common

struct CampaignScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    @Environment(\.snackbar) var snackbar
    @Environment(\.openURL) var openURL
    @Environment(\.analytics) var tracker
    @State private var webURL: URL?
    
    let viewModel: CampaignScreenViewModel
    
    init(viewModel: CampaignScreenViewModel) {
        self.viewModel = viewModel
    }
    
    public var body: some View {
        ScrollView {
            LazyVStack(spacing: SpaceToken.spaceXLarge.size) {
                VStack(alignment: .leading, space: .spaceLarge) {
                    if let heroBanner = viewModel.campaign?.heroBanner {
                        carouselHeaderView(heroBanner)
                    }
                    
                    if let headline = viewModel.campaign?.headline {
                        Text(headline)
                            .lineLimit(2)
                            .textStyle(.subtitleLarge)
                            .foregroundStyle(.theme.text.default)
                    }
                    
                    if let bodyText = viewModel.campaign?.body {
                        Text(bodyText)
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.default)
                    }
                }

                if let cardSections = viewModel.campaign?.content {
                    ForEach(Array(cardSections.enumerated()), id: \.offset) { (_, cardSection) in
                        switch cardSection.type {
                        case .bannerCard:
                            bannerCardsSection(cardSection)
                        case .gridCard:
                            gridCardsSection(cardSection)
                        }
                    }
                }

                if let termsAndConditions = viewModel.campaign?.termsAndConditions, !termsAndConditions.isEmpty {
                    termsAndConditionsView(termsAndConditions)
                }
            }
        }
        .background(.theme.background.content)
        .safeAreaPadding(.bottom, .space.large)
        .safeAreaInset(edge: .bottom) {
            if let cta = viewModel.campaign?.callToAction, let copy = cta.copy {
                ctaButton(copy) {
                    if let destination = cta.destination {
                        openLink(destination)
                    }
                    tracker.track(event: DiscoverAnalytics.CampaignScreen.merchandising(lane: viewModel.service.mbox.rawValue,
                                                                                        tracking: cta.tracking,
                                                                                        position: 1, type: .click))
                }
            }
        }
        .overlay(alignment: .top) {
            if viewModel.isLoading {
                /// give a lager height than skeleton's required height for preventing skeleton to be compressed
                let height: CGFloat = 2000
                CampaignSkeletonView()
                    .frame(height: height, alignment: .top)
                    .background(.theme.background.content)
                    .transition(.opacity)
            }
        }
        .ignoresSafeArea(edges: .top)
        .overlay(alignment: .topTrailing) {
            CompactGeometryReader { proxy in
                SquareButton(icon: .system(type: .clear)) {
                    dismiss()
                }
                .safeAreaPadding(
                    .top,
                    /// adapt for different safearea cases
                    max(.space.large - proxy.safeAreaInsets.top, 0)
                )
            }
        }
        .safeAreaPadding(.horizontal, .space.large)
        .sheet(item: $webURL) { url in
            WrappedWebView(url: url, needDismiss: false)
        }
        .task {
            guard viewModel.campaign == nil else { return }
            do {
                try await viewModel.fetchData()
            } catch {
                snackbar.show(
                    message: "加载失败，请检查您的网络连接并重试。",
                    icon: .system(type: .information),
                    style: .error,
                    duration: .interactive,
                    actions: [.button(icon: .system(type: .clear))]
                )
            }
        }
        .onChange(of: viewModel.isLoading, { oldValue, newValue in
            guard newValue == false else { return }
            tracker.track(event: DiscoverAnalytics.CampaignScreen.merchandising(lane: viewModel.service.mbox.rawValue,
                                                                                tracking: viewModel.campaign?.tracking,
                                                                                position: 1, type: .load))
        })
        .trackViewAnalytics(for: .onAppear) {
            DiscoverAnalytics.CampaignScreen.screenViewed
        }
    }

    @ViewBuilder
    func carouselHeaderView(_ banners: [NativeCampainPageModel.HeroBanner]) -> some View {
        let carousel = LegacyCarousel(Array(banners.enumerated()), id: \.offset, scrollBehavior: .finite) { (_, banner) in
            AsyncImageView(url: banner.image)
        }
            .ignoresSafeArea(edges: .horizontal)
            .aspectRatio(1, contentMode: .fit)
            .colorTheme(colorTheme)
            .environment(\.carouselIndicatorsDisabled, true)
        
        if banners.count == 1 {
            carousel
        } else {
            carousel
                .padding(.bottom, with: .spaceXLarge)
                .carouselIndicators(.dots)
                .colorTheme(carouselIndicatorsColorTheme())
        }
    }
    
    func carouselIndicatorsColorTheme() -> Theme {
        var resultTheme: DefaultTheme = colorTheme as! DefaultTheme
        var defaultBackgroundColor = DefaultTheme.DefaultBackgroundColor()
        defaultBackgroundColor.actionBackgroundInverse = colorTheme.backgroundColor.actionBackground
        resultTheme.backgroundColor = defaultBackgroundColor
        return resultTheme
    }
    
    @ViewBuilder
    func bannerCardsSection(_ section: NativeCampainPageModel.Content) -> some View {
        LazyVStack(alignment: .leading, spacing: SpaceToken.spaceLarge.size) {
            if let sectionName = section.sectionName {
                Text(sectionName)
                    .lineLimit(1)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
            }
            if let cards = section.cards, !cards.isEmpty {
                ForEach(Array(cards.enumerated()), id: \.offset) { (offset, card) in
                    if case let .banner(bannerCard) = card {
                        DiscoverStandardLayeredCard(
                            tag: bannerCard.label?.localizedStringResource,
                            title: bannerCard.headline?.localizedStringResource,
                            bodyText: bannerCard.body?.localizedStringResource,
                            backgroundImageURL: bannerCard.image
                        )
                        .onTapGesture {
                            bannerCard.destination.map {
                                openLink($0)
                            }
                            tracker.track(event: DiscoverAnalytics.CampaignScreen.merchandising(lane: viewModel.service.mbox.rawValue,
                                                                                                tracking: bannerCard.tracking,
                                                                                                position: offset + 1, type: .click))
                        }
                        .environment(\.isStandardLayeredCardTagStickingEdge, false)
                        .environment(\.standardLayeredCardTitleStyle, .subtitleLarge)
                        .aspectRatio(343.0 / 156, contentMode: .fit)
                        .trackViewAnalytics(for: .onAppear) {
                            DiscoverAnalytics.CampaignScreen.merchandising(lane: viewModel.service.mbox.rawValue,
                                                                           tracking: bannerCard.tracking,
                                                                           position: offset + 1, type: .load)
                        }
                    }
                }
            }
        }
        .environment(\.isStandardLayeredCardTagStickingEdge, true)
    }
    
    @ViewBuilder
    func gridCardsSection(_ section: NativeCampainPageModel.Content) -> some View {
        LazyVStack(alignment: .leading, spacing: SpaceToken.spaceLarge.size) {
            if let sectionName = section.sectionName {
                Text(sectionName)
                    .lineLimit(1)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
            }
            
            if let cards = section.cards, !cards.isEmpty {
                LazyVGrid(
                    columns: [
                        GridItem(.flexible(minimum: 0, maximum: .infinity), spacing: .space.large),
                        GridItem(.flexible(minimum: 0, maximum: .infinity)),
                    ],
                    spacing: .space.large
                ) {
                    ForEach(Array(cards.enumerated()), id: \.offset) { (offset, card) in
                        if case let .grid(gridCard) = card {
                            SmallVerticalCardView(
                                imageURL: gridCard.image,
                                title: gridCard.headline?.localizedStringResource ?? "",
                            )
                            .environment(\.smallVerticalCardHeroAspectRatio, 164.0 / 120.0)
                            .environment(
                                \.smallVerticalCardViewTitleLineLimit,
                                 TextLineLimitation(number: 2, reservesSpace: true)
                            )
                            .onTapGesture {

                                gridCard.destination.map {
                                    openLink($0)
                                }
                                tracker.track(event: DiscoverAnalytics.CampaignScreen.merchandising(lane: viewModel.service.mbox.rawValue,
                                                                                                    tracking: gridCard.tracking,
                                                                                                    position: offset + 1, type: .click))
                            }.trackViewAnalytics(for: .onAppear) {
                                DiscoverAnalytics.CampaignScreen.merchandising(lane: viewModel.service.mbox.rawValue,
                                                                               tracking: gridCard.tracking,
                                                                               position: offset + 1, type: .load)
                            }
                        }
                    }
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .environment(\.smallHeroViewImageOverlayStyle, AnyShapeStyle(.clear))
    }
    
    @ViewBuilder
    func termsAndConditionsView(_ termsAndConditions: [NativeCampainPageModel.TermsAndCondition]) -> some View {
        VStack {
            ForEach(Array(termsAndConditions.enumerated()), id: \.offset) { (_, tnc) in
                if let headline = tnc.headline {
                    TertiaryButton(
                        LocalizedStringResource(stringLiteral: headline),
                        type: .rightIcon(icon: .system(type: .arrow_forward))
                    ) {
                        if let destination = tnc.destination {
                            openLink(destination)
                        }
                    }
                }
            }
        }
    }
    
    @ViewBuilder
    func ctaButton(_ copy: String, desination: (() -> Void)?) -> some View {
        VStack(space: .spaceLarge) {
            Rectangle()
                .foregroundStyle(.theme.uiElement.divider)
                .frame(height: 1)
                .ignoresSafeArea(edges: .horizontal)
            
            PrimaryButton(LocalizedStringResource(stringLiteral: copy)) {
                desination?()
            }
        }
        .safeAreaPadding(.horizontal, .space.large)
        .background(.theme.background.content)
    }

    private func openLink(_ url: URL) {
        if url.isWebURL {
            webURL = url
        } else {
            openURL(url)
        }
    }
}

#Preview {
    CampaignScreen(
        viewModel: .init(
            service: CampaignJSONContentService(mbox: .init(stringLiteral: ""), json: {
        #"""
        {
            "lineupItems": [
                {
                    "source": [
                        "InlineMarketingContent"
                    ],
                    "sourceContent": [
                        {
                            "ncpid": "DME4612",
                            "analyticsName": "Membersday0925",
                            "analyticsCategory": "loyalty",
                            "metaTags": "CN-Membersday0925",
                            "heroBanner": [                        
                                {
                                    "image": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/jw-shamj-family-by-jw-floor-38529:Square"
                                },
                                {
                                    "image": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/pdt-Destination-Marketing-HN-262390919355145:Square"
                                },
                                {
                                    "image": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/pdt-MCD-CAMPAIGN-MSB-565128185121222:Square"
                                },
                                {
                                    "image": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/GettyImages-1292478283:Square"
                                }
                            ],
                            "headline": "开遛有一套",
                            "body": "万豪旅享家诚邀全家出动！\n入住套房，宽敞空间，一套享受；\n多重餐饮礼遇，舌尖美味，为旅途充电；\n探索本地奇妙乐趣，享观展活动权益，赋予出行多元体验；\n丰富套餐，为全家出行助力。",
                            "content": [
                                {
                                    "type": "bannerCard",
                                    "sectionName": "精选套餐",
                                    "cards": [
                                        {
                                            "image": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/dm-static-renditions/wi/apec/hws/c/cxrwi/en_us/photo/limited/assets/wi-cxrwi-cxrwi-family-activit42635-38449-classic-hor.jpg",
                                            "headline": "套房连住两晚享八折",
                                            "body": "享更大空间，更多优惠",
                                            "label": "精选套餐",
                                            "destination": "marriottcn://mobile?fid=SR&m=NNGMC,NNGBR,KWLSI&altsearch=true",
                                            "analyticsName": "DemandGenSuite",
                                            "analyticsCategory": "shopping",
                                            "metaTags": "CN-DemandGenSuite"
                                        },
                                        {
                                            "image": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/SYXDB/syxdb-dining-0029-hor-clsc.jpg",
                                            "headline": "儿童入住免费用餐",
                                            "body": "12岁以下儿童入住可免费享用儿童套餐",
                                            "label": "",
                                            "destination": "marriottcn://mobile?fid=mbo&oid=off-118335",
                                            "analyticsName": "DemandGenKid",
                                            "analyticsCategory": "shopping",
                                            "metaTags": "CN-DemandGenKid"
                                        }
                                    ]
                                },
                                {
                                    "type": "gridCard",
                                    "sectionName": "灵感目的地",
                                    "cards": [
                                        {
                                            "image": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/pdt-Qingdao-Destination-441762734542592:Square",
                                            "headline": "青岛",
                                            "destination": "marriottcn://mobile?fid=SR&m=TAOMD,TAODM,TAOQF,TAOWI,TAOMC,TAOWQ,TNAJS,TNASR,TNASI",
                                            "analyticsName": "QingdaoHomeDestination0925",
                                            "analyticsCategory": "booking",
                                            "metaTags": "CN-QingdaoHomeDestination0925"
                                        },
                                        {
                                            "image": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/-wuhov-wuhan-yellow-crane-tower-22563:Square",
                                            "headline": "武汉aksdjfalsjdflajdsfljasldfj",
                                            "destination": "marriottcn://mobile?fid=SR&m=WUHWS,WUHWI,WUHHK,WUHBR,WUHOV,WUHFP,WUHWW,WUHMW",
                                            "analyticsName": "WuhanHomeDestination0925",
                                            "analyticsCategory": "booking",
                                            "metaTags": "CN-WuhanHomeDestination0925"
                                        }
                                    ]
                                }
                            ],
                            "termsAndConditions": [
                                {
                                    "headline": "阅读活动条款",
                                    "destination": "https://www.marriott.com.cn/marriott-brands/portfolio/playfulgetaway.mi"
                                },
                                {
                                    "headline": "",
                                    "destination": ""
                                }
                            ],
                            "callToAction": {
                                "copy": "立即查看",
                                "destination": "marriottcn://mobile?fid=SR&ct=Shanghai"
                            },
                            "offerExpirationDate": "2025-09-30T11:59:00+08:00"
                        }
                    ]
                }
            ]
        }
        """#
    }, ncpid: "DME4612")
        )
    )
}

