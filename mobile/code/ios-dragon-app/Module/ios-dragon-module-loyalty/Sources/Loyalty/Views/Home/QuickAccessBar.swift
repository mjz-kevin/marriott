//
//  QuickAccessBar.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/11/24.
//

import SwiftUI
import CommonUI


enum QuickAction: String, Hashable, CaseIterable {
    case accountActivity = "Account Activity"
    case rewards = "Rewards"
    case trips = "Trips"
    case wishlist = "Wishlist"
    case customerSupport = "Customer Support"
//    case personalInformation = "personal information"
    
    var label: LocalizedStringResource {
        switch self {
        case .accountActivity: Localizable.quickActionAccountActivity // "Account Activity" // 账户活动
        case .rewards: Localizable.quickActionRewards // "Rewards" // 我的礼赏
        case .trips: Localizable.quickActionTrips // "Trips" // 我的行程
        case .wishlist: Localizable.quickActionWishlist // "Wishlist" // 我的收藏
        case .customerSupport: Localizable.quickActionCustomerSupport // "Customer Support" // 客户支持
//        default: LocalizedStringResource(stringLiteral: self.rawValue)
        }
    }
    
    var icon: Icon {
        switch self {
            case .accountActivity: .loyalty(type: .points_wallet)
            case .rewards: .hospitality(type: .promotion_achieved)
            case .trips: .hospitality(type: .trips)
            case .wishlist: .system(type: .heart_outline)
            case .customerSupport: .system(type: .customer_support)
//            case .personalInformation: .system(type: .account)
        }
    }
    
    struct Localizable {
        static var quickActionAccountActivity: LocalizedStringResource {
            .init(
                "quick_action_account_activity",
                defaultValue: "Account Activities",
                table: "Loyalty",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Account Activity"
            )
        }

        static var quickActionRewards: LocalizedStringResource {
            .init(
                "quick_action_rewards",
                defaultValue: "My Rewards",
                table: "Loyalty",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Rewards"
            )
        }

        static var quickActionTrips: LocalizedStringResource {
            .init(
                "quick_action_trips",
                defaultValue: "My Trips",
                table: "Loyalty",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Trips"
            )
        }

        static var quickActionWishlist: LocalizedStringResource {
            .init(
                "quick_action_wishlist",
                defaultValue: "Wishlist",
                table: "Loyalty",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Wishlist"
            )
        }

        static var quickActionCustomerSupport: LocalizedStringResource {
            .init(
                "quick_action_customer_support",
                defaultValue: "Customer Support",
                table: "Loyalty",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Quick Action - Customer Support"
            )
        }
    }
}

