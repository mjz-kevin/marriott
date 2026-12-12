//
//  File.swift
//  CommonData
//
//  Created by Alan Downs on 3/7/25.
//

import SwiftUI

@Observable public final class AdditionalInformation: @unchecked Sendable {
    public private(set) var facilitiesInformation: [FacilityService]
    public private(set) var fitnessInformation: [FitnessInformationItem]
    public private(set) var policyInformation: Policy?
    public private(set) var spaInformation: [SpaInformationItem]
    public private(set) var swimmingInformation: [SwimmingInformationItem]
    public private(set) var transportationInformation: [TransportationInformationItem]
    public private(set) var airportInformation: [AirportInformationItem]
    public private(set) var attractionInformation: [AttractionInformationItem]
    public private(set) var messages: [MessageInformationItem]
    
    init() {
        self.facilitiesInformation = []
        self.fitnessInformation = []
        self.policyInformation = nil
        self.spaInformation = []
        self.swimmingInformation = []
        self.transportationInformation = []
        self.airportInformation = []
        self.attractionInformation = []
        self.messages = []
    }
    
    init(facilitiesInformation: [FacilityService], fitnessInformation: [FitnessInformationItem], policyInformation: Policy? = nil, spaInformation: [SpaInformationItem], swimmingInformation: [SwimmingInformationItem], transportationInformation: [TransportationInformationItem], airportInformation: [AirportInformationItem], attractionInformation: [AttractionInformationItem], messages: [MessageInformationItem]) {
        self.facilitiesInformation = facilitiesInformation
        self.fitnessInformation = fitnessInformation
        self.policyInformation = policyInformation
        self.spaInformation = spaInformation
        self.swimmingInformation = swimmingInformation
        self.transportationInformation = transportationInformation
        self.airportInformation = airportInformation
        self.attractionInformation = attractionInformation
        self.messages = messages
    }
    
    func updateFaciltiesInformation(_ facilitiesInformation: [FacilityService]) {
        self.facilitiesInformation = facilitiesInformation
    }
    
    func updateFitnessInformation(_ fitnessInformation: [FitnessInformationItem]) {
        self.fitnessInformation = fitnessInformation
    }
    
    func updatePolicyInformation(_ policyInformation: Policy?) {
        self.policyInformation = policyInformation
    }
    
    func updateSpaInformation(_ spaInformation: [SpaInformationItem]) {
        self.spaInformation = spaInformation
    }
    
    func updateSwimmingInformation(_ swimmingInformation: [SwimmingInformationItem]) {
        self.swimmingInformation = swimmingInformation
    }
    
    func updateTransportationInformation(_ transportationInformation: [TransportationInformationItem]) {
        self.transportationInformation = transportationInformation
    }
    
    func updateAirportInformation(_ airportInformation: [AirportInformationItem]) {
        self.airportInformation = airportInformation
    }
    
    func updateAttractionInformation(_ attractionInformation: [AttractionInformationItem]) {
        self.attractionInformation = attractionInformation
    }
    
    func updateMessages(_ messages: [MessageInformationItem]) {
        self.messages = messages
    }
}

public struct FacilityService: Sendable {
    public typealias DetailItem = (key: String, value: String, lookupId: String)
    
    public let categoryType: String
    public let description: String
    public let details: [DetailItem]
}

public struct FitnessInformationItem: Sendable {
    public let id: String
    public let name: String
    public let onProperty: Bool
    public let url: String?
    public let categoryCode: String
    public let categoryDescription: String
    public let featured: Bool
    public let details: [FitnessDetail]
    public let description: String?
}

public struct FitnessDetail: Sendable {
    public let cardioEquipmentDescription: String?
    public let classesDescription: String?
    public let availableEquipmentDescription: String?
    public let freeWeightsDescription: String?
    public let guestPrivilegesDescription: String?
    public let operationHoursDescription: String?
    public let otherServicesDescription: String?
    public let contactInformation: AdditionalInformation.Contact?
    public let distanceInformation: AdditionalInformation.Distance?
}

public struct Policy: Sendable {
    public typealias PetPolicy = (refundableFee: Double?, nonRefundableFee: Double?, numberAllowed: Int?, additionalPetFee: Double?, maxWeight: Int?)

    public let checkInTime: String
    public let checkOutTime: String
    public let petsAllowed: Bool
    public let petsPolicyDescription: String?
    public let petPolicies: [PetPolicy]

    public init(checkInTime: String, checkOutTime: String, petsAllowed: Bool, petsPolicyDescription: String?, petPolicies: [PetPolicy]) {
        self.checkInTime = checkInTime
        self.checkOutTime = checkOutTime
        self.petsAllowed = petsAllowed
        self.petsPolicyDescription = petsPolicyDescription
        self.petPolicies = petPolicies
    }
}

public struct SpaInformationItem: Sendable {
    public let id: String
    public let appointmentRequired: Bool
    public let bookNowUrl: String?
    public let url: String?
    public let featured: Bool
    public let name: String
    public let onProperty: Bool
    public let operationHoursDescription: String?
    public let spaServices: [String]
    public let contactInformation: AdditionalInformation.Contact?
    public let distanceInformation: AdditionalInformation.Distance?
}

public struct SwimmingInformationItem: Sendable {
    public let id: String
    public let name: String
    public let onProperty: Bool
    public let oeprationHoursDescription: String?
    public let featured: Bool
    public let description: String?
    public let details: [String]
    public let categoryCode: String
    public let categoryDescription: String
    public let contactInformation: AdditionalInformation.Contact?
    public let distanceInformation: AdditionalInformation.Distance?
}

public struct TransportationInformationItem: Sendable {
    public let id: String
    public let attribute: String?
    public let description: String?
    public let distance: String?
    public let name: String
    public let isPrimaryAirportForProperty: Bool
    public let typeCode: String
    public let typeDescription: String
    public let url: String?
    public let vacationsByMarriottAirport: Bool
    public let contactInformation: AdditionalInformation.Contact?
}

public struct AirportInformationItem: Sendable {
    public let id: String
    public let shuttlePhone: String?
    public let shuttleOperationHours: String?
}

public struct AttractionInformationItem: Sendable {
    public let id: String
    public let name: String?
    public let category: String?
    public let url: String?
    public let phone: String?
}

public struct MessageInformationItem: Sendable {
    public typealias Category = (code: String, description: String)
    
    public let categoryTypes: [Category]
    public let image: String?
    public let alternateImageText: String?
    public let text: String?
    public let title: String?
    public let url: String?
}

public extension AdditionalInformation {
    struct Contact: Sendable, Hashable {
        public let address: String?
        public let city: String?
        public let stateProvince: String?
        public let countryCode: String?
        public let country: String?
        public let postalCode: String?
        public let emails: [String]
        public let phones: [String]
    }
    
    struct Distance: Sendable {
        public let description: String
        public let direction: String
        public let unitCode: String
        public let unitDescription: String
        public let value: Double
    }
}
