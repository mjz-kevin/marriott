//
//  UXLService+Queries.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/19/25.
//

import Foundation
import Combine
import Common
import CommonData
import UXL
@preconcurrency import Apollo

private extension SortOrder {
    var toCommerceOrderByStatusSortOrder: TripsUXLGraph.SortDirection {
        switch self {
        case .forward: return .asc
        case .reverse: return .desc
        }
    }
}

extension UXLService {
    
    func perform<Query: GraphQLQuery>(query: Query, ttl: TimeInterval = 300, force: Bool = false) async -> AsyncThrowingStream<GraphQLResponse<Query>, Error> {
        let cacheKey = query.cacheKey
        let fetchBehavior = await ttlCache.determineFetchBehavior(
            for: cacheKey,
            ttl: ttl,
            force: force
        )

        return AsyncThrowingStream { continuation in
            let task = Task {
                do {
                    let apolloStream = try uxl.fetchStream(query: query, fetchBehavior: fetchBehavior)

                    for try await result in apolloStream {
                        try Task.checkCancellation()

                        if result.data != nil && result.source == .server {
                            await ttlCache.recordFetch(for: cacheKey)
                        }

                        continuation.yield(result)
                    }
                    continuation.finish()
                } catch {
                    continuation.finish(throwing: error)
                }
            }

            continuation.onTermination = { termination in
                task.cancel()
            }
        }
    }
    
    func trips(
        category: TripCategory,
        segments: Set<TripDataSegment>,
        customerId: String,
        limit: Int? = 10,
        offset: Int? = 0,
//        sortOrder: TripsUXLGraph.CommerceOrderByStatusSortOrder? = nil,
//        filter: TripsUXLGraph.CommerceOrderByStatusFilterInput? = nil,
        force: Bool = false,
        stayRequestedBy: String? = nil
    ) async -> any AsyncSequence<TripsUXLGraph.IOSChinaTripsCommerceOrderConnectionFragment, Error> {
        let query = TripsUXLGraph.IOSChinaTripsQuery(
            customerId: customerId,
            statuses: .some([.case(category.toCommerceOrderSearchStatusInput())]),
            limit: limit.map { .some(Int32($0)) } ?? .none,
            offset: offset.map { .some(Int32($0)) } ?? .none,
            sortBy: .none, //sortOrder.map { .some($0) } ?? .none,
            filter: .none, //filter.map { .some($0) } ?? .none,
            guestDeviceId: .some(deviceId),
            stayRequestedBy: stayRequestedBy.map { .some($0) } ?? .none,
            hotelRoomPhotoGalleryLimit: 5,
            propertyRoomTypePhotoGalleryLimit: 5,
            includeAddOns: segments.contains(.addOns),
            includeAwards: segments.contains(.awards),
            includeCheckIn: segments.contains(.checkIn),
            includeCheckOut: segments.contains(.checkOut),
            includeCurrency: segments.contains(.currency),
            includeDigitalKey: segments.contains(.digitalKey),
            includeDigitalRoom: segments.contains(.digitalRoom),
            includeEligibilityInfo: segments.contains(.eligibilityInfo),
            includeGuestInfo: segments.contains(.guestInfo),
            includeHotel: segments.contains(.hotel),
            includeHotelOperations: segments.requiresHotelOperations,
            includeHousekeeping: segments.contains(.housekeeping),
            includeParking: segments.contains(.parking),
            includePaymentMethod: segments.contains(.paymentMethod),
            includePricing: segments.contains(.pricing),
            includeProductType: segments.requiresProductType,
            includeServices: segments.contains(.services),
            includeSleepingRoomSegment: segments.contains(.room),
            includeStay: segments.requiresStay,
            includeStayStatus: segments.contains(.stayStatus)
        )
        return await perform(query: query, ttl: 300, force: force)
            .map { response -> TripsUXLGraph.IOSChinaTripsCommerceOrderConnectionFragment? in
                guard let connection = response.data?.customer.ordersByStatus?.asCommerceOrderConnection else {
                    // Throw if server returned null. Skip cache miss (server response follows).
                    if response.source == .server {
                        throw UXLServiceError.missingData
                    }
                    return nil
                }
                return connection.fragments.iOSChinaTripsCommerceOrderConnectionFragment
            }
            .compactMap { $0 }
    }

