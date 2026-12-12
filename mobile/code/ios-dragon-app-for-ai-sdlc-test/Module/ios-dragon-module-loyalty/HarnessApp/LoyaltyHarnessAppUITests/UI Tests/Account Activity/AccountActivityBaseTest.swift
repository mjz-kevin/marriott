//
//  AccountActivityBaseTest.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/15/25.
//

import UITestUtilities
import CoreTestUtilities
import XCTest

class AccountActivityBaseTest: TestCase {
    
    var accountActivityPage: AccountActivityPage!
    lazy var mockHelper = MockGraphQLHelper.create(withBundle: Bundle(for: type(of: self)))
        
    
    override func setUp() async throws {
        app.terminate()
        app.resetAuthorizationStatus(for: .userTracking)
        
        try mockHelper.setupServer()
        mockHelper.configureApp(app)
        
        try await super.setUpWithError()
    }
    
    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }
    
    // Account Activity strings
    let title = "账户活动"
    let pointsLabel = "总积分"
    let nightsLabel = "本年度住宿晚数"
    let points = "288,695"
    let nights = "4"
    let hotelBillText = "您的酒店账单确认后，会显示于相关酒店住宿下方。"
    let qualifyingActivity = "符合资格的活动"
    let missingStay = "住宿补登申请表"
    let noActivityText = "未发现活动"
    let twentyFourMonths = "最近 24 个月"
    let twelveMonths = "最近 12 个月"
    let sixMonths = "最近 6 个月"
    let threeMonths = "最近 3 个月"
    let currentMonth = "当前月份"
    let currentYear = "本年度"
    let allTypes = "所有类别"
    let rewards = "礼赏"
    let stays = "酒店住宿"
    let bonuses = "奖励"
    
    // Hotel Stay Strings
    let hotelStayDate = "\(TripTestDates.startDateFormat(.pastWeek)("YYYY年M月d日"))"
    let hotelStayAwardType = "HOTEL STAY"
    let hotelStayDescription = "CY MONTREAL AIRPORT"
    let hotelStayDetailDescription = "Courtyard Montreal Airport"
    let hotelStayPoints = "1 晚 • 10,839 已赚取积分"
    let hotelStayNightsLabel = "晚"
    let hotelStayNightsValue = "1 晚"
    let pointsActivityLabel = "已赚取积分"
    let hotelStayPointsValue = "10,839点积分"
    let hotelStayBasePoints = "7,226点基础积分"
    let hotelStayElitePoints = "+3,613点尊贵会员奖励积分"
    let hotelStayBillPrepText = "正在准备在酒店的账单"
    let hotelStayBillPrepSubText = "在此期间，请与酒店联系了解详情。"
    let hotelStayAddressLabel = "地址"
    let hotelStayAddress = "7000 Place Robert-Joncas、Montreal, QC, Canada H4M 2Z5"
    let hotelStayPhoneNumber = "+18883395339"
    
    // Reward Strings
    let rewardDate = "\(TripTestDates.endDateFormat(.pastMonth)("YYYY年M月d日", duration: 86400))"
    let rewardAwardType = "REWARDS"
    let rewardDescription = "PREMIER VISA ANNIV FREE NIGHT UP TO 25K POINTS"
    let rewardPoints = "0 晚 • 0 已赚取积分"
    let rewardPointsValue = "0"
    
    // Bonus Strings
    let bonusDate = "\(TripTestDates.startDateFormat(.pastMonth)("YYYY年M月d日"))"
    let bonusAwardType = "BONUS"
    let bonusDescription = "ADJUSTMENT - POSITIVE"
    let bonusPoints = "0 晚 • 250,000 已赚取积分"
    let bonusPointsValue = "250,000"
    
    // January points values
    let monthlyBalances = "月计余额"
    let jan = "一月 2025年"
    let startingBalanceLabel = "期初余额"
    let janStartingBalance = "12,306"
    let pointsEarnedLabel = "已赚取积分"
    let endingBalanceLabel = "期末余额"
    let janEndingBalance = "12,306"
    
    // March points values
    let march = "三月 2025年"
    let marchStartingBalance = "12,306"
    let marchPointsEarned = "250,000"
    let marchEndingBalance = "262,306"
    
    func loginWithActivity() throws {
        try mockHelper.registerMock(data: MockSignInUserData.user(), for: "iOSChinaSignInUserQuery")
        try mockHelper.registerMock(data: MockGuestProfileData.userProfile(rewardScenario: .ambassadorAccount()), for: "iOSChinaGuestProfileQuery")
        try mockHelper.registerMock(
            data: MockGuestAccountActivityData.eliteUser(
                with: .pastWeek, date2: .pastMonth),
            for: "iOSChinaGuestAccountActivityQuery")
        
        let configPage = ConfigPageObject(app: app)
        let startingPage = configPage
            .selectAccount() as? (any LoggedOutPage)
        accountActivityPage = try startingPage?.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password)
            .viewQuickActionBar()
            .viewAccountActivity()
    }
    
    func loginWithNoActivity() throws {
        try mockHelper.registerMock(data: MockSignInUserData.user(), for: "iOSChinaSignInUserQuery")
        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(),
            for: "iOSChinaGuestProfileQuery")
        try mockHelper.registerMock(data: MockGuestAccountActivityData.user(), for: "iOSChinaGuestAccountActivityQuery")
        
        let configPage = ConfigPageObject(app: app)
        let startingPage = configPage
            .selectAccount() as? (any LoggedOutPage)
        accountActivityPage = try startingPage?.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password)
            .viewQuickActionBar()
            .viewAccountActivity()
    }
}
