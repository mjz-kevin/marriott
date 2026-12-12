//
//  NativeContentView.swift
//  MarriottDiscover
//
//  Created by layne on 2026/4/5.
//

import Foundation
import SwiftUI
import CommonUI

struct NativeContent: DiscoverContent {
    
    struct Section {
        let icon: URL?
        let title: String
        let subtitle: String?
        let components: [NativeContentComponent]
        let tracking: LoyaltySubPageModel.Tracking?
    }
    
    enum ComponentType: String {
        case largeCard
        case horizontalCard
        case themedCard
        case verticalCard
        case quickActionCard
        case cobrand
    }

    let type: ContentType = .native
    var title: String
    let contentId: String?
    let pageName: String?
    var sections: [Section]
    var moreOptions: MoreOptionsModel?
    let bottomSheet: BottomSheet.Model?
}

struct NativeContentView: View {
    let sections: [NativeContent.Section]
    let moreOptionsModel: MoreOptionsModel?
    let isActive: Bool

    var body: some View {
        VStack(spacing: 0) {
            VStack(spacing: .space.xLarge) {
                ForEach(Array(sections.enumerated()), id: \.offset) { index, section in
                    SectionView(section: section, index: index)
                        .background {
                            if isActive {
                                sectionMinYObserver(index)
                                nextSectionAnchor(index)
                            }
                        }
                }
            }
            .padding(.top, .space.large)
            .padding(.bottom, .space.xLarge)
            .frame(maxWidth: .infinity, alignment: .top)
            .background {
                Color.theme.background.content
                    .shadow(type: .shadow02)
            }
            .zIndex(1)
            
            if let moreOptionsModel {
                MoreOptionsListView(model: moreOptionsModel)
                    .padding(.vertical, .space.large)
                    .background(.theme.background.base)
            }
        }
        .environment(\.nativeContentIsActive, isActive)
    }
    
    private func nextSectionAnchor(_ index: Int) -> some View {
        VStack {
            Spacer()
            Rectangle()
                .fill(.clear)
                .frame(height: 1)
                .id(LoyaltyView.sectionID(index + 1))
            Spacer()
                .frame(height: LoyaltyView.Constants.stickyHeaderHeight - .space.large)
        }
    }
    
    private func sectionMinYObserver(_ index: Int) -> some View {
        GeometryReader { geo in
            Color.clear.preference(
                key: LoyaltySectionMinYPreferenceKey.self,
                value: [index: geo.frame(in: .named(LoyaltyView.Constants.coordinateSpace)).minY]
            )
        }
    }
}

private struct SectionView: View {
    let section: NativeContent.Section
    let index: Int
    private var components: [NativeContentComponent] {
        section.components
    }
    
    var body: some View {
        VStack(spacing: .space.demiXLarge) {
            header
            ForEach(Array(components.enumerated()), id: \.offset) { index, component in
                switch component {
                case let largeCard as LargeCardSection:
                    LargeCardCarousel(section: largeCard)
                        .componentHeader(header: largeCard.header, index: index)
                        .trackMerchandisingLoad(tracking: largeCard.tracking, position: index + 1)

                case let horizontalCard as HorizontalCardSection:
                    HideableHorizontalCardCarousel(section: horizontalCard, index: index)

                case let themedCard as ThemedCardSection:
                    ThemedCardCarousel(section: themedCard)
                        .componentHeader(header: themedCard.header, index: index)
                        .trackMerchandisingLoad(tracking: themedCard.tracking, position: index + 1)

                case let verticalCard as VerticalCardSection:
                    VerticalCardCarousel(section: verticalCard)
                        .componentHeader(header: verticalCard.header, index: index)
                        .trackMerchandisingLoad(tracking: verticalCard.tracking, position: index + 1)

                case let quickActionCard as QuickActionCardSection:
                    QuickActionCardListView(section: quickActionCard)
                        .componentHeader(header: quickActionCard.header, index: index)
                        .trackMerchandisingLoad(tracking: quickActionCard.tracking, position: index + 1)

                case let cobrandCard as CobrandCard:
                    CobrandCardView(model: cobrandCard, index: index)
                        .componentHeader(header: cobrandCard.header, index: index)
                        .trackMerchandisingLoad(tracking: cobrandCard.tracking, position: index + 1)

                default: EmptyView()
                }
            }
        }
        .padding(.horizontal, .space.xLarge)
        .trackMerchandisingLoad(tracking: section.tracking, position: index + 1)
    }
    
