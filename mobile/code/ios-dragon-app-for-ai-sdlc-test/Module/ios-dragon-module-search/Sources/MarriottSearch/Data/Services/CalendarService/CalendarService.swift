//
//  CalendarService.swift
//  MarriottSearch
//
//  Created by Ethan on 2026/1/22.
//

import Foundation
import Common
import CommonData
import UXL

protocol CalendarService: Sendable {
    
    func calendarRatesByPropertyStream(propertyId: String, startDate: Date, endDate: Date, searchCriteria: NewSearchCriteria) -> AsyncThrowingStream<CalendarRateResponse, Error>
}

struct UXLCalendarService: CalendarService {
    
    private let fetcher: FetcherAsync
    
    init(fetcher: FetcherAsync) {
        self.fetcher = fetcher
    }
    
    func calendarRatesByPropertyStream(propertyId: String, startDate: Date, endDate: Date, searchCriteria: NewSearchCriteria) -> AsyncThrowingStream<CalendarRateResponse, Error> {
        AsyncThrowingStream { stream in
            Task {
                let checkInDate = searchCriteria.dates.checkIn
                let checkOutDate = searchCriteria.dates.checkOut
                let numberOfDays = Calendar.current.dateComponents([.day], from: checkInDate, to: checkOutDate).day ?? 1
                let numberOfRooms = searchCriteria.roomsAndGuests.roomsCount
                let numberInParty = searchCriteria.roomsAndGuests.totalGuestsCount
                let childAges = searchCriteria.roomsAndGuests.childrenAges

                print("🔧 [UXLSearchService] Building calendar query:")
                print("  Property: \(propertyId)")
                print("  Query range: \(startDate) to \(endDate)")
                print("  Shop search check-in: \(checkInDate)")
                print("  Shop search check-out: \(checkOutDate)")
                print("  numberOfDays: \(numberOfDays)")
                print("  numberOfRooms: \(numberOfRooms)")
                print("  numberInParty: \(numberInParty)")
                print("  rateTypes count: \(searchCriteria.rateCategories.count)")
                
                let rateRequestTypes: [ShopUXLGraph.CalendarSearchRateRequestTypeOption] = {
                    if searchCriteria.rateCategories.contains(.points) {
                        return [ShopUXLGraph.CalendarSearchRateRequestTypeOption(
                            type: .some(.case(.redemption)),
                            value: "MW1"
                        )]
                    }
                    
                    if searchCriteria.rateCategories == [.standard] {
                        return [ShopUXLGraph.CalendarSearchRateRequestTypeOption(
                            type: .some(.case(.standard)),
                            value: ""
                        )]
                    }
                    
                    let firstClusterRate = searchCriteria.rateCategories.compactMap {
                        switch $0 {
                        case let .cluster(code, _):
                            return ShopUXLGraph.CalendarSearchRateRequestTypeOption(
                                type: .some(.case(.specialRates)),
                                value: .some(code)
                            )
                        default:
                            return nil
                        }
                    }.first
                    
                    return firstClusterRate.map { [$0] } ?? []
                }()

                let searchOptionsInput: ShopUXLGraph.CalendarSearchOptionsInput = .init(
                    startDate: startDate.apolloInput,
                    endDate: endDate.apolloInput,
                    numberOfDays: Int32(1),
                    numberOfRooms: .some(Int32(numberOfRooms)),
                    numberInParty: .some(Int32(numberInParty)),
                    childAges: .some(childAges.map { Int32($0) }),
                    rateRequestTypes: rateRequestTypes
                )

                print("  rateRequestTypes after mapping: \(searchOptionsInput.rateRequestTypes)")

                let searchInput = ShopUXLGraph.CalendarSearchByPropertyInput(propertyId: propertyId, options: searchOptionsInput)
                let query = ShopUXLGraph.IOSChinaProductsByPropertyQuery(search: searchInput)

                print("🚀 [UXLSearchService] Executing GraphQL query for \(propertyId)")
                
                do {
                    let myStream = try fetcher.fetchStream(query: query)
                    
                    for try await result in myStream {
                        guard let data = result.data else { continue }
                        
                        let sendableResponse = data.mapToCalendarRateResponse(
                            propertyId: propertyId,
                            startDate: startDate,
                            endDate: endDate
                        )
                        
                        stream.yield(sendableResponse)
                    }
                    
                    stream.finish()
                } catch {
                    stream.finish(throwing: error)
                }
            }
        }
    }
}
