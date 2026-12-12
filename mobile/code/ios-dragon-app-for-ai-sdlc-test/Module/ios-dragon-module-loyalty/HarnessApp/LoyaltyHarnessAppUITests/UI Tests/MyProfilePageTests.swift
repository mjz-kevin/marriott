//
//  MyProfilePageTests.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 5/23/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class MyProfilePageTests: TestCase {

    var myProfilePage: MyProfilePage!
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
            data: MockGuestProfileData.userProfile(
                rewardScenario: .ambassadorAccount()
            ),
            for: "iOSChinaGuestProfileQuery"
        )
        try mockHelper.registerMock(
            data: MockParntershipsAndRelationships.partnership(),
            for: "iOSChinaGetPartnershipsAndRelationshipsQuery"
        )
        try mockHelper.registerMock(
            data: MockGuestQRCode.eliteUser(),
            for: "iOSChinaGuestQRCodeQuery"
        )
        mockHelper.configureApp(app)

        try await super.setUpWithError()
        let configPage = ConfigPageObject(app: app)
        let startingPage =
            configPage
            .selectAccount() as? (any LoggedOutPage)
        myProfilePage = try startingPage?.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password
        )
        .viewAccountHeading()
        .tapProfileButton()

    }

    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }

    func testMyProfilePage() throws {

        // My Profile strings
        // Header
        let accountName = "CHRIS PAUL"
        let tier = "Elite Status"
        let memberDate = "会籍始于2025年"

        let customerNumber = "603696610"
        let achievementTitle = "终生会籍进展"
        let achievementSubtitle = "4 晚"

        // My Profile
        let myProfileSectionHeader = "个人资料"
        let personalInfo = "个人信息"
        let memberCard = "会员卡"
        let preferences = "偏好"
        let signOutConfirmationTitle = "确定？"

        // Settings
        let settingsSectionHeader = "设置"
        let paymentMethonds = "付款方式"
        let security = "安全"
        let memberSupport = "会员支持服务"
        let privacy = "隐私和账户管理"
        let signOut = "退出"
        let appVersion = "应用程序版本 10.59.1(2312)"
        let license = "沪ICP备14047926号-12A ⓘ"
        let affiliate = "Marriott.com.cn 上列出的酒店或是万豪国际集团或其附属公司授权许可经营的酒店。"

        // ICP Sheet
        let disclaimerTitle = "特别声明"
        let disclaimerBody =
            "上海姜根酒店管理有限公司系万豪国际集团(Marriott International, Inc.)在华成立的子公司，且为万豪中文App的ICP备案主体，但并不提供App中展示的任何针对消费者的服务。该等服务，视情况由万豪国际集团的酒店或万豪国际集团或其子公司提供，例如，万豪旅享家® 常客计划的有关服务是由万豪国际集团子公司Marriott Rewards LLC提供的。在万豪中文App上产生的交易的客服事宜由广州星木酒店咨询服务有限公司处理。"

        // Header
        myProfilePage.assertIsShowing()
            .verifyElement(.tierStatusIcon, with: tier)
            .verifyElement(.guestName, with: accountName)
            .verifyElement(.memberSinceDate, with: memberDate)
            .verifyElement(.customerId, with: customerNumber)
            .verifyElement(.achievementTitle, with: achievementTitle)
            .verifyElement(.achievementSubtitle, with: achievementSubtitle)

            // My Profile
            .verifyElement(
                .myProfileSectionHeader,
                with: myProfileSectionHeader
            )
            .verifyElement(.personalInformationLabel, with: personalInfo)
            .verifyElement(.memberCardLabel, with: memberCard)
            .verifyElement(.preferencesLabel, with: preferences)

            // Settings
            .verifyElement(.settingsSectionHeader, with: settingsSectionHeader)
            .verifyElement(.paymentMethodsLabel, with: paymentMethonds)
            .verifyElement(.securityLabel, with: security)
            .verifyElement(.memberSupportLabel, with: memberSupport)
            .verifyElement(.privacyLabel, with: privacy)
            .verifyElement(.signOutLabel, with: signOut)
            .verifyElement(.appVersionLabel, with: appVersion)
            .verifyElement(.licenseLabel, with: license)
            .verifyElement(.affiliateText, with: affiliate)

        myProfilePage.verifyICPInfo()
            .verifyElement(.disclaimerTitle, with: disclaimerTitle)
            .verifyElement(.disclaimerBody, with: disclaimerBody)
            .verifyElement(.disclaimerFAQ, with: "常见问题解答")
            .verifyElement(.disclaimerICPLink, with: "查看ICP备案号")
            .dismissICPSheet()
            .assertFalse(myProfilePage.isICPInfoShowing())
            .verifySignOutAlert(title: signOutConfirmationTitle)
            .signOut()
            .assertIsShowing()
    }
}
