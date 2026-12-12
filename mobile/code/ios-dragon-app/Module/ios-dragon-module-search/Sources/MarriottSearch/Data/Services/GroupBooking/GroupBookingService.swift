//
//  GroupBookingService.swift
//  MarriottSearch
//
//  Created by layne on 2026/9/20.
//

import CommonData
import Foundation
import UXL

struct GroupBookingService: Sendable {
    enum Error: Swift.Error {
        case unableToParseResponse
    }

    private let fetcher: FetcherAsync

    init(fetcher: FetcherAsync) {
        self.fetcher = fetcher
    }

    func loadEvent(for parameters: ReslinkParameters) async throws -> GroupsReslinkEvent {
        let input = ShopUXLGraph.GroupsGetReslinkEventByIdInput(
            eventId: parameters.eventId,
            reslinkType: graphQLReslinkType(parameters.reslinkType)
        )
        let query = ShopUXLGraph.IOSChinaReslinkEventByIdQuery(
            input: input,
            groupReslink: true
        )

        let response = try await fetcher.fetch(query: query)
        guard let record = response.data?.sales.groupSales.reslinkEventById.asGroupsReslinkGuestEventRecord else {
            if let error = response.errors?.first {
                throw error
            }
            throw Error.unableToParseResponse
        }

        let (event, propertyIds) = try record.toGroupsReslinkEvent()

        if propertyIds.isEmpty {
            return event
        }

        let enriched = try await enrichProperties(propertyIds: propertyIds, event: event)
        return enriched
    }

    private func enrichProperties(propertyIds: [String], event: GroupsReslinkEvent) async throws -> GroupsReslinkEvent {
        let uniqueIds = Array(Set(propertyIds))
        let query = UXLCommonGraph.IOSChinaPropertyBasicInformationListQuery(ids: uniqueIds)
        let response = try await fetcher.fetch(query: query)
        let infoById = Dictionary(
            uniqueKeysWithValues: (response.data?.propertiesByIds ?? []).compactMap { item -> (String, UXLCommonGraph.IOSChinaPropertyInformationFragment)? in
                guard let item else { return nil }
                return (item.id, item.fragments.iOSChinaPropertyInformationFragment)
            }
        )

        let properties = event.properties.map { property -> GroupsReslinkEvent.Property in
            guard let info = infoById[property.propertyId] else { return property }
            let name = info.basicInformation?.name ?? property.name
            let rating = info.reviews?.numberOfReviews?.ratingSummary?.compactMap(\.?.rating).first
            let reviewCount = info.reviews?.numberOfReviews?.count.map { Int($0) }
            let imageURL = primaryImageURL(from: info)

            return GroupsReslinkEvent.Property(
                propertyId: property.propertyId,
                blockId: property.blockId,
                name: name,
                bookingCodes: property.bookingCodes,
                availableStartDate: property.availableStartDate,
                availableEndDate: property.availableEndDate,
                bookingEndDate: property.bookingEndDate,
                startingRate: property.startingRate,
                starRating: rating,
                reviewCount: reviewCount,
                primaryImageURL: imageURL
            )
        }

        return GroupsReslinkEvent(
            id: event.id,
            name: event.name,
            description: event.description,
            startDate: event.startDate,
            endDate: event.endDate,
            imageURLs: event.imageURLs,
            customLinks: event.customLinks,
            isActive: event.isActive,
            properties: properties
        )
    }

    private func primaryImageURL(from info: UXLCommonGraph.IOSChinaPropertyInformationFragment) -> URL? {
        guard let classic = info.asHotel?.media?.primaryImage?.edges?
            .compactMap(\.self)
            .first?
            .node?
            .fragments.iOSChinaCommonDataDacImageFragment.imageUrls?.classicHorizontal else {
            return nil
        }
        return URL(string: classic)
    }

    private func graphQLReslinkType(_ type: ReslinkParameters.ReslinkType) -> GraphQLEnum<ShopUXLGraph.GroupsReslinkEventType> {
        switch type {
        case .group:
            return .case(.reslinkGroup)
        case .corporate:
            return .case(.reslinkCorporate)
        }
    }
}

extension ShopUXLGraph.IOSChinaReslinkEventByIdQuery: BasicAuthOnlyOperation {}

extension GroupBookingService.Error: LocalizedError {
    var errorDescription: String? {
        switch self {
        case .unableToParseResponse:
            "无法加载活动信息，请稍后重试。"
        }
    }
}
