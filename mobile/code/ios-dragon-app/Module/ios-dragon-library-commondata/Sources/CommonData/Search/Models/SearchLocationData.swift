//
//  SearchLocationData.swift
//  CommonData
//
//  Created by Bain Kennedy on 8/18/2025.
//

import Foundation
import CoreLocation

/// Lightweight data structure for search location
/// Used for cross-module data sharing
public struct SearchLocationData: Codable, Equatable, Hashable, Sendable {
    public static let defaultDistance: Double = 160000
    public var label: String
    public var coordinate: CLLocationCoordinate2D?
    public var distance: Double
    public var countryCode: String?
    public var stateCode: String?
    
    public init(
        label: String,
        coordinate: CLLocationCoordinate2D?,
        distance: Double = SearchLocationData.defaultDistance,
        countryCode: String? = nil,
        stateCode: String? = nil
    ) {
        self.label = label
        self.coordinate = coordinate
        self.distance = distance
        self.countryCode = countryCode
        self.stateCode = stateCode
    }
    
    /// Default location for Shanghai
    public static var shanghaiDefault: SearchLocationData {
        SearchLocationData(
            label: "上海",
            coordinate: CLLocationCoordinate2D(latitude: 31.2304, longitude: 121.4737),
            distance: SearchLocationData.defaultDistance,
            countryCode: "CN",
            stateCode: nil
        )
    }
}

// MARK: - Codable support for CLLocationCoordinate2D

extension CLLocationCoordinate2D: @retroactive Codable {
    enum CodingKeys: String, CodingKey {
        case latitude
        case longitude
    }
    
    public func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: CodingKeys.self)
        try container.encode(latitude, forKey: .latitude)
        try container.encode(longitude, forKey: .longitude)
    }
    
    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        let latitude = try container.decode(Double.self, forKey: .latitude)
        let longitude = try container.decode(Double.self, forKey: .longitude)
        self.init(latitude: latitude, longitude: longitude)
    }
}

extension CLLocationCoordinate2D: @retroactive Equatable {
    public static func == (lhs: CLLocationCoordinate2D, rhs: CLLocationCoordinate2D) -> Bool {
        lhs.latitude == rhs.latitude && lhs.longitude == rhs.longitude
    }
}

extension CLLocationCoordinate2D: @retroactive Hashable {
    public func hash(into hasher: inout Hasher) {
        hasher.combine(latitude)
        hasher.combine(longitude)
    }
}
