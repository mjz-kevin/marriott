//
//  SearchModule+Deeplink.swift
//  MarriottSearch
//
//  Created by Ethan on 2026/1/23.
//

import Foundation
import Common
import CommonUI
import CommonData
import SwiftUI

extension SearchModule: DeeplinkModule {
    
    public func handleDeeplink(url: URL) -> Bool {
        
        let parameters = url.lowercasedQueryParameters

        if parameters["app"] == "resvlink" {
            guard deeplinkModule, let reslinkParameters = ReslinkParameters(with: url) else {
                return false
            }
            deepLinkEnvironment.deeplinkResource = .init(.groupBooking(parameters: reslinkParameters))
            return true
        }
        
        let specialRate = parameters["sr"]
        let rooms = parameters["rooms"].flatMap(Int.init)
        let guests = parameters["guests"].flatMap(Int.init)

        let (_checkinDate, _checkoutDate) = validatedCICO(checkinDate: parameters["ci"].map {
            DateFormatter.date(string: $0, format: .compactDate)
        } ?? nil, checkoutDate: parameters["co"].map {
            DateFormatter.date(string: $0, format: .compactDate)
        } ?? nil)
        
        let dates = safeLet(_checkinDate, _checkoutDate) {
            ($0, $1)
        }
        
        let flexdates = parameters["flexdates"].flatMap {
            if $0.lowercased() == "true" { return true }
            if $0.lowercased() == "false" { return false }
            return nil
        }
        
        let quetyType: DeeplinkResource.SearchResultsParameter.QueryType?
        let city = parameters["ct"]
        if let brands = parameters["mb"].map { $0.components(separatedBy: ",") } {
            quetyType = .brands(city: city, codes: brands)
        } else {
            if let properties = parameters["m"]?.components(separatedBy: ",") {
                quetyType = .properties(properties)
            } else if let city {
                quetyType = .city(city)
            } else if let country = parameters["cn"] {
                quetyType = .country(country)
            } else {
                quetyType = nil
            }
        }
        
        let altsearchValues: [String]? = parameters["altsearch"].flatMap {
            ["true", "false"].contains($0.lowercased()) ? nil : $0.lowercased().components(separatedBy: ",")
        }
        
        let facets: [String]? = altsearchValues?.filter {
            [Property.Facet.golf, .beachAccess, .tennis, .familyFriendly, .spaCenter, .swimmingPool, .resortHotel].map(\.rawValue).contains($0)
        }
        
        let newProperty = altsearchValues?.contains("new")
        
        let searchParameter = DeeplinkResource.SearchResultsParameter(specialRate: specialRate,
                                                                      rooms: rooms,
                                                                      guests: guests,
                                                                      dates: dates,
                                                                      flexdates: flexdates,
                                                                      facets: facets,
                                                                      newProperty: newProperty,
                                                                      queryType: quetyType)
        
        if deeplinkModule {
            switch url.fidName?.lowercased() {
            case "sr":
                deepLinkEnvironment.deeplinkResource = .init(.searchResults(parameter: searchParameter, mbopOffer: nil))
            case "mbo":
                if let oid = parameters["oid"]?.lowercased() {
                    deepLinkEnvironment.deeplinkResource = .init(.mbop(oid: oid))
                }
                
            case "hi":
                if let propertyCode = parameters["m"] {
                    deepLinkEnvironment.deeplinkResource = .init(.hotelDetail(propertyId: propertyCode,
                                                                         specialRate: specialRate))
                }
                
            case "rl":
                if let propertyCode = parameters["m"] {
                    deepLinkEnvironment.deeplinkResource = .init(.roomList(propertyId: propertyCode,
                                                                                 specialRate: specialRate,
                                                                                 dates: dates,
                                                                                 flexdates: flexdates))
                }
                
            default:
                deepLinkEnvironment.deeplinkResource = nil
                return false
            }
        } else {
            switch url.fidName?.lowercased() {
            case "bop":
                deepLinkEnvironment.deeplinkResource = .init(.searchHub(parameter: searchParameter))
                return true
            default:
                deepLinkEnvironment.deeplinkResource = nil
                return false
            }
        }
        
        return true
    }
}

extension SearchModule {
    
    struct DeeplinkView: View {
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        
        let delegate: SearchModuleDelegate?
        let searchDeeplinkResource: DeeplinkResource
        
