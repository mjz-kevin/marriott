//
//  Benefit.swift
//
//  Created by Bain Kennedy on 10/9/24.
//
import Foundation
import CommonUI
import Common
import CommonData

struct Benefit: Sendable, Identifiable, Hashable {
    var id: String = UUID().uuidString
    
    var icon: Icon
    var name: String
    var shortName: String?
    
    var isPartnerBenefit: Bool = false
    
    var description: String
    var requiredTier: LoyaltyTier = .member
    
    var chartItems: [BenefitChartItem] = []
    var ctaLabel: String?
    var ctaLink: String?
    var toolTip: String?
    var disclaimer: String?
        
    static func == (lhs: Benefit, rhs: Benefit) -> Bool {
        lhs.name == rhs.name && lhs.shortName == rhs.shortName
    }
   
    func activeBenefit(for tier: LoyaltyTier) -> Bool {
        return tier >= requiredTier
    }
    
    func copyAndChange<T>(path: WritableKeyPath<Benefit, T>, to value: T, requiredTier: LoyaltyTier? = nil) -> Benefit {
        var clone = self
        clone.id = UUID().uuidString
        if let requiredTier {
            clone.requiredTier = requiredTier
        }
        clone[keyPath: path] = value
        return clone
    }
}

struct BenefitChartItem: Hashable {
    var tier: LoyaltyTier
    var description: String
    var shortName: String
    var tierLabel: String?
    
    static func == (lhs: BenefitChartItem, rhs: BenefitChartItem) -> Bool {
        lhs.tier == rhs.tier && lhs.description == rhs.description && lhs.tierLabel == rhs.tierLabel
    }
}

struct LoyaltyBenefits {
    func benefits(for tier:  LoyaltyTier = .member) -> [Benefit] {
        let containsDidiFeature: Bool = FeatureFlagsManager.shared.configuration.featureFlags.mMRTLoyaltyDidiFeatureEnabled
        var list: [Benefit] = []
        switch (tier) {
        case .member:
            list = memberActiveBenefitList + memberInactiveBenefitList
        case .silver:
            list = silverActiveBenefitList + silverInactiveBenefitList
        case .gold:
            list = goldActiveBenefitList + goldInactiveBenefitList
        case .platinum:
            list = platinumActiveBenefitList + platinumInactiveBenefitList
        case .titanium:
            list = titaniumActiveBenefitList + titaniumInactiveBenefitList
        case .ambassador:
            list = ambassadorActiveBenefitList + ambassadorInactiveBenefitList
        }
        
        if !containsDidiFeature {
            list.remove(benefitDidiSeamlessAuth)
        }
        return list
    }
    
    func activeBenefitCount(for tier: LoyaltyTier = .member) -> Int {
        return benefits(for: tier).filter {
            $0.requiredTier <= tier
        }.count
    }
    
    func outSignedStateBenefits(for  tier:  LoyaltyTier = .member) -> [Benefit] {
        switch (tier) {
        case .member:
            [
                benefitExclusiveRates,
                benefitMobileKey,
                benefitInstantRedemption
            ]
        case .silver:
            [
                benefitBonusPointsSilver,
                benefitUltimateReservation,
                benefitLateCheckoutPriority
            ]
        case .gold:
            [
                benefitBonusPointsGold,
                benefitEnhancedRoomUpgrade,
                benefitWelcomeGift
            ]
        case .platinum:
            [
                benefitBonusPointsPlatinum,
                benefitAnnualChoiceBenefit,
                benefitLoungeAccess
            ]
        case .titanium:
            [
                benefitBonusPointsTitanium,
                benefitEliteSupport,
                benefit48HourGuarantee
            ]
        case .ambassador:
            [
                benefitAmbassadorService,
                benefitYour24,
                benefitHertzAmbassador
            ]
        }
    }
}

let benefitAmbassadorService = Benefit(
    icon: Icon.loyalty(type: .ambassador),
    name: LocalizedStringResource.Benefits.benefitAmbassadorName.toString(),
    description: LocalizedStringResource.Benefits.benefitAmbassadorDescription.toString(),
    requiredTier: .ambassador,
    toolTip: LocalizedStringResource.Benefits.benefitTooltip(LoyaltyTier.ambassador.localizedName.toString()).toString())

