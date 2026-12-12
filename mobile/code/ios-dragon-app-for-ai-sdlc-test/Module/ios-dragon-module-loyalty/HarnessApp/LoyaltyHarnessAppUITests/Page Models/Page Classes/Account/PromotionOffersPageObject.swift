//
//  PromotionOffersPageObject.swift
//  Loyalty
//
//  Created by Ryan Tan on 9/10/25.
//

import UITestUtilities
import XCTest

enum PromoOffersElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle = "navigationHeaderTitle"
    case backButton = "backButton"

    case newPromotionTitle = "newPromotionTitle"
    case newPromotionsScrollView = "newPromotionScrollView"

    case registeredPromotionTitle
    case registeredPromotionSN24 = "registeredPromotionSN24"
    case registeredSN24Title = "registeredPromotionSN24.promotionTitle"
    case registeredSN24Expiration =
        "registeredPromotionSN24.promotionExpirationDate"
    case registeredSN24ProgressLabel =
        "registeredPromotionSN24.promotionProgressBarLabel"
    case registeredSN24ProgressBar = "registeredPromotionSN24.progressBar"
    case registeredSN24PointsTile = "registeredPromotionSN24.pointsEarnedTile"
//        case registeredSN24PointsEarned = "registeredPromotionSN24.pointsEarned" // TODO: Need to add id in Counter(CommonUI)
    case registeredSN24BookNowButton = "registeredPromotionSN24.bookNowButton"
    case registeredSN24BookNowButtonLabel =
        "registeredPromotionSN24.promotionBookNowTitle"
    case registeredSN24BookNowIcon =
        "registeredPromotionSN24.promotionBookNowIcon"

    case registeredPromotionHE24 = "registeredPromotionHE24"
    case registeredHE24Title = "registeredPromotionHE24.promotionTitle"
    case registeredHE24Expiration =
        "registeredPromotionHE24.promotionExpirationDate"
    case registeredHE24ProgressLabel =
        "registeredPromotionHE24.promotionProgressBarLabel"
    case registeredHE24ProgressBar = "registeredPromotionHE24.progressBar"
    case registeredHE24PointsTile = "registeredPromotionHE24.pointsEarnedTile"
    //    case registeredHE24PointsEarned = "registeredHE24.pointsEarned"
    case registeredHE24BookNowButton = "registeredHE24.bookNowButton"
    case registeredHE24BookNowButtonLabel =
        "registeredHE24.promotionBookNowTitle"
    case registeredHE24BookNowIcon = "registeredHE24.promotionBookNowIcon"

    //    case trendingOffersTitle = "trendingOffersTitle"
    //    case trendingOffer = "trendingOffer"
    //    case offersImage = "trendingOffer.offersImage"
    //    case overlayIcon = "trendingOffer.overlayIcon"
    //    case overlayText = "trendingOffer.overlayText"
    //    case offersTitle = "trendingOffer.offersTitle"
    //    case offersSubtitle = "trendingOffer.offersSubtitle"
    //    case trendingOffersPropertyScrollView = "trendingOffersPropertyScrollView"

    case recommendedForYouTitle = "recommendedForYouTitle"
    case horizontalProperty = "horizontalProperty"
//    case horizontalPropertyImage = "horizontalPropertyImage"
    case horizontalPropertyName = "horizontalPropertyName"
    case horizontalPropertyOverlayText = "horizontalPropertyOverlayText"
    case recommendedScrollView = "recommendedForYouScrollView"

    case wishlistTitle = "fromYourWishListTitle"
    case wishlistProperty = "wishlistProperty"
    case wishlistPropertyImage = "wishlistPropertyImage"
    case wishlistPropertyName = "wishlistPropertyName"
    case wishlistScrollView = "fromYourWishListScrollView"
//    case wishlistPropertyIcon

    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle,
            .newPromotionTitle, /*.trendingOffersTitle,
            .offersTitle, .offersSubtitle, .overlayText,*/
            .recommendedForYouTitle, .horizontalPropertyName,
            .horizontalPropertyOverlayText, .wishlistTitle,
            .wishlistPropertyName, .registeredPromotionTitle,
            .registeredSN24Title, .registeredHE24Title,
            .registeredSN24Expiration, .registeredHE24Expiration,
            .registeredSN24ProgressLabel, .registeredHE24ProgressLabel,
            .registeredSN24PointsTile, .registeredHE24PointsTile,
            /*.registeredSN24PointsEarned,*/ /*.registeredHE24PointsEarned,*/
        .registeredSN24BookNowButtonLabel,
            .registeredHE24BookNowButtonLabel:
            return .staticText
        case .backButton, /*.trendingOffer,*/ .registeredSN24BookNowButton,
            .registeredHE24BookNowButton:
            return .button
        case /*.offersImage,*/ .horizontalProperty, .wishlistProperty,
            .registeredPromotionSN24, .registeredPromotionHE24,
            .registeredSN24ProgressBar, .registeredHE24ProgressBar:
            return .other
        case /*.overlayIcon,*/ /*.horizontalPropertyImage,*/
            .wishlistPropertyImage, .registeredSN24BookNowIcon,
            .registeredHE24BookNowIcon/*, .wishlistPropertyIcon*/:
            return .image
        case .newPromotionsScrollView, /*.trendingOffersPropertyScrollView,*/
            .recommendedScrollView, .wishlistScrollView:
            return .scrollView
        }
    }
}

