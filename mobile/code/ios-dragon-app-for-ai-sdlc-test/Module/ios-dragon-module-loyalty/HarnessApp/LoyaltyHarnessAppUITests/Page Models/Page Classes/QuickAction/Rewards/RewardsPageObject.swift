//
//  RewardsPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/1/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

@testable import Loyalty

enum RewardsElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle, backButton
    case nonActiveTitle, nonActiveMessage, nonActiveCTA
    case bonvoyRewardsHeader

    case freeNightAwardSection
    case freeNightsTitle = "freeNightAwardSection.awardType"
    case freeNightsCount = "freeNightAwardSection.awardCount"
    case freeNightAwardsNoneActive =
        "freeNightAwardSection.rewardNoneActiveView"
    case freeNightAwardImage

    case nightlyUpgradeSection
    case nightlyUpgradeTitle = "nightlyUpgradeSection.awardType"
    case nightlyUpgradeCount = "nightlyUpgradeSection.awardCount"
    case nightlyUpgradeRewardNoneActive =
        "nightlyUpgradeSection.rewardNoneActiveView"

    case freeNightAwardsTile
    case freeNightAwardsTileImage = "freeNightAwardsTile.rewardsTileImage"
    case freeNightAwardsTileTitle = "freeNightAwardsTile.rewardsTileTitle"

    case nightlyUpgradeAwardsTile
    case nightlyUpgradeAwardsTileImage =
        "nightlyUpgradeAwardsTile.rewardsTileImage"
    case nightlyUpgradeAwardsTileTitle =
        "nightlyUpgradeAwardsTile.rewardsTileTitle"

    case annualChoiceBenefitTile
    case annualChoiceBenefitImage = "annualChoiceBenefitTile.rewardsTileImage"
    case annualChoiceBenefitTitle = "annualChoiceBenefitTile.rewardsTileTitle"

    case marriottGiftCardsTile
    case marriottGiftCardsImage = "marriottGiftCardsTile.rewardsTileImage"
    case marriottGiftCardsTitle = "marriottGiftCardsTile.rewardsTileTitle"

    case dismissSheetButton
    case rewardsSheetImage, rewardsSheetTitle, rewardsSheetDescription
    case sheetInstructionHeader, sheetInstructions, sheetCTA

    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .bonvoyRewardsHeader, .freeNightsTitle,
            .freeNightsCount, .nightlyUpgradeTitle,
            .nightlyUpgradeCount,
            .freeNightAwardsTileTitle, .nightlyUpgradeAwardsTileTitle,
            .annualChoiceBenefitTitle, .marriottGiftCardsTitle,
            .rewardsSheetTitle, .rewardsSheetDescription,
            .sheetInstructionHeader, .sheetInstructions, .nonActiveTitle, .nonActiveMessage:
            return .staticText
            case .freeNightAwardSection, .nightlyUpgradeSection, .freeNightAwardsNoneActive, .nightlyUpgradeRewardNoneActive:
            return .other
        case .freeNightAwardsTileImage, .nightlyUpgradeAwardsTileImage,
            .annualChoiceBenefitImage, .marriottGiftCardsImage,
            .rewardsSheetImage, .freeNightAwardImage:
            return .image
        case .backButton, .freeNightAwardsTile, .nightlyUpgradeAwardsTile,
            .annualChoiceBenefitTile, .marriottGiftCardsTile,
            .dismissSheetButton, .sheetCTA, .nonActiveCTA:
            return .button
        }
    }

}

class RewardsPageObject: BasePageObject<RewardsElements>, RewardsPage {

    override func isShowing() throws -> Bool {
        let elements: Set = [
            element(.navigationHeaderTitle),
            element(.backButton)
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    private let noneActive: Set<RewardsElements> = [
        .freeNightAwardImage,
        .nonActiveTitle,
        .nonActiveMessage,
        .nonActiveCTA,
    ]

    func isNoneActiveRewardsShowing() throws -> Bool {
        return try isShowing() && isShowing(noneActive)
    }

    private let rewardsElements: Set<RewardsElements> = [
        .bonvoyRewardsHeader,
        .freeNightAwardsTile,
        .freeNightAwardsTileImage,
        .freeNightAwardsTileTitle,
        .nightlyUpgradeAwardsTile,
        .nightlyUpgradeAwardsTileImage,
        .nightlyUpgradeAwardsTileTitle,
        .annualChoiceBenefitTile,
        .annualChoiceBenefitImage,
        .annualChoiceBenefitTitle,
        .marriottGiftCardsTile,
        .marriottGiftCardsImage,
        .marriottGiftCardsTitle,
    ]

    func isRewardsInfoSummaryShowing() throws -> Bool {
        app.scrollTo(
            element: element(.freeNightAwardsTileTitle),
            direction: .down,
            maxScroll: 1
        )
        return try isShowing() && isShowing(rewardsElements)
    }

    func verifyRewardsText(for element: RewardsElements, with label: String)
        -> Self
    {
        assert(getText(for: element), equals: label)
    }

    @discardableResult
    func selectReward(tile: RewardsElements) -> Self {
        element(tile).forceTap()
        return self
    }

    private let rewardsSheet: Set<RewardsElements> = [
        .dismissSheetButton,
        .rewardsSheetImage,
        .rewardsSheetTitle,
        .rewardsSheetDescription,
        .sheetCTA,
    ]
    func isRewardsTileSheetShowing() throws -> Bool {
        try isShowing(rewardsSheet)
    }

    @discardableResult
    func dismissRewardsSheet() -> Self {
        element(.dismissSheetButton).forceTap()
        return self
    }

    func getAwardCount(for section: AwardType) -> Int {
        switch section {
        case .freeNightAward:
            return element(.freeNightAwardSection).descendantsArray(
                withText: "awardBanner"
            ).count
        case .nightlyUpgrade:
            return element(.nightlyUpgradeSection).descendantsArray(
                withText: "awardBanner"
            ).count
        }
    }

    func viewAwardBanner(_ award: String) -> any AwardBannerPage {
        let banner = app.descendants(withType: .button, id: "awardBanner")
            .containing(.staticText, identifier: award).firstMatch
        return AwardBannerPageObject(app: app, awardBanner: banner)
    }

    func navigateBack() -> any QuickActionPage {
        app.descendant(withType: .button, id: "backButton").forceTap()
        return QuickActionPageObject(app: app)
    }

    private let freeNightsElements: Set<RewardsElements> = [
        .freeNightAwardSection,
        .freeNightsTitle,
        .freeNightAwardsNoneActive,
    ]
    
    func isFreeNightsNoneActiveShowing() throws -> Bool {
        try isShowing(freeNightsElements)
        //        && !freeNightsCount.exists
    }

    private let nightlyNoneActiveElements: Set<RewardsElements> = [
        .nightlyUpgradeSection,
        .nightlyUpgradeTitle,
        .nightlyUpgradeRewardNoneActive,
    ]
    
    func isNightlyNoneActiveShowing() throws -> Bool {
        try isShowing(nightlyNoneActiveElements)
        //        && !nightlyUpgradeCount.exists // Currently showing
    }
}
