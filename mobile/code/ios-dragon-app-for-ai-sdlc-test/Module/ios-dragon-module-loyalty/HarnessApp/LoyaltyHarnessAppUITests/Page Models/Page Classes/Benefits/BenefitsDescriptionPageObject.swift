//
//  BenefitsDescriptionPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/10/25.
//

import UITestUtilities
import XCTest

public enum BenefitsDescriptionElements {
    case benefitImage, benefitName, benefitPartnerBenefit, benefitDescription
    case lockedImage, chartTier, chartDescription
    case benefitDisclaimer, benefitDescriptionCTA
    case tooltipLockImage, tooltip
}

public enum ChartTiers {
    case silverElite, goldElite, platinumElite, titaniumElite, ambassador
}

class BenefitsDescriptionPageObject: PageObject, BenefitsDescriptionPage {
    private var benefitImage: XCUIElement { app.descendant(withType: .image, id: "benefitImage") }
    private var benefitName: XCUIElement { app.descendant(withType: .staticText, id: "benefitName") }
    private var benefitPartnerBenefit: XCUIElement { app.descendant(withType: .staticText, id: "benefitPartnerBenefit") }
    private var benefitDescription: XCUIElement { app.descendant(withType: .staticText, id: "benefitDescription") }
    
    private var benefitChart: XCUIElement { app.descendant(withType: .other, id: "benefitChart") }
    private var chartTier: XCUIElement { app.descendant(withType: .staticText, id: "chartTier") }
    private var benefitDisclaimer: XCUIElement { app.descendant(withType: .staticText, id: "benefitDisclaimer") }
    private var benefitDescriptionCTA: XCUIElement { app.descendant(withType: .button, id: "benefitDescriptionCTA") }
    
    private var tooltipLockImage: XCUIElement { app.descendant(withType: .image, id: "tooltipLockImage") }
    private var tooltip: XCUIElement { app.descendant(withType: .staticText, id: "tooltip") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            benefitImage,
            benefitName,
            benefitDescription
        ]
        return elements.allSatisfy { $0.exists }
    }
            
    func isBenefitDescriptionChartShowing() throws -> Bool {
        return try isShowing()
        && areChartAchievementsShowing()
    }
    
    private func areChartAchievementsShowing() -> Bool {
        let achievementLine = app.descendants(withType: .other, id: "achievementStatus")
        for i in 0..<achievementLine.count {
            if achievementLine.element(boundBy: i).images.firstMatch.exists &&
                achievementLine.element(boundBy: i).child(withId: "chartTier").exists &&
                achievementLine.element(boundBy: i).child(withId: "chartDescription").exists {
                return true
            }
        }
        return false
    }
    
    lazy var pages: [TierBenefitsPages: XCUIElement] = [
        .memberPage: app.descendant(withType: .button, id: "memberPage"),
        .silverPage: app.descendant(withType: .button, id: "silverPage"),
        .goldPage: app.descendant(withType: .button, id: "goldPage"),
        .platinumPage: app.descendant(withType: .button, id: "platinumPage"),
        .titaniumPage: app.descendant(withType: .button, id: "titaniumPage"),
        .ambassadorPage: app.descendant(withType: .button, id: "ambassadorPage")
    ]
    
    func isOn(page: TierBenefitsPages) -> Bool {
        pages[page]!.label == "Circle"
    }
    
    lazy var elements: [BenefitsDescriptionElements: XCUIElement] = [
        .benefitImage: benefitImage,
        .benefitName: benefitName,
        .benefitPartnerBenefit: benefitPartnerBenefit,
        .benefitDescription: benefitDescription,
        .benefitDisclaimer: benefitDisclaimer,
        .benefitDescriptionCTA: benefitDescriptionCTA,
        .tooltipLockImage: tooltipLockImage,
        .tooltip: tooltip
    ]
    
    func getText(for element: BenefitsDescriptionElements) -> String {
        elements[element]!.label
    }
    
    lazy var tiers: [ChartTiers: XCUIElement] = {
        let silverId = app.staticTexts["Silver Elite"].exists ? "Silver Elite" : "尊贵银卡会员"
        let goldId = app.staticTexts["Gold Elite"].exists ? "Gold Elite" : "尊贵金卡会员"
        let platinumId = app.staticTexts["Platinum Elite"].exists ? "Platinum Elite" : "尊贵白金卡会员"
        let titaniumId = app.staticTexts["Titanium Elite"].exists ? "Titanium Elite" : "尊贵钛金卡会员"
        let ambassadorId = app.staticTexts["Ambassador"].exists ? "Titanium Elite" : "尊贵大使会员"
        return [
            .silverElite: app.descendants(withType: .other, id: "achievementStatus")
            .containing(.staticText, identifier: silverId).firstMatch,
            .goldElite: app.descendants(withType: .other, id: "achievementStatus")
            .containing(.staticText, identifier: goldId).firstMatch,
            .platinumElite: app.descendants(withType: .other, id: "achievementStatus")
            .containing(.staticText, identifier: platinumId).firstMatch,
            .titaniumElite: app.descendants(withType: .other, id: "achievementStatus")
            .containing(.staticText, identifier: titaniumId).firstMatch,
            .ambassador: app.descendants(withType: .other, id: "achievementStatus")
            .containing(.staticText, identifier: ambassadorId).firstMatch
        ]
    }()
    
    func getAchievement(for element: ChartTiers) -> String {
        return tiers[element]!.images.firstMatch.label
    }
    
    func getAchievementDescription(for element: ChartTiers) -> String {
        tiers[element]!.descendant(withType: .staticText, id: "chartDescription").label
    }
    
    func viewLoyaltyBanner(tier name: String) -> any LoyaltyBannerPage {
        let tier = app.descendants(withType: .other, id: "loyaltyBanner")
            .containing(.staticText, identifier: name).firstMatch
        
        return LoyaltyBannerPageObject(app: app, loyaltyTier: tier)
    }
    
    func viewBenefitTile(for name: String) -> any BenefitTilePage {
        let tileName = app.descendants(withType: .button, id: "benefitsTileButton")
            .containing(.staticText, identifier: name).firstMatch
        return BenefitTilePageObject(app: app, tileName: tileName)
    }
    
    func dismissSheet() -> BenefitsPage {
        benefitImage.press(forDuration: 0.5, thenDragTo: benefitDescription, withVelocity: .fast, thenHoldForDuration: 0)
        return BenefitsPageObject(app: app)
    }
    
    func isTooltipUnlocked() -> Bool {
        !tooltip.exists &&
        !tooltipLockImage.exists
    }
    
}
