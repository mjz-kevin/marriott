//
//  NightsActivityPageObject.swift
//  Loyalty
//
//  Created by Ryan Tan on 8/22/25.
//

import UITestUtilities
import XCTest

enum NightsActivityElements: String, CaseIterable , ElementMappable {
    case navigationHeaderTitle = "navigationHeaderTitle"
    case backButton = "backButton"
    
    case welcomeMessage = "welcomeMessage"
    case renewStatusIcon = "renewStatusIcon"
    case renewStatusTitle = "renewStatusTitle"
    case renewStatusMessage = "renewStatusMessage"
    case renewStatusBenefitsButton = "renewStatusBenefitsButton"
    
    case nightsTotalHeader = "nightsTotalHeader"
    case selectedYearButton = "selectedYearButton"
    
    case nightsStayed = "nightsStayed"
    case nightsStayedTooltipButton = "nightsStayedTooltipButton"
    case paidNights = "paidNights"
    case redeemedNights = "redeemedNights"
    case bonusNights = "bonusNights"
    case bonusNightsTooltipButton = "bonusNightsTooltipButton"
    case promotional = "promotional"
    case creditCard = "creditCard"
    case events = "events"
    case totalNights = "totalNights"
    case topQualifiedSpend = "topQualifiedSpend"
    
    case seeAllActivityButton = "seeAllActivityButton"
    case seeLifetimeStatusButton = "seeLifetimeStatusButton"
    case missingPastStayButton = "missingPastStayButton"
    
    // Information sheets
    case informationSheetTitle = "customAppBarTitle"
    case nightsStayedTooltipMessage = "nightsStayedTooltipMessage"
    case bonusNightsTooltipMessage = "bonusNightsTooltipMessage"

    // Missing Stay Sheet
    case missingStayTitle = "customAppBarTitle"
    case dismissButton = "dismissButton"
    case missingStayMessage = "missingStayMessage"
    case reportMissingStayButton = "reportMissingStayButton"
        
    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .welcomeMessage, .renewStatusMessage,
                .renewStatusTitle, .nightsTotalHeader, .informationSheetTitle,
                .missingStayTitle, .missingStayMessage, .nightsStayedTooltipMessage,
                .bonusNightsTooltipMessage, .nightsStayed, .paidNights,
                .redeemedNights, .bonusNights, .promotional,
                .creditCard, .events, .totalNights, .topQualifiedSpend:
            return .staticText
        case .backButton, .renewStatusBenefitsButton, .selectedYearButton,
                .seeAllActivityButton, .seeLifetimeStatusButton, .missingPastStayButton,
                .nightsStayedTooltipButton, .bonusNightsTooltipButton,
                .dismissButton, .reportMissingStayButton:
            return .button
        case .renewStatusIcon:
            return .image
        }
    }
}

class NightsActivityPageObject: BasePageObject<NightsActivityElements>, NightsActivityPage {
    
    private var allElements: Set<NightsActivityElements> {
        Set(NightsActivityElements.allCases)
    }
    
    private var sheetElements: Set<NightsActivityElements> {
        [
            .informationSheetTitle, .missingStayTitle, .dismissButton,
            .nightsStayedTooltipMessage, .bonusNightsTooltipMessage,
            .missingStayMessage, .reportMissingStayButton
        ]
    }
    
    override func isShowing() throws -> Bool {
        try isShowing(allElements.subtracting(sheetElements))
    }
    
    @discardableResult
    func verifyNightsActivityText(for element: NightsActivityElements, with label: String) -> Self {
        assert(getText(for: element), equals: label)
    }
    
    func verifyPageTitle(_ title: String) throws -> Self {
        assertIsShowing()
        verifyNightsActivityText(for: .navigationHeaderTitle, with: title)
        return self
    }
    
    func verifyNightsActivityDetails(_ info: NightsActivityModel) throws -> Self {
        let infoMap: [(String, NightsActivityElements)] = [
            (info.welcomeMessage, .welcomeMessage),
            (info.renewStatusIcon, .renewStatusIcon),
            (info.renewStatusTitle, .renewStatusTitle),
            (info.renewStatusMessage, .renewStatusMessage),
            (info.renewStatusBenefitsButton, .renewStatusBenefitsButton),
            (info.nightsTotalHeader, .nightsTotalHeader),
            (info.selectedYearButton, .selectedYearButton),
            (info.nightsStayed, .nightsStayed),
            (info.paidNights, .paidNights),
            (info.redeemedNights, .redeemedNights),
            (info.bonusNights, .bonusNights),
            (info.promotional, .promotional),
            (info.creditCard, .creditCard),
            (info.events, .events),
            (info.totalNights, .totalNights),
            (info.topQualifiedSpend, .topQualifiedSpend),
            (info.seeAllActivityButton, .seeAllActivityButton),
            (info.seeLifetimeStatusButton, .seeLifetimeStatusButton),
            (info.missingPastStayButton, .missingPastStayButton)
        ]
        
        infoMap.forEach { (text, elements) in
            assert(getText(for: elements), equals: text)
        }
        return self
    }
    
    func viewAllAccountActivity() -> any AccountActivityPage {
        element(.seeAllActivityButton).forceTap()
        return AccountActivityPageObject(app: app)
    }
    
    func viewLifetimeStatus() -> any LifetimeStatusPage {
        app.scrollTo(element: element(.missingPastStayButton), direction: .down, maxScroll: 1)
        element(.seeLifetimeStatusButton).forceTap()
        return LifetimeStatusPageObject(app: app)
    }
    
    func viewNightsStayedTooltipSheet() -> Self {
        element(.nightsStayedTooltipButton).forceTap()
        return self
    }

    func viewBonusNightsTooltipSheet() -> Self {
        element(.bonusNightsTooltipButton).forceTap()
        return self
    }

    func dismissInformationSheet() -> Self {
        app.descendant(withType: .other, id: "PopoverDismissRegion").forceTap()
        return self
    }

    func viewMissingPastStaySheet() -> Self {
        app.scrollTo(element: element(.missingPastStayButton), direction: .down, maxScroll: 1)
        element(.missingPastStayButton).forceTap()
        return self
    }
    
    func viewBenefits() -> any BenefitsPage {
        element(.renewStatusBenefitsButton).forceTap()
        return BenefitsPageObject(app: app)
    }
    
    func verifySelectedYearPicker(_ year: String) -> Self {
        element(.selectedYearButton).forceTap()
        assert(app.pickerWheels.firstMatch.value as? String , equals: year)
        app.descendant(withType: .other, id: "PopoverDismissRegion").forceTap()
        return self
    }
    
    func verifyWebviewForReportMissingStay() -> Self {
        element(.reportMissingStayButton).forceTap()
        return verifyWebview()
    }
}
