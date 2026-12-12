//
//  NewPropertyService.swift
//  CommonData
//
//  Created by Nobel on 2026/1/14.
//

import Foundation
import UXL

struct NewPropertyService: Sendable {
    let fetcher: FetcherAsync
    
    func propertyBasicInfo(for ids: [String]) async throws -> [UXLCommonGraph.IOSChinaPropertyInformationFragment] {
        try Task.checkCancellation()
        
        let uniqueIds = ids.uniqued()
        let query = UXLCommonGraph.IOSChinaPropertyBasicInformationListQuery(ids: uniqueIds)
        
        let result = try await fetcher.fetch(query: query)
        let infos = Mapper(from: result).data.propertiesByIds.fragments.iOSChinaPropertyInformationFragment.getValues()
        return infos
    }
    
    public func propertyRestaurants(propertyId: PropertyId, limit: Int, offset: Int) async throws -> UXLCommonGraph.Restaurants {
        let query = UXLCommonGraph.IOSChinaPropertyRestaurantsQuery(propertyId: propertyId, limit: .init(integerLiteral: Int32(limit)), offset: .init(integerLiteral: Int32(offset)))
        let response = try await fetcher.fetch(query: query, cachePolicy: .cacheFirst)
        guard let restaurants = response.data?.property?.restaurants else {
            throw NSError(domain: "Empty Content", code: -1)
        }
        return restaurants
    }
    
    public func attributes(propertyId: PropertyId) async throws -> [UXLCommonGraph.PropertyAttribute] {
        try Task.checkCancellation()
        let query = UXLCommonGraph.IOSChinaPropertyAttributesQuery(marshaCode: propertyId)
        let response = try await fetcher.fetch(query: query)
        return response.data?.property?.asHotel?.attributes?.compactMap(\.self) ?? []
    }

    func additionalInfo(for id: String, categories: [Property.AdditionalInformationCategory]) async throws -> UXLCommonGraph.IOSChinaAdditionalPropertyInformationQuery.Data.Property {
        let query = UXLCommonGraph.IOSChinaAdditionalPropertyInformationQuery(
            propertyId: id,
            includeFacilities: categories.contains(.facilities),
            includeFitness: categories.contains(.fitness),
            includePolicies: categories.contains(.policies),
            includeMessages: categories.contains(.messages),
            includeSpa: categories.contains(.spa),
            includeSwimming: categories.contains(.swimming),
            includeTransportation: categories.contains(.transportation),
            includeAirport: categories.contains(.airport),
            includeAttraction: categories.contains(.attraction)
        )
        let response = try await fetcher.fetch(query: query, cachePolicy: .networkOnly)
        guard let property = response.data?.property else {
            throw NSError(domain: "Empty Response", code: -1)
        }
        return property
    }
}

extension Property {
    public enum AdditionalInformationCategory: UInt, CaseIterable, Sendable {
        case facilities     = 0
        case fitness        = 1
        case policies       = 2
        case messages       = 3
        case spa            = 4
        case swimming       = 5
        case transportation = 6
        case airport        = 7
        case attraction     = 8
    }
}

