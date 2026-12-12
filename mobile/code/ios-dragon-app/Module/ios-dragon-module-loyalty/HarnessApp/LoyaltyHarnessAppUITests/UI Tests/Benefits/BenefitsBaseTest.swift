//
//  BenefitsBaseTest.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/17/25.
//

import CoreTestUtilities
import UITestUtilities
@testable import Loyalty
import XCTest


class BenefitsBaseTest: TestCase {
    
    var loggedOutPage: (any LoggedOutPage)!
    lazy var mockHelper = MockGraphQLHelper.create(withBundle: Bundle(for: type(of: self)))
    
    override func setUp() async throws {
        try mockHelper.setupServer()
        mockHelper.configureApp(app)
        try await super.setUpWithError()
        let configPage = ConfigPageObject(app: app)
        loggedOutPage = configPage
            .selectAccount() as? (any LoggedOutPage)
        
    }
    
    override func tearDown() async throws {
        try mockHelper.tearDownServer()
        try await super.tearDownWithError()
    }
    
    let memberTier = "会员"
    let silverTier = "尊贵银卡会员"
    let goldTier = "尊贵金卡会员"
    let platinumTier = "尊贵白金卡会员"
    let titaniumTier = "尊贵钛金卡会员"
    let ambassadorTier = "尊贵大使会员"
    
    let memberTierMessage = "会籍始于5年2025月"
    let silverTierMessage = "住满10晚或更多即可解锁"
    let goldTierMessage = "住满25晚或更多即可解锁"
    let platinumTierMessage = "住满50晚或更多即可解锁"
    let titaniumTierMessage = "住满75晚或更多即可解锁"
    let ambassadorTierMessage = "至少完成100晚住宿 + $23,000美元消费"
    let currentLevel = "您当前的级别"
    let achievedLoyaltyLabel = "目标达成"
    let achievedLoyaltyIcon = "Elite Status"
    
    let partnersBenefitLabel = "万豪旅享家合作伙伴礼遇"
    let partnersImage = "添加"
    let achievementLocked = "Lock"
    let achievedIcon = "Check"
    let linkYourAccountCTA = "关联您的账户"
    let moreDetailsCTA = "更多详情"
        
    let hertzGoldPlus = "赫兹金尚尊享"
    let hertzGoldFastTrack = "加速升级至赫兹Five Star"
    let hertzGoldFiveStar = "赫兹Five Star"
    let hertzPresidentsCircle = "赫兹President’s Circle"
    let hertzGoldPlusDescription = "获享您相应的会籍，还可免费获得赫兹金尚尊享尊贵会籍。"
    let hertzGoldPlusImage = "Car Rental"
    let hertzGoldPlusPlatinum = "加速升级至Five Star"
    let hertzGoldPlusTitanium = "Five Star"
    let hertzGoldPlusAmbassador = "President’s Circle"
    
    let bonusPoints = "奖励积分"
    let bonusPoints10 = "10% 奖励积分"
    let bonusPoints25 = "25% 奖励积分"
    let bonusPoints50 = "50% 奖励积分"
    let bonusPoints75 = "75% 奖励积分"
    let bonusPointsImage = "More Points On Stays"
    let bonusPointsDescription = "通过合格酒店消费赚取奖励积分。"
    let bonusPointsDisclaimer = "请于预订时提供您的会员编号，以便获享此保证。 补偿金额视酒店品牌而定。"
    
    let lateCheckout = "优先延迟退房"
    let late2PMCheckout = "延迟退房至下午 2点"
    let late4PMCheckout = "延迟退房至下午 4点"
    let lateCheckoutImage = "Late Check Out"
    let priortyCheckout = "优先延迟退房*"
    let upTo2PmCheckout = "至下午2点*"
    let upTo4PmCheckout = "至下午4点"
    let lateCheckoutDescription = "提出延迟退房申请，可留多一点时间探索当地或享受放松。例外情况适用。"
    let lateCheckoutDisclaimer = "*视供应情况而定"
    
    let welcomeGift = "迎宾赠礼"
    let welcomeGiftImage = "Gift"
    let goldGift = "积分"
    let platinumGift = "积分、早餐或设施／服务"
    let welcomeGiftDescription = "抵达参与酒店时获得一份特殊礼物。礼品因品牌和地区而异。"
    let welcomeGiftCTA = "更多详情"
    
