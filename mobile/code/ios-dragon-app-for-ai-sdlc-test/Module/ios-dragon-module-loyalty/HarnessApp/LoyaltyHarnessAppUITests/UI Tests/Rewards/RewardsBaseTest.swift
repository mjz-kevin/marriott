//
//  RewardsBaseTest.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 9/2/25.
//

import UITestUtilities
import CoreTestUtilities
import XCTest

class RewardsBaseTest: TestCase {
    var loggedOutPage: (any LoggedOutPage)!
    lazy var mockHelper = MockGraphQLHelper.create(withBundle: Bundle(for: type(of: self)))
    
    override func setUp() async throws {
        try mockHelper.setupServer()
        mockHelper.configureApp(app)
        try await super.setUpWithError()
        
        let configPage = ConfigPageObject(app: app)
        loggedOutPage = configPage
            .selectAccount() as? (any LoggedOutPage)
        
    }
    
    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }
    
    let pageTitle = "我的礼赏"
    let freeNights = "免费住宿奖励"
    let nightlyUpgrade = "房晚升级奖励"
    
    // Reward Info
    let bonvoyRewardsHeader = "万豪旅享家礼赏"
//    let freeNightAwardsTileTitle = "免费住宿券"
//    let nightlyUpgradeAwardsTileTitle = "房晚升级奖励"
    let annualChoiceBenefitTitle = "年度礼遇选项"
    let marriottGiftCardsTitle = "万豪礼品卡"
    
    // Award Strings
    let freeNightsIcon = "Free Night Certificates"
    let premierAward = "Premier Free Night Award - 25K"
    let banAward = "BAN Free Night Award 25k Pts"
    let awardInfoCTA = "立即兑换"
    
//    let nightlyAward = "10 房晚升级奖励"
    let nightlyUpgradeIcon = "Suite Night Awards"
    
    // Award Detail
    let awardRedeemHeader = "如何兑换"
    let awardRedeemInstructions = "确认您的预订，系统将提示您使用房晚升级奖励。如果参与活动酒店为房晚升级奖励提供多个房型选择，您即可从中自选喜欢的房型。"
    let awardAdditionalTerms  = "备注：房晚升级奖励不适用于所有预订。每晚房晚升级奖励适用于升级一晚套房或精选尊贵客房住宿。预订一经确认，即可立即提出升级申请。我们将在您入住前五日开始寻找升级客房（艾迪逊酒店、丽思卡尔顿酒店和瑞吉酒店在您入住前三日开始寻找）。如果有可用的精选客房或套房，我们将为您预留。当我们确保为您升级客房时，即会尽快以邮件方式通知您。如果我们暂时未能查到可用升级客房，我们将为您发送信息更新，并且持续查找至抵达前一日下午2点左右。"
    
    // Non-active strings
    let nonActiveTitle = "暂无可用礼赏"
    let nonActiveMessage = "达到 50 或 75 个尊贵会籍有效房晚累计，选择年度礼遇选项，或持有万豪旅享家信用卡，即可解锁精彩礼赏。"
    let nonActiveCTA = "查看详情"
    
    // Free Nights Tile Strings
//    let freeNightsRewardsSheetTitle = "免费住宿券"
    let rewardsSheetDescription = "万豪旅享家旗下任何一家参与的酒店，享受一晚标准客房免费住宿。部分酒店会收取度假酒店维护费。"
    let freeNightsSheetInstructionHeader = "如何赚取"
    let freeNightsSheetInstructions = "达到 75 个尊贵会籍有效房晚累计，选择万豪旅享家信用卡或选择免费住宿奖励作为年度礼遇选项，即可获得免费住宿奖励。"
    let freeNightsSheetCTA = "查看详情"
    
    // Nightly Upgrade Tile Strings
//    let nightlyUpgradeRewardsSheetTitle = "房晚升级奖励"
    let nightlyUpgradeSheetCTA = "查看详情"
    
    // Annual Choice Tile Strings
    let annualChoiceRewardsSheetTitle = "年度礼遇选项"
    let annualChoiceSheetCTA = "查看详情"
    
    // Gift Cards Tile Strings
    let giftCardsRewardsSheetTitle = "万豪礼品卡"
    let giftCardsSheetCTA = "浏览礼品卡"
    
}
