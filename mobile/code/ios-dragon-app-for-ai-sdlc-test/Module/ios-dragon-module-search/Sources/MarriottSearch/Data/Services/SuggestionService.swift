//
//  UXLSuggestionService.swift
//  MarriottShop
//
//  Created by Bain Kennedy on 8/5/25.
//

import Foundation
import UXL
import CoreLocation
import CommonData

protocol SuggestionService: Sendable {
    func suggestions(for query: String, sessionId: String?) -> any AsyncSequence<[any PlaceSuggestion], any Error>
    func suggestionDetail(with placeId: String, sessionId: String?) -> any AsyncSequence<any Place, any Error>
    func suggestions(for query: String) async throws -> Place
    func suggestedCities() throws -> [CitySuggestion]
}

protocol PlaceLocation: Sendable, Hashable {
    var latitude: Double? { get }
    var longitude: Double? { get }
    var address: String? { get }
    var city: String? { get }
    var state: String? { get }
    var country: String? { get }
    var countryName: String? { get }
}

extension PlaceLocation {
    var coordinate: CLLocationCoordinate2D? {
        guard let latitude, let longitude else {
            return nil
        }
        return CLLocationCoordinate2D(latitude: latitude, longitude: longitude)
    }
}


protocol Place: Sendable {
    var placeId: String { get }
    var description: String? { get }
    var distance: Double? { get }
    var placeLocation: (any PlaceLocation)? { get }
//    var url: String? { get }
}

protocol PlaceSuggestion: Identifiable, Hashable, Sendable {
    var placeId: String { get }
    var description: String? { get }
    var primaryDescription: String? { get }
    var secondaryDescription: String? { get }
}

public struct CitySuggestion: Codable, Hashable, Equatable, Sendable {
    public let name: String
    public let isTopCity: Bool
    public let isQuickCity: Bool
    public let media: String?
    public let desc: String
    public var center: CLLocationCoordinate2D
    public var distance: Double?
}

struct CitySection: Identifiable {
    let id: String       // the initial letter
    let cities: [CitySuggestion] // sorted list under that letter
}

struct UXLSuggestionService: SuggestionService {
    let fetcher: FetcherAsync
    
    init(fetcher: FetcherAsync) {
        self.fetcher = fetcher
    }
    
    func suggestions(for query: String, sessionId: String?) -> any AsyncSequence<[any PlaceSuggestion], any Error> {
        var id: GraphQLNullable<String> {
            if let sessionId {
                return GraphQLNullable<String>.some(sessionId)
            } else {
                return GraphQLNullable<String>.null
            }
        }
        
        let query = ShopUXLGraph.IOSChinaShopSuggestionsQuery(query: query, sessionId: id)
        
        do {
            let result = try fetcher.fetchStream(query: query)
            
            return result.compactMap { item in
                item.data?.suggestedPlaces?.edges
                    .compactMap { $0 }
                    .compactMap { $0.node }
            }
        } catch {
            return AsyncThrowingStream { continuation in
                continuation.finish(throwing: error)
            }
        }
    }
    
    func suggestionDetail(with placeId: String, sessionId: String?) -> any AsyncSequence<any Place, any Error> {
        var id: GraphQLNullable<String> {
            if let sessionId {
                return GraphQLNullable<String>.some(sessionId)
            } else {
                return GraphQLNullable<String>.null
            }
        }
        
        let query = ShopUXLGraph.IOSChinaShopSuggestionDetailsQuery(placeId: placeId, sessionId: id)
        
        do {
            let result = try fetcher.fetchStream(query: query)
            return result.compactMap { item in
                item.data?.suggestedPlaceDetails
            }
        } catch {
            return AsyncThrowingStream { continuation in
                continuation.finish(throwing: error)
            }
        }
    }
    
    func suggestions(for query: String) async throws -> any Place {
        let query = ShopUXLGraph.IOSChinaShopSuggestionsQuery(query: query, sessionId: .none)
        guard let placeId = try await fetcher.fetch(query: query)
            .data?.suggestedPlaces?.edges
            .compactMap(\.self)
            .compactMap(\.node)
            .first?.id else {
            throw SuggestionError.placeIdNotFound
        }
        
        let detailQuery = ShopUXLGraph.IOSChinaShopSuggestionDetailsQuery(placeId: placeId, sessionId: .none)
        guard let place = try await fetcher.fetch(query: detailQuery).data?.suggestedPlaceDetails else {
            throw SuggestionError.placeDetailNotFound
        }
        return place
    }
    
    public func suggestedCities() throws -> [CitySuggestion] {
        let bundle = Bundle.module
        guard let jsonURL = bundle.url(forResource: "SuggestionCities", withExtension: "json") else {
            assertionFailure("Could not find cities.json")
            return []
        }
        
        let jsonData = try Data(contentsOf: jsonURL)
        return try JSONDecoder().decode([CitySuggestion].self, from: jsonData)
    }
}

enum SuggestionError: Error {
    case placeIdNotFound
    case placeDetailNotFound
}

extension ShopUXLGraph.IOSChinaShopSuggestionsQuery.Data.SuggestedPlaces.Edge.Node: PlaceSuggestion {
    public var id: String { placeId }
}

extension ShopUXLGraph.IOSChinaShopSuggestionDetailsQuery.Data.SuggestedPlaceDetails.Location: PlaceLocation {
    
}

extension ShopUXLGraph.IOSChinaShopSuggestionDetailsQuery.Data.SuggestedPlaceDetails: Place {
    var placeLocation: (any PlaceLocation)? { location }
}

extension ShopUXLGraph.IOSChinaShopSuggestionsQuery: BasicAuthOnlyOperation {}
extension ShopUXLGraph.IOSChinaShopSuggestionDetailsQuery: BasicAuthOnlyOperation {}
