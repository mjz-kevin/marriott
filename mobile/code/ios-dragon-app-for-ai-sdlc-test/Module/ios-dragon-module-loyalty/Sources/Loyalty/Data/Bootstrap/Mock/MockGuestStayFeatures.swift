//
//  MockGuestStayFeatures.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/17/25.
//
import UXL

struct MockGuestStayFeatures: UXLMockable {
    typealias Query = LoyaltyUXLGraph.IOSChinaGuestStaysFeaturesQuery
    
    nonisolated(unsafe) static var mockResultString: String = """
       {
         "data": {
           "customer": {
             "__typename": "Customer",
             "id": "D16EE892E0DB7544FBFAC74C80C347CE8.U1",
             "featuresByGroup": {
               "__typename": "CustomerFeatures",
               "ancillaryFeatures": [
                  {
                    "__typename": "CustomerFeature",
                    "feature": {
                      "__typename": "CustomerFeatureLookup",
                      "description": "Wedding Anniversary",
                      "code": "wedding-anniversary",
                      "enumCode": "WEDDING_ANNIVERSARY"
                    },
                    "value": "2024-09-28"
                  },
                  {
                    "__typename": "CustomerFeature",
                    "feature": {
                      "__typename": "CustomerFeatureLookup",
                      "description": "Wedding Anniversary Notes",
                      "code": "wedding-anniversary-notes",
                      "enumCode": "WEDDING_ANNIVERSARY_NOTES"
                    },
                    "value": null
                  }
                ],
               "preferencesFeatures": [
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Alerts",
                     "code": "alerts",
                     "enumCode": "ALERTS"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Billing Preference",
                     "code": "billing-preference",
                     "enumCode": "BILLING_PREFERENCE"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Choice of Elite Benefit",
                     "code": "elite-benefit-choice",
                     "enumCode": "ELITE_BENEFIT_CHOICE"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Green",
                     "code": "green",
                     "enumCode": "GREEN"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Room Details",
                     "code": "room-details",
                     "enumCode": "ROOM_DETAILS"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Fitness",
                     "code": "fitness",
                     "enumCode": "FITNESS"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Housekeeping Turndown Service",
                     "code": "turndown-service",
                     "enumCode": "TURNDOWN_SERVICE"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "On-call Items",
                     "code": "on-call-items",
                     "enumCode": "ON_CALL_ITEMS"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Other Alerts",
                     "code": "other-alerts",
                     "enumCode": "OTHER_ALERTS"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Alcoholic Beverages",
                     "code": "beverage-alcoholic",
                     "enumCode": "BEVERAGE_ALCOHOLIC"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Non-alcoholic Beverages",
                     "code": "beverage-non-alcoholic",
                     "enumCode": "BEVERAGE_NON_ALCOHOLIC"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Food",
                     "code": "food",
                     "enumCode": "FOOD"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Interests and Hobbies List of Values",
                     "code": "interests-and-hobbies-lov",
                     "enumCode": "INTERESTS_AND_HOBBIES_LOV"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Interests and Hobbies Description",
                     "code": "interests-and-hobbies-desc",
                     "enumCode": "INTERESTS_AND_HOBBIES_DESC"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Alcoholic Beverage List of Values",
                     "code": "beverage-alcoholic-lov",
                     "enumCode": "BEVERAGE_ALCOHOLIC_LOV"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Alcoholic Beverage Description",
                     "code": "beverage-alcoholic-desc",
                     "enumCode": "BEVERAGE_ALCOHOLIC_DESC"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Fitness List of Values",
                     "code": "fitness-lov",
                     "enumCode": "FITNESS_LOV"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Fitness Description",
                     "code": "fitness-desc",
                     "enumCode": "FITNESS_DESC"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Non Alcoholic Beverage List of Values",
                     "code": "beverage-non-alcoholic-lov",
                     "enumCode": "BEVERAGE_NON_ALCOHOLIC_LOV"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Non Alcoholic Beverage Description",
                     "code": "beverage-non-alcoholic-desc",
                     "enumCode": "BEVERAGE_NON_ALCOHOLIC_DESC"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Food List of Values",
                     "code": "food-lov",
                     "enumCode": "FOOD_LOV"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Food Description",
                     "code": "food-desc",
                     "enumCode": "FOOD_DESC"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Golf List of Values",
                     "code": "golf-lov",
                     "enumCode": "GOLF_LOV"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Golf Description",
                     "code": "golf-desc",
                     "enumCode": "GOLF_DESC"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Services and Amenities List of Values",
                     "code": "services-and-amenities-lov",
                     "enumCode": "SERVICES_AND_AMENITIES_LOV"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Spa List of Values",
                     "code": "spa-lov",
                     "enumCode": "SPA_LOV"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Spa Description",
                     "code": "spa-desc",
                     "enumCode": "SPA_DESC"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Sports Teams",
                     "code": "sports-teams",
                     "enumCode": "SPORTS_TEAMS"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Mystique Migrated Remarks",
                     "code": "mystique-migrated-remarks",
                     "enumCode": "MYSTIQUE_MIGRATED_REMARKS"
                   },
                   "value": null
                 },
                 {
                   "__typename": "CustomerFeature",
                   "feature": {
                     "__typename": "CustomerFeatureLookup",
                     "description": "Opted out personalization",
                     "code": "opted-out-personalization",
                     "enumCode": "OPTED_OUT_PERSONALIZATION"
                   },
                   "value": "N"
                 }
               ]
             }
           }
         }
       } 
        
    """
}
