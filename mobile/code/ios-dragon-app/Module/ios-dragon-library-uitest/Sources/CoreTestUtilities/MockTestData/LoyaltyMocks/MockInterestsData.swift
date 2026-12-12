//
//  MockInterestsData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 7/21/25.
//

import Foundation

public struct MockInterestsData {
    public static func staysFeatureStub(for scenario: InterestScenario)
        -> [String: Any]
    {

        return [
            "data": [
                "customer": [
                    "__typename": "Customer",
                    "id": "5D1D684C4A15C61D0D154F106B9EE3195.U1",
                    "featuresByGroup": [
                        "__typename": "CustomerFeatures",
                        "ancillaryFeatures": [],
                        "preferencesFeatures": scenario.buildInterests(),
                    ],
                ]
            ]
        ]
    }

    public static func mutateFeatures(
        ancillary: AncillaryScenario? = nil,
        scenario: InterestScenario? = nil
    )
        -> [String: Any]
    {
        return [
            "data": [
                "addCustomerFeatures": [
                    "__typename": "AddCustomerFeaturesResponse",
                    "customer": [
                        "__typename": "Customer",
                        "id": "5D1D684C4A15C61D0D154F106B9EE3195.U1",
                        "featuresByGroup": [
                            "__typename": "CustomerFeatures",
                            "ancillaryFeatures": ancillary?
                                .buildAncillaryGroup() ?? [],
                            "preferencesFeatures": scenario?.buildInterests()
                                ?? [],
                        ],
                    ],
                    "status": [
                        [
                            "__typename": "ResponseSuccess",
                            "code": "SUCCESS",
                            "httpStatus": 200,
                            "errors": nil,
                            "warnings": nil,
                        ]
                    ],
                ]
            ]
        ]
    }

