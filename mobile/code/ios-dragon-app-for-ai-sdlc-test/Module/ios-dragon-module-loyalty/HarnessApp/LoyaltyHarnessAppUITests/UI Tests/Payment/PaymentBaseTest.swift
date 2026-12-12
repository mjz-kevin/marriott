//
//  PaymentBaseTest.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/6/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

class PaymentBaseTest: TestCase {
    var paymentMethodPage: PaymentMethodPage!
    lazy var mockHelper = MockGraphQLHelper.create(
        withBundle: Bundle(for: type(of: self))
    )

    override func setUp() async throws {
        try mockHelper.setupServer()
        try mockHelper.registerMock(
            data: MockSignInUserData.user(),
            for: "iOSChinaSignInUserQuery"
        )
        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(),
            for: "iOSChinaGuestProfileQuery"
        )

        mockHelper.configureApp(app)
        try await super.setUpWithError()
    }

    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }

    // Payment Method page
    let paymentMethodPageTitle = "付款方式"
    let addButtonLabel = "添加银行卡"

    // Credit Card list - Visa
    let visaImage = "card_visa"
    let lastFour = "1111"
    let expirationDate = "28年1月"

    // Purposes
    let businessPurpose = "商务"
    let personalPurpose = "个人"
    let otherPurpose = "其它"

    // Edit Card page
    let editCardPageTitle = "编辑银行卡"
    let editCardPageSubtitle = "所有字段必填，除非另有说明。"

    let creditCardPlaceholder = "信用卡号码"
    let creditCardValue = "•••• •••• •••• 1111"

    let cardTypePickerLabel = "银行卡类型"
    let visa = "Visa"

    let cardExpirationPlaceholder = "（月／年）"
    let cardExpiration = "01/11"
    let cardExpirationLabel = "有效日期"

    let purposePickerLabel = "用途"

    let cardNicknamePlaceholder = "信用卡别称（可选）"

    let removeCardButtonLabel = "删除此信用卡？"
    let editCardNoteTitle = "请注意"
    let addEditSummaryText =
        "您可以选择保存您的支付卡信息以加快未来的预订。请注意，保存该信息是可选的。通过选择保存您的支付卡信息，您理解并同意万豪集团将根据我们的隐私声明收集、处理和保护您的信息。我们的信息保护措施包括只显示您的支付卡号的最后4位数字、卡类型和到期日。请参考我们的隐私声明以了解更多信息。"
    let doneButtonLabel = "完成"

    // Error Messages
    let cardInputError = "请输入正确的信用卡号"
    let cardExpirationInputError = "请输入正确的信用卡号"
    let cardTypeError = "请选择银行卡"

    // Edit Update Strings
    let newVisaCardNumber = "4051 0693 0220 0121"
    let newVisaCardValue = "•••• •••• •••• 0121"
    let newVisaExpiration = "02/29"
    let newVisaNickname = "Making Edits"

    // New MasterCard info
    let masterCard = "万事达卡"
    let newMasterCardValue = "•••• •••• •••• 0049"
    let newMasterCardNumber = "5204 2452 5046 0049"
    let masterCardImage = "card_mastercard"
    let newMasterCardExpiration = "02/28"
    let newMasterCardNickname = "My New MasterCard"

    // New Discover info
    let discoverCard = "Discover"
    let newDiscoverCardValue = "•••• •••• •••• 2780"
    let newDiscoverCardNumber = "6011 0009 9446 2780"
    let discoverImage = "card_discover"
    let newDiscoverExpiration = "02/30"
    let newDiscoverNickname = "My New Discover"

    // New Amex info
    let amexCard = "美国运通"
    let newAmexCardValue = "•••• •••••• •2000"
    let newAmexCardNumber = "37273 57230 32000"
    let amexImage = "card_american_express"
    let newAmexExpiration = "01/30"
    let newAmexNickname = "My New Amex"

}
