//
//  RateService.swift
//  CommonData
//
//  Created by Nobel on 2026/1/14.
//

import Common
import UXL
import Foundation
import CoreLocation
import os

public struct RateService: Sendable {
    private let fetcher: FetcherAsync
    private let logger = Logger(subsystem: "com.marriott.china.commondata", category: "RateService")
    
    public init(fetcher: FetcherAsync) {
        self.fetcher = fetcher
    }
}

// MARK: Public Methods
extension RateService {
    public func getLowestRates(
        for customerId: String? = nil,
        searchCriteria: NewSearchCriteria
    ) async throws -> [SearchLowestRate] {
        var searchCriteria = searchCriteria
        if searchCriteria.rateCategories == [.points] {
            searchCriteria.rateCategories.append(.standard)
        }
        
        let facets = buildFacets(from: searchCriteria)
        let optionsInput = buildSearchOptionsInput(searchCriteria: searchCriteria, customerId: customerId)
        let sort = buildSortOption(from: searchCriteria.sortOption)
        
        switch searchCriteria.searchFactor {
        case .location:
            let input = UXLCommonGraph.SearchLowestAvailableRatesByLocationInput(
                options: optionsInput,
                facets: facets
            )
            let result = try await executeLocationSearch(
                input: input,
                sort: sort
            )
            logger.info("LAR result count: \(result.count)")
            return result
        case .coordinate(let coordinate, let distance):
            let input = UXLCommonGraph.SearchLowestAvailableRatesByGeolocationInput(
                latitude: coordinate.latitude,
                longitude: coordinate.longitude,
                distance: .some(distance),
                options: optionsInput,
                facets: .some(facets)
            )
            let result = try await executeCoordinateSearch(
                input: input,
                sort: sort
            )
            logger.info("LAR result count: \(result.count)")
            return result
        case .nearby(let distance):
            let coordinate = try await CoreLocationService.default.updateCurrentLocation().coordinate
            let input = UXLCommonGraph.SearchLowestAvailableRatesByGeolocationInput(
                latitude: coordinate.latitude,
                longitude: coordinate.longitude,
                distance: .some(distance),
                options: optionsInput,
                facets: .some(facets)
            )
            let result = try await executeCoordinateSearch(
                input: input,
                sort: sort
            )
            logger.info("LAR result count: \(result.count)")
            return result
        case .properties(codes: let codes):
            let propertiesOptionsInput = buildSearchOptionsInput(
                searchCriteria: searchCriteria,
                customerId: customerId
            )
            let input = UXLCommonGraph.SearchLowestAvailableRatesByPropertyIdsInput(
                ids: codes,
                options: propertiesOptionsInput,
                facets: .some(facets)
            )
            let result = try await executePropertiesSearch(
                input: input,
                sort: sort
            )
            logger.info("LAR result count: \(result.count)")
            return result
        case .mapArea(let center):
            var distance = NewSearchCriteria.SearchFactor.defaultDistance
            var input = UXLCommonGraph.SearchLowestAvailableRatesByGeolocationInput(
                latitude: center.latitude,
                longitude: center.longitude,
                distance: .some(distance),
                options: optionsInput,
                facets: .some(facets)
            )
            let result = try await executeCoordinateSearch(
                input: input,
                sort: sort
            )
            if !result.isEmpty {
                logger.info("LAR result count: \(result.count)")
                return result
            }
            
            distance = NewSearchCriteria.SearchFactor.expandedDistance
            input.distance = .some(distance)
            let fallbackResult = try await executeCoordinateSearch(
                input: input,
                sort: sort
            )
            
            logger.info("LAR result count: \(fallbackResult.count)")
            return fallbackResult
        }
    }
    
    public func getRateCollection(clusterCode: String) async throws -> RateCollection {
        let result: Result<RateCollection, EAPIError> = await fetcher.request(
            method: .GET,
            path: "/v2/rate-collections/\(clusterCode)",
            params: nil
        )
        
        switch result {
        case .success(let data):
            return data
        case .failure(let apiError):
            throw apiError
        }
    }
}

private extension RateService {
    func fetchPropertyStarRatings(for ids: [String]) async -> [String: Double] {
        await BazaarVoiceService.shared.fetchRatings(for: ids).mapValues(\.averageRating)
    }
    
    func buildCustomerIdInput(from customerId: String?) -> GraphQLNullable<String> {
        customerId.map { .some($0) } ?? .none
    }
    
    func buildRateRequestTypes(from categories: [Rate.Category]) -> [UXLCommonGraph.SearchLowestAvailableRatesRateRequestOption] {
        categories.map { category in
            switch category {
            case .standard:
                    .init(type: .some(.case(.standard)))
            case .cluster(let value, _):
                    .init(type: .some(.case(.cluster)), value: .some(value))
            }
        }
    }
    
