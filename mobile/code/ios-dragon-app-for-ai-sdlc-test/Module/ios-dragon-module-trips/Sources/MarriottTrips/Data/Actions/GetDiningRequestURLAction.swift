//
//  GetDiningRequestURLAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData

/// Action to get a dining request URL for a trip.
struct GetDiningRequestURLAction: DataStoreAction {
    let tripId: String

    var description: String { "Get Dining Request URL" }

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws -> URLRequest {
        guard let trip = state.getTrip(withID: tripId) else {
            throw DataStoreError.tripNotFound(tripId: tripId, context: (self, requestId))
        }
        guard let propertyId = trip.property.id else {
            throw DataStoreError.missingPropertyId(context: (self, requestId))
        }
        let altCustomerId = try service.getAuthenticatedCustomerId()

        let crmToken = try await service.crmToken(type: .mobileDining, altCustomerId: altCustomerId, propertyCode: propertyId)
        let url = try await buildDiningUrl(trip: trip, state: state, service: service, altCustomerId: altCustomerId)
        var urlRequest = URLRequest(url: url)
        urlRequest.httpMethod = "GET"
        urlRequest.setValue(crmToken.token, forHTTPHeaderField: "identifier")

        return urlRequest
    }

}

// MARK: - Private Helpers

private extension GetDiningRequestURLAction {
    
    @MainActor
    func buildDiningUrl(trip: Trip, state: TripsDataState, service: UXLService, altCustomerId: String) async throws -> URL {
        var diningUrl = state.diningConfiguration.baseUrl
        if let propertyId = trip.property.id {
            for try await restaurants in await service.propertyRestaurants(propertyId: propertyId, limit: 20, offset: 0).discardingError() {
                if let propertyUrl = restaurants.first(where: { $0.onProperty })?.url {
                    diningUrl = propertyUrl
                }
            }
        }

        let IRIS_WEB_VIEW_URL_MARSHA_CODE = "MCODE"
        let IRIS_WEB_VIEW_URL_ARRIVAL_DATE = "ARRDATE"
        let IRIS_WEB_VIEW_URL_CHECK_OUT_DATE = "CODATE"
        let IRIS_WEB_VIEW_URL_RESERVATION_CONFIRMATION = "RCONF"
        let IRIS_WEB_VIEW_URL_LAST_NAME = "LNAME"
        let IRIS_WEB_VIEW_URL_GUEST_ALTERNATE_ID = "GSTID"
        let IRIS_WEB_VIEW_URL_BRAND_ID = "BRAND"
        let IRIS_WEB_VIEW_URL_LANGUAGE = "LANG"
        let IRIS_WEB_VIEW_URL_TRIP_ID = "TRIPID"
        let IRIS_WEB_VIEW_URL_ITEM_ID = "STAYID"
        let IRIS_WEB_VIEW_URL_MEMBER_LEVEL = "MEMBERLEVEL"
        let IRIS_WEB_VIEW_URL_IN_HOUSE = "INHOUSE"
        let IRIS_WEB_VIEW_URL_ROOM_NUMBER = "ROOMNUM"

        let arrivalDateTime = "\(trip.arrivalDate.year)-\(trip.arrivalDate.month)-\(trip.arrivalDate.day)T\(trip.stay.checkIn.estimatedArrivalTime?.toUXL() ?? "00:00:00")"
        let departureDateTime = "\(trip.departureDate.year)-\(trip.departureDate.month)-\(trip.departureDate.day)T\(trip.stay.checkOut.estimatedDepartureTime?.toUXL() ?? "00:00:00")"

        guard var urlComponents = URLComponents(string: diningUrl) else {
            throw DataStoreError.invalidUrl
        }
        var queryItems = [
            URLQueryItem(name: IRIS_WEB_VIEW_URL_MARSHA_CODE, value: trip.property.id),
            URLQueryItem(name: IRIS_WEB_VIEW_URL_ARRIVAL_DATE, value: arrivalDateTime),
            URLQueryItem(name: IRIS_WEB_VIEW_URL_CHECK_OUT_DATE, value: departureDateTime),
            URLQueryItem(name: IRIS_WEB_VIEW_URL_RESERVATION_CONFIRMATION, value: trip.confirmationNumber),
            URLQueryItem(name: IRIS_WEB_VIEW_URL_LAST_NAME, value: trip.guestInfo.primaryGuest.givenName),
            URLQueryItem(name: IRIS_WEB_VIEW_URL_GUEST_ALTERNATE_ID, value: altCustomerId),
            URLQueryItem(name: IRIS_WEB_VIEW_URL_BRAND_ID, value: trip.property.brand.code),
            URLQueryItem(name: IRIS_WEB_VIEW_URL_LANGUAGE, value: "zh"),
            URLQueryItem(name: IRIS_WEB_VIEW_URL_TRIP_ID, value: trip.confirmationNumber),
            URLQueryItem(name: IRIS_WEB_VIEW_URL_ITEM_ID, value: trip.itemId),
            URLQueryItem(name: IRIS_WEB_VIEW_URL_MEMBER_LEVEL, value: state.loyaltyInfo?.tierLevelType.rawValue),
            URLQueryItem(name: IRIS_WEB_VIEW_URL_IN_HOUSE, value: "\(trip.stay.checkInStatus == .checkedInHouse)"),
        ]

        if let roomNumber = trip.stay.rooms.first?.number {
            queryItems.append(URLQueryItem(name: IRIS_WEB_VIEW_URL_ROOM_NUMBER, value: roomNumber))
        }

        urlComponents.queryItems = queryItems

        guard let constructedUrl = urlComponents.url else {
            throw DataStoreError.invalidUrl
        }
        return constructedUrl
    }
    
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == GetDiningRequestURLAction {
    static func getDiningRequest(_ trip: Trip) -> Self {
        GetDiningRequestURLAction(tripId: trip.id)
    }
}
