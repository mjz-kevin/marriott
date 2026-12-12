//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/17.
//  

import Foundation
import Common
import CommonData

struct HotelAmenity { }

extension HotelAmenity {
    struct AmenityItem {
        var propertyCode: String
        var attributeCode: String
        var amenityHeader: String
        var key: String? = nil
        var name: String? = nil
        var typeCode: String? = nil
        var typeDescription: String? = nil
        var description: String? = nil
        var attributeCategory: String? = nil
        var feeDetailsOriginCurrency: String? = nil
        var feeDetailsOriginValue: String? = nil
        var feeDetailsOriginValueDecimalPoint: Int? = nil
        var feeDetailsDescription: String? = nil
        var fee: String? = nil
        var groupId: String? = nil
        var groupName: String? = nil
        var url: String? = nil
        var phone: String? = nil
        var phoneCountryCode: String? = nil
        var bulletSubItems: [String] = []
    }
    
    struct AmenityItemGroup: Identifiable {
        let id = UUID()
        let header: String
        let items: [AmenityItem]
        var isExpanded: Bool = false
    }
    
    
    static func processPropertyAttributes(from property: Property) -> [AmenityItemGroup] {
        var propertyAmenityInfoItems: [AmenityItem] = []

        // MARK: - Pet Policy Attribute
        if let propPolicy = property.policy, let petPolicy = propPolicy.petsPolicies.first {
            propertyAmenityInfoItems.append(
                contentsOf: processPetPolicy(
                    property: property,
                    propertyPolicy: propPolicy,
                    petPolicy: petPolicy
                )
            )
        }

        // MARK: - All Other Attributes
        propertyAmenityInfoItems.append(
            contentsOf: processPropertyAttributes(
                property: property,
                attributes: property.attributes ?? []
            )
        )

        // MARK: - Attributes Sorted
        propertyAmenityInfoItems = propertyAmenityInfoItems.sorted {
            let ac1 = $0.attributeCategory ?? ""
            let ac2 = $1.attributeCategory ?? ""
            let d1 = $0.description ?? ""
            let d2 = $1.description ?? ""
            return (ac1, d1) < (ac2, d2)
        }

        // MARK: - Attributes Dictionary
        let tempDictionary = Dictionary(
            grouping: propertyAmenityInfoItems
        ) { item in
            if let fee = item.fee, !fee.isEmpty {
                String(
                    localized: .HotelAmenity.feeHeader(item.amenityHeader, fee)
                )
            } else {
                item.amenityHeader
            }
        }

        // MARK: - Attribute Groups
        return tempDictionary
            .keys
            .sorted()
            .map { key in
                let items = tempDictionary[key] ?? []
                return AmenityItemGroup(header: key, items: items)
            }
    }
    
    private static func processPetPolicy(
        property: Property,
        propertyPolicy: Property.Policy,
        petPolicy: Property.Policy.PetPolicy
    ) -> [AmenityItem] {
        let decimalFormatter = NumberFormatter()
        decimalFormatter.numberStyle = .decimal
        decimalFormatter.usesGroupingSeparator = true
        decimalFormatter.groupingSize = 3
        decimalFormatter.secondaryGroupingSize = 2
        decimalFormatter.minimumFractionDigits = 0
        decimalFormatter.maximumFractionDigits = 0

        var petItems: [AmenityItem] = []
        let basePetItem = AmenityItem(
            propertyCode: property.id,
            attributeCode: "Pet Policy",
            amenityHeader: String(localized: .HotelAmenity.petPolicyHeader)
        )
        var header = basePetItem
        let description =
            if !propertyPolicy.petsAllowed {
                String(localized: .HotelAmenity.petNotAllowedDesc)
            } else {
                String(localized: .HotelAmenity.petInfoUnavailable)
            }
        header.description = propertyPolicy.petsPolicyDescription ?? description
        petItems.append(header)

        if let refundableFee = petPolicy.refundableFee,
            let amount = decimalFormatter.string(
                from: NSNumber(value: refundableFee)
            ) {
            var refundItem = basePetItem
            refundItem.description = String(
                localized: .HotelAmenity.refundableFeeAmount(amount)
            )
            petItems.append(refundItem)
        }

        if let nonRefundableFee = petPolicy.nonRefundableFee,
            let amount = decimalFormatter.string(
                from: NSNumber(value: nonRefundableFee)
            ) {
            var nonRefundItem = basePetItem
            nonRefundItem.description = String(
                localized: .HotelAmenity.nonRefundableFeeAmount(amount)
            )
            petItems.append(nonRefundItem)
        }

        if let numberOfPetsAllowed = petPolicy.numberAllowed {
            var maxPetsItem = basePetItem
            maxPetsItem.description = String(
                localized: .HotelAmenity.maxPetWeight(
                    numberOfPetsAllowed
                )
            )
            petItems.append(maxPetsItem)
        }

        if let additionalFees = petPolicy.additionalPetFee,
            let amount = decimalFormatter.string(
                from: NSNumber(value: additionalFees)
            ) {
            var additionalFeeItem = basePetItem
            additionalFeeItem.description = String(
                localized: .HotelAmenity.additionalPetFees(amount)
            )
            petItems.append(additionalFeeItem)
        }

        if let maxWeightAllowed = petPolicy.maxWeight {
            var maxWeightItem = basePetItem
            maxWeightItem.description = String(
                localized: .HotelAmenity.maxPetWeight(maxWeightAllowed)
            )
            petItems.append(maxWeightItem)
        }

        return petItems
    }
    