let benefitYour24 = Benefit(
    icon: Icon.loyalty(type: .your_24),
    name: LocalizedStringResource.Benefits.benefitYour24Name.toString(),
    description: LocalizedStringResource.Benefits.benefitYour24Description.toString(),
    requiredTier: .ambassador,
    toolTip: LocalizedStringResource.Benefits.benefitTooltip(LoyaltyTier.ambassador.localizedName.toString()).toString(),
    disclaimer: LocalizedStringResource.Benefits.benefitYour24Disclaimer.toString())

let benefitBonusPointsTitanium = Benefit(
    icon: .loyalty(type: .more_points_on_stays),
    name: LocalizedStringResource.Benefits.benefitBonusPointsName.toString(),
    shortName: LocalizedStringResource.Benefits.benefitBonusPointsNameForTitanium.toString(),
    description: LocalizedStringResource.Benefits.benefitBonusPointsDescription.toString(),
    requiredTier: .titanium,
    chartItems: [
        BenefitChartItem(tier: .silver,
                         description: LocalizedStringResource.Benefits.benefitBonusPointsDescriptionForSilver.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitBonusPointsDescriptionForSilver.toString()),
        BenefitChartItem(tier: .gold,
                         description: LocalizedStringResource.Benefits.benefitBonusPointsDescriptionForGold.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitBonusPointsDescriptionForGold.toString()),
        BenefitChartItem(tier: .platinum,
                         description: LocalizedStringResource.Benefits.benefitBonusPointsDescriptionForPlatinum.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitBonusPointsDescriptionForPlatinum.toString()),
        BenefitChartItem(tier: .titanium,
                         description: LocalizedStringResource.Benefits.benefitBonusPointsDescriptionForTitanium.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitBonusPointsDescriptionForTitanium.toString()),
    ],
    disclaimer: LocalizedStringResource.Benefits.benefitBonusPointsExtraTerms.toString())

let benefitBonusPointsPlatinum = benefitBonusPointsTitanium
    .copyAndChange(path: \.shortName,
                   to: LocalizedStringResource.Benefits.benefitBonusPointsNameForPlatinum.toString(),
                   requiredTier: .platinum)

let benefitBonusPointsGold = benefitBonusPointsTitanium
    .copyAndChange(path: \.shortName,
                   to: LocalizedStringResource.Benefits.benefitBonusPointsNameForGold.toString(),
                   requiredTier: .gold)

let benefitBonusPointsSilver = benefitBonusPointsTitanium
    .copyAndChange(path: \.shortName,
                   to: LocalizedStringResource.Benefits.benefitBonusPointsNameForSilver.toString(),
                   requiredTier: .silver)

let benefitHertzAmbassador = Benefit(
    icon: .hospitality(type: .car_rental),
    name: LocalizedStringResource.Benefits.benefitHertzGoldPlusName.toString(),
    shortName: LocalizedStringResource.Benefits.benefitHertzPresidentsCircleName.toString(),
    isPartnerBenefit: true,
    description: LocalizedStringResource.Benefits.benefitHertzGoldPlusDescription.toString(),
    requiredTier: .ambassador,
    chartItems: [
        BenefitChartItem(tier: .platinum,
                         description: LocalizedStringResource.Benefits.benefitHertzGoldPlusDescriptionForPlatinum.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitHertzGoldPlusName.toString()),
        BenefitChartItem(tier: .titanium,
                         description: LocalizedStringResource.Benefits.benefitHertzGoldPlusDescriptionForTitanium.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitHertzGoldPlusName.toString()),
        BenefitChartItem(tier: .ambassador,
                         description: LocalizedStringResource.Benefits.benefitHertzGoldPlusDescriptionForAmbassador.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitHertzGoldPlusName.toString())
    ],
    ctaLabel: LocalizedStringResource.Benefits.benefitCtaLinkYourAccountLabel.toString(),
    ctaLink: "https://mrhertzstatus.com/MemberStat",
)

