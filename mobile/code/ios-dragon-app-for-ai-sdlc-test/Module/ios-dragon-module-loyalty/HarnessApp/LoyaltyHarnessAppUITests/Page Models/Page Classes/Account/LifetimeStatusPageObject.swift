//
//  LifetimeStatusPageObject.swift
//  Loyalty
//
//  Created by Ryan Tan on 8/25/25.
//

import UITestUtilities
import XCTest

enum LifetimeStatusElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle = "navigationHeaderTitle"
    case backButton = "backButton"
    case shareButton = "share-iosButton"
    
    case nextTierLabel = "nextTierLabel"
    case thermometerTitle = "thermometerTitle"
    case thermometer = "thermometer"
    case thermometerCurrentValue = "thermometerCurrentValue"
    case thermometerGoal = "thermometerGoal"
    
    case aboutLifetimeAwards = "aboutLifetimeAwards"
    case lifetimeStatusText = "lifetimeStatusText"
    
    case achievingLifetimeStatus = "achievingLifetimeStatus"
    case silverLifetimeImage = "silverLifetimeImage"
    case silverLifetimeTitle = "silverLifetimeTitle"
    case silverLifetimeCriteria = "silverLifetimeCriteria"
    case goldLifetimeImage = "goldLifetimeImage"
    case goldLifetimeTitle = "goldLifetimeTitle"
    case goldLifetimeCriteria = "goldLifetimeCriteria"
    case platinumLifetimeImage = "platinumLifetimeImage"
    case platinumLifetimeTitle = "platinumLifetimeTitle"
    case platinumLifetimeCriteria = "platinumLifetimeCriteria"
    
    case yourLifetimeStatistics = "yourLifetimeStatistics"
    case yearsSilverGoldPlatinum = "yearsSilverGoldPlatinum"
    case yearsGoldPlatinum = "yearsGoldPlatinum"
    case yearsPlatinum = "yearsPlatinum"
        
    case dismissShareButton = "dismissShareButton"
    case shareTitle = "shareTitle"
    case shareMessage = "shareMessage"
    case achievementCardImage = "achievementCardImage"
    case achievementCardTier = "achievementCardTier"
    case achievementCardPointsLabel = "achievementCardPointsLabel"
    case achievementCardPoints = "achievementCardPoints"
    case achievementCardYearsLabel = "achievementCardYearsLabel"
    case achievementCardYears = "achievementCardYears"
    case achievementCardNightsLabel = "achievementCardNightsLabel"
    case achievementCardNights = "achievementCardNights"
    case achievementCardLifetimeNightsLabel = "achievementCardLifetimeNightsLabel"
    case achievementCardLifetimeNights = "achievementCardLifetimeNights"
    case shareSheetCTA
    
    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .nextTierLabel, .thermometerTitle,
                .thermometerCurrentValue, .thermometerGoal, .aboutLifetimeAwards,
                .lifetimeStatusText, .achievingLifetimeStatus, .silverLifetimeTitle,
                .silverLifetimeCriteria, .goldLifetimeTitle, .goldLifetimeCriteria,
                .platinumLifetimeTitle, .platinumLifetimeCriteria, .yourLifetimeStatistics,
                .yearsSilverGoldPlatinum, .yearsGoldPlatinum, .yearsPlatinum,
                .achievementCardTier, .achievementCardPointsLabel, .achievementCardPoints,
                .achievementCardYearsLabel, .achievementCardYears, .achievementCardNightsLabel,
                .achievementCardNights, .achievementCardLifetimeNightsLabel, .achievementCardLifetimeNights,
                .shareTitle, .shareMessage:
            return .staticText
        case .backButton, .shareButton, .dismissShareButton,
                .shareSheetCTA:
            return .button
        case .thermometer:
            return .other
        case .silverLifetimeImage, .goldLifetimeImage, .platinumLifetimeImage,
                .achievementCardImage:
            return .image            
        }
    }
}

class LifetimeStatusPageObject: BasePageObject<LifetimeStatusElements>, LifetimeStatusPage {
    private var allElements: Set<LifetimeStatusElements> {
        Set(LifetimeStatusElements.allCases)
    }
    
    private var shareSheet: Set<LifetimeStatusElements> {
        let sheet: Set<LifetimeStatusElements> = [
            .dismissShareButton, .shareTitle, .shareMessage,
                .achievementCardImage, .achievementCardTier,
                .achievementCardPointsLabel, .achievementCardPoints,
                .achievementCardYearsLabel, .achievementCardYears,
                .achievementCardNightsLabel, .achievementCardNights,
                .achievementCardLifetimeNightsLabel, .achievementCardLifetimeNights,
                .shareSheetCTA
        ]
        return sheet
    }
    
    override func isShowing() throws -> Bool {
        try isShowing(allElements.subtracting(shareSheet))
    }
    
    @discardableResult
    func verifyLifetimeStatusText(for element: LifetimeStatusElements, with label: String) -> Self {
        assert(getText(for: element), equals: label)
    }
    
    func verifyPageTitle(_ title: String) throws -> Self {
        assertIsShowing()
        verifyLifetimeStatusText(for: .navigationHeaderTitle, with: title)
        return self
    }
    
    func navigateBackToNightsActivity() -> any NightsActivityPage {
        element(.backButton).forceTap()
        return NightsActivityPageObject(app: app)
    }
    
    @discardableResult
    func viewAchievementShareSheet() -> Self {
        element(.shareButton).forceTap()
        return self
    }
    
    @discardableResult
    func dismissShareCta() -> Self {
        element(.dismissShareButton).forceTap()
        return self
    }
    
    @discardableResult
    func tapShareCta() -> Self {
        element(.shareSheetCTA).forceTap()
        return self
    }
    
}