    private static func processPropertyAttributes(
        property: Property,
        attributes: [Property.Attribute]
    ) -> [AmenityItem] {
        var processedAmenities: [AmenityItem] = []

        for attribute in attributes {
            if attribute.category != "Accessibility" && attribute.attribute != "CNT.1" {
                if let propAmenity = processPropertyAttribute(
                    property: property,
                    attribute: attribute
                ) {
                    processedAmenities.append(propAmenity)
                }
            }
        }
        if let maxInRoom = property.maxNumberInRooms {
            let maxInRoomAmenity =
                processedAmenities.first {
                    $0.attributeCategory == "Guest Facilities"
                }
                ?? AmenityItem(
                    propertyCode: property.id,
                    attributeCode: "Guest Facilities",
                    amenityHeader: String(
                        localized: .HotelAmenity.guestFacilitiesHeader
                    ),
                    description: String(
                        localized: .HotelAmenity.maxInRoom(maxInRoom)
                    )
                )
            processedAmenities.append(maxInRoomAmenity)
        }
        return processedAmenities
    }
    
    private static func processPropertyAttribute(
        property: Property,
        attribute: Property.Attribute
    ) -> AmenityItem? {
        guard var amenityHeader = attribute.groupName?.nilIfEmpty() ?? attribute.name?.nilIfEmpty() ?? attribute.typeDescription?.nilIfEmpty()
        else { return nil }
        
        if amenityHeader == "Amenity" { amenityHeader = "Other" }
        
        let internetFees: String? = {
            if ["HAC.223", "HAC.178", "HAC.259"].contains(attribute.attribute), let fee = attribute.fee {
                return String(format: "%.2f", fee.fee)
            } else {
                return nil
            }
        }()
                
        var description = attribute.desc ?? ""
        if let fee = attribute.fee, let costDesc = fee.totalCostDescription {
            description += "\(costDesc) \(fee.currency)"
        }
        
        var item = AmenityItem(
            propertyCode: property.id,
            attributeCode: attribute.attribute,
            amenityHeader: amenityHeader
        )
        item.name = attribute.name
        item.typeCode = attribute.typeCode
        item.typeDescription = attribute.typeDescription
        item.description = description
        item.attributeCategory = attribute.category
        item.feeDetailsOriginCurrency = attribute.fee?.currency
        item.feeDetailsOriginValue = attribute.fee?.totalCost.map {
            String(describing: $0)
        }
        item.feeDetailsOriginValueDecimalPoint =
            attribute.fee?.totalCost?.exponent
        item.feeDetailsDescription = attribute.fee?.description
        item.fee = internetFees
        item.groupId = attribute.groupId
        item.groupName = attribute.groupName
        return item
    }
    
    static func processPropertyAttractions(from property: Property) -> [AmenityItemGroup] {
        guard let attractions = property.attractions else { return [] }
        
        let processedAttractions = attractions
            .compactMap { attraction in
                processPropertyAttraction(
                    property: property,
                    attraction: attraction
                )
            }
            .sorted {
                let ac1 = $0.amenityHeader
                let ac2 = $1.amenityHeader
                
                switch ($0.name, $1.name) {
                case (.none, .none):
                    return ac1 < ac2
                case (.none, .some):
                    return false
                case (.some, .none):
                    return true
                case let (.some(d1), .some(d2)):
                    return (ac1, d1) < (ac2, d2)
                }
            }

        let dictionary = Dictionary( grouping: processedAttractions) { item in
            item.amenityHeader
        }

        return dictionary.keys.sorted().map { key in
            let items = dictionary[key] ?? []
            return HotelAmenity.AmenityItemGroup(header: key, items: items)
        }
    }
    
