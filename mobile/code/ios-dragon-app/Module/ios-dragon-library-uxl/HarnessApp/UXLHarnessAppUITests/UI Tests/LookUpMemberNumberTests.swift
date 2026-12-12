//
//  LookUpMemberNumberTests.swift
//  UXLHarnessAppUITests
//
//  Created by Ryan Tan on 3/14/25.
//

import UITestUtilities
import XCTest

final class LookUpMemberNumberTests: TestCase {

    var signInPage: (any SignInPage)!

    override func setUp() async throws {
        try await super.setUpWithError()
        let homePage = HomePageObject(app: app)
        signInPage = homePage.goToSignInPage()
    }

    override func tearDown() async throws {
        try await super.tearDownWithError()
    }

    func testLookUpMemberTests() throws {
        let header = "查找会员编号"
        let emailPlaceholder = "电子邮箱"
        let firstNamePlaceholder = "名字"
        let lastNamePlaceholder = "姓氏"
        let memberText = "与此账号关联的万豪旅享家会员编号将通过电子邮件发送给您。"
        let ctaText = "提交"
        let helpText = "需要更多帮助？"
        let helpCenterHeadline = "客户支持"
        let helpIcon = "Phone"
        let privacyText = "隐私中心"

        let lookUpMemberNumberPage =
            signInPage
            .tapForgotPassword()
            .lookUpMemberNumber()

        lookUpMemberNumberPage.assertIsShowing()
            .verifyLookupText(for: .navigationHeaderTitle, with: header)
            .verifyLookupText(for: .emailTextfield, with: emailPlaceholder)
            .verifyLookupText(for: .lastNameField, with: lastNamePlaceholder)
            .verifyLookupText(for: .firstNameField, with: firstNamePlaceholder)
            .verifyLookupText(for: .lookUpMemberText, with: memberText)
            .verifyLookupText(for: .submitButton, with: ctaText)
            .verifyLookupText(for: .needMoreHelpText, with: helpText)
            .verifyLookupText(for: .helpButton, with: helpCenterHeadline)
            .verifyLookupText(for: .helpIcon, with: helpIcon)
            .verifyLookupText(for: .privacyStatementButton, with: privacyText)

    }

    func testNavigateFromNeedHelp() throws {
        signInPage
            .tapNeedHelpSigningIn()
            .tapForgotPassword()
            .lookUpMemberNumber()
            .assertIsShowing()
    }

}
