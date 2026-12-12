//
//  TripsAnalytics.swift
//  MarriottTrips
//
//  Created by jjin477 on 2025/12/12.
//

import Common

extension AnalyticsIdentifier {
    static let AAnalyticsWyhTileType: AnalyticsIdentifier = "wyh.tile.type"
    static let AAnalyticsWyhTileHasImage: AnalyticsIdentifier = "wyh.tile.hasImage"
    static let AAnalyticsWyhLinkTitle: AnalyticsIdentifier = "wyh.link.title"
    static let AAnalyticsPropertyCode: AnalyticsIdentifier = "propertyCode"
    static let AAnalyticsBrandCode: AnalyticsIdentifier = "brandCode"
    static let AAnalyticsPropertyCity: AnalyticsIdentifier = "propertyCity"
    static let AAnalyticsPropertyCountry: AnalyticsIdentifier = "propertyCountry"
    static let AAnalyticsEndDate: AnalyticsIdentifier = "endDate"
    static let AAnalyticsIsSMB: AnalyticsIdentifier = "isSMB"
    static let AAnalyticsDaysToCheckin: AnalyticsIdentifier = "daysToCheckin"
    static let AAnalyticsTripStatus: AnalyticsIdentifier = "tripStatus"
}

struct TripsAnalytics {
    private init() {}
}

// MARK: - Trips Landing Page - Guest
extension TripsAnalytics {
    enum TripsGuestLandingPage: AnalyticsEvent {
        case screenViewed
        case loginCTA
        case findReservationsCTA

        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .loginCTA: .action("SignInClick")
            case .findReservationsCTA: .action("FindYouReservationClick")
            }
        }

        var pageName: String {
            "My Reservations"
        }

        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .loginCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=Sign In"]
            case .findReservationsCTA:
                [.AAnalyticsLinkClicks: 1,
                 .AAnalyticsUri: "\(pageName):loc=Body:linkDescription=Find Your Reservation"]
            }
        }
    }
}

// MARK: - Trips Find Reservation
extension TripsAnalytics {
    enum TripsFindReservation: AnalyticsEvent {
        case screenViewed
        
        var type: AnalyticsEventType {
            .state
        }
        
        var pageName: String {
            "My Trips|Find a Reservation"
        }
        
        var properties: [AnalyticsIdentifier : any Codable]? {
            nil
        }
    }
}


// MARK: - Current Trips
extension TripsAnalytics {
    enum TripsCurrentTrips: AnalyticsEvent {
        case screenViewed
        case call(Trip)
        case share(Trip)
        case map(Trip)
        case modifyReservation(Trip)
        case serviceRequest(Trip)
        case checkout(Trip)
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .call: .action("\(pageName)|Quick Action|Call")
            case .share: .action("\(pageName)|Quick Action|Share")
            case .map: .action("\(pageName)|Quick Action|Get Directions")
            case .modifyReservation: .action("\(pageName)|Quick Action|Modify Reservation")
            case .serviceRequest: .action("\(pageName)|Quick Action|Request Services")
            case .checkout: .action("\(pageName)|Quick Action|Check Out")
            }
        }
        
        var pageName: String {
            "Active Stay|Current"
        }
        
        var properties: [AnalyticsIdentifier : any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .share(let trip):
                TripsAnalytics.commonParametersWith(trip)
            case .call(let trip):
                TripsAnalytics.commonParametersWith(trip)
            case .map(let trip):
                TripsAnalytics.commonParametersWith(trip)
            case .modifyReservation(let trip):
                TripsAnalytics.commonParametersWith(trip)
            case .serviceRequest(let trip):
                TripsAnalytics.commonParametersWith(trip)
            case .checkout(let trip):
                TripsAnalytics.commonParametersWith(trip)
            }
        }
    }
}

// MARK: - Past Trips
extension TripsAnalytics {
    enum TripsPastTrips: AnalyticsEvent {
        case screenViewed
        
        var type: AnalyticsEventType {
            .state
        }
        
        var pageName: String {
            "Active Stay|Past Stays"
        }
        
        var properties: [AnalyticsIdentifier : any Codable]? {
            nil
        }
    }
}

// MARK: - Cancelled Trips
extension TripsAnalytics {
    enum TripsCancelledTrips: AnalyticsEvent {
        case screenViewed
        
        var type: AnalyticsEventType {
            .state
        }
        
        var pageName: String {
            "Active Stay|Cancelled"
        }
        
        var properties: [AnalyticsIdentifier : any Codable]? {
            nil
        }
    }
}

// MARK: - Missing Stay
extension TripsAnalytics {
    enum TripsMissingStay: AnalyticsEvent {
        case screenViewed
        
        var type: AnalyticsEventType {
            .state
        }
        
        var pageName: String {
            "Active Stay|Past Stays|Find a Missing Stay"
        }
        
        var properties: [AnalyticsIdentifier : any Codable]? {
            nil
        }
    }
}