    public static func staysFeature() -> [String: Any] {
        return [
            "data": [
                "customer": [
                    "__typename": "Customer",
                    "id": "5D1D684C4A15C61D0D154F106B9EE3195.U1",
                    "featuresByGroup": [
                        "__typename": "CustomerFeatures",
                        "preferencesFeatures": [
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "提醒",
                                    "code": "alerts",
                                    "enumCode": "ALERTS",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "账单寄送偏好",
                                    "code": "billing-preference",
                                    "enumCode": "BILLING_PREFERENCE",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "尊贵会员礼遇选项",
                                    "code": "elite-benefit-choice",
                                    "enumCode": "ELITE_BENEFIT_CHOICE",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "果岭",
                                    "code": "green",
                                    "enumCode": "GREEN",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "客房详情",
                                    "code": "room-details",
                                    "enumCode": "ROOM_DETAILS",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "健身",
                                    "code": "fitness",
                                    "enumCode": "FITNESS",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "管家夜床服务",
                                    "code": "turndown-service",
                                    "enumCode": "TURNDOWN_SERVICE",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "随叫随到项目",
                                    "code": "on-call-items",
                                    "enumCode": "ON_CALL_ITEMS",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "其他通知",
                                    "code": "other-alerts",
                                    "enumCode": "OTHER_ALERTS",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "酒精饮料",
                                    "code": "beverage-alcoholic",
                                    "enumCode": "BEVERAGE_ALCOHOLIC",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "无酒精饮料",
                                    "code": "beverage-non-alcoholic",
                                    "enumCode": "BEVERAGE_NON_ALCOHOLIC",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "食品",
                                    "code": "food",
                                    "enumCode": "FOOD",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "兴趣与爱好值列表",
                                    "code": "interests-and-hobbies-lov",
                                    "enumCode": "INTERESTS_AND_HOBBIES_LOV",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "兴趣与爱好说明",
                                    "code": "interests-and-hobbies-desc",
                                    "enumCode": "INTERESTS_AND_HOBBIES_DESC",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "酒精饮料值列表",
                                    "code": "beverage-alcoholic-lov",
                                    "enumCode": "BEVERAGE_ALCOHOLIC_LOV",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "酒精饮料说明",
                                    "code": "beverage-alcoholic-desc",
                                    "enumCode": "BEVERAGE_ALCOHOLIC_DESC",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "健身值列表",
                                    "code": "fitness-lov",
                                    "enumCode": "FITNESS_LOV",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "健身说明",
                                    "code": "fitness-desc",
                                    "enumCode": "FITNESS_DESC",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "无酒精饮料值列表",
                                    "code": "beverage-non-alcoholic-lov",
                                    "enumCode": "BEVERAGE_NON_ALCOHOLIC_LOV",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "无酒精饮料说明",
                                    "code": "beverage-non-alcoholic-desc",
                                    "enumCode": "BEVERAGE_NON_ALCOHOLIC_DESC",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "食品值列表",
                                    "code": "food-lov",
                                    "enumCode": "FOOD_LOV",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "食品说明",
                                    "code": "food-desc",
                                    "enumCode": "FOOD_DESC",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "高尔夫值列表",
                                    "code": "golf-lov",
                                    "enumCode": "GOLF_LOV",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "高尔夫说明",
                                    "code": "golf-desc",
                                    "enumCode": "GOLF_DESC",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "服务与设施值列表",
                                    "code": "services-and-amenities-lov",
                                    "enumCode": "SERVICES_AND_AMENITIES_LOV",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "水疗中心值列表",
                                    "code": "spa-lov",
                                    "enumCode": "SPA_LOV",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "水疗中心说明",
                                    "code": "spa-desc",
                                    "enumCode": "SPA_DESC",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "运动队",
                                    "code": "sports-teams",
                                    "enumCode": "SPORTS_TEAMS",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "Mystique 已迁移备注",
                                    "code": "mystique-migrated-remarks",
                                    "enumCode": "MYSTIQUE_MIGRATED_REMARKS",
                                ],
                                "value": nil,
                            ],
                            [
                                "__typename": "CustomerFeature",
                                "feature": [
                                    "__typename": "CustomerFeatureLookup",
                                    "description": "已退订个性化选择",
                                    "code": "opted-out-personalization",
                                    "enumCode": "OPTED_OUT_PERSONALIZATION",
                                ],
                                "value": "N",
                            ],
                        ],
                    ],
                ]
            ]
        ]

    }

    public static func lookUpsByType() -> [String: Any] {
        return [
            "data": [
                "lookupsByTypes": [
                    [
                        "__typename": "Lookups",
                        "label": "Activities_options_list_gpc8",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "BCH",
                                "description": nil,
                                "enumCode": "BCH",
                                "label": "海滩/水上运动",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "COOK",
                                "description": nil,
                                "enumCode": "COOK",
                                "label": "烹饪",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "KIDACT",
                                "description": nil,
                                "enumCode": "KIDACT",
                                "label": "儿童活动",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "MUSIC",
                                "description": nil,
                                "enumCode": "MUSIC",
                                "label": "现场音乐/音乐会",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "CULTR",
                                "description": nil,
                                "enumCode": "CULTR",
                                "label": "当地文化/短途旅行",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "WNTRACT",
                                "description": nil,
                                "enumCode": "WNTRACT",
                                "label": "山地/冬季运动",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NATR",
                                "description": nil,
                                "enumCode": "NATR",
                                "label": "自然与野生动植物",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "SHOP",
                                "description": nil,
                                "enumCode": "SHOP",
                                "label": "购物",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "SPORT",
                                "description": nil,
                                "enumCode": "SPORT",
                                "label": "观看体育赛事",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "THTR",
                                "description": nil,
                                "enumCode": "THTR",
                                "label": "剧院和精美艺术品",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "WINEBEER",
                                "description": nil,
                                "enumCode": "WINEBEER",
                                "label": "葡萄酒/啤酒爱好者",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Fitness_options_list_gpc8",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "AROBCS",
                                "description": nil,
                                "enumCode": "AROBCS",
                                "label": "有氧运动",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "CYCL",
                                "description": nil,
                                "enumCode": "CYCL",
                                "label": "骑车",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "HIKWLK",
                                "description": nil,
                                "enumCode": "HIKWLK",
                                "label": "远足/散步",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "RUN",
                                "description": nil,
                                "enumCode": "RUN",
                                "label": "跑步",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "WGTLFT",
                                "description": nil,
                                "enumCode": "WGTLFT",
                                "label": "力量训练",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "SWIM",
                                "description": nil,
                                "enumCode": "SWIM",
                                "label": "游泳",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "TENS",
                                "description": nil,
                                "enumCode": "TENS",
                                "label": "网球",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "YOGPIL",
                                "description": nil,
                                "enumCode": "YOGPIL",
                                "label": "瑜伽/普拉提",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Food_preferences_options_list_gpc8",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "APPTZR",
                                "description": nil,
                                "enumCode": "APPTZR",
                                "label": "开胃菜",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "BRKFAST",
                                "description": nil,
                                "enumCode": "BRKFAST",
                                "label": "早餐食品",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "CANDY",
                                "description": nil,
                                "enumCode": "CANDY",
                                "label": "糖果",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "CHCLTE",
                                "description": nil,
                                "enumCode": "CHCLTE",
                                "label": "巧克力",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "FRUIT",
                                "description": nil,
                                "enumCode": "FRUIT",
                                "label": "水果",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "SNKBAR",
                                "description": nil,
                                "enumCode": "SNKBAR",
                                "label": "格兰诺拉/健康燕麦棒",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NODLDISH",
                                "description": nil,
                                "enumCode": "NODLDISH",
                                "label": "面类",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "PASTA",
                                "description": nil,
                                "enumCode": "PASTA",
                                "label": "意大利面食",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "PIZZA",
                                "description": nil,
                                "enumCode": "PIZZA",
                                "label": "披萨",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "RICEDISH",
                                "description": nil,
                                "enumCode": "RICEDISH",
                                "label": "米饭",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "SNDWCH",
                                "description": nil,
                                "enumCode": "SNDWCH",
                                "label": "三明治",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "FRZNTRET",
                                "description": nil,
                                "enumCode": "FRZNTRET",
                                "label": "小吃 - 冰爽",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "SLTYSNAK",
                                "description": nil,
                                "enumCode": "SLTYSNAK",
                                "label": "小吃 - 咸点",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "SWTSNAK",
                                "description": nil,
                                "enumCode": "SWTSNAK",
                                "label": "小吃 - 甜点",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "YOGRT",
                                "description": nil,
                                "enumCode": "YOGRT",
                                "label": "酸奶",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Dietary_alert_list_gpc8",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "AGLUFRE",
                                "description": nil,
                                "enumCode": "AGLUFRE",
                                "label": "无麸质",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "KOSHAL",
                                "description": nil,
                                "enumCode": "KOSHAL",
                                "label": "犹太/清真食品",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "LOWFAT",
                                "description": nil,
                                "enumCode": "LOWFAT",
                                "label": "低脂",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "LOWSODM",
                                "description": nil,
                                "enumCode": "LOWSODM",
                                "label": "低盐份",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "LOWSUGR",
                                "description": nil,
                                "enumCode": "LOWSUGR",
                                "label": "低糖",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NOALCH",
                                "description": nil,
                                "enumCode": "NOALCH",
                                "label": "不含酒精",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NOBEEF",
                                "description": nil,
                                "enumCode": "NOBEEF",
                                "label": "不含牛肉",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NODAIRY",
                                "description": nil,
                                "enumCode": "NODAIRY",
                                "label": "不含乳制品",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NOEGGS",
                                "description": nil,
                                "enumCode": "NOEGGS",
                                "label": "不含鸡蛋",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NOFISH",
                                "description": nil,
                                "enumCode": "NOFISH",
                                "label": "不含鱼",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NONUT",
                                "description": nil,
                                "enumCode": "NONUT",
                                "label": "不含坚果",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NOPEANUT",
                                "description": nil,
                                "enumCode": "NOPEANUT",
                                "label": "不含花生",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NOPORK",
                                "description": nil,
                                "enumCode": "NOPORK",
                                "label": "不含猪肉",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NOSHLFSH",
                                "description": nil,
                                "enumCode": "NOSHLFSH",
                                "label": "不含贝类",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NOSOY",
                                "description": nil,
                                "enumCode": "NOSOY",
                                "label": "不含豆制品",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NOWHEAT",
                                "description": nil,
                                "enumCode": "NOWHEAT",
                                "label": "不含小麦",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "AVEGAN",
                                "description": nil,
                                "enumCode": "AVEGAN",
                                "label": "严格素食",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "AVEGTRN",
                                "description": nil,
                                "enumCode": "AVEGTRN",
                                "label": "普通素食",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Bevarage_alcohol_options_list_gpc8",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "BEER",
                                "description": nil,
                                "enumCode": "BEER",
                                "label": "啤酒",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "BORBN",
                                "description": nil,
                                "enumCode": "BORBN",
                                "label": "波旁威士忌",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "COGNBRDY",
                                "description": nil,
                                "enumCode": "COGNBRDY",
                                "label": "科尼亚克白兰地/白兰地",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "GIN",
                                "description": nil,
                                "enumCode": "GIN",
                                "label": "杜松子酒",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NONALBEER",
                                "description": nil,
                                "enumCode": "NONALBEER",
                                "label": "无酒精饮品 - 啤酒",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NONALMCKTL",
                                "description": nil,
                                "enumCode": "NONALMCKTL",
                                "label": "无酒精饮品 - 无酒精鸡尾酒",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "RUM",
                                "description": nil,
                                "enumCode": "RUM",
                                "label": "朗姆酒",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "SCOTCH",
                                "description": nil,
                                "enumCode": "SCOTCH",
                                "label": "苏格兰威士忌",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "TEQLA",
                                "description": nil,
                                "enumCode": "TEQLA",
                                "label": "龙舌兰酒",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "VODKA",
                                "description": nil,
                                "enumCode": "VODKA",
                                "label": "伏特加",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "WHSKY",
                                "description": nil,
                                "enumCode": "WHSKY",
                                "label": "威士忌",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "REDWNE",
                                "description": nil,
                                "enumCode": "REDWNE",
                                "label": "葡萄酒 - 红葡萄酒",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "ROSEWNE",
                                "description": nil,
                                "enumCode": "ROSEWNE",
                                "label": "葡萄酒 - 桃红葡萄酒",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "CHMPSPRK",
                                "description": nil,
                                "enumCode": "CHMPSPRK",
                                "label": "葡萄酒 - 起泡酒",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "WHTWNE",
                                "description": nil,
                                "enumCode": "WHTWNE",
                                "label": "葡萄酒 - 白葡萄酒",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Beverage_non_alcohol_list_gpc8",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "COFDECAF",
                                "description": nil,
                                "enumCode": "COFDECAF",
                                "label": "咖啡 - 无咖啡因",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "COFFEE",
                                "description": nil,
                                "enumCode": "COFFEE",
                                "label": "咖啡 - 常规",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "COFSPCLTY",
                                "description": nil,
                                "enumCode": "COFSPCLTY",
                                "label": "咖啡 - 精品",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "ENRGYDRK",
                                "description": nil,
                                "enumCode": "ENRGYDRK",
                                "label": "能量饮料",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "JUICE",
                                "description": nil,
                                "enumCode": "JUICE",
                                "label": "果汁",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "MILK",
                                "description": nil,
                                "enumCode": "MILK",
                                "label": "牛奶",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NONDAIRYMLK",
                                "description": nil,
                                "enumCode": "NONDAIRYMLK",
                                "label": "奶类饮品 - 不含乳制品",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "SMOOTH",
                                "description": nil,
                                "enumCode": "SMOOTH",
                                "label": "奶昔",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "SODADIET",
                                "description": nil,
                                "enumCode": "SODADIET",
                                "label": "苏打水 - 低糖",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "SODAGGRALE",
                                "description": nil,
                                "enumCode": "SODAGGRALE",
                                "label": "苏打水 - 姜汁",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "SODAOTHR",
                                "description": nil,
                                "enumCode": "SODAOTHR",
                                "label": "苏打水 - 其他",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "SODACOLA",
                                "description": nil,
                                "enumCode": "SODACOLA",
                                "label": "苏打水 - 常规",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "TEA",
                                "description": nil,
                                "enumCode": "TEA",
                                "label": "茶",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "TEADECAF",
                                "description": nil,
                                "enumCode": "TEADECAF",
                                "label": "茶 - 无咖啡因",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "WATER",
                                "description": nil,
                                "enumCode": "WATER",
                                "label": "水 - 常规",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "WATERSPEC",
                                "description": nil,
                                "enumCode": "WATERSPEC",
                                "label": "水 - 气泡水",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Folio_options_list",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "EML",
                                "description": nil,
                                "enumCode": "EML",
                                "label": "电子邮箱",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "PRT",
                                "description": nil,
                                "enumCode": "PRT",
                                "label": "打印（请至前台）",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "FAP",
                                "description": nil,
                                "enumCode": "FAP",
                                "label": "发票",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Golf_interest_options_list_gpc8",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "ENTHU",
                                "description": nil,
                                "enumCode": "ENTHU",
                                "label": "热衷",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "CASUAL",
                                "description": nil,
                                "enumCode": "CASUAL",
                                "label": "一般",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NOINTR",
                                "description": nil,
                                "enumCode": "NOINTR",
                                "label": "不感兴趣",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Spa_interest_options_list_gpc8",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "ENTHU",
                                "description": nil,
                                "enumCode": "ENTHU",
                                "label": "热衷",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "CASUAL",
                                "description": nil,
                                "enumCode": "CASUAL",
                                "label": "一般",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NOINTR",
                                "description": nil,
                                "enumCode": "NOINTR",
                                "label": "不感兴趣",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Contact Options",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "EML",
                                "description": nil,
                                "enumCode": "EML",
                                "label": "电子邮箱",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "PH",
                                "description": nil,
                                "enumCode": "PH",
                                "label": "电话",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "BOTH",
                                "description": nil,
                                "enumCode": "BOTH",
                                "label": "二者兼有",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NC",
                                "description": nil,
                                "enumCode": "NC",
                                "label": "不要联系我",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Contact Time Options",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "MOR",
                                "description": nil,
                                "enumCode": "MOR",
                                "label": "上午",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "AFT",
                                "description": nil,
                                "enumCode": "AFT",
                                "label": "下午",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "EVE",
                                "description": nil,
                                "enumCode": "EVE",
                                "label": "晚间",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Industry_occupation_list",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "AFS",
                                "description": nil,
                                "enumCode": "AFS",
                                "label": "食宿服务",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "AGR",
                                "description": nil,
                                "enumCode": "AGR",
                                "label": "农业、林业、渔业和狩猎",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "AER",
                                "description": nil,
                                "enumCode": "AER",
                                "label": "艺术、娱乐和休闲",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "AVV",
                                "description": nil,
                                "enumCode": "AVV",
                                "label": "航空",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "BA",
                                "description": nil,
                                "enumCode": "BA",
                                "label": "商业与管理",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "CON",
                                "description": nil,
                                "enumCode": "CON",
                                "label": "施工",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "EDU",
                                "description": nil,
                                "enumCode": "EDU",
                                "label": "教育服务",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "FIN",
                                "description": nil,
                                "enumCode": "FIN",
                                "label": "金融与保险",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "HLT",
                                "description": nil,
                                "enumCode": "HLT",
                                "label": "医疗保健",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "HSP",
                                "description": nil,
                                "enumCode": "HSP",
                                "label": "酒店业",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "TEK",
                                "description": nil,
                                "enumCode": "TEK",
                                "label": "技术",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "IT",
                                "description": nil,
                                "enumCode": "IT",
                                "label": "IT 咨询",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "MFG",
                                "description": nil,
                                "enumCode": "MFG",
                                "label": "制造业",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "MGM",
                                "description": nil,
                                "enumCode": "MGM",
                                "label": "管理咨询",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "RERL",
                                "description": nil,
                                "enumCode": "RERL",
                                "label": "房地产与租赁",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "TW",
                                "description": nil,
                                "enumCode": "TW",
                                "label": "交通与仓储",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "WS",
                                "description": nil,
                                "enumCode": "WS",
                                "label": "批发/零售",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "OTHER",
                                "description": nil,
                                "enumCode": "OTHER",
                                "label": "其他",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Music Options",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "CL",
                                "description": nil,
                                "enumCode": "CL",
                                "label": "古典舞",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "CNT",
                                "description": nil,
                                "enumCode": "CNT",
                                "label": "国家/地区",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "HH",
                                "description": nil,
                                "enumCode": "HH",
                                "label": "街舞",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "JZ",
                                "description": nil,
                                "enumCode": "JZ",
                                "label": "爵士舞",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "LT",
                                "description": nil,
                                "enumCode": "LT",
                                "label": "拉丁舞",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "POP",
                                "description": nil,
                                "enumCode": "POP",
                                "label": "流行音乐",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "RNB",
                                "description": nil,
                                "enumCode": "RNB",
                                "label": "节奏蓝调",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "RK",
                                "description": nil,
                                "enumCode": "RK",
                                "label": "摇滚乐",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Pet_options_list",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "Y",
                                "description": nil,
                                "enumCode": "Y",
                                "label": "是",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "N",
                                "description": nil,
                                "enumCode": "N",
                                "label": "否",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NA",
                                "description": nil,
                                "enumCode": "NA",
                                "label": "有时",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Pet_type_list",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "DOG",
                                "description": nil,
                                "enumCode": "DOG",
                                "label": "宠物狗",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "CAT",
                                "description": nil,
                                "enumCode": "CAT",
                                "label": "宠物猫",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "OTHER",
                                "description": nil,
                                "enumCode": "OTHER",
                                "label": "其他",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Other Events",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "AS",
                                "description": nil,
                                "enumCode": "AS",
                                "label": "颁奖典礼",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "DN",
                                "description": nil,
                                "enumCode": "DN",
                                "label": "餐饮活动",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "FA",
                                "description": nil,
                                "enumCode": "FA",
                                "label": "时装秀",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NT",
                                "description": nil,
                                "enumCode": "NT",
                                "label": "交流会",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "Sports List",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "BSB",
                                "description": nil,
                                "enumCode": "BSB",
                                "label": "棒球",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "BKB",
                                "description": nil,
                                "enumCode": "BKB",
                                "label": "篮球",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "CRIC",
                                "description": nil,
                                "enumCode": "CRIC",
                                "label": "板球",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "GF",
                                "description": nil,
                                "enumCode": "GF",
                                "label": "高尔夫",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "HOC",
                                "description": nil,
                                "enumCode": "HOC",
                                "label": "冰球",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "RAC",
                                "description": nil,
                                "enumCode": "RAC",
                                "label": "赛车",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "RB",
                                "description": nil,
                                "enumCode": "RB",
                                "label": "橄榄球",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "SOC",
                                "description": nil,
                                "enumCode": "SOC",
                                "label": "足球",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "TEN",
                                "description": nil,
                                "enumCode": "TEN",
                                "label": "网球",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "FB",
                                "description": nil,
                                "enumCode": "FB",
                                "label": "美式足球",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "枕头类型",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "F2",
                                "description": "太空枕",
                                "enumCode": "F2",
                                "label": "太空枕",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "Y2",
                                "description": "额外的太空枕",
                                "enumCode": "Y2",
                                "label": "额外的太空枕",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "V9",
                                "description": "额外的羽绒枕",
                                "enumCode": "V9",
                                "label": "额外的羽绒枕",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NP",
                                "description": "无特别偏好",
                                "enumCode": "NP",
                                "label": "无特别偏好（羽绒枕标准）",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "客房设施类型",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "R1",
                                "description": "折叠床",
                                "enumCode": "R1",
                                "label": "折叠床",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "C2",
                                "description": "婴儿床",
                                "enumCode": "C2",
                                "label": "婴儿床",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "B5",
                                "description": "无羽绒客房",
                                "enumCode": "B5",
                                "label": "无羽绒",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "R4",
                                "description": "冰箱",
                                "enumCode": "R4",
                                "label": "冰箱",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "E6",
                                "description": "额外毛巾",
                                "enumCode": "E6",
                                "label": "额外毛巾",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "无障碍设施",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "A5",
                                "description": "无障碍客房（浴缸）",
                                "enumCode": "A5",
                                "label": "可供轮椅通行的客房",
                            ]
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "位置类型",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "H1",
                                "description": "高层",
                                "enumCode": "H1",
                                "label": "高层",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "L2",
                                "description": "低层",
                                "enumCode": "L2",
                                "label": "低层",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "N1",
                                "description": "靠近电梯",
                                "enumCode": "N1",
                                "label": "靠近电梯",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NP",
                                "description": "无特别偏好",
                                "enumCode": "NP",
                                "label": "无特别偏好",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "睡床类型",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "K1",
                                "description": "特大床",
                                "enumCode": "K1",
                                "label": "特大床/大床",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "D4",
                                "description": "2 张双人床",
                                "enumCode": "D4",
                                "label": "2 张双人床",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NP",
                                "description": "无特别偏好",
                                "enumCode": "NP",
                                "label": "无特别偏好",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "吸烟类型",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "N3",
                                "description": "无烟",
                                "enumCode": "N3",
                                "label": "无烟",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "S7",
                                "description": "可吸烟",
                                "enumCode": "S7",
                                "label": "可吸烟",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NP",
                                "description": "无特别偏好",
                                "enumCode": "NP",
                                "label": "无特别偏好",
                            ],
                        ],
                    ],
                    [
                        "__typename": "Lookups",
                        "label": "客房偏好优先级类型",
                        "lookups": [
                            [
                                "__typename": "Lookup",
                                "code": "SM",
                                "description": "客房类型",
                                "enumCode": "SM",
                                "label": "客房类型",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "BT",
                                "description": "睡床类型",
                                "enumCode": "BT",
                                "label": "睡床类型",
                            ],
                            [
                                "__typename": "Lookup",
                                "code": "NP",
                                "description": "无特别偏好",
                                "enumCode": "NP",
                                "label": "无特别偏好",
                            ],
                        ],
                    ],
                ]
            ]
        ]
    }

    public static func guestRoomPreferences() -> [String: Any] {
        return [
            "data": [
                "customer": [
                    "__typename": "Customer",
                    "revisionToken":
                        "UlNWUEY9MCxQUlNOTD0yLFJFVkVOVUU9MCxSQUNDVD0wLFBIT05FPTAsRUxJVEVOSUdIVFM9MCxNUktUPTAsTEVWRUw9MSxFTUFJTD0xLENVUlI9MCxOQU1FPTEsQUREUj0xLEFTU09DPTAsUlBQR009MSxFWFBJUj0wLERVQUxDVVJSPTAsQUZGST0wLEVMTklHSFQ9MCxOSUdIVFM9MCxSRVFTVD0wLENNTU5PMj0x",
                    "preferences": [
                        "__typename": "CustomerPreferences",
                        "roomPreferencePriority": nil,
                        "preferences": [],
                    ],
                ]
            ]
        ]
    }

    public static func communicationPreferences() -> [String: Any] {
        return [
            "data": [
              "customer": [
                "__typename": "Customer",
                "id": "68C82F9FE7623871CCA4C214E887FB853.U1",
                "revisionToken": "UlNWUEY9MCxQUlNOTD0yLFJFVkVOVUU9MCxSQUNDVD0wLFBIT05FPTAsRUxJVEVOSUdIVFM9MCxNUktUPTAsTEVWRUw9MSxFTUFJTD0xMyxDVVJSPTAsTkFNRT01LEFERFI9MTMsQVNTT0M9MCxSUFBHTT0xLEVYUElSPTAsRFVBTENVUlI9MCxBRkZJPTAsRUxOSUdIVD0wLE5JR0hUUz0wLFJFUVNUPTAsQ01NTk8yPTE=",
                "profile": [
                  "__typename": "CustomerProfile",
                  "preferredLanguage": [
                    "__typename": "Lookup",
                    "code": "en",
                    "label": nil
                  ]
                ],
                "communicationOptions": [
                  [
                    "__typename": "CustomerCommunicationOption",
                    "type": [
                      "__typename": "Lookup",
                      "label": nil,
                      "code": "RSRCH"
                    ],
                    "subscribed": true,
                    "method": [
                      "__typename": "Lookup",
                      "label": nil,
                      "code": "ALL"
                    ]
                  ],
                  [
                    "__typename": "CustomerCommunicationOption",
                    "type": [
                      "__typename": "Lookup",
                      "label": nil,
                      "code": "PRGRM"
                    ],
                    "subscribed": false,
                    "method": [
                      "__typename": "Lookup",
                      "label": nil,
                      "code": "EML"
                    ]
                  ],
                  [
                    "__typename": "CustomerCommunicationOption",
                    "type": [
                      "__typename": "Lookup",
                      "label": nil,
                      "code": "PRTNR"
                    ],
                    "subscribed": true,
                    "method": [
                      "__typename": "Lookup",
                      "label": nil,
                      "code": "EML"
                    ]
                  ],
                  [
                    "__typename": "CustomerCommunicationOption",
                    "type": [
                      "__typename": "Lookup",
                      "label": nil,
                      "code": "SRVY"
                    ],
                    "subscribed": true,
                    "method": [
                      "__typename": "Lookup",
                      "label": nil,
                      "code": "EML"
                    ]
                  ],
                  [
                    "__typename": "CustomerCommunicationOption",
                    "type": [
                      "__typename": "Lookup",
                      "label": nil,
                      "code": "GNRL"
                    ],
                    "subscribed": true,
                    "method": [
                      "__typename": "Lookup",
                      "label": nil,
                      "code": "POST"
                    ]
                  ],
                  [
                    "__typename": "CustomerCommunicationOption",
                    "type": [
                      "__typename": "Lookup",
                      "label": nil,
                      "code": "MRKT"
                    ],
                    "subscribed": false,
                    "method": [
                      "__typename": "Lookup",
                      "label": nil,
                      "code": "SMS"
                    ]
                  ],
                  [
                    "__typename": "CustomerCommunicationOption",
                    "type": [
                      "__typename": "Lookup",
                      "label": nil,
                      "code": "TRNS"
                    ],
                    "subscribed": false,
                    "method": [
                      "__typename": "Lookup",
                      "label": nil,
                      "code": "SMS"
                    ]
                  ]
                ],
                "subscriptions": [],
                "featuresByGroup": [
                  "__typename": "CustomerFeatures",
                  "preferencesFeatures": [
                    [
                      "__typename": "CustomerFeature",
                      "value": "AGLUFRE",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "alerts",
                        "enumCode": "ALERTS"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "EML",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "billing-preference",
                        "enumCode": "BILLING_PREFERENCE"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": nil,
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "elite-benefit-choice",
                        "enumCode": "ELITE_BENEFIT_CHOICE"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": nil,
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "green",
                        "enumCode": "GREEN"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": nil,
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "room-details",
                        "enumCode": "ROOM_DETAILS"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": nil,
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "fitness",
                        "enumCode": "FITNESS"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": nil,
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "turndown-service",
                        "enumCode": "TURNDOWN_SERVICE"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": nil,
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "on-call-items",
                        "enumCode": "ON_CALL_ITEMS"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": nil,
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "other-alerts",
                        "enumCode": "OTHER_ALERTS"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": nil,
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "beverage-alcoholic",
                        "enumCode": "BEVERAGE_ALCOHOLIC"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": nil,
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "beverage-non-alcoholic",
                        "enumCode": "BEVERAGE_NON_ALCOHOLIC"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": nil,
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "food",
                        "enumCode": "FOOD"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "BCH:COOK",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "interests-and-hobbies-lov",
                        "enumCode": "INTERESTS_AND_HOBBIES_LOV"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "BCH:|COOK:",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "interests-and-hobbies-desc",
                        "enumCode": "INTERESTS_AND_HOBBIES_DESC"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "BEER",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "beverage-alcoholic-lov",
                        "enumCode": "BEVERAGE_ALCOHOLIC_LOV"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "BEER:",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "beverage-alcoholic-desc",
                        "enumCode": "BEVERAGE_ALCOHOLIC_DESC"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "AROBCS",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "fitness-lov",
                        "enumCode": "FITNESS_LOV"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "AROBCS:",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "fitness-desc",
                        "enumCode": "FITNESS_DESC"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "COFDECAF",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "beverage-non-alcoholic-lov",
                        "enumCode": "BEVERAGE_NON_ALCOHOLIC_LOV"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "COFDECAF:",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "beverage-non-alcoholic-desc",
                        "enumCode": "BEVERAGE_NON_ALCOHOLIC_DESC"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "BRKFAST",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "food-lov",
                        "enumCode": "FOOD_LOV"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "BRKFAST:",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "food-desc",
                        "enumCode": "FOOD_DESC"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "CASUAL",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "golf-lov",
                        "enumCode": "GOLF_LOV"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "CASUAL:",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "golf-desc",
                        "enumCode": "GOLF_DESC"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": nil,
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "services-and-amenities-lov",
                        "enumCode": "SERVICES_AND_AMENITIES_LOV"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "CASUAL",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "spa-lov",
                        "enumCode": "SPA_LOV"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "CASUAL:",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "spa-desc",
                        "enumCode": "SPA_DESC"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": nil,
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "sports-teams",
                        "enumCode": "SPORTS_TEAMS"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": nil,
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "mystique-migrated-remarks",
                        "enumCode": "MYSTIQUE_MIGRATED_REMARKS"
                      ]
                    ],
                    [
                      "__typename": "CustomerFeature",
                      "value": "N",
                      "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "code": "opted-out-personalization",
                        "enumCode": "OPTED_OUT_PERSONALIZATION"
                      ]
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
                        "code": "allow-targeted-advertising"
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
              ]
            ]
          ]

    }
}