extension Property {
    func update(from propertyInfo: UXLCommonGraph.IOSChinaPropertyInformationFragment) {
        if let basicInformation = propertyInfo.basicInformation {
            self.name = basicInformation.name
            self.currency = basicInformation.currency
            
            self.isBookable = basicInformation.bookable
            self.isNewProperty = basicInformation.newProperty
            self.isParticipateRewards = basicInformation.participateRewards
            self.hasSpa = basicInformation.hasSpa
            self.hasGolf = basicInformation.hasGolf
            self.hasFitness = basicInformation.hasFitness
            
            self.hasUniqueLogo = basicInformation.hasUniquePropertyLogo
            self.maxNumberInRooms = basicInformation.maxNumberInRooms
            self.isMaxHotel = basicInformation.isMax
            self.roomRenovation = basicInformation.roomRenovation
            
            if let name = basicInformation.brand.name {
                self.brand = Brand(id: basicInformation.brand.id, name: name)
            }
            
            if let latitude = basicInformation.latitude,
               let longitude = propertyInfo.basicInformation?.longitude {
                self.coordinate = LocationCoordinate2D(latitude: latitude, longitude: longitude)
            }
            
            if let openingDateate = basicInformation.openingDate {
                self.openingDate = openingDateate
            }
            
            if let descriptions = basicInformation.descriptions?.compactMap(\.self) {
                self.descriptions = descriptions.compactMap { d in
                    if let code = d.type?.code, let text = d.text {
                        return Description(code: code, text: text, desc: d.type?.description)
                    } else {
                        return nil
                    }
                }
            }
        }
        
        if let ratingSummary = propertyInfo.reviews?.numberOfReviews?.ratingSummary {
            self.reviews = ratingSummary.compactMap(\.?.rating).map(Review.init(rating:))
        }
        
        if let contactInformation = propertyInfo.contactInformation {
            let contactNumbers = (contactInformation.contactNumbers ?? []).compactMap(\.self)
                .compactMap { contactNumber in
                    if let code = contactNumber.type?.code, let phoneNumber = contactNumber.phoneNumber?.original {
                        return Contact.Number(
                            code: code,
                            phoneNumber: phoneNumber,
                            desc: contactNumber.type?.description
                        )
                    } else {
                        return nil
                    }
                }
            
            self.contact = Contact(
                address: Address(
                    country: Lookup(
                        code: contactInformation.address?.country?.code,
                        desc: contactInformation.address?.country?.description
                    ),
                    stateProvince: Lookup(
                        code: contactInformation.address?.stateProvince?.description,
                        desc: contactInformation.address?.stateProvince?.code
                    ),
                    city: contactInformation.address?.city,
                    line1: contactInformation.address?.line1,
                    postalCode: contactInformation.address?.postalCode,
                ),
                numbers: contactNumbers
            )
        }
        if let facets = propertyInfo.matchingSearchFacets?.compactMap(\.?.dimension?.code) {
            self.facets = Set(facets)
        }
        
        if let media = propertyInfo.asHotel?.media {
            update(from: media, shouldUpdateGallery: true)
        }
    }
    
    public func update(
        from media: UXLCommonGraph.IOSChinaPropertyInformationFragment.AsHotel.Media,
        shouldUpdateGallery: Bool
    ) {
        let primary: [Media.Image] = media.primaryImage?.edges?.compactMap { primaryImage in
            if let classicHorizontal = primaryImage?.node?.imageUrls?.classicHorizontal {
                return Media.Image(path: classicHorizontal, title: primaryImage?.node?.title)
            } else {
                return nil
            }
        } ?? []
        
        
        if shouldUpdateGallery {
            self.media = Media(
                primary: primary,
                gallery: media.photoGallery?.gallerys() ?? [:]
            )
        } else {
            self.media = Media(
                primary: primary,
                gallery: self.media?.gallery ?? [:]
            )
        }
    }
    