    func trip(
        confirmationNumber: String,
        segments: Set<TripDataSegment>,
        force: Bool = false,
        stayRequestedBy: String? = nil
    ) async -> any AsyncSequence<TripsUXLGraph.IOSChinaTripsCommerceOrderFragment, Error> {
        let query = TripsUXLGraph.IOSChinaTripQuery(
            input: .init(confirmationNumber: confirmationNumber, includeSiblingReservations: .some(false), numberType: .some(.case(.confirmation))),
            guestDeviceId: .some(deviceId),
            stayRequestedBy: stayRequestedBy.map { .some($0) } ?? .none,
            hotelRoomPhotoGalleryLimit: 5,
            propertyRoomTypePhotoGalleryLimit: 5,
            includeAddOns: segments.contains(.addOns),
            includeAwards: segments.contains(.awards),
            includeCheckIn: segments.contains(.checkIn),
            includeCheckOut: segments.contains(.checkOut),
            includeCurrency: segments.contains(.currency),
            includeDigitalKey: segments.contains(.digitalKey),
            includeDigitalRoom: segments.contains(.digitalRoom),
            includeEligibilityInfo: segments.contains(.eligibilityInfo),
            includeGuestInfo: segments.contains(.guestInfo),
            includeHotel: segments.contains(.hotel),
            includeHotelOperations: segments.requiresHotelOperations,
            includeHousekeeping: segments.contains(.housekeeping),
            includeParking: segments.contains(.parking),
            includePaymentMethod: segments.contains(.paymentMethod),
            includePricing: segments.contains(.pricing),
            includeProductType: segments.requiresProductType,
            includeServices: segments.contains(.services),
            includeSleepingRoomSegment: segments.contains(.room),
            includeStay: segments.requiresStay,
            includeStayStatus: segments.contains(.stayStatus)
        )
        return await perform(query: query, ttl: 300, force: force)
            .map { response -> TripsUXLGraph.IOSChinaTripsCommerceOrderFragment? in
                guard let order = response.data?.commerce.order.orderByConfirmationNumber?.asCommerceOrder else {
                    // Throw if server returned null. Skip cache miss (server response follows).
                    if response.source == .server {
                        throw UXLServiceError.missingData
                    }
                    return nil
                }
                return order.fragments.iOSChinaTripsCommerceOrderFragment
            }
            .compactMap { $0 }
    }

    func accountActivity(
        customerId: String,
        sort: String = "-postDate,-startDate",
        numberOfMonths: Int32 = 24,
        force: Bool = false
    ) async -> any AsyncSequence<TripsUXLGraph.IOSChinaTripsLoyaltyInformationFragment, Error> {
        let query = TripsUXLGraph.IOSChinaTripsAccountActivityQuery(
            customerId: customerId,
            sort: sort,
            numberOfMonths: numberOfMonths
        )
        return await perform(query: query, ttl: 300, force: force)
            .map { response -> TripsUXLGraph.IOSChinaTripsLoyaltyInformationFragment? in
                guard let loyaltyInfo = response.data?.customer.loyaltyInformation else {
                    // Throw if server returned null. Skip cache miss (server response follows).
                    if response.source == .server {
                        throw UXLServiceError.missingData
                    }
                    return nil
                }
                return loyaltyInfo.fragments.iOSChinaTripsLoyaltyInformationFragment
            }
            .compactMap { $0 }
    }
    
