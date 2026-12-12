//
//  PromotionsTests.swift
//  Loyalty
//
//  Created by Ryan Tan on 9/9/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class PromotionsTests: TestCase {

    var promotionsSummaryPage: (any PromotionsSummaryPage)!
    lazy var mockHelper = MockGraphQLHelper.create(
        withBundle: Bundle(for: type(of: self))
    )

    override func setUp() async throws {
        try mockHelper.setupServer()
        try mockHelper.registerMock(
            data: MockSignInUserData.user(),
            for: "iOSChinaSignInUserQuery"
        )
        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(
                rewardScenario: .goldAccount()
            ),
            for: "iOSChinaGuestProfileQuery"
        )

        try mockHelper.registerRestMock(
            data: MockPromotionsData.newPromos(),
            for: "GET /promotions"
        )

        try mockHelper.registerMock(
            data: MockWishlistData.populatedWishlist(),
            for: "iOSChinaGuestWishlistsQuery"
        )

        try mockHelper.registerMock(
            data: MockDragonPropertyBasicInformationListData.basicList(),
            for: "iOSChinaPropertyBasicInformationListQuery"
        )

        mockHelper.configureApp(app)
        try await super.setUpWithError()
        
        let configPage = ConfigPageObject(app: app)
        let startingPage =
            configPage
            .selectAccount() as? (any LoggedOutPage)
        promotionsSummaryPage = try startingPage?.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password
        )
        .viewPromotionsSummary()

    }

    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }

    // Promotions strings
    let promotionsLabel = "推广和优惠"
    let viewMoreText = "查看更多"

    let promoSN24Title = "Earn 2 Ways on 2-Night Stays"
    let promoHE24Title =
        "Earn 1,000 Bonus Points & 1 Bonus Elite Night Credit Each Night."

    let overlayIcon = "Promotion Achieved"
    let overlayText = "全新推广活动"
    let detailButton = "详情"
    let registrationButton = "登记参与"

    let offersPageTitle = "推广和优惠"
    let newPromotionTitle = "新促销"
    let trendingOffersTitle = "推荐优惠"

    let trendingOffer = "Earn 25,000 Bonus Points with Vacations by Marriott"
    let trendingOfferOverlayIcon = "Lock"
    let trendingOfferOverlayText = "Member Exclusive"
    let trendingOfferSubtitle = "Book 4+ nights by July 31, 2024"

    let recommendedForYouTitle = "精彩推荐"
    let horizontalPropertyName = "纽约马奎斯万豪酒店"
    let horizontalPropertyImage = "Preview/Golf"
    let horizontalPropertyOverlayText = "9 Offers"
    let wishlistTitle = "我的收藏优惠"
    let wishlistPropertyIcon = "Marriott"

    let promoDetailsTitle = "Earn 2 Ways on 2-Night Stays"
    let promoOfferShortDescription =
        "Second Night's the Charm.\r\nEarn up to 4,000 Bonus Points on Each Stay of 2+ Nights."
    let registerButton = "登记参与"

    let successfulSnackbarMessage = "您已成功登记参与此推广活动。"

    let registeredPromoSN24ExpirationDate = "赚取积分截至 11/26/26"
    let registeredPromoSN24ProgressLabel = "1住宿中的 0"

    let registeredPromoTitle = "当前促销活动"
    let registeredSN24PointsTitle = "已赚取积分"
    let registeredSN24NavigationButton = "预定住宿"

    let pointsEarnedTileTitle = "已赚取奖励积分"

    func testNewPromos() throws {
        promotionsSummaryPage =
            try promotionsSummaryPage
            .verifyPromoText(for: .promotionsLabel, with: promotionsLabel)

            // Verify New Promos on Summary page
            .areNewPromosShowing()
            .verifyPromoText(
                for: .newPromotionSN24OverlayIcon,
                with: overlayIcon
            )
            .verifyPromoText(
                for: .newPromotionSN24OverlayText,
                with: overlayText
            )
            .verifyPromoText(for: .promoSN24Title, with: promoSN24Title)
            .verifyPromoText(for: .promoSN24DetailButton, with: detailButton)
            .verifyPromoText(
                for: .promoSN24RegisterButton,
                with: registrationButton
            )
            .verifyPromoText(
                for: .newPromotionHE24OverlayIcon,
                with: overlayIcon
            )
            .verifyPromoText(
                for: .newPromotionHE24OverlayText,
                with: overlayText
            )
            .verifyPromoText(for: .promoHE24Title, with: promoHE24Title)
            .verifyPromoText(for: .promoHE24DetailButton, with: detailButton)
            .verifyPromoText(
                for: .promoHE24RegisterButton,
                with: registrationButton
            )

        // Navigate to and verify Promo Offers Page
        var promoOffersPage =
            promotionsSummaryPage
            .viewPromoOffers()
            .verifyOffersText(
                for: .navigationHeaderTitle,
                with: offersPageTitle
            )

        // Verify New Promos
        try promotionsSummaryPage.areNewPromosShowing()
        promoOffersPage
            .verifyOffersText(
                for: .newPromotionTitle,
                with: newPromotionTitle
            )

        // Trending offer
        //            .verifyOffersText(
        //                for: .trendingOffersTitle,
        //                with: trendingOffersTitle
        //            )
        //            .viewTrendingOffer(for: trendingOffer)
        //            .assertIsShowing()
        //            .verifyTrendingOffer(item: .offersTitle, with: trendingOffer)
        //            .verifyTrendingOffer(
        //                item: .overlayIcon,
        //                with: trendingOfferOverlayIcon
        //            )
        //            .verifyTrendingOffer(
        //                item: .overlayText,
        //                with: trendingOfferOverlayText
        //            )
        //            .verifyTrendingOffer(
        //                item: .offersSubtitle,
        //                with: trendingOfferSubtitle
        //            )

        // Recommended For You
//        promoOffersPage  // Should this show if there are no items?
//            .verifyOffersText(
//                for: .recommendedForYouTitle,
//                with: recommendedForYouTitle
//            )
//            .verifyOffersText(
//                for: .horizontalPropertyName,
//                with: horizontalPropertyName
//            )
//            .verifyOffersText(
//                for: .horizontalPropertyOverlayText,
//                with: horizontalPropertyOverlayText
//            )
//
//            // From Your Wishlists
//            .verifyOffersText(for: .wishlistTitle, with: wishlistTitle)  // Should this show if there are no items?
//            .verifyOffersText(
//                for: .wishlistPropertyName,
//                with: horizontalPropertyName  // Not pulling from wishlist
//            )
//            .verifyOffersText(
//                for: .wishlistPropertyIcon,
//                with: wishlistPropertyIcon
//            )

        // Promo Details Page
        let promoDetailsPage =
            promoOffersPage
            .viewPromoDetail(for: .newPromotionSN24)
            .assertIsShowing()
            .verifyPromoDetailsText(
                for: .navigationHeaderTitle,
                with: promoDetailsTitle
            )
            .verifyPromoDetailsText(
                for: .promoOfferShortDescription,
                with: promoOfferShortDescription
            )

        promoOffersPage =
            try promoDetailsPage
            .verifyPromoDetailsText(
                for: .registerButton,
                with: registerButton
            )
            .navigateBack() as! any PromotionOffersPage
        promotionsSummaryPage = promoOffersPage.navigateBack()
    }

    func testPromoRegistration() throws {

        // Register from Promo Summary
        var promoDetails =
            promotionsSummaryPage
            .registerPromoOffer(
                for: .newPromotionSN24
            )

        try mockHelper.registerRestMockEmpty200(
            for: "POST /promotions"
        )
        try mockHelper.registerRestMock(
            data: MockPromotionsData.newPromosRegistered(),
            for: "GET /promotions"
        )

        // Verify Snack bar
        try promoDetails.verifySnackbarMessage(successfulSnackbarMessage)

        // Verify Registered Promo in Home page
        try mockHelper.registerRestMock(
            data: MockPromotionsData.newPromosRegistered(),
            for: "GET /promotions"
        )

        // Navigate back and verify registered status
        promotionsSummaryPage =
            try promoDetails.navigateBack() as? any PromotionsSummaryPage
        promotionsSummaryPage
            .verifyPromoText(
                for: .registeredPromoSN24Title,
                with: promoSN24Title
            )
            .verifyPromoText(
                for: .registeredPromoSN24ExpirationDate,
                with: registeredPromoSN24ExpirationDate
            )
            .verifyPromoText(
                for: .registeredPromoSN24ProgressLabel,
                with: registeredPromoSN24ProgressLabel
            )

        // Navigate to Offers page and verify registered status
        let promoOffersPage = promotionsSummaryPage.viewPromoOffers()
            .viewRegisteredOffers()
            .assertIsShowing()
            .verifyOffersText(
                for: .registeredPromotionTitle,
                with: registeredPromoTitle
            )
            .verifyOffersText(
                for: .registeredSN24Title,
                with: promoDetailsTitle
            )
            .verifyOffersText(
                for: .registeredSN24Expiration,
                with: registeredPromoSN24ExpirationDate
            )
            .verifyOffersText(
                for: .registeredSN24ProgressLabel,
                with: registeredPromoSN24ProgressLabel
            )
            .verifyOffersText(for: .registeredSN24PointsTile, with: "0")
//            .verifyOffersText(
//                for: .registeredSN24PointsTile,
//                with: registeredSN24PointsTitle
//            )
            .verifyOffersText(
                for: .registeredSN24BookNowButtonLabel,
                with: registeredSN24NavigationButton
            )

        promoDetails =
            try promoOffersPage
            .viewPromoDetail(
                for: .registeredPromoSN24
            )
            .assertIsShowing()
            .isRegistered()
            .verifyPromoDetailsText(
                for: .promoProgressBarLabel,
                with: registeredPromoSN24ProgressLabel
            )
            .verifyPromoDetailsText(
                for: .pointsEarnedTileTitle,
                with: pointsEarnedTileTitle
            )
            .verifyPromoDetailsText(for: .pointsEarnedTileValue, with: "0")

    }
}