// MARK: - CheckOut
extension TripsAnalytics {
    enum TripsCheckOut: AnalyticsEvent {
        case screenViewed
        
        var type: AnalyticsEventType {
            .state
        }
        
        var pageName: String {
            "Active Stay|Check Out"
        }
        
        var properties: [AnalyticsIdentifier : any Codable]? {
            nil
        }
    }
}

// MARK: - Service Request
extension TripsAnalytics {
    enum TripsServiceRequest: AnalyticsEvent {
        case screenViewed

        var type: AnalyticsEventType {
            .state
        }

        var pageName: String {
            "Active Stay|Service Requests"
        }

        var properties: [AnalyticsIdentifier : any Codable]? {
            nil
        }
    }
}


// MARK: - Trips Detail Page
extension TripsAnalytics {
    enum TripsDetailPage: AnalyticsEvent {

        case screenViewed
        case heroUpdates(Trip)
        case DiningViewAll(Trip)
        case DiningOption(Trip)
        case wyhTile(String, Bool, Trip)
        case wyhLink(String, Trip)
        case viewReservationDetail(Trip)

        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .heroUpdates: .action("Guest Experience|Hero|Updates")
            case .DiningViewAll: .action("Guest Experience|Dining|View All")
            case .DiningOption: .action("Guest Experience|Dining|Dining Option")
            case .wyhTile: .action("Guest Experience|While You're Here|Tile")
            case .wyhLink: .action("Guest Experience|While You're Here|List Link")
            case .viewReservationDetail: .action("Guest Experience|Reservation Hub|View Details")
            }
        }

        var pageName: String {
            "Active Stay|Guest Experience"
        }

        var properties: [AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed:
                nil
            case .heroUpdates(let trip):
                TripsAnalytics.commonParametersWith(trip)
            case .DiningViewAll(let trip):
                TripsAnalytics.commonParametersWith(trip)
            case .DiningOption(let trip):
                TripsAnalytics.commonParametersWith(trip)
            case .wyhTile(let type, let hasImage, let trip):
                [.AAnalyticsWyhTileType: type,
                 .AAnalyticsWyhTileHasImage: hasImage
                ] + TripsAnalytics.commonParametersWith(trip)
            case .wyhLink(let title, let trip):
                [.AAnalyticsWyhLinkTitle: title] + TripsAnalytics.commonParametersWith(trip)
            case .viewReservationDetail(let trip):
                TripsAnalytics.commonParametersWith(trip)
            }
        }

        enum QuickAction: AnalyticsEvent {

            case unlockDoor(Trip)
            case addToCalendar(Trip)
            case modifyReservation(Trip)
            case getDirections(Trip)
            case requestService(Trip)
            case message(Trip)
            case trackShuttle(Trip)
            case callUs(Trip)
            case addToWishList(Trip)
            case share(Trip)
            case orderFood(Trip)
            case reserveAnUberRide(Trip)
            case contactSonder(Trip)
            case other(Trip)

            var type: AnalyticsEventType {
                let prefix = "Guest Experience|Quick Action"
                return
                switch self {
                case .unlockDoor: .action("\(prefix)|Unlock Door")
                case .addToCalendar: .action("\(prefix)|Add to Calendar")
                case .modifyReservation: .action("\(prefix)|Modify Reservation")
                case .getDirections: .action("\(prefix)|Get Directions")
                case .requestService: .action("\(prefix)|Request Services")
                case .message: .action("\(prefix)|Message")
                case .trackShuttle: .action("\(prefix)|Track Shuttle")
                case .callUs: .action("\(prefix)|Call")
                case .addToWishList: .action("\(prefix)|Wishlist")
                case .share: .action("\(prefix)|Share")
                case .orderFood: .action("\(prefix)|Order Food")
                case .reserveAnUberRide: .action("\(prefix)|Request Uber")
                case .contactSonder: .action("\(prefix)|Contact Sonder")
                case .other: .action(prefix)
                }
            }

            var pageName: String {
                "Active Stay|Guest Experience"
            }

            var properties: [AnalyticsIdentifier: any Codable]? {
                switch self {
                case .unlockDoor(let trip): TripsAnalytics.commonParametersWith(trip)
                case .addToCalendar(let trip): TripsAnalytics.commonParametersWith(trip)
                case .modifyReservation(let trip): TripsAnalytics.commonParametersWith(trip)
                case .getDirections(let trip): TripsAnalytics.commonParametersWith(trip)
                case .requestService(let trip): TripsAnalytics.commonParametersWith(trip)
                case .message(let trip): TripsAnalytics.commonParametersWith(trip)
                case .trackShuttle(let trip): TripsAnalytics.commonParametersWith(trip)
                case .callUs(let trip): TripsAnalytics.commonParametersWith(trip)
                case .addToWishList(let trip): TripsAnalytics.commonParametersWith(trip)
                case .share(let trip): TripsAnalytics.commonParametersWith(trip)
                case .orderFood(let trip): TripsAnalytics.commonParametersWith(trip)
                case .reserveAnUberRide(let trip): TripsAnalytics.commonParametersWith(trip)
                case .contactSonder(let trip): TripsAnalytics.commonParametersWith(trip)
                case .other(let trip): TripsAnalytics.commonParametersWith(trip)
                }
            }
        }
    }

    enum TripReservationDetailPage: AnalyticsEvent {

        case screenViewed
        case reservationDetailBannerSwipe(Int, Trip)
        case roomDetailsCTA(Trip)
        case chargeSummary(Trip)
        case paymentInfo(Trip)
        case bookAnotherRoom(Trip)
        case modifyDates(Trip)
        case cancelReservation(Trip)
        case cancelModifyPolicyExpand(Trip)
        case preferencesAccessibilityExpand(Trip)
        case additionalChargesExpand(Trip)
        case hotelMessagesExpand(Trip)

        var type: AnalyticsEventType {
            let prefix = "Reservation Details"
            return
            switch self {
            case .screenViewed: .state
            case .reservationDetailBannerSwipe: .action("\(prefix)|Banner|Swipe")
            case .roomDetailsCTA: .action("\(prefix)|Room Details|CTA")
            case .chargeSummary: .action("\(prefix)|Charge Summary|Tap")
            case .paymentInfo: .action("\(prefix)|Payment Info|Tap")
            case .bookAnotherRoom: .action("\(prefix)|Book Another Room|Tap")
            case .modifyDates: .action("\(prefix)|Modify Dates|Tap")
            case .cancelReservation: .action("\(prefix)|Cancel Reservation|Tap")
            case .cancelModifyPolicyExpand: .action("\(prefix)|Cancel Modify Policy|Expand")
            case .preferencesAccessibilityExpand: .action("\(prefix)|Preferences Accessibility|Expand")
            case .additionalChargesExpand: .action("\(prefix)|Additional Charges|Expand")
            case .hotelMessagesExpand: .action("\(prefix)|Hotel Messages|Expand")
            }
        }

        var pageName: String {
            "Trips|Reservation Detail"
        }

        var properties: [Common.AnalyticsIdentifier: any Codable]? {
            switch self {
            case .screenViewed: nil
            case .reservationDetailBannerSwipe(let index, let trip): ["bannerIndex": index] + TripsAnalytics.commonParametersWith(trip)
            case .roomDetailsCTA(let trip): TripsAnalytics.commonParametersWith(trip)
            case .chargeSummary(let trip): TripsAnalytics.commonParametersWith(trip)
            case .paymentInfo(let trip): TripsAnalytics.commonParametersWith(trip)
            case .bookAnotherRoom(let trip): TripsAnalytics.commonParametersWith(trip)
            case .modifyDates(let trip): TripsAnalytics.commonParametersWith(trip)
            case .cancelReservation(let trip): TripsAnalytics.commonParametersWith(trip)
            case .cancelModifyPolicyExpand(let trip): TripsAnalytics.commonParametersWith(trip)
            case .preferencesAccessibilityExpand(let trip): TripsAnalytics.commonParametersWith(trip)
            case .additionalChargesExpand(let trip): TripsAnalytics.commonParametersWith(trip)
            case .hotelMessagesExpand(let trip): TripsAnalytics.commonParametersWith(trip)
            }
        }
    }

    private static func commonParametersWith(_ trip: Trip) -> [AnalyticsIdentifier: any Codable] {
        [.AAnalyticsPropertyCode: trip.property.id,
         .AAnalyticsBrandCode: trip.property.brand.code,
         .AAnalyticsPropertyCity: trip.property.address.city,
         .AAnalyticsPropertyCountry: trip.property.address.country?.code ?? "",
         .AAnalyticsEndDate: "\(trip.departureDate.year)-\(trip.departureDate.month)-\(trip.departureDate.day)",
         .AAnalyticsIsSMB: trip.reservation.creator == .smb,
         .AAnalyticsDaysToCheckin: trip.arrivalDate.days(since: LocalDate.today()),
         .AAnalyticsTripStatus: trip.phase.toString
        ]
    }
}

extension QuickAction {
    func toEventWith(_ trip: Trip) -> TripsAnalytics.TripsDetailPage.QuickAction {
        switch self {
        case .unlockDoor:
            return .unlockDoor(trip)
        case .addToCalendar:
            return .addToCalendar(trip)
        case .modifyReservation:
            return .modifyReservation(trip)
        case .getDirections:
            return .getDirections(trip)
        case .requestServices:
            return .requestService(trip)
        case .message:
            return .message(trip)
        case .callUs:
            return .callUs(trip)
        case .addToWishlist:
            return .addToWishList(trip)
        case .share:
            return .share(trip)
        case .orderFood:
            return .orderFood(trip)
        case .reserveAnUberRide:
            return .reserveAnUberRide(trip)
        default:
            return .other(trip)
        }
    }
}