    static func processPropertyAttraction(
        property: Property,
        attraction: Property.Attraction
    ) -> AmenityItem? {
        let name = attraction.name
        let amenityHeader = attraction.category
        
        let url = attraction.url?.nilIfBlank()
        let phone = attraction.contact.phones.first?.nilIfBlank()

        var item = AmenityItem(
            propertyCode: property.id,
            attributeCode: attraction.id,
            amenityHeader: amenityHeader
        )
        item.name = name
        item.url = url
        item.phone = phone
        item.phoneCountryCode = attraction.contact.address?.country?.code
            ?? property.contact?.address?.country?.code
        return item
    }
    
    
    static func processPropertyTransportation(from property: Property) -> [AmenityItemGroup] {
        let processedTransportation: [AmenityItem] = (property.transportation ?? []).compactMap { transportation in
            processPropertyTransportation(
                property: property,
                transportation: transportation,
                airportInfo: property.airports ?? []
            )
        }.sorted {
            let ac1 = $0.amenityHeader
            let ac2 = $1.amenityHeader
            let d1 = $0.name ?? $0.description ?? ""
            let d2 = $1.name ?? $1.description ?? ""
            return (ac1, d1) < (ac2, d2)
        }

        let dictionary = Dictionary(
            grouping: processedTransportation
        ) { item in
            item.amenityHeader
        }

        return dictionary.keys.sorted().map { key in
            let items = dictionary[key] ?? []
            return AmenityItemGroup(header: key, items: items)
        }
    }

    private static func processPropertyTransportation(
        property: Property,
        transportation: Property.Transportation,
        airportInfo: [Property.Airport]
    ) -> AmenityItem? {
        var amenityHeader = transportation.type?.code ?? ""
        if transportation.attribute == "HAC.15" {
            amenityHeader = amenityHeader.split(separator: ",", maxSplits: 1).first.map(String.init) ?? amenityHeader
        }
        var name = transportation.name?.nilIfEmpty()
        var shuttleInfo: [String] = []
        if let airport = airportInfo.first(where: { $0.id == transportation.id }) {
            if let hours = airport.shuttleOperationHours?.nilIfEmpty() {
                shuttleInfo.append(String(
                    localized: .HotelAmenity.airportShuttleHours(hours)
                ))
            }
            if let phone = airport.shuttlePhone?.nilIfEmpty() {
                shuttleInfo.append(String(
                    localized: .HotelAmenity.airportShuttlePhone(
                        PhoneNumberFormatter.formatForDisplay(
                            phone,
                            countryCode: property.contact?.address?.country?.code
                        )
                    )
                ))
            }
        }

        var descriptions = transportation.desc?.split(separator: ";").map(String.init) ?? []
        descriptions.append(contentsOf: shuttleInfo)
        if descriptions.isEmpty, let unwrappedName = name, !unwrappedName.isEmpty {
            descriptions.append(unwrappedName)
            name = nil
        }
        
        return AmenityItem(
            propertyCode: property.id,
            attributeCode: transportation.id,
            amenityHeader: amenityHeader,
            key: transportation.id,
            name: name,
            url: transportation.url,
            bulletSubItems: descriptions,
        )
    }
    
    static func processPropertyAccessibilities(
        property: Property
    ) -> [AmenityItemGroup] {
        var processedAccessibilities = (property.attributes ?? []).filter({ $0.category?.lowercased() == "accessibility" })
            .compactMap { attribute in
                processPropertyAttribute(
                    property: property,
                    attribute: attribute
                )
            }
            .sorted {
                let ac1 = $0.attributeCategory ?? ""
                let ac2 = $1.attributeCategory ?? ""
                let d1 = $0.description ?? ""
                let d2 = $1.description ?? ""
                return (ac1, d1) < (ac2, d2)
            }
        let tempDictionary = Dictionary(
            grouping: processedAccessibilities,
            by: \.amenityHeader
        )
        
        // MARK: - Attribute Groups
        return tempDictionary
            .keys
            .sorted()
            .map { key in
                let items = tempDictionary[key] ?? []
                return AmenityItemGroup(header: key, items: items)
            }
    }
    
    public static func processHousekeeping(
        from property: Property
    ) -> String? {
        var hkText: String?
        
        if let housekeeping = property.facilitiesAndServices?.filter({$0.category == "HACKOR.50" && !$0.details.isEmpty}).first {
            let details = housekeeping.details
            if let baseVal = details.filter({ $0.id == "2071" }).first?.value?.nilIfEmpty()?.lowercased() {
                if baseVal == "yes - housekeeping provided" {
                    if let frequencyVal = details.filter({ $0.id == "2069" }).first?.value?.nilIfEmpty()?.lowercased() {
                        
                        if frequencyVal == "daily" {
                            hkText = LocalizedStringResource.HotelAmenity.housekeepingPlanADaily.toString()
                        } else if frequencyVal == "every other day" {
                            hkText = LocalizedStringResource.HotelAmenity.housekeepingPlanAAlternating.toString()
                        }
                    }
                } else if baseVal == "yes - no scheduled service" {
                    hkText = LocalizedStringResource.HotelAmenity.housekeepingPlanB.toString()
                }
            }
        }
        return hkText
    }
}
