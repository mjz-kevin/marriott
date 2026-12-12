//
//  PreferencesDataHelper.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 7/25/25.
//

import Foundation

public enum InterestValues: String, CaseIterable {
    case enthusiast = "ENTHU"
    case casual = "CASUAL"
    case notInterested = "NOINTR"
}

public enum ActivitiesValues: String, CaseIterable {
    case activitesForTesting = "KIDACT:SPORT:WNTRACT"
    case fitnessActivites = "AROBCS:CYCL:WGTLFT"
}

public enum FoodAndBeverageValues: String, CaseIterable {
    case foodForTesting = "CHCLTE:FRUIT:RICEDISH"
    case dietaryForTesting = "AVEGTRN;NOBEEF;NOPORK"
    case beveragesForTesting = "COFFEE:TEA:WATER"
    case alcoholForTesting = "BEER:TEQLA:WHSKY"
}

public enum FolioDeliveryValues: String, CaseIterable {
    case email = "EML"
    case print = "PRT"
    case fapiao = "FAP"
}

public enum PreferenceFeatureGroup: String, CaseIterable {
    case spaLov = "spa-lov"
    case spaDesc = "spa-desc"
    case golfLov = "golf-lov"
    case golfDesc = "golf-desc"
    case interestsAndHobbiesLov = "interests-and-hobbies-lov"
    case fitnessLov = "fitness-lov"
    case foodLov = "food-lov"
    case dietaryLov = "alerts"
    case beverageLov = "beverage-non-alcoholic-lov"
    case alcholicBeverageLov = "beverage-alcoholic-lov"
    case folio = "billing-preference"

    var enumCode: String {
        switch self {
        case .spaLov: return "SPA_LOV"
        case .spaDesc: return "SPA_DESC"
        case .golfLov: return "GOLF_DESC"
        case .golfDesc: return "GOLF_DESC"
        case .interestsAndHobbiesLov: return "INTERESTS_AND_HOBBIES_LOV"
        case .fitnessLov: return "FITNESS_LOV"
        case .foodLov: return "FOOD_LOV"
        case .dietaryLov: return "ALERTS"
        case .beverageLov: return "BEVERAGE_NON_ALCOHOLIC_LOV"
        case .alcholicBeverageLov: return "BEVERAGE_ALCOHOLIC_LOV"
        case .folio: return "BILLING_PREFERENCE"
        }
    }

    var featureDescription: String {
        switch self {
        case .spaLov: return "水疗中心值列表"
        case .spaDesc: return "水疗中心说明"
        case .golfLov: return "高尔夫值列表"
        case .golfDesc: return "高尔夫说明"
        case .interestsAndHobbiesLov: return "兴趣与爱好值列表"
        case .fitnessLov: return "健身值列表"
        case .foodLov: return "食品值列表"
        case .dietaryLov: return "提醒"
        case .beverageLov: return "无酒精饮料值列表"
        case .alcholicBeverageLov: return "酒精饮料"
        case .folio: return "账单寄送偏好"
        }
    }
}

public enum AncillaryFeatureGroup: String, CaseIterable {
    case weddingAnniversary = "wedding-anniversary"
    case weddingAnniversaryNotes = "wedding-anniversary-notes"

    var enumCode: String {
        switch self {
        case .weddingAnniversary: return "WEDDING_ANNIVERSARY"
        case .weddingAnniversaryNotes: return "WEDDING_ANNIVERSARY_NOTES"
        }
    }

    var featureDescription: String {
        switch self {
        case .weddingAnniversary: return "结婚周年纪念"
        case .weddingAnniversaryNotes: return "结婚周年纪念备注"
        }
    }
}

public enum InterestScenario {
    case customInterest([PreferenceFeatureGroup: Any?])

    func buildInterests() -> [[String: Any]] {
        switch self {
        case .customInterest(let interestValues):
            return interestValues.map { (interestType, value) in
                [
                    "__typename": "CustomerFeature",
                    "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "description": interestType.featureDescription,
                        "code": interestType.rawValue,
                        "enumCode": interestType.enumCode,
                    ],
                    "value": value ?? NSNull(),
                ]
            }
        }
    }
}

public enum AncillaryScenario {
    case weddingAnniversary([AncillaryFeatureGroup: Any?])

    func buildAncillaryGroup() -> [[String: Any]] {
        switch self {
        case .weddingAnniversary(let ancillaryValues):
            return ancillaryValues.map { ancillaryType, value in
                [
                    "__typename": "CustomerFeature",
                    "feature": [
                        "__typename": "CustomerFeatureLookup",
                        "description": ancillaryType.featureDescription,
                        "code": ancillaryType.rawValue,
                        "enumCode": ancillaryType.enumCode,
                    ],
                    "value": value ?? NSNull()
                ]

            }
        }
    }
}

extension InterestScenario {
    public static func spaCasualLov(value: InterestValues?) -> InterestScenario
    {
        return .customInterest([.spaLov: value?.rawValue])
    }

    public static func customInterestGroups(
        spaVal: InterestValues? = nil,
        golfVal: InterestValues? = nil,
        interestAndHobbiesVal: ActivitiesValues? = nil,
        fitnessVal: ActivitiesValues? = nil,
        foodVal: FoodAndBeverageValues? = nil,
        dietaryVal: FoodAndBeverageValues? = nil,
        beverageVal: FoodAndBeverageValues? = nil,
        alcoholicBeverageVal: FoodAndBeverageValues? = nil,
        folioVal: FolioDeliveryValues? = nil

    ) -> InterestScenario {
        var preferences: [PreferenceFeatureGroup: Any?] = [:]

        preferences[.spaLov] = spaVal?.rawValue
        preferences[.golfLov] = golfVal?.rawValue
        preferences[.interestsAndHobbiesLov] = interestAndHobbiesVal?.rawValue
        preferences[.fitnessLov] = fitnessVal?.rawValue
        preferences[.foodLov] = foodVal?.rawValue
        preferences[.dietaryLov] = dietaryVal?.rawValue
        preferences[.beverageLov] = beverageVal?.rawValue
        preferences[.alcholicBeverageLov] = alcoholicBeverageVal?.rawValue
        preferences[.folio] = folioVal?.rawValue

        return .customInterest(preferences)
    }
}

extension AncillaryScenario {
    public static func weddingAnniversary(date: String) -> AncillaryScenario {
        var ancillaryFeature: [AncillaryFeatureGroup: Any?] = [:]
        ancillaryFeature[.weddingAnniversary] = date
        ancillaryFeature[.weddingAnniversaryNotes] = NSNull()
        return .weddingAnniversary(ancillaryFeature)
    }
}
