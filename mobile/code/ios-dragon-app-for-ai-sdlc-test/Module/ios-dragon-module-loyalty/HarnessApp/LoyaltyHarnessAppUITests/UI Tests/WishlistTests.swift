//
//  WishlistTests.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/7/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class WishlistTests: TestCase {

    var wishlistPage: (any WishlistPage)!
    lazy var mockHelper = MockGraphQLHelper.create(
        withBundle: Bundle(for: type(of: self))
    )

    override func setUp() async throws {
        try skipFlakyTest("Most Loved Property isn't being populated")
        try mockHelper.setupServer()
        try mockHelper.registerMock(
            data: MockSignInUserData.user(),
            for: "iOSChinaSignInUserQuery"
        )
        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(),
            for: "iOSChinaGuestProfileQuery"
        )
        mockHelper.configureApp(app)

        try await super.setUpWithError()
    }

    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }

    let pageTitle = "我的收藏"
    let createWishlistTitle = "创建您的首个收藏清单"
    let createWishlistBody = "在搜索酒店时，您可点击心形图标，将您喜欢的酒店保存至收藏清单中。"
    let createWishlistButton = "创建收藏清单"

    let mostLovedPropertyHeader = "非常喜欢的酒店"
    let property = "纽约马奎斯万豪酒店"

    let saveToWishlistTitle = "保存至"
    let saveToWishlistDoneButton = "完成"
    let createWishlistSheetButton = "创建收藏清单"
    let createWishlistSheetTitle = "创建收藏清单"
    let saveWishlistButton = "保存"
    let createWishlistImage = "Heart Filled"

    let wishlistName = "Wishlist1"
    let emptyWishlistCount = "已保存0家酒店"

    let emptyWishlistDetailText = "准备好添加酒店到这份收藏清单了吗？"
    let startBrowsingButton = "开始浏览"

    let actionSheetTitle = "收藏清单选项"
    let cancelActionSheet = "取消"
    let renameWishlist = "重命名"
    let deleteWishlist = "删除此清单"

    let deleteAlertMessage = "您的收藏清单及其所有酒店都将被删除。"
    let alertCancelButton = "取消"
    let alertDeleteButton = "删除"

    let savedWishlistCount = "已保存1家酒店"
    let propertyRatingIcon = "Star Filled"
    let propertyRatingText = "4.2"
    let propertyDiningText = "餐饮"
    let propertyBeachText = "海滩"

    func testEmptyWishlist() throws {
        let updatedWishlistName = "RenamedWishlist"
        let deleteAlertHeader = #"删除“\#(updatedWishlistName)”？ "#

        try mockHelper.registerMock(
            data: MockWishlistData.emptyWishlist(),
            for: "iOSChinaGuestWishlistsQuery"
        )
        try mockHelper.registerMock(
            data: MockWishlistData.wishlistMutation(),
            for: "iOSChinaMutateGuestWishlistsMutation"
        )
        try mockHelper.registerMock(
            data: MockDragonPropertyBasicInformationListData.basicList(),
            for: "iOSChinaPropertyBasicInformationListQuery"
        )

        // Need to place inside tests to pick up correct mocks
        let configPage = ConfigPageObject(app: app)
        let startingPage =
            configPage
            .selectAccount() as? (any LoggedOutPage)
        wishlistPage = try startingPage?.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password
        )
        .viewQuickActionBar()
        .viewWishlist()

        // Create Wishlist section
        wishlistPage.assertTrue(try wishlistPage.isCreateWishlistShowing())
            .verifyWishlistText(for: .navigationHeaderTitle, with: pageTitle)
            .verifyWishlistText(
                for: .createWishlistTitle,
                with: createWishlistTitle
            )
            .verifyWishlistText(
                for: .createWishlistBody,
                with: createWishlistBody
            )
            .verifyWishlistText(
                for: .createWishlistButton,
                with: createWishlistButton
            )

            // Most Loved Property section
            .verifyWishlistText(
                for: .mostLovedPropertyHeader,
                with: mostLovedPropertyHeader
            )
        let wishlistProperty = wishlistPage.viewWishlistProperty(name: property)
            .assertIsShowing()
        wishlistProperty.assert(
            wishlistProperty.getPropertyName(),
            equals: property
        )

        // Save to wishlist
        var wishlistSheet = wishlistProperty.favoriteProperty()
        wishlistSheet.assertTrue(try wishlistSheet.isSaveToWishlistShowing())
            .verifyWishlistText(
                for: .wishlistSheetTitle,
                with: saveToWishlistTitle
            )
            .verifyWishlistText(
                for: .saveToWishlistDoneButton,
                with: saveToWishlistDoneButton
            )
            .verifyWishlistText(for: .addWishlistImage, with: "Plus")
            .verifyWishlistText(
                for: .createWishlistButton,
                with: createWishlistSheetButton
            )

        wishlistPage = try wishlistSheet.dismissSheet() as? any WishlistPage
        wishlistPage.assertIsShowing()

        wishlistSheet = wishlistProperty.favoriteProperty()
            .assertTrue(try wishlistSheet.isSaveToWishlistShowing())
            .addWishlist()

            // Create Wishlist
            .assertTrue(try wishlistSheet.isCreateWishlistShowing())
            .verifyWishlistText(
                for: .wishlistSheetTitle,
                with: createWishlistSheetTitle
            )
            .verifyWishlistText(
                for: .saveWishlistButton,
                with: saveWishlistButton
            )
            .verifyWishlistText(
                for: .createWishlistImage,
                with: createWishlistImage
            )
            .verifyWishlistText(for: .wishlistTextfield, with: "")

        wishlistPage = try wishlistSheet.dismissSheet() as? any WishlistPage
        wishlistPage.assertIsShowing()

        wishlistSheet = wishlistPage.createAWishlist()
            .assertTrue(try wishlistSheet.isCreateWishlistShowing())

        // Add a wishlist
        try mockHelper.registerMock(
            data: MockWishlistData.newWishlist(),
            for: "iOSChinaGuestWishlistsQuery"
        )
        wishlistPage =
            wishlistSheet.updateWishlist(named: wishlistName)
            as? any WishlistPage
        wishlistPage.assertTrue(try wishlistPage.isWishlistShowing())
            .verifyWishlistText(
                for: .wishlistPlaceholderImage,
                with: createWishlistImage
            )
            .verifyWishlistText(for: .wishlistName, with: wishlistName)
            .verifyWishlistText(
                for: .savedWishlistCount,
                with: emptyWishlistCount
            )

        // Wishlist Detail
        var wishlistDetail = wishlistPage.viewWishlistDetail()
            .assertIsShowing()
            .verifyDetailText(for: .navigationHeaderTitle, with: wishlistName)
            .verifyDetailText(
                for: .wishlistSavedCount,
                with: emptyWishlistCount
            )
            .verifyDetailText(for: .emptyWishlistImage, with: "beachchairs")
            .verifyDetailText(
                for: .emptyWishlistDetailText,
                with: emptyWishlistDetailText
            )
            .verifyDetailText(
                for: .startBrowsingButton,
                with: startBrowsingButton
            )

            // Action Sheet
            .tapWishlistDetail(.moreButton)
        wishlistDetail.assertTrue(wishlistDetail.isActionSheetShowing())
            .getSystemLabel(for: .actionSheetTitle, with: actionSheetTitle)
            .getSystemLabel(for: .cancelActionSheet, with: cancelActionSheet)
            .getSystemLabel(for: .renameWishlist, with: renameWishlist)
            .getSystemLabel(for: .deleteWishlist, with: deleteWishlist)

        // Cancel Sheet
        wishlistDetail.tapWishlistDetail(.cancelActionSheet)
            .assertFalse(wishlistDetail.isActionSheetShowing())

        // Rename
        try mockHelper.registerMock(
            data: MockWishlistData.wishlistMutation(),
            for: "iOSChinaMutateGuestWishlistsQuery"
        )
        try mockHelper.registerMock(
            data: MockWishlistData.renameWishlist(),
            for: "iOSChinaGuestWishlistsQuery"
        )
        wishlistDetail.tapWishlistDetail(.moreButton)
        wishlistSheet = wishlistDetail.renameWishlist()
            .verifyWishlistText(for: .wishlistSheetTitle, with: renameWishlist)
        wishlistDetail =
            try wishlistSheet.dismissSheet() as! any WishlistDetailPage
        wishlistDetail.tapWishlistDetail(.moreButton)
        wishlistSheet = wishlistDetail.renameWishlist()
        wishlistDetail =
            wishlistSheet.updateWishlist(named: updatedWishlistName)
            as! any WishlistDetailPage
        wishlistPage = wishlistDetail.navigateBack()  // Workaround
        wishlistPage.verifyWishlistText(
            for: .wishlistName,
            with: updatedWishlistName
        )
        wishlistDetail = wishlistPage.viewWishlistDetail()
        wishlistDetail.verifyDetailText(
            for: .navigationHeaderTitle,
            with: updatedWishlistName
        )

        // Delete
        try mockHelper.registerMock(
            data: MockWishlistData.wishlistMutation(),
            for: "iOSChinaMutateGuestWishlistsQuery"
        )
        try mockHelper.registerMock(
            data: MockWishlistData.emptyWishlist(),
            for: "iOSChinaGuestWishlistsQuery"
        )
        wishlistDetail.tapWishlistDetail(.moreButton)
            .tapWishlistDetail(.deleteWishlist)
            .getSystemLabel(for: .deleteAlertHeader, with: deleteAlertHeader)
            .getSystemLabel(for: .deleteAlertMessage, with: deleteAlertMessage)
            .getSystemLabel(for: .alertCancelButton, with: alertCancelButton)
            .getSystemLabel(for: .alertDeleteButton, with: alertDeleteButton)
            .tapWishlistDetail(.alertCancelButton)
            .tapWishlistDetail(.moreButton)
            .tapWishlistDetail(.deleteWishlist)
        wishlistPage = wishlistDetail.confirmDelete()
        wishlistPage.assertTrue(try wishlistPage.isCreateWishlistShowing())
    }

    func testExistingWishlist() throws {

        try mockHelper.registerMock(
            data: MockWishlistData.populatedWishlist(),
            for: "iOSChinaGuestWishlistsQuery"
        )
        try mockHelper.registerMock(
            data: MockDragonPropertyBasicInformationListData.basicList(),
            for: "iOSChinaPropertyBasicInformationListQuery"
        )

        // Need to place inside tests to pick up correct mocks
        let configPage = ConfigPageObject(app: app)
        let startingPage =
            configPage
            .selectAccount() as? (any LoggedOutPage)
        wishlistPage = try startingPage?.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password
        )
        .viewQuickActionBar()
        .viewWishlist()
        .assertIsShowing()
        .verifyWishlistText(for: .wishlistName, with: wishlistName)
        .verifyWishlistText(for: .savedWishlistCount, with: savedWishlistCount)

        let wishlistDetail = wishlistPage.viewWishlistDetail()
        wishlistDetail.assertTrue(try wishlistDetail.isPopulatedWishlistDetailShowing())
            .verifyDetailText(for: .propertyName, with: property)
            .verifyDetailText(for: .propertyRatingIcon, with: propertyRatingIcon)
            .verifyDetailText(for: .propertyRatingText, with: propertyRatingText)
            .verifyDetailText(for: .propertyDiningIcon, with: "Dining")
            .verifyDetailText(for: .propertyDiningText, with: propertyDiningText)
            .verifyDetailText(for: .propertyBeachIcon, with: "Beach")
            .verifyDetailText(for: .propertyBeachText, with: propertyBeachText)

        // TODO: Need to add and remove properties to wishlist after implementation
    }
}
