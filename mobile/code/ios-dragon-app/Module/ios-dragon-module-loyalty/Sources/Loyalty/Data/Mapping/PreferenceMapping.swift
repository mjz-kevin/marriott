//
//  PreferenceMapping.swift
//  MarriottLoyalty
//
//  Created by Carl Lindberg on 9/15/23.
//  Modified by Bain Kennedy on 2/27/25.
//

import Foundation
import UXL
import CommonUI
import SwiftUI

public enum FeatureType: String {
    case directory = "Directory"
    case radioButtons = "Radio Buttons"
    case link = "Link"
}

public enum PreferenceFeatureGroup: Int, CaseIterable, Sendable, RawRepresentable, Hashable {
    //Interest and Hobbies
    case golf
    case spa
    case activities
    case hobbies
    case fitness

    //Food and Beverage
    case food
    case dietary
    case beverage
    case alcoholicBeverages

    //Miscellaneous
    case folio
    case personalizationOptOut
    case unknown

    //Room and Stay
    case accessibility
    case roomOptions
    case roomAmenities

    //Room Options
    case bedType
    case roomType
    case roomLocation
    case pillowType
    
//    //Ambassador
//    case personalInfo
//    case ambassadorService
//    case experiences

    var pointsTo: FeatureType {
        switch self {
            case .roomOptions,
                    .bedType,
                    .roomType,
                    .roomLocation,
                    .pillowType,
                    .roomAmenities,
                    .accessibility:
            return .directory
            case .folio, .golf, .spa:
            return .radioButtons
            default:
            return .link
        }
    }


    var lookupType: [UXLGraph.LookupType] {
        switch self {
            case .golf:
                return  [.golfInterestOptions, .golfInterestOptionsGpc8]
            case .spa:
                return [.spaOptions, .spaOptionsGpc8]
            case .activities, .hobbies:
                return [.activityOptions, .activityOptionsGpc8]
//            case .hobbies:
//                return [.hobbiesOptions]
            case .fitness:
                return [.fitnessOptions, .fitnessOptionsGpc8]
            case .food:
                return [.foodPreferencesOptions, .foodPreferencesOptionsGpc8]
            case .dietary:
                return [.dietaryAlerts, .dietaryAlertsGpc8]
            case .alcoholicBeverages:
                return [.beverageAlcoholOptions, .beverageAlcoholOptionsGpc8]
            case .beverage:
                return [.beverageNonAlcoholOptions, .beverageNonAlcoholOptionsGpc8]
            case .folio:
                return [.folioOptions]
            case .accessibility:
                return [.roomAttributeAccessibilityTypes]
            case .roomLocation:
                return [.roomAttributeLocationTypes]
            case .roomType:
                return [.roomAttributeSmokingTypes]
            case .pillowType:
                return [.pillowTypes]
            default:
                return []
        }
    }
    
    var lovFeatureType: LoyaltyUXLGraph.ConsumerFeatureTypes? {
        switch self {
        case .golf: return .golfLov
        case .spa: return .spaLov
        case .activities, .hobbies: return .interestsAndHobbiesLov
        case .fitness: return .fitnessLov
        case .food: return .foodLov
        case .folio: return .billingPreference
        case .alcoholicBeverages: return .beverageAlcoholicLov
        case .beverage: return .beverageNonAlcoholicLov
        default: return .none
        }
    }
    
    var descFeatureType: LoyaltyUXLGraph.ConsumerFeatureTypes? {
        switch self {
        case .golf: return .golfDesc
        case .spa: return .spaDesc
        case .activities, .hobbies: return .interestsAndHobbiesDesc
        case .dietary: return .alerts
        case .fitness: return .fitnessDesc
        case .food: return .foodDesc
        case .alcoholicBeverages: return .beverageAlcoholicDesc
        case .beverage: return .beverageNonAlcoholicDesc
        default: return .none
        }
    }
    
//    var regFeatureType: LoyaltyUXLGraph.ConsumerFeatureTypes? {
//        switch self {
//        case .dietary: return .alerts
//        default: return .none
//        }
//    }

