//
//  NightsActivityTests.swift
//  Loyalty
//
//  Created by Ryan Tan on 8/22/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class NightsActivityTests: TestCase {

    var nightsActivityPage: (any NightsActivityPage)!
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
                rewardScenario: .ambassadorAccount()
            ),
            for: "iOSChinaGuestProfileQuery"
        )
        
        try mockHelper.registerMock(
            data: MockGuestAccountActivityData.eliteUser(
                with: .pastWeek,
                date2: .pastMonth
            ),
            for: "iOSChinaGuestAccountActivityQuery"
        )

        mockHelper.configureApp(app)

        try await super.setUpWithError()
        
        let configPage = ConfigPageObject(app: app)
        let startingPage =
            configPage
            .selectAccount() as? (any LoggedOutPage)
        nightsActivityPage = try startingPage?.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password
        )
        .viewAccountSummary()
        .viewNightsActivity()

    }

    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }

    let pageTitle = "房晚动态"
    let welcomeMessage = "您是尊贵大使会员"
    let renewStatusIcon = "Renew"
    let renewStatusTitle = "继续保持尊贵大使会员"
    let renewStatusMessage = "续享大使服务需累积 46 晚 +  20,421  美元消费"
    let renewStatusBenefitsButton = "预览礼遇 "

    let nightsTotalHeader = "房晚总数"
    let selectedYearButton = "2025"
    let nightsStayedTooltipButton = "住宿晚数 ⓘ"
    let nightsStayedValue = "166"
    let nightsStayedTooltipTitle = "住宿晚数"
    let nightsStayedTooltipMessage = "在万豪旅享家旗下参与酒店于一个日历年内按合格房价支付或通过积分或奖励兑换并已完成的房晚。"
    let paidNights = "已付"
    let paidNightsValue = "166"
    let redeemedNights = "优惠券兑换"
    let redeemedNightsValue = "0"
    let bonusNightsTooltipButton = "奖励晚数 ⓘ"
    let bonusNightsValue = "0"
    let bonusNightsTooltipTitle = "奖励晚数"
    let bonusNightsTooltipMessage = "奖励房晚指通过推广活动、万豪旅享家信用卡或万豪旅享家会务活动赚取的房晚。此类房晚与已住宿的房晚不同。"
    let promotional = "推广活动"
    let promotionalValue = "0"
    let creditCard = "万豪旅享家信用卡"
    let creditCardValue = "0"
    let events = "万豪旅享家“Events”会务计划"
    let eventsValue = "0"
    let totalNights = "2025 房晚总数"
    let totalNightsValue = "166"
    let topQualifiedSpend = "合格消费总额"
    let topQualifiedSpendValue = "2579"

    let seeAllActivityButton = "查看所有账户动态"
    let seeLifetimeStatusButton = "查看终生会籍进展"
    let missingPastStayButton = "遗漏了住宿？ ⓘ"

    let missingStayTitle = "遗漏了住宿？"
    let missingStayMessage = """
        我们很愿意提供帮助。您的住宿未能体现可能存在这些原因：
        • 住宿信息可能需要至多两周时间更新才能体现
        • 通过第三方网站或旅行社、以团体价格或使用礼券/奖励完成的预订不符合积分赚取条件
        """
    let reportMissingStayButton = "报告遗漏住宿"

    let sheetTitle = "分享您的成绩"
    let sheetMessage = "精彩体验值得炫！这份速览卡片汇总了迄今为止您在万豪旅享家所取得的非凡成绩，精彩体验值得与大家分享。"
    let sheetCTA = "分享"
    let achievementCardImage = "Elite Status"
    let achievementCardTier = "尊贵大使会员"
    let achievementCardPointsLabel = "总积分"
    let achievementCardPoints = "288,695"
    let achievementCardYearsLabel = "加入常客计划的年数"
    let achievementCardYears = "0"
    let achievementCardNightsLabel = "本年度住宿晚数"
    let achievementCardNights = "166"
    let achievementCardLifetimeNightsLabel = "加入迄今累积有效房晚"
    let achievementCardLifetimeNights = "4"
    let navId = "查看我的万豪旅享家高光成绩！"

    func testNightsActivity() throws {

        // Verify page strings
        nightsActivityPage = try nightsActivityPage.verifyPageTitle(pageTitle)
            .verifyNightsActivityDetails(
                NightsActivityModel(
                    welcomeMessage: welcomeMessage,
                    renewStatusIcon: renewStatusIcon,
                    renewStatusTitle: renewStatusTitle,
                    renewStatusMessage: renewStatusMessage,
                    renewStatusBenefitsButton: renewStatusBenefitsButton,
                    nightsTotalHeader: nightsTotalHeader,
                    selectedYearButton: selectedYearButton,
                    nightsStayed: "\(nightsStayedTooltipButton)、\(nightsStayedValue)",
                    paidNights: "\(paidNights)、\(paidNightsValue)",
                    redeemedNights: "\(redeemedNights)、\(redeemedNightsValue)",
                    bonusNights: "\(bonusNightsTooltipButton)、\(bonusNightsValue)",
                    promotional: "\(promotional)、\(promotionalValue)",
                    creditCard: "\(creditCard)、\(creditCardValue)",
                    events: "\(events)、\(eventsValue)",
                    totalNights: "\(totalNights)、\(totalNightsValue)",
                    topQualifiedSpend:
                        "\(topQualifiedSpend)、\(topQualifiedSpendValue)",
                    seeAllActivityButton: seeAllActivityButton,
                    seeLifetimeStatusButton: seeLifetimeStatusButton,
                    missingPastStayButton: missingPastStayButton
                )
            )
            .verifyNightsActivityText(
                for: .nightsStayedTooltipButton,
                with: nightsStayedTooltipButton
            )
            .verifyNightsActivityText(
                for: .bonusNightsTooltipButton,
                with: bonusNightsTooltipButton
            )

            // Verify Nights Stayed tooltip sheet
            .viewNightsStayedTooltipSheet()
            .verifyNightsActivityText(
                for: .informationSheetTitle,
                with: nightsStayedTooltipTitle
            )
            .verifyNightsActivityText(
                for: .nightsStayedTooltipMessage,
                with: nightsStayedTooltipMessage
            )
            .dismissInformationSheet()

            // Verify Bonus Nights tooltip sheet
            .viewBonusNightsTooltipSheet()
            .verifyNightsActivityText(
                for: .informationSheetTitle,
                with: bonusNightsTooltipTitle
            )
            .verifyNightsActivityText(
                for: .bonusNightsTooltipMessage,
                with: bonusNightsTooltipMessage
            )
            .dismissInformationSheet()

            // Verify benefits navigation
            .viewBenefits()
            .isOn(page: .ambassadorPage)
            .navigateBackToNightsActivity()

            // Verify Picker
            .verifySelectedYearPicker(selectedYearButton)

            // Verify Navigation to Account Activity
            .viewAllAccountActivity()
            .verifyPage(title: "账户活动")
            .navigateBackToNightsActivity()

            // Verify Navigation to Lifetime Status
            .viewLifetimeStatus()
            .verifyPageTitle("终生会籍资格")
            .verifyShareSheet(
                title: sheetTitle,
                message: sheetMessage,
                ctaLabel: sheetCTA
            )
            .verifyLifetimeStatusText(
                for: .achievementCardImage,
                with: achievementCardImage
            )
            .verifyLifetimeStatusText(
                for: .achievementCardTier,
                with: achievementCardTier
            )
            .verifyLifetimeStatusText(
                for: .achievementCardPointsLabel,
                with: achievementCardPointsLabel
            )
            .verifyLifetimeStatusText(
                for: .achievementCardPoints,
                with: achievementCardPoints
            )
            .verifyLifetimeStatusText(
                for: .achievementCardYearsLabel,
                with: achievementCardYearsLabel
            )
            .verifyLifetimeStatusText(
                for: .achievementCardYears,
                with: achievementCardYears
            )
            .verifyLifetimeStatusText(
                for: .achievementCardNightsLabel,
                with: achievementCardNightsLabel
            )
            .verifyLifetimeStatusText(
                for: .achievementCardNights,
                with: achievementCardNights
            )
            .verifyLifetimeStatusText(
                for: .achievementCardLifetimeNightsLabel,
                with: achievementCardLifetimeNightsLabel
            )
            .verifyLifetimeStatusText(
                for: .achievementCardLifetimeNights,
                with: achievementCardLifetimeNights
            )
            .verifyActivityShareSheet(navId)
            .dismissShareCta()
            .navigateBackToNightsActivity()

            // View Missing Past Stay Sheet
            .viewMissingPastStaySheet()
            .verifyNightsActivityText(
                for: .missingStayTitle,
                with: missingStayTitle
            )
            .verifyNightsActivityText(
                for: .missingStayMessage,
                with: missingStayMessage
            )
            .verifyNightsActivityText(
                for: .reportMissingStayButton,
                with: reportMissingStayButton
            )
        //            .verifyWebviewForReportMissingStay()
        //            .dismissWebView()
    }
}
