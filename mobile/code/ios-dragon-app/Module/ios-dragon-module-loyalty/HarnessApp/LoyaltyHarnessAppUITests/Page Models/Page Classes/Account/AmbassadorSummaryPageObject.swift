//
//  AmbassadorSummaryPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/29/25.
//

import UITestUtilities
import XCTest

enum AmbassadorSummaryElements: String, CaseIterable , ElementMappable {
    case ambassadorServiceLabel = "ambassadorServiceLabel"
    case personalAmbassadorLabel = "personalAmbassadorLabel"
    case personalAmbassadorUnavailable = "personalAmbassadorUnavailable"
    
    case ambassadorTitle = "ambassadorTitle"
    case ambassadorSubtitle1 = "ambassadorSubtitle1"
    case ambassadorChevron = "ambassadorChevron"
    
    case callAmbassador = "callAmbassador"
    case emailAmbassador = "emailAmbassador"
    
    case callButton = "callButton"
    case cancelCallButton = "cancelCallButton"
    
    var elementType: XCUIElement.ElementType {
        switch self {
        case .ambassadorServiceLabel, .personalAmbassadorLabel, .personalAmbassadorUnavailable,
                .ambassadorTitle, .ambassadorSubtitle1:
            return .staticText
        case .callAmbassador, .emailAmbassador,
                .callButton, .cancelCallButton:
            return .button
        case .ambassadorChevron:
            return .image
            
        }
    }
}

class AmbassadorSummaryPageObject: BasePageObject<AmbassadorSummaryElements>, AmbassadorSummaryPage {
    
    var callAmbassadorIcon: XCUIElement { return element(.callAmbassador).images["Phone"] }
    var callAmbassadorChevron: XCUIElement { return element(.callAmbassador).images["Arrow-Right"] }
    
    var emailAmbassadorIcon: XCUIElement { return element(.emailAmbassador).images["Mail"] }
    var emailAmbassadorChevron: XCUIElement { return element(.emailAmbassador).images["Arrow-Right"] }
    
    private var allElements: Set<AmbassadorSummaryElements> {
        Set(AmbassadorSummaryElements.allCases)
    }
    
    private var ambassadorHeading: Set<AmbassadorSummaryElements> {
        let ambassadorHeader: Set<AmbassadorSummaryElements> = [
            .ambassadorTitle, .ambassadorSubtitle1, .ambassadorChevron
        ]
        return ambassadorHeader
    }
    
    override func isShowing() throws -> Bool {
        if  element(.ambassadorServiceLabel).exists {
            app.scrollTo(element: element(.ambassadorServiceLabel), direction: .down, maxScroll: 1)
            return try isShowing(ambassadorHeading)
            && isAnytimeContactExposed()
            && isPersonalAmbassadorUnavailable()
        } else {
            return false
        }
    }
    
    func isPersonalAmbassadorUnavailable() throws -> Bool {
        let elements: Set<AmbassadorSummaryElements> = [
            .personalAmbassadorLabel, .personalAmbassadorUnavailable
        ]
        return try isShowing(elements)
    }
    
    func canCallAmbassadors() throws -> Bool {
        let callElements: Set<AmbassadorSummaryElements> = [
            .callButton, /*.cancelCallButton*/
        ]
        return try isShowing(callElements)
    }
    
    @discardableResult
    func toggleAnytimeContact() -> Self {
        element(.ambassadorTitle).forceTap()
        return self
    }
    
    func isAnytimeContactExposed() throws -> Bool {
        let elements: Set = [
            callAmbassadorIcon, callAmbassadorChevron,
            emailAmbassadorIcon, emailAmbassadorChevron
        ]
        
        let buttons: Set<AmbassadorSummaryElements> = [
            .callAmbassador, .emailAmbassador
        ]
        
        return try isShowing(buttons) && elements.allSatisfy { $0.exists }
    }
    
    @discardableResult
    func callAnytimeAmbassador() -> Self {
        element(.callAmbassador).forceTap()
        return self
    }
    
    @discardableResult
    func emailAnytimeAmbassador() -> Self {
        if element(.callButton).exists {
            element(.callButton).forceTap()
        }
        app.scrollTo(
            element: element(.emailAmbassador),
            direction: .down,
            maxScroll: 1)
        element(.emailAmbassador).tap()
        return self
    }
    
    func verifyAmbassadorText(for element: AmbassadorSummaryElements, with label: String) -> Self {
        assert(getText(for: element), equals: label)
    }
}