    var lookupLabel: String {
        switch self {
            case .golf:
                return "golf_interest_options_list_gpc8"
            case .spa:
                return "spa_interest_options_list_gpc8"
            case .activities, .hobbies:
                return "activities_options_list_gpc8"
            case .fitness:
                return "fitness_options_list_gpc8"
            case .personalizationOptOut:
                return "privacy-consent-types"
            case .food:
                return "food_preferences_options_list_gpc8"
            case .beverage:
                return "beverage_non_alcohol_list_gpc8"
            case .dietary:
                return "dietary_alert_list_gpc8"
            case .alcoholicBeverages:
                return "bevarage_alcohol_options_list_gpc8"
            case .folio:
                return "folio_options_list"
            case .accessibility:
                return String(localized: LocalizedStrings.lookupLabelAccessibility)
            case .roomOptions:
                return "to a directory page"
            case .roomAmenities:
                return String(localized: LocalizedStrings.lookupLabelRoomAmenityTypes)
            case .bedType:
                return "Bed Types"
            case .roomType:
                return String(localized: LocalizedStrings.lookupLabelSmokingTypes)
            case .roomLocation:
                return String(localized: LocalizedStrings.lookupLabelLocationTypes)
            case .pillowType:
                return String(localized: LocalizedStrings.lookupLabelPillowTypes)
            case .unknown:
                return "unknown"
        }
    
    }


    // where appropriate we must set both the _lov and _desc objects
    var lovCode: String {
        switch self {
            case .golf:
                return "golf-lov"
            case .spa:
                return "spa-lov"
            case .activities, .hobbies:
                return "interests-and-hobbies-lov"
            case .fitness:
                return "fitness-lov"
            case .food:
                return "food-lov"
            case .dietary:
                return "alerts"
            case .beverage:
                return "beverage-non-alcoholic-lov"
            case .alcoholicBeverages:
                return "beverage-alcoholic-lov"
            case .folio:
                return "billing-preference"
            case .personalizationOptOut:
                return "opted-out-personalization"
            case .accessibility:
                return "accessibility"
            case .roomOptions:
                return "to a directory page"
            case .roomAmenities:
                return "Room Amenity Types"
            case .bedType:
                return "room-attribute-bedtype-types"
            case .roomType:
                return "Smoking Types"
            case .roomLocation:
                return "Location Types"
            case .pillowType:
                return "Pillow Types"
            case .unknown:
                return "unknown"
        }
    }

    var descCode: String {
        switch self {
            case .golf:
                return "golf-desc"
            case .spa:
                return "spa-desc"
            case .activities, .hobbies:
                return "interests-and-hobbies-desc"
            case .fitness:
                return "fitness-desc"
            case .food:
                return "food-desc"
            case .dietary:
                return "alerts"
            case .beverage:
                return "beverage-non-alcoholic-desc"
            case .alcoholicBeverages:
                return "beverage-alcoholic-desc"
            case .folio:
                return "billing-preference"
            case .unknown:
                return "unknown"
            default:
                return "unknown"
        }
    }

    var title: LocalizedStringResource {
        switch self {
            case .golf:
                return LocalizedStrings.golfTitle
            case .spa:
                return LocalizedStrings.spaTitle
            case .activities:
                return LocalizedStrings.activitiesTitle
            case .hobbies:
                return LocalizedStrings.hobbiesTitle
            case .fitness:
                return LocalizedStrings.fitnessTitle
            case .food:
                return LocalizedStrings.foodTitle
            case .dietary:
                return LocalizedStrings.dietaryTitle
            case .beverage:
                return LocalizedStrings.beverageTitle
            case .alcoholicBeverages:
                return LocalizedStrings.alcoholicBeverageTitle
            case .folio:
                return LocalizedStrings.folioTitle
            case .accessibility:
                return LocalizedStrings.accessibilityTitle
            case .roomOptions:
                return LocalizedStrings.roomOptionsTitle
            case .roomLocation:
                return LocalizedStrings.roomLocationTitle
            case .roomType:
                return LocalizedStrings.roomTypeTitle
            case .roomAmenities:
                return LocalizedStrings.roomAmenitiesTitle
            case .pillowType:
                return LocalizedStrings.pillowTypeTitle
            case .unknown:
                return "unknown"
            default:
                return "default"

        }
    }



