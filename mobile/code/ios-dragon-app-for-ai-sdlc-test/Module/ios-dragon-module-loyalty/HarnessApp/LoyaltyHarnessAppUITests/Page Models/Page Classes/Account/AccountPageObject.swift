//
//  AccountPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/24/25.
//

import UITestUtilities
import XCTest

class AccountPageObject: PageObject, AccountPage {
    
    func viewAccountHeading() -> any AccountHeadingPage {
        return AccountHeadingPageObject(app: app)
    }
    
    func viewAccountSummary() -> any AccountSummaryPage {
        return AccountSummaryPageObject(app: app)
    }
    
    func viewQuickActionBar() -> any QuickActionPage {
        return QuickActionPageObject(app: app)
    }
    
    func viewPointsSummary() -> any PointsSummaryPage {
        return PointsSummaryPageObject(app: app)
    }
    
    func viewAmbassadorSummary() -> any AmbassadorSummaryPage {
        return AmbassadorSummaryPageObject(app: app)
    }
    
    func viewPromotionsSummary() -> any PromotionsSummaryPage {
        let creditCardSmallView = app.buttons["creditCardSmallView"].firstMatch
        app.scrollTo(element: creditCardSmallView, direction: .down)
        return PromotionsSummaryPageObject(app: app)
    }
}
