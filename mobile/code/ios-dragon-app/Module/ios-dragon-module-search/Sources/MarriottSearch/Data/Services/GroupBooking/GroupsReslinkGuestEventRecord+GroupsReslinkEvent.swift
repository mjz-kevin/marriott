//
//  GroupsReslinkGuestEventRecord+GroupsReslinkEvent.swift
//  MarriottSearch
//

import Foundation
import UXL

typealias GroupBookingEventRecord = ShopUXLGraph.IOSChinaReslinkEventByIdQuery.Data.Sales.GroupSales.ReslinkEventById.AsGroupsReslinkGuestEventRecord

extension GroupBookingEventRecord {
    func toGroupsReslinkEvent() throws -> (event: GroupsReslinkEvent, propertyIds: [String]) {
        guard let eventName,
              let isActive,
              let id,
              let startDate = GroupBookingDateParser.foundationDate(from: startDate) else {
            throw GroupBookingService.Error.unableToParseResponse
        }

        let customLinks = eventCustomLinks.compactMap { link -> GroupsReslinkEvent.CustomLink? in
            guard let urlString = link.link, let url = URL(string: urlString) else { return nil }
            return GroupsReslinkEvent.CustomLink(name: link.name ?? "", url: url)
        }

        let imageURLs = customImageURLs.compactMap { image -> URL? in
            guard let link = image.link else { return nil }
            return URL(string: link)
        }

        let properties = hotelGroupEventDetails.compactMap { $0.toGroupsReslinkEventProperty() }

        let event = GroupsReslinkEvent(
            id: id,
            name: eventName,
            description: eventDescription ?? "",
            startDate: startDate,
            endDate: GroupBookingDateParser.foundationDate(from: endDate),
            imageURLs: imageURLs,
            customLinks: customLinks,
            isActive: isActive,
            properties: properties
        )

        return (event, properties.map(\.propertyId))
    }
}
