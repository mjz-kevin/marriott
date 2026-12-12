//
//  PrivacyAccountManagementTests.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/15/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class PrivacyAccountManagementTests: TestCase {
    
    var privacyPage: (any PrivacyAccountManagementPage)!
    lazy var mockHelper = MockGraphQLHelper.create(withBundle: Bundle(for: type(of: self)))
    
    override func setUp() async throws {
        try skipFlakyTest("Need requirements for expected behavior.")
        try mockHelper.setupServer()
        try mockHelper.registerMock(data: MockSignInUserData.user(), for: "iOSChinaSignInUserQuery")
        try mockHelper.registerMock(data: MockGuestProfileData.userProfile(profileScenario: ProfileScenario(), contactScenario: ContactScenario()), for: "iOSChinaGuestProfileQuery")
        mockHelper.configureApp(app)
        
        try await super.setUpWithError()
        let configPage = ConfigPageObject(app: app)
        let startingPage = configPage
            .selectAccount() as? (any LoggedOutPage)
        privacyPage = try startingPage?.signIn(with: TestUsers.silverElite.memberNumber, password: TestUsers.silverElite.password)        
            .viewAccountHeading()
            .tapProfileButton()
            .viewPrivacyAccountManagement()
    }
    
    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }
    
    // Privacy And Account Management Landing page
    let title = "隐私和账户管理"
    
    let privacyStatement = "中国大陆隐私声明摘要"
    let privacyStatementUrl = "https://www.marriott.com.cn/about/privacy.mi"
    
    let dataPrivacyCenter = "隐私中心"
    let dataPrivacyCenterUrl = "https://www.marriott.com.cn/about/privacy.mi"
    
    let termsAndConditions = "细则及条款"
    
    let cancelOrDeleteAccount = "取消或删除账户"
    let personalizedRecommendation = "个性化推荐"
    
    // Terms and Conditions
    let termsContent = "万豪旅享家常客计划会籍及其礼遇由万豪国际集团全权提供。万豪国际及其合作伙伴计划有权随时变更、限制、修改或取消计划细则、规定、奖励内容和奖励级别，无须事先知会，即便此类变更可能会影响已累计积分或飞行里程的价值、使用已累计积分或飞行里程的能力或获取特定奖励的能力。万豪国际及其合作伙伴计划，有权但不限于做出如下行为："
    let bulletPoint1 = "增加或减少入住酒店可获得的积分或飞行里程，以及获得奖励所需的积分或飞行里程；"
    let bulletPoint2 = "撤消、限制、修改或取消任意奖励或类别；"
    let bulletPoint3 = "在参与计划的任意酒店添加不适用日期，限制任何参与计划酒店可用于兑换奖励的客房，更改或限制参与计划酒店，或限制奖励的有效期限；"
    let bulletPoint4 = "变更计划礼遇、旅行合作伙伴、万豪国际或其旅行合作伙伴服务地点、参与条件，以及赚取、兑换、保持、没收积分或飞行里程的细则，或奖励使用细则；"
    let bulletPoint5 = "更改或取消其合作伙伴计划奖励。 累积积分或里程并不会为会员带来有关积分、里程、奖励或计划礼遇的既得权利。在累积积分或里程的过程中，任何奖励或奖励级别的存续均有可能变动。"
    let seeAllTermsButtonLabel = "查看万豪旅享家完整细则及条款"
    let seeOtherTermsButtonLabel = "查看其他细则和条款"
    let termsCTALabel = "明白，谢谢。"
    
    // Cancel Or Delete Account
    let cancelAccountText = "取消账户、提交请求停用您的万豪旅享家账户。所有未兑换的积分、奖励和所获会籍都将被没收，但仍会保留在我们的系统中。"
    let deleteAccountText = "删除账户、提交请求删除您的万豪旅享家账户信息（包括您的个人数据）。所有未兑换的积分、奖励和所获会籍将被没收，且不能复原或转让。此数据无法恢复。"
    let additionalSupportTitle = "额外支持"
    let customerSupportLabel = "客户支持"
    let phoneIcon = "Phone"
    
    // Personalized Description
    let personalizedDescription = "开启后将展示个性化推荐。"
    
    func testPrivacyAndAccount() throws {
        
        privacyPage = try privacyPage
            .verifyPrivacyElementLabels(
                PrivacyAccountManagementModel(
                    navigationHeaderTitle: title,
                    privacyStatementLabel: privacyStatement,
                    dataPrivacyCenterLabel: dataPrivacyCenter,
                    termsAndConditionsLabel: termsAndConditions,
                    cancelOrDeleteAccountLabel: cancelOrDeleteAccount,
                    personalizedRecommendationLabel: personalizedRecommendation))
        
        // View Privacy Choices and verify URL
//            .verifyWebviewFor(.privacyStatement)
//            .verifyWebViewURL(privacyStatementUrl)
//            .dismissWebView()
        
        // View Data Privacy and verify URL
//            .verifyWebviewFor(.dataPrivacyCenter)
//            .verifyWebViewURL(privacyStatementUrl)
//            .dismissWebView()
        
            .viewTermsAndConditions()
            .verifyTermsTexts(
                TermsAndConditionsModel(
                    navigationHeaderTitle: termsAndConditions,
                    termsContent: termsContent,
                    bulletPoint1: bulletPoint1,
                    bulletPoint2: bulletPoint2,
                    bulletPoint3: bulletPoint3,
                    bulletPoint4: bulletPoint4,
                    bulletPoint5: bulletPoint5,
                    seeAllTermsLabel: seeAllTermsButtonLabel,
                    seeOtherTermsLabel: seeOtherTermsButtonLabel,
                    termsCTALabel: termsCTALabel))
        // View See All Terms
//            .verifyWebviewFor(.seeAllTerms)
//            .verifyWebViewURL("")
//            .dismissWebView()
        
        // View See Other Terms
//            .verifyWebviewFor(.seeOtherTerms)
//            .verifyWebViewURL("")
//            .dismissWebView()
            
        // Tap CTA navigating back to landing page
            .tapCTA()
        
        // View Cancel Or Delete Account
            .viewCancelOrDelete()
            .verifyCancelOrDeleteLabels(
                CancelOrDeleteModel(
                    navigationHeaderTitle: cancelOrDeleteAccount,
                    cancelAccountText: cancelAccountText,
                    deleteAccountText: deleteAccountText,
                    additionalSupportTitle: additionalSupportTitle,
                    customerSupportLabel: customerSupportLabel,
                    listTrailingIcon: phoneIcon))
        
        // View Cancel Account
//            .verifyWebviewFor(.cancelAccount)
//            .verifyWebViewURL("")
//            .dismissWebView()
        
        // View Delete Account
//            .verifyWebviewFor(.deleteAccount)
//            .verifyWebViewURL("")
//            .dismissWebView()
        
        // View Customer Support
//            .verifyWebviewFor(.customerSupport)
//            .verifyWebViewURL("")
//            .dismissWebView()
        
        // Navigate back to landing page
            .navigateBackToPrivacy()
        
        // View Personalized Recommendation
            .viewPersonalizedRec()            
            .verifyPersonalized(item: .navigationHeaderTitle, with: personalizedRecommendation)
            .verifyPersonalized(item: .personalizedTitle, with: personalizedRecommendation)
            .verifyPersonalized(item: .personalizedDescription, with: personalizedDescription)
            .toggleSwitch(true)
            .navigateBackToPrivacy()
        
    }
}
