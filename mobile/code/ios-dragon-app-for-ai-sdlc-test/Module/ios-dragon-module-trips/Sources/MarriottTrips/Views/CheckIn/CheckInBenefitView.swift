//
//  File.swift
//  MarriottTrips
//
//  Created by mhou516 on 2025/11/7.
//

import Foundation
import SwiftUI
import CommonUI
import Common

struct CheckInBenefitView: View {

    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var trip: Trip
    @State private var showLateCheckOut = false

    var body: some View {
        if welcomeGiftMessage != nil || isComplimentaryUpgradeEligible || showLateCheckOut {
            VStack(alignment: .leading, spacing: .space.large) {
                HStack(spacing: .space.small) {
                    Text(String(localized: eliteBenefitsTitle).uppercased())
                        .textStyle(.overline)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    Image(icon: .system(type: .star_outline))
                        .constrain(width: 24, height: 24)
                        .accessibilityIdentifier("listItemTrailingIcon")
                }
                if isComplimentaryUpgradeEligible {
                    VStack(alignment: .leading, spacing: .space.medium) {
                        Text(Localizable.complimentaryUpgradeTitle)
                            .textStyle(.subtitleLarge)
                        Text(Localizable.complimentaryUpgradeBody)
                        .textStyle(.bodySmall)
                    }
                }

                if showLateCheckOut {
                    VStack(alignment: .leading, spacing: .space.medium) {
                        Text(Localizable.lateCheckoutTitle)
                            .textStyle(.subtitleLarge)
                        Text(lateCheckoutBody)
                        .textStyle(.bodySmall)
                    }
                }

                if let welcomeGiftMessage {
                    VStack(alignment: .leading, spacing: .space.medium) {
                        Text(Localizable.arrivalGiftTitle)
                            .textStyle(.subtitleLarge)
                        Text(welcomeGiftMessage)
                        .textStyle(.bodySmall)
                    }
                }
            }
            .foregroundStyle(.theme.text.defaultInverse)
            .fullWidthCardStyle(with: cardShapeStyle)
            .task {
                showLateCheckOut = await dataStore.checkLateCheckOutEligible(for: trip)
            }
        }
    }

    var cardShapeStyle: ThemeStyle {
        guard let loyalty = dataStore.loyaltyInfo else { return .theme.loyaltyGradient.member }
        switch loyalty.tierLevel {
        case .member:
            return .theme.loyaltyGradient.member
        case .silver:
            return .theme.loyaltyGradient.silver
        case .gold:
            return .theme.loyaltyGradient.gold
        case .platinum:
            return .theme.loyaltyGradient.platinum
        case .titanium:
            return .theme.loyaltyGradient.titanium
        case .ambassador:
            return .theme.loyaltyGradient.ambassador
        }
    }
    
    var eliteBenefitsTitle: LocalizedStringResource {
        guard let loyalty = dataStore.loyaltyInfo else { return Localizable.platinumEliteBenefits }
        
        switch loyalty.tierLevel {
        case .gold:
            return Localizable.goldEliteBenefits
        case .platinum:
            return Localizable.platinumEliteBenefits
        case .titanium:
            return Localizable.titaniumEliteBenefits
        case .ambassador:
            return Localizable.ambassadorEliteBenefits
        default:
            return Localizable.platinumEliteBenefits
        }
    }
    
    var isComplimentaryUpgradeEligible: Bool {
        dataStore.checkComplimentaryUpgradeEligible(for: trip)
    }

    var welcomeGiftMessage: String? {
        let message = dataStore.welcomeGiftMessage(for: trip)
        guard let message, !message.isEmpty else { return nil }
        return message
    }

    var lateCheckoutBody: LocalizedStringResource {
        guard let loyalty = dataStore.loyaltyInfo else { return .CheckIn.checkInBenefitPlatinumLateCheckoutBody }
        
        switch loyalty.tierLevelType {
        case .AMBASSADOR_ACHIEVER_MEMBER, .AMBASSADOR_REFERRAL_MEMBER:
            return .CheckIn.checkInBenefitAmbassadorLateCheckoutBody
        case .TITANIUM_ACHIEVER_MEMBER, .TITANIUM_REFERRAL_MEMBER, .TITANIUM_LIFETIME_ELITE_MEMBER:
            return .CheckIn.checkInBenefitTitaniumLateCheckoutBody
        case .PLATINUM_LIFETIME_MEMBER, .PLATINUM_ACHIEVER_MEMBER, .PLATINUM_REFERRAL_MEMBER:
            return .CheckIn.checkInBenefitPlatinumLateCheckoutBody
        case .GOLD_LIFETIME_MEMBER, .GOLD_ACHIEVER_MEMBER, .GOLD_REFERRAL_MEMBER:
            return .CheckIn.checkInBenefitGoldLateCheckoutBody
        default:
            // Fallback based on tier level
            switch loyalty.tierLevel {
            case .ambassador:
                return .CheckIn.checkInBenefitAmbassadorLateCheckoutBody
            case .titanium:
                return .CheckIn.checkInBenefitTitaniumLateCheckoutBody
            case .gold:
                return .CheckIn.checkInBenefitGoldLateCheckoutBody
            default:
                return .CheckIn.checkInBenefitPlatinumLateCheckoutBody
            }
        }
    }
}

// MARK: Localizable Strings
extension CheckInBenefitView {
    struct Localizable {
        // Elite Benefits Titles
        static var goldEliteBenefits: LocalizedStringResource {
            return .init(
                "check_in_benefit_gold_elite_title",
                defaultValue: "Gold Elite Benefits",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Gold Elite Benefits title"
            )
        }
        
        static var platinumEliteBenefits: LocalizedStringResource {
            return .init(
                "check_in_benefit_platinum_elite_title",
                defaultValue: "Platinum Elite Benefits",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Platinum Elite Benefits title"
            )
        }
        
        static var titaniumEliteBenefits: LocalizedStringResource {
            return .init(
                "check_in_benefit_titanium_elite_title",
                defaultValue: "Titanium Elite Benefits",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Titanium Elite Benefits title"
            )
        }
        
        static var ambassadorEliteBenefits: LocalizedStringResource {
            return .init(
                "check_in_benefit_ambassador_elite_title",
                defaultValue: "Ambassador Elite Benefits",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Ambassador Elite Benefits title"
            )
        }
        
        // Complimentary Upgrade
        static var complimentaryUpgradeTitle: LocalizedStringResource {
            return .init(
                "check_in_benefit_complimentary_upgrade_title",
                defaultValue: "Eligible for Complimentary Upgrade",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Complimentary upgrade title"
            )
        }
        
        static var complimentaryUpgradeBody: LocalizedStringResource {
            return .init(
                "check_in_benefit_complimentary_upgrade_body",
                defaultValue: "Based on room availability at check-in, we'll do our best to upgrade your room.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Complimentary upgrade description"
            )
        }
        
        // Late Checkout
        static var lateCheckoutTitle: LocalizedStringResource {
            return .init(
                "check_in_benefit_late_checkout_title",
                defaultValue: "Request Late Checkout",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Late checkout title"
            )
        }
        
        // Arrival Gift
        static var arrivalGiftTitle: LocalizedStringResource {
            return .init(
                "check_in_benefit_arrival_gift_title",
                defaultValue: "Welcome Gift",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Arrival gift title"
            )
        }
        
        static var arrivalGiftBody: LocalizedStringResource {
            return .init(
                "check_in_benefit_arrival_gift_body",
                defaultValue: "Enjoy a welcome gift of 1,000 points. If you prefer the food and beverage item, let us know when you arrive.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Arrival gift description"
            )
        }
    }
}
