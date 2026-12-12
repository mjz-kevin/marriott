//
//  AccountHomeScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/8/24.
//

import SwiftUI
import CommonUI
import Common


enum AccountHomeSection: Int, CaseIterable {
    case summary = 0
    case walletHub
    case ambassadorService
    case promotions
    case wishlist
}

struct AccountHomeScreen: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.appConfig) var appConfig
    @Environment(\.featureFlags) var featureFlags
    
    @State var scrollOffset: CGFloat = 0
    @State var scrollPosition = ScrollPosition(edge: .top)
    @State var headingOpacity: CGFloat = 1
    @State var triggeredRefresh: Bool = false
    
    var headingHeight: CGFloat {
        if loyaltyEnvironment.guestInformation?.loyaltyInformation.rewards.loyaltyTierLevelType.isLifetime ?? false {
            return 58
        } else {
            return 38
        }
    }
    
    var headerOffset: CGFloat {
        min(scrollOffset, headingHeight)
    }
    
    var progressViewAlpha: CGFloat {
        max(0, min(1, (-scrollOffset / headingHeight * 2)))
    }
    
    var topHeadingScale: CGFloat {
        1
    }
    
    var tier: LoyaltyTier {
        loyaltyEnvironment.currentTier ?? .member
    }

    var homeSections: [AccountHomeSection] {
        var sections: [AccountHomeSection] = [.summary, .walletHub]

        if loyaltyEnvironment.currentTier == .ambassador {
            sections.append(.ambassadorService)
        }

        sections.append(.promotions)
        sections.append(.wishlist)
        return sections
    }
   
    var alternateTextColor: Color {
        colorTheme.textColor.alternateText.colorValue
    }
    
    var isLoyaltyQRVAvailable: Bool {
        featureFlags.mRTLoyaltyQualifiedRateValidation
    }
    var isLoyaltyCorporateQRVAvailable: Bool {
        featureFlags.mRTLoyaltyCorporateQualifiedRateValidation
    }

    private func refreshProfile() {
        Task {
            do {
                if let altCustomerId = loyaltyEnvironment.altCustomerId {
                    try await loyaltyEnvironment.refreshProfile(altCustomerId: altCustomerId, service: loyaltyEnvironment.uxlService)
                    if isLoyaltyQRVAvailable {
                        await loyaltyEnvironment.delegate?.refreshGuestCredential()
                        try? await loyaltyEnvironment.fetchUserRelationshipInformation(isCorporateEnabled: isLoyaltyCorporateQRVAvailable)
                    }
                    triggeredRefresh = false
                }
            } catch {
                triggeredRefresh = false
            }
        }
    }

    var body: some View {
        @Bindable var environment = loyaltyEnvironment
        
        BonvoyNavigationStack(navigationControl: $environment.navigationControl) {
            VStack(spacing: 0) {
                if let guestInformation = loyaltyEnvironment.guestInformation {
                    if headingOpacity == 1 {
                        TopAccountHeading(
                            guestInformation: guestInformation,
                            scale: topHeadingScale,
                            showProfile: Binding(get: { false }, set: { _ in
                                var transaction = Transaction(animation: .easeInOut(duration: 0.35))
                                transaction.disablesAnimations = true
                                withTransaction(transaction) {
                                    environment.navigateToProfile()
                                }
                            }),
                            showLoyaltyCard: $environment.showLoyaltyCard)
                        .transition(.slide)
                    }
                }
                ZStack {
                    VStack(spacing: 0) {
                        if (progressViewAlpha > 0) {
                            ProgressView()
                                .controlSize(.large)
                                .offset(y: 48)
                                .opacity(progressViewAlpha)
                            Spacer()
                        }
                    }
                    ScrollView(.vertical) {
                        VStack(spacing: 0) {
                            if let guestInformation = loyaltyEnvironment.guestInformation {
                                BottomAccountHeading(
                                    loyaltyTier: guestInformation.loyaltyInformation.rewards.loyaltyTierLevelType,
                                    isCardMember: guestInformation.loyaltyInformation.programPartners?.coBrands.isEmpty == false,
                                    programAssociations: loyaltyEnvironment.guestInformation?.loyaltyInformation.programPartners?.associations ?? [],
                                    userRelationshipInfo: loyaltyEnvironment.userRelationshipInfo,
                                    memberSince: loyaltyEnvironment.guestInformation?.memberSince ?? Date()
                                )
                                .opacity(headingOpacity)
                                .padding(.top, 6)
                                .padding(.bottom, with: .spaceLarge)
                                .offset(y: headerOffset)
                                .padding(.top, -.space.medium)

                                // Main Section
                                VStack(space: .spaceMedium) {
                                    ForEach(homeSections, id: \.rawValue) { section in
                                        switch section {
                                        case .summary:
                                            AccountSummaryView(tier: tier)
                                        case .walletHub:
                                            WalletHubView()
                                        case .ambassadorService:
                                            AmbassadorSummaryView(
                                                contactInfo: ambassadorContactInfo,
                                                eliteSupportPhoneNumber: loyaltyEnvironment.eliteSupportPhoneNumber
                                            )
                                        case .promotions:
                                            PromotionsSummaryView()
                                        case .wishlist:
                                            MyWishlistSummaryView()
                                        }
                                        
                                    }
                                    CustomerSupportSummaryView()
                                }
                                .background(colorTheme.backgroundColor.contentBackground.colorValue)
                                .clipShape(.rect(topLeadingRadius: BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius, topTrailingRadius: BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius))
                            }
                        }
                    }
                    .scrollPosition($scrollPosition)
                    .simultaneousGesture(
                        DragGesture()
                            .onChanged { gesture in
                            }.onEnded{ _ in
                                if (headerOffset < headingHeight && headerOffset >= headingHeight / 2) {
                                    withAnimation {
                                        scrollPosition.scrollTo(y: headingHeight + SpaceToken.spaceLarge.size)
                                    }
                                } else if (headerOffset > 0 && headerOffset < headingHeight / 2) {
                                    withAnimation {
                                        scrollPosition.scrollTo(y: 0)
                                    }
                                }
                            }
                    )
                    .scrollContentBackground(.hidden)
                    .onScrollOffsetChange {
                        scrollOffset = $0
                        // ScrollView snack-back offset
                        if abs($0) > 160 && scrollOffset < 0 && !triggeredRefresh {
                            triggeredRefresh = true
                            refreshProfile()
                        }
                    }
                }
            }
            .transition(.opacity)
            .trackViewAnalytics(for: .onAppear) {
                LoyaltyAnalytics.AccountSignInModal.signedInscreenViewed
            }
            .onAppear {
                withAnimation(.linear(duration: 0.1)) {
                    headingOpacity = 1
                }
            }
            .oneTimeTask {
                if isLoyaltyQRVAvailable {
                    try? await loyaltyEnvironment.fetchUserRelationshipInformation(isCorporateEnabled: isLoyaltyCorporateQRVAvailable)
                }
            }
            .background {
                tier.loyaltyGradientHeaderView(ratio: .oneToOne)
            }
            .navigationDestination(for: AccountRootNavigation.self) { dest in
                switch dest {
                case .profile:
                    MyProfileScreen(initialContentOffset: headingHeight - headerOffset)
                case .nightsActivity:
                    NightsActivityScreen()
                case let .benefits(targetTier, isFromLoyaltyCard):
                    BenefitsScreen(activeTier: targetTier ?? tier, isFromLoyaltyCard: isFromLoyaltyCard)
                case .rewards:
                    RewardsScreen()
                case .giftCards(let presentNudge):
                    GiftCardsScreen(shouldPresentNudge: presentNudge)
                case .accountActivity:
                    AccountActivityScreen()
                case .lifetimeStatus:
                    LifetimeStatusScreen()
                case .promotionsAndOffers:
                    PromotionsAndOffersScreen()
                case .promotionDetail(let promotion, let shouldAutoRegister):
                    PromotionDetailScreen(promotion: promotion, shouldAutoRegister: shouldAutoRegister)
                case .wrapWebview(let url, let useFragmentWebView):
                    WrappedWebView(url: url, useFragmentWebView: useFragmentWebView)
                case .authenticateWebView(let url):
                    DidiSeamlessWebView(destinationURL: url)
                case .hotelDetail(let propertyCode):
                    if let delegate = loyaltyEnvironment.delegate {
                        AnyView(delegate.requestHotelDetail(with: propertyCode))
                    } else {
                        EmptyView()
                    }
                case let .promotionLoader(promotionId):
                    PromotionLoaderScreen(promotionId: promotionId)
                }
            }
            .navigationDestination(for: MyProfileNavigation.self) { $0.view }
            .navigationDestination(for: QuickAction.self) { dest in
                switch dest {
                case .accountActivity:
                    AccountActivityScreen()
                case .rewards:
                    RewardsScreen()
                case .wishlist:
                    WishlistScreen()
                case .customerSupport:
                    MemberSupportScreen()
            
                default:
                    EmptyView()
                }
                
            }
            .navigationDestination(for: WebNav.self) { $0.view }
        }
        .tint(tier.tintColor())
        .loyaltyCardSheet(isPresented: $environment.showLoyaltyCard, loyaltyEnvironment: loyaltyEnvironment)
    }

    var ambassadorContactInfo: AmbassadorContactInfo? {
        loyaltyEnvironment.guestInformation?.loyaltyInformation.rewards.ambassadorContactInfo
    }
}

#Preview(traits: .english, .loyalty, .wishlist) {
    AccountHomeScreen()
}

#Preview("AccountHomeScreen - 中文", traits: .chinese, .loyalty, .wishlist) {
    AccountHomeScreen()
}
