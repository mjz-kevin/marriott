//
//  RewardsTests.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/1/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

@testable import Loyalty

final class RewardsTests: RewardsBaseTest {

    func testRewards() throws {
        try mockHelper.registerMock(
            data: MockSignInUserData.user(),
            for: "iOSChinaSignInUserQuery"
        )
        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(
                rewardScenario: .ambassadorAccount(),
                nightlyUpgrade: [.award(count: 10, expiresInMonths: 6)],
                certificates: [
                    .freeNights(expiringIn: 90),
                    .freePremierNights(expiringIn: 95),
                ]
            ),
            for: "iOSChinaGuestProfileQuery"
        )

        // Verify counter
        let quickActionBar = try loggedOutPage.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password
        )
        .viewQuickActionBar()
        //        .verifyRewardsValue("新")
        .viewRewards()
        .navigateBack()
        .verifyRewardsValue("12")

        // View Rewards
        var rewardsPage = quickActionBar.viewRewards()
            .assertIsShowing()
        rewardsPage.assertFalse(try rewardsPage.isNoneActiveRewardsShowing())
            .verifyRewardsText(for: .navigationHeaderTitle, with: pageTitle)

            // View Free Night Awards
            .verifyRewardsText(for: .freeNightsTitle, with: freeNights)
        rewardsPage.verifyRewardsText(
            for: .freeNightsCount,
            with: String(rewardsPage.getAwardCount(for: .freeNightAward))
        )

        let premierAwardExpiration = LoyaltyDateHelper.daysFromNowForTest(95)
        let premierAwardBanner = rewardsPage.viewAwardBanner(premierAward)
            .assertIsShowing()
        premierAwardBanner.assert(
            premierAwardBanner.getText(for: .awardIcon),
            equals: freeNightsIcon
        )
        .assert(
            premierAwardBanner.getText(for: .awardName),
            equals: premierAward
        )
        .assert(
            premierAwardBanner.getText(for: .awardsExpirationDate),
            equals: "有效日期 \(premierAwardExpiration)"
        )

        let premierDetail = premierAwardBanner.viewDetails()
            .assertIsShowing()
            .verifyBannerDetailText(for: .awardInfoImage, with: freeNightsIcon)
            .verifyBannerDetailText(for: .awardInfoName, with: premierAward)
            .verifyBannerDetailText(
                for: .awardRedeemHeader,
                with: awardRedeemHeader
            )
            .verifyBannerDetailText(
                for: .awardRedeemInstructions,
                with: awardRedeemInstructions
            )
            .verifyBannerDetailText(
                for: .awardAdditionalTerms,
                with: awardAdditionalTerms
            )
            .verifyBannerDetailText(for: .awardInfoCTA, with: awardInfoCTA)
        rewardsPage = premierDetail.dismissAwardInfo()

        let banAwardExpiration = LoyaltyDateHelper.daysFromNowForTest(90)
        let banAwardBanner = rewardsPage.viewAwardBanner(banAward)
            .assertIsShowing()
        banAwardBanner.assert(
            banAwardBanner.getText(for: .awardIcon),
            equals: freeNightsIcon
        )
        .assert(banAwardBanner.getText(for: .awardName), equals: banAward)
        .assert(
            banAwardBanner.getText(for: .awardsExpirationDate),
            equals: "有效日期 \(banAwardExpiration)"
        )

        let banDetail = banAwardBanner.viewDetails()
            .assertIsShowing()
            .verifyBannerDetailText(for: .awardInfoImage, with: freeNightsIcon)
            .verifyBannerDetailText(for: .awardInfoName, with: banAward)
            .verifyBannerDetailText(
                for: .awardRedeemHeader,
                with: awardRedeemHeader
            )
            .verifyBannerDetailText(
                for: .awardRedeemInstructions,
                with: awardRedeemInstructions
            )
            .verifyBannerDetailText(
                for: .awardAdditionalTerms,
                with: awardAdditionalTerms
            )
            .verifyBannerDetailText(for: .awardInfoCTA, with: awardInfoCTA)
        rewardsPage = banDetail.dismissAwardInfo()

            // View Nightly Upgrades
            .verifyRewardsText(for: .nightlyUpgradeTitle, with: nightlyUpgrade)
            .verifyRewardsText(for: .nightlyUpgradeCount, with: "10")

        let nightlyAwardExpiration = LoyaltyDateHelper.monthsFromNowForTest(6)
        let nightlyAwardBanner = rewardsPage.viewAwardBanner(
            "10" + " " + nightlyUpgrade
        )
        .assertIsShowing()
        nightlyAwardBanner.assert(
            nightlyAwardBanner.getText(for: .awardIcon),
            equals: nightlyUpgradeIcon
        )
        .assert(
            nightlyAwardBanner.getText(for: .awardName),
            equals: "10" + " " + nightlyUpgrade
        )
        .assert(
            nightlyAwardBanner.getText(for: .awardsExpirationDate),
            equals: "有效日期 \(nightlyAwardExpiration)"
        )

        let nightlyAwardDetail = nightlyAwardBanner.viewDetails()
            .assertIsShowing()
            .verifyBannerDetailText(
                for: .awardInfoImage,
                with: nightlyUpgradeIcon
            )
            .verifyBannerDetailText(
                for: .awardInfoName,
                with: "10" + " " + nightlyUpgrade
            )
            .verifyBannerDetailText(
                for: .awardRedeemHeader,
                with: awardRedeemHeader
            )
            .verifyBannerDetailText(
                for: .awardRedeemInstructions,
                with: awardRedeemInstructions
            )
            .verifyBannerDetailText(
                for: .awardAdditionalTerms,
                with: awardAdditionalTerms
            )
        rewardsPage = try nightlyAwardDetail.dismissAwardInfo()

            // View Tiles
            .assertTrue(rewardsPage.isRewardsInfoSummaryShowing())
            .verifyRewardsText(
                for: .bonvoyRewardsHeader,
                with: bonvoyRewardsHeader
            )
            .verifyRewardsText(for: .freeNightAwardsTileTitle, with: freeNights)
            .verifyRewardsText(
                for: .nightlyUpgradeAwardsTileTitle,
                with: nightlyUpgrade
            )
            .verifyRewardsText(
                for: .annualChoiceBenefitTitle,
                with: annualChoiceBenefitTitle
            )
            .verifyRewardsText(
                for: .marriottGiftCardsTitle,
                with: marriottGiftCardsTitle
            )
    }

    func testEmptyRewards() throws {

        try mockHelper.registerMock(
            data: MockSignInUserData.user(),
            for: "iOSChinaSignInUserQuery"
        )
        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(),
            for: "iOSChinaGuestProfileQuery"
        )

        let quickActionBar = try loggedOutPage.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password
        )
        .viewQuickActionBar()

        // Verify no counter
        .assertIsShowing()
        quickActionBar.assertFalse(quickActionBar.isRewardsLabelShowing())

        // View None Active Rewards
        let rewardsPage = quickActionBar.viewRewards()
        rewardsPage.assertTrue(try rewardsPage.isNoneActiveRewardsShowing())
            .verifyRewardsText(for: .navigationHeaderTitle, with: pageTitle)
            .verifyRewardsText(for: .nonActiveTitle, with: nonActiveTitle)
            .verifyRewardsText(for: .nonActiveMessage, with: nonActiveMessage)
            .verifyRewardsText(for: .nonActiveCTA, with: nonActiveCTA)

            // View Tiles
            .assertTrue(try rewardsPage.isRewardsInfoSummaryShowing())
            .verifyRewardsText(
                for: .bonvoyRewardsHeader,
                with: bonvoyRewardsHeader
            )
            .verifyRewardsText(for: .freeNightAwardsTileTitle, with: freeNights)
            .verifyRewardsText(
                for: .nightlyUpgradeAwardsTileTitle,
                with: nightlyUpgrade
            )
            .verifyRewardsText(
                for: .annualChoiceBenefitTitle,
                with: annualChoiceBenefitTitle
            )
            .verifyRewardsText(
                for: .marriottGiftCardsTitle,
                with: marriottGiftCardsTitle
            )

        // Free Nights
        rewardsPage.selectReward(tile: .freeNightAwardsTile)
            .assertTrue(try rewardsPage.isRewardsTileSheetShowing())
            .verifyRewardsText(
                for: .rewardsSheetImage,
                with: "Rewards/FreeNightAwards"
            )
            .verifyRewardsText(for: .rewardsSheetTitle, with: freeNights)
            .verifyRewardsText(
                for: .rewardsSheetDescription,
                with: rewardsSheetDescription
            )
            .verifyRewardsText(
                for: .sheetInstructionHeader,
                with: freeNightsSheetInstructionHeader
            )
            .verifyRewardsText(
                for: .sheetInstructions,
                with: freeNightsSheetInstructions
            )
            .verifyRewardsText(for: .sheetCTA, with: freeNightsSheetCTA)
        rewardsPage.dismissRewardsSheet()

        // Nightly Upgrade
        rewardsPage.selectReward(tile: .nightlyUpgradeAwardsTile)
            .assertTrue(try rewardsPage.isRewardsTileSheetShowing())
            .verifyRewardsText(
                for: .rewardsSheetImage,
                with: "Rewards/NightlyUpgradeAwards"
            )
            .verifyRewardsText(for: .rewardsSheetTitle, with: nightlyUpgrade)
            .verifyRewardsText(
                for: .rewardsSheetDescription,
                with: rewardsSheetDescription
            )
            .verifyRewardsText(for: .sheetCTA, with: nightlyUpgradeSheetCTA)
        rewardsPage.dismissRewardsSheet()

        // Annual Choice
        rewardsPage.selectReward(tile: .annualChoiceBenefitTile)
            .assertTrue(try rewardsPage.isRewardsTileSheetShowing())
            .verifyRewardsText(
                for: .rewardsSheetImage,
                with: "Rewards/AnnualChoiceBenefit"
            )
            .verifyRewardsText(
                for: .rewardsSheetTitle,
                with: annualChoiceRewardsSheetTitle
            )
            .verifyRewardsText(
                for: .rewardsSheetDescription,
                with: rewardsSheetDescription
            )
            .verifyRewardsText(for: .sheetCTA, with: annualChoiceSheetCTA)
        rewardsPage.dismissRewardsSheet()

        // Gift Cards
        rewardsPage.selectReward(tile: .marriottGiftCardsTile)
            .assertTrue(try rewardsPage.isRewardsTileSheetShowing())
            .verifyRewardsText(
                for: .rewardsSheetImage,
                with: "Rewards/MarriottGiftCards"
            )
            .verifyRewardsText(
                for: .rewardsSheetTitle,
                with: giftCardsRewardsSheetTitle
            )
            .verifyRewardsText(
                for: .rewardsSheetDescription,
                with: rewardsSheetDescription
            )
            .verifyRewardsText(for: .sheetCTA, with: giftCardsSheetCTA)
        rewardsPage.dismissRewardsSheet()

    }

    func testNoNightlyUpgrades() throws {
        try mockHelper.registerMock(
            data: MockSignInUserData.user(),
            for: "iOSChinaSignInUserQuery"
        )
        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(
                certificates: [
                    .freeNights(expiringIn: 90),
                    .freePremierNights(expiringIn: 65),
                ]
            ),
            for: "iOSChinaGuestProfileQuery"
        )

        let quickActionBar = try loggedOutPage.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password
        )
        .viewQuickActionBar()

        // Verify counter
        //        .verifyRewardsValue("新")
        .viewRewards()
        .navigateBack()
        .verifyRewardsValue("2")

        // View Rewards
        let rewardsPage = quickActionBar.viewRewards()

            // View Free Night Awards
            .verifyRewardsText(for: .freeNightsTitle, with: freeNights)
        rewardsPage.verifyRewardsText(
            for: .freeNightsCount,
            with: String(rewardsPage.getAwardCount(for: .freeNightAward))
        )

        // View Nightly Upgrades
        .verifyRewardsText(for: .nightlyUpgradeTitle, with: nightlyUpgrade)
        rewardsPage.verifyRewardsText(
            for: .nightlyUpgradeCount,
            with: String(rewardsPage.getAwardCount(for: .nightlyUpgrade))
        )  // Should not display

        // View Rewards info
        .assertFalse(try rewardsPage.isFreeNightsNoneActiveShowing())
        .verifyRewardsText(for: .freeNightsTitle, with: freeNights)
        rewardsPage.verifyRewardsText(
            for: .freeNightsCount,
            with: String(rewardsPage.getAwardCount(for: .freeNightAward))
        )
        .assertTrue(try rewardsPage.isNoneActiveRewardsShowing())

        // View Tiles
        .assertTrue(try rewardsPage.isRewardsInfoSummaryShowing())
        .verifyRewardsText(for: .bonvoyRewardsHeader, with: bonvoyRewardsHeader)
        .verifyRewardsText(for: .freeNightAwardsTileTitle, with: freeNights)
        .verifyRewardsText(
            for: .nightlyUpgradeAwardsTileTitle,
            with: nightlyUpgrade
        )
        .verifyRewardsText(
            for: .annualChoiceBenefitTitle,
            with: annualChoiceBenefitTitle
        )
        .verifyRewardsText(
            for: .marriottGiftCardsTitle,
            with: marriottGiftCardsTitle
        )
    }

    func testNoFreeNightAwards() throws {
        try mockHelper.registerMock(
            data: MockSignInUserData.user(),
            for: "iOSChinaSignInUserQuery"
        )
        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(
                nightlyUpgrade: [.award(count: 10, expiresInMonths: 6)],
            ),
            for: "iOSChinaGuestProfileQuery"
        )

        let quickActionBar = try loggedOutPage.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password
        )
        .viewQuickActionBar()

        // Verify counter
        //        .verifyRewardsValue("新")
        .viewRewards()
        .navigateBack()
        .verifyRewardsValue("10")

        // View Rewards
        let rewardsPage = quickActionBar.viewRewards()
        rewardsPage.assertTrue(try rewardsPage.isNoneActiveRewardsShowing())

            // View Free Night Awards
            .verifyRewardsText(for: .freeNightsTitle, with: freeNights)
        rewardsPage.verifyRewardsText(
            for: .freeNightsCount,
            with: String(rewardsPage.getAwardCount(for: .freeNightAward))
        )

        // View Nightly Upgrades
        .verifyRewardsText(for: .nightlyUpgradeTitle, with: nightlyUpgrade)
        .verifyRewardsText(for: .nightlyUpgradeCount, with: "10")

        // View Rewards info
        .assertTrue(try rewardsPage.isNoneActiveRewardsShowing())

        // View Tiles
        .assertTrue(try rewardsPage.isRewardsInfoSummaryShowing())
        .verifyRewardsText(for: .bonvoyRewardsHeader, with: bonvoyRewardsHeader)
        .verifyRewardsText(for: .freeNightAwardsTileTitle, with: freeNights)
        .verifyRewardsText(
            for: .nightlyUpgradeAwardsTileTitle,
            with: nightlyUpgrade
        )
        .verifyRewardsText(
            for: .annualChoiceBenefitTitle,
            with: annualChoiceBenefitTitle
        )
        .verifyRewardsText(
            for: .marriottGiftCardsTitle,
            with: marriottGiftCardsTitle
        )

    }
}