    public func update(from additionalInfo: UXLCommonGraph.IOSChinaAdditionalPropertyInformationQuery.Data.Property) {
        self.airports = additionalInfo.ifIncludeAirport?.airports?.compactMap(\.self)
            .compactMap { airport in
                airport.id.map {
                    Airport(id: $0, shuttlePhone: airport.shuttlePhone, shuttleOperationHours: airport.shuttleOperationHours)
                }
            }
        self.attractions = additionalInfo.ifIncludeAttraction?.attractions?.edges.compactMap(\.self?.node)
            .compactMap { node -> Attraction? in
                guard let id = node.id, let name = node.name, let category = node.category?.description else {
                    return nil
                }
                return Attraction(
                    id: id,
                    name: name,
                    category: category.description,
                    url: node.url,
                    contact: SimpleContactInformation(
                        address: nil,
                        emails: [],
                        phones: node.contactInformation?.phones?.compactMap(\.self) ?? []
                    )
                )
            }
        if let policies = additionalInfo.ifIncludePolicies?.policies,
           let checkInTime = policies.checkInTime,
           let checkOutTime = policies.checkOutTime,
           let petsAllowed = policies.petsAllowed {
            let petsPolicies = policies.petsPolicyDetails?.compactMap(\.self).map { policy in
                Policy.PetPolicy(
                    refundableFee: policy.refundableFee,
                    nonRefundableFee: policy.nonRefundableFee,
                    numberAllowed: policy.numberAllowed,
                    additionalPetFee: policy.additionalPetFee,
                    maxWeight: policy.maxWeight
                )
            } ?? []
            
            self.policy = Policy(
                checkInTime: checkInTime,
                checkOutTime: checkOutTime,
                petsAllowed: petsAllowed,
                petsPolicyDescription: policies.petsPolicyDescription,
                petsPolicies: petsPolicies
            )
        }
        self.transportation = additionalInfo.ifIncludeTransportation?.transportation?.compactMap(\.self)
            .compactMap { transportation -> Transportation? in
                guard let id = transportation.id else {
                    return nil
                }
                
                return Transportation(
                    id: id,
                    type: Lookup(code: transportation.type?.code, desc: transportation.type?.description),
                    attribute: transportation.attribute,
                    name: transportation.name,
                    desc: transportation.description,
                    url: transportation.url
                )
            }

        self.spa = additionalInfo.ifIncludeSpa?.spa?.edges.compactMap(\.self?.node)
            .compactMap { node -> Spa? in
                guard let id = node.id, let name = node.name else { return nil }
                
                let address = (node.contactInformation?.address).map { address in
                    Property.Address(
                        country: (address.country).flatMap { c in
                            Lookup(code: c.code, desc: c.description)
                        },
                        stateProvince: Lookup(code: nil, desc: address.stateProvince) ,
                        city: address.city,
                        line1: address.line1,
                        postalCode: address.postalCode
                    )
                }
                
                return Spa(
                    id: id,
                    name: name,
                    appointmentRequired: node.appointmentRequired,
                    onProperty: node.onProperty,
                    operationHours: node.operationHours,
                    contact: SimpleContactInformation(
                        address: address,
                        emails: node.contactInformation?.emails?.compactMap(\.self) ?? [],
                        phones: node.contactInformation?.phones?.compactMap(\.self) ?? []
                    ),
                    url: node.url,
                    distance: Distance(
                        desc: node.distanceDetails?.description,
                        value: node.distanceDetails?.value,
                        unit: Lookup(
                            code: node.distanceDetails?.unit?.code,
                            desc: node.distanceDetails?.unit?.description
                        )
                    ),
                    bookNowURL: node.bookNowURL,
                    spaServices: node.spaServices?.compactMap(\.self) ?? []
                )
            }
        
        self.swimming = additionalInfo.ifIncludeSwimming?.swimming?.edges.compactMap(\.self?.node)
            .compactMap { node -> Swimming? in
                guard let id = node.id, let name = node.name else { return nil }
                return Swimming(
                    id: id,
                    name: name,
                    onProperty: node.onProperty,
                    operationHours: node.operationHours,
                    phones: node.contactInformation?.phones?.compactMap(\.self) ?? [],
                    details: node.details?.compactMap(\.self) ?? []
                )
            }
        
        self.fitness = additionalInfo.ifIncludeFitness?.fitness?.edges.compactMap(\.self?.node)
            .compactMap { node -> Fitness? in
                guard let id = node.id, let name = node.name, let onProperty = node.onProperty else { return nil }
                
                let fitnessDetails = node.fitnessDetails?.compactMap(\.self)
                    .compactMap { fitness -> Fitness.Detail? in
                        let allFields = [
                            fitness.cardioEquip,
                            fitness.classes,
                            fitness.equipment,
                            fitness.freeWeights,
                            fitness.guestPriv,
                            fitness.services,
                        ]
                        
                        let containsValue = allFields.contains { string in
                            guard let string else { return false }
                            return string.isEmpty == false
                        }
                        
                        guard containsValue else { return nil }
                        
                        return Fitness.Detail(
                            cardioEquip: fitness.cardioEquip,
                            classes: fitness.classes,
                            equipment: fitness.equipment,
                            freeWeights: fitness.freeWeights,
                            guestPriv: fitness.guestPriv,
                            services: fitness.services,
                        )
                    }
                
                let contactInfo = node.contactInformation.map { contact in
                    return SimpleContactInformation(
                        address: Address(
                            country: (contact.address?.country).flatMap { c in
                                Lookup(code: c.code, desc: c.description)
                            },
                            stateProvince: Lookup(code: contact.address?.stateProvince, desc: nil),
                            city: contact.address?.city,
                            line1: contact.address?.line1,
                            postalCode: contact.address?.postalCode
                        ),
                        emails: contact.emails?.compactMap(\.self) ?? [],
                        phones: contact.phones?.compactMap(\.self) ?? []
                    )
                }
                
                let distanceDetail = node.distanceDetails.flatMap { detail in
                    Property.Distance(
                        desc: detail.description,
                        value: detail.value,
                        unit: (detail.unit?.code).flatMap { code in
                            Lookup(code: code, desc: detail.unit?.description)
                        }
                    )
                }
                
                return Fitness(
                    id: id,
                    name: name,
                    onProperty: onProperty,
                    operationHours: node.operationHours,
                    contactInfo: contactInfo,
                    url: node.url,
                    category: Lookup(code: node.category?.code, desc: node.category?.description),
                    desc: node.description,
                    fitnessDetails: fitnessDetails,
                    distanceDetail: distanceDetail
                )
            }
                
        self.facilitiesAndServices = additionalInfo.ifIncludeFacilities?.facilitiesAndServices?.compactMap(\.self)
            .map { facilitiesAndService in
                FacilitiesAndService(
                    category: facilitiesAndService.categoryType?.code,
                    desc: facilitiesAndService.description ?? "",
                    details: facilitiesAndService.details?.compactMap(\.self).map { detail in
                        FacilitiesAndService.Detail(key: detail.key, value: detail.value, id: detail.lookupId)
                    } ?? []
                )
            }
        
        self.messages = additionalInfo.messages?.ifIncludeMessages?.edges.compactMap(\.self?.node)
            .compactMap { node -> Message? in
                guard let text = node.text else { return nil }
                
                return Message(
                    text: text,
                    title: node.title,
                    image: node.image,
                    alternateImageText: node.alternateImageText,
                    url: node.url,
                    categoryTypes: node.categoryTypes?.compactMap(\.self).compactMap { categoryType in
                        Lookup(code: categoryType.code, desc: categoryType.description)
                    } ?? []
                )
            }
    }
}