        var body: some View {
            switch searchDeeplinkResource.type {
            case let .groupBooking(parameters):
                GroupBooking.Screen(parameters: parameters)
            case let .searchResults(parameter, offer):
                SearchResults.Screen().oneTimeTask {
                    mbopInfoEnvironment.offer = offer
                }
            case .mbop(let oid):
                SearchOffer.Screen(offerId: oid, property: nil)
            case let .hotelDetail(propertyId, specialRate):
                SearchHotelDetail.Screen(propertyId: propertyId).oneTimeTask {
                    var defaultCriteria = NewSearchCriteria.default
                    if let specialRate {
                        defaultCriteria.rateCategories = [Rate.Category.cluster(value: specialRate)]
                    }
                    searchCriteriaEnvironment.searchCriteria = defaultCriteria
                }
            case let .roomList(propertyId, specialRate, dates, flexdates):
                delegate.map {
                    AnyView($0.roomListView(for: propertyId).oneTimeTask {
                        var defaultCriteria = NewSearchCriteria.default
                        if let specialRate {
                            defaultCriteria.rateCategories = [Rate.Category.cluster(value: specialRate)]
                        }
                        if let dates {
                            defaultCriteria.dates.checkIn = dates.0
                            defaultCriteria.dates.checkOut = dates.1
                        }
                        if let flexdates {
                            defaultCriteria.dates.isFlexible = flexdates
                        }
                        searchCriteriaEnvironment.searchCriteria = defaultCriteria
                    })
                }
            case .searchHub: EmptyView()
            }
        }
    }
    
    func validatedCICO(checkinDate: Date?, checkoutDate: Date?) -> (Date?, Date?) {
        if checkinDate == nil, checkoutDate == nil { return (nil, nil) }
        let today = Date()
        let lastValidateDay = today.after350DaysOrMax
        let fallbackValue = (today, Calendar.current.date(byAdding: .day, value: 1, to: today))
        switch (checkinDate, checkoutDate) {
        case let (ci?, co?):
            if ci.isBetween(begin: today, end: lastValidateDay),
               co.isBetween(begin: today, end: lastValidateDay),
               ci < co {
                return (ci, co)
            }
        default: break
        }
        return fallbackValue
    }
}

@Observable
final class SearchDeepLinkEnvironment {
    var deeplinkResource: DeeplinkResource?
    
    init() {}
}

struct DeeplinkResource: Identifiable, Equatable {
    
    let id = UUID()
    let type: `Type`
    
    init(_ type: `Type`) {
        self.type = type
    }
    
    static func == (lhs: DeeplinkResource, rhs: DeeplinkResource) -> Bool {
        lhs.id == rhs.id
    }
}

extension DeeplinkResource {
    
    enum `Type` {
        case searchHub(parameter: SearchResultsParameter)
        case searchResults(parameter: SearchResultsParameter, mbopOffer: Offer?)
        case mbop(oid: String)
        case hotelDetail(propertyId: String, specialRate: String?)
        case roomList(propertyId: String, specialRate: String?, dates: (Date, Date)?, flexdates: Bool?)
        case groupBooking(parameters: ReslinkParameters)
    }
}

extension DeeplinkResource {
    
    var searchResultsParameter: SearchResultsParameter? {
        if case .searchResults(let parameter, _) = self.type { return parameter }
        return nil
    }
    
    var searchHubParameter: SearchResultsParameter? {
        if case .searchHub(let parameter) = self.type { return parameter }
        return nil
    }
}

extension DeeplinkResource {
    
    struct SearchResultsParameter {
        
        let specialRate: String?
        let rooms: Int?
        let guests: Int?
        let dates: (checkIn: Date, checkOut: Date)?
        let flexdates: Bool?
        let facets: [String]?
        let newProperty: Bool?
        let queryType: QueryType?
        
        init(specialRate: String?, rooms: Int?, guests: Int?, dates: (Date, Date)?, flexdates: Bool?, facets: [String]?, newProperty: Bool?, queryType: QueryType?) {
            self.specialRate = specialRate
            self.rooms = rooms
            self.guests = guests
            self.dates = dates
            self.flexdates = flexdates
            self.facets = facets
            self.newProperty = newProperty
            self.queryType = queryType
        }
    }
}

extension DeeplinkResource.SearchResultsParameter {
    
    enum QueryType {
        
        case country(String)
        case city(String)
        case properties([String])
        case brands(city: String?, codes: [String])
    }
}

private extension Date {

    var after350DaysOrMax: Date {
        Calendar.current.date(byAdding: .day, value: 350, to: self) ?? Date.distantFuture
    }
}
