//
//  PropertySectionBuilder.swift
//  MarriottSearch
//

import Foundation

struct PropertySection: Identifiable, Equatable {
    let id: String
    let title: String
    let properties: [GroupsReslinkEvent.Property]
}

enum PropertySectionBuilder {
    private struct DateRangeKey: Hashable {
        let start: Date
        let end: Date

        var id: String {
            "\(start.timeIntervalSince1970)-\(end.timeIntervalSince1970)"
        }
    }

    static func sections(from properties: [GroupsReslinkEvent.Property]) -> [PropertySection] {
        let calendar = Calendar(identifier: .gregorian)
        var grouped: [DateRangeKey: [GroupsReslinkEvent.Property]] = [:]

        for property in properties {
            guard let availableStartDate = property.availableStartDate,
                  let availableEndDate = property.availableEndDate else {
                continue
            }
            let key = DateRangeKey(
                start: calendar.startOfDay(for: availableStartDate),
                end: calendar.startOfDay(for: availableEndDate)
            )
            grouped[key, default: []].append(property)
        }

        return grouped.keys
            .sorted { lhs, rhs in
                if lhs.start != rhs.start {
                    return lhs.start < rhs.start
                }
                return lhs.end > rhs.end
            }
            .compactMap { key in
                guard let sectionProperties = grouped[key] else { return nil }
                let sortedProperties = sectionProperties.sorted { lhs, rhs in
                    rateAmount(lhs) < rateAmount(rhs)
                }
                return PropertySection(
                    id: key.id,
                    title: PropertySectionFormatter.sectionTitle(start: key.start, end: key.end),
                    properties: sortedProperties
                )
            }
    }

    private static func rateAmount(_ property: GroupsReslinkEvent.Property) -> Decimal {
        property.startingRate?.decimalAmount ?? .greatestFiniteMagnitude
    }
}
