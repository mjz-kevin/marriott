//
//  MockLookupsByType.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/17/25.
//
import UXL

struct MockLookupCreditCardTypes: UXLMockable, @unchecked Sendable {
    typealias Query = LoyaltyUXLGraph.IOSChinaLoyaltyLookupCreditCardTypesQuery
    
    
    nonisolated(unsafe) static var mockResultString: String = """
    {
      "data": {
        "lookupCreditCardTypes": {
          "__typename": "CreditCardTypeLookups",
          "label": "Credit Card Types",
          "lookups": [
            {
              "__typename": "CreditCardTypeLookup",
              "code": "CH",
              "label": "Marriott Rewards Card (US)",
              "description": "Marriott Rewards Card (US)",
              "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
              "allowedInProfile": false
            },
            {
              "__typename": "CreditCardTypeLookup",
              "code": "CC",
              "label": "Marriott Rewards Card (Canada)",
              "description": "Marriott Rewards Card (Canada)",
              "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
              "allowedInProfile": false
            },
            {
              "__typename": "CreditCardTypeLookup",
              "code": "CR",
              "label": "Ritz Carlton Card",
              "description": "Ritz Carlton Card",
              "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
              "allowedInProfile": false
            },
            {
              "__typename": "CreditCardTypeLookup",
              "code": "LS",
              "label": "Marriott Rewards Card (UK)",
              "description": "Marriott Rewards Card (UK)",
              "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
              "allowedInProfile": false
            },
            {
              "__typename": "CreditCardTypeLookup",
              "code": "A",
              "label": "American Express",
              "description": "American Express",
              "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
              "allowedInProfile": true
            },
            {
              "__typename": "CreditCardTypeLookup",
              "code": "C",
              "label": "Carte Blanche",
              "description": "Carte Blanche",
              "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
              "allowedInProfile": true
            },
            {
              "__typename": "CreditCardTypeLookup",
              "code": "D",
              "label": "Diners Club",
              "description": "Diners Club",
              "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
              "allowedInProfile": true
            },
            {
              "__typename": "CreditCardTypeLookup",
              "code": "E",
              "label": "Enroute",
              "description": "Enroute",
              "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
              "allowedInProfile": true
            },
            {
              "__typename": "CreditCardTypeLookup",
              "code": "J",
              "label": "Japanese Credit Bureau",
              "description": "Japanese Credit Bureau",
              "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
              "allowedInProfile": true
            },
            {
              "__typename": "CreditCardTypeLookup",
              "code": "M",
              "label": "Mastercard",
              "description": "Mastercard",
              "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
              "allowedInProfile": true
            },
            {
              "__typename": "CreditCardTypeLookup",
              "code": "P",
              "label": "Air Plus",
              "description": "Air Plus",
              "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
              "allowedInProfile": true
            },
            {
              "__typename": "CreditCardTypeLookup",
              "code": "R",
              "label": "Discover",
              "description": "Discover",
              "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
              "allowedInProfile": true
            },
            {
              "__typename": "CreditCardTypeLookup",
              "code": "V",
              "label": "Visa",
              "description": "Visa",
              "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
              "allowedInProfile": true
            },
            {
              "__typename": "CreditCardTypeLookup",
              "code": "UP",
              "label": "UnionPay",
              "description": "UnionPay",
              "icon": AppContentConfigManager.shared.configuration.cacheHost + "/sprite_credit-card",
              "allowedInProfile": true
            }
          ]
        }
      }
    }
    """
}