    func upsells(
        orderId: String,
        itemId: String,
        membersOnly: Bool?,
        sortOrder: TripsUXLGraph.OrderLineItemUpsellSort? = .init(rateAmountMode: .case(.averageNightlyRatePerUnit), direction: .case(.asc)),
        limit: Int? = 10,
        offset: Int? = nil,
        propertyId: String?,
        force: Bool = true
    ) async throws -> any AsyncSequence<TripsUXLGraph.IOSChinaTripsOrderItemUpsellConnectionFragment, Error> {
        await wrapPropertyCode(propertyId) {
            let query = TripsUXLGraph.IOSChinaTripsUpsellsQuery(
                orderId: orderId,
                itemId: itemId,
                membersOnly: membersOnly.map { .some($0) } ?? .none,
                sort: sortOrder.map { .some($0) } ?? .none,
                limit: limit.map { .some(Int32($0)) } ?? .none,
                offset: offset.map { .some(Int32($0)) } ?? .none
            )
            return await perform(query: query, ttl: 300, force: force)
                .map { response -> TripsUXLGraph.IOSChinaTripsOrderItemUpsellConnectionFragment? in
                    guard let upsellConnection = response.data?.orderLineItem?.upsellConnection else {
                        // Throw if server returned null. Skip cache miss (server response follows).
                        if response.source == .server {
                            throw UXLServiceError.missingData
                        }
                        return nil
                    }
                    return upsellConnection.fragments.iOSChinaTripsOrderItemUpsellConnectionFragment
                }
                .compactMap { $0 }
        }
    }
    
    /// Finds a reservation by confirmation number and guest details
    func findTrip(confirmationNumber: String, firstName: String, lastName: String, startDate: Date) async throws -> sending Trip {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd"
        let startDateString = dateFormatter.string(from: startDate)

        let input = TripsUXLGraph.CommerceOrderByFactorInput(
            confirmationNumber: confirmationNumber,
            firstName: firstName,
            lastName: lastName,
            startDate: startDateString
        )

        let query = TripsUXLGraph.IOSChinaTripsOrderByFactorQuery(
            input: input,
            includeAwards: true,
            includeDigitalKey: true,
            includeDigitalRoom: true,
            includeGuestInfo: true,
            includeHotel: true,
            includeHotelOperations: true,
            includePaymentMethod: true,
            includePricing: true,
            includeProductType: true,
            includeServices: true,
            includeSleepingRoomSegment: true,
            includeStay: true,
            includeStayStatus: true
        )
        let result = try await uxl.fetch(query: query, cachePolicy: .networkOnly)
        let commerceOrder = try Mapper(from: result).data.commerce.order.orderByFactor.asCommerceOrder
        let orderFragment = try commerceOrder.fragments.iOSChinaTripsCommerceOrderFragment.getValue()
        let trip = try Trip(from: orderFragment)
        return trip
    }
    
    func crmToken(type: TripsUXLGraph.HotelOpsCrmType, altCustomerId: String, propertyCode: String) async throws -> sending CRMToken {
        try await wrapPropertyCode(propertyCode) {
            let input = TripsUXLGraph.HotelOpsCrmTokenInput(type: .some(.case(type)), altCustomerId: altCustomerId, propertyCode: propertyCode, source: .case(.mobile))
            let query = TripsUXLGraph.IOSChinaTripsCrmTokenQuery(input: input)
            let response = try await uxl.fetch(query: query, cachePolicy: .networkOnly)

            let tokenData = response.data?.hotelOperations.guestServices.crmToken.asHotelOpsCrmToken
            guard let token = tokenData?.token, let expiresIn = tokenData?.expiresIn else {
                throw TripsUXLError.crmTokenRequestFailed
            }

            return CRMToken(token: token, expiresIn: expiresIn)
        }
    }

    func mobileDiningCrmToken(altCustomerId: String, propertyCode: String) async throws -> sending CRMToken {
        let input = TripsUXLGraph.HotelOpsCrmTokenInput(
            type: .some(.case(.mobileDining)),
            altCustomerId: altCustomerId,
            propertyCode: propertyCode,
            source: .case(.mobile)
        )
        let query = TripsUXLGraph.IOSChinaTripsCrmTokenQuery(input: input)
        let response = try await uxl.fetch(query: query, cachePolicy: .networkOnly)

        let tokenData = response.data?.hotelOperations.guestServices.crmToken.asHotelOpsCrmToken
        guard let token = tokenData?.token, let expiresIn = tokenData?.expiresIn else {
            throw TripsUXLError.crmTokenRequestFailed
        }

        return CRMToken(token: token, expiresIn: expiresIn)
    }
    
}

