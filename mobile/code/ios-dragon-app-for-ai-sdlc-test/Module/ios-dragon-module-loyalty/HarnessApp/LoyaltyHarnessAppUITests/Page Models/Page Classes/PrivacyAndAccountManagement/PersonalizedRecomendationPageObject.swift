//
//  PersonalizedRecommendationPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/19/25.
//

import UITestUtilities
import XCTest

enum PersonalizedRecommendationElement: String, CaseIterable , ElementMappable {
    case navigationHeaderTitle = "navigationHeaderTitle"
    case backButton = "backButton"
    case personalizedTitle = "personalizedTitle"
    case personalizedDescription = "personalizedDescription"
    case personalizedToggle = "personalizedToggle"
    
    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .personalizedTitle, .personalizedDescription:
            return .staticText
        case .backButton:
            return .button
        case .personalizedToggle:
            return .switch
        }
    }
}

class PersonalizedRecommendationPageObject: BasePageObject<PersonalizedRecommendationElement>, PersonalizedRecommendationPage {
    
    private var pageElements: Set<PersonalizedRecommendationElement> {
        return Set(PersonalizedRecommendationElement.allCases)
    }
    
    override func isShowing() throws -> Bool {
        try isShowing(pageElements)
    }
    
    func verifyPersonalized(item: PersonalizedRecommendationElement, with label: String) -> Self {
        assert(getText(for: item), equals: label)
        return self
    }
    
    func toggleSwitch(_ value: Bool) -> Self {
        assertIsShowing()
        element(.personalizedToggle).setSwitch(to: value)
        return self
    }
    
    func navigateBackToPrivacy() throws -> any PrivacyAccountManagementPage {
        element(.backButton).forceTap()
        return PrivacyAccountManagementPageObject(app: app)
    }
}
