//
//  NewSearchCriteria+LegacyMap.swift
//  CommonData
//
//  Created by Ethan on 2026/2/5.
//

import Foundation

public extension SearchCriteria {
    
    func asNewSearchCriteria(lastValue: NewSearchCriteria) -> NewSearchCriteria {
        let dates: NewSearchCriteria.Dates = .init(
            checkIn: checkInDate ?? .now,
            checkOut: checkOutDate ?? .now,
            isFlexible: flexDateSearch,
            avaliableStart: lastValue.dates.avaliableStart,
            avaliableEnd: lastValue.dates.avaliableEnd,
            minimalStay: lastValue.dates.minimalStay
        )
        let roomAndGuests: NewSearchCriteria.RoomsAndGuests = .init(
            roomsCount: roomsAndGuests.roomsCount,
            adultsCount: roomsAndGuests.adultsCount,
            childrenAges: roomsAndGuests.childrenAges,
            hasPets: roomsAndGuests.hasPets
        )
        return .init(
            id: lastValue.id,
            label: location.label,
            searchFactor: lastValue.searchFactor,
            dates: dates,
            roomsAndGuests: roomAndGuests,
            rateCategories: rateTypes.asNewRateCategory,
            sortOption: lastValue.sortOption,
            includeTaxAndFees: lastValue.includeTaxAndFees,
            roomAvaliableHotelOnly: lastValue.roomAvaliableHotelOnly,
            currency: lastValue.currency
        )
    }
}

public extension Set<RateTypeData> {
    
    var asNewRateCategory: [Rate.Category] {
        compactMap {
            if $0.isSelected {
                switch $0.category {
                case .regularRate: .standard
                case .points: .points
                case .aaa: .aaa
                case .governmentMilitary: .governmentMilitary
                case .seniorDiscount: .seniorDiscount
                case .userInput: .cluster(value: $0.code, desc: $0.rateDescription)
                }
            } else {
                nil
            }
        }
    }
}

public extension Array where Element == Rate.Category {
    
    var asLegacyCategory: Set<RateTypeData> {
        Set(
            map {
                switch $0 {
                case .standard: RateTypeData(category: .regularRate, isSelected: true)
                case .points: RateTypeData(category: .points, isSelected: true)
                case .aaa: RateTypeData(category: .aaa, isSelected: true)
                case .governmentMilitary: RateTypeData(category: .governmentMilitary, code: "GOV", isSelected: true, rateDescription: "GOVERNMENT/MILITARY RATES")
                case .seniorDiscount: RateTypeData(category: .seniorDiscount, code: "S9R", isSelected: true, rateDescription: LocalizedStringResource.typeSeniorDiscount.toString())
                case .cluster(let value, let desc): RateTypeData(category: .userInput, code: value, isSelected: true, rateDescription: desc)
                }
            }
        )
    }
}

public extension NewSearchCriteria {
    
    var asLegacySearchCriteria: SearchCriteria {
        SearchCriteria(
            location: .init(label: label, coordinate: searchFactor.coordinate, distance: searchFactor.distance ?? SearchLocationData.defaultDistance),
            checkInDate: dates.checkIn,
            checkOutDate: dates.checkOut,
            roomsAndGuests: .init(
                roomsCount: roomsAndGuests.roomsCount,
                adultsCount: roomsAndGuests.adultsCount,
                childrenCount: roomsAndGuests.childrenCount,
                childrenAges: roomsAndGuests.childrenAges,
                hasPets: roomsAndGuests.hasPets
            ),
            rateTypes: Set(rateCategories.map { category in
                switch category {
                case .standard:
                    RateTypeData(category: .regularRate, isSelected: true)
                case .points:
                    RateTypeData(category: .points, isSelected: true)
                case .aaa:
                    RateTypeData(category: .aaa, isSelected: true)
                case .governmentMilitary:
                    RateTypeData(category: .governmentMilitary, isSelected: true)
                case .seniorDiscount:
                    RateTypeData(category: .seniorDiscount, isSelected: true)
                case .cluster(let value, let desc):
                    RateTypeData(category: .userInput, code: value, isSelected: true, rateDescription: desc)
                }
            }),
            flexDateSearch: dates.isFlexible,
            currency: currency
        )
    }
}

public extension NewSearchCriteria {
    @MainActor
    func apply(to criteria: SearchCriteria) {
        criteria.location = .init(
            label: label,
            coordinate: searchFactor.coordinate,
            distance: searchFactor.distance ?? SearchLocationData.defaultDistance
        )
        criteria.checkInDate = dates.checkIn
        criteria.checkOutDate = dates.checkOut
        criteria.flexDateSearch = dates.isFlexible
        criteria.currency = currency
        criteria.roomsAndGuests = roomsAndGuests.asLegacyRoomsAndGuests
        criteria.rateTypes = rateCategories.asLegacyCategory
    }
}

public extension SearchCriteria {
    @MainActor
    func sync(from new: NewSearchCriteria) {
        new.apply(to: self)
    }
}

public extension NewSearchCriteria {
    
    func synced(withLegacySnapshot snapshot: SearchCriteria.LegacyCriteriaSnapshot) -> NewSearchCriteria? {
        var updated = self
        
        if updated.label != snapshot.label {
            updated.label = snapshot.label
        }
        
        let categories = snapshot.rateTypes.asNewRateCategory
        if Set(updated.rateCategories) != Set(categories) {
            updated.rateCategories = categories
        }
        
        let roomsAndGuests = snapshot.roomsAndGuests.asNewRoomsAndGuests
        if updated.roomsAndGuests != roomsAndGuests {
            updated.roomsAndGuests = roomsAndGuests
        }
        
        if let checkIn = snapshot.checkIn, updated.dates.checkIn != checkIn {
            updated.dates.checkIn = checkIn
        }
        
        if let checkOut = snapshot.checkOut, updated.dates.checkOut != checkOut {
            updated.dates.checkOut = checkOut
        }
        
        if updated.dates.isFlexible != snapshot.isFlexible {
            updated.dates.isFlexible = snapshot.isFlexible
        }
        
        if updated.currency != snapshot.currency {
            updated.currency = snapshot.currency
        }
        
        return updated == self ? nil : updated
    }
}


public extension NewSearchCriteria.RoomsAndGuests {
    
    var asLegacyRoomsAndGuests: RoomsAndGuestsData {
        RoomsAndGuestsData(roomsCount: roomsCount,
                           adultsCount: adultsCount,
                           childrenCount: childrenCount,
                           childrenAges: childrenAges,
                           hasPets: hasPets)
    }
}

public extension RoomsAndGuestsData {
    
    var asNewRoomsAndGuests: NewSearchCriteria.RoomsAndGuests {
        NewSearchCriteria.RoomsAndGuests(roomsCount: roomsCount,
                                         adultsCount: adultsCount,
                                         childrenAges: childrenAges,
                                         hasPets: hasPets)
    }
}
