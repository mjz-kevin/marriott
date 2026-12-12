//
//  TripDetailsLoyaltySection.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/21/25.
//

import SwiftUI
import CommonUI
import Common

struct TripDetailsLoyaltySection: View {
    let loyaltyInfo: SharedLoyaltyInfo
    @Environment(\.navControl) var navControl
    @Environment(\.colorTheme) var colorTheme


    var tier: LoyaltyTier {
        loyaltyInfo.tierLevel
    }
    
    var activeBenefitCount: Int {
        loyaltyInfo.activeBenefitCount
    }
    
    var body: some View {
        Button {
            navControl.push(ExternalDestination.loyaltyBenefitsView(tier: tier))
        } label: {
            HStack {
                HStack {
                    LoyaltyStarShape()
                        .fill(loyaltyInfo.tierLevel.backgroundGraident())
                        .frame(width: 24, height: 24)
                        .overlay {
                            Image(icon: .loyalty(type: .elite_status))
                                .resizable()
                                .padding(6)
                                .foregroundStyle(colorTheme.iconColor.iconDefaultInverse.colorValue)
                                .accessibilityIdentifier("tierBadge")
                        }
                        .accessibilityIdentifier("loyaltyIcon")

                    Text(tier.localizedName)
                        .textStyle(.labelExtraSmall)
                        .foregroundStyle(.theme.text.default)
                        .accessibilityIdentifier("tierLevel")
                }
                Spacer()
                HStack(spacing: 0) {
                    Text(tier.privilegeDescription(count: activeBenefitCount))
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.default)
                        .accessibilityIdentifier("privilegeDescription")
                    Image.icon(.system(type: .arrow_right), size: .extraSmall)
                        .accessibilityIdentifier("loyaltyChevron")
                }
                .foregroundStyle(tier.textColor)
            }
        }
        .padding(.horizontal, .space.xLarge)
        .padding(.vertical, .space.medium)
        .accessibilityIdentifier("loyaltyInfoButton")
    }
    
}

fileprivate extension LoyaltyTier {
    
    var localizedName: LocalizedStringResource {
        switch self {
        case .member:
            TripDetailsScreen.Localizable.loyaltyMemberTier
        case .silver:
            TripDetailsScreen.Localizable.loyaltySilverTier
        case .gold:
            TripDetailsScreen.Localizable.loyaltyGoldTier
        case .platinum:
            TripDetailsScreen.Localizable.loyaltyPlatinumTier
        case .titanium:
            TripDetailsScreen.Localizable.loyaltyTitaniumTier
        case .ambassador:
            TripDetailsScreen.Localizable.loyaltyAmbassadorTier
        }
    }
    
    func privilegeDescription(count: Int) -> LocalizedStringResource {
        TripDetailsScreen.Localizable.loyaltyPrivilegesCount(count)
    }
    
    var textColor: Color {
        switch self {
        case .member:
            Color.loyaltySolid.memberSolid
        case .silver:
            Color.loyaltySolid.memberSilver
        case .gold:
            Color.loyaltySolid.goldSolid
        case .platinum:
            Color.loyaltySolid.platinumSolid
        case .titanium:
            Color.loyaltySolid.titaniumSolid
        case .ambassador:
            Color.loyaltySolid.ambassadorSolid
        }
        
    }
    
//    var asdf: ThemeStyle {
//        ThemeStyle(token: gradient)
//    }
    
}

extension TripDetailsLoyaltySection {
    
//    enum LoyaltyTier {
//        case member
//        case silver
//        case gold
//        case platinum
//        case titanium
//        case ambassador
//        
//        var localizedName: LocalizedStringResource {
//            switch self {
//            case .member:
//                TripDetailsScreen.Localizable.loyaltyMemberTier
//            case .silver:
//                TripDetailsScreen.Localizable.loyaltySilverTier
//            case .gold:
//                TripDetailsScreen.Localizable.loyaltyGoldTier
//            case .platinum:
//                TripDetailsScreen.Localizable.loyaltyPlatinumTier
//            case .titanium:
//                TripDetailsScreen.Localizable.loyaltyTitaniumTier
//            case .ambassador:
//                TripDetailsScreen.Localizable.loyaltyAmbassadorTier
//            }
//        }
//        
//        func privilegeDescription(count: Int) -> LocalizedStringResource {
//            TripDetailsScreen.Localizable.loyaltyPrivilegesCount(count)
//        }
//        
//        var gradient: ThemeStyleToken.LoyaltyGradient {
//            ThemeStyleToken.LoyaltyGradient.ambassador
//        }
//        
//        var asdf: ThemeStyle {
//            ThemeStyle(token: gradient)
//        }
//    }
    
