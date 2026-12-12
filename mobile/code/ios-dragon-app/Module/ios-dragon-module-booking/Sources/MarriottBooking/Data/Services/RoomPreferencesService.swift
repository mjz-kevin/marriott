//
//  RoomPreferencesService.swift
//  MarriottBooking
//
//  Created by iwang632 on 2026/2/7.
//

import Foundation
import UXL
import CommonUI

final class RoomPreferencesService: Sendable {
    private let restAsync: RestAsync
    
    public init(restAsync: RestAsync) {
        self.restAsync = restAsync
    }
    
    func fetchPreferences(by id: String) async throws -> RoomPreferencesResponse? {
        let path = "/v2/consumers/\(id)/preferences"
        let result: Result<RoomPreferencesResponse, EAPIError> = await restAsync.request( method: .GET,
                                                                                          path: path,
                                                                                          params: nil,
                                                                                          cachePolicy: .reloadIgnoringLocalAndRemoteCacheData)
        return try result.get()
    }
}

struct RoomPreferencesResponse: Codable, Identifiable, Sendable {
    let id: String
    let preferences: [RoomPreferenceItem]?
    
    var toRoomAddOns: [CommerceCart.RoomAddOn] {
        preferences?.compactMap { $0.toRoomAddOn } ?? []
    }
}

struct RoomPreferenceItem: Codable, Identifiable, Sendable {
    struct RoomPreferenceCategory: Codable, Sendable {
        let code: String
        let description: String
    }
    struct ItemType: Codable, Sendable {
        let code: String
        let description: String
        let lookup: String
    }
    
    let id: String
    let description: String?
    
    var toRoomAddOn: CommerceCart.RoomAddOn {
        CommerceCart.RoomAddOn(id: id, description: description ?? "", statusCode: "NOT_OFFERED", ordinal: "1")
    }
}

