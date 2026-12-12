//
//  AccountPageTests.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/24/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class AccountHomePageTests: TestCase {

    var loggedOutPage: (any LoggedOutPage)!
    lazy var mockHelper = MockGraphQLHelper.create(
        withBundle: Bundle(for: type(of: self))
    )

    override func setUp() async throws {
        try mockHelper.setupServer()
        try mockHelper.registerMock(
            data: MockSignInUserData.user(),
            for: "iOSChinaSignInUserQuery"
        )
        try mockHelper
            .registerMock(
                data: MockGuestProfileData.ambassadorUser(),
                for: "iOSChinaGuestProfileQuery"
            )
        mockHelper.configureApp(app)

        try await super.setUpWithError()

        let configPage = ConfigPageObject(app: app)
        loggedOutPage =
            configPage
            .selectAccount() as? any LoggedOutPage
    }

    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }

    func testAccountHomePage() throws {
        // Logged out strings
        let headline = "即时满足"
        let subHeadline = "会员可以保存个人偏好，预订速度更快，并享优惠房价。"
        let signInText = "登录"
        let createAccountText = "加入万豪旅享家"

        // Account Heading strings
        let accountName = "Tatyana Hermann"
        let profileButtonLabel = "Account"
        let loyaltyCardButtonLabel = "Wallet QR Code"
        let memberSinceText = "会籍始于2025年"

        // Account Summary strings
        let badgeImage = "Star"
        let statusImage = "Elite Status"
        let currentLevelLabel = "会员等级"
        let currentTier = "尊贵大使会员"
        let priviledgeText = "19项专项礼遇"
        let showMemberMessageButton = "圆形"
        let milestoneCounterValue = "04"
        let milestoneCompleted = "已选择"
        let milestone10Value = "10"
        let milestone25Value = "25"
        let milestone50Value = "50"
        let milestone75Value = "75"
        let milestone100Value = "100"

        let nightsButtonText = "本年度住宿房晚"
        let annualTooltipText = "年度合格消费 ⓘ"
        let annualQualifiedTitle = "年度合格消费"
        let annualQualifiedBody =
            "万豪旅享家会员每年完成 100+ 个合格房晚，且年度合格消费满 23,000 美元，即可赚取万豪旅享家尊贵大使会籍。年度合格消费包括日历年度内在参与酒店已完成住宿以及丽思卡尔顿 Yacht Collection 已完成航行的合格费用。年度合格消费不包括为合格期间之后年度的住宿所预付的合格费用，比如预付费住宿。请访问万豪旅享家计划规则了解详情。"
        let annualValue = "US$2,579"

        // Quick Action strings
        let accountActivity = "账户活动"
        let accountActivityIcon = "Points Wallet"
        let rewards = "我的礼赏"
        let rewardsIcon = "Promotion Achieved"
        let trips = "我的行程"
        let tripsIcon = "Trips"
        let wishlist = "我的收藏"
        let wishlistIcon = "Heart Outline"
        let customerSupport = "客户支持"
        let customerSupportIcon = "Customer Support"

        // Points Summary strings
        let totalPointsLabel = "积分余额"
        let totalPointsValue = "288,695"
        let validDateText = "有效期至2027年5月12日 "
        let earnPoints = "赚取积分"
        let earnPointsIcon = "More Points On Stays"
        let redeemPoints = "兑换积分"
        let redeemPointsIcon = "Gift"
        let buyPoints = "购赠积分"
        let buyPointsIcon = "Buy Points"
        let transferPoints = "转接积分"
        let transferPointsIcon = "Sort"
        let maintainYourPointsTitle = "保持积分有效"
        let placeHolderDate = "Apr 27, 2024"  // TODO: Shoul be pulling real data
        let placeHolderDate2 = "Apr 27, 2026"
        let maintainYourPointsSubtitle = "您最近一次合资格活动*日期为 \(placeHolderDate)。"
        let maintainYourPointsBody =
            "于\(placeHolderDate2)之前住宿或使用部分积分，您的账户将保持活跃状态且积分也不会过期。"
        let maintainYourPointsBody2 =
            "*合格活动指会员通过常客计划赚取积分或里程、积分与里程互换、兑换积分或购买积分等保持会员账号活跃以及保留所累积的积分的行为。 "
        let loyaltyTermsButton = "常客计划细则及条款"
        let missingRequestButton = "住宿补登申请表"

        // Ambassador Summary strings
        let ambassadorServiceLabel = "大使服务"
        let personalAmbassadorLabel = "私人大使"
        let unavailablePersonalContact = "非常抱歉，当前无法提供具体的联系方式。请稍后再次查看。"
        let ambassadorTitle = "Anytime 大使服务团队"
        let ambassadorSubtitle = "全天 24 小时提供"
        let callAnytimeAmbassadorText = "拨打免费电话"
        let emailAnytimeAmbassadorText = "通过电子邮件联系我们"

        // Promotions strings
        let promotionsLabel = "推广和优惠"
        let viewMoreText = "查看更多"
        let bonvoyCreditCardHeadline = "万豪旅享家信用卡"
        let bonvoyCreditCardCaption =
            "三种卡别，畅享精彩旅行 条款适用。"

        // Logged out tests
        loggedOutPage = try loggedOutPage.assertIsShowing()
            .verifyLoggedOutText(for: .loggedOutHeadline, with: headline)
            .verifyLoggedOutText(for: .loggedOutSubHeadline, with: subHeadline)
            .verifyLoggedOutText(for: .signInButton, with: signInText)
            .verifyLoggedOutText(
                for: .createAccountButton,
                with: createAccountText
            )

        // Account Heading tests
        let accountPage = try loggedOutPage.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password
        )
        accountPage.viewAccountHeading()
            .assertIsShowing()
            .verifyHeadingText(for: .accountName, with: accountName)
            .verifyHeadingText(for: .profileButton, with: profileButtonLabel)
            .verifyHeadingText(
                for: .loyaltyCardButton,
                with: loyaltyCardButtonLabel
            )
            .verifyHeadingText(for: .memberSinceDate, with: memberSinceText)

        // Account Summary tests
        try accountPage.viewAccountSummary()
            .assertIsShowing()
            .verifySummaryText(for: .tierBadgeImage, with: badgeImage)
            .verifySummaryText(for: .tierBadge, with: statusImage)
            .verifySummaryText(for: .currentLevelLabel, with: currentLevelLabel)
            .verifySummaryText(for: .tierLevel, with: currentTier)
            .verifySummaryText(for: .priviledgeMessage, with: priviledgeText)
            .verifySummaryText(
                for: .showMemberMessageButton,
                with: showMemberMessageButton
            )
            .verifySummaryText(
                for: .milestoneCounter,
                with: milestoneCounterValue
            )
            .verifySummaryText(
                for: .milestoneCompleted,
                with: milestoneCompleted
            )
            .verifySummaryText(for: .milestone10Value, with: milestone10Value)
            .verifySummaryText(for: .milestone25Value, with: milestone25Value)
            .verifySummaryText(for: .milestone50Value, with: milestone50Value)
            .verifySummaryText(for: .milestone75Value, with: milestone75Value)
            .verifySummaryText(for: .milestone100Value, with: milestone100Value)
            .verifySummaryText(
                for: .nightsThisYearButton,
                with: nightsButtonText
            )
            .verifySummaryText(
                for: .annualTooltipButton,
                with: annualTooltipText
            )
            .verifySummaryText(for: .annualValue, with: annualValue)

            // Verify Annual Qualifying Spend sheet
            .verifyAnnualQualifiedSpendSheet()
            .verifySummaryText(
                for: .annualQualifiedTitle,
                with: annualQualifiedTitle
            )
            .verifySummaryText(
                for: .annualQualifiedBody,
                with: annualQualifiedBody
            )
            .dismissAnnualQuallifiedSheet()

        accountPage.viewQuickActionBar()
            .verifyQuickAction(
                button: .accountActivityButton,
                icon: accountActivityIcon,
                with: accountActivity
            )
            .verifyQuickAction(
                button: .rewardsButton,
                icon: rewardsIcon,
                with: rewards
            )
            .verifyQuickAction(
                button: .tripsButton,
                icon: tripsIcon,
                with: trips
            )
            .verifyQuickAction(
                button: .wishlistButton,
                icon: wishlistIcon,
                with: wishlist
            )
            .verifyQuickAction(
                button: .customerSupportButton,
                icon: customerSupportIcon,
                with: customerSupport
            )
            .verifyRewardsValue("即将过期")  // TODO: Need to update mocks to test out the "NEW" label/

        try accountPage.viewPointsSummary()
            .assertIsShowing()
            .verifySummaryText(for: .totalPointsLabel, with: totalPointsLabel)
            .verifySummaryText(for: .totalPoints, with: totalPointsValue)
            .verifySummaryText(for: .earnPointsButton, with: earnPoints)
            .verifySummaryImage(for: .earnPointsButton, with: earnPointsIcon)
            .verifySummaryText(for: .redeemPointsButton, with: redeemPoints)
            .verifySummaryImage(
                for: .redeemPointsButton,
                with: redeemPointsIcon
            )
            .verifySummaryText(for: .buyGiftPointsButton, with: buyPoints)
            .verifySummaryImage(for: .buyGiftPointsButton, with: buyPointsIcon)
            .verifySummaryText(for: .transferPointsButton, with: transferPoints)
            .verifySummaryImage(
                for: .transferPointsButton,
                with: transferPointsIcon
            )

            // Verify Points Expiration sheet
            .verifySummaryText(for: .validityDate, with: validDateText)
            .verifyExpirationSheet()
            .verifySummaryText(
                for: .maintainYourPointsTitle,
                with: maintainYourPointsTitle
            )
            .verifySummaryText(
                for: .maintainYourPointsSubtitle,
                with: maintainYourPointsSubtitle
            )
            .verifySummaryText(
                for: .maintainYourPointsBody,
                with: maintainYourPointsBody
            )
            .verifySummaryText(
                for: .maintainYourPointsBody2,
                with: maintainYourPointsBody2
            )
            .verifySummaryText(
                for: .loyaltyTermsButton,
                with: loyaltyTermsButton
            )
            .verifySummaryText(
                for: .missingRequestButton,
                with: missingRequestButton
            )

            // Verify Webviews
            //            .verifyWebviewFor(.loyaltyTermsButton)
            //            .dismissWebView()
            //            .verifyWebviewFor(.missingRequestButton)
            //            .dismissWebView()
            .dismissExpirationSheet()

        let ambassadorSummary = accountPage.viewAmbassadorSummary()
            .verifySection(title: ambassadorServiceLabel)
            .verifyAmbassadorText(
                for: .personalAmbassadorLabel,
                with: personalAmbassadorLabel
            )
            .verifyAmbassadorText(
                for: .personalAmbassadorUnavailable,
                with: unavailablePersonalContact
            )
            .verifyAmbassadorText(for: .ambassadorTitle, with: ambassadorTitle)
            .verifyAmbassadorText(
                for: .ambassadorSubtitle1,
                with: ambassadorSubtitle
            )
            .verifyAmbassadorText(
                for: .callAmbassador,
                with: callAnytimeAmbassadorText
            )
            .verifyAmbassadorText(
                for: .emailAmbassador,
                with: emailAnytimeAmbassadorText
            )

            // Collapse then expand Contact Info
            .toggleAnytimeContact()
        try ambassadorSummary.assertFalse(
            ambassadorSummary.isAnytimeContactExposed()
        )
        .toggleAnytimeContact()
        try ambassadorSummary.assertTrue(
            ambassadorSummary.isAnytimeContactExposed()
        )

        // Tap Call Ambassador
        .callAnytimeAmbassador()
        try ambassadorSummary.assertTrue(ambassadorSummary.canCallAmbassadors())

        // Tap Call Ambassador // TODO: Non responsive on simulator
            .emailAnytimeAmbassador()

        accountPage.viewPromotionsSummary()
            .assertIsShowing()
            .verifyPromoText(for: .promotionsLabel, with: promotionsLabel)
            .verifyPromoText(for: .viewMoreButton, with: viewMoreText)
            .verifyPromoText(
                for: .bonvoyCreditCardHeadline,
                with: bonvoyCreditCardHeadline
            )
            .verifyPromoText(
                for: .bonvoyCreditCardCaption,
                with: bonvoyCreditCardCaption
            )

    }

    func testNotAmbassador() throws {
        try mockHelper.registerMock(
            data: MockSignInUserData.user(),
            for: "iOSChinaSignInUserQuery"
        )
        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(),
            for: "iOSChinaGuestProfileQuery"
        )

        let accountPage = try loggedOutPage.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password
        )

        // Verify Amabassador itmes are not displayed on Account home page
        accountPage.viewAccountSummary()
            .assertIsShowing()
        let ambassadorSummary = accountPage.viewAmbassadorSummary()
        ambassadorSummary.assertFalse(try ambassadorSummary.isShowing())

        // Verify Amabassador itmes are not displayed on Member support
        let memberSupport = accountPage.viewAccountHeading()
            .tapProfileButton()
            .viewMemberSupport()
        memberSupport.assertFalse(try ambassadorSummary.isShowing())
    }
}