extension UXLCommonGraph.PhotoGallery {
    func gallerys() -> [Property.Media.Category : [Property.Media.Image]] {
        var result: [Property.Media.Category : [Property.Media.Image]] = [:]
        for category in Property.Media.Category.allCases {
            let edges: [UXLCommonGraph.IOSChinaCommonDataProductImageFragment.Edge]? = {
                switch category {
                case .preferred:
                    return nil
                case .hotelView:
                    return hotelView?.edges?.compactMap(\.self)
                case .guestRooms:
                    return guestRooms?.edges?.compactMap(\.self)
                case .suites:
                    return suites?.edges?.compactMap(\.self)
                case .features:
                    return features?.edges?.compactMap(\.self)
                case .dining:
                    return dining?.edges?.compactMap(\.self)
                case .recreationAndFitness:
                    return recreationAndFitness?.edges?.compactMap(\.self)
                case .spa:
                    return spa?.edges?.compactMap(\.self)
                case .activities:
                    return activities?.edges?.compactMap(\.self)
                case .eventsAndMeetings:
                    return eventsAndMeetings?.edges?.compactMap(\.self)
                case .services:
                    return services?.edges?.compactMap(\.self)
                case .nearbyAttractions:
                    return nearbyAttractions?.edges?.compactMap(\.self)
                case .floorPlans:
                    return guestRoomFloorPlan?.edges?.compactMap(\.self)
                case .weddings:
                    return weddings?.edges?.compactMap(\.self)
                }
            }()
            result[category] = edges?.compactMap(\.node).compactMap(Property.Media.Image.init(from:))
        }
        return result
    }
}


extension UXLCommonGraph {
    typealias PhotoGallery = UXLCommonGraph.IOSChinaPropertyInformationFragment.AsHotel.Media.PhotoGallery
    typealias Restaurants = UXLCommonGraph.IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants
    typealias PropertyAttribute = UXLCommonGraph.IOSChinaPropertyAttributesQuery.Data.Property.AsHotel.Attribute
}


extension Property.Media.Image {
    init?(from node: UXLCommonGraph.IOSChinaCommonDataProductImageFragment.Edge.Node) {
        guard let classicHorizontal = node.imageUrls?.classicHorizontal else { return nil }
        self.init(path: classicHorizontal, title: node.caption)
    }
}

extension UXLCommonGraph.IOSChinaPropertyInformationFragment {
    var property: Property? {
        let property = Property(id: id)
        property.name = basicInformation?.name
        property.brand = {
            guard let brand = basicInformation?.brand,
                  let brandName = brand.name else { return nil }
            return Property.Brand(id: brand.id, name: brandName)
        }()
        return property
    }
}