let benefitHertzTitanium = benefitHertzAmbassador
    .copyAndChange(path: \.shortName,
                   to: LocalizedStringResource.Benefits.benefitHertzFiveStarName.toString(),
                   requiredTier: .titanium)

let benefitHertzPlatinum = benefitHertzAmbassador
    .copyAndChange(path: \.shortName,
                   to: LocalizedStringResource.Benefits.benefitHertzFastTrackName.toString(),
                   requiredTier: .platinum)

let benefitHertzRewards = benefitHertzAmbassador
    .copyAndChange(path: \.shortName,
                   to: LocalizedStringResource.Benefits.benefitHertzGoldPlusName.toString(),
                   requiredTier: .platinum)

let benefitUltimateReservation = Benefit(
    icon: .loyalty(type: .ultimate_reservation_guarantee),
    name: LocalizedStringResource.Benefits.benefitUltimateReservationGuaranteeName.toString(),
    description: LocalizedStringResource.Benefits.benefitUltimateReservationGuaranteeDescription.toString(),
    requiredTier: .silver,
    toolTip: LocalizedStringResource.Benefits.benefitTooltip(LoyaltyTier.silver.localizedName.toString()).toString())

let benefitLateCheckout4pm = Benefit(
    icon: .hospitality(type: .late_check_out),
    name: LocalizedStringResource.Benefits.benefitLateCheckoutName.toString(),
    shortName: LocalizedStringResource.Benefits.benefitLateCheckoutName4Pm.toString(),
    description: LocalizedStringResource.Benefits.benefitLateCheckoutDescription.toString(),
    requiredTier: .platinum,
    chartItems: [
        BenefitChartItem(tier: .silver,
                         description: LocalizedStringResource.Benefits.benefitLateCheckoutDescriptionForSilver.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitLateCheckoutName.toString()),
        BenefitChartItem(tier: .gold,
                         description: LocalizedStringResource.Benefits.benefitLateCheckoutDescriptionForGold.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitLateCheckoutName2Pm.toString()),
        BenefitChartItem(tier: .platinum,
                         description: LocalizedStringResource.Benefits.benefitLateCheckoutDescriptionForPlatinum.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitLateCheckoutName4Pm.toString())
    ],
    disclaimer: LocalizedStringResource.Benefits.benefitLateCheckoutDisclaimer.toString())

let benefitLateCheckout2pm = benefitLateCheckout4pm
    .copyAndChange(path: \Benefit.shortName,
                   to: LocalizedStringResource.Benefits.benefitLateCheckoutName2Pm.toString(),
                   requiredTier: .gold)

let benefitLateCheckoutPriority = benefitLateCheckout4pm
    .copyAndChange(path: \Benefit.shortName,
                   to: LocalizedStringResource.Benefits.benefitLateCheckoutName.toString(),
                   requiredTier: .silver)

let benefitWelcomeGift = Benefit(
    icon: .hospitality(type: .gift),
    name: LocalizedStringResource.Benefits.benefitWelcomeGiftName.toString(),
    description: LocalizedStringResource.Benefits.benefitWelcomeGiftDescription.toString(),
    requiredTier: .gold,
    chartItems: [
        BenefitChartItem(tier: .gold,
                         description: LocalizedStringResource.Benefits.benefitWelcomeGiftDescriptionForGold.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitWelcomeGiftName.toString()),
        BenefitChartItem(tier: .platinum,
                         description: LocalizedStringResource.Benefits.benefitWelcomeGiftDescriptionForPlatinum.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitWelcomeGiftName.toString())
    ],
    ctaLabel: LocalizedStringResource.Benefits.benefitCtaMoreDetailsLabel.toString(),
    ctaLink: "https://www.marriott.com/loyalty/member-benefits/guarantee.mi")