    var isDividerHidden: Bool {
        switch self {
            case .roomAmenities,
                    .fitness,
                    .alcoholicBeverages:
                return true
            default:
                return false
        }
    }

    // delimiter for mapping value
    // https://confluence.marriott.com/pages/viewpage.action?pageId=152997610

    var lovDelimiter: String {
        switch self {
                //multiple possible
            case .activities,
                    .hobbies,
                    .fitness,
                    .food,
                    .beverage,
                    .alcoholicBeverages:
                return ":"

            default:
                //room service and amenities are ";"
                return ";"

        }
    }
    var descDelimiter: String {
        switch self {
                //multiple possible
            case .activities,
                    .hobbies,
                    .fitness,
                    .food,
                    .beverage,
                    .alcoholicBeverages:
                return "|"

            default:
                //room service and amenities are ";"

                return ";"
        }
    }

    var writeDescDelimiter: String {
        switch self {
                //multiple possible
            case .activities,
                    .hobbies,
                    .fitness,
                    .food,
                    .beverage,
                    .alcoholicBeverages:
                return ":|"

            default:
                //room service and amenities are ";"

                return ";"
        }
    }
    
    
//    internal var sectionMyProfile: LocalizedStringResource {
//        .init(
//            "settings_section_my_profile",
//            defaultValue: "MY PROFILE",
//            table: "Settings",
//            bundle: .atURL(Bundle.module.bundleURL),
//            comment: "Settings - My Profile"
//        )
//    }

    struct LocalizedStrings {
        static var golfTitle: LocalizedStringResource {
            .init(
                "GPC_GOLF_TITLE",
                defaultValue: "Golf",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Golf title"
            )
        }

        static var spaTitle: LocalizedStringResource {
            .init(
                "GPC_SPA_TITLE",
                defaultValue: "Spa and Wellness",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Spa and Wellness title"
            )
        }
        static var activitiesTitle: LocalizedStringResource {
            .init(
                "GPC_ACTIVITIES_TITLE",
                defaultValue: "Activities",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Activities title"
            )
        }
        static var hobbiesTitle: LocalizedStringResource {
            .init(
                "GPC_HOBBIES_TITLE",
                defaultValue: "Hobbies",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Hobbies title"
            )
        }
        static var fitnessTitle: LocalizedStringResource {
            .init(
                "GPC_FITNESS_TITLE",
                defaultValue: "Fitness",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Fitness title"
            )
        }
        static var foodTitle: LocalizedStringResource {
            .init(
                "GPC_FOOD_TITLE",
                defaultValue: "Food",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Food title"
            )
        }
        static var dietaryTitle: LocalizedStringResource {
            .init(
                "GPC_DIETARY_TITLE",
                defaultValue: "Dietary",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Dietary title"
            )
        }
        static var beverageTitle: LocalizedStringResource {
            .init(
                "GPC_BEVERAGE_TITLE",
                defaultValue: "Beverages",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Beverages title"
            )
        }
        static var alcoholicBeverageTitle: LocalizedStringResource {
            .init(
                "GPC_ALCO_BEVERAGE_TITLE",
                defaultValue: "Beer, Wine and Spirits",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Beer, Wine and Spirits title"
            )
        }
        static var folioTitle: LocalizedStringResource {
            .init(
                "GPC_FOLIO_TITLE",
                defaultValue: "Folio Delivery",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Folio title"
            )
        }

