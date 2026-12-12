//
//  MockGuestProfileData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 5/19/25.
//

import Foundation

public struct MockGuestProfileData {
    
    public static func userProfile(
        revisionToken: String = "MOCKRevisionTokenUlNWUEY9MCxQUlNOTD",
        profileScenario: ProfileScenario = ProfileScenario(),
        contactScenario: ContactScenario = ContactScenario(),
        rewardScenario: RewardsScenario = RewardsScenario(),
        nightlyUpgrade: [NightlyUpgrade] = [],
        certificates: [CertificatesDetail] = [],
        communications: [CommunicationOptions] = [],
        weddingAnniversary: String? = nil
        
        
    ) -> [String: Any] {
        let profileData = profileScenario.buildProfile()
        let contactData = contactScenario.buildContact()
        let rewardData = rewardScenario.buildRewards()
        
        var loyalty: [String: Any] = [:]
        loyalty["__typename"] = "LoyaltyInformation"
        loyalty["nightlyUpgradeAwards"] = [
            "__typename": "NightlyUpgradeAwards",
            "available": [
                "__typename": "NightlyUpgradeAward",
                "details": nightlyUpgrade.map { $0.upgradeDetail}
            ]
        ]
        loyalty["certificates"] = [
            "__typename": "LoyaltyCertificateConnection",
            "edges": certificates.map { $0.certificate },
            "total": certificates.count
        ]
        loyalty["customerId"] = "68C82F9FE7623871CCA4C214E887FB853.U1"
        loyalty["rewards"] = rewardData
        loyalty["suiteNightAwards"] = [
            "__typename": "SuiteNightAwards",
            "total": 0,
            "used": 0,
            "forfeit": 0,
            "available": [
                "__typename": "SuiteNightAward",
                "count": 0,
                "details": []
            ],
            "expired": [
                "__typename": "SuiteNightAward",
                "count": 0,
                "details": []
            ],
            "guaranteed": 0,
            "requested": 0
        ]
        loyalty["promotions"] = [
            "__typename": "LoyaltyPromotionConnection",
            "edges": [
                [
                    "__typename": "LoyaltyPromotionEdge",
                    "node": [
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": nil,
                        "hurdleBalance": 1,
                        "hurdleAchieved": 0,
                        "id": "SN24",
                        "isPropertyPromotion": nil,
                        "name": "Q3 2024 GLOBAL PROMOTION",
                        "sourceOfEnrollment": nil,
                        "autoRegistered": false,
                        "earnings": [
                            [
                                "__typename": "LoyaltyPromotionEarning",
                                "description": "Rewards Points"
                            ]
                        ],
                        "offers": [
                            [
                                "__typename": "LoyaltyPromotionOffer",
                                "id": "SN24A",
                                "name": "EARN 2000 POINTS FROM 1ST STAY WITH 2NTS",
                                "hurdle": [
                                    "__typename": "LoyaltyPromotionHurdle",
                                    "hurdleType": [
                                        "__typename": "Lookup",
                                        "code": "stays",
                                        "label": nil,
                                        "description": "住宿",
                                        "enumCode": nil
                                    ],
                                    "maximumHurdle": 1,
                                    "startDate": "2024-04-01",
                                    "endDate": "2026-11-26"
                                ],
                                "descriptions": [
                                    "__typename": "PromotionOfferDescriptions",
                                    "promotionId": "SN24",
                                    "offerId": "SN24A",
                                    "name": "",
                                    "descriptions": [
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "details",
                                            "value": "<ul>\r\n<li>每次 2 晚及以上住宿，<strong>获享</strong> 2,000 点奖励积分。</li>\r\n<li><strong>此外，</strong>于万豪旅享家美高梅精选目的地下榻，每次 2 晚及以上住宿可额外获享 2,000 点奖励积分。</li>\r\n<li><strong>登记</strong>时间为即日起至 2024 年 11 月 12 日。</li>\r\n<li>2024 年 9 月 10 日至 11 月 26 日期间的住宿可<strong>赚取</strong>积分。</li>\r\n<li><strong>兑换</strong>超凡的万豪旅享家 Moments 体验、免费住宿、客房升级等礼遇。</li>\r\n</ul>"
                                        ],
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "max",
                                            "value": "奖励积分不设限"
                                        ],
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "additional.details",
                                            "value": "<p><strong>探索更多精彩：探索全球非凡品牌。</strong></p>\r\n<p>&nbsp;</p>\r\n<p><img alt=\"万豪旅享家参与酒店品牌\" src=\"https://www.marriott.com/Images/Rewards/promotions/EB22/4_Tiers_Brand_Ribbon-CN.png\" style=\"max-width: 100.0%;\"></p>"
                                        ],
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "short",
                                            "value": "<p><strong>感受迷人第二夜。<br>\r\n每次连住两晚或以上，赚取高达 4,000 点奖励积分。</strong></p>"
                                        ],
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "tc",
                                            "value": "<p>须通过您的万豪旅享家账户进行登记。万豪旅享家会员需在 2024 年 11 月 12 日前登记参加此推广活动。登记之后，在 77 天的推广活动期间，于参与计划的万豪旅享家酒店、度假酒店或目的地完成的每次 2 晚及以上付费住宿将可赚取 2,000 点万豪旅享家奖励积分。此外，在万豪旅享家美高梅精选目的地（“<a href=\"https://www.marriott.com/marriott-brands/mgm-collection/locations.mi\" target=\"_blank\">美高梅精选</a>↗”）完成的每次 2 晚及以上合格付费住宿还可额外赚取 2,000 点万豪旅享家奖励积分。若您希望登记参加此推广活动，请访问 <a href=\"http://www.marriottbonvoy.com.cn/Earn2Ways\">Earn2Ways</a>，或登录您的万豪旅享家账户查看推广活动选项卡。此推广活动期适用于 2024 年 9 月 10 日至 2024 年 11 月 26 日期间完成的合格付费住宿，且仅适用于通过万豪旅享家直接渠道预订的参与万豪旅享家计划的酒店，含美高梅精选酒店。在推广活动期内，对于会员可通过完成 2 晚及以上合格住宿以赚取奖励积分的次数不设限制。仅在推广活动期内登记后完成的合格付费住宿可获享该推广活动的奖励积分。请知悉，住宿时的酒店须已参与万豪旅享家计划，方属于满足推广活动条款规定的合格住宿。一次“住宿”的定义为，以任意符合积分赚取条件的房价（“<a href=\"/loyalty/terms/default.mi#qualifyingratespolicy\">合格房价</a>”）于同一家酒店住宿多个连续房晚，无论登记入住、退房次数多少。奖励兑换住宿（包括“现金 + 积分”、免费住宿奖励或积分兑换）无资格参与本次推广活动。大多数第三方在线零售商提供的房价以及指定旅行代理房价均无资格参与本次推广活动（&quot;<a href=\"/loyalty/terms/default.mi#earn\">不合格房价</a>&quot;）。于万豪旅享家住宅及别墅系列完成的付费住宿有资格参与本次推广活动。于宝格丽酒店、丽思卡尔顿 Yacht Collection、万豪行政公寓、万豪度假会（业主自住周期间）、Grand Residences by Marriott、Marriott Grand Residence Club、喜来登度假俱乐部、威斯汀度假俱乐部、The Ritz-Carlton Club、瑞吉住客俱乐部和豪华精选住客俱乐部完成的住宿无资格参与本次推广活动。每次合格付费住宿中，仅限一家酒店的一间客房计入一位会员的推广活动合格付费住宿。大多数情况下，该住宿将在退房后 10 个工作日内计入会员的账户。在参与万豪旅享家计划的酒店完成的每次 2 晚及以上合格付费住宿被正式计入后，所获享的 2,000 点奖励积分通常会在 5 个工作日内计入会员账户。对于在万豪旅享家住宅及别墅系列完成的付费住宿，奖励积分将在推广活动期结束后至多 6 周内计入账户中。在美高梅精选目的地完成每次 2 晚及以上合格付费住宿后，所获得的额外 2,000 点奖励积分将在推广活动期结束后至多 6 周内计入会员账户。选择赚取里程的会员无资格参与本次推广活动。万豪国际有限公司及其子公司员工，以及所有在万豪特许经营、所有、租赁和管理地点工作的其他员工均有资格参加此推广活动，并可通过合格付费住宿赚取奖励积分。在美高梅度假酒店目的地，宾客须年满 21 岁，并需提供当局签发的带照片有效身份证件。如需了解当前参与万豪旅享家计划的酒店列表，请查看<a href=\"/loyalty/earn/hotels.mi\">万豪旅享家</a>。万豪旅享家计划的所有细则及条款均适用。查看<a href=\"/loyalty/terms/default.mi\">细则及条款</a>，了解更多信息。查看 <a href=\"http://www.marriottbonvoy.com.cn/Earn2Ways\">Earn2Ways</a> 或致电 888-MARRIOTT (888-627-7468) 了解有关完整详情。 </p>"
                                        ]
                                    ]
                                ]
                            ]
                        ],
                        "progressTracked": true,
                        "ranking": 4596,
                        "state": [
                            "__typename": "Lookup",
                            "code": "U",
                            "description": "未注册"
                        ]
                    ]
                ],
                [
                    "__typename": "LoyaltyPromotionEdge",
                    "node": [
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": nil,
                        "hurdleBalance": 1,
                        "hurdleAchieved": 0,
                        "id": "HE24",
                        "isPropertyPromotion": nil,
                        "name": "Q1 GLOBAL PROMOTION 2024",
                        "sourceOfEnrollment": nil,
                        "autoRegistered": false,
                        "earnings": [],
                        "offers": [
                            [
                                "__typename": "LoyaltyPromotionOffer",
                                "id": "HE24A",
                                "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                                "hurdle": [
                                    "__typename": "LoyaltyPromotionHurdle",
                                    "hurdleType": [
                                        "__typename": "Lookup",
                                        "code": "nights",
                                        "label": nil,
                                        "description": "夜跨栏发售",
                                        "enumCode": nil
                                    ],
                                    "maximumHurdle": 76,
                                    "startDate": "2024-02-07",
                                    "endDate": "2025-12-31"
                                ],
                                "descriptions": [
                                    "__typename": "PromotionOfferDescriptions",
                                    "promotionId": "HE24",
                                    "offerId": "HE24A",
                                    "name": "",
                                    "descriptions": [
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "details",
                                            "value": "<ul>\r\n<li><strong>立即登记</strong>，2024 年 2 月 13 日至 4 月 29 日期间可赚取。登记截止日期为 2024 年 4 月 15 日。</li>\r\n<li>每个合格付费房晚即可<strong>赚取</strong> 1,000 点奖励积分和 1 个尊贵会籍有效房晚累计，奖励额度不设限制。</li>\r\n<li>获享尊贵会籍有效房晚累计奖励，更快<strong>享受</strong>更高级别的尊贵会籍和专享礼遇。</li>\r\n<li>使用奖励积分可在品质非凡的酒店<strong>兑换</strong>免费住宿。此外，积分还可兑换非凡万豪旅享家 Moments 体验、客房升级等礼遇。</li>\r\n</ul>"
                                        ],
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "max",
                                            "value": "奖励积分和尊贵会籍有效房晚累计奖励"
                                        ],
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "additional.details",
                                            "value": "<p><strong> 加入万豪旅享家，探索 30 多个酒店品牌和数千个全球目的地。</strong></p>\r\n<p>&nbsp;</p>\r\n<p><img alt=\"万豪旅享家参与酒店品牌\" src=\"https://www.marriott.com/Images/Rewards/promotions/EB22/4_Tiers_Brand_Ribbon-CN.png\" style=\"max-width: 100.0%;\"></p>\r\n<p>&nbsp;</p>"
                                        ],
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "short",
                                            "value": "<p><strong>积分有奖励？会籍再升级？立享千分礼遇，万般精彩</strong></p>"
                                        ],
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "tc",
                                            "value": "<p>须通过您的万豪旅享家账户进行登记。2024 年 4 月 15 日之前登记参与此次推广活动的万豪旅享家会员，在 76 晚推广活动期间，每个合格付费房晚均可赚取 1,000 点奖励积分，同时每个合格付费房晚可赚取一个尊贵会籍有效房晚累计奖励。此推广活动期适用于 2024 年 2 月 13 日至 2024 年 4 月 29 日期间在参与万豪旅享家计划的酒店完成的合格付费住宿。仅在推广活动期内登记后完成的合格付费住宿，方可获享推广活动礼遇。敬请注意，住宿时的酒店须已参与万豪旅享家计划，方属于满足推广活动条款规定的合格房晚。奖励兑换住宿房晚（包括“现金+积分”、免费住宿奖励或积分兑换）无资格参与推广活动。大多数第三方在线零售商提供的房价以及指定旅行代理房价（“<a href=\"/loyalty/terms/default.mi#qualifyingratespolicy\">不合格房价</a>”），均无资格参与本次推广活动。入住丽思卡尔顿 Yacht Collection、万豪旅享家® Homes &amp; Villas、万豪行政公寓、万豪度假会（业主自住周期间）、Grand Residences by Marriott、Marriott Grand Residence Club、喜来登度假俱乐部、威斯汀度假俱乐部、The Ritz-Carlton Club、瑞吉雅居公寓和豪华精选住客俱乐部无资格获享此次推广活动的奖励积分或尊贵会籍有效房晚累计。每间酒店每晚仅限一间客房累计一位会员的推广活动合格付费房晚。每个合格付费房晚的 1,000 点奖励积分以及每个合格付费房晚的一个尊贵会籍有效房晚累计将在退房后 7 个工作日内计入会员账户，随住宿一起发放。尊贵会籍有效房晚累计将仅计入其发布的相应年份。选择赚取里程的会员无资格参与此推广活动。如需获取目前参与万豪旅享家计划的酒店列表，请访问 <span style=\"word-wrap: break-word;\"><a href=\"/loyalty/earn/hotels.mi\">www.marriott.com.cn/loyalty/earn/hotels.mi</a></span>。万豪旅享家计划的所有细则及条款均适用。请参阅 <span style=\"word-wrap: break-word;\"><a href=\"/loyalty/terms/default.mi\">www.marriott.com.cn/loyalty/terms/default.mi</a></span> 了解更多信息。访问 <span style=\"word-wrap: break-word;\"><a href=\"http://www.marriottbonvoy.com.cn/1000timesyes\">www.marriottbonvoy.com.cn/1000timesyes</a></span> 或拨打 888-MARRIOTT (888-627-7468) 了解有关完整详情。</p>"
                                        ]
                                    ]
                                ]
                            ]
                        ],
                        "progressTracked": true,
                        "ranking": 4595,
                        "state": [
                            "__typename": "Lookup",
                            "code": "U",
                            "description": "未注册"
                        ]
                    ]
                ],
                [
                    "__typename": "LoyaltyPromotionEdge",
                    "node": [
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": nil,
                        "hurdleBalance": 1,
                        "hurdleAchieved": 0,
                        "id": "FT25",
                        "isPropertyPromotion": nil,
                        "name": "Q1 GLOBAL PROMOTION 2025",
                        "sourceOfEnrollment": nil,
                        "autoRegistered": false,
                        "earnings": [
                            [
                                "__typename": "LoyaltyPromotionEarning",
                                "description": "Rewards Points"
                            ],
                            [
                                "__typename": "LoyaltyPromotionEarning",
                                "description": "Bonus Elite Nights"
                            ]
                        ],
                        "offers": [
                            [
                                "__typename": "LoyaltyPromotionOffer",
                                "id": "FT25A",
                                "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                                "hurdle": [
                                    "__typename": "LoyaltyPromotionHurdle",
                                    "hurdleType": [
                                        "__typename": "Lookup",
                                        "code": "nights",
                                        "label": nil,
                                        "description": "夜跨栏发售",
                                        "enumCode": nil
                                    ],
                                    "maximumHurdle": 77,
                                    "startDate": "2024-09-01",
                                    "endDate": "2025-04-28"
                                ],
                                "descriptions": [
                                    "__typename": "PromotionOfferDescriptions",
                                    "promotionId": "FT25",
                                    "offerId": "FT25A",
                                    "name": "",
                                    "descriptions": [
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "details",
                                            "value": "<ul>\r\n<li>每晚<strong>赚取</strong>1,000点奖励积分和1晚尊贵会籍有效房晚奖励。</li>\r\n<li><strong>登记</strong>时间为即日起至4月14日。</li>\r\n<li>2月11日至4月28日期间的住宿可<strong>赚取</strong>奖励。</li>\r\n<li>赚取尊贵会籍有效房晚累计奖励，前往全球非凡酒店<strong>乐享</strong>更多升级礼遇。</li>\r\n<li><strong>兑换</strong>奖励积分，享受免费住宿、非凡的万豪旅享家Moments体验、客房升级及更多礼遇。</li>\r\n</ul>"
                                        ],
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "max",
                                            "value": "不限量奖励积分和尊贵会籍有效房晚累计"
                                        ],
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "additional.details",
                                            "value": "<p><strong>探索更多精彩：探索全球非凡品牌。</strong></p>"
                                        ],
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "short",
                                            "value": "<p><strong>加速晋升您的会籍，更享每晚奖励积分。</strong></p>"
                                        ],
                                        [
                                            "__typename": "PromotionDescription",
                                            "key": "tc",
                                            "value": "<p>须通过您的万豪旅享家账户进行登记。2025年4月14日之前登记参与此次推广活动的万豪旅享家会员，在77晚推广活动期间，每个合格付费房晚均可赚取1,000点奖励积分，同时每个合格付费房晚可赚取1晚尊贵会籍有效房晚累计奖励。此推广活动期适用于在2025年2月11日至2025年4月28日期间完成的合格付费房晚，且仅适用于通过万豪直接渠道和其他合格渠道预订的住宿，这些渠道包括但不限于：万豪官方网站、手机App、参与计划的酒店及客户服务中心。请知悉，所选酒店在住宿时须已参与万豪旅享家计划，方属于满足推广活动条款规定的合格房晚。如需了解更多参与信息，请点击<a href=\"https://help.marriott.com/s/article/Article-37333\" title=\"https://help.marriott.com/s/article/Article-37333\" target=\"_blank\">此处 <img src=\"https://www.marriott.com/Images/HWS_Redesign/external_icon.gif\" alt=\"在其他浏览器标签页中打开\"></a>。在推广活动期内，会员可通过完成合格付费房晚，赚取奖励积分和尊贵会籍有效房晚累计奖励，次数不设限制。仅在推广活动期内登记后完成的合格付费房晚，方可获享该推广活动的奖励积分，和尊贵会籍有效房晚累计奖励。在万豪旅享家住宅及别墅系列完成的合格付费房晚，也符合推广活动奖励条件。对于在万豪旅享家住宅及别墅系列完成的合格付费房晚，奖励积分和尊贵会籍有效房晚累计奖励，将在推广活动期结束后至多6周内记入账户中。奖励兑换住宿房晚（包括“现金+积分”、免费住宿奖励或积分兑换）无资格参与此推广活动。大多数第三方在线零售商的可用房价和特定旅行代理房价不符合参加此推广活动的条件（&quot;<a href=\"/loyalty/terms/default.mi#earn\">不合格房价</a>&quot;）。于宝格丽酒店、丽思卡尔顿Yacht Collection、万豪行政公寓、万豪度假会（业主自住周期间）、Grand Residences by Marriott、Marriott Grand Residence Club、喜来登度假俱乐部、威斯汀度假俱乐部、The Ritz-Carlton Club、瑞吉住客俱乐部和豪华精选住客俱乐部完成的房晚，无资格获享此次推广活动的奖励积分或尊贵会籍有效房晚累计奖励。每家酒店每晚仅限一间客房，可累计一位会员的推广活动合格付费房晚。每次合格付费房晚的1,000点奖励积分，和1晚尊贵会籍有效房晚累计奖励，将在退房后10个工作日内计入会员账户，随住宿一起发放。尊贵会籍有效房晚累计将仅计入其实际产生的年份。选择赚取里程的会员无资格参与此推广活动。万豪国际有限公司及其子公司员工，以及所有在万豪特许经营、自有、租赁和管理地点工作的其他员工，均有资格参加此推广活动，并可通过合格付费房晚赚取奖励积分和尊贵会籍有效房晚累计奖励。如若万豪怀疑存在任何与交易相关的欺诈活动，则万豪保留自行决定阻止、取消、调整或以其他方式拒绝承认与该推广活动相关交易的权利。如需了解当前参与万豪旅享家计划的酒店列表，请查看<a href=\"/loyalty/earn/hotels.mi\" title=\"/loyalty/earn/hotels.mi\">万豪旅享家</a>。万豪旅享家计划的所有细则及条款均适用。查看<a href=\"/loyalty/terms/default.mi\" title=\"/loyalty/terms/default.mi\">细则及条款</a>，了解更多信息。查看<a href=\"http://www.marriottbonvoy.com.cn/FastTrack\" title=\"http://www.marriottbonvoy.com.cn/FastTrack\">加速升级会籍</a>或致电888-MARRIOTT（888-627-7468）了解有关完整详情。</p>"
                                        ]
                                    ]
                                ]
                            ]
                        ],
                        "progressTracked": true,
                        "ranking": 4594,
                        "state": [
                            "__typename": "Lookup",
                            "code": "U",
                            "description": "未注册"
                        ]
                    ]
                ],
                [
                    "__typename": "LoyaltyPromotionEdge",
                    "node": [
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": nil,
                        "hurdleBalance": 30,
                        "hurdleAchieved": 0,
                        "id": "PRAP",
                        "isPropertyPromotion": nil,
                        "name": "PRA TASTE OF PLAT 2012",
                        "sourceOfEnrollment": nil,
                        "autoRegistered": false,
                        "earnings": [
                            [
                                "__typename": "LoyaltyPromotionEarning",
                                "description": "Taste of Elite Platinum"
                            ]
                        ],
                        "offers": [
                            [
                                "__typename": "LoyaltyPromotionOffer",
                                "id": "PRAPA",
                                "name": "TASTE/ELITE PLAT",
                                "hurdle": [
                                    "__typename": "LoyaltyPromotionHurdle",
                                    "hurdleType": [
                                        "__typename": "Lookup",
                                        "code": "nights",
                                        "label": nil,
                                        "description": "夜跨栏发售",
                                        "enumCode": nil
                                    ],
                                    "maximumHurdle": 30,
                                    "startDate": "2012-08-01",
                                    "endDate": "2050-01-01"
                                ],
                                "descriptions": [
                                    "__typename": "PromotionOfferDescriptions",
                                    "promotionId": "PRAP",
                                    "offerId": "PRAPA",
                                    "name": "",
                                    "descriptions": []
                                ]
                            ]
                        ],
                        "progressTracked": true,
                        "ranking": 4044,
                        "state": [
                            "__typename": "Lookup",
                            "code": "U",
                            "description": "未注册"
                        ]
                    ]
                ]
            ],
            "total": 4
        ]
        loyalty["rewardsSummary"] = [
            "__typename": "RewardsSummary",
            "yearly": [
                [
                    "__typename": "RewardYearlySummary",
                    "nonStayNights": 0,
                    "nonStayNightsDetails": [
                        [
                            "__typename": "RewardYearlyNonStayNightDetail",
                            "code": "Promotion",
                            "description": "推广活动",
                            "subtotal": 0
                        ],
                        [
                            "__typename": "RewardYearlyNonStayNightDetail",
                            "code": "Visa",
                            "description": "“万豪礼赏”信用卡",
                            "subtotal": 0
                        ],
                        [
                            "__typename": "RewardYearlyNonStayNightDetail",
                            "code": "Rwd Event",
                            "description": "万豪活动礼赏",
                            "subtotal": 0
                        ]
                    ],
                    "paidNights": 166,
                    "stayNights": 166,
                    "totalNights": 166,
                    "totalRevenue": 2579,
                    "redemptionNights": 0,
                    "year": 2025
                ],
                [
                    "__typename": "RewardYearlySummary",
                    "nonStayNights": 0,
                    "nonStayNightsDetails": [
                        [
                            "__typename": "RewardYearlyNonStayNightDetail",
                            "code": "Promotion",
                            "description": "推广活动",
                            "subtotal": 0
                        ],
                        [
                            "__typename": "RewardYearlyNonStayNightDetail",
                            "code": "Visa",
                            "description": "“万豪礼赏”信用卡",
                            "subtotal": 0
                        ],
                        [
                            "__typename": "RewardYearlyNonStayNightDetail",
                            "code": "Rwd Event",
                            "description": "万豪活动礼赏",
                            "subtotal": 0
                        ]
                    ],
                    "paidNights": 365,
                    "stayNights": 366,
                    "totalNights": 366,
                    "totalRevenue": 2579,
                    "redemptionNights": 1,
                    "year": 2024
                ]
            ]
        ]
        loyalty["programPartners"] = [
            "__typename": "ProgramPartners",
            "associations": nil,
            "coBrands": nil,
            "href": nil,
            "id": nil,
            "links": nil,
            "relationshipList": [
                "__typename": "ProgramPartnerRelationshipList",
                "relationships": []
            ]
        ]
        
        var customer: [String: Any] = [:]
        customer["__typename"] = "Customer"
        customer["mfaOptIn"] = false
        customer["revisionToken"] = revisionToken
        customer["profile"] = profileData
        customer["contactInformation"] = contactData
        customer["featuresByGroup"] = [
            "__typename": "CustomerFeatures",
            "ancillaryFeatures": [
              [
                "__typename": "CustomerFeature",
                "feature": [
                  "__typename": "CustomerFeatureLookup",
                  "code": "wedding-anniversary"
                ],
                "value": weddingAnniversary
              ],
              [
                "__typename": "CustomerFeature",
                "feature": [
                  "__typename": "CustomerFeatureLookup",
                  "code": "wedding-anniversary-notes"
                ],
                "value": nil
              ]
            ],
            "privacyConsentFeatures": [
              [
                "__typename": "CustomerFeature",
                "feature": [
                  "__typename": "CustomerFeatureLookup",
                  "code": "permission-to-sell-data-ccpa"
                ],
                "value": "Y"
              ],
              [
                "__typename": "CustomerFeature",
                "feature": [
                  "__typename": "CustomerFeatureLookup",
                  "code": "initial-consent-date"
                ],
                "value": nil
              ],
              [
                "__typename": "CustomerFeature",
                "feature": [
                  "__typename": "CustomerFeatureLookup",
                  "code": "initial-consent-date-country"
                ],
                "value": nil
              ],
              [
                "__typename": "CustomerFeature",
                "feature": [
                  "__typename": "CustomerFeatureLookup",
                  "code": "core-required-consent"
                ],
                "value": nil
              ],
              [
                "__typename": "CustomerFeature",
                "feature": [
                  "__typename": "CustomerFeatureLookup",
                  "code": "core-required-consent-country"
                ],
                "value": nil
              ],
              [
                "__typename": "CustomerFeature",
                "feature": [
                  "__typename": "CustomerFeatureLookup",
                  "code": "personalized-marketing-consent"
                ],
                "value": nil
              ],
              [
                "__typename": "CustomerFeature",
                "feature": [
                  "__typename": "CustomerFeatureLookup",
                  "code": "personalized-marketing-consent-country"
                ],
                "value": nil
              ],
              [
                "__typename": "CustomerFeature",
                "feature": [
                  "__typename": "CustomerFeatureLookup",
                  "code": "allow_targeted_advertising"
                ],
                "value": "Y"
              ],
              [
                "__typename": "CustomerFeature",
                "feature": [
                  "__typename": "CustomerFeatureLookup",
                  "code": "mi-profile-uoo"
                ],
                "value": nil
              ]
            ]
          ]
        customer["loyaltyInformation"] = loyalty
        customer["communicationOptions"] = communications.map { $0.communicationOption }
        customer["subscriptions"] = []
        
        return [
            "data": [
                "customer": customer
            ]
        ]
    }
    
    public static func userMutatedProfile(
        profileScenario: ProfileUpdateScenario
    ) -> [String: Any] {
        return [
            "data": [
                "updateCustomerProfile": [
                    "__typename": "UpdateCustomerProfileResponse",
                    "profile": profileScenario.buildProfileUpdate(),
                    "status": [
                        [
                            "__typename": "ResponseSuccess",
                            "code": "SUCCESS",
                            "httpStatus": 200
                        ]
                    ]
                ]
            ]
        ]
    }
    
    public static func userMutatedContact(
        contactScenario: ContactScenario
    ) -> [String: Any] {
        return [
            "data": [
                "highRiskTransaction": [
                    "__typename": "HighRiskTransactionMutation",
                    "updateCustomerContactInformation": [
                        "__typename": "UpdateCustomerContactInformationResponse",
                        "contactInformation": contactScenario.buildContact(),
                        "status": [
                            [
                                "__typename": "ResponseSuccess",
                                "code": "SUCCESS",
                                "httpStatus": 200
                            ]
                        ]
                    ]
                ]
            ]
        ]
    }
    
    public static func userHRTMutation(
    ) -> [String: Any] {
        return [
            "data": [
              "highRiskTransaction": [
                "__typename": "HighRiskTransactionMutation",
                "updateCustomerContactInformation": [
                  "__typename": "ElevatedTokenRequiredError",
                  "emailAddress": "CP3@MAILINATOR.COM",
                  "mfaOptions": [
                    "OTP_EMAIL"
                  ],
                  "phones": [],
                  "sessionId": "eyHRTMuTation"
                ]
              ]
            ]
          ]
    }
    
    public static func successfulChallenge(
    ) -> [String: Any] {
        return [
            "data": [
              "challengeUserAdaptive": [
                "__typename": "ChallengeUserAdaptiveResponse",
                "sessionId": "ey1770CK6Cc3570K317",
                "status": [
                  [
                    "__typename": "ResponseSuccess",
                    "code": "SUCCESS",
                    "httpStatus": 200,
                    "errors": nil,
                    "warnings": nil
                  ]
                ]
              ]
            ]
          ]

    }
    
    public static func ambassadorUser() -> [String: Any] {
        return [
            "data": [
                "customer": [
                    "__typename": "Customer",
                    "mfaOptIn": false,
                    "revisionToken": "UlNWUEY9MCxQUlNOTD0xLFJFVkVOVUU9MCxSQUNDVD0wLFBIT05FPTAsRUxJVEVOSUdIVFM9MCxNUktUPTAsTEVWRUw9MSxFTUFJTD0xLENVUlI9MCxOQU1FPTEsQUREUj0xLEFTU09DPTAsUlBQR009MSxFWFBJUj0wLERVQUxDVVJSPTAsQUZGST0wLEVMTklHSFQ9MCxOSUdIVFM9MCxSRVFTVD0wLENNTU5PMj0x",
                    "loyaltyInformation": [
                        "__typename": "LoyaltyInformation",
                        "nightlyUpgradeAwards": [
                            "__typename": "NightlyUpgradeAwards",
                            "available": [
                                "__typename": "NightlyUpgradeAward",
                                "details": [
                                    [
                                        "__typename": "NightlyUpgradeAwardDetail",
                                        "count": 10,
                                        "expirationDate": "2025-12-31"
                                    ]
                                ]
                            ]
                        ],
                        "customerId": "D0ECA93A97A4F41EEB3D036DCDE8EEBC5.U1",
                        "rewards": [
                            "__typename": "Rewards",
                            "achieveLevelReasonCode": "UP",
                            "number": "590832236",
                            "lifetimePoints": nil,
                            "currentPointBalance": 288695,
                            "currentPointsBalanceDistribution": nil,
                            "currency": [
                                "__typename": "Lookup",
                                "code": "HP",
                                "description": "积分"
                            ],
                            "programs": [
                                [
                                    "__typename": "RewardProgramType",
                                    "code": "HGA",
                                    "description": "万豪旅享家"
                                ]
                            ],
                            "encryptedNumber": nil,
                            "level": [
                                "__typename": "Lookup",
                                "code": "P",
                                "description": "白金"
                            ],
                            "levelType": [
                                "__typename": "Lookup",
                                "code": "PFR",
                                "description": "尊贵大使会员"
                            ],
                            "nextLevel": [
                                "__typename": "Lookup",
                                "code": "P",
                                "description": "白金"
                            ],
                            "nextLevelType": [
                                "__typename": "Lookup",
                                "code": "PPC",
                                "description": "尊贵钛金卡会员"
                            ],
                            "totalRevenue": 2579,
                            "otpOverride": nil,
                            "partners": [],
                            "enrollmentDate": "2025-05-12",
                            "eliteLifetimeLevel": nil,
                            "datePointsExpire": "2027-05-12",
                            "lastQualifyingActivityDate": "2025-05-12",
                            "eliteLifetimeNights": 4,
                            "eliteNightsToAchieveNext": 71,
                            "eliteNightsToRenewCurrent": 46,
                            "fiveStar": nil,
                            "vistanaPointsExpired": nil,
                            "isExempt": false,
                            "eliteTenure": [
                                "__typename": "RewardEliteTenure",
                                "details": [
                                    [
                                        "__typename": "RewardEliteLevelTenureType",
                                        "years": 1,
                                        "code": "elite-gold-tenure",
                                        "description": "尊贵级别金卡永久会籍"
                                    ],
                                    [
                                        "__typename": "RewardEliteLevelTenureType",
                                        "years": 1,
                                        "code": "elite-platinum-tenure",
                                        "description": "尊贵级别白金卡永久会籍"
                                    ],
                                    [
                                        "__typename": "RewardEliteLevelTenureType",
                                        "years": 1,
                                        "code": "elite-silver-tenure",
                                        "description": "尊贵级别银卡永久会籍"
                                    ]
                                ]
                            ],
                            "ambassadorInfo": nil
                        ],
                        "suiteNightAwards": [
                            "__typename": "SuiteNightAwards",
                            "total": 0,
                            "used": 0,
                            "forfeit": 0,
                            "available": [
                                "__typename": "SuiteNightAward",
                                "count": 0,
                                "details": []
                            ],
                            "expired": [
                                "__typename": "SuiteNightAward",
                                "count": 0,
                                "details": []
                            ],
                            "guaranteed": 0,
                            "requested": 0
                        ],
                        "certificates": [
                            "__typename": "LoyaltyCertificateConnection",
                            "total": 2,
                            "edges": [
                                [
                                    "__typename": "LoyaltyCertificateEdge",
                                    "node": [
                                        "__typename": "LoyaltyCertificate",
                                        "awardType": [
                                            "__typename": "Lookup",
                                            "code": "43J",
                                            "description": "Premier Free Night Award - 25K",
                                            "label": nil
                                        ],
                                        "benefitKey": "52269687",
                                        "certificateKey": "37776723",
                                        "certificateNumber": "26572701",
                                        "expirationDate": "2026-03-13",
                                        "isCancellable": false,
                                        "issueDate": "2025-03-13",
                                        "numberOfNights": 1,
                                        "points": 0,
                                        "types": [
                                            [
                                                "__typename": "Lookup",
                                                "code": "promotion",
                                                "description": "Promotion",
                                                "label": nil
                                            ]
                                        ]
                                    ]
                                ],
                                [
                                    "__typename": "LoyaltyCertificateEdge",
                                    "node": [
                                        "__typename": "LoyaltyCertificate",
                                        "expirationDate": "2025-10-31",
                                        "awardType": [
                                            "__typename": "Lookup",
                                            "description": "BAN Free Night Award 25k Pts",
                                            "code": "BN25",
                                            "label": nil
                                        ],
                                        "benefitKey": "52128978",
                                        "certificateKey": "37704175",
                                        "certificateNumber": "23794795",
                                        "isCancellable": false,
                                        "issueDate": "2024-10-31",
                                        "numberOfNights": 1,
                                        "points": 0,
                                        "types": [
                                            [
                                                "__typename": "Lookup",
                                                "code": "promotion",
                                                "description": "Promotion",
                                                "label": nil
                                            ]
                                        ]
                                    ]
                                ],]
                        ],
                        "promotions": [
                            "__typename": "LoyaltyPromotionConnection",
                            "edges": [
                                [
                                    "__typename": "LoyaltyPromotionEdge",
                                    "node": [
                                        "__typename": "LoyaltyPromotion",
                                        "earningDescription": nil,
                                        "hurdleBalance": 1,
                                        "hurdleAchieved": 0,
                                        "id": "VV12",
                                        "isPropertyPromotion": nil,
                                        "name": "VV12-Promotion 2025",
                                        "sourceOfEnrollment": nil,
                                        "autoRegistered": false,
                                        "earnings": [],
                                        "offers": [
                                            [
                                                "__typename": "LoyaltyPromotionOffer",
                                                "id": "VV12A",
                                                "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                                                "hurdle": [
                                                    "__typename": "LoyaltyPromotionHurdle",
                                                    "hurdleType": [
                                                        "__typename": "Lookup",
                                                        "code": "stays",
                                                        "label": nil,
                                                        "description": "STAYS NEEDED",
                                                        "enumCode": nil
                                                    ],
                                                    "maximumHurdle": 1,
                                                    "startDate": "2025-04-01",
                                                    "endDate": "2026-11-24"
                                                ],
                                                "descriptions": [
                                                    "__typename": "PromotionOfferDescriptions",
                                                    "promotionId": "VV12",
                                                    "offerId": "VV12A",
                                                    "name": "",
                                                    "descriptions": []
                                                ]
                                            ]
                                        ],
                                        "progressTracked": true,
                                        "ranking": 8600,
                                        "state": [
                                            "__typename": "Lookup",
                                            "code": "U",
                                            "description": "Unregistered"
                                        ]
                                    ]
                                ],
                                [
                                    "__typename": "LoyaltyPromotionEdge",
                                    "node": [
                                        "__typename": "LoyaltyPromotion",
                                        "earningDescription": nil,
                                        "hurdleBalance": 1,
                                        "hurdleAchieved": 0,
                                        "id": "SN24",
                                        "isPropertyPromotion": nil,
                                        "name": "Q3 2024 GLOBAL PROMOTION",
                                        "sourceOfEnrollment": nil,
                                        "autoRegistered": false,
                                        "earnings": [
                                            [
                                                "__typename": "LoyaltyPromotionEarning",
                                                "description": "Rewards Points"
                                            ]
                                        ],
                                        "offers": [
                                            [
                                                "__typename": "LoyaltyPromotionOffer",
                                                "id": "SN24A",
                                                "name": "EARN 2000 POINTS FROM 1ST STAY WITH 2NTS",
                                                "hurdle": [
                                                    "__typename": "LoyaltyPromotionHurdle",
                                                    "hurdleType": [
                                                        "__typename": "Lookup",
                                                        "code": "stays",
                                                        "label": nil,
                                                        "description": "住宿",
                                                        "enumCode": nil
                                                    ],
                                                    "maximumHurdle": 1,
                                                    "startDate": "2024-04-01",
                                                    "endDate": "2026-11-26"
                                                ],
                                                "descriptions": [
                                                    "__typename": "PromotionOfferDescriptions",
                                                    "promotionId": "SN24",
                                                    "offerId": "SN24A",
                                                    "name": "",
                                                    "descriptions": [
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "details",
                                                            "value": "<ul>\r\n<li>每次 2 晚及以上住宿，<strong>获享</strong> 2,000 点奖励积分。</li>\r\n<li><strong>此外，</strong>于万豪旅享家美高梅精选目的地下榻，每次 2 晚及以上住宿可额外获享 2,000 点奖励积分。</li>\r\n<li><strong>登记</strong>时间为即日起至 2024 年 11 月 12 日。</li>\r\n<li>2024 年 9 月 10 日至 11 月 26 日期间的住宿可<strong>赚取</strong>积分。</li>\r\n<li><strong>兑换</strong>超凡的万豪旅享家 Moments 体验、免费住宿、客房升级等礼遇。</li>\r\n</ul>"
                                                        ],
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "max",
                                                            "value": "奖励积分不设限"
                                                        ],
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "additional.details",
                                                            "value": "<p><strong>探索更多精彩：探索全球非凡品牌。</strong></p>\r\n<p>&nbsp;</p>\r\n<p><img alt=\"万豪旅享家参与酒店品牌\" src=\"https://www.marriott.com/Images/Rewards/promotions/EB22/4_Tiers_Brand_Ribbon-CN.png\" style=\"max-width: 100.0%;\"></p>"
                                                        ],
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "short",
                                                            "value": "<p><strong>感受迷人第二夜。<br>\r\n每次连住两晚或以上，赚取高达 4,000 点奖励积分。</strong></p>"
                                                        ],
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "tc",
                                                            "value": "<p>须通过您的万豪旅享家账户进行登记。万豪旅享家会员需在 2024 年 11 月 12 日前登记参加此推广活动。登记之后，在 77 天的推广活动期间，于参与计划的万豪旅享家酒店、度假酒店或目的地完成的每次 2 晚及以上付费住宿将可赚取 2,000 点万豪旅享家奖励积分。此外，在万豪旅享家美高梅精选目的地（“<a href=\"https://www.marriott.com/marriott-brands/mgm-collection/locations.mi\" target=\"_blank\">美高梅精选</a>↗”）完成的每次 2 晚及以上合格付费住宿还可额外赚取 2,000 点万豪旅享家奖励积分。若您希望登记参加此推广活动，请访问 <a href=\"http://www.marriottbonvoy.com.cn/Earn2Ways\">Earn2Ways</a>，或登录您的万豪旅享家账户查看推广活动选项卡。此推广活动期适用于 2024 年 9 月 10 日至 2024 年 11 月 26 日期间完成的合格付费住宿，且仅适用于通过万豪旅享家直接渠道预订的参与万豪旅享家计划的酒店，含美高梅精选酒店。在推广活动期内，对于会员可通过完成 2 晚及以上合格住宿以赚取奖励积分的次数不设限制。仅在推广活动期内登记后完成的合格付费住宿可获享该推广活动的奖励积分。请知悉，住宿时的酒店须已参与万豪旅享家计划，方属于满足推广活动条款规定的合格住宿。一次“住宿”的定义为，以任意符合积分赚取条件的房价（“<a href=\"/loyalty/terms/default.mi#qualifyingratespolicy\">合格房价</a>”）于同一家酒店住宿多个连续房晚，无论登记入住、退房次数多少。奖励兑换住宿（包括“现金 + 积分”、免费住宿奖励或积分兑换）无资格参与本次推广活动。大多数第三方在线零售商提供的房价以及指定旅行代理房价均无资格参与本次推广活动（&quot;<a href=\"/loyalty/terms/default.mi#earn\">不合格房价</a>&quot;）。于万豪旅享家住宅及别墅系列完成的付费住宿有资格参与本次推广活动。于宝格丽酒店、丽思卡尔顿 Yacht Collection、万豪行政公寓、万豪度假会（业主自住周期间）、Grand Residences by Marriott、Marriott Grand Residence Club、喜来登度假俱乐部、威斯汀度假俱乐部、The Ritz-Carlton Club、瑞吉住客俱乐部和豪华精选住客俱乐部完成的住宿无资格参与本次推广活动。每次合格付费住宿中，仅限一家酒店的一间客房计入一位会员的推广活动合格付费住宿。大多数情况下，该住宿将在退房后 10 个工作日内计入会员的账户。在参与万豪旅享家计划的酒店完成的每次 2 晚及以上合格付费住宿被正式计入后，所获享的 2,000 点奖励积分通常会在 5 个工作日内计入会员账户。对于在万豪旅享家住宅及别墅系列完成的付费住宿，奖励积分将在推广活动期结束后至多 6 周内计入账户中。在美高梅精选目的地完成每次 2 晚及以上合格付费住宿后，所获得的额外 2,000 点奖励积分将在推广活动期结束后至多 6 周内计入会员账户。选择赚取里程的会员无资格参与本次推广活动。万豪国际有限公司及其子公司员工，以及所有在万豪特许经营、所有、租赁和管理地点工作的其他员工均有资格参加此推广活动，并可通过合格付费住宿赚取奖励积分。在美高梅度假酒店目的地，宾客须年满 21 岁，并需提供当局签发的带照片有效身份证件。如需了解当前参与万豪旅享家计划的酒店列表，请查看<a href=\"/loyalty/earn/hotels.mi\">万豪旅享家</a>。万豪旅享家计划的所有细则及条款均适用。查看<a href=\"/loyalty/terms/default.mi\">细则及条款</a>，了解更多信息。查看 <a href=\"http://www.marriottbonvoy.com.cn/Earn2Ways\">Earn2Ways</a> 或致电 888-MARRIOTT (888-627-7468) 了解有关完整详情。 </p>"
                                                        ]
                                                    ]
                                                ]
                                            ]
                                        ],
                                        "progressTracked": true,
                                        "ranking": 4596,
                                        "state": [
                                            "__typename": "Lookup",
                                            "code": "U",
                                            "description": "Unregistered"
                                        ]
                                    ]
                                ],
                                [
                                    "__typename": "LoyaltyPromotionEdge",
                                    "node": [
                                        "__typename": "LoyaltyPromotion",
                                        "earningDescription": nil,
                                        "hurdleBalance": 1,
                                        "hurdleAchieved": 0,
                                        "id": "HE24",
                                        "isPropertyPromotion": nil,
                                        "name": "Q1 GLOBAL PROMOTION 2024",
                                        "sourceOfEnrollment": nil,
                                        "autoRegistered": false,
                                        "earnings": [],
                                        "offers": [
                                            [
                                                "__typename": "LoyaltyPromotionOffer",
                                                "id": "HE24A",
                                                "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                                                "hurdle": [
                                                    "__typename": "LoyaltyPromotionHurdle",
                                                    "hurdleType": [
                                                        "__typename": "Lookup",
                                                        "code": "nights",
                                                        "label": nil,
                                                        "description": "Identifies a Night Based Promotion",
                                                        "enumCode": nil
                                                    ],
                                                    "maximumHurdle": 76,
                                                    "startDate": "2024-02-07",
                                                    "endDate": "2025-12-31"
                                                ],
                                                "descriptions": [
                                                    "__typename": "PromotionOfferDescriptions",
                                                    "promotionId": "HE24",
                                                    "offerId": "HE24A",
                                                    "name": "",
                                                    "descriptions": [
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "details",
                                                            "value": "<ul>\r\n<li><strong>立即登记</strong>，2024 年 2 月 13 日至 4 月 29 日期间可赚取。登记截止日期为 2024 年 4 月 15 日。</li>\r\n<li>每个合格付费房晚即可<strong>赚取</strong> 1,000 点奖励积分和 1 个尊贵会籍有效房晚累计，奖励额度不设限制。</li>\r\n<li>获享尊贵会籍有效房晚累计奖励，更快<strong>享受</strong>更高级别的尊贵会籍和专享礼遇。</li>\r\n<li>使用奖励积分可在品质非凡的酒店<strong>兑换</strong>免费住宿。此外，积分还可兑换非凡万豪旅享家 Moments 体验、客房升级等礼遇。</li>\r\n</ul>"
                                                        ],
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "max",
                                                            "value": "奖励积分和尊贵会籍有效房晚累计奖励"
                                                        ],
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "additional.details",
                                                            "value": "<p><strong> 加入万豪旅享家，探索 30 多个酒店品牌和数千个全球目的地。</strong></p>\r\n<p>&nbsp;</p>\r\n<p><img alt=\"万豪旅享家参与酒店品牌\" src=\"https://www.marriott.com/Images/Rewards/promotions/EB22/4_Tiers_Brand_Ribbon-CN.png\" style=\"max-width: 100.0%;\"></p>\r\n<p>&nbsp;</p>"
                                                        ],
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "short",
                                                            "value": "<p><strong>积分有奖励？会籍再升级？立享千分礼遇，万般精彩</strong></p>"
                                                        ],
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "tc",
                                                            "value": "<p>须通过您的万豪旅享家账户进行登记。2024 年 4 月 15 日之前登记参与此次推广活动的万豪旅享家会员，在 76 晚推广活动期间，每个合格付费房晚均可赚取 1,000 点奖励积分，同时每个合格付费房晚可赚取一个尊贵会籍有效房晚累计奖励。此推广活动期适用于 2024 年 2 月 13 日至 2024 年 4 月 29 日期间在参与万豪旅享家计划的酒店完成的合格付费住宿。仅在推广活动期内登记后完成的合格付费住宿，方可获享推广活动礼遇。敬请注意，住宿时的酒店须已参与万豪旅享家计划，方属于满足推广活动条款规定的合格房晚。奖励兑换住宿房晚（包括“现金+积分”、免费住宿奖励或积分兑换）无资格参与推广活动。大多数第三方在线零售商提供的房价以及指定旅行代理房价（“<a href=\"/loyalty/terms/default.mi#qualifyingratespolicy\">不合格房价</a>”），均无资格参与本次推广活动。入住丽思卡尔顿 Yacht Collection、万豪旅享家® Homes &amp; Villas、万豪行政公寓、万豪度假会（业主自住周期间）、Grand Residences by Marriott、Marriott Grand Residence Club、喜来登度假俱乐部、威斯汀度假俱乐部、The Ritz-Carlton Club、瑞吉雅居公寓和豪华精选住客俱乐部无资格获享此次推广活动的奖励积分或尊贵会籍有效房晚累计。每间酒店每晚仅限一间客房累计一位会员的推广活动合格付费房晚。每个合格付费房晚的 1,000 点奖励积分以及每个合格付费房晚的一个尊贵会籍有效房晚累计将在退房后 7 个工作日内计入会员账户，随住宿一起发放。尊贵会籍有效房晚累计将仅计入其发布的相应年份。选择赚取里程的会员无资格参与此推广活动。如需获取目前参与万豪旅享家计划的酒店列表，请访问 <span style=\"word-wrap: break-word;\"><a href=\"/loyalty/earn/hotels.mi\">www.marriott.com.cn/loyalty/earn/hotels.mi</a></span>。万豪旅享家计划的所有细则及条款均适用。请参阅 <span style=\"word-wrap: break-word;\"><a href=\"/loyalty/terms/default.mi\">www.marriott.com.cn/loyalty/terms/default.mi</a></span> 了解更多信息。访问 <span style=\"word-wrap: break-word;\"><a href=\"http://www.marriottbonvoy.com.cn/1000timesyes\">www.marriottbonvoy.com.cn/1000timesyes</a></span> 或拨打 888-MARRIOTT (888-627-7468) 了解有关完整详情。</p>"
                                                        ]
                                                    ]
                                                ]
                                            ]
                                        ],
                                        "progressTracked": true,
                                        "ranking": 4595,
                                        "state": [
                                            "__typename": "Lookup",
                                            "code": "U",
                                            "description": "未注册"
                                        ]
                                    ]
                                ],
                                [
                                    "__typename": "LoyaltyPromotionEdge",
                                    "node": [
                                        "__typename": "LoyaltyPromotion",
                                        "earningDescription": nil,
                                        "hurdleBalance": 1,
                                        "hurdleAchieved": 0,
                                        "id": "FT25",
                                        "isPropertyPromotion": nil,
                                        "name": "Q1 GLOBAL PROMOTION 2025",
                                        "sourceOfEnrollment": nil,
                                        "autoRegistered": false,
                                        "earnings": [
                                            [
                                                "__typename": "LoyaltyPromotionEarning",
                                                "description": "Rewards Points"
                                            ],
                                            [
                                                "__typename": "LoyaltyPromotionEarning",
                                                "description": "Bonus Elite Nights"
                                            ]
                                        ],
                                        "offers": [
                                            [
                                                "__typename": "LoyaltyPromotionOffer",
                                                "id": "FT25A",
                                                "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                                                "hurdle": [
                                                    "__typename": "LoyaltyPromotionHurdle",
                                                    "hurdleType": [
                                                        "__typename": "Lookup",
                                                        "code": "nights",
                                                        "label": nil,
                                                        "description": "夜跨栏发售",
                                                        "enumCode": nil
                                                    ],
                                                    "maximumHurdle": 77,
                                                    "startDate": "2024-09-01",
                                                    "endDate": "2025-04-28"
                                                ],
                                                "descriptions": [
                                                    "__typename": "PromotionOfferDescriptions",
                                                    "promotionId": "FT25",
                                                    "offerId": "FT25A",
                                                    "name": "",
                                                    "descriptions": [
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "details",
                                                            "value": "<ul>\r\n<li>每晚<strong>赚取</strong>1,000点奖励积分和1晚尊贵会籍有效房晚奖励。</li>\r\n<li><strong>登记</strong>时间为即日起至4月14日。</li>\r\n<li>2月11日至4月28日期间的住宿可<strong>赚取</strong>奖励。</li>\r\n<li>赚取尊贵会籍有效房晚累计奖励，前往全球非凡酒店<strong>乐享</strong>更多升级礼遇。</li>\r\n<li><strong>兑换</strong>奖励积分，享受免费住宿、非凡的万豪旅享家Moments体验、客房升级及更多礼遇。</li>\r\n</ul>"
                                                        ],
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "max",
                                                            "value": "不限量奖励积分和尊贵会籍有效房晚累计"
                                                        ],
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "additional.details",
                                                            "value": "<p><strong>探索更多精彩：探索全球非凡品牌。</strong></p>"
                                                        ],
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "short",
                                                            "value": "<p><strong>加速晋升您的会籍，更享每晚奖励积分。</strong></p>"
                                                        ],
                                                        [
                                                            "__typename": "PromotionDescription",
                                                            "key": "tc",
                                                            "value": "<p>须通过您的万豪旅享家账户进行登记。2025年4月14日之前登记参与此次推广活动的万豪旅享家会员，在77晚推广活动期间，每个合格付费房晚均可赚取1,000点奖励积分，同时每个合格付费房晚可赚取1晚尊贵会籍有效房晚累计奖励。此推广活动期适用于在2025年2月11日至2025年4月28日期间完成的合格付费房晚，且仅适用于通过万豪直接渠道和其他合格渠道预订的住宿，这些渠道包括但不限于：万豪官方网站、手机App、参与计划的酒店及客户服务中心。请知悉，所选酒店在住宿时须已参与万豪旅享家计划，方属于满足推广活动条款规定的合格房晚。如需了解更多参与信息，请点击<a href=\"https://help.marriott.com/s/article/Article-37333\" title=\"https://help.marriott.com/s/article/Article-37333\" target=\"_blank\">此处 <img src=\"https://www.marriott.com/Images/HWS_Redesign/external_icon.gif\" alt=\"在其他浏览器标签页中打开\"></a>。在推广活动期内，会员可通过完成合格付费房晚，赚取奖励积分和尊贵会籍有效房晚累计奖励，次数不设限制。仅在推广活动期内登记后完成的合格付费房晚，方可获享该推广活动的奖励积分，和尊贵会籍有效房晚累计奖励。在万豪旅享家住宅及别墅系列完成的合格付费房晚，也符合推广活动奖励条件。对于在万豪旅享家住宅及别墅系列完成的合格付费房晚，奖励积分和尊贵会籍有效房晚累计奖励，将在推广活动期结束后至多6周内记入账户中。奖励兑换住宿房晚（包括“现金+积分”、免费住宿奖励或积分兑换）无资格参与此推广活动。大多数第三方在线零售商的可用房价和特定旅行代理房价不符合参加此推广活动的条件（&quot;<a href=\"/loyalty/terms/default.mi#earn\">不合格房价</a>&quot;）。于宝格丽酒店、丽思卡尔顿Yacht Collection、万豪行政公寓、万豪度假会（业主自住周期间）、Grand Residences by Marriott、Marriott Grand Residence Club、喜来登度假俱乐部、威斯汀度假俱乐部、The Ritz-Carlton Club、瑞吉住客俱乐部和豪华精选住客俱乐部完成的房晚，无资格获享此次推广活动的奖励积分或尊贵会籍有效房晚累计奖励。每家酒店每晚仅限一间客房，可累计一位会员的推广活动合格付费房晚。每次合格付费房晚的1,000点奖励积分，和1晚尊贵会籍有效房晚累计奖励，将在退房后10个工作日内计入会员账户，随住宿一起发放。尊贵会籍有效房晚累计将仅计入其实际产生的年份。选择赚取里程的会员无资格参与此推广活动。万豪国际有限公司及其子公司员工，以及所有在万豪特许经营、自有、租赁和管理地点工作的其他员工，均有资格参加此推广活动，并可通过合格付费房晚赚取奖励积分和尊贵会籍有效房晚累计奖励。如若万豪怀疑存在任何与交易相关的欺诈活动，则万豪保留自行决定阻止、取消、调整或以其他方式拒绝承认与该推广活动相关交易的权利。如需了解当前参与万豪旅享家计划的酒店列表，请查看<a href=\"/loyalty/earn/hotels.mi\" title=\"/loyalty/earn/hotels.mi\">万豪旅享家</a>。万豪旅享家计划的所有细则及条款均适用。查看<a href=\"/loyalty/terms/default.mi\" title=\"/loyalty/terms/default.mi\">细则及条款</a>，了解更多信息。查看<a href=\"http://www.marriottbonvoy.com.cn/FastTrack\" title=\"http://www.marriottbonvoy.com.cn/FastTrack\">加速升级会籍</a>或致电888-MARRIOTT（888-627-7468）了解有关完整详情。</p>"
                                                        ]
                                                    ]
                                                ]
                                            ]
                                        ],
                                        "progressTracked": true,
                                        "ranking": 4594,
                                        "state": [
                                            "__typename": "Lookup",
                                            "code": "U",
                                            "description": "未注册"
                                        ]
                                    ]
                                ],
                                [
                                    "__typename": "LoyaltyPromotionEdge",
                                    "node": [
                                        "__typename": "LoyaltyPromotion",
                                        "earningDescription": nil,
                                        "hurdleBalance": 30,
                                        "hurdleAchieved": 0,
                                        "id": "PRAP",
                                        "isPropertyPromotion": nil,
                                        "name": "PRA TASTE OF PLAT 2012",
                                        "sourceOfEnrollment": nil,
                                        "autoRegistered": false,
                                        "earnings": [
                                            [
                                                "__typename": "LoyaltyPromotionEarning",
                                                "description": "Taste of Elite Platinum"
                                            ]
                                        ],
                                        "offers": [
                                            [
                                                "__typename": "LoyaltyPromotionOffer",
                                                "id": "PRAPA",
                                                "name": "TASTE/ELITE PLAT",
                                                "hurdle": [
                                                    "__typename": "LoyaltyPromotionHurdle",
                                                    "hurdleType": [
                                                        "__typename": "Lookup",
                                                        "code": "nights",
                                                        "label": nil,
                                                        "description": "夜跨栏发售",
                                                        "enumCode": nil
                                                    ],
                                                    "maximumHurdle": 30,
                                                    "startDate": "2012-08-01",
                                                    "endDate": "2050-01-01"
                                                ],
                                                "descriptions": [
                                                    "__typename": "PromotionOfferDescriptions",
                                                    "promotionId": "PRAP",
                                                    "offerId": "PRAPA",
                                                    "name": "",
                                                    "descriptions": []
                                                ]
                                            ]
                                        ],
                                        "progressTracked": true,
                                        "ranking": 4044,
                                        "state": [
                                            "__typename": "Lookup",
                                            "code": "U",
                                            "description": "未注册"
                                        ]
                                    ]
                                ]
                            ],
                            "total": 5
                        ],
                        "rewardsSummary": [
                            "__typename": "RewardsSummary",
                            "yearly": [
                                [
                                    "__typename": "RewardYearlySummary",
                                    "nonStayNights": 0,
                                    "nonStayNightsDetails": [
                                        [
                                            "__typename": "RewardYearlyNonStayNightDetail",
                                            "code": "Promotion",
                                            "description": "推广活动",
                                            "subtotal": 0
                                        ],
                                        [
                                            "__typename": "RewardYearlyNonStayNightDetail",
                                            "code": "Visa",
                                            "description": "“万豪礼赏”信用卡",
                                            "subtotal": 0
                                        ],
                                        [
                                            "__typename": "RewardYearlyNonStayNightDetail",
                                            "code": "Rwd Event",
                                            "description": "万豪活动礼赏",
                                            "subtotal": 0
                                        ]
                                    ],
                                    "paidNights": 4,
                                    "stayNights": 4,
                                    "totalNights": 4,
                                    "totalRevenue": 2579,
                                    "redemptionNights": 0,
                                    "year": 2025
                                ]
                            ]
                        ],
                        "programPartners": [
                            "__typename": "ProgramPartners",
                            "associations": nil,
                            "coBrands": nil,
                            "href": nil,
                            "id": nil,
                            "links": nil,
                            "relationshipList": [
                                "__typename": "ProgramPartnerRelationshipList",
                                "relationships": []
                            ]
                        ]
                    ],
                    "profile": [
                        "__typename": "CustomerProfile",
                        "name": [
                            "__typename": "CustomerName",
                            "fullName": "TATYANA HERMANN",
                            "givenName": "TATYANA",
                            "surname": "HERMANN"
                        ],
                        "localizedName": nil,
                        "localizedLanguage": nil,
                        "birthday": nil,
                        "gender": nil,
                        "preferredLanguage": [
                            "__typename": "Lookup",
                            "code": "en",
                            "description": "英语"
                        ]
                    ],
                    "featuresByGroup": [
                            "__typename": "CustomerFeatures",
                            "ancillaryFeatures": [
                              [
                                "__typename": "CustomerFeature",
                                "feature": [
                                  "__typename": "CustomerFeatureLookup",
                                  "code": "wedding-anniversary"
                                ],
                                "value": nil
                              ],
                              [
                                "__typename": "CustomerFeature",
                                "feature": [
                                  "__typename": "CustomerFeatureLookup",
                                  "code": "wedding-anniversary-notes"
                                ],
                                "value": nil
                              ]
                            ],
                            "privacyConsentFeatures": [
                              [
                                "__typename": "CustomerFeature",
                                "feature": [
                                  "__typename": "CustomerFeatureLookup",
                                  "code": "permission-to-sell-data-ccpa"
                                ],
                                "value": "Y"
                              ],
                              [
                                "__typename": "CustomerFeature",
                                "feature": [
                                  "__typename": "CustomerFeatureLookup",
                                  "code": "initial-consent-date"
                                ],
                                "value": nil
                              ],
                              [
                                "__typename": "CustomerFeature",
                                "feature": [
                                  "__typename": "CustomerFeatureLookup",
                                  "code": "initial-consent-date-country"
                                ],
                                "value": nil
                              ],
                              [
                                "__typename": "CustomerFeature",
                                "feature": [
                                  "__typename": "CustomerFeatureLookup",
                                  "code": "core-required-consent"
                                ],
                                "value": nil
                              ],
                              [
                                "__typename": "CustomerFeature",
                                "feature": [
                                  "__typename": "CustomerFeatureLookup",
                                  "code": "core-required-consent-country"
                                ],
                                "value": nil
                              ],
                              [
                                "__typename": "CustomerFeature",
                                "feature": [
                                  "__typename": "CustomerFeatureLookup",
                                  "code": "personalized-marketing-consent"
                                ],
                                "value": nil
                              ],
                              [
                                "__typename": "CustomerFeature",
                                "feature": [
                                  "__typename": "CustomerFeatureLookup",
                                  "code": "personalized-marketing-consent-country"
                                ],
                                "value": nil
                              ],
                              [
                                "__typename": "CustomerFeature",
                                "feature": [
                                  "__typename": "CustomerFeatureLookup",
                                  "code": "allow_targeted_advertising"
                                ],
                                "value": "Y"
                              ],
                              [
                                "__typename": "CustomerFeature",
                                "feature": [
                                  "__typename": "CustomerFeatureLookup",
                                  "code": "mi-profile-uoo"
                                ],
                                "value": nil
                              ]
                            ]
                          ],
                    "contactInformation": [
                        "__typename": "CustomerContactInformation",
                        "phones": [
                            [
                                "__typename": "CustomerPhone",
                                "country": [
                                    "__typename": "Lookup",
                                    "code": "US",
                                    "description": "USA",
                                    "enumCode": nil,
                                    "label": nil
                                ],
                                "type": [
                                    "__typename": "Lookup",
                                    "code": "BT",
                                    "description": "Business",
                                    "enumCode": nil,
                                    "label": nil
                                ],
                                "number": "1363061490"
                            ]
                        ],
                        "emails": [
                            [
                                "__typename": "CustomerEmailAddress",
                                "address": "TATYANA.HERMANN2025-03-12052254@YOPMAIL.COM",
                                "primary": true,
                                "suspendEmailCommunications": false
                            ]
                        ],
                        "addresses": [
                            [
                                "__typename": "CustomerAddress",
                                "type": "BUSINESS",
                                "primary": true,
                                "isMailable": true,
                                "address": [
                                    "__typename": "CustomerAddressDetails",
                                    "line1": "44595 KOCH HILLS",
                                    "line2": nil,
                                    "city": "BETHESDA",
                                    "stateProvince": "MD",
                                    "country": [
                                        "__typename": "Lookup",
                                        "code": "US",
                                        "description": "USA",
                                        "enumCode": nil,
                                        "label": nil
                                    ],
                                    "postalCode": "90032"
                                ]
                            ]
                        ]
                    ],
                    "communicationOptions": [],
                    "subscriptions": []
                ]
            ]
        ]
    }
}