let benefitEnhancedRoomUpgrade = Benefit(
    icon: .loyalty(type: .all_suite_room),
    name: LocalizedStringResource.Benefits.benefitEnhancedRoomUpgradeName.toString(),
    description: LocalizedStringResource.Benefits.benefitEnhancedRoomUpgradeDescription.toString(),
    requiredTier: .gold,
    chartItems: [
        BenefitChartItem(tier: .gold,
                         description: LocalizedStringResource.Benefits.benefitEnhancedRoomUpgradeDescriptionForGold.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitEnhancedRoomUpgradeName.toString()),
        BenefitChartItem(tier: .platinum,
                         description: LocalizedStringResource.Benefits.benefitEnhancedRoomUpgradeDescriptionForPlatinum.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitEnhancedRoomUpgradeName.toString())
    ],
    disclaimer: LocalizedStringResource.Benefits.benefitEnhancedRoomUpgradeDisclaimer.toString())

let benefitLoungeAccess = Benefit(
    icon: .loyalty(type: .lounge_access),
    name: LocalizedStringResource.Benefits.benefitLoungeAccessName.toString(),
    description: LocalizedStringResource.Benefits.benefitLoungeAccessDescription.toString(),
    requiredTier: .platinum,
    ctaLabel: LocalizedStringResource.Benefits.benefitCtaMoreDetailsLabel.toString(),
    ctaLink: "https://www.marriott.com/loyalty/member-benefits/guarantee.mi",
    toolTip: LocalizedStringResource.Benefits.benefitTooltip(LoyaltyTier.platinum.localizedName.toString()).toString())

let benefitAnnualChoiceBenefit = Benefit(
    icon: .hospitality(type: .gift),
    name: LocalizedStringResource.Benefits.benefitAnnualChoiceName.toString(),
    description: LocalizedStringResource.Benefits.benefitAnnualChoiceDescription.toString(),
    requiredTier: .platinum,
    ctaLabel: LocalizedStringResource.Benefits.benefitCtaMoreDetailsLabel.toString(),
    ctaLink: "https://choice-benefit.marriott.com/en-us",
    toolTip: LocalizedStringResource.Benefits.benefitTooltip(LoyaltyTier.platinum.localizedName.toString()).toString())

let benefit48HourGuarantee = Benefit(
    icon: .loyalty(type: .fortyeight_hour_guarantee),
    name: LocalizedStringResource.Benefits.benefitGuarantee48HourName.toString(),
    description: LocalizedStringResource.Benefits.benefitGuarantee48HourDescription.toString(),
    requiredTier: .titanium,
    ctaLabel: LocalizedStringResource.Benefits.benefitCtaMoreDetailsLabel.toString(),
    ctaLink: "https://www.marriott.com/loyalty/member-benefits/guarantee.mi",
    toolTip: LocalizedStringResource.Benefits.benefitTooltip(LoyaltyTier.titanium.localizedName.toString()).toString())

let benefitEliteSupport = Benefit(
    icon: .hospitality(type: .service_request),
    name: LocalizedStringResource.Benefits.benefitEliteSupportName.toString(),
    description: LocalizedStringResource.Benefits.benefitEliteSupportDescription.toString(),
    requiredTier: .platinum,
    toolTip: LocalizedStringResource.Benefits.benefitTooltip(LoyaltyTier.platinum.localizedName.toString()).toString())

let benefitEmiratesSkywards = Benefit(
    icon: .hospitality(type: .airport),
    name: LocalizedStringResource.Benefits.benefitEmiratesSkywardsName.toString(),
    isPartnerBenefit: true,
    description: LocalizedStringResource.Benefits.benefitEmiratesSkywardsDescription.toString(),
    requiredTier: .gold,
    chartItems: [
        BenefitChartItem(tier: .gold,
                         description: LocalizedStringResource.Benefits.benefitEmiratesSkywardsDescriptionForGold.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitEmiratesSkywardsName.toString()),
        BenefitChartItem(tier: .platinum,
                         description: LocalizedStringResource.Benefits.benefitEmiratesSkywardsDescriptionForPlatinum.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitEmiratesSkywardsName.toString()),
    ],
    ctaLabel: LocalizedStringResource.Benefits.benefitCtaLinkYourAccountLabel.toString(),
    ctaLink: "https://your-world-rewards.marriott.com/")

