//
//  AwardBannerDetailPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/3/25.
//

import UITestUtilities
import XCTest

enum AwardBannerDetailElements: String, CaseIterable, ElementMappable {
    case awardInfoImage, awardInfoName, awardInfoExpirationDate
    case awardRedeemHeader, awardRedeemInstructions
    case awardAdditionalTerms, awardInfoCTA
    case awardInfoDismissButton

    var elementType: XCUIElement.ElementType {
        switch self {
        case .awardInfoImage:
            return .image
        case .awardInfoName, .awardInfoExpirationDate, .awardRedeemHeader,
            .awardRedeemInstructions, .awardAdditionalTerms:
            return .staticText
        case .awardInfoDismissButton, .awardInfoCTA:
            return .button
        }
    }

}

class AwardBannerDetailPageObject: BasePageObject<AwardBannerDetailElements>, AwardBannerDetailPage {

    private let awardCTA: Set<AwardBannerDetailElements> = [
        .awardInfoCTA
    ]
    
    private var detailElements: Set<AwardBannerDetailElements> {
        Set(AwardBannerDetailElements.allCases).subtracting(awardCTA)
    }
    override func isShowing() throws -> Bool {
        try isShowing(detailElements)
    }

    func verifyBannerDetailText(for element: AwardBannerDetailElements, with label: String) -> Self {
        assert(getText(for: element), equals: label)
    }

    func tapCTA() -> Self {
        element(.awardInfoCTA).forceTap()
        return self
    }

    func dismissAwardInfo() -> any RewardsPage {
        element(.awardInfoDismissButton).forceTap()
        return RewardsPageObject(app: app)
    }

}
