//
//  LoyaltySubPageModel+FallBack.swift
//  MarriottDiscover
//
//  Created by Ethan on 2026/5/11.
//

import Foundation
import CommonUI

extension LoyaltySubPageModel {
    
    static var commonIcon: URL? {
        .init(cachePath: "/content/dam/marriott-digital/digital-merchandising/global/en_us/logo/assets/pdt-NRPC-cardsIcon-390x243-481842695297432.png")
    }
    
    static var commonImages: [URL?] {
        [
            .init(cachePath: "/is/image/marriotts7prod/rz-rcr-rissai-valley-39668-18383:Wide-Ver"),
            .init(cachePath: "/is/image/marriotts7prod/tx-jaxtx-exterior-10180:Classic-Hor"),
            .init(cachePath: "/is/image/marriotts7prod/fi-mtjfi-mtjfi-exterior-72848-12632:Classic-Hor"),
            .init(cachePath: "/is/image/marriotts7prod/ak-ngoak-exterior-17182:Classic-Hor")
        ]
    }
    
    static var fallBack: Self {
        .init(
            loyaltyPage: .init(
                carousel: LoyaltyPage.Carousel.fallback,
                pages: [
                    .marketing(LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.redeemPointsFallback),
                    .marketing(LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.earnPointsFallback)
                ]),
            moreChoicesPage: MoreChoicesPage.fallback,
            serverTime: .now
        )
    }
}

private extension LoyaltySubPageModel.LoyaltyPage.Carousel {
    
    static var fallback: Self {
        .init(
            items:
                [
                .init(tag: .init(icon: .init(url: .init(bundleImageName: "system/Lock")), text: "会员专享"),
                      title: "这一刻，恰如其分",
                      body: "会员专享餐饮及客房送餐低至8折",
                      image: .init(url: .init(bundleImageName: "Fallback/fallback_image_loyalty-subtab-herobanner")),
                      cta: .init(text: "了解更多", target: "https://www.marriott.com.cn/food-beverage/dining.mi".toUrl()),
                      target: nil,
                      endDateTime: nil,
                      tracking: .init(lane: "HeroBanner", type: "Dining", msg: "ERFallback0726"))
                ]
        )
    }
}

private extension LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage {
    
// MARK: - Redeem Points Fallback
    
    static var redeemPoints_largeCardSection1: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection {
        .init(
            title: nil,
            cta: nil,
            card: .promotionCard([
                .init(
                    tag: .pointsPerNight(7000),
                    overline: nil,
                    title: "用积分延长您的旅程",
                    body: "兑换住宿每晚7,000点积分起",
                    image: .init(url: .init(bundleImageName: "Fallback/fallback_image_loyalty-subtab-redeem-points-hotel")),
                    target: nil,
                    ctas: [
                        .init(text: "查看详情", target: "https://www.marriott.com.cn/loyalty/redeem.mi".toUrl())
                    ],
                    loyaltyStripInd: nil,
                    tracking: .init(lane: "RedeemHotel", type: "Booking", msg: "RedeempointsFallback0826")
                )
            ]),
            tracking: nil
        )
    }
    static var redeemPoints_largeCardSection2: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection {
        .init(
            title: nil,
            cta: nil,
            card: .promotionCard([
                .init(
                    tag: .regular(.init(icon: .init(url: .init(bundleImageName: "china/eye")), text: "会员专享")),
                    overline: nil,
                    title: "解锁音乐，美食，艺术，赛事等万千精彩",
                    body: nil,
                    image: .init(url: .init(bundleImageName: "Fallback/fallback_image_loyalty-subtab-redeem-points-moments")),
                    target: nil,
                    ctas: [
                        .init(text: "立即前往", target: "https://moments.marriottbonvoy.com/zh-cn/moments".toUrl())
                    ],
                    loyaltyStripInd: nil,
                    tracking: .init(lane: "RedeemMoments", type: "Moments", msg: "MomentsFallback0826")
                )
            ]),
            tracking: nil
        )
    }
    static var redeemPoints_largeCardSection3: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection {
        .init(
            title: nil,
            cta: nil,
            card: .promotionCard([
                .init(
                    tag: nil,
                    overline: "转换里程",
                    title: "使用积分支付航空出行",
                    body: nil,
                    image: .init(url: .init(bundleImageName: "Fallback/fallback_image_loyalty-subtab-redeem-points-trips-1")),
                    target: nil,
                    ctas: [
                        .init(text: "立即前往", target: "https://www.marriott.com.cn/loyalty/redeem/travel/points-to-miles.mi".toUrl())
                    ],
                    loyaltyStripInd: nil,
                    tracking: .init(lane: "RedeemTrips", type: "miles", msg: "milesFallback0826")
                )
            ]),
            tracking: nil
        )
    }
    static var redeemPoints_quickActionSection1: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection {
        .init(title: "使用积分兑换更多航空公司飞行里程",
              cta: nil,
              card: .circularCard([
               .init(
                   asset: .image(.init(bundleImageName: "Fallback/fallback_image_loyalty-subtab-redeem-points-trips-2")),
                   overline: "国泰航空",
                   title: "以3:1比例将里程转换为积分",
                   target: "https://www.marriott.com.cn/loyalty/myAccount/convertStart.mi".toUrl(),
                   tracking: .init(lane: "RedeemTrips", type: "miles", msg: "cathayFallback0826")
               )
              ]), tracking: nil)
    }
    static var redeemPoints_quickActionSection2: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection {
        .init(title: nil,
              cta: nil,
              card: .circularCard([
               .init(
                   asset: .image(.init(bundleImageName: "Fallback/fallback_image_loyalty-subtab-redeem-points-trips-3")),
                   overline: "精品店",
                   title: "用积分选购品牌好物",
                   target: "weixin://dl/business/?appid=wx325d4d4d79dcb219&path=pages/promotions/promotions&query=url_key%3Dpoints_landing%26source%3DMB_APP_Trips_Shopping%26content%3DEvergreen&env_version=release".toUrl(),
                   tracking: .init(lane: "RedeemShop", type: "retail", msg: "retailFallback0826")
               )
              ]), tracking: nil)
    }
    
// MARK: - Earn Points Fallback
    
