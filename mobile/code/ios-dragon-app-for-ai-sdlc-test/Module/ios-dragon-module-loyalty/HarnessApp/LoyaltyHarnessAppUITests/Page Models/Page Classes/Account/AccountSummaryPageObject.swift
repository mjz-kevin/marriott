//
//  AccountSummaryPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/28/25.
//

import UITestUtilities
import XCTest

enum AccountSummaryElements: String, CaseIterable, ElementMappable {
    case tierBadge = "tierBadge"
    case tierBadgeImage = "tierBadgeImage"
    case currentLevelLabel = "currentLevelLabel"
    case tierLevel = "tierLevel"
    case priviledgeMessage = "priviledgeMessage"
    case showMemberMessageButton = "showMemberMessageButton"

    case milestoneCounter = "milestoneCounter"
    case milestoneCompleted = "milestoneCompleted"
    case milestone10Value = "milestone10Value"
    case milestone25Value = "milestone25Value"
    case milestone50Value = "milestone50Value"
    case milestone75Value = "milestone75Value"
    case milestone100Value = "milestone100Value"

    case nightsThisYearButton = "nightsThisYearButton"
    case annualTooltipButton = "annualTooltipButton"
    case annualValue = "annualValue"

    case annualQualifiedTitle = "annualQualifiedTitle"
    case annualQualifiedBody = "annualQualifiedBody"
    case dismissButton = "dismissButton"

    var elementType: XCUIElement.ElementType {
        switch self {
        case .currentLevelLabel, .tierLevel, .annualValue,
            .milestoneCounter, .milestone10Value, .milestone25Value,
            .milestone50Value, .milestone75Value, .milestone100Value,
            .annualQualifiedTitle, .annualQualifiedBody:
            return .staticText
        case .annualTooltipButton, .nightsThisYearButton, .priviledgeMessage,
            .showMemberMessageButton, .dismissButton:
            return .button
        case .tierBadge, .tierBadgeImage, .milestoneCompleted:
            return .image
        }
    }
}

class AccountSummaryPageObject: BasePageObject<AccountSummaryElements>,
    AccountSummaryPage
{

    private let annualQualifiedSheet: Set<AccountSummaryElements> = [
        .annualTooltipButton, .annualValue, .annualQualifiedTitle,
        .annualQualifiedBody, .dismissButton,
    ]

    private let milestones: Set<AccountSummaryElements> = [
        .milestoneCounter, .milestone10Value, .milestone25Value,
        .milestone50Value, .milestone75Value, .milestone100Value,
        .milestoneCompleted, .showMemberMessageButton
    ]

    private var allElements: Set<AccountSummaryElements> {
        Set(AccountSummaryElements.allCases)
            .subtracting(annualQualifiedSheet)
            .subtracting(milestones)
    }

    override func isShowing() throws -> Bool {
        return try element(.currentLevelLabel).waitForState(.exists, timeout: 5)
            && isShowing(allElements)
    }

    //    // TODO: Calculate completed vs value
    //    func areMilestonesShowing(for completed: String) -> Bool {
    //        let milestonesCount = milestoneValue.count + milestoneCompleted.count
    //
    //        for i in 0..<milestonesCount {
    //
    //        }
    //    }

    @discardableResult
    func verifySummaryText(
        for element: AccountSummaryElements,
        with label: String
    ) -> Self {
        switch element {
        case .milestoneCounter:
            app.descendant(withType: .staticText, id: "milestoneCounter")
                .waitForNonExistence(timeout: 5)  // Workaround for counter
            return assert(getText(for: element), equals: label)
        default:
            return assert(getText(for: element), equals: label)
        }
    }

    func viewBenefits() -> any BenefitsPage {
        element(.priviledgeMessage).forceTap()
        return BenefitsPageObject(app: app)
    }

    func viewNightsActivity() -> any NightsActivityPage {
        element(.nightsThisYearButton).forceTap()
        return NightsActivityPageObject(app: app)
    }

    func verifyAnnualQualifiedSpendSheet() throws -> Self {
        element(.annualTooltipButton).forceTap()
        try assertTrue(isShowing(annualQualifiedSheet))
        return self
    }

    func dismissAnnualQuallifiedSheet() -> Self {
        element(.dismissButton).forceTap()
        return self
    }
}
