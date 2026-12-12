//
//  ResetPasswordTests.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/14/25.
//

import UITestUtilities
import XCTest

final class ResetPasswordTests: TestCase {
    
    var resetPasswordPage: (any ResetPasswordPage)!
    
    override func setUp() async throws {
        try await super.setUpWithError()
        let homePage = HomePageObject(app: app)
        resetPasswordPage = homePage.goToSignInPage()
            .tapForgotPassword()
    }
    
    override func tearDown() async throws {
        try await super.tearDownWithError()
        
    }
    
    func testResetPassword() throws {
        let header = "重设密码"
        let memberPlaceholder = "手机号码、电子邮箱或会员编号"
        let memberText = "拥有多个账户？请使用您的会员编号重设密码。立即查找您的会员编号。"
        let firstNamePlaceholder = "名字"
        let lastNamePlaceholder = "姓氏"
        let countryPlaceholder = "国家／地区"
        let ctaText = "提交"
        let instructionsText = "密码重置说明将发送至您的电子邮箱。"
        let needMoreHelpText = "需要更多帮助？"
        let helpCenterHeadline = "客户支持"
        
        resetPasswordPage.assertIsShowing()
            .verifyResetPasswordText(from: .navigationHeaderTitle, with: header)
            .verifyResetPasswordText(from: .memberTextField, with: memberPlaceholder)
            .verifyResetPasswordText(from: .memberLabel, with: memberText)
            .verifyResetPasswordText(from: .lastNameTextField, with: lastNamePlaceholder)
            .verifyResetPasswordText(from: .firstNameTextField, with: firstNamePlaceholder)
            .verifyResetPasswordText(from: .countryTextField, with: countryPlaceholder)
            .verifyResetPasswordText(from: .submitButton, with: ctaText)
            .verifyResetPasswordText(from: .instructionsLabel, with: instructionsText)
            .verifyResetPasswordText(from: .needMoreHelpText, with: needMoreHelpText)
            .verifyResetPasswordText(from: .helpButton, with: helpCenterHeadline)
                
        // Verify Error Messages
            .resetPasswordFor(member: " ", firstName: " ", lastName: " ")
            .verifyResetPasswordText(from: .memberErrorMessage, with: "用户名无效")
            .verifyResetPasswordText(from: .lastNameErrorMessage, with: "请输入姓氏")
            .verifyResetPasswordText(from: .firstNameErrorMessage, with: "请输入名字")
        // Snackbar
            .resetPasswordFor(member: "1", firstName: "a", lastName: "b")
            .verifySnackBarMessage(matches: "哎呀！出现错误。")
            .dismissSnackbar()
        
    }
}
