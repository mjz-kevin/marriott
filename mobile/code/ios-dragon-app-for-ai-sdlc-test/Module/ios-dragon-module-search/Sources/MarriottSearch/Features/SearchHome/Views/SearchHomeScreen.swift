//
//  SearchHomeScreen.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/14.
//

import Common
import SwiftUI
import CommonUI
import CommonData
import MBoxes
import UXL

extension SearchHome {
    struct Screen: View {
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(\.authEnvironment) var authEnvironment
        @Environment(\.colorTheme) var colorTheme
        @Environment(\.openURL) var openURL
        
        @State var safeAreaInsets: EdgeInsets = EdgeInsets()
        @State var notificationBannerModel: SearchHome.NotificationBanner.NotificationBannerModel?
        @State var cobrand: CobrandModel?
        @State var recommendForYou: [RecommendForYouModel] = []
        
        private var isLoggedIn: Bool {
            sharedEnvironment.loyaltyInfo != nil
        }
        
        @AppStorage("FirstInstallOnboardingSeenKey") private var hasCompletedFirstInstallOnboarding = false
        private var homeMerchandisingTaskId: String {
            let memberKey = sharedEnvironment.loyaltyInfo?.memberNumber ?? "_guest_"
            return "\(memberKey)|\(hasCompletedFirstInstallOnboarding)"
        }
        
        var body: some View {
            ScrollView(showsIndicators: false) {
                VStack(spacing: 0) {
                    SearchHome.HeroView()
                        .overlay(alignment: .top) {
                            logoView()
                        }
                    
                    Spacer(minLength: -.space.large)
                    Group {
                        SearchHome.SearchHubView()
                            .contentShape(Rectangle())
                        
                        if notificationBannerModel != nil {
                            SearchHome.NotificationBanner(model: $notificationBannerModel)
                                .padding(.top, with: .spaceXLarge)
                        }
                        
                        if let quickAccessView = sharedEnvironment.delegate?.quickAccessView(), isLoggedIn {
                            AnyView(quickAccessView)
                                .id("search-home-trip-quick-access")
                        }
                        
                        if let cobrand {
                            cobrandCardView(cobrand)
                                .padding(.top, .space.xLarge)
                        }
                        
                        if !searchEnvironment.recentViewedStore.properties.isEmpty && isLoggedIn {
                            RecentlyViewedProperties.HorizontalListView()
                                .padding(.top, .space.xLarge)
                        }
                        
                        if isLoggedIn {
                            SearchHome.PromotionsSection()
                                .id("search-home-new-promotions")
                        }
                        
                        if !recommendForYou.isEmpty {
                            SearchHome.RecommendForYouView(models: recommendForYou)
                                .padding(.top, .space.xLarge)
                        }
                    }
                    .safeAreaPadding(.horizontal, .space.xLarge)
                }
            }
            .safeAreaPadding(.bottom, .space.xLarge)
            .scrollIndicators(.never)
            .ignoresSafeArea(edges: [.top])
            .background(.theme.background.base)
            .onGeometryChange(for: EdgeInsets.self, of: \.safeAreaInsets) { newValue in
                safeAreaInsets = newValue
            }
            .taskOnChange(of: homeMerchandisingTaskId, initial: true) { _, _ in
                searchEnvironment.searchDelegate?.refreshExchangeRates()
                async let fetchCobrandCard = fetchCobrandCard()
                async let fetchRecommendForYou = fetchRecommendForYou()
                async let fetchNotificationBanner = fetchNotificationBanner()
                
                try? await (fetchCobrandCard, fetchRecommendForYou, fetchNotificationBanner)
            }
            .toolbarVisibility(.hidden, for: .navigationBar)
            .environment(\.loyaltyTier, isLoggedIn ? sharedEnvironment.loyaltyInfo?.tierLevel : .member)
        }
        
        @ViewBuilder
        func logoView() -> some View {
            Image.bonvoyLogo.environment(\.colorScheme, .dark)
                .padding(.bottom, with: .spaceLarge)
                .padding(.top, safeAreaInsets.top)
                .frame(maxWidth: .infinity)
                .background(
                    LinearGradient(
                        gradient: Gradient(
                            colors: [
                                Color.black.opacity(0.4),
                                Color.black.opacity(0)
                            ]
                        ),
                        startPoint: .top,
                        endPoint: .bottom
                    )
                )
        }
        
        @ViewBuilder
        func cobrandCardView(_ model: CobrandModel) -> some View {
            CreditCardSmallView(
                imageURL: model.imageURL,
                headlineTitle: model.headlineText ?? "",
                caption: model.bodyText,
                vertical: true,
                action: {
                    if let url = model.destinationURL.flatMap(URL.init(string:)) {
                        openURL(url)
                    }
                }
            )
            .tint(isLoggedIn ?
                  sharedEnvironment.loyaltyInfo?.tierLevel.tintColor() :
                  colorTheme.backgroundColor.contentBackground.colorValue)
        }
    }
}

