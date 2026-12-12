//
//  PreferencesTests.swift
//  LoyaltyHarnessAppUITests
//
//  Created by Ryan Tan on 7/21/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

class PreferencesBaseTest: TestCase {

    var preferencesPage: PreferencesPage!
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
        try mockHelper.registerMock(
            data: MockInterestsData.lookUpsByType(),
            for: "iOSChinaLookupsByTypeQuery"
        )
        try mockHelper.registerMock(
            data: MockInterestsData.guestRoomPreferences(),
            for: "iOSChinaGuestRoomPreferencesQuery"
        )

        mockHelper.configureApp(app)

        try await super.setUpWithError()
        let configPage = ConfigPageObject(app: app)
        let startingPage =
            configPage
            .selectAccount() as? (any LoggedOutPage)
        preferencesPage = try startingPage?.signIn(
            with: TestUsers.silverElite.memberNumber,
            password: TestUsers.silverElite.password
        )
        .viewAccountHeading()
        .tapProfileButton()
        .viewPreferences()

    }

    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }

    // Preference Page strings
    let preferencesTitle = "偏好"

    let interestsAndPassionsImage = "Heart Outline"
    let interestsAndPassionsLabel = "兴趣爱好"
    let foodAndBeverageImage = "Dining"
    let foodAndBeverageLabel = "餐饮"
    let roomAndStayImage = "Room Ready"
    let roomAndStayLabel = "客房与住宿"
    let earningAndRewardsImage = "Buy Points"
    let earningAndRewardsLabel = "赚取与奖励"
    let communicationImage = "Chat"
    let communicationLabel = "通讯"
    let folioDeliveryImage = "Overview"
    let folioDeliveryLabel = "账单送达"

    let interestsTitle = "兴趣爱好"
    let interestsSubtitle = "请介绍一下您的兴趣爱好。"
    let foodAndBeverageTitle = "餐饮"
    let foodAndBeverageSubtitle = "请注明您的餐饮偏好。"
    let earningAndRewardsTitle = "赚取与奖励"
    let earningAndRewardsSubtitle = "请注明您的餐饮偏好。"
    let communcationTitle = "通讯偏好"
    let folioDeliveryTitle = "账单送达偏好"
    let folioDeliverySubtitle = "请告知我们您愿意通过何种方式接收万豪账单。"

    let roomPreferenceTitle = "管理客房偏好"
    let roomPreferenceSubtitle =
        "请在下面分享您的住宿偏好。仅在有空房时预订才能保证无障碍客房。请选择无障碍房型，点击“保存偏好”查看空房情况。我们将竭尽全力满足您的额外偏好，但入住时可能无法保证。"

    // Interests
    let spa = "水疗和健康"
    let golf = "高尔夫"
    let activities = "活动"
    let fitness = "健身"

    func interestSubtitle(for interest: String) -> String {
        "你对\(interest)有多大兴趣？"
    }

    let activitiesSubtitle = "选择您喜欢哪些活动。"
    let fitnessSubtitle = "选择您喜欢的健身活动。"

    // Activities Chips
    let beachWaterSports = "海滩/水上运动"
    let cooking = "烹饪"
    let kidsActivities = "儿童活动"
    let liveMusic = "现场音乐/音乐会"
    let localCulture = "当地文化/短途旅行"
    let mountainSports = "山地/冬季运动"
    let natureWildlife = "自然与野生动植物"
    let shopping = "购物"
    let sportsViewing = "观看体育赛事"
    let theatreArts = "剧院和精美艺术品"
    let wineBeerEnthusiast = "葡萄酒/啤酒爱好者"

    // Fitness Chips
    let cardio = "有氧运动"
    let cycling = "骑车"
    let hiking = "远足/散步"
    let running = "跑步"
    let strengthTraining = "力量训练"
    let swimming = "游泳"
    let tennis = "网球"
    let yoga = "瑜伽/普拉提"

    // Food And Beverage
    let food = "餐食"
    let dietary = "饮食"
    let beverage = "饮品"
    let alcoholicBeverage = "啤酒、葡萄酒和烈酒"

    let foodSubtitle = "选择您喜欢哪些餐食。"
    let dietarySubtitle = "选择您喜欢哪些饮食。"
    let beveragesSubtitle = "选择您喜欢哪些饮品。"
    let alcoholicBeveragesSubtitle = "选择您喜欢哪些啤酒、葡萄酒和烈酒。"
    
    let snackBarMessage = "个人资料已更新。\n您的更改已保存。"

    // Food Chips
    let chocolate = "巧克力"
    let fruit = "水果"
    let rice = "米饭"

    // Dietary Chips
    let noBeef = "不含牛肉"
    let noPork = "不含猪肉"
    let vegetarian = "普通素食"

    // Beverage Chips
    let coffee = "咖啡 - 常规"
    let tea = "茶"
    let water = "水 - 常规"

    // Alcoholic Beverage Chips
    let beer = "啤酒"
    let tequila = "龙舌兰酒"
    let whiskey = "威士忌"

    // Room Preferences
    let roomOptionsTitle = "房间选择"
    let otherPreferenceTitle = "其他偏好"
    let featherFreeSwitch = "无羽绒客房"
    let accessibilityText = "无障碍设施"
    let accessibilitySubtext = "无特别偏好"
    let roomLocationLabel = "客房位置"
    let roomLocationSubtext = "无特别偏好"
    let roomTypeLabel = "客房类型"
    let roomTypeSubtext = "无特别偏好"
    let extraTowelsSubtext = "额外毛巾"
    let kitchenSubtext = "冰箱"
    let pillowTypeLabel = "枕头类型"
    let pillowTypeSubtext = "无特别偏好"

    // Earning and Rewards
    let pointsRadioButtonLabel = "积分"
    let milesRadioButtonLabel = "里程"

    // Communication
    let accountTripNotificationsTitle = "账户和行程通知"
    let accountTripNotificationsBody =
        "接收账户通知、行程提醒以及邮件通知，包括积分赚取、客房备妥、登记入住/退房等相关信息。"
    let accountSmsToggle = "短信"
    let accountPnsToggle = "推送通知"

    let marriottGroupOffersTitle = "万豪集团优惠与营销"
    let marriottGroupOffersBody = "接收个性化通信，包括优惠、资讯详情、促销、旅游相关产品。"
    let emailToggle = "电子邮件"
    let marketingSmsHeading = "短信"
    let postalMailHeading = "邮寄信件"

    let authorizedLicenseHeading = "精选受权许可方优惠与营销"
    let authorizedLicenseBody =
        "万豪集团可以与精选受权许可方（定义请参见《中国大陆隐私声明》）共享我的个人信息，因此我可能收到优惠与营销信息。"

    let targetedAdvertisingHeading = "兴趣推荐广告"
    let targetedAdvertisingBody = "万豪渠道和广告合作伙伴平台上由万豪和广告合作伙伴发布的兴趣推荐广告。"

    let shareOpinionHeading = "分享您的观点"
    let shareOpinionBody = "与我们携手共塑未来。了解精彩纷呈的新活动，与我们分享您的看法（不包括关于酒店住宿及活动的满意度调查）。"

    let personalizationHeading = "个性化住宿体验"
    let personalizationBody = "允许万豪集团使用本人偏好信息，以提供个性化服务。"

    let languagePreferencePlaceholder = "语言偏好"
    let languagePreferenceBody = "允许万豪集团使用本人偏好信息，以提供个性化服务。"

    let saveButton = "保存"
    let doneButton = "完成"

}