class PromotionOffersPageObject: BasePageObject<PromoOffersElements>,
    PromotionOffersPage
{

    private lazy var promoPageElements = BasePageObject<PromoSummaryElements>(
        app: app
    )

    private let recommended: Set<PromoOffersElements> = [
        .recommendedForYouTitle, .recommendedScrollView, .horizontalProperty,
//        .horizontalPropertyImage,
        .horizontalPropertyName, .horizontalPropertyOverlayText,
        .wishlistTitle, .wishlistProperty, .wishlistPropertyImage,
        .wishlistPropertyName, .wishlistScrollView,
    ]

    private let registered: Set<PromoOffersElements> = [
        .registeredPromotionTitle, .registeredSN24Title, .registeredHE24Title,
        .registeredSN24Expiration, .registeredHE24Expiration,
        .registeredSN24ProgressLabel, .registeredHE24ProgressLabel,
        .registeredSN24PointsTile, .registeredHE24PointsTile,
        /*.registeredSN24PointsEarned,*/ /*.registeredHE24PointsEarned,*/
        .registeredSN24BookNowButtonLabel,
        .registeredHE24BookNowButtonLabel, .registeredSN24BookNowButton,
        .registeredHE24BookNowButton, .registeredPromotionSN24,
        .registeredPromotionHE24,
        .registeredSN24ProgressBar, .registeredHE24ProgressBar,
        .registeredSN24BookNowIcon,
        .registeredHE24BookNowIcon,
    ]

    private var offersElements: Set<PromoOffersElements> {
        Set(PromoOffersElements.allCases).subtracting(recommended)
    }

    override func isShowing() throws -> Bool {
        try isShowing(offersElements.subtracting(registered))
    }

    func verifyOffersText(for promoElement: PromoOffersElements, with label: String)
        -> Self
    {
        switch promoElement {
        case .registeredSN24PointsTile:
                let points = element(.registeredPromotionSN24).descendant(withType: .other, id: "pointsEarnedTile").staticTexts
                .firstMatch
            return assert(points.label, equals: label)
        case .registeredHE24PointsTile:
                let points = element(.registeredPromotionHE24).descendant(withType: .other, id: "pointsEarnedTile").staticTexts
                .firstMatch
            return assert(points.label, equals: label)
        default:
            return assert(getText(for: promoElement), equals: label)
        }
    }

    //    func viewTrendingOffer(for offer: String) -> TrendingOfferPageObject {
    //        let offer = app.descendants(withType: .button, id: "trendingOffer")
    //            .containing(.staticText, identifier: offer).firstMatch
    //        app.scrollTo(element: element(.trendingOffer), direction: .down)
    //        element(.trendingOffersPropertyScrollView).scrollTo(
    //            element: offer,
    //            direction: .right
    //        )
    //        return TrendingOfferPageObject(app: app, offer: offer)
    //    }

    func viewPromoDetail(for offer: PromoSummaryElements)
        -> any PromotionDetailsPage
    {
        app.scrollTo(element: element(.newPromotionTitle), direction: .up)
        switch offer {
        case .newPromotionSN24:
            promoPageElements.element(.newPromotionSN24Button).forceTap()
        case .registeredPromoSN24:
            element(.registeredSN24Title).forceTap()
        case .newPromotionHE24:
            element(.newPromotionsScrollView).scrollTo(
                element: promoPageElements.element(.newPromotionHE24Button),
                direction: .right
            )
            promoPageElements.element(.newPromotionHE24).forceTap()
        default: break
        }
        return PromotionDetailPageObject(app: app)
    }

    func canNavigateBack() -> Bool {
        element(.backButton).exists
    }

    func navigateBack() -> any PromotionsSummaryPage {
        element(.backButton).forceTap()
        return PromotionsSummaryPageObject(app: app)
    }

    func viewRegisteredOffers() -> Self {
        app.scrollTo(element: element(.wishlistTitle), direction: .up)
        return self
    }
}

//class TrendingOfferPageObject: BasePageObject<PromoOffersElements> {
//    var offer: XCUIElement
//
//    init(app: XCUIApplication, offer: XCUIElement) {
//        self.offer = offer
//        super.init(app: app)
//    }
//
//    private let trendingOfferElements: Set<PromoOffersElements> = [
//        .trendingOffersTitle, .trendingOffer, .offersImage,
//        .overlayIcon, .offersTitle, .offersSubtitle,
//    ]
//
//    override func isShowing() throws -> Bool {
//        try isShowing(trendingOfferElements)
//    }
//
//    @discardableResult
//    func verifyTrendingOffer(
//        item element: PromoOffersElements,
//        with label: String
//    ) -> Self {
//        assert(getText(for: element), equals: label)
//    }
//
//}
