//
//  BottomSheet.swift
//  MarriottDiscover
//
//  Created by layne on 2026/4/29.
//

import Foundation
import SwiftUI
import CommonUI
import CommonData
import Common

struct BottomSheet: View {
    private enum Constants {
        static let headerHeight: CGFloat = 64
        static let topLineWidth: CGFloat = 42
        static let topLineHeight: CGFloat = 4
        static let topLineRadius: CGFloat = 2.5
        static let iconSize: CGFloat = 20
        static let animationDuration: TimeInterval = 0.25
    }
    
    struct Model {
        let title: String?
        let items: [Item]
        let termsAndCondition: TermsAndCondition?
        let tracking: LoyaltySubPageModel.Tracking?
    }
    
    struct TermsAndCondition {
        let title: String?
        let url: URL?
    }
    
    struct Item: Identifiable {
        struct Content {
            let overline: String?
            let title: String?
            let content: [String]
        }
        struct CTA {
            let title: String?
            let url: URL?
        }
        
        let id: String
        let title: String
        let icon: URL?
        let content: Content?
        let cta: CTA?
    }
    
    let model: Model
    private var items: [Item] { model.items }
    @State private var expandedSectionIDs: Set<String>
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) private var dismiss
    @Environment(\.openURL) private var openURL
    @Environment(\.trackedPageName) private var pageName
    @Environment(\.analytics) private var tracker
    @Environment(SharedEnvironment.self) var sharedEnvironment
    
    private let initialItemId: String?
    @State private var scrollPosition = ScrollPosition(idType: String.self)
    @State private var hasInitialScrollDone = false
    
    private var loyaltyTier: LoyaltyTier {
        sharedEnvironment.loyaltyInfo?.tierLevel ?? .member
    }

    init(model: Model, targetId: String? = nil) {
        self.model = model
        self.initialItemId = targetId

        if let targetId {
            _expandedSectionIDs = State(initialValue: Set([targetId]))
        } else {
            _expandedSectionIDs = State(initialValue: Set())
        }
    }

    var body: some View {
        VStack(spacing: 0) {
            headerView
            ScrollView(showsIndicators: false) {
                VStack(spacing: 0) {
                    ForEach(Array(items.enumerated()), id: \.element.id) { index, item in
                        AnimatedPresenceView {
                            itemView(item, index: index)
                        }
                        if index != items.count - 1 {
                            Divider()
                        }
                    }
                    
                    if let title = model.termsAndCondition?.title, let url = model.termsAndCondition?.url {
                        Button {
                            openURL(url)
                            trackMerchandisingClick(index: items.count)
                        } label: {
                            Text(title)
                                .textStyle(.bodyExtraSmall)
                                .overlay(
                                    GeometryReader { geometry in
                                        Rectangle()
                                            .fill(colorTheme.iconColor.iconDefault.colorValue)
                                            .frame(height: 1)
                                            .offset(y: geometry.size.height + 2)
                                    }
                                )
                        }
                        .foregroundStyle(.theme.text.default)
                    }
                }
                .animation(.easeInOut(duration: Constants.animationDuration), value: expandedSectionIDs)
                .padding(.horizontal, .space.xLarge)
                .padding(.bottom, .space.large)
                .scrollTargetLayout()
            }
            .scrollPosition($scrollPosition, anchor: .top)
            .scrollTargetBehavior(.viewAligned)
            .task(id: initialItemId) {
                guard let id = initialItemId,
                      !hasInitialScrollDone
                else { return }
                hasInitialScrollDone = true
                await Task.yield()
                scrollPosition.scrollTo(id: id)
            }
        }
        .presentationCornerRadius(BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius)
        .background(.theme.background.content)
        .onAppear {
            trackMerchandisingLoad()
        }
    }
    
    private var headerView: some View {
        SheetHeaderView(
            noDivider: false,
            showDragIndicator: true,
            rightItem: {
                Button {
                    dismiss()
                } label: {
                    Image(icon: .system(type: .clear))
                        .resizable()
                        .frame(width: .space.demiXLarge, height: .space.demiXLarge)
                }
                .foregroundStyle(.theme.icon.default)},
            titleItem: {
                Text(model.title ?? "")
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                    .lineLimit(1)
                    .frame(maxWidth: .infinity, alignment: .center)
            }
        )
        .frame(height: Constants.headerHeight)
    }

    @ViewBuilder
    private func itemView(_ item: Item, index: Int) -> some View {
        let isExpanded = expandedSectionIDs.contains(item.id)

        VStack(alignment: .leading, spacing: 0) {
            HStack(spacing: .space.small) {
                DiscoverImageView(url: item.icon) { phase in
                    Group {
                        switch phase {
                        case .success(let image):
                            image
                                .resizable()
                                .renderingMode(.template)
                                .aspectRatio(contentMode: .fit)
                        default:
                            Color.clear
                        }
                    }
                }
                .frame(width: Constants.iconSize, height: Constants.iconSize)
                .foregroundStyle(loyaltyTier.highlightColor())
                    
                Text(item.title)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)

                Spacer()

                Button {
                    if isExpanded {
                        expandedSectionIDs.remove(item.id)
                    } else {
                        expandedSectionIDs.insert(item.id)
                    }
                } label: {
                    Image(icon: .system(type: isExpanded ? .minus : .plus))
                        .resizable()
                        .frame(width: .space.demiXLarge, height: .space.demiXLarge)
                }
            }
            .foregroundStyle(.theme.text.default)
            .padding(.vertical, .space.large)

            if isExpanded {
                VStack(alignment: .leading, spacing: .space.large) {
                    if let content = item.content {
                        if let overline = content.overline {
                            Text(overline)
                                .textStyle(.bodySmall)
                                .lineSpacing(.space.medium)
                                .foregroundStyle(.theme.text.default)
                        }
                        if let title = content.title {
                            Text(title)
                                .textStyle(.subtitleSmall)
                                .foregroundStyle(.theme.text.default)
                        }
                        VStack(alignment: .leading, spacing: .space.medium) {
                            ForEach(content.content) { tip in
                                HStack(alignment: .top, spacing: 10) {
                                    Text("·")
                                        .padding(.leading, 10)
                                    Text(tip)
                                        .textStyle(.bodySmall)
                                        .multilineTextAlignment(.leading)
                                }
                            }
                        }
                    }
                    
                    if let title = item.cta?.title, let url = item.cta?.url {
                        Button {
                            openURL(url)
                            trackMerchandisingClick(index: index)
                        } label: {
                            HStack(spacing: 0) {
                                Text(title)
                                    .textStyle(.buttonSmall)
                                Image(icon: .system(type: .external_arrow))
                                    .resizable()
                                    .frame(width: .space.large, height: .space.large)
                            }
                            .foregroundStyle(.theme.text.default)
                        }
                        .frame(maxWidth: .infinity, alignment: .center)
                    }
                }
                .padding(.bottom, .space.large)
            }
        }
        .clipped()
        .id(item.id)   
    }
    
    private func trackMerchandisingLoad() {
        tracker.track(event: DiscoverAnalytics.Loyalty.merchandising(
            pageName: pageName,
            lane: model.tracking?.lane,
            tracking: .init(
                analyticsName: model.tracking?.msg,
                analyticsCategory: model.tracking?.type,
                metaTags: nil
            ),
            position: 1,
            type: .load
        ))
    }
    
    private func trackMerchandisingClick(index: Int) {
        tracker.track(event: DiscoverAnalytics.Loyalty.merchandising(
            pageName: pageName,
            lane: model.tracking?.lane,
            tracking: .init(
                analyticsName: model.tracking?.msg,
                analyticsCategory: model.tracking?.type,
                metaTags: nil),
            position: index + 1,
            type: .click
        ))
    }
}