    private var header: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            HStack(alignment: .center, spacing: .space.medium) {
                DiscoverImageView(url: section.icon) { phase in
                    switch phase {
                    case .success(let image):
                        image
                            .resizable()
                            .renderingMode(.template)
                            .aspectRatio(contentMode: .fill)
                    default:
                        SkeletonImage()
                    }
                }
                .frame(width: .space.demiXLarge, height: .space.demiXLarge)

                Text(section.title)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .textStyle(.subtitleExtraLarge)

            if let subtitle = section.subtitle, !subtitle.isEmpty {
                Text(subtitle)
                    .textStyle(.bodySmall)
            }
        }
    }
}

private struct HideableHorizontalCardCarousel: View {
    let section: HorizontalCardSection
    let index: Int
    @State private var isHidden = false

    var body: some View {
        Group {
            if !isHidden {
                HorizontalCardCarousel(section: section, isHidden: $isHidden)
                    .componentHeader(header: section.header, index: index)
                    .trackMerchandisingLoad(tracking: section.tracking, position: index + 1)
            }
        }
        .onChange(of: section.models.map(\.code)) { _ in
            isHidden = false
        }
    }
}

private struct ComponentHeaderModifier: ViewModifier {
    @Environment(\.openURL) var openURL
    @Environment(\.analytics) var tracker
    @Environment(\.trackedPageName) var pageName
    let header: ComponentHeader?
    let index: Int

    func body(content: Content) -> some View {
        if let title = header?.title, !title.isEmpty {
            VStack(spacing: .space.large) {
                headerView(title: title, cta: header?.cta, ctaUrl: header?.ctaUrl)
                content
            }
        } else {
            content
        }
    }
    
    private func headerView(title: String, cta: String?, ctaUrl: URL?) -> some View {
        HStack(spacing: 0) {
            Text(title)
                .textStyle(.subtitleSmall)
            Spacer()
            if let cta {
                HStack(spacing: .space.small) {
                    Text(cta)
                        .textStyle(.buttonSmall)
                    Image(icon: .system(type: .arrow_forward))
                        .resizable()
                        .frame(width: .space.large, height: .space.large)
                }
                .contentShape(Rectangle())
                .onTapGesture {
                    if let ctaUrl {
                        openURL(ctaUrl)
                    }
                    trackMerchandisingClick()
                }
            }
        }
    }
    
    private func trackMerchandisingClick() {
        tracker.track(event: DiscoverAnalytics.Loyalty.merchandising(
            pageName: pageName,
            lane: header?.tracking?.lane,
            tracking: .init(
                analyticsName: header?.tracking?.msg,
                analyticsCategory: header?.tracking?.type,
                metaTags: nil),
            position: index + 1,
            type: .click
        ))
    }
}

extension View {
    fileprivate func componentHeader(header: ComponentHeader?, index: Int) -> some View {
        modifier(ComponentHeaderModifier(header: header, index: index))
    }
}

extension EnvironmentValues {
    @Entry var nativeContentIsActive: Bool = false
}

