//
//  BenefitTilePage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/10/25.
//

import UITestUtilities

protocol BenefitTilePage: Page {
    // Verification
    func getText(for element: BenefitTileElements) -> String
    func isTileActive() -> Bool    
    
    // Interaction
    func viewBenefitDetailInfo() -> BenefitsDescriptionPage
}

@MainActor
extension BenefitTilePage {
    @discardableResult
    func verifyTile(image: String, name: String, partnerImage: String? = nil) -> Self {
        assertIsShowing()
        assert(getText(for: .benefitsTileImage), equals: image)
        assert(getText(for: .benefitsShortName), equals: name)
        if let partnerImage = partnerImage {
            assert(getText(for: .benefitsTileParterImage), equals: partnerImage)
        }
        return self
    }
    
    @discardableResult
    func verifyTileIsActive() -> Self {
        assertTrue(isTileActive())
        return self
    }
    
    @discardableResult
    func verifyTileIsInactive() -> Self {
        assertFalse(isTileActive())
        return self
    }
    
}
