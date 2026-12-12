//
//  HeroBanner.swift
//  MarriottDiscover
//
//  Created by layne on 2026/4/2.
//

import SwiftUI
import CommonUI
import Common

struct HeroModel {
    struct CountDown {
        let serverTime: Date?
        let endTime: Date?
    }
    let tagTitle: String?
    let tagIcon: URL?
    let image: URL?
    let title: String?
    let subtitle: String?
    let cta: String?
    let ctaUrl: URL?
    let destination: URL?
    let countdown: CountDown?
    let tracking: LoyaltySubPageModel.Tracking?
}

struct HeroBanner: View {
    enum Constants {
        static let indicatorBottomPadding: CGFloat = 60
        static let autoScrollInterval: Duration = .seconds(4)
    }
    
    @Environment(\.loyaltyTier) var loyaltyTier
    @Environment(\.analytics) private var tracker
    @State private var lastTrackedIndex: Int?
    @State private var currentCarouselIndex = 0
    @State private var isScrolledVisible: Bool = true
    
    let models: [HeroModel]
    let autoScrollInterval: Duration
    private var userTier: LoyaltyTier { loyaltyTier ?? LoyaltyTier.member }

    // TabBar
    @Binding var currentTabIndex: Int
    let tabBarVisibility: CGFloat
    let tabTitles: [String]
    private var topCornerRadius: CGFloat {
        tabBarVisibility * LoyaltyView.Constants.contentContainerCornerRadius
    }
    
    var body: some View {
        Group {
            if !models.isEmpty {
                AutoScrollingCarousel(
                    models.enumerated().map { $0.offset },
                    id: \.self,
                    scrollBehavior: .looping,
                    interval: autoScrollInterval
                ) { index in
                    Color.clear
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                        .background {
                            DiscoverImageView(url: models[safe: index]?.image)
                        }
                        .clipped()
                        .overlay {
                            if let model = models[safe: index] {
                                HeroView(model: model) {
                                    trackMerchandisingClick(index: index, model: model)
                                }
                            }
                        }
                }
            } else {
                SkeletonImage()
            }
        }
        .frame(height: LoyaltyView.Constants.heroBannerHeight)
        .frame(maxWidth: .infinity)
        .overlay(alignment: .bottom) {
            tabBar
        }
        .carouselIndicators(
            .dots,
            padding: EdgeInsets(top: 0, leading: 0, bottom: Constants.indicatorBottomPadding, trailing: 0)
        )
        .environment(\.carouselIndicatorsDisabled, models.count <= 1)
        .onPreferenceChange(CarouselSettledStatePreferenceKey.self) { state in
            guard let state else { return }
            currentCarouselIndex = state.index
            trackMerchandisingLoad()
        }
        .onChange(of: models.count) { _, _ in
            lastTrackedIndex = nil
            currentCarouselIndex = 0
        }
        .onScrollVisibilityChange(threshold: 0.1) { visible in
            isScrolledVisible = visible
            if isScrolledVisible {
                trackMerchandisingLoad()
            } else {
                lastTrackedIndex = nil
            }
        }
    }

    private func trackMerchandisingLoad() {
        guard isScrolledVisible,
              currentCarouselIndex != lastTrackedIndex,
              let model = models[safe: currentCarouselIndex]
        else { return }
        lastTrackedIndex = currentCarouselIndex
        tracker.track(event: DiscoverAnalytics.Loyalty.merchandising(
            pageName: nil,
            lane: model.tracking?.lane,
            tracking: .init(
                analyticsName: model.tracking?.msg,
                analyticsCategory: model.tracking?.type,
                metaTags: nil
            ),
            position: currentCarouselIndex + 1,
            type: .load
        ))
    }
    
    private func trackMerchandisingClick(index: Int, model: HeroModel) {
        tracker.track(event: DiscoverAnalytics.Loyalty.merchandising(
            pageName: nil,
            lane: model.tracking?.lane,
            tracking: .init(
                analyticsName: model.tracking?.msg,
                analyticsCategory: model.tracking?.type,
                metaTags: nil),
            position: index + 1,
            type: .click)
        )
    }
    