// MARK: - Token / Operation conformances
extension TripsUXLGraph.IOSChinaTripQuery: TwoTokenOperation, UXLTripsOperation { }
extension TripsUXLGraph.IOSChinaTripsQuery: TwoTokenOperation, UXLTripsOperation { }
extension TripsUXLGraph.IOSChinaTripsUpsellsQuery: TwoTokenOperation, UXLTripsOperation { }
extension TripsUXLGraph.IOSChinaTripsCrmTokenQuery: TwoTokenOperation, UXLTripsOperation { }
extension TripsUXLGraph.IOSChinaTripsAccountActivityQuery: TwoTokenOperation { }

// MARK: - Property Queries

extension UXLService {

    func properties(for propertyIds: [String], ttl: TimeInterval = 300, force: Bool = false) async -> AsyncThrowingStream<PropertyData, Error> {
        guard let propertyStore, !propertyIds.isEmpty else {
            return AsyncThrowingStream { $0.finish() }
        }

        let sortedIds = propertyIds.sorted().joined(separator: ",")
        let cacheKey = "properties:\(sortedIds)"
        let fetchBehavior = await ttlCache.determineFetchBehavior(for: cacheKey, ttl: ttl, force: force)

        return AsyncThrowingStream { continuation in
            Task { @MainActor in
                do {
                    for try await property in propertyStore.properties(for: propertyIds, fetchBehavior: fetchBehavior) {
                        try Task.checkCancellation()
                        continuation.yield(property)
                    }
                    await self.ttlCache.recordFetch(for: cacheKey)
                    continuation.finish()
                } catch {
                    continuation.finish(throwing: error)
                }
            }
        }
    }

    func property(for propertyId: String, ttl: TimeInterval = 300, force: Bool = false) async -> AsyncThrowingStream<PropertyData, Error> {
        guard let propertyStore else {
            return AsyncThrowingStream { $0.finish(throwing: UXLServiceError.missingData) }
        }

        let cacheKey = "property:\(propertyId)"
        let fetchBehavior = await ttlCache.determineFetchBehavior(for: cacheKey, ttl: ttl, force: force)

        return AsyncThrowingStream { continuation in
            Task { @MainActor in
                do {
                    let property = try await propertyStore.property(for: propertyId, fetchBehavior: fetchBehavior)
                    await self.ttlCache.recordFetch(for: cacheKey)
                    continuation.yield(property)
                    continuation.finish()
                } catch {
                    continuation.finish(throwing: error)
                }
            }
        }
    }

    func propertyRestaurants(propertyId: String, limit: Int, offset: Int, ttl: TimeInterval = 300, force: Bool = false) async -> AsyncThrowingStream<[PropertyRestaurant], Error> {
        guard let propertyStore else {
            return AsyncThrowingStream { $0.finish() }
        }

        let cacheKey = "propertyRestaurants:\(propertyId):\(limit):\(offset)"
        _ = await ttlCache.determineFetchBehavior(for: cacheKey, ttl: ttl, force: force)

        return AsyncThrowingStream { continuation in
            Task { @MainActor in
                do {
                    let restaurants = try await propertyStore.propertyRestaurants(propertyId: propertyId, limit: limit, offset: offset)
                    await self.ttlCache.recordFetch(for: cacheKey)
                    continuation.yield(restaurants)
                    continuation.finish()
                } catch {
                    continuation.finish(throwing: error)
                }
            }
        }
    }

    func additionalInformation(propertyId: String, categories: Set<PropertyData.AdditionalInformationCategory>, ttl: TimeInterval = 300, force: Bool = false) async -> AsyncThrowingStream<AdditionalInformation, Error> {
        guard let propertyStore else {
            return AsyncThrowingStream { $0.finish(throwing: UXLServiceError.missingData) }
        }

        let sortedCategories = categories.map { String(describing: $0) }.sorted().joined(separator: ",")
        let cacheKey = "additionalInfo:\(propertyId):\(sortedCategories)"
        _ = await ttlCache.determineFetchBehavior(for: cacheKey, ttl: ttl, force: force)

        return AsyncThrowingStream { continuation in
            Task { @MainActor in
                do {
                    let info = try await propertyStore.additionalInformation(propertyId: propertyId, categories: categories)
                    await self.ttlCache.recordFetch(for: cacheKey)
                    continuation.yield(info)
                    continuation.finish()
                } catch {
                    continuation.finish(throwing: error)
                }
            }
        }
    }
}