    func buildFacets(from searchCriteria: NewSearchCriteria) -> UXLCommonGraph.SearchLowestAvailableRatesFacetInput {
        var terms: [UXLCommonGraph.SearchLowestAvailableRatesFacetTermInput] = []
        
        if case .location(let country, let state) = searchCriteria.searchFactor {
            terms.append(
                .init(
                    type: .some(.init(.countries)),
                    dimensions: [country],
                )
            )
            
            if let state {
                terms.append(
                    .init(
                        type: .some(.init(.states)),
                        dimensions: [state],
                    )
                )
            }
        }
        
        if !searchCriteria.selectedBrandIds.isEmpty {
            terms.append(
                .init(
                    type: .some(.init(.brands)),
                    dimensions: .some(searchCriteria.selectedBrandIds.sorted()),
                )
            )
        }
        
        return UXLCommonGraph.SearchLowestAvailableRatesFacetInput(terms: .some(terms))
    }
    
    func buildSearchOptionsInput(
        searchCriteria: NewSearchCriteria,
        customerId: String?
    ) -> UXLCommonGraph.SearchLowestAvailableRatesOptionsInput {
        let rateRequestTypes = buildRateRequestTypes(from: searchCriteria.rateCategories)
        
        return UXLCommonGraph.SearchLowestAvailableRatesOptionsInput(
            startDate: searchCriteria.dates.checkIn.graphQLDateString,
            endDate: .some(searchCriteria.dates.checkOut.graphQLDateString),
            quantity: .some(Int32(searchCriteria.roomsAndGuests.roomsCount)),
            numberInParty: .some(Int32(searchCriteria.roomsAndGuests.totalGuestsCount)),
            childAges: .some(searchCriteria.roomsAndGuests.childrenAges.map { Int32($0) }),
            includeTaxesAndFees: .some(searchCriteria.includeTaxAndFees),
            includeUnavailableProperties: .some(!searchCriteria.roomAvaliableHotelOnly),
            rateRequestTypes: .some(rateRequestTypes),
            customerId: buildCustomerIdInput(from: customerId),
            includeMandatoryFees: .some(searchCriteria.includeTaxAndFees)
        )
    }
    
    func buildSortOption(from sortOption: NewSearchCriteria.SortOption) -> UXLCommonGraph.SearchLowestAvailableRatesSort {
        let graphQLSortOption: UXLCommonGraph.SearchLowestAvailableRatesSortOrder = switch sortOption {
        case .distance:
                .init(
                    field: .some(.case(.distance)),
                    direction: .some(.case(.asc))
                )
        case .lowestPrice:
                .init(
                    field: .some(.case(.price)),
                    direction: .some(.case(.asc))
                )
        case .highestPrice:
                .init(
                    field: .some(.case(.price)),
                    direction: .some(.case(.desc))
                )
        case .city:
                .init(
                    field: .some(.case(.city)),
                    direction: .some(.case(.asc))
                )
        case .guestRating:
                .init(
                    field: .some(.case(.guestRatings)),
                    direction: .some(.case(.desc))
                )
        }
        return UXLCommonGraph.SearchLowestAvailableRatesSort(
            fields: .some([graphQLSortOption])
        )
    }
    
    func processAndSortResults(_ results: [SearchLowestRate], sort: UXLCommonGraph.SearchLowestAvailableRatesSort) async -> [SearchLowestRate] {
        if sort.fields.first???.field == .some(.case(.guestRatings)) {
            let starRatings = await fetchPropertyStarRatings(for: results.map(\.propertyId))
            return results.sorted(by: {
                (starRatings[$1.propertyId] ?? 0) < (starRatings[$0.propertyId] ?? 0)
            })
        } else {
            return results
        }
    }
}

private extension RateService {
    func executePropertiesSearch(
        input: UXLCommonGraph.SearchLowestAvailableRatesByPropertyIdsInput,
        sort: UXLCommonGraph.SearchLowestAvailableRatesSort
    ) async throws -> [SearchLowestRate] {
        let query = UXLCommonGraph.IOSChinaLowestAvailableRateByPropertyIdsQuery(
            search: input,
            limit: 160,
            sort: .some(sort),
            offset: nil
        )
        let response = try await fetcher.fetch(query: query)
        let nodes = response.data?.search?.lowestAvailableRates?.searchByPropertyIds?.edges.compactMap(\.?.node) ?? []
        let result = nodes.compactMap(SearchLowestRate.init(_:))
        return await processAndSortResults(result, sort: sort)
    }
    
    func executeCoordinateSearch(
        input: UXLCommonGraph.SearchLowestAvailableRatesByGeolocationInput,
        sort: UXLCommonGraph.SearchLowestAvailableRatesSort
    ) async throws -> [SearchLowestRate] {
        let query = UXLCommonGraph.IOSChinaLowestAvailableRateByGeolocationQuery(
            search: input,
            limit: 199,
            sort: .some(sort),
            offset: nil
        )
        let response = try await fetcher.fetch(query: query)
        let nodes = response.data?.search?.lowestAvailableRates?.searchByGeolocation?.edges.compactMap(\.?.node) ?? []
        let result = nodes.compactMap(SearchLowestRate.init(_:))
        return await processAndSortResults(result, sort: sort)
    }
    