let benefitUnitedMileagePlus = Benefit(
    icon: .hospitality(type: .airport),
    name: LocalizedStringResource.Benefits.benefitUnitedMileagePlusName.toString(),
    isPartnerBenefit: true,
    description: LocalizedStringResource.Benefits.benefitUnitedMileagePlusDescription.toString(),
    requiredTier: .titanium,
    ctaLabel: LocalizedStringResource.Benefits.benefitCtaLinkYourAccountLabel.toString(),
    ctaLink: "https://travel-partner.marriott.com/united",
    toolTip: LocalizedStringResource.Benefits.benefitTooltip(LoyaltyTier.titanium.localizedName.toString()).toString())

let benefitWiFi = Benefit(
    icon: .hospitality(type: .wifi),
    name: LocalizedStringResource.Benefits.benefitComplementaryWiFiShortName.toString(),
    description: LocalizedStringResource.Benefits.benefitComplementaryWiFiDescription.toString())

let benefitExclusiveRates = Benefit(
    icon: .loyalty(type: .member_rates),
    name: LocalizedStringResource.Benefits.benefitExclusiveRatesName.toString(),
    description: LocalizedStringResource.Benefits.benefitExclusiveRatesDescription.toString())

let benefitInstantRedemption = Benefit(
    icon: .hospitality(type: .gift),
    name: LocalizedStringResource.Benefits.benefitInstantredemptionName.toString(),
    description: LocalizedStringResource.Benefits.benefitInstantredemptionDescription.toString(),
    ctaLabel: LocalizedStringResource.Benefits.benefitCtaMoreDetailsLabel.toString(),
    ctaLink: "https://www.marriott.com/loyalty/redeem.mi")

let benefitCashPlusPoints = Benefit(
    icon: .loyalty(type: .cash_and_points),
    name: LocalizedStringResource.Benefits.benefitCashpluspointsName.toString(),
    description: LocalizedStringResource.Benefits.benefitCashpluspointsDescription.toString(),
    ctaLabel: LocalizedStringResource.Benefits.benefitCtaMoreDetailsLabel.toString(),
    ctaLink: "https://www.marriott.com/loyalty/redeem/hotels/cash-points.mi")

let benefitDidiSeamlessAuth = Benefit(
    icon: .hospitality(type: .didi),
    name: LocalizedStringResource.Benefits.benefitDidiTitle.toString(),
    isPartnerBenefit: true,
    description: LocalizedStringResource.Benefits.benefitDidiDescription.toString(),
    ctaLabel: LocalizedStringResource.Benefits.benefitCtaMoreDetailsLabel.toString(),
    ctaLink: DidiAuthenticator.benefitsURLPath)

let benefitSixt = Benefit(
    icon: .hospitality(type: .car_rental),
    name: LocalizedStringResource.Benefits.benefitSixtName.toString(),
    shortName: LocalizedStringResource.Benefits.benefitSixtName.toString(),
    isPartnerBenefit: true,
    description: LocalizedStringResource.Benefits.benefitSixtDescription.toString(),
    requiredTier: .member,
    chartItems: [
        BenefitChartItem(tier: .member,
                         description: LocalizedStringResource.Benefits.benefitSixtStatusExpress.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitSixtName.toString()),
        BenefitChartItem(tier: .silver,
                         description: LocalizedStringResource.Benefits.benefitSixtStatusGold.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitSixtNameSilver.toString()),
        BenefitChartItem(tier: .gold,
                         description: LocalizedStringResource.Benefits.benefitSixtStatusPlatinum.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitSixtNameGoldPlatinum.toString(),
                         tierLabel: LocalizedStringResource.Benefits.benefitSixtTierLabelGoldPlatinum.toString()),
        BenefitChartItem(tier: .titanium,
                         description: LocalizedStringResource.Benefits.benefitSixtStatusDiamond.toString(),
                         shortName: LocalizedStringResource.Benefits.benefitSixtNameTitaniumAmbassador.toString(),
                         tierLabel: LocalizedStringResource.Benefits.benefitSixtTierLabelTitaniumAmbassador.toString()),
    ],
    ctaLabel: LocalizedStringResource.Benefits.benefitCtaLinkYourAccountLabel.toString(),
    ctaLink: "https://www.sixt.com/funnel/#/b2bregistration?b2b_token=4b11c5e4-4394-0597-5e8a-02c2763f5d00",
    disclaimer: LocalizedStringResource.Benefits.benefitSixtDisclaimer.toString())

