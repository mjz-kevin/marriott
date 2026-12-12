//
//  ActivateAccountTests.swift
//  UXLHarnessAppUITests
//
//  Created by Ryan Tan on 3/14/25.
//

import UITestUtilities
import XCTest

final class ActivateAccountTests: TestCase {

    var activateAccountPage: (any ActivateMyAccountPage)!

    override func setUp() async throws {
        try await super.setUpWithError()
        let homePage = HomePageObject(app: app)
        activateAccountPage = homePage.goToSignInPage()
            .tapActivateAccount()
    }

    override func tearDown() async throws {
        try await super.setUpWithError()
    }

    func testActivateAccount() throws {
        let activateAccountHeader = "激活个人账户"
        let activeAccountsStepsLabel = "第1步，共2步"
        let memberPlaceholder = "会员编号"
        let memberLabel = "忘记会员编号？ 通过电子邮件查询您的会员编号。"
        let firstNamePlaceholder = "名字"
        let lastNamePlaceholder = "姓氏"
        let countryInputPlaceholder = "国家／地区"
        let countryInputValue = "中国"
        let ctaText = "继续"
        let helpText = "需要更多帮助？"
        let helpCenterHeadline = "客户支持"
        let privacyHeadline = "隐私中心"

        activateAccountPage.assertIsShowing()
            .verifyAccountText(
                for: .navigationHeaderTitle,
                with: activateAccountHeader
            )
            .verifyAccountText(
                for: .activeAccountsStepsLabel,
                with: activeAccountsStepsLabel
            )
            .verifyAccountText(for: .memberNumberField, with: memberPlaceholder)
            .verifyAccountText(for: .memberLabel, with: memberLabel)
            .verifyAccountText(for: .lastNameField, with: lastNamePlaceholder)
            .verifyAccountText(for: .firstNameField, with: firstNamePlaceholder)
            .verifyAccountText(
                for: .countryInputPlaceholder,
                with: countryInputPlaceholder
            )
            .verifyAccountText(for: .countryInputValue, with: countryInputValue)
            .verifyAccountText(for: .continueButton, with: ctaText)
            .verifyAccountText(for: .needMoreHelpText, with: helpText)
            .verifyAccountText(for: .helpHeadline, with: helpCenterHeadline)
            .verifyAccountText(for: .privacyHeadline, with: privacyHeadline)
    }
}