    static var earnPoints_largeCardSection1: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection {
        .init(
            title: nil,
            cta: nil,
            card: .promotionCard([
                .init(
                    tag: .regular(.init(icon: .init(url: .init(bundleImageName: "china/calendar_month")), text: "住宿")),
                    overline: nil,
                    title: "预订住宿，赚取积分",
                    body: "每1美元消费可赚取高达10点积分",
                    image: .init(url: .init(bundleImageName: "Fallback/fallback_image_loyalty-subtab-earn-points-hotel")),
                    target: nil,
                    ctas: [
                        .init(text: "查看详情", target: "marriottcn://mobile?fid=SR".toUrl())
                    ],
                    loyaltyStripInd: nil,
                    tracking: .init(lane: "EarnHotel", type: "Booking", msg: "reserFallback0826")
                )
            ]), tracking: nil)
    }
    static var earnPoints_largeCardSection2: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection {
        .init(
            title: nil,
            cta: nil,
            card: .promotionCard([
                .init(
                    tag: nil,
                    overline: nil,
                    title: "举办会议",
                    body: "在指定酒店及度假酒店筹划合格的会议和活动，即可赚取积分。",
                    image: .init(url: .init(bundleImageName: "Fallback/fallback_image_loyalty-subtab-earn-points-trips")),
                    target: "https://www.marriott.com.cn/loyalty/earn/rewarding-events.mi".toUrl(),
                    ctas: nil,
                    loyaltyStripInd: nil,
                    tracking: .init(lane: "EarnTrips", type: "events", msg: "events0826")
                )
            ]), tracking: nil)
    }
    static var earnPoints_cobrandSection: LoyaltySubPageModel.LoyaltyPage.Page.MarketingPage.Section.SubSection {
        .init(
            title: nil,
            cta: nil,
            card: .cobrandCard(
                .init(
                    title: "中信银行万豪旅享家精逸白金卡",
                    body: "获享1晚免费住宿奖励\n*相关条款适用",
                    image: .init(url: .init(bundleImageName: "Fallback/fallback_image_loyalty-subtab-earn-points-cobrand")),
                    cta: .init(text: "立即申请", target: "https://creditcard.ecitic.com/h5/shenqing/wanhao/index.html?SJWHJD027".toUrl()),
                    tracking: .init(lane: "EarnCobrand", type: "cobrand card", msg: "cobrandcard0826")
                )
            ),
            tracking: nil
        )
    }
    
// MARK: - Tabs fallback
    static var redeemPointsFallback: Self {
        .init(
            targetId: "redeem",
            title: "兑换积分",
            sections: [
                .init(
                    icon: .init(url: URL(bundleImageName: "hospitality/Resort")),
                    title: "酒店",
                    description: "探索在30余个酒店品牌及超过10,000个全球目的地兑换积分与奖励的方式",
                    subSections: [
                        redeemPoints_largeCardSection1
                    ],
                    tracking: nil
                ),
                .init(
                    icon: .init(url: URL(bundleImageName: "hospitality/Wine Tasting")),
                    title: "万豪旅享家 Moments",
                    description: "玩转积分，兑享全球非凡体验",
                    subSections: [
                        redeemPoints_largeCardSection2
                    ], tracking: nil
                ),
                .init(
                    icon: .init(url: URL(bundleImageName: "hospitality/Airport")),
                    title: "旅游出行",
                    description: "兑换积分享受更美好的旅行体验",
                    subSections: [
                        redeemPoints_largeCardSection3,
                        redeemPoints_quickActionSection1
                    ], tracking: nil
                ),
                .init(
                    icon: .init(url: URL(bundleImageName: "hospitality/Shopping Bag")),
                    title: "购物",
                    description: "开启尊奢生活。在途或是在家，延续自在旅享。",
                    subSections: [
                        redeemPoints_quickActionSection2
                    ], tracking: nil
                )
            ],
            bottomSheet: nil,
            pageName: "兑换积分"
        )
    }
    
