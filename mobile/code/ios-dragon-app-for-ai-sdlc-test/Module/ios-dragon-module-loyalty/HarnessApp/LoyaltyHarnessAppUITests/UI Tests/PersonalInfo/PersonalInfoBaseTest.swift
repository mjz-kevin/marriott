//
//  PersonalInfoBaseTest.swift
//  Loyalty
//
//  Created by Ryan Tan on 8/12/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

class PersonalInfoBaseTest: TestCase {
    var personalInfoPage: (any PersonalInfoPage)!
    lazy var mockHelper = MockGraphQLHelper.create(withBundle: Bundle(for: type(of: self)))
    
    override func setUp() async throws {
        
        try mockHelper.setupServer()
        try mockHelper.registerMock(data: MockSignInUserData.user(), for: "iOSChinaSignInUserQuery")
        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(),
            for: "iOSChinaGuestProfileQuery")
        try mockHelper.registerMock(data: MockWishlistData.emptyWishlist(), for: "iOSChinaGuestWishlistsQuery")
        
        mockHelper.configureApp(app)
        
        try await super.setUpWithError()
        let configPage = ConfigPageObject(app: app)
        let startingPage = configPage
            .selectAccount() as? (any LoggedOutPage)
//            .selectAccount(loggedOut: false) as? (any AccountPage)
        personalInfoPage = try startingPage?.signIn(with: TestUsers.silverElite.memberNumber, password: TestUsers.silverElite.password)
            .viewAccountHeading()
//        personalInfoPage = startingPage?.viewAccountHeading()
            .tapProfileButton()
            .viewPersonalInfo()
        
    }
    
    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }
    
    // Initial Values
    let pageTitle = "个人信息"
    let ctaLabel = "保存"
    
    let requiredFieldsText = "所有字段必填，除非另有说明。"
    let changeNameText = "如需更改姓氏或名字，请致电400 688 9889联系我们。"
    
    let personalInfoNameLabel = "姓名"
    let userName = "Chris Paul"
    
    let addressOnePlaceholder = "街道地址第 1 行（可选）"
    let addressOneValue = ""
    let addressTwoPlaceholder = "街道地址第 2 行（可选）"
    
    let cityPlaceholder = "城市"
    let cityValue = "LOS ANGELES"
    let cityErrorMessage = "请输入有效的城市名称"
    
    let countryPlaceholder = "国家／地区"
    let countryValue = "中国"
    
    let statePlaceholder = "州／省"
    let stateValue = "CA"
    
    let zipPlaceholder = "邮编"
    let zipValue = "90032"
    
    let emailPlaceholder = "电子邮箱"
    let reEnterEmailPlaceholder = "再次输入电子邮箱"
    let emailValue = "CP3@MAILINATOR.COM"
    let reEnterEmailValue = "CP3@MAILINATOR.COM"
    let emailErrorMessage = "请输入有效的电子邮箱"
    let reEnterEmailErrorMessage = "电子邮件不匹配"
    
    let mobilePhonePlaceholder = "手机（可选)"
    let homePhonePlaceholder = "住宅电话"
    let businessPhonePlaceholder = "办公电话"
    let phoneCountryCode = "+86"
    
    let dateOfBirthPlaceholder = "出生日期"
    let dateOfBirthText = "日期格式为月/日。提交后，出生日期仅可通过致电客户支持的方式进行更改。"
    
    let weddingAnniversaryPlaceholder = "结婚纪念日 (可选)"
    let weddingAnniversary = "2008-08-31"
    let genderPlaceholder = "性别"
    
    let additionalSupportTitle = "额外支持"
    let helpText = "客户支持"
    let deleteText = "取消或删除账户"
    
    // Updated Values
    let birthday = "08-01"
    let updatedEmail = "BG32@Mailinator.com"
    let updatedAddressOne = "123 Test Ave."
    let updatedCity = "New York"
    let updatedState = "西藏自治区"
    let updatedZip = "10019"
    let mobileNumber = "3344 4555"
    let homeNumber = "445 5533 33"
    let businessNumber = "553 3344 44"
//    let gender = "不希望透露"
    let gender = "男性"
    
    
    // OTP String Values
    let tooltipTitle = "无法收到该码? "
    let contentLabel = "如果您无法使用账户关联的邮件或电话， 请联系万豪旅享家会员支持寻求帮助。"
    let contactUsButton = "联系我们"
    
    // OTP Screen
    let otpTitle = "请确认您的身份信息"
    let infoText = "我们将发送验证码来确保是您本人在操作。"
    let tooltipLabel = "无法收到该码? "
    let termsLabel = "使用条款"
    let dateRatesLabel = "可能产生信息和数据费用。"
    let sendCodeButtonLabel = "发送验证码"
}