        static var accessibilityTitle: LocalizedStringResource {
            .init(
                "EDIT_ROOM_PREFERENCES_ACCESSIBILITY",
                defaultValue: "Accessibility",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Accessibility title"
            )
        }
        static var roomOptionsTitle: LocalizedStringResource {
            .init(
                "EDIT_ROOM_PREFERENCES_ROOM_OPTIONS_SECTION_TITLE",
                defaultValue: "Room Options",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Room Options title"
            )
        }
        static var roomLocationTitle: LocalizedStringResource {
            .init(
                "EDIT_ROOM_PREFERENCES_ROOM_LOCATION_TITLE",
                defaultValue: "Room Location",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Room Location title"
            )
        }
        static var roomTypeTitle: LocalizedStringResource {
            .init(
                "EDIT_ROOM_PREFERENCES_ROOM_TYPE_TITLE",
                defaultValue: "Room Type",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Room Type title"
            )
        }
        static var otherPreferenceTitle: LocalizedStringResource {
            .init(
                "EDIT_ROOM_PREFERENCES_OTHER_PREFERENCES_SECTION_TITLE",
                defaultValue: "Other Preferences",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Other Preferences title"
            )
        }
        static var roomAmenitiesTitle: LocalizedStringResource {
            .init(
                "GPC_ROOM_AMENITIES_TITLE",
                defaultValue: "Room Amenities",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Room Amenities title"
            )
        }
        static var pillowTypeTitle: LocalizedStringResource {
            .init(
                "Pillow Types",
                defaultValue: "Pillow Type",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Pillow Type title"
            )
        }
        static var lookupLabelAccessibility: LocalizedStringResource {
            .init(
                "LookupTypeAccessibility",
                defaultValue: "Accessibility",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Lookup Type - Accessibility"
            )
        }
        static var lookupLabelLocationTypes: LocalizedStringResource {
            .init(
                "LookupTypeLocationTypes",
                defaultValue: "Location Types",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Lookup Type - Location Types"
            )
        }
        static var lookupLabelSmokingTypes: LocalizedStringResource {
            .init(
                "LookupTypeSmokingTypes",
                defaultValue: "Smoking Types",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Lookup Type - Smoking Types"
            )
        }
        static var lookupLabelPillowTypes: LocalizedStringResource {
            .init(
                "LookupTypePillowTypes",
                defaultValue: "Pillow Types",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Lookup Type - Pillow Types"
            )
        }
        static var lookupLabelRoomAmenityTypes: LocalizedStringResource {
            .init(
                "LookupTypeRoomAmenityTypes",
                defaultValue: "Room Amenity Types",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Lookup Type - RoomAmenity Types"
            )
        }
    }
}

extension PrefSelectionGroup: NavigationDestination {
    public var view: some View {
        switch self.preference {
        case .golf, .spa, .accessibility, .roomType, .roomLocation, .pillowType:
            PreferencesRadioSelectionScreen(preference: self)
        case .activities, .fitness, .food, .dietary, .beverage, .alcoholicBeverages:
            PreferencesChipSelectionScreen(preference: self)
        default:
            Text("Unimplemented")
        }
    
    }
}


//var pageName: MRTPageName {
//    switch self {
//        case .golf:
//            return .intHobPrefsGolf
//        case .spa:
//            return .intHobPrefsSpaWellness
//        case .activities:
//            return .intHobPrefsActivities
//        case .hobbies:
//            return .intHobPrefsHobbies
//        case .fitness:
//            return .intHobPrefsFitness
//        case .food:
//            return .foodBevPrefsFood
//        case .dietary:
//            return .foodBevPrefsDietary
//        case .beverage:
//            return .foodBevPrefsBeverage
//        case .alcoholicBeverages:
//            return .foodBevPrefsAlcoholBev
//        case .folio:
//            return .folioDeliveryPrefs
//        case .accessibility:
//            return .roomPrefsAccessibility
//        case .roomOptions:
//            return .roomPrefsRoomOptions
//        case .roomAmenities:
//            return .roomPrefsAmenities
//        case .unknown:
//            return .accountSettings
//        default:
//            return .accountSettings
//    }
//}
