//
//  Room.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/7/9.
//
import Common

struct Room: Sendable, Hashable {
    let id: String
    let type: String
    let description: String?
    let name: String?
    let rates: [Rate]
    var details: [RoomDetailModel] = []
    var terms: Terms? = nil
    // room type filters
    var roomAttributes: [RoomTypeAttribute] = []
}

extension Room {
    var lowestCash: Rate.Payment.Cash? {
        rates.lowestCash
    }
    
    var lowestPoints: Rate.Payment.Points? {
        rates.lowestPoints
    }
    
    var lowestMixed: Rate.Payment.Mixed? {
        rates.lowestMixed
    }
    
    var displayedDescription: String {
        guard let description else { return name ?? "" }
        guard let name else { return "" }
        
        return "\(name), \(description)"
    }
    
    var hasSpecialRate: Bool {
        rates.filter {
            $0.type(isGroupBooking: false, clusterCode: "") == .special
        }
        .count > 0
    }

    func offerRates(matching clusterCode: String) -> [Rate] {
        rates.filter { $0.isOfferRate(matching: clusterCode) }
    }

    func hasOfferRate(matching clusterCode: String) -> Bool {
        !offerRates(matching: clusterCode).isEmpty
    }

    func displayRates(matchingOfferClusterCode clusterCode: String) -> [Rate] {
        let offerRates = offerRates(matching: clusterCode)
        return offerRates.isEmpty ? rates : offerRates
    }
}

extension Room {
    // The room's room types are grouped by the room type category description
    // like: ["bed":
    //           [("bed", "1 + Bed"), ("bed", "2 + Bed"), ("bed", "Double")],
    //        "room": [("room", "King"), ("room", "Queen")]
    //       ]
    //
    var allRoomTypes: [String: [(String, String)]]? {
        let items: [(String, String)] =  roomAttributes.compactMap { attribute in
            safeLet(attribute.category?.description, attribute.description) { ($0, $1) }
        }
        return !items.isEmpty ? Dictionary(grouping: items) { $0.0 } : nil
    }
    
    // This function is used to filter this room by the selected room type filter items
    @MainActor
    func filterRoomType(with sections: [RoomTypeSection]?) -> Bool {
        // no room type selected filter type, show the room
        guard let sections: [RoomTypeSection] else { return true }
        // This is the real selected room type filters, like [("Bed", ["1 + Beds", "2 + Beds", "Double"]), ("Room", ["Double", "Queen"])]
        let selectedTypes: [(String, [String])] = sections.compactMap { section in
            safeLet(section.title, section.sectionList.compactMap { $0.isSelected ? $0.title : nil }) { ($0, $1) }
        }
        var isSelected: Bool = true
        selectedTypes.forEach { (key, values) in
            // if the room has room atrributes, compare the attributes with filter types to verify the room is suitable for the filter
            if let allRoomTypes: [String: [(String, String)]], !allRoomTypes.isEmpty && !values.isEmpty {
                let allValues: [String]? = allRoomTypes[key]?.compactMap { $0.1 }
                isSelected = isSelected && values.reduce(false) { $0 || allValues?.contains($1) ?? false || description?.contains($1) ?? false }
            // if no the room attributes, analyze the filter condition through description
            } else if !values.isEmpty {
                isSelected = isSelected && values.reduce(false) { $0 || description?.contains($1) ?? false }
            }
        }
        return isSelected
    }
    
    var isStandardRate: Bool {
        !rates.filter { $0.isStandardRate }.isEmpty
    }
}

extension Room {
    func filterAvailableRates(
        with clusterCode: String,
        isLoggedIn: Bool,
        isGroupBooking: Bool = false
    ) -> [Rate.RateType: [Rate]] {
        var groupRates = Dictionary(grouping: rates, by: {
            $0.type(isGroupBooking: isGroupBooking, clusterCode: clusterCode)
        })
        groupRates.keys.forEach { type in
            let rateTypes: [Rate] = groupRates[type] ?? []
            let filteredRateTypes: [Rate] = rateTypes.reduce([]) { partialResult, rate in
                if [.standard, .standardrates, .prepay].contains(rate.categoryCode),
                   !partialResult.isEmpty && isLoggedIn {
                    return partialResult
                } else if let marketCode = rate.marketCode, partialResult.compactMap { $0.marketCode }.contains(marketCode), isLoggedIn {
                    return partialResult
                }
                return partialResult + [rate]
            }
            groupRates[type] = filteredRateTypes
        }
        return groupRates
    }
}

extension Room {
    static var mockRoom: Self {
        Room(
            id: "room1",
            type: "king",
            description: "Guest room, 1 King, City view",
            name: "Premium Room",
            rates: [
                .init(
                    id: "",
                    name: "",
                    description: "",
                    payment: .cash(
                        .init(
                            pricePerRoomNight: .init(
                                amount: 100.00,
                                currency: "CNY"
                            ),
                            totalPricePerRoomNight: .init(
                                amount: 120.00,
                                currency: "CNY"
                            )
                        )
                    ),
                    freeCancellationUntil: nil,
                    category: "",
                    clusterCode: "",
                    ratePlanCode: nil,
                    isMememberOnly: false
                )
            ]
        )
    }
    
    static var mockPointsRoom: Self {
        Room(
            id: "room2",
            type: "king",
            description: "Guest room, 1 King, City view",
            name: nil,
            rates: [
                .init(
                    id: "",
                    name: "",
                    description: "",
                    payment: .cash(
                        .init(
                            pricePerRoomNight: .init(
                                amount: 100.00,
                                currency: "CNY"
                            ),
                            totalPricePerRoomNight: .init(
                                amount: 120.00,
                                currency: "CNY"
                            )
                        )
                    ),
                    freeCancellationUntil: nil,
                    category: "",
                    clusterCode: "",
                    ratePlanCode: nil,
                    isMememberOnly: false
                ),
                .init(
                    id: "",
                    name: "",
                    description: "",
                    payment: .points(
                        .init(
                            pointsPerStay: .init(freeNights: 0, points: 40000)
                        )
                    ),
                    freeCancellationUntil: nil,
                    category: "",
                    clusterCode: "",
                    ratePlanCode: nil,
                    isMememberOnly: false
                )
            ]
        )
    }
}