struct QuickAccessBar: View {
    @Environment(\.appConfig) var appConfig
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.analytics) var analytics
    
    var awards: [GuestAward]
    var previousAwardCount: Int
    var quickAccessSize: CGFloat {
        76
    }
    
    @State var showPhoneAlert: Bool = false
    var customerSupportPhone: String {
        appConfig.phoneNumber(for: .rewardsLoginHelp, locale: LoyaltyUXLConstants.chineseCountryCode) ?? ""
    }
    
    var body: some View {
        ScrollableHStack(type: .fixedWidthLarge) {
            ForEach(QuickAction.allCases, id: \.self) { action in
                if action == .trips {
                    // For trips, use a Button that calls the delegate
                    Button {
                        loyaltyEnvironment.delegate?.requestTripsExperience()
                        analytics.track(event: LoyaltyAnalytics.AccountLanding.tripsCTA)
                    } label: {
                        CircularQuickActionCardView(icon: action.icon, title: action.label, size: quickAccessSize)
                    }
                    .buttonStyle(.navStyle)
                    .accessibilityIdentifier("\(action)Button")
                } else if action == .customerSupport {
                    // For trips, use a Button that calls the delegate
                    Button {
                        showPhoneAlert.toggle()
                        analytics.track(event: LoyaltyAnalytics.AccountLanding.customerSupportCTA)
                    } label: {
                        CircularQuickActionCardView(icon: action.icon, title: action.label, size: quickAccessSize)
                    }
                    .buttonStyle(.navStyle)
                    .accessibilityIdentifier("\(action)Button")
                    
                } else {
                    // For other actions, use NavigationLink
                    NavigationLink(value: action) {
                        CircularQuickActionCardView(icon: action.icon, title: action.label, size: quickAccessSize)
                            .overlay(alignment: .topTrailing) {
                                if action == .rewards, awardsCount > 0 {
                                    let (label, isNumber) = rewardsBadgeLabel
                                    if isNumber {
                                        Text(label)
                                            .textStyle(.labelExtraSmall)
                                            .foregroundStyle(.theme.text.defaultInverse)
                                            .background {
                                                Circle()
                                                    .foregroundStyle(.theme.solidOverlay.solid)
                                                    .frame(width: SpaceToken.demiXLarge.size, height: SpaceToken.demiXLarge.size)
                                            }
                                            .offset(x: -8, y: 2)
                                            .accessibilityElement(children: .contain)
                                            .accessibilityIdentifier("rewardsBadgeLabel")
                                    } else {
                                        Text(label)
                                            .textStyle(.bodyExtraSmall)
                                            .foregroundStyle(.theme.text.defaultInverse)
                                            .padding(.horizontal, with: .spaceSmall)
                                            .background {
                                                UnevenRoundedRectangle (
                                                    cornerRadii: .init(
                                                        topLeading: BorderStyleModifier.BorderRadius.borderRadiusSmall.radius,
                                                        bottomLeading: 0,
                                                        bottomTrailing: BorderStyleModifier.BorderRadius.borderRadiusSmall.radius,
                                                        topTrailing: BorderStyleModifier.BorderRadius.borderRadiusSmall.radius
                                                    ),
                                                    style: .circular
                                                )
                                                .foregroundStyle(Color.standard.accent10.opacity(0.8))
                                            }
                                            .offset(x: 4, y: -2)
                                            .accessibilityElement(children: .contain)
                                            .accessibilityIdentifier("rewardsBadgeLabel")
                                    }
                                }
                            }
                    }
                    .buttonStyle(.navStyle)
                    .trackInteractionAnalytics(for: .onTap, {
                        action == .accountActivity ?
                        LoyaltyAnalytics.AccountLanding.accountActivityCTA :
                        (action == .rewards ? LoyaltyAnalytics.AccountLanding.rewardsCTA :
                            LoyaltyAnalytics.AccountLanding.wishlistCTA)
                    })
                    .accessibilityIdentifier("\(action)Button")
                }
            }
        }
        .alert(LocalizedStringResource.Loyalty.quickAccessCallPhone(customerSupportPhone).toString(),
               isPresented: $showPhoneAlert) {
            Button(PaymentMethodEditScreen.Localizable.removeCardDialogCancel) {}
            Button(LocalizedStringResource.Loyalty.quickAccessCallPhoneText.toString()) {
                UIApplication.openPhone(customerSupportPhone)
            }
        }
        .padding(.bottom, SpaceToken.spaceXLarge.size)
        .scrollClipDisabled()
        .accessibilityIdentifier("quickActionBar")
    }
    
    var awardsCount: Int {
        awards.reduce(0) { $0 + $1.count }
    }
    
    /// Returns the badge label and a boolean that indicates if the badge label is a number or not
    /// / Returns: The badge label and a boolean true if the badge label is a number or false if it's not
    var rewardsBadgeLabel: (LocalizedStringResource, Bool) {
        let expiringAwardsCount = awards.filter { $0.expires.adding(.day, value: -60) < Date() }.reduce(0) { $0 + $1.count }
        if expiringAwardsCount > 0 {
            return (LocalizedStringResource("Expiring Soon", bundle: .atURL(Bundle.module.bundleURL)), false)
        } else {
            if previousAwardCount >= 0 && awardsCount > previousAwardCount {
                return (LocalizedStringResource("New", bundle: .atURL(Bundle.module.bundleURL)), false)
            } else if awardsCount > 0 {
                return (LocalizedStringResource(stringLiteral: String(awardsCount)), true)
            } else {
                return (LocalizedStringResource(stringLiteral: ""), false)
            }
        }
    }
}



#Preview("Quick Access Bar", traits: .english) {
    let defaultAwards = [GuestAward(type: .freeNightAward, name: "", expires: Date().adding(.day, value: 61), count: 1)]
    let expiringAwards = [GuestAward(type: .freeNightAward, name: "", expires: Date().adding(.day, value: 3), count: 1)]
    NavigationStack {
        VStack {
            QuickAccessBar(awards: [], previousAwardCount: 0)
                .safeAreaPadding(SpaceToken.spaceXLarge.size)
                .tint(.loyaltyGradient.silverMiddle)
                .navigationDestination(for: QuickAction.self) { dest in
                    Text(dest.rawValue)
                }
            
            
            QuickAccessBar(awards: expiringAwards, previousAwardCount: 0)
                .safeAreaPadding(SpaceToken.spaceXLarge.size)
                .tint(.loyaltyGradient.silverMiddle)
                .navigationDestination(for: QuickAction.self) { dest in
                    Text(dest.rawValue)
                }
            
            
            QuickAccessBar(awards: defaultAwards, previousAwardCount: 0)
                .safeAreaPadding(SpaceToken.spaceXLarge.size)
                .tint(.loyaltyGradient.silverMiddle)
                .navigationDestination(for: QuickAction.self) { dest in
                    Text(dest.rawValue)
                }
        }
        .navigationTitle("Quick Access Bar")
    }
        
}