extension EnvironmentValues {
    @Entry var openBottomSheet: (String?) -> Void = { _ in }
}

struct BottomSheetModifier: ViewModifier {
    @Binding var redeemId: String?
    let model: BottomSheet.Model?
    
    func body(content: Content) -> some View {
        content
            .sheetAdaptable(item: $redeemId) { id in
                if let model {
                    BottomSheet(model: model, targetId: id)
                }
            }
    }
}

extension View {
    func bottomSheet(redeemId: Binding<String?>, model: BottomSheet.Model?) -> some View {
        self.modifier(BottomSheetModifier(redeemId: redeemId, model: model))
    }
}

#Preview {
    @Previewable @State var item: String? = "previewId"

    Color.clear.sheetAdaptable(item: $item) { id in
        BottomSheet(
            model: .init(
                title: "住宿与兑换的多样方式",
                items: [
                    .init(
                        id: "abc0",
                        title: "升级与奖励",
                        icon: LoyaltySubPageModel.commonIcon,
                        content: .init(
                            overline: "达到50或75个尊贵会籍有效房晚累计，选择年度礼遇选项，或通过万豪旅享家信用卡消费，解锁精彩礼赏。免费住宿奖励可在预订时兑换，所需积分因酒店而异。房晚升级奖励可从“行程详情”页面中申请升级。",
                            title: nil,
                            content: []
                        ),
                        cta: .init(title: "了解更多", url: "marriottcn://mobile?fid=sr&m=SHAJW".toUrl())
                    ),
                    .init(
                        id: "abc1",
                        title: "“现金+积分”",
                        icon: LoyaltySubPageModel.commonIcon,
                        content: .init(
                            overline: "组合使用”现金+积分“，让您的积分发挥更大价值。",
                            title: "如何预订",
                            content: [
                                "在酒店查找中选择”使用积分/奖励“",
                                "寻找参与计划且显示”现金+积分“房价的酒店",
                                "从列表中选择”现金+积分“房价预订住宿"
                            ]
                        ),
                        cta: nil
                    ),
                    .init(
                        id: "abc2",
                        title: "PointSavers",
                        icon: LoyaltySubPageModel.commonIcon,
                        content: .init(
                            overline: "使用您的积分预订一次4晚住宿，可享第5晚免费优惠。",
                            title: "如何预订",
                            content: [
                                "在酒店查找中选择”使用积分/奖励“",
                                "寻找参与计划且显示PointSavers房价的酒店",
                                "从列表中选择”PointSavers“房价预订住宿"
                            ]
                        ),
                        cta: nil
                    )
                ],
                termsAndCondition: .init(
                    title: "细则与条款",
                    url: "https://www.marriott.com".toUrl()
                ),
                tracking: nil
            ),
            targetId: id
        )
    }
    .environment(\.colorTheme, DefaultTheme())
}
