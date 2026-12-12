//
//  SignInTests.swift
//  UXLHarnessAppUITests
//
//  Created by Ryan Tan on 3/10/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class SignInTests: TestCase {
    var signInPage: (any SignInPage)!

    override func setUp() async throws {
        
        try await super.setUpWithError()
        let homePage = HomePageObject(app: app)
        signInPage = homePage.goToSignInPage()
    }

    override func tearDown() async throws {
        try await super.tearDownWithError()
    }

    func testSignIn() throws {

        let signInHeaderText = "登录"
        let memberPlaceholder = "手机号码、电子邮箱或会员编号"
        let passwordPlaceholder = "密码"
        let forgetPasswordLabel = "忘记密码？"
        let needHelpHeader = "需要帮助登录？"
        let joinMarriottHeader = "加入万豪旅享家"
        let dataPrivacyHeader = "隐私中心"

        // Verify element texts
        signInPage.assertIsShowing()
            .verifySignInText(
                for: .navigationHeaderTitle,
                with: signInHeaderText
            )
            .verifySignInText(for: .userNameTextField, with: memberPlaceholder)
            .verifySignInText(
                for: .pwTextField,
                with: passwordPlaceholder
            )
            .verifySignInText(
                for: .forgotPwButton,
                with: forgetPasswordLabel
            )
            .verifySignInText(for: .signInButton, with: signInHeaderText)
            .verifySignInText(for: .needHelpButton, with: needHelpHeader)
            .verifySignInText(
                for: .joinMarriottHeaderCTA,
                with: joinMarriottHeader
            )
            .verifySignInText(
                for: .privacyStatementButton,
                with: dataPrivacyHeader
            )

        // Verify Error Messages
        signInPage.login(
            with: " ",
            password: " "
        )
        signInPage.verifySignInText(for: .userNameErrorMessage, with: "用户名无效")
            .verifySignInText(for: .pwErrorMessage, with: "密码无效")

        signInPage.login(
            with: "1",
            password: "2"
        )
        .assertTrue(try signInPage.isErrorSnackBarShowing())
        signInPage.verifySnackBarMessage(matches: "哎呀！出现错误。")
            .dismissSnackbar()
    }
}
