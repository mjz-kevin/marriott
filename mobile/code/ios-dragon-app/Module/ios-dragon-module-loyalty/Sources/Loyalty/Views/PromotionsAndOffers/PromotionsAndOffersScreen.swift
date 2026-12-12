//
//  PromotionsAndOffersScreen.swift
//  Loyalty
//
//  Created by iwang632 on 2025/8/30.
//

import SwiftUI
import CommonData
import CommonUI
import Common
import MBoxes

struct PromotionsAndOffersScreen: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnviroment
    @Environment(WishlistEnvironment.self) var wishlistEnviroment
    @Environment(\.deepLinkGenerator) var deepLinkGenerator
    @Environment(\.snackbar) var snackbar
    @Environment(\.openURL) var openURL
    @Environment(\.analytics) var analytics
    
    @State var maxHeight: CGFloat = 50
    var isHomeScreen: Bool = false
    @State var selectedProperty: PropertyData? = nil
    @State var selectedShareProperty: PropertyData? = nil
    @State var isSelectedPropertySharedActivity: Bool = false

    private var promotionModel: PromotionsOffersModel? {
        loyaltyEnviroment.promotionsModel
    }
    
    func dataSource(for section: PromotionsSection) -> [Any] {
        switch section {
        case .newPromotion:
            return promotionModel?.newPromotions ?? []
        case .registeredPromotion:
            return promotionModel?.registeredPromotions ?? []
        case .trendingOffers:
            return loyaltyEnviroment.trendingOffers
        case .recommendedForYou:
            return loyaltyEnviroment.recentProperties
        case .fromYourWishList:
            return loyaltyEnviroment.currentWishlists
        case .pastPromotion:
            return promotionModel?.pastPromotions ?? []
        }
    }
    
    var firstSection: PromotionsSection {
        loyaltyEnviroment.promotionSections.first {
            $0.isVisible && !dataSource(for: $0).isEmpty
        } ?? .newPromotion
    }
    
    var trendingOffersSectionView: some View {
        Group {
            ForEach(loyaltyEnviroment.trendingOffers, id: \.headlineText) { offer in
                OffersStandardView(offer: offer, action: {
                    guard let url = offer.destinationURL else { return }
                    let isDidiPartnership = DidiAuthenticator.isDidiDestinationURL(with: url.absoluteString)
                    if isDidiPartnership {
                        trackDidiAnalytics(for: offer)
                    }
                    if isDidiPartnership {
                        loyaltyEnviroment.navigateToAuthenticateWebView(url: offer.destinationURL)
                    } else if LoyaltyDeepLinkGenerator.isWebLink(url.absoluteString) {
                        loyaltyEnviroment.navigateToWrapperWebView(url: offer.destinationURL)
                    } else {
                        // deeplink
                        openURL(url)
                    }
                })
                .containerRelativeFrame(.horizontal, count: 1, span: 1, spacing: SpaceToken.spaceLarge.size)
            }
        }
    }
    
    func trackDidiAnalytics(for offer: RecommendForYouModel) {
        analytics.track(
            event: LoyaltyAnalytics.Content.merchandising(
            pageName: "Rewards Summary|Promotions",
            lane: LoyaltyMBoxName.trendingOffers.name.rawValue,
            tracking: .init(analyticsName: offer.analyticsName, analyticsCategory: offer.analyticsCategory ?? offer.category, metaTags: offer.metaTags),
            position: 1,
            type: .click))
    }
    
    func getRemoveSaveMenu(for property: PropertyData) -> ContextMenuActionType {
        if wishlistEnviroment.isPropertyInWishlists(property.id) {
            return .removeFromWishlist {
                self.selectedProperty = property
            }
        }
        return .saveToWishlist {
            self.selectedProperty = property
        }
    }
    
    var recommendedForYouSectionView: some View {
        Group {
            ForEach(loyaltyEnviroment.recentProperties) { property in
                PropertySmallHorizontalCard(property: property, overlayText: "")
                    .containerRelativeFrame(.horizontal, count: 1, span: 1, spacing: SpaceToken.spaceLarge.size)
                    .onTapGesture {
                        loyaltyEnviroment.navigateToHotelDetail(with: property.id)
                    }
                    .menu([
                        .viewDetails({
                            loyaltyEnviroment.navigateToHotelDetail(with: property.id)
                        }),
                        .bookAStay({
                            if let urlPath: URL = LoyaltyDeepLinkGenerator.generateBookStay(from: property.id) {
                                openURL(urlPath)
                            }
                        }),
//                        .shareLink({
//                            self.selectedShareProperty = property
//                            self.isSelectedPropertySharedActivity.toggle()
//                        }),
                        getRemoveSaveMenu(for: property)
                    ])
            }
        }
    }
    
    var favoriteWishListView: some View {
        Group {
            ForEach(loyaltyEnviroment.favoriteWishlistProperties) { property in
                PropertySmallVerticalCard(property: property) {
                    EmptyView()
                }
                .aspectRatio(0.87, contentMode: .fit)
                .containerRelativeFrame(.horizontal) { width, axis in
                    width * 0.65
                }
                .onTapGesture {
                    loyaltyEnviroment.navigateToHotelDetail(with: property.id)
                }
                .menu([
                    .viewDetails({
                        loyaltyEnviroment.navigateToHotelDetail(with: property.id)
                    }),
                    .bookAStay({
                        if let urlPath: URL = LoyaltyDeepLinkGenerator.generateBookStay(from: property.id) {
                            openURL(urlPath)
                        }
                    }),
//                    .shareLink({
//                        self.selectedShareProperty = property
//                        self.isSelectedPropertySharedActivity.toggle()
//                    }),
                    getRemoveSaveMenu(for: property)
                ])
            }
        }
    }
    
    var pastPromotionSectionView: some View {
        Group {
            ForEach(promotionModel?.pastPromotions ?? []) { promotion in
                LazyVStack {
                    PastPromoCardView(heading: promotion.displayedTitle.localizedStringResource,
                                      bodyLabel: PromotionsOffersModel.Localizable.completeDate(with: promotion.expirationDate),
                                      pointsLabel: promotion.displayedPoints,
                                      awardsLabel: promotion.displayedNightsAward)
                    .onTapGesture {
                        loyaltyEnviroment.navigateToPromotionDetailScreen(promotion: promotion.promotion)
                    }
                    .padding(.horizontal, .space.xLarge)
                    .accessibilityIdentifier("\(PromotionsSection.pastPromotion.identifierString)\(promotion.id)")
                }
            }
        }
    }
    
    var registeredSectionView: some View {
        Group {
            ForEach(promotionModel?.registeredPromotions ?? []) { promotion in
                PromotionStandardView(promotion: promotion,
                                      currentTier: loyaltyEnviroment.currentTier)
                .onTapGesture {
                    loyaltyEnviroment.navigateToPromotionDetailScreen(promotion: promotion.promotion)
                }
                .padding(.horizontal, .space.xLarge)
                .accessibilityIdentifier("\(PromotionsSection.registeredPromotion.identifierString)\(promotion.id)")
            }
        }
    }
    
    var newPromotionSectionView: some View {
        Group {
            ForEach(promotionModel?.newPromotions ?? []) { promotion in
                PromotionNewView(promotion: promotion, isHomeScreen: false, action: {
                    loyaltyEnviroment.navigateToPromotionDetailScreen(promotion: promotion.promotion)
                }, detailAction: {
                    loyaltyEnviroment.navigateToPromotionDetailScreen(promotion: promotion.promotion, shouldAutoRegister: true)
                })
                .accessibilityIdentifier("\(PromotionsSection.newPromotion.identifierString)\(promotion.id)")
                .containerRelativeFrame(.horizontal, count: 1, span: 1, spacing: SpaceToken.spaceLarge.size)
            }
        }
    }
    
    var newPromotionSectionHomeView: some View {
        Group {
            ForEach(promotionModel?.newPromotions ?? []) { promotion in
                PromotionNewView(promotion: promotion, isHomeScreen: true, action: {
                    loyaltyEnviroment.navigateToPromotionDetailScreen(promotion: promotion.promotion)
                }, detailAction: {
                    loyaltyEnviroment.navigateToPromotionDetailScreen(promotion: promotion.promotion, shouldAutoRegister: true)
                })
                .containerRelativeFrame(.horizontal, count: 1, span: 1, spacing: SpaceToken.spaceLarge.size)
            }
        }
    }
    
    var registeredPromotionSectionHomeView: some View {
        Group {
            ForEach(promotionModel?.registeredPromotions ?? []) { promotion in
                PromotionRegisteredHomeView(promotion: promotion,
                                            currentTier: loyaltyEnviroment.currentTier)
//                .accessibilityIdentifier("\(PromotionsSection.registeredPromotion.identifierString)Home_\(promotion.id)")
//                .accessibilityIdentifier("\(PromotionsSection.registeredPromotion.identifierString)\(promotion.id)")
                .onFrameChange(coordinateSpace: .global) { rect in
                    maxHeight = max(maxHeight, rect.size.height)
                }
                .onTapGesture {
                    loyaltyEnviroment.navigateToPromotionDetailScreen(promotion: promotion.promotion)
                }
                .containerRelativeFrame(.horizontal, count: 1, span: 1, spacing: SpaceToken.spaceLarge.size)
            }
        }
    }
    
    @ViewBuilder
    func sectionView(for section: PromotionsSection) -> some View {
        if section == .registeredPromotion {
            registeredSectionView
        } else if section == .trendingOffers {
            trendingOffersSectionView
        } else if section == .recommendedForYou {
            recommendedForYouSectionView
        } else if section == .fromYourWishList {
            favoriteWishListView
        } else if section == .pastPromotion {
            pastPromotionSectionView
        } else {
            newPromotionSectionView
        }
    }

    var homeContent: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            HStack(alignment: .center) {
                HStack(alignment: .center, spacing: SpaceToken.spaceMedium.size) {
                    Image(icon: .loyalty(type: .promotions_offers))
                        .renderingMode(.template)
                        .resizable()
                        .scaledToFit()
                        .frame(width: 20, height: 20)
                        .foregroundStyle(.theme.icon.default)
                        .accessibilityIdentifier("promotionsIcon")

                    Text(PromotionsOffersModel.Localizable.promotionsOffersTitle)
                        .textStyle(.subtitleLarge)
                        .accessibilityIdentifier("promotionsLabel")
                }
                Spacer()
                TertiaryButtonNavigation(.viewMore,
                                         type: .rightIcon(icon: .system(type: .arrow_forward)),
                                         value: AccountRootNavigation.promotionsAndOffers)
                .accessibilityIdentifier("viewMoreButton")
            }
            
            ForEach(loyaltyEnviroment.promotionHomeSections) { section in
                if !dataSource(for: section).isEmpty {
                    VStack(alignment: .leading, spacing: .space.large) {
                        if section == .newPromotion {
                            ScrollableHStack(type: .fixedWidthLarge) {
                                newPromotionSectionHomeView
                            }
                            .frame(height: 311)
                            .safeAreaPadding(.horizontal, .zero)
                            .scrollClipDisabled()
                            .accessibilityIdentifier(section.identifierScrollString)
                        } else {
                            ScrollableHStack(type: .fixedWidthLarge) {
                                registeredPromotionSectionHomeView
                            }
                            .frame(height: maxHeight)
                            .safeAreaPadding(.horizontal, .zero)
                            .scrollClipDisabled()
                            .accessibilityIdentifier(section.identifierScrollString)
                        }
                    }
                    .padding(.bottom, section == .newPromotion ? .space.large : .zero)
                    .accessibilityIdentifier(section.identifierString)
                }
            }
        }
    }
    
    var mainContent: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            ForEach(loyaltyEnviroment.promotionSections) { section in
                if section.isVisible && !dataSource(for: section).isEmpty {
                    VStack(alignment: .leading, spacing: .space.large) {
                        Text(section.title)
                            .textStyle(.subtitleLarge)
                            .foregroundStyle(.theme.text.default)
                            .padding(.top, section == firstSection ? .space.large : .zero)
                            .padding(.horizontal, .space.xLarge)
                            .accessibilityIdentifier("\(section.identifierString)Title")
                        if section.isHorizontalScroll {
                            if section == .newPromotion || section == .trendingOffers {
                                ScrollableHStack(type: .fixedWidthLarge) {
                                    sectionView(for: section)
                                }
                                .frame(height: 252)
                                .safeAreaPadding(.horizontal, .space.xLarge)
                                .scrollClipDisabled()
                                .accessibilityIdentifier(section.identifierScrollString)
                            } else {
                                ScrollableHStack(type: .fixedWidthLarge) {
                                    sectionView(for: section)
                                }
                                .safeAreaPadding(.horizontal, .space.xLarge)
                                .scrollClipDisabled()
                                .accessibilityIdentifier(section.identifierScrollString)
                            }
                        } else {
                            sectionView(for: section)
                        }
                    }
                }
            }
        }
    }
    
    @ViewBuilder
    var mainBody: some View {
        if isHomeScreen {
            homeContent
        } else {
            mainContent
                .padding(.bottom, .space.xLarge)
                .scaffold(
                    largeTitle: PromotionsOffersModel.Localizable.promotionsOffersTitle.localizedString
                )
                .background(.theme.background.base)
                .wishlistFavorite(selectedProperty: $selectedProperty)
                .shareSheet(isPresented: $isSelectedPropertySharedActivity, text: selectedShareProperty?.shareLinkContent(with: deepLinkGenerator) ?? "", previewTitle: selectedShareProperty?.name ?? "", previewImageURL: selectedShareProperty?.allImages().first?.classicImageUrl.toUrl())
                .hideBonvoyTabBar()
        }
    }

    var body: some View {
        mainBody
            .task {
                await loyaltyEnviroment.refreshPromotions()
                if !isHomeScreen {
                    try? await wishlistEnviroment.handleWishlistFetch(completion: {
                        await loyaltyEnviroment.handleCurrentWishlist(with: wishlistEnviroment.currentWishlists)
                    })
                    try? await loyaltyEnviroment.fetchOffers()
                    await loyaltyEnviroment.loadRecentProperties()
                }
            }
    }
}
