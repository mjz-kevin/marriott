//
//  BenefitsDescriptionPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/11/25.
//

import UITestUtilities

protocol BenefitsDescriptionPage: Page {
    // Verification
    func isBenefitDescriptionChartShowing() throws -> Bool
    func getText(for element: BenefitsDescriptionElements) -> String
    func getAchievement(for element: ChartTiers) -> String
    func getAchievementDescription(for element: ChartTiers) -> String
    func isTooltipUnlocked() -> Bool
        
    // Interaction
    func viewLoyaltyBanner(tier name: String) -> LoyaltyBannerPage
    func viewBenefitTile(for name: String) -> BenefitTilePage
    func dismissSheet() -> BenefitsPage
}

@MainActor
extension BenefitsDescriptionPage {
    @discardableResult
    func verifySheet(image: String, name: String, description: String, partnerLabel: String? = nil) -> Self {
        assertIsShowing()
        assert(getText(for: .benefitImage), equals: image)
        assert(getText(for: .benefitName), equals: name)
        assert(getText(for: .benefitDescription), equals: description)
        if let partnerLabel = partnerLabel {
            assert(getText(for: .benefitPartnerBenefit), equals: partnerLabel)
        }
        return self
    }
    
    @discardableResult
    func verifyChartItem(for tier: ChartTiers, status: String, description: String) throws -> Self {
        assertTrue(try isBenefitDescriptionChartShowing())
        assert(getAchievement(for: tier), equals: status)
        assert(getAchievementDescription(for: tier), equals: description)
        return self
    }
    
    @discardableResult
    func verifyDisclaimer(text: String) throws -> Self {
        assert(getText(for: .benefitDisclaimer), equals: text)
        return self
    }
    
    @discardableResult
    func verifyTooltip(lockIcon: String? = nil, text: String? = nil) -> Self {
        if let lockIcon = lockIcon {
            assert(getText(for: .tooltipLockImage), equals: lockIcon)
        } else if let text = text {
            assert(getText(for: .tooltip), equals: text)
        } else {
            assertTrue(isTooltipUnlocked())
        }
        
        return self
    }
    
    @discardableResult
    func verifyCTA(name: String) -> Self {
        assert(getText(for: .benefitDescriptionCTA), equals: name)
        return self
    }
    
    
}