    private var tabBar: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            MarriottPickerView(selection: $currentTabIndex) {
                ForEach(tabTitles.indices, id: \.self) { index in
                    SegmentView(
                        type: .simple(text: tabTitles[index]),
                        textStyle: .theme.text.default,
                        selectedTextStyle: .theme.text.default
                    )
                    .frame(height: LoyaltyView.Constants.contentContainerTabHeight)
                    .disabled(currentTabIndex != index)
                    .tag(index)
                }
            }
            .marriottPickerStyle(.segmented(userTier.highlightColor()))
            .padding(.horizontal, .space.xLarge)
            .offset(y: -1)
        }
        .frame(height: LoyaltyView.Constants.contentContainerTabHeight * tabBarVisibility)
        .scrollDisabled(tabTitles.count <= 3)
        .overlay(alignment: .bottom) {
            Rectangle()
                .fill(.theme.uiElement.divider)
                .frame(height: 1)
        }
        .background(.theme.background.card)
        .clipShape(
            .rect(
                topLeadingRadius: topCornerRadius,
                topTrailingRadius: topCornerRadius
            )
        )
    }
}

extension HeroBanner {

    struct HeroView: View {
        enum Constants {
            static let titlesContainerBottomPadding: CGFloat = 76
        }
    
        let model: HeroModel
        let onClicked:(() -> Void)
        @Environment(\.openURL) var openURL

        var body: some View {
            VStack {
                Spacer()
                VStack(alignment: .leading, spacing: .space.large) {
                    if let countdown = model.countdown {
                        CountdownView(countdown: countdown)
                    }
                    titlesContainer()
                }
                .padding(.bottom, Constants.titlesContainerBottomPadding)
            }
            .background(backgroundView(model))
            .contentShape(Rectangle())
            .onTapGesture {
                if let url = model.destination {
                    openURL(url)
                }
                onClicked()
            }
        }
        
        private func backgroundView(_ model: HeroModel) -> some View {
            Color.theme.gradientOverlay.home
                .scaleEffect(y: 0.6, anchor: .bottom)
                .allowsHitTesting(false)
                .overlay {
                    tagView(model)
                        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
                        .padding(.spaceRole.cardMarginDefault)
                }
        }
        
        @ViewBuilder
        private func tagView(_  model: HeroModel) -> some View {
            if let title = model.tagTitle {
                if let icon = model.tagIcon.mappedLocalIcon {
                    OverlayTagView(
                        icon: icon,
                        text: "\(title)",
                        isFullCornerRadius: true
                    )
                } else {
                    OverlayTagView(
                        iconURL: model.tagIcon,
                        text: "\(title)",
                        isFullCornerRadius: true
                    )
                }
            } else {
                EmptyView()
            }
        }
        
