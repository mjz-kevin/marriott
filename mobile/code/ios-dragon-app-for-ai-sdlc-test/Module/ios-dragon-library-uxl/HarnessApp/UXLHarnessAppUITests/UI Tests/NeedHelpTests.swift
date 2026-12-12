//
//  NeedHelpTests.swift
//  UXLHarnessAppUITests
//
//  Created by Ryan Tan on 3/14/25.
//

import UITestUtilities
import XCTest

final class NeedHelpTests: TestCase {

    var needHelpPage: (any NeedHelpPage)!
    
    override func setUp() async throws {
        try await super.setUpWithError()
        let homePage = HomePageObject(app: app)
        needHelpPage = homePage.goToSignInPage()
            .tapNeedHelpSigningIn()
    }

    override func tearDown() async throws {
        try await super.tearDownWithError()
    }

    func testNeedHelpSigningIn() throws {
        let needHelpHeaderText = "需要帮助登录？"
        let forgotPasswordHeadlineText = "忘记密码？"
        let forgotPasswordSecondaryText = "通过您的手机号码或电子邮件地址重置个人密码"
        let forgotMemberHeadlineText = "忘记会员编号？"
        let forgotMemberSecondaryText = "通过您的电子邮件地址恢复个人会员编号。"
        let forgotEmailHeadlineText = "忘记电邮地址？"
        let forgotEmailSecondaryText = "致电400 688 9889联系我们。"
        let helpText = "需要更多帮助？"
        let helpHeadline = "客户支持"

        needHelpPage.assertIsShowing()
            .verifyHelpText(for: .navigationHeaderTitle, with: needHelpHeaderText)
            .verifyHelpText(for: .navigationHeaderTitle, with: needHelpHeaderText)
        
        // Reset Password
            .verifyHelpText(for: .forgotPwHeaderText, with: forgotPasswordHeadlineText)
            .verifyHelpText(for: .forgotPwSecondaryText, with: forgotPasswordSecondaryText)
        let resetPasswordPage = needHelpPage.tapForgotPassword()
            .assertIsShowing()
        needHelpPage = try resetPasswordPage.navigateBack() as? (any NeedHelpPage)

        // Forgot Member Number
            .verifyHelpText(for: .forgotMemberHeaderText, with: forgotMemberHeadlineText)
            .verifyHelpText(for: .forgotMemberSecondaryText, with: forgotMemberSecondaryText)
            .tapForgotMember()
            .assertIsShowing()
            .goBackToNeedHelp()

        // Forgot Email Number
            .verifyHelpText(for: .forgotEmailHeaderText, with: forgotEmailHeadlineText)
            .verifyHelpText(for: .forgotEmailSecondaryText, with: forgotEmailSecondaryText)

        // Help Center
            .verifyHelpText(for: .needMoreHelpText, with: helpText)
            .verifyHelpText(for: .helpHeadline, with: helpHeadline)
            .verifyHelpText(for: .helpIcon, with: "Phone")
        
    }
}