    func executeLocationSearch(
        input: UXLCommonGraph.SearchLowestAvailableRatesByLocationInput,
        sort: UXLCommonGraph.SearchLowestAvailableRatesSort
    ) async throws -> [SearchLowestRate] {
        let query = UXLCommonGraph.IOSChinaLowestAvailableRateByLocationQuery(
            search: input,
            limit: 249,
            sort: .some(sort),
            offset: 0
        )
        
        let response = try await fetcher.fetch(
            query: query,
            cachePolicy: .networkOnly,
            requestConfiguration: nil
        )
        let nodes = response.data?.search?.lowestAvailableRates?.searchByLocation?.edges.compactMap(\.?.node) ?? []
        let result = nodes.compactMap(SearchLowestRate.init)
        return await processAndSortResults(result, sort: sort)
    }
}

fileprivate extension SearchLowestRate {
    init?(_ node: UXLCommonGraph.IOSChinaSearchLowestAvailableRateConnectionFragment.Edge.Node) {
        guard let propertyId = node.property?.id,
              let rates = node.rates?.compactMap(\.self).compactMap({ $0.map { Rate(rate: $0) } }).compactMap(\.self) else { return nil }
        
        self.init(propertyId: propertyId, rates: rates, distance: node.distance)
    }
}

fileprivate extension Date {
    var graphQLDateString: UXLCommonGraph.Date {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: self)
    }
}

fileprivate extension Rate {
    init?(rate: UXLCommonGraph.IOSChinaSearchLowestAvailableRateConnectionFragment.Edge.Node.Rate) {
        guard let rateCategory = rate.rateCategory else { return nil }
        let rateModes = rate.rateModes
        
        var category: Category? {
            switch rateCategory.code {
            case "StandardRates":
                    .standard
            case "Special" where rateCategory.value != nil:
                    .cluster(value: rateCategory.value!)
            default:
                nil
            }
        }
        
        var cash: Cash? {
            guard let lowestAverageRate = rateModes?.asSearchLowestAvailableRatesRateModesCash.map(\.lowestAverageRate),
                  let lowestAverageRateAmount = lowestAverageRate?.amount,
                  let lowestAverageRateAmountValue = lowestAverageRateAmount.decimal,
                  let lowestAverageRateTotalAmount = lowestAverageRate?.totalAmount,
                  let lowestAverageRateTotalAmountValue = lowestAverageRateTotalAmount.decimal else { return nil }
            
            return Cash(
                net: .init(amount: lowestAverageRateAmountValue, currency: lowestAverageRateAmount.currency),
                total: .init(amount: lowestAverageRateTotalAmountValue, currency: lowestAverageRateTotalAmount.currency)
            )
        }
        
        var points: Points? {
            guard let pointsPerUnit = rateModes?.asSearchLowestAvailableRatesRateModesPoints.map(\.pointsPerUnit),
                  let points = pointsPerUnit?.points else { return nil }
            
            return Points(amount: points)
        }
        
        var mode: Mode? {
            if let cash {
                .cash(cash)
            } else if let points {
                .points(points)
            } else {
                nil
            }
        }
        
        var status: Status? {
            if let code = rate.status?.code,
               let status = Status(rawValue: code.uppercased()) {
                status
            } else {
                nil
            }
        }
        
        guard let category, let status else { return nil }
        
        self.init(category: category, mode: mode, status: status)
    }
}

fileprivate protocol SearchRateMonetaryAmountContainer {
    var amount: UXLCommonGraph.BigInt? { get }
    var currency: String { get }
    var decimalPoint: Int? { get }
}

fileprivate extension SearchRateMonetaryAmountContainer {
    var decimal: Decimal? {
        guard let amount,
              let decimalPoint,
              let value = Decimal(string: String(amount)) else { return nil }
        return value / pow(10, decimalPoint)
    }
}

extension UXLCommonGraph.IOSChinaLowestAvailableRateByPropertyIdsQuery: BasicAuthOnlyOperation { }
extension UXLCommonGraph.IOSChinaLowestAvailableRateByGeolocationQuery: BasicAuthOnlyOperation { }
extension UXLCommonGraph.IOSChinaLowestAvailableRateByLocationQuery: BasicAuthOnlyOperation { }
extension UXLCommonGraph.IOSChinaSearchLowestAvailableRateFragment.RateModes.AsSearchLowestAvailableRatesRateModesCash.LowestAverageRate.Amount: SearchRateMonetaryAmountContainer { }
extension UXLCommonGraph.IOSChinaSearchLowestAvailableRateFragment.RateModes.AsSearchLowestAvailableRatesRateModesCash.LowestAverageRate.TotalAmount: SearchRateMonetaryAmountContainer { }
