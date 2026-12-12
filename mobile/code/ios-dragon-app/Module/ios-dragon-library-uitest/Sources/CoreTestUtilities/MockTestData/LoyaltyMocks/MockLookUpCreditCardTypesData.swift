//
//  MockLookUpCreditCardTypesData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 8/3/25.
//

import Foundation

public struct MockLookUpCreditCardTypesData {
    
    public static func editVisa() -> [String: Any] {
        return [
            "data": [
                "lookupCreditCardTypes": [
                    "__typename": "CreditCardTypeLookups",
                    "label": "信用卡类型",
                    "lookups": [
                        [
                            "__typename": "CreditCardTypeLookup",
                            "code": "CH",
                            "label": "“万豪旅享家”信用卡（美国）",
                            "description": "“万豪旅享家”信用卡（美国）",
                            "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
                            "allowedInProfile": false
                        ],
                        [
                            "__typename": "CreditCardTypeLookup",
                            "code": "CC",
                            "label": "“万豪旅享家”信用卡（加拿大）",
                            "description": "“万豪旅享家”信用卡（加拿大）",
                            "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
                            "allowedInProfile": false
                        ],
                        [
                            "__typename": "CreditCardTypeLookup",
                            "code": "CR",
                            "label": "“丽思卡尔顿礼赏”信用卡",
                            "description": "“丽思卡尔顿礼赏”信用卡",
                            "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
                            "allowedInProfile": false
                        ],
                        [
                            "__typename": "CreditCardTypeLookup",
                            "code": "LS",
                            "label": "“万豪旅享家”信用卡（英国）",
                            "description": "“万豪旅享家”信用卡（英国）",
                            "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
                            "allowedInProfile": false
                        ],
                        [
                            "__typename": "CreditCardTypeLookup",
                            "code": "A",
                            "label": "美国运通",
                            "description": "美国运通",
                            "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
                            "allowedInProfile": true
                        ],
                        [
                            "__typename": "CreditCardTypeLookup",
                            "code": "C",
                            "label": "Carte Blanche",
                            "description": "Carte Blanche",
                            "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
                            "allowedInProfile": true
                        ],
                        [
                            "__typename": "CreditCardTypeLookup",
                            "code": "D",
                            "label": "大来信用证",
                            "description": "大来信用证",
                            "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
                            "allowedInProfile": true
                        ],
                        [
                            "__typename": "CreditCardTypeLookup",
                            "code": "E",
                            "label": "Enroute",
                            "description": "Enroute",
                            "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
                            "allowedInProfile": true
                        ],
                        [
                            "__typename": "CreditCardTypeLookup",
                            "code": "J",
                            "label": "日本信用局（JCB）",
                            "description": "日本信用局（JCB）",
                            "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
                            "allowedInProfile": true
                        ],
                        [
                            "__typename": "CreditCardTypeLookup",
                            "code": "M",
                            "label": "万事达卡",
                            "description": "万事达卡",
                            "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
                            "allowedInProfile": true
                        ],
                        [
                            "__typename": "CreditCardTypeLookup",
                            "code": "P",
                            "label": "嘉惠（Air Plus）",
                            "description": "嘉惠（Air Plus）",
                            "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
                            "allowedInProfile": true
                        ],
                        [
                            "__typename": "CreditCardTypeLookup",
                            "code": "R",
                            "label": "Discover",
                            "description": "Discover",
                            "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
                            "allowedInProfile": true
                        ],
                        [
                            "__typename": "CreditCardTypeLookup",
                            "code": "V",
                            "label": "Visa",
                            "description": "Visa",
                            "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
                            "allowedInProfile": true
                        ],
                        [
                            "__typename": "CreditCardTypeLookup",
                            "code": "UP",
                            "label": "银联",
                            "description": "银联",
                            "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
                            "allowedInProfile": true
                        ]
                    ]
                ]
            ]
        ]        
    }
}
