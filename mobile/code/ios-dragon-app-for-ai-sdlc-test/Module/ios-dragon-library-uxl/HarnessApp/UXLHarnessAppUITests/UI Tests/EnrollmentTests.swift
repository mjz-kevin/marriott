//
//  EnrollmentTests.swift
//  UXLHarnessAppUITests
//
//  Created by Ryan Tan on 3/15/25.
//

import UITestUtilities
import XCTest

final class EnrollmentTests: TestCase {

    var enrollmentPage: (any EnrollmentPage)!

    override func setUp() async throws {
        try await super.setUpWithError()
        let homePage = HomePageObject(app: app)
        enrollmentPage = homePage.goToSignInPage()
            .tapJoinMarriot()

    }

    override func tearDown() async throws {
        try await super.tearDownWithError()
    }

    func testEnrollmentPage() throws {
        let enrollmentHeaderText = "加入万豪旅享家"
        let signInHeaderCTAText = "登录"
        let enrollmentSubtitle = "所有字段必填，除非另有说明。"
        let firstNamePlaceholder = "名字"
        let lastNamePlaceholder = "姓氏"
        let countryInputPlaceholder = "国家／地区"
        let countryInputValue = "中国"
        let phoneNumberPlaceholder = "手机"
        let emailPlaceholder = "电子邮箱（可选）"
        let passwordPlaceholder = "密码"
        let confirmPasswordPlaceholder = "确认密码"
        let touchIdText = "打开生物识别"

        let consentHeader = "服务协议及隐私政策"
        let consentAgreeAllLabel = "我同意以下所有內容"
        let enrollmentCoreConsentsTitle = "同意以继续"
        let consentJoinLabel =
            "我确认我已满18周岁，我同意万豪集团的 《使用条款》 和 《常客计划细则及条款》，且我同意万豪集团根据 《中国大陆隐私声明》 处理我的个人信息（包括但不限于以下个人信息处理活动）。"
        let consentDataTransferLabel = "我同意万豪集团跨境传输我的个人信息。"
        let consentSensitiveUsageLabel = "我同意万豪集团处理我的敏感个人信息。"
        let consentPersonalizedInfoLabel = "我同意万豪集团向第三方提供我的个人信息。"
        let enrollmentOptionalConsentsTitle = "推荐选项"
        let consentReceiveLabel = "我同意接收万豪集团提供的账户更新、计划资讯和优惠信息。"
        let consentShareLabel = "我同意万豪集团出于营销目的向受权许可方（详见《中国大陆隐私声明》）提供我的个人信息。"

        let ctaText = "加入"

        enrollmentPage.assertIsShowing()
            .verifyEnrollmentText(
                for: .navigationHeaderTitle,
                with: enrollmentHeaderText
            )
            .verifyEnrollmentText(
                for: .enrollmentHeaderSignInCTA,
                with: signInHeaderCTAText
            )
            .verifyEnrollmentText(
                for: .enrollmentSubtitle,
                with: enrollmentSubtitle
            )
            .verifyEnrollmentText(for: .surnameField, with: lastNamePlaceholder)
            .verifyEnrollmentText(
                for: .givenNameField,
                with: firstNamePlaceholder
            )
            .verifyEnrollmentText(
                for: .countryInputPlaceholder,
                with: countryInputPlaceholder
            )
            .verifyEnrollmentText(
                for: .countryInputValue,
                with: countryInputValue
            )
            .verifyEnrollmentText(
                for: .phoneNumberPlaceholder,
                with: phoneNumberPlaceholder
            )
            .verifyEnrollmentText(for: .emailField, with: emailPlaceholder)
            .verifyEnrollmentText(
                for: .passwordField,
                with: passwordPlaceholder
            )
            .verifyEnrollmentText(
                for: .confirmPassword,
                with: confirmPasswordPlaceholder
            )

            // Password rules check
            .assertTrue(try enrollmentPage.areRulesShowing())
            .verifyRulesText(for: .passwordRuleText, with: "密码应包括：")
            .verifyRulesText(for: .characterRuleText, with: "密码应为 8 至 20 个字符")
            .verifyRulesText(
                for: .symbolsRuleText,
                with: "密码中应包含数字或可接受的字符，如 $ ! # & @ ? % = _ -"
            )
            .verifyRulesText(for: .lowercaseRuleText, with: "密码中应包含小写字母")
            .verifyRulesText(for: .uppercaseRuleText, with: "密码中应包含大写字母")
            .assertTrue(!app.dismissKeyboard())

            // Touch Id
            .verifyEnrollmentText(for: .touchIdToggleLabel, with: touchIdText)

            // Consent section
            .verifyEnrollmentText(
                for: .consentSection1Header,
                with: consentHeader
            )
            .verifyEnrollmentText(
                for: .consentAgreeAllLabel,
                with: consentAgreeAllLabel
            )
            .verifyEnrollmentText(
                for: .enrollmentCoreConsentsTitle,
                with: enrollmentCoreConsentsTitle
            )
            .verifyEnrollmentText(
                for: .consentJoinLabel,
                with: consentJoinLabel
            )
            .verifyEnrollmentText(
                for: .consentDataTransferLabel,
                with: consentDataTransferLabel
            )
            .verifyEnrollmentText(
                for: .consentSensitiveUsageLabel,
                with: consentSensitiveUsageLabel
            )
            .verifyEnrollmentText(
                for: .consentPersonalizedInfoLabel,
                with: consentPersonalizedInfoLabel
            )
            .verifyEnrollmentText(
                for: .enrollmentOptionalConsentsTitle,
                with: enrollmentOptionalConsentsTitle
            )
            .verifyEnrollmentText(
                for: .consentReceiveLabel,
                with: consentReceiveLabel
            )
            .verifyEnrollmentText(
                for: .consentShareLabel,
                with: consentShareLabel
            )

            // CTA
            .verifyEnrollmentText(for: .joinButton, with: ctaText)

            // Interact with toggle
            .assertFalse(enrollmentPage.isToggleEnabled())
            .setTouchId(to: true)
            .assertTrue(enrollmentPage.isToggleEnabled())
    }
}
