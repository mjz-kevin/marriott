//
//  BenefitsPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/10/25.
//

import UITestUtilities
import XCTest

public enum TierBenefitsPages {
    case memberPage, silverPage, goldPage
    case platinumPage, titaniumPage, ambassadorPage
}

class BenefitsPageObject: PageObject, BenefitsPage {
    
    private var backButton: XCUIElement { app.descendant(withType: .button, id: "backButton") }
    
    private var loyaltyBannerView: XCUIElement { app.descendant(withType: .scrollView, id: "loyaltyBannerView") }
    private var bannerViewTierName: XCUIElement { loyaltyBannerView.descendant(withType: .scrollView, id: "tierName") }
    private var bannerViewTierMessage: XCUIElement { loyaltyBannerView.descendant(withType: .scrollView, id: "tierMessage") }
    
    private var pagingControl: XCUIElement { app.descendant(withType: .other, id: "pagingControl") }
    private var benefitsTileView: XCUIElement { app.descendant(withType: .scrollView, id: "benefitsTileView") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            backButton,
            loyaltyBannerView,
            pagingControl,
            benefitsTileView
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    lazy var pages: [TierBenefitsPages: XCUIElement] = [
        .memberPage: app.descendant(withType: .button, id: "memberPage"),
        .silverPage: app.descendant(withType: .button, id: "silverPage"),
        .goldPage: app.descendant(withType: .button, id: "goldPage"),
        .platinumPage: app.descendant(withType: .button, id: "platinumPage"),
        .titaniumPage: app.descendant(withType: .button, id: "titaniumPage"),
        .ambassadorPage: app.descendant(withType: .button, id: "ambassadorPage")
    ]
    
    func isOn(page: TierBenefitsPages) -> Self {
        let circle = app.child(withLabel: "Circle").exists ? "Circle" : "圆形"
        assert(pages[page]!.label, equals: circle)
        return  self
    }
    
    func viewLoyaltyBanner(tier name: String) -> any LoyaltyBannerPage {
        let tier = app.descendants(withType: .other, id: "loyaltyBanner")
            .containing(.staticText, identifier: name).firstMatch
        
        return LoyaltyBannerPageObject(app: app, loyaltyTier: tier)
    }
    
    func viewBenefitTile(for name: String) -> any BenefitTilePage {
        let tileName = app.descendants(withType: .button, id: "benefitsTileButton")
            .containing(.staticText, identifier: name).firstMatch
        
        if !tileName.isHittable {
            XCUIApplication(bundleIdentifier: "com.apple.springboard").statusBars.element(boundBy: 1).tap()
            benefitsTileView.scrollTo(element: tileName, direction: .down, maxScroll: 1)
        }
        return BenefitTilePageObject(app: app, tileName: tileName)
    }
    
    func allTilesAreActive() -> Bool {
        let buttonImage = app.descendants(withType: .button, id: "benefitsTileButton")
        for i in 0..<buttonImage.count {
            if buttonImage.element(boundBy: i).descendant(withType: .image, id: "isActive").exists {
                return true
            } else {
                return false
            }
        }
        return true
    }
    
    func navigateTo(tier: TierBenefitsPages) -> Self {
        pages[tier]!.tap()
        return self
    }
    
    func navigateBackToNightsActivity() -> any NightsActivityPage {
        backButton.forceTap()
        return NightsActivityPageObject(app: app)
    }
}