    static var earnPointsFallback: Self {
        .init(
            targetId: "earn",
            title: "赚取积分",
            sections: [
                .init(
                    icon: .init(url: URL(bundleImageName: "hospitality/Resort")),
                    title: "酒店",
                    description: "超过30个酒店品牌和10,000处目的地任您选择，享受精彩旅程。",
                    subSections: [
                        earnPoints_largeCardSection1
                    ],
                    tracking: nil
                ),
                .init(
                    icon: .init(url: URL(bundleImageName: "hospitality/Airport")),
                    title: "旅游出行",
                    description: "使用积分在参与计划的地点兑换住宿、难忘体验及更多精彩",
                    subSections: [
                        earnPoints_largeCardSection2
                    ],
                    tracking: nil
                ),
                .init(
                    icon: .init(url: URL(bundleImageName: "system/Key Station")),
                    title: "万豪旅享家联名信用卡",
                    description: "三种卡别，为旅行加分",
                    subSections: [
                        earnPoints_cobrandSection
                    ],
                    tracking: nil
                )
            ],
            bottomSheet: nil,
            pageName: "赚取积分"
        )
    }
}

private extension LoyaltySubPageModel.MoreChoicesPage {
    
    static var fallback: Self {
        .init(title: "更多选择",
              sections: [
                .init(
                    title: "购买积分",
                    icon: .init(url: .init(bundleImageName: "system/Filter")),
                    target: "https://www.marriott.com.cn/loyalty/redeem/buyPoints1.mi".toUrl(),
                    tracking: nil
                ),
                .init(
                    title: "赠与积分",
                    icon: .init(url: .init(bundleImageName: "system/Gift Card")),
                    target: "https://storefront.points.com/marriott/sso/mv-delegate/gift?icsid=points_gift_plp_web_ev".toUrl(),
                    tracking: nil
                )
              ])
    }
}

extension URL? {
    var mappedLocalIcon: Icon? {
        guard let self, self.isBundleImage else { return nil }
        let paths = Array(self.pathComponents.suffix(2))
        guard paths.count == 2 else { return nil }
        
        switch paths[0] {
        case "china":
            guard let iconName = Icon.China(rawValue: paths[1]) else { return nil }
            return .china(type: iconName)
        case "hospitality":
            guard let iconName = Icon.Hospitality(rawValue: paths[1]) else { return nil }
            return .hospitality(type: iconName)
        case "socialMedia":
            guard let iconName = Icon.SocialMedia(rawValue: paths[1]) else { return nil }
            return .socialMedia(type: iconName)
        case "loyalty":
            guard let iconName = Icon.Loyalty(rawValue: paths[1]) else { return nil }
            return .loyalty(type: iconName)
        case "system":
            guard let iconName = Icon.System(rawValue: paths[1]) else { return nil }
            return .system(type: iconName)
        case "weather":
            guard let iconName = Icon.Weather(rawValue: paths[1]) else { return nil }
            return .weather(type: iconName)
        default: return nil
        }
    }
}

