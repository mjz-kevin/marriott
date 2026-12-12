//
//  File.swift
//  MarriottBooking
//
//  Created by Alan Downs on 12/3/25.
//

import Foundation
import Common
import CommonData

struct BookingAnalytics {
    private init() {}
}

extension BookingAnalytics {
    enum ReviewReservation: AnalyticsEvent {
        case screenViewed
        case roomDetailsCTA
        case cardOfferCTA
        case rateDetailsCTA
        case expandRatesCTA
        case editGuestInfoCTA
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .roomDetailsCTA: .action("RoomDetailsClick")
            case .cardOfferCTA: .action(nil)
            case .rateDetailsCTA: .action("RateDetailsClick")
            case .expandRatesCTA: .action("ExpandByDayRatesClick")
            case .editGuestInfoCTA: .action(nil)
            }
        }
        
        var pageName: String {
            "Booking Path|Review Reservation"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .roomDetailsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Review Reservation:loc=Body:linkDescription=Room Details"]
            case .cardOfferCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Review Reservation:loc=Body:linkDescription=CCOFFER-CN-CIT-mobile_app_3_0_reservation_confirmation_co_brand_card-NRPC-ACQ_FNA"]
            case .rateDetailsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Review Reservation:loc=Body:linkDescription=Rate Details"]
            case .expandRatesCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Review Reservation:loc=Body:linkDescription=Expand By-day Rates"]
            case .editGuestInfoCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Review Reservation:loc=Body:linkDescription=Guest Info"]
            }
        }
    }
    
    enum ReservationConfirmation: AnalyticsEvent {
        struct ReservationConfirmationData {
            let marsha: String
            let lengthOfStay: Int
            let cashNights: Int
            let roomCount: Int
            let currencyAmount: Double
            let currencyCode: String
            let taxesAndFees: Double
            let purchaseID: String
            
            let isLoggedIn: Bool
            let memberTier: LoyaltyTier?
            let customerID: String?
        }
        
        case screenViewed(data: ReservationConfirmationData)
        case callPropertyCTA
        case directionCTA
        case dynamicBannerCTA
        case applyUpgradeAwardCTA
        case roomDetailsCTA
        case cardOfferCTA
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .callPropertyCTA: .action("CallPropertyClick")
            case .directionCTA: .action("Directionlick")
            case .dynamicBannerCTA: .action("DynamicRedirectionclick")
            case .applyUpgradeAwardCTA: .action("RequestNightlyUpgradeAwardclick")
            case .roomDetailsCTA: .action("RoomDetailsClick")
            case .cardOfferCTA: .action(nil)
            }
        }
        
        var pageName: String {
            "Booking Path|Confirmation"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed(let data):
                let currencyAmountValue = data.currencyAmount == 0 ? "" : "\(data.currencyAmount)"
                let products = "ROOM;\(data.marsha);\(data.lengthOfStay * data.roomCount);\(currencyAmountValue)"
                
                let memberLevel = data.memberTier?.memberLevel ?? "-"
                
                var customerID: String
                if let customer = data.customerID {
                    customerID = customer
                } else {
                    customerID = "-"
                }
                
                /// Considering that these keys are not reused across other tracking events, they're not extracted into a shared/common place.
                return [
                    "mhr.products": products,
                    "mhr.rooms": data.roomCount,
                    "&&products": products,
                    "mhr.loginStatus": data.isLoggedIn ? "Authenticated" : "Unauthenticated",
                    "mhr.currencycode": data.currencyCode,
                    "mhr.purchase": 1,
                    "mhr.bookingRoomCount": data.roomCount,
                    "mhr.rewards.memberLevel": memberLevel,
                    "mhr.rewards.customerID": customerID,
                    "mhr.res_cash_nights": data.cashNights,
                    "mhr.purchaseID": data.purchaseID,
                    "mhr.bookingLengthOfStay": data.lengthOfStay,
                    "mhr.taxesAndFees": data.taxesAndFees
                ]
            case .callPropertyCTA:
                return [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Confirmation:loc=Body:linkDescription=Call Property"]
            case .directionCTA:
                return [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Confirmation:loc=Body:linkDescription=Direction"]
            case .dynamicBannerCTA:
                return [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Confirmation:loc=Body:linkDescription=Dynamic Redirection"]
            case .applyUpgradeAwardCTA:
                return [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Confirmation:loc=Body:linkDescription=Request Nightly Upgrade Awar"]
            case .roomDetailsCTA:
                return [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Review Reservation:loc=Body:linkDescription=Room Details"]
            case .cardOfferCTA:
                return [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Confirmation:loc=Body:linkDescription=CCOFFER-CN-CIT-mobile_app_3_0_home_co_brand_card-NRPC-ACQ_FNA"]
            }
        }
    }
    
    enum RoomList: AnalyticsEvent {
        case screenViewed
        case checkRateCTA
        case hotelDetailsCTA
        case datesCTA
        case guestsCTA
        case roomTypeCTA
        case usePointsCTA
        case specialRateCTA
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .checkRateCTA: .action("link_click")
            case .hotelDetailsCTA: .action("link_click")
            case .datesCTA: .action("link_click")
            case .guestsCTA: .action("link_click")
            case .roomTypeCTA: .action(nil)
            case .usePointsCTA: .action("link_click")
            case .specialRateCTA: .action("link_click")
            }
        }
        
        var pageName: String {
            "Booking Path|Room List"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .checkRateCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Room List:loc=Body:linkDescription=Select Room Rates"]
            case .hotelDetailsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Room List:loc=Body:linkDescription=Hotel Details Viewed"]
            case .datesCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Room List:loc=Body:linkDescription=Date Selector Opened"]
            case .guestsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Room List:loc=Body:linkDescription=Rooms and Guest Menu Opened"]
            case .roomTypeCTA:
                [.AAnalyticsLinkClicks: 1]
            case .usePointsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Room List:loc=Body:linkDescription=Use Points Checked"]
            case .specialRateCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Room List:loc=Body:linkDescription=Special Rates Input Opened"]
            }
        }
    }
    
    enum RoomDetails: AnalyticsEvent {
        case screenViewed
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            }
        }
        
        var pageName: String {
            "Booking Path|Room List|Room Details"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            nil
        }
    }
    
    enum RateList: AnalyticsEvent {
        case screenViewed
        case includeTaxesAndFeesCTA
        case selectRateCTA
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .includeTaxesAndFeesCTA: .action(nil)
            case .selectRateCTA: .action("Rate Selected")
            }
        }
        
        var pageName: String {
            "Booking Path|Rate List"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .includeTaxesAndFeesCTA:
                [.AAnalyticsToggleInteraction: 1,
                 .AAnalyticsToggleType: "Taxes and Fees"]
            case .selectRateCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Rate List:loc=Body:linkDescription=Rate Selected"]
            }
        }
    }
    
    enum RateDetails: AnalyticsEvent {
        case screenViewed
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            }
        }
        
        var pageName: String {
            "Booking Path|Rate List|Rate Details"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            nil
        }
    }
    
    enum RoomPreferences: AnalyticsEvent {
        case savePreferences
        
        var type: AnalyticsEventType {
            .action(nil)
        }
        
        var pageName: String {
            "Booking Path|Review Reservation"
        }
        
        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .savePreferences:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "Booking Path|Review Reservation:loc=Body:linkDescription=Preferences"]
            }
        }
    }
    
    
    enum JoinPopup: AnalyticsEvent, Identifiable {
        case rateCard
        case rateDetail
        
        var id: String { pageName }
        
        var type: Common.AnalyticsEventType {
            .state
        }
        
        var pageName: String {
            switch self {
            case .rateCard:
                return "Booking Path|Rate List|QRV Login and Join"
            case .rateDetail:
                return "Booking Path|Rate List|Rate Details|QRV Login and Join"
            }
        }
        
        var properties: [Common.AnalyticsIdentifier : any Codable]? {
            nil
        }
    }
    
    enum QRVExploreSheet: AnalyticsEvent, Identifiable {
        case rateCard
        case rateDetail
        
        var id: String { pageName }
        
        var type: Common.AnalyticsEventType {
            .state
        }
        
        var pageName: String {
            switch self {
            case .rateCard:
                return "Booking Path|Rate List|QRV Explore Verification"
            case .rateDetail:
                return "Booking Path|Rate List|Rate Details|QRV Explore Verification"
            }
        }
        
        var properties: [Common.AnalyticsIdentifier : any Codable]? {
            nil
        }
    }
    
    enum QRVCorporateSheet: AnalyticsEvent, Identifiable {
        case rateCard
        case rateDetail
        
        var id: String { pageName }
        
        var type: Common.AnalyticsEventType {
            .state
        }
        
        var pageName: String {
            switch self {
            case .rateCard:
                return "Booking Path|Rate List|QRV Corporate Verification"
            case .rateDetail:
                return "Booking Path|Rate List|Rate Details|QRV Corporate Verification"
            }
        }
        
        var properties: [Common.AnalyticsIdentifier : any Codable]? {
            nil
        }
    }
}

fileprivate extension LoyaltyTier {
    var memberLevel: String {
        let prefix = "MR:"
        let postfix: String = switch self {
        case .member: "Basic"
        case .silver: "Silver"
        case .gold: "Gold"
        case .platinum: "Platinum"
        case .titanium: "Titanium"
        case .ambassador: "Ambassador"
        }
        return prefix + postfix
    }
}