let benefitSixtSilver = benefitSixt
    .copyAndChange(path: \.name,
                   to: LocalizedStringResource.Benefits.benefitSixtNameSilver.toString())
    .copyAndChange(path: \.shortName,
                   to: LocalizedStringResource.Benefits.benefitSixtNameSilver.toString(),
                   requiredTier: .silver)
    .copyAndChange(path: \.ctaLink,
                   to: "https://www.sixt.com/funnel/#/b2bregistration?b2b_token=266301a9-2118-26ed-52e1-ef822ae7ae66")

let benefitSixtGoldPlatinum = benefitSixt
    .copyAndChange(path: \.name,
                   to: LocalizedStringResource.Benefits.benefitSixtNameGoldPlatinum.toString())
    .copyAndChange(path: \.shortName,
                   to: LocalizedStringResource.Benefits.benefitSixtNameGoldPlatinum.toString(),
                   requiredTier: .gold)
    .copyAndChange(path: \.ctaLink,
                   to: "https://www.sixt.com/funnel/#/b2bregistration?b2b_token=49dffcdf-1b7f-9cc1-3af5-7b1e394109de")

let benefitSixtTitaniumAmbassador = benefitSixt
    .copyAndChange(path: \.name,
                   to: LocalizedStringResource.Benefits.benefitSixtNameTitaniumAmbassador.toString())
    .copyAndChange(path: \.shortName,
                   to: LocalizedStringResource.Benefits.benefitSixtNameTitaniumAmbassador.toString(),
                   requiredTier: .titanium)
    .copyAndChange(path: \.ctaLink,
                   to: "https://www.sixt.com/services/#/b2bregistration?b2b_token=9a9a89ed-2404-6036-2b1c-c1d0c3debed1")

let benefitMobileKey = Benefit(
    icon: .hospitality(type: .keyless_entry),
    name: LocalizedStringResource.Benefits.benefitMobileKeyName.toString(),
    description: LocalizedStringResource.Benefits.benefitMobileKeyDescription.toString())

let ambassadorActiveBenefitList = [
    benefitAmbassadorService,
    benefitYour24,
    benefitBonusPointsTitanium,
    benefitHertzAmbassador,
    benefitDidiSeamlessAuth,
    benefitSixtTitaniumAmbassador,
    benefitUltimateReservation,
    benefitLateCheckout4pm,
    benefitWelcomeGift,
    benefitEnhancedRoomUpgrade,
    benefitLoungeAccess,
    benefitAnnualChoiceBenefit,
    benefit48HourGuarantee,
    benefitEliteSupport,
    benefitEmiratesSkywards,
    benefitUnitedMileagePlus,
    benefitWiFi,
    benefitExclusiveRates,
    benefitInstantRedemption,
    benefitCashPlusPoints,
    benefitMobileKey
    ]

let ambassadorInactiveBenefitList: [Benefit] = []

let titaniumActiveBenefitList = [
    benefitBonusPointsTitanium,
    benefitEnhancedRoomUpgrade,
    benefitWelcomeGift,
    benefit48HourGuarantee,
    benefitHertzTitanium,
    benefitDidiSeamlessAuth,
    benefitSixtTitaniumAmbassador,
    benefitUnitedMileagePlus,
    benefitUltimateReservation,
    benefitLateCheckout4pm,
    benefitEliteSupport,
    benefitLoungeAccess,
    benefitAnnualChoiceBenefit,
    benefitEmiratesSkywards,
    benefitExclusiveRates,
    benefitWiFi,
    benefitInstantRedemption,
    benefitCashPlusPoints,
    benefitMobileKey
]