extension SearchHome {
    /// Isolated from `Screen` so parent `@State` updates (cobrand, recommend-for-you, etc.)
    /// do not recreate the promotions subtree and cancel its fetch task.
    struct PromotionsSection: View {
        @Environment(SharedEnvironment.self) private var sharedEnvironment
        @Environment(\.navControl) private var navControl

        private var isLoggedIn: Bool {
            sharedEnvironment.loyaltyInfo != nil
        }

        var body: some View {
            if isLoggedIn,
               let promotionsView = sharedEnvironment.delegate?.newPromotionsView(
                onPromotionSelected: { promotionId, shouldAutoRegister in
                    navControl.navigateToPromotionDetail(
                        promotionId: promotionId,
                        shouldAutoRegister: shouldAutoRegister
                    )
                }
               ) {
                AnyView(promotionsView)
            }
        }
    }
}

extension SearchHome.Screen {
    @concurrent func fetchCobrandCard() async throws {
        let defaultCobrand = CobrandModel(
            analyticsName: "CCOFFER-CN-NBNK-mobile_app_3_0_home_co_brand_card-NRPC-EVRGN",
            imageURL: URL(string: "https://cache.marriott.com/content/dam/marriott-digital/digital-merchandising/global/en_us/cobrand-cards/assets/pdt-cardDays-1500x1404-957961178720116.png"),
            imageAltTag: "Marriott Credit Card",
            headlineText: "万豪旅享家信用卡",
            bodyText: "三种卡别，畅享精彩旅行 条款适用。",
            callToActionText: nil,
            destinationURL: "https://www.marriott.com.cn/credit-cards.mi"
        )
        
        let offerId = UUID().uuidString
        let loggedIn = await MainActor.run { sharedEnvironment.loyaltyInfo != nil }
        let cobrand: CobrandModel?
        if loggedIn {
            cobrand = try? await searchEnvironment.cobrandService.fetchCobrand(
                placement: .CNAPP_HomeSmallCard,
                offerIdentifier: offerId,
                altCustomerId: authEnvironment.altCustomerId,
                prequalFilter: CobrandModel.PrequalFilter.nonrespath
            )
        } else {
            cobrand = try? await searchEnvironment.cobrandService.fetchGuestCobrand(placement: .CNAPP_Guest_HomeSmallCard)
        }
        
        await MainActor.run {
            if let cobrand, cobrand.headlineText != nil {
                self.cobrand = cobrand
            } else if loggedIn {
                self.cobrand = defaultCobrand
            } else {
                self.cobrand = nil
            }
        }
    }
    
    @concurrent func fetchRecommendForYou() async throws {
        let data: ContentBaseModel<RecommendForYouModel> = try await Mbox.shared.fetchMBox(with: .init(name: .CNAPP_RecommendForYou_iOS))
        
        let recommended = (data.lineupItems?.first?.sourceContent ?? [])
            .map { model in
                var new = model
                // TODO: Refactor here after image optimization is done
                new.imageURL = URL(string: (model.imageURL?.absoluteString ?? "") + "?imwidth=800")
                return new
            }
            .filter { model in
                !model.isExpired
            }
        
        await MainActor.run {
            withAnimation {
                self.recommendForYou = recommended
            }
        }
    }
}

private extension SearchHome.Screen {
    
    func fetchNotificationBanner() async throws {
        let baseModel: ContentBaseModel<SearchHome.NotificationBanner.NotificationBannerModel> = try await Mbox.shared.fetchMBox(
            with: .init(name: .CNAPP_Home_NoticeBanner)
        )
        
        guard let model = baseModel.lineupItems?.first?.sourceContent?.first else { throw NotificationBannerError.noContent }
        if model.md5 == UserDefaults.forUser(altCustomerId: authEnvironment.altCustomerId)
            .string(forKey: SearchHome.NotificationBanner.contentForLastDismissed) {
            throw NotificationBannerError.displayedContent
        }
        
        notificationBannerModel = model
    }
    
    enum NotificationBannerError: Error {
        case noContent
        case displayedContent
    }
}

private extension Mbox.Name {
    
#if DEBUG
    static let CNAPP_Home_NoticeBanner: Self = "CNAPP_Home_NoticeBanner_iOS_Dev"
#else
    static let CNAPP_Home_NoticeBanner: Self = "CNAPP_Home_NoticeBanner_iOS_Prod"
#endif
}

#Preview {
    SearchHome.Screen()
}
