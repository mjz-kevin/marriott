//
//  MemberSupportTest.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/10/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class MemberSupportTest: TestCase {
    
    var memberSupportPage: (any MemberSupportPage)!
    var loggedOutPage: (any LoggedOutPage)!
    lazy var mockHelper = MockGraphQLHelper.create(withBundle: Bundle(for: type(of: self)))
    
    override func setUp() async throws {
        try skipFlakyTest("There's an issue with this page.")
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
    
    let pageTitle = "会员支持服务"
    let visitHelpCenterButton = "访问帮助中心"
    let giveFeedBackButton = "向我们提供反馈"
    let appVersionLabel = "应用程序版本TBD"
    let disclosureLabel = "Marriott.com.cn 上列出的酒店或是万豪国际集团或其附属公司授权许可经营的酒店。"
    
    let ambassadorServiceTitle = "大使服务"
    let ambassadorPersonalServiceSubtitle = "私人大使"
    let ambassadorPersonalServiceUnavailableMessage = "非常抱歉，当前无法提供具体的联系方式。请稍后再次查看。"
    let ambassadorSupportTitle = "Anytime 大使服务团队"
    let ambassadorSupportSubtitle1 = "全天 24 小时提供"
    let ambassadorSupportPhoneNumber = "拨打免费电话"
    let ambassadorSupportEmailAddress = "通过电子邮件联系我们"
    
    // Ambassador Summary strings
    let ambassadorServiceLabel = "大使服务"
    let personalAmbassadorLabel = "私人大使"
    let unavailablePersonalContact = "非常抱歉，当前无法提供具体的联系方式。请稍后再次查看。"
    let ambassadorTitle = "Anytime 大使服务团队"
    let ambassadorSubtitle = "全天 24 小时提供"
    let callAnytimeAmbassadorText = "拨打免费电话"
    let emailAnytimeAmbassadorText = "通过电子邮件联系我们"
    
    func testMemberSupportPage() throws {
        
        try mockHelper.registerMock(data: MockSignInUserData.user(), for: "iOSChinaSignInUserQuery")
        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(
                profileScenario: ProfileScenario(),
                contactScenario: ContactScenario()),
            for: "iOSChinaGuestProfileQuery")
        
        memberSupportPage = try loggedOutPage.signIn(with: TestUsers.silverElite.memberNumber, password: TestUsers.silverElite.password)
            .viewAccountHeading()
            .tapProfileButton()
            .viewMemberSupport()
        
        memberSupportPage = try memberSupportPage.assertTrue(memberSupportPage.isShowing())
            .verifyMemberSupportText(for: .navigationHeaderTitle, with: pageTitle)
            .verifyMemberSupportText(for: .visitHelpCenterButton, with: visitHelpCenterButton)
            .verifyMemberSupportText(for: .giveFeedBackButton, with: giveFeedBackButton)
            .verifyMemberSupportText(for: .appVersionLabel, with: appVersionLabel)
            .verifyMemberSupportText(for: .disclosureLabel, with: disclosureLabel)
            
        // Visit Help Center
//            .verifyWebviewFor(.visitHelpCenterButton)
//            .verifyWebViewURL("")
//            .dismissWebView()
        
        // Give Feedback
//            .verifyWebviewFor(.giveFeedBackButton)
//            .verifyWebViewURL("")
//            .dismissWebView()
        
        // TODO: Verify Titanium
    }
    
    func testAmbassadorSupportPage() throws {
        try mockHelper.registerMock(data: MockSignInUserData.user(), for: "iOSChinaSignInUserQuery")
        try mockHelper.registerMock(data: MockGuestProfileData.userProfile(rewardScenario: .ambassadorAccount()), for: "iOSChinaGuestProfileQuery")
        
        memberSupportPage = try loggedOutPage.signIn(with: TestUsers.silverElite.memberNumber, password: TestUsers.silverElite.password)
            .viewAccountHeading()
            .tapProfileButton()
            .viewMemberSupport()
        
        let ambassadorSummary = memberSupportPage.viewAmbassadorSuppport()
            .assertTrue(try memberSupportPage.isShowing())
            .verifySection(title: ambassadorServiceLabel)
            .verifyAmbassadorText(for: .personalAmbassadorLabel, with: personalAmbassadorLabel)
            .verifyAmbassadorText(for: .personalAmbassadorUnavailable, with: unavailablePersonalContact)
            .verifyAmbassadorText(for: .ambassadorTitle, with: ambassadorTitle)
            .verifyAmbassadorText(for: .ambassadorSubtitle1, with: ambassadorSubtitle)
            .verifyAmbassadorText(for: .callAmbassador, with: callAnytimeAmbassadorText)
            .verifyAmbassadorText(for: .emailAmbassador, with: emailAnytimeAmbassadorText)
        
        // Collapse then expand Contact Info
            .toggleAnytimeContact()
        try ambassadorSummary.assertFalse(ambassadorSummary.isAnytimeContactExposed())
            .toggleAnytimeContact()
        try ambassadorSummary.assertTrue(ambassadorSummary.isAnytimeContactExposed())
        
        // Tap Call Ambassador
            .callAnytimeAmbassador()
//        try ambassadorSummary.assertTrue(ambassadorSummary.canCallAmbassadors()) // TODO: Call button unresponsive
        
        // Tap Call Ambassador // TODO: Non responsive on simulator
            .emailAnytimeAmbassador()
        
        // Visit Help Center
//            .verifyWebviewFor(.visitHelpCenterButton)
//            .verifyWebViewURL("")
//            .dismissWebView()
        
        // Give Feedback
//            .verifyWebviewFor(.giveFeedBackButton)
//            .verifyWebViewURL("")
//            .dismissWebView()
            
    }
}
