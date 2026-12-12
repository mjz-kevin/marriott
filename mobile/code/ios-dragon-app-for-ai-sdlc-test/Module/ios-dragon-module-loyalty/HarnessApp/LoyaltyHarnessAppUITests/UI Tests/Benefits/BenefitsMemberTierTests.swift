//
//  BenefitsMemberTierTests.swift
//  LoyaltyHarnessAppUITests
//
//  Created by Ryan Tan on 7/17/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

@testable import Loyalty

final class BenefitsMemberTierTests: BenefitsBaseTest {

    func testMemberBenefits() throws {
        try mockHelper.registerMock(
            data: MockSignInUserData.user(),
            for: "iOSChinaSignInUserQuery"
        )
        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(),
            for: "iOSChinaGuestProfileQuery"
        )

        var benefitsPage = try loggedOutPage.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password
        )
        .viewAccountSummary()
        .viewBenefits()

        // View Member Tier LoyaltyBanner
        benefitsPage.verifyPage(for: .memberPage).viewLoyaltyBanner(
            tier: memberTier
        )
        .verifyBanner(
            for: memberTier,
            message: memberTierMessage,
            icon: achievedLoyaltyIcon
        )

        // Complimentary Wi-Fi tile
        // TODO: Need to verify order of tiles - currently showing in order
        var benefitTile = benefitsPage.viewBenefitTile(for: wifi)
            .verifyTile(image: wifImage, name: wifi)
            .verifyTileIsActive()

        // View Sheet
        benefitsPage = benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: wifImage,
                name: wifi,
                description: wifiDescription
            )
            .dismissSheet()

        // Exclusive Rates tile
        benefitTile = benefitsPage.viewBenefitTile(for: exclusiveRates)
            .verifyTile(image: exclusiveRatesImage, name: exclusiveRates)
            .verifyTileIsActive()

        // View Sheet
        benefitsPage = benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: exclusiveRatesImage,
                name: exclusiveRates,
                description: exclusiveRatesDescription
            )
            .dismissSheet()

        // Mobile Check-In & Mobile Key
        benefitTile = benefitsPage.viewBenefitTile(for: mobileKey)
            .verifyTile(image: mobileKeyImage, name: mobileKey)
            .verifyTileIsActive()

        // View Sheet
        benefitsPage = benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: mobileKeyImage,
                name: mobileKey,
                description: mobileKeyDescription
            )
            .dismissSheet()

        // Instant Redemption
        benefitTile = benefitsPage.viewBenefitTile(for: instantRedemption)
            .verifyTile(image: instantRedemptionImage, name: instantRedemption)
            .verifyTileIsActive()

        // View Sheet
        benefitsPage = benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: instantRedemptionImage,
                name: instantRedemption,
                description: instantRedemptionDescription
            )
            .verifyCTA(name: moreDetailsCTA)
            .dismissSheet()

        // Cash + Points
        benefitTile = benefitsPage.viewBenefitTile(for: cashPoints)
            .verifyTile(image: cashPointsImage, name: cashPoints)
            .verifyTileIsActive()

        // View Sheet
        benefitsPage = benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: cashPointsImage,
                name: cashPoints,
                description: cashPointsDescription
            )
            .verifyCTA(name: moreDetailsCTA)
            .dismissSheet()

        // Ultimate Reservation Guarantee
        benefitTile = benefitsPage.viewBenefitTile(for: reservationGuarantee)
            .verifyTile(
                image: reservationGuaranteeImage,
                name: reservationGuarantee
            )
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: reservationGuaranteeImage,
                name: reservationGuarantee,
                description: reservationGuaranteeDescription
            )
            .verifyTooltip(lockIcon: achievementLocked, text: toolTipLabel)
            .dismissSheet()

        // 10% Bonus Points
        benefitTile = benefitsPage.viewBenefitTile(for: bonusPoints10)
            .verifyTile(image: bonusPointsImage, name: bonusPoints10)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = try benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: bonusPointsImage,
                name: bonusPoints,
                description: bonusPointsDescription
            )
            .verifyChartItem(
                for: .silverElite,
                status: achievementLocked,
                description: bonusPoints10
            )
            .verifyChartItem(
                for: .goldElite,
                status: achievementLocked,
                description: bonusPoints25
            )
            .verifyChartItem(
                for: .platinumElite,
                status: achievementLocked,
                description: bonusPoints50
            )
            .verifyChartItem(
                for: .titaniumElite,
                status: achievementLocked,
                description: bonusPoints75
            )
            .verifyDisclaimer(text: bonusPointsDisclaimer)
            .dismissSheet()

        // 25% Bonus Points
        benefitTile = benefitsPage.viewBenefitTile(for: bonusPoints25)
            .verifyTile(image: bonusPointsImage, name: bonusPoints25)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = try benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: bonusPointsImage,
                name: bonusPoints,
                description: bonusPointsDescription
            )
            .verifyChartItem(
                for: .silverElite,
                status: achievementLocked,
                description: bonusPoints10
            )
            .verifyChartItem(
                for: .goldElite,
                status: achievementLocked,
                description: bonusPoints25
            )
            .verifyChartItem(
                for: .platinumElite,
                status: achievementLocked,
                description: bonusPoints50
            )
            .verifyChartItem(
                for: .titaniumElite,
                status: achievementLocked,
                description: bonusPoints75
            )
            .verifyDisclaimer(text: bonusPointsDisclaimer)
            .dismissSheet()

        // 50% Bonus Points
        benefitTile = benefitsPage.viewBenefitTile(for: bonusPoints50)
            .verifyTile(image: bonusPointsImage, name: bonusPoints50)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = try benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: bonusPointsImage,
                name: bonusPoints,
                description: bonusPointsDescription
            )
            .verifyChartItem(
                for: .silverElite,
                status: achievementLocked,
                description: bonusPoints10
            )
            .verifyChartItem(
                for: .goldElite,
                status: achievementLocked,
                description: bonusPoints25
            )
            .verifyChartItem(
                for: .platinumElite,
                status: achievementLocked,
                description: bonusPoints50
            )
            .verifyChartItem(
                for: .titaniumElite,
                status: achievementLocked,
                description: bonusPoints75
            )
            .verifyDisclaimer(text: bonusPointsDisclaimer)
            .dismissSheet()

        // 75% Bonus Points
        benefitTile = benefitsPage.viewBenefitTile(for: bonusPoints75)
            .verifyTile(image: bonusPointsImage, name: bonusPoints75)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = try benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: bonusPointsImage,
                name: bonusPoints,
                description: bonusPointsDescription
            )
            .verifyChartItem(
                for: .silverElite,
                status: achievementLocked,
                description: bonusPoints10
            )
            .verifyChartItem(
                for: .goldElite,
                status: achievementLocked,
                description: bonusPoints25
            )
            .verifyChartItem(
                for: .platinumElite,
                status: achievementLocked,
                description: bonusPoints50
            )
            .verifyChartItem(
                for: .titaniumElite,
                status: achievementLocked,
                description: bonusPoints75
            )
            .verifyDisclaimer(text: bonusPointsDisclaimer)
            .dismissSheet()

        // Priority Late Checkout
        benefitTile = benefitsPage.viewBenefitTile(for: lateCheckout)
            .verifyTile(image: lateCheckoutImage, name: lateCheckout)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = try benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: lateCheckoutImage,
                name: lateCheckout,
                description: lateCheckoutDescription
            )
            .verifyChartItem(
                for: .silverElite,
                status: achievementLocked,
                description: priortyCheckout
            )
            .verifyChartItem(
                for: .goldElite,
                status: achievementLocked,
                description: upTo2PmCheckout
            )
            .verifyChartItem(
                for: .platinumElite,
                status: achievementLocked,
                description: upTo4PmCheckout
            )
            .verifyDisclaimer(text: lateCheckoutDisclaimer)
            .dismissSheet()

        // Priority Late Checkout (2PM)
        benefitTile = benefitsPage.viewBenefitTile(for: late2PMCheckout)
            .verifyTile(image: lateCheckoutImage, name: late2PMCheckout)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = try benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: lateCheckoutImage,
                name: lateCheckout,
                description: lateCheckoutDescription
            )
            .verifyChartItem(
                for: .silverElite,
                status: achievementLocked,
                description: priortyCheckout
            )
            .verifyChartItem(
                for: .goldElite,
                status: achievementLocked,
                description: upTo2PmCheckout
            )
            .verifyChartItem(
                for: .platinumElite,
                status: achievementLocked,
                description: upTo4PmCheckout
            )
            .verifyDisclaimer(text: lateCheckoutDisclaimer)
            .dismissSheet()

        // Priority Late Checkout (4PM)
        benefitTile = benefitsPage.viewBenefitTile(for: late4PMCheckout)
            .verifyTile(image: lateCheckoutImage, name: late4PMCheckout)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = try benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: lateCheckoutImage,
                name: lateCheckout,
                description: lateCheckoutDescription
            )
            .verifyChartItem(
                for: .silverElite,
                status: achievementLocked,
                description: priortyCheckout
            )
            .verifyChartItem(
                for: .goldElite,
                status: achievementLocked,
                description: upTo2PmCheckout
            )
            .verifyChartItem(
                for: .platinumElite,
                status: achievementLocked,
                description: upTo4PmCheckout
            )
            .verifyDisclaimer(text: lateCheckoutDisclaimer)
            .dismissSheet()

        // Welcome Gift
        benefitTile = benefitsPage.viewBenefitTile(for: welcomeGift)
            .verifyTile(image: welcomeGiftImage, name: welcomeGift)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = try benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: welcomeGiftImage,
                name: welcomeGift,
                description: welcomeGiftDescription
            )
            .verifyChartItem(
                for: .goldElite,
                status: achievementLocked,
                description: goldGift
            )
            .verifyChartItem(
                for: .platinumElite,
                status: achievementLocked,
                description: platinumGift
            )
            .verifyCTA(name: welcomeGiftCTA)
            .dismissSheet()

        // Enhanced Room Upgrade
        benefitTile = benefitsPage.viewBenefitTile(for: enhancedRoomUpgrade)
            .verifyTile(image: enhancedRoomImage, name: enhancedRoomUpgrade)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = try benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: enhancedRoomImage,
                name: enhancedRoomUpgrade,
                description: enhancedRoomDescription
            )
            .verifyChartItem(
                for: .goldElite,
                status: achievementLocked,
                description: enhancedRoomGoldUpgrade
            )
            .verifyChartItem(
                for: .platinumElite,
                status: achievementLocked,
                description: enhancedRoomPlatinumUpgrade
            )
            .verifyDisclaimer(text: enhancedRoomDisclaimer)
            .dismissSheet()

        // Dedicated Elite Support
        benefitTile = benefitsPage.viewBenefitTile(for: dedicatedEliteSupport)
            .verifyTile(
                image: dedicatedEliteSupportImage,
                name: dedicatedEliteSupport
            )
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: dedicatedEliteSupportImage,
                name: dedicatedEliteSupport,
                description: dedicatedEliteSupportDescription
            )
            .verifyTooltip(
                lockIcon: achievementLocked,
                text: supportToolTipLabel
            )
            .dismissSheet()

        // Lounge Access
        benefitTile = benefitsPage.viewBenefitTile(for: loungeAccess)
            .verifyTile(image: loungeAccessImage, name: loungeAccess)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: loungeAccessImage,
                name: loungeAccess,
                description: loungeAccessDescription
            )
            .verifyTooltip(
                lockIcon: achievementLocked,
                text: supportToolTipLabel
            )
            .verifyCTA(name: moreDetailsCTA)
            .dismissSheet()

        // Annual Choice Benefit
        benefitTile = benefitsPage.viewBenefitTile(for: annualChoiceBenefit)
            .verifyTile(image: welcomeGiftImage, name: annualChoiceBenefit)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: welcomeGiftImage,
                name: annualChoiceBenefit,
                description: annualChoiceDescription
            )
            .verifyTooltip(
                lockIcon: achievementLocked,
                text: supportToolTipLabel
            )
            .verifyCTA(name: moreDetailsCTA)
            .dismissSheet()

        // 48-Hour Guarantee
        benefitTile = benefitsPage.viewBenefitTile(for: guarantee)
            .verifyTile(image: guaranteeImage, name: guarantee)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: guaranteeImage,
                name: guarantee,
                description: guaranteeDescription
            )
            .verifyTooltip(
                lockIcon: achievementLocked,
                text: guaranteeTooltipLabel
            )
            .verifyCTA(name: moreDetailsCTA)
            .dismissSheet()

        // Your 24
        benefitTile = benefitsPage.viewBenefitTile(for: your24)
            .verifyTile(image: your24Image, name: your24)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = try benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: your24Image,
                name: your24,
                description: your24Description
            )
            .verifyTooltip(
                lockIcon: achievementLocked,
                text: ambassadorTooltipLabel
            )
            .verifyDisclaimer(text: your24Disclaimer)
            .dismissSheet()

        // Ambassador Service
        benefitTile = benefitsPage.viewBenefitTile(for: ambassadorService)
            .verifyTile(image: ambassadorServiceImage, name: ambassadorService)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: ambassadorServiceImage,
                name: ambassadorService,
                description: ambassadorServiceDescription
            )
            .verifyTooltip(
                lockIcon: achievementLocked,
                text: ambassadorTooltipLabel
            )
            .dismissSheet()

        // Emirates Skywards
        benefitTile = benefitsPage.viewBenefitTile(for: emiratesSkyward)
            .verifyTile(
                image: emiratesSkywardImage,
                name: emiratesSkyward,
                partnerImage: partnersImage
            )
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = try benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: emiratesSkywardImage,
                name: emiratesSkyward,
                description: emiratesSkywardDescription,
                partnerLabel: partnersBenefitLabel
            )
            .verifyChartItem(
                for: .goldElite,
                status: achievementLocked,
                description: emiratesSkywardGold
            )
            .verifyChartItem(
                for: .platinumElite,
                status: achievementLocked,
                description: emiratesSkywardPlatinum
            )
            .verifyCTA(name: linkYourAccountCTA)
            .dismissSheet()

        // Hertz Gold Plus
        benefitTile = benefitsPage.viewBenefitTile(for: hertzGoldPlus)
            .verifyTile(image: hertzGoldPlusImage, name: hertzGoldPlus)
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = try benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: hertzGoldPlusImage,
                name: hertzGoldPlus,
                description: hertzGoldPlusDescription,
                partnerLabel: partnersBenefitLabel
            )
            .verifyChartItem(
                for: .platinumElite,
                status: achievementLocked,
                description: hertzGoldPlusPlatinum
            )
            .verifyChartItem(
                for: .titaniumElite,
                status: achievementLocked,
                description: hertzGoldPlusTitanium
            )
            .verifyChartItem(
                for: .ambassador,
                status: achievementLocked,
                description: hertzGoldPlusAmbassador
            )
            .verifyCTA(name: linkYourAccountCTA)
            .dismissSheet()

        // United MileagePlus
        benefitTile = benefitsPage.viewBenefitTile(for: unitedMileagePlus)
            .verifyTile(
                image: unitedMileagePlusImage,
                name: unitedMileagePlus,
                partnerImage: partnersImage
            )
            .verifyTileIsInactive()

        // View Sheet
        benefitsPage = benefitTile.viewBenefitDetailInfo()
            .verifySheet(
                image: unitedMileagePlusImage,
                name: unitedMileagePlus,
                description: unitedMileagePlusDescription,
                partnerLabel: partnersBenefitLabel
            )
            .verifyTooltip(
                lockIcon: achievementLocked,
                text: guaranteeTooltipLabel
            )
            .verifyCTA(name: linkYourAccountCTA)
            .dismissSheet()

        // View Silver Elite LoyaltyBanner
        benefitsPage.verifyPage(for: .silverPage).viewLoyaltyBanner(
            tier: silverTier
        )
        .verifyBanner(
            for: silverTier,
            message: silverTierMessage,
            icon: achievementLocked
        )

        // View Gold Elite LoyaltyBanner
        benefitsPage.verifyPage(for: .goldPage).viewLoyaltyBanner(
            tier: goldTier
        )
        .verifyBanner(
            for: goldTier,
            message: goldTierMessage,
            icon: achievementLocked
        )

        // View Platinum Elite LoyaltyBanner
        benefitsPage.verifyPage(for: .platinumPage).viewLoyaltyBanner(
            tier: platinumTier
        )
        .verifyBanner(
            for: platinumTier,
            message: platinumTierMessage,
            icon: achievementLocked
        )

        // View Titanium Elite LoyaltyBanner
        benefitsPage.verifyPage(for: .titaniumPage).viewLoyaltyBanner(
            tier: titaniumTier
        )
        .verifyBanner(
            for: titaniumTier,
            message: titaniumTierMessage,
            icon: achievementLocked
        )

        // View Ambassador Elite LoyaltyBanner
        benefitsPage.verifyPage(for: .ambassadorPage).viewLoyaltyBanner(
            tier: ambassadorTier
        )
        .verifyBanner(
            for: ambassadorTier,
            message: ambassadorTierMessage,
            icon: achievementLocked
        )
    }
}