#Preview("NativeContentComponent", traits: .discover) {
    ScrollView {
        NativeContentView(sections: [
            .init(
                icon: LoyaltySubPageModel.commonIcon,
                title: "酒店",
                subtitle: "探索在30余个酒店品牌及超过10,000个全球目的地兑换积分与奖励的方式。",
                components: [
                    LargeCardSection(header: nil, models: [LargeCard(title: "title", image: nil, destination: nil, tracking: nil)], tracking: nil),
                    HorizontalCardSection(header: nil, models: [.init(code: "SHAJW", tracking: nil), .init(code: "MFMJW", tracking: nil)], tracking: nil),
                    ThemedCardSection(header: nil, models: [
                        ThemedCard(
                            style: .white,
                            title: "会员权益全盘点",
                            subTitle: "花式玩转万豪旅享家积分",
                        )
                    ], tracking: nil),
                    VerticalCardSection(header: nil, models: [
                        VerticalCard(
                            title: "购买积分1",
                            subTitle: "使用积分1",
                            image: LoyaltySubPageModel.commonImages[0],
                            destination: "marriottcn://mobile?fid=sr&m=SHAJW".toUrl(),
                            tagIcon: nil,
                            tagTitle: "标签1",
                            tracking: nil
                        ),
                        VerticalCard(
                            title: "购买积分2",
                            subTitle: "使用积分2",
                            image: LoyaltySubPageModel.commonImages[0],
                            destination: "marriottcn://mobile?fid=sr&m=SHAJW".toUrl(),
                            tagIcon: nil,
                            tagTitle: "标签2",
                            tracking: nil
                        ),
                        VerticalCard(
                            title: "购买积分3",
                            subTitle: "使用积分3",
                            image: LoyaltySubPageModel.commonImages[0],
                            destination: "marriottcn://mobile?fid=sr&m=SHAJW".toUrl(),
                            tagIcon: nil,
                            tagTitle: "标签3",
                            tracking: nil
                        )
                    ], tracking: nil),
                    QuickActionCardSection(header: nil, models: [
                        QuickActionCard(
                            title: "FlyerTea 飞客",
                            subTitle: "每10,000英里飞客里程可转换为500点万豪旅享家积分",
                            destination: nil,
                            asset: .icon(LoyaltySubPageModel.commonIcon),
                            tracking: nil
                        )
                    ], tracking: nil),
                    CobrandCard(
                        title: "万豪旅享家信用卡",
                        subTitle: "三种卡别，畅享精彩旅行 条款适用。",
                        image: LoyaltySubPageModel.commonIcon,
                        callToAction: .init(title: "立即申请", destination: "https://www.marriott.com".toUrl()),
                        tracking: nil
                    )
                ],
                tracking: nil
            ),
            .init(
                icon: LoyaltySubPageModel.commonIcon,
                title: "万豪旅享家 Moments",
                subtitle: "使用积分参与竞拍世界各地的精彩体验",
                components: [
                    LargeCardSection(header: nil, models: [LargeCard(title: "title", image: nil, destination: nil, tracking: nil)], tracking: nil),
                    HorizontalCardSection(header: nil, models: [.init(code: "SHAJW", tracking: nil), .init(code: "MFMJW", tracking: nil)], tracking: nil),
                    ThemedCardSection(header: nil, models: [
                        ThemedCard(title: "会员权益全盘点", subTitle: "花式玩转万豪旅享家积分")
                    ], tracking: nil),
                    VerticalCardSection(header: nil, models: [
                        VerticalCard(
                            title: "畅享旅行，陆空皆可",
                            subTitle: "使用积分支付航空出行和汽车租赁费用",
                            image: LoyaltySubPageModel.commonImages[0],
                            destination: "marriottcn://mobile?fid=sr&m=SHAJW".toUrl(),
                            tagIcon: "https://img.icons8.com/ios-filled/100/000000/star.png".toUrl(),
                            tagTitle: "Trending",
                            tracking: nil
                        )
                    ], tracking: nil),
                    QuickActionCardSection(header: nil, models: [
                        QuickActionCard(
                            title: "FlyerTea 飞客",
                            subTitle: "每10,000英里飞客里程可转换为500点万豪旅享家积分",
                            destination: nil,
                            asset: nil,
                            tracking: nil
                        )
                    ], tracking: nil),
                    CobrandCard(
                        title: "万豪旅享家信用卡",
                        subTitle: "三种卡别，畅享精彩旅行 条款适用。",
                        image: LoyaltySubPageModel.commonIcon,
                        callToAction: .init(title: "立即申请", destination: "https://www.marriott.com".toUrl()),
                        tracking: nil
                    )
                ],
                tracking: nil
            )
        ], moreOptionsModel: nil, isActive: true)
    }
}

#Preview("SectionView", traits: .discover) {
    ScrollView(.vertical) {
        SectionView(
            section: .init(
                icon: LoyaltySubPageModel.commonIcon,
                title: "酒店",
                subtitle: "探索在30余个酒店品牌及超过10,000个全球目的地兑换积分与奖励的方式。",
                components: [
                    LargeCardSection(header: .init(title: "LargeCard", cta: "更多", ctaUrl: "marriottcn://mobile?fid=sr&m=SHAJW".toUrl(), tracking: nil), models: [
                        LargeCard(
                            title: "上海梅赛德斯·奔驰文化中心",
                            subTitle: "在 VIP 包厢观赏演唱会，12,000 积分起拍",
                            overline: "小标签",
                            image: LoyaltySubPageModel.commonImages[0],
                            destination: "marriottcn://mobile?fid=sr&m=SHAJW".toUrl(),
                            tag: .init(content: .auction(entryPoints: 12000)),
                            enableTierBanner: true,
                            tracking: nil
                        )
                    ], tracking: nil),
                    HorizontalCardSection(header: .init(title: "推荐兑换", cta: nil, ctaUrl: nil, tracking: nil), models: [], tracking: nil),
                    ThemedCardSection(header: .init(title: "ThemedCard", cta: nil, ctaUrl: nil, tracking: nil), models: [
                        ThemedCard(style: .coral, title: "花式玩转万豪旅享家",
                                   subTitle: "描述文字",
                                   iconURL: "bundleimage:///icon_tab_loyalty".toUrl())
                    ], tracking: nil),
                    QuickActionCardSection(header: .init(title: "QuickAction", cta: "更多", ctaUrl: nil, tracking: nil), models: [
                        QuickActionCard(
                            title: "国泰航空",
                            subTitle: "以2:1比例兑换积分",
                            destination: nil,
                            asset: .icon(LoyaltySubPageModel.commonIcon),
                            tracking: nil
                        )
                    ], tracking: nil)
                ],
                tracking: nil
            ),
            index: 0
        )
        .environment(\.nativeContentIsActive, true)
    }
}