        private func titlesContainer() -> some View {
            VStack(alignment: .leading, spacing: .space.small) {
                if let title = model.title, !title.isEmpty {
                    Text(title)
                        .textStyle(.subtitleExtraLarge)
                        .multilineTextAlignment(.leading)
                }
                
                if let subtitle = model.subtitle, !subtitle.isEmpty {
                    Text(subtitle)
                        .textStyle(.bodySmall)
                        .lineLimit(3)
                }
                
                if let cta = model.cta, !cta.isEmpty {
                    HStack(spacing: 0) {
                        Text(cta)
                            .textStyle(.buttonSmall)
                        Image(icon: .system(type: .arrow_right))
                            .resizable()
                            .frame(width: .space.large, height: .space.large)
                    }
                    .onTapGesture {
                        if let url = model.ctaUrl {
                            openURL(url)
                        }
                        onClicked()
                    }
                }
            }
            .foregroundStyle(.theme.text.defaultInverse)
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, .space.xLarge)
        }
    }
    
    struct CountdownView: View {
        private enum Constants {
            static let cellHeight: CGFloat = 60
            static let cellSpacing: CGFloat = .space.small
            static let horizontalPadding: CGFloat = .space.xLarge
        }

        @Environment(\.colorTheme) var colorTheme
        let countdown: HeroModel.CountDown
        
        // time anchor used to correct elapse
        @State private var tickAnchor = Date()

        private var countdownIdentity: String {
            "\(countdown.serverTime ?? .now)|\(countdown.endTime ?? .now)"
        }

        var body: some View {
            TimelineView(.periodic(from: .now, by: 1)) { context in
                let components = remainingComponents(
                    countdown: countdown,
                    at: context.date,
                    tickAnchor: tickAnchor
                )
                let day = components.map { String(format: "%02d" ,$0.days) } ?? "00"
                let hour = components.map { String(format: "%02d", $0.hours) } ?? "00"
                let minute = components.map { String(format: "%02d", $0.minutes) } ?? "00"
                
                if !(day == "00" && hour == "00" && minute == "00") {
                    HStack(spacing: Constants.cellSpacing) {
                        countdownCell(value: day, unit: .Discover.day)
                        countdownCell(value: hour, unit: .Discover.hour)
                        countdownCell(value: minute, unit: .Discover.minute)
                    }
                    .frame(maxWidth: .infinity)
                }
            }
            .padding(.horizontal, Constants.horizontalPadding)
            .task(id: countdownIdentity) {
                tickAnchor = Date()
            }
        }

        private func countdownCell(value: String, unit: LocalizedStringResource) -> some View {
            ZStack {
                Text(value)
                    .textStyle(.numericMedium)
                    .foregroundStyle(.theme.text.defaultInverse)
                    .lineLimit(1)
                Text(unit)
                    .textStyle(.labelExtraSmall)
                    .foregroundStyle(.white.opacity(0.2))
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottomTrailing)
                    .padding(.bottom, with: .spaceSmall)
                    .padding(.trailing, with: .spaceSmall)
            }
            .frame(maxWidth: .infinity)
            .frame(height: Constants.cellHeight)
            .background(
                Color(uiColor: colorTheme.solidOverlayColor.overlayBlur.lightColor)
            )
            .background(Blur(style: .light))
            .clipShape(
                UnevenRoundedRectangle(
                    topLeadingRadius: .borderRadius.xSmall,
                    bottomLeadingRadius: .borderRadius.xSmall,
                    bottomTrailingRadius: .borderRadius.xSmall,
                    topTrailingRadius: .borderRadius.xSmall
                )
            )
        }
        
        // remaining time that decreases along with local time
        private func remainingComponents(
            countdown: HeroModel.CountDown,
            at referenceDate: Date,
            tickAnchor: Date
        ) -> (days: Int, hours: Int, minutes: Int)? {
            guard
                let serverDate = countdown.serverTime,
                let endDate = countdown.endTime,
                endDate > serverDate
            else { return nil }

            let initialSeconds = endDate.timeIntervalSince(serverDate)
            let elapsed = referenceDate.timeIntervalSince(tickAnchor)
            let remaining = max(0, initialSeconds - elapsed)
            let totalSeconds = Int(remaining.rounded(.down))

            let days = totalSeconds / 86_400
            let hours = (totalSeconds % 86_400) / 3_600
            let minutes = (totalSeconds % 3_600) / 60
            return (days, hours, minutes)
        }
    }
}

#Preview(traits: .discover) {
    @Previewable @State var currentTabIndex: Int = 0
    
    HeroBanner(
        models: [
            HeroModel(
                tagTitle: "Moments 积分竞拍1",
                tagIcon: nil,
                image: .init(bundleImageName: "Fallback/fallback_image_loyalty-subtab-herobanner"),
                title: "上海陈小春演唱会豪华包厢",
                subtitle: "4月19日，诚邀您于豪华包厢内尊享陈小春演唱会非凡观演体验，12,000 积分起拍。",
                cta: "详情内容",
                ctaUrl: "https://www.marriott.com.cn/default.mi".toUrl(),
                destination: "https://www.baidu.com".toUrl(),
                countdown: HeroModel.CountDown(
                    serverTime: try? Date("2026-04-25T00:00:00Z", strategy: .iso8601),
                    endTime: try? Date("2026-12-26T08:17:00Z", strategy: .iso8601)
                ),
                tracking: nil
            ),
            HeroModel(
                tagTitle: "Moments 积分竞拍2",
                tagIcon: nil,
                image: LoyaltySubPageModel.commonImages[1],
                title: "探索目的地精彩礼遇",
                subtitle: "解锁更多会员奖励与个性化推荐。",
                cta: "详情内容",
                ctaUrl: nil,
                destination: nil,
                countdown: HeroModel.CountDown(
                    serverTime: try? Date("2026-04-25T00:00:00Z", strategy: .iso8601),
                    endTime: try? Date("2026-12-26T08:17:00Z", strategy: .iso8601)
                ),
                tracking: nil
            ),
            HeroModel(
                tagTitle: "Moments 积分竞拍3",
                tagIcon: nil,
                image: LoyaltySubPageModel.commonImages[2],
                title: "会员专享旅行灵感",
                subtitle: "每一趟旅程，都值得被用心记录。",
                cta: "详情内容",
                ctaUrl: nil,
                destination: nil,
                countdown: nil,
                tracking: nil
            )
        ],
        autoScrollInterval: .seconds(2),
        currentTabIndex: $currentTabIndex,
        tabBarVisibility: 1, tabTitles: ["会员日", "兑换积分", "赚取积分"])
}