    let exclusiveRates = "会员专享房价"
    let exclusiveRatesImage = "Member Rates"
    let exclusiveRatesDescription = "万豪旅享家会员可畅享特别折扣房价。"
    
    let wifi = "免费 Wi-Fi 网络"
    let wifImage = "Wifi"
    let wifiDescription = "保持联系。会员可享免费Wi-Fi。尊贵金卡及以上级别会员可享受免费快速上网连接。"
    
    let mobileKey = "手机登记入住和手机房卡"
    let mobileKeyImage = "Keyless Entry"
    let mobileKeyDescription = "使用我们的应用程序办理登记入住和退房，然后将您的手机用作房卡。"
    
    let instantRedemption = "即时奖赏兑换"
    let instantRedemptionImage = "Gift"
    let instantRedemptionDescription = "入住参与计划酒店期间，您可使用积分即时兑换鸡尾酒、餐饮、水疗体验等所有可计入客房账单的消费。"    
            
    let cashPoints = "现金+积分"
    let cashPointsImage = "Cash And Points"
    let cashPointsDescription = "您可以使用“现金 + 积分”组合方式预订并支付房费，低至 55 美元外加 3,500 点积分起。"
    
    let reservationGuaranteeImage = "Ultimate Reservation Guarantee"
    let reservationGuarantee = "预订房间保证"
    let reservationGuaranteeDescription = "如果我们无法为您的预订安排客房，我们将为您支付在附近酒店住宿的费用，并就对您造成的不便给予补偿。"
    let toolTipLabel = "尊贵银卡会员 会员及以上级别。"
    
    let enhancedRoomUpgrade = "优选客房升级"
    let enhancedRoomImage = "All Suite Room"
    let enhancedRoomGoldUpgrade = "客房升级"
    let enhancedRoomPlatinumUpgrade = "包括指定套房"
    let enhancedRoomDescription = "整个住宿期间一间客房可享升级。尊贵白金卡及更高级别会员可升级至精选套房。"
    let enhancedRoomDisclaimer = "视抵达时参与计划酒店的供应情况而定，整个住宿期间均可享受该权益。"
    
    let emiratesSkyward = "阿联酋航空 Skywards 计划"
    let emiratesSkywardDescription = "通过住宿赚取里程及通过航班赚取积分。尊贵白金卡及更高级别会员可享阿联酋航空优先值机和登机服务。"
    let emiratesSkywardImage = "Airport"
    let emiratesSkywardGold = "赚取里程 + 积分"
    let emiratesSkywardPlatinum = "优先登记入住和登机"
    
    let dedicatedEliteSupport = "专属尊贵会员支持"
    let dedicatedEliteSupportImage = "Service Request"
    let dedicatedEliteSupportDescription = "7 天 24 小时全方位酒店预订服务。"
    let supportToolTipLabel = "尊贵白金卡会员 会员及以上级别。"
    
    let loungeAccess = "酒廊礼遇"
    let loungeAccessImage = "Lounge Access"
    let loungeAccessDescription = "在设有酒廊的酒店品牌，您可以享受全部酒廊礼遇以及免费早餐。"
    
    let annualChoiceBenefit = "年度礼遇选项"
    let annualChoiceDescription = "赚取 50 和/或 75 个尊贵会籍有效房晚累计，即可获享一项额外礼遇。"
    
    let guarantee = "48 小时客房供应保证"
    let guaranteeImage = "48-Hour Guarantee"
    let guaranteeDescription = "在入住之日下午3点之前提前48小时预订，我们便可为您预留一间客房。"
    let guaranteeTooltipLabel = "尊贵钛金卡会员 会员及以上级别。"
    
    let unitedMileagePlus = "美国联合航空“前程万里”飞行常客计划"
    let unitedMileagePlusImage = "Airport"
    let unitedMileagePlusDescription = "我们与美联航前程万里达成合作，获享更多礼遇和Premier Silver会籍。"
    
    let ambassadorService = "大使服务"
    let ambassadorServiceImage = "Ambassador"
    let ambassadorServiceDescription = "专职私人大使协助满足您的各种旅行需求。"
    let ambassadorTooltipLabel = "尊贵大使会员 会员及以上级别。"
    
    let your24 = "Your24"
    let your24Image = "Your 24"
    let your24Description = "选择您的登记入住时间，住宿至离店日同一时间。请于抵达前提前2天通过大使服务申请。"
    let your24Disclaimer = "视供应情况而定。酒店和品牌的例外情况适用。"
    
}
