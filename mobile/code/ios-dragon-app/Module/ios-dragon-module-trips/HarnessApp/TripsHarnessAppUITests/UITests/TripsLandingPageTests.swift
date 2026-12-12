//
//  TripsPageTests.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/20/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class TripsLandingPageTests: TestCase {

    var tripsPage: (any TripsPage)!
    lazy var mockHelper = MockGraphQLHelper.create(
        withBundle: Bundle(for: type(of: self))
    )

    override func setUp() async throws {
        try mockHelper.setupServer()
        try mockHelper.registerMock(
            data: MockSignInUserData.user(),
            for: "DragonSignInUser"
        )
        try mockHelper.registerMock(
            data: MockTripsData.mockDragonTripData(orderScenario: CommerceOrderScenario(orderEdges: [])),
            for: "DragonBasicTrips"
        )
        mockHelper.configureApp(app)

        try await super.setUpWithError()
        let configPage = ConfigPageObject(app: app)
        let startingPage =
            configPage
            .logOut()
            .selectTrips() as? LoggedOutPage
        tripsPage =
            startingPage?.signIn(
                with: TestUsers.silverElite.memberNumber,
                password: TestUsers.silverElite.password
            )

    }

    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }

    let missingUpcomingStaySubtitleText = "未找到近期的住宿？"
    let missingPastStaySubtitleText = "遗漏了过往住宿？"
    let missingUpcomingStayBodyText = """
        如果行程未被列在此处，通常原因包括：
            • 预订时您并未登录。
            • 通过第三方网站预订。我们将为您查找预订，但此预订将无法赚取积分。
        """
    let missingPastStayBodyText =
        "仅显示过去12个月内可以赚取积分的住宿信息。住宿信息可能最长需要两周方可显示。通过第三方网站、以团体价格、通过旅行社或使用礼券/住宿奖励等形式预订的住宿无法赚取积分，亦将不显示在过往住宿信息中。"
    let findReservationButtonLabel = "查找预订"
    let findMissingStayButtonLabel = "查找遗漏的住宿"
    let currentEmptyState = "暂无近期行程。如果需要行程安排，信息会在这里显示。"
    let pastEmptyState = "没有以往行程。如果需要，信息会在这里显示。"
    let canceledEmptyState = "暂无近期行程。如果需要行程安排，信息会在这里显示。"
    let emptyStateButtonLabel = "预订行程"

    func testMissingStayTooltips() throws {
        /// As a user, if I cannot locate my trip in the Current Trips List, I want to use a message that asks the user if there stay is missing, placed prominently at the top of the trip list.  An info icon will be at the end of the text of the button indicating additional details are available. - https://marriottcloud.atlassian.net/browse/GTI-2586

        // Validate "Can't Find Your Stay" option on Current Trips Tab
        // GIVEN: User is signed in and is on the Current Trips Page
        let currentPage = tripsPage.assertIsShowing()
            .selectCurrentTrips()
            .assertIsShowing()

        // WHEN: User sees and clicks on the “Missing an upcoming stay?” or “未找到近期住宿?” ⓘ option
        tripsPage.verifyTripsText(
            for: .missingStayTooltip,
            with: missingUpcomingStaySubtitleText + " ⓘ"
        )
        currentPage.tapMissingTripTooltip()

        // THEN: A half-height modal (bottom sheet style) will pop up
        /*
        >> Body:
        如果行程未被列在此处，通常原因包括：
        * 预订时您并未登录。
        * 通过第三方网站预订。我们将为您查找预订，但此预订将无法赚取积分
         */
        tripsPage.verifyTripsText(
            for: .tooltipSubtitle,
            with: missingUpcomingStaySubtitleText
        )
        .verifyTripsText(
            for: .missingStayText,
            with: missingUpcomingStayBodyText
        )

        // AND: The pop up will include
        // >> Modal ident to swipe down and dismiss / also clicking outside modal dismisses
        // >> Cancel icon “X” in top Right corner, clicking closes modal
        currentPage.tapDismisTooltip()
            .tapMissingTripTooltip()
            .swipeTooltip()

        // WHEN: User clicks on Primary Button CTA: “Find Your Reservation” or “查找预订”
            .tapMissingTripTooltip()
        tripsPage.verifyTripsText(
            for: .findReservationButton,
            with: findReservationButtonLabel
        )
        let findReservationPage = currentPage.findReservation()

            // THEN: User will be taken to Find Your Reservation Form
            .assertIsShowing()

        tripsPage = try findReservationPage.navigateBack() as? any TripsPage

        /// As a user, if I cannot locate my trip in the Past Trips List, I want to use a message that asks the user if there stay is missing, placed prominently at the top of the trip list.  An info icon will be at the end of the text of the button indicating additional details are available. - https://marriottcloud.atlassian.net/browse/GTI-2587
        // Validate "Can't Find Your Stay" option on Past Trips Tab
        let pastPage = tripsPage.selectPastTrips()
        pastPage.assertIsShowing()

        // Past Tooltip
        // WHEN: User sees and clicks on the “Missing an upcoming stay?” or “未找到近期住宿?” ⓘ option
        tripsPage = tripsPage.verifyTripsText(
            for: .missingStayTooltip,
            with: missingPastStaySubtitleText + " ⓘ"
        )
        pastPage.tapMissingTripTooltip()

        // THEN: A half-height modal (bottom sheet style) will pop up
        // AND: The pop up will include: “仅显示过去12个月内可以赚取积分的住宿信息。住宿信息可能最长需要两周方可显示。通过第三方网站、以团体价格、通过旅行社或使用礼券/住宿奖励等形式预订的住宿无法赚取积分，亦将不显示在过往住宿信息中。
        tripsPage.verifyTripsText(
            for: .tooltipSubtitle,
            with: missingPastStaySubtitleText
        )
        .verifyTripsText(for: .missingStayText, with: missingPastStayBodyText)
        pastPage.tapDismisTooltip()
            .tapMissingTripTooltip()
            .swipeTooltip()

        // AND: User clicks on on arrow Icon_ that says: “Find a Missing Stay” or “查找遗漏的住宿”  THEN: User will be taken to a new WebViewController with the correct base URL on environment
            .tapMissingTripTooltip()
        tripsPage.verifyTripsText(
            for: .findMissingStayButton,
            with: findMissingStayButtonLabel
        )
        foundBug("No Webview is displayed", "need to implement") {
            pastPage.findMissingStay()
                .verifyWebViewURL("")
        }

    }

    func testEmptyMessageList() throws {
        /// As a user, while viewing the trips landing page if there are no associated trips with the current option of the landing page (Current|Past|Canceled),  I will see a message to let me know that when I do have trips in the appropriate menu that they will show up there, and to encourage myself that the easiest way to start is by clicking a CTA taking me into a Booking Flow - https://marriottcloud.atlassian.net/browse/GTI-2583

        /// As a user, I want a clear header to see and manage my trips, so that I can quickly understand where I am in the app and access relevant trip categories(Current, Past, or Cancelled) - https://marriottcloud.atlassian.net/browse/GTI-2585

        // GIVEN: A user has no current, past or cancelled reservations in their account and nothing shows up in the tabs
        let currentPage = tripsPage.selectCurrentTrips()
        // WHEN: User will see Navigation Tabs (Current|Past|Cancelled) or (当前|过往行程|已取消) and selects a tab
        // THEN: The selected tab is highlighted and styled differently
        // AND: Selected uses: subTitle/Medium text, w/ alternateText color, has rectangle that floats underneath the size of the text element, uses iconDecorative color, and has a corner radius of 100
        // AND: Selected Tab animates to each tab underneath. AND: Unselected uses: subTitle/Medium text, w/ defaultText color
        try currentPage.assertIsShowing()

        // WHEN: A user navigates to Current Trips Page
        // THEN: User will see the message- “You have no upcoming trips. When you do, they'll appear here.” or “暂无近期行程。如果您有行程安排，信息会在这里显示。“
        // AND: User will see an image of a backpack and luggage
            .isEmptyListShowing()
            .verifyEmptyText(for: .emptyStateBodyText, with: currentEmptyState)
            .verifyEmptyText(for: .primaryButton, with: emptyStateButtonLabel)

        // WHEN: A user navigates to Past Trips Page
        let pastPage = tripsPage.selectPastTrips()
        try pastPage.assertIsShowing()

        // THEN: User will see the message- “You have no past trips. When you do, they'll appear here.” or “没有以往行程。如果需要，信息会在这里显示。“
        // AND: User will see an image of a backpack and luggage
            .isEmptyListShowing()
            .verifyEmptyText(for: .emptyStateBodyText, with: pastEmptyState)
            .verifyEmptyText(for: .primaryButton, with: emptyStateButtonLabel)

        // WHEN: A user navigates to Canceled Trips Page
        let canceledPage = tripsPage.selectCanceledTrips()
        try canceledPage.assertIsShowing()

        // THEN: User will see the message- “You have no canceled trips. When you do, they'll appear here.” or “暂无近期行程。如果需要行程安排，信息会在这里显示。“
        // AND: User will see an image of a backpack and luggage
            .isEmptyListShowing()
            .verifyEmptyText(for: .emptyStateBodyText, with: canceledEmptyState)
            .verifyEmptyText(for: .primaryButton, with: emptyStateButtonLabel)

    }
}
