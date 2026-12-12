//
//  MockAdditionalInformationBuilder.swift
//  CommonData
//
//  Created by Paul Kim on 6/8/25.
//

import Foundation

extension MockProperty.AdditionalInformation {
    
    /// A builder for creating mock AdditionalInformation objects using method chaining.
    public struct Builder {
        
        // MARK: - Properties
        
        private var facilitiesInformation: [FacilityService] = []
        private var fitnessInformation: [FitnessInformationItem] = []
        private var policyInformation: Policy?
        private var spaInformation: [SpaInformationItem] = []
        private var swimmingInformation: [SwimmingInformationItem] = []
        private var transportationInformation: [TransportationInformationItem] = []
        private var airportInformation: [AirportInformationItem] = []
        private var attractionInformation: [AttractionInformationItem] = []
        private var messages: [MessageInformationItem] = []
        
        // MARK: - Initialization
        
        public init() {}
        
        // MARK: - Policy Configuration
        
        public func policy(
            checkInTime: String,
            checkOutTime: String,
            petsAllowed: Bool,
            petsPolicyDescription: String? = nil,
            petPolicies: [Policy.PetPolicy] = []
        ) -> Builder {
            var builder = self
            builder.policyInformation = Policy(
                checkInTime: checkInTime,
                checkOutTime: checkOutTime,
                petsAllowed: petsAllowed,
                petsPolicyDescription: petsPolicyDescription,
                petPolicies: petPolicies
            )
            return builder
        }
        
        // MARK: - Building
        
        public func build() -> CommonData.AdditionalInformation {
            return CommonData.AdditionalInformation(
                facilitiesInformation: facilitiesInformation,
                fitnessInformation: fitnessInformation,
                policyInformation: policyInformation,
                spaInformation: spaInformation,
                swimmingInformation: swimmingInformation,
                transportationInformation: transportationInformation,
                airportInformation: airportInformation,
                attractionInformation: attractionInformation,
                messages: messages
            )
        }
        
        // MARK: - Result Builder Support
        
        @resultBuilder
        public struct FacilityServiceArrayBuilder {
            public static func buildBlock(_ components: FacilityService...) -> [FacilityService] {
                components
            }
        }
        
        @resultBuilder
        public struct FitnessArrayBuilder {
            public static func buildBlock(_ components: FitnessInformationItem...) -> [FitnessInformationItem] {
                components
            }
        }
        
        @resultBuilder
        public struct SpaArrayBuilder {
            public static func buildBlock(_ components: SpaInformationItem...) -> [SpaInformationItem] {
                components
            }
        }
        
        @resultBuilder
        public struct SwimmingArrayBuilder {
            public static func buildBlock(_ components: SwimmingInformationItem...) -> [SwimmingInformationItem] {
                components
            }
        }
        
        @resultBuilder
        public struct TransportationArrayBuilder {
            public static func buildBlock(_ components: TransportationInformationItem...) -> [TransportationInformationItem] {
                components
            }
        }
        
        @resultBuilder
        public struct AirportArrayBuilder {
            public static func buildBlock(_ components: AirportInformationItem...) -> [AirportInformationItem] {
                components
            }
        }
        
        @resultBuilder
        public struct AttractionArrayBuilder {
            public static func buildBlock(_ components: AttractionInformationItem...) -> [AttractionInformationItem] {
                components
            }
        }
        
        @resultBuilder
        public struct MessageArrayBuilder {
            public static func buildBlock(_ components: MessageInformationItem...) -> [MessageInformationItem] {
                components
            }
        }
        
        // MARK: - Facilities Information
        
        public func facilities(@FacilityServiceArrayBuilder _ content: () -> [FacilityService]) -> Builder {
            var builder = self
            builder.facilitiesInformation = content()
            return builder
        }
        
        // MARK: - Fitness Information
        
        public func fitness(@FitnessArrayBuilder _ content: () -> [FitnessInformationItem]) -> Builder {
            var builder = self
            builder.fitnessInformation = content()
            return builder
        }
        
        // MARK: - Spa Information
        
        public func spa(@SpaArrayBuilder _ content: () -> [SpaInformationItem]) -> Builder {
            var builder = self
            builder.spaInformation = content()
            return builder
        }
        
        // MARK: - Swimming Information
        
        public func swimming(@SwimmingArrayBuilder _ content: () -> [SwimmingInformationItem]) -> Builder {
            var builder = self
            builder.swimmingInformation = content()
            return builder
        }
        
        // MARK: - Transportation Information
        
        public func transportation(@TransportationArrayBuilder _ content: () -> [TransportationInformationItem]) -> Builder {
            var builder = self
            builder.transportationInformation = content()
            return builder
        }
        
        // MARK: - Airport Information
        public func airport(@AirportArrayBuilder _ content: () -> [AirportInformationItem]) -> Builder {
            var builder = self
            builder.airportInformation = content()
            return builder
        }
        
        // MARK: - Attraction Information
        public func attraction(@AttractionArrayBuilder _ content: () -> [AttractionInformationItem]) -> Builder {
            var builder = self
            builder.attractionInformation = content()
            return builder
        }
        
        // MARK: - Messages
        
        public func messages(@MessageArrayBuilder _ content: () -> [MessageInformationItem]) -> Builder {
            var builder = self
            builder.messages = content()
            return builder
        }
    }
}