    struct LoyaltyStarShape: Shape {
        func path(in rect: CGRect) -> Path {
            var path = Path()
            
            let center = CGPoint(x: rect.midX, y: rect.midY)
            let outerRadius = min(rect.width, rect.height) / 2
            let innerRadius = outerRadius * 0.90
            
            let numberOfPoints = 16
            let angleIncrement = (2 * .pi) / CGFloat(numberOfPoints * 2)
            let startAngle = -.pi / 2.0
            
            for i in 0..<(numberOfPoints * 2) {
                let angle = startAngle + (CGFloat(i) * angleIncrement)
                let radius = i % 2 == 0 ? outerRadius : innerRadius
                
                let point = CGPoint(
                    x: center.x + radius * cos(angle),
                    y: center.y + radius * sin(angle)
                )
                
                if i == 0 {
                    path.move(to: point)
                } else {
                    path.addLine(to: point)
                }
            }
            
            path.closeSubpath()
            
            return path
        }
    }
}

extension TripDetailsScreen.Localizable {

    static var loyaltyMemberTier: LocalizedStringResource {
        return .init(
            "trip_detail_loyalty_member_tier",
            defaultValue: "Member",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Trip Detail Loyalty Member Tier"
        )
    }

    static var loyaltySilverTier: LocalizedStringResource {
        return .init(
            "trip_detail_loyalty_silver_tier",
            defaultValue: "Silver Elite",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Trip Detail Loyalty Silver Tier"
        )
    }

    static var loyaltyGoldTier: LocalizedStringResource {
        return .init(
            "trip_detail_loyalty_gold_tier",
            defaultValue: "Gold Elite",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Trip Detail Loyalty Gold Tier"
        )
    }

    static var loyaltyPlatinumTier: LocalizedStringResource {
        return .init(
            "trip_detail_loyalty_platinum_tier",
            defaultValue: "Platinum Elite",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Trip Detail Loyalty Platinum Tier"
        )
    }

    static var loyaltyTitaniumTier: LocalizedStringResource {
        return .init(
            "trip_detail_loyalty_titanium_tier",
            defaultValue: "Titanium Elite",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Trip Detail Loyalty Titanium Tier"
        )
    }

    static var loyaltyAmbassadorTier: LocalizedStringResource {
        return .init(
            "trip_detail_loyalty_ambassador_tier",
            defaultValue: "Ambassador Elite",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Trip Detail Loyalty Ambassador Tier"
        )
    }

    static func loyaltyPrivilegesCount(_ count: Int) -> LocalizedStringResource {
        return .init(
            "trip_detail_loyalty_privileges_count",
            defaultValue: "You can enjoy ^[\(count) exclusive privilege](inflect: true)",
            table: "Trip Details",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Trip Detail Loyalty Privileges Count with pluralization"
        )
    }

}

#Preview(traits: .sizeThatFitsLayout, .chinese, .english) {
    let loyaltyInfo = SharedLoyaltyInfo(altCustomerId: "alter123.U1", memberNumber: "123", currentPointsBalance: 100, freeNightAwardsCount: 5, nightlyUpgradeAwardsCount: 5, nightlyUpgradeAwardDetails: [], certificates: "",  tierLevel: .gold, tierLevelType: .GOLD_ACHIEVER_MEMBER, givenName: "", surname: "", enrollmentDate: Date.now, promoCodeWithStatus: nil, memberCountry: nil, memberState: nil, isTransacationalPushOn: false, countOfPhones: 0)
    
    TripDetailsLoyaltySection(loyaltyInfo: loyaltyInfo)
    
}