let titaniumInactiveBenefitList: [Benefit] = [
    benefitYour24,
    benefitAmbassadorService,
    benefitHertzAmbassador
]

let platinumActiveBenefitList: [Benefit] = [
    benefitBonusPointsPlatinum,
    benefitEnhancedRoomUpgrade,
    benefitWelcomeGift,
    benefitLateCheckout4pm,
    benefitEliteSupport,
    benefitLoungeAccess,
    benefitAnnualChoiceBenefit,
    benefitHertzPlatinum,
    benefitDidiSeamlessAuth,
    benefitSixtGoldPlatinum,
    benefitUltimateReservation,
    benefitEmiratesSkywards,
    benefitExclusiveRates,
    benefitWiFi,
    benefitInstantRedemption,
    benefitCashPlusPoints,
    benefitMobileKey
]

let platinumInactiveBenefitList: [Benefit] = [
    benefitBonusPointsTitanium,
    benefit48HourGuarantee,
    benefitYour24,
    benefitAmbassadorService,
    benefitHertzTitanium,
    benefitHertzAmbassador,
    benefitUnitedMileagePlus
]

let goldActiveBenefitList: [Benefit] = [
    benefitBonusPointsGold,
    benefitEnhancedRoomUpgrade,
    benefitLateCheckout2pm,
    benefitWelcomeGift,
    benefitEmiratesSkywards,
    benefitUltimateReservation,
    benefitExclusiveRates,
    benefitWiFi,
    benefitInstantRedemption,
    benefitCashPlusPoints,
    benefitMobileKey,
    benefitDidiSeamlessAuth,
    benefitSixtGoldPlatinum
]

let goldInactiveBenefitList: [Benefit] = [
    benefitBonusPointsPlatinum,
    benefitBonusPointsTitanium,
    benefitLateCheckout4pm,
    benefitEliteSupport,
    benefitLoungeAccess,
    benefitAnnualChoiceBenefit,
    benefit48HourGuarantee,
    benefitYour24,
    benefitAmbassadorService,
    benefitHertzRewards,
    benefitUnitedMileagePlus
]

let silverActiveBenefitList: [Benefit] = [
    benefitBonusPointsSilver,
    benefitLateCheckoutPriority,
    benefitExclusiveRates,
    benefitWiFi,
    benefitUltimateReservation,
    benefitInstantRedemption,
    benefitCashPlusPoints,
    benefitMobileKey,
    benefitDidiSeamlessAuth,
    benefitSixtSilver
]

let silverInactiveBenefitList: [Benefit] = [
    benefitBonusPointsGold,
    benefitBonusPointsPlatinum,
    benefitBonusPointsTitanium,
    benefitLateCheckout2pm,
    benefitLateCheckout4pm,
    benefitWelcomeGift,
    benefitEnhancedRoomUpgrade,
    benefitEliteSupport,
    benefitLoungeAccess,
    benefitAnnualChoiceBenefit,
    benefit48HourGuarantee,
    benefitYour24,
    benefitAmbassadorService,
    benefitEmiratesSkywards,
    benefitHertzRewards,
    benefitUnitedMileagePlus
]

let memberActiveBenefitList: [Benefit] = [
    benefitWiFi,
    benefitExclusiveRates,
    benefitMobileKey,
    benefitInstantRedemption,
    benefitCashPlusPoints,
    benefitDidiSeamlessAuth,
    benefitSixt
]

let memberInactiveBenefitList: [Benefit] = [
    benefitUltimateReservation,
    benefitBonusPointsSilver,
    benefitBonusPointsGold,
    benefitBonusPointsPlatinum,
    benefitBonusPointsTitanium,
    benefitLateCheckoutPriority,
    benefitLateCheckout2pm,
    benefitLateCheckout4pm,
    benefitWelcomeGift,
    benefitEnhancedRoomUpgrade,
    benefitEliteSupport,
    benefitLoungeAccess,
    benefitAnnualChoiceBenefit,
    benefit48HourGuarantee,
    benefitYour24,
    benefitAmbassadorService,
    benefitEmiratesSkywards,
    benefitHertzRewards,
    benefitUnitedMileagePlus
]
