//
//  MockAdditionalInformationBuilderTests.swift
//  CommonDataTests
//
//  Created by Paul Kim on 6/9/25.
//

import Testing
@testable import CommonData

@Suite("MockAdditionalInformationBuilder Tests")
struct MockAdditionalInformationBuilderTests {
    
    // MARK: - Test Data
    
    // Policy data
    private let policyCheckInTime = "15:00"
    private let policyCheckOutTime = "11:00"
    private let policyPetsDescription = "Pets welcome with a non-refundable fee"
    private let petRefundableFee = 25.0
    private let petNonRefundableFee = 50.0
    private let petNumberAllowed = 2
    private let petAdditionalFee = 10.0
    private let petMaxWeight = 40
    
    // Business service data
    private let businessCategoryType = "BUSINESS_SERVICES"
    private let businessDescription = "Full-service business center"
    private let businessCenterKey = "BUSINESS_CENTER"
    private let businessCenterValue = "24-hour business center"
    private let businessCenterLookupId = "BUS001"
    private let printingKey = "PRINTING"
    private let printingValue = "Printing and copying services"
    private let printingLookupId = "BUS002"
    private let conferenceKey = "CONFERENCE"
    private let conferenceValue = "Conference rooms available"
    private let conferenceLookupId = "BUS003"
    
    // Parking service data
    private let parkingCategoryType = "PARKING"
    private let parkingDescription = "Multiple parking options available"
    private let selfParkingKey = "SELF_PARKING"
    private let selfParkingValue = "Self parking in garage"
    private let selfParkingLookupId = "PARK001"
    
    // Fitness data
    private let fitnessId = "FITNESS-001"
    private let fitnessName = "Grand Hotel Fitness Center"
    private let fitnessUrl = "https://hotel.com/fitness"
    private let fitnessCategoryCode = "FITNESS_CENTER"
    private let fitnessCategoryDescription = "Fitness Center"
    private let fitnessCardioDescription = "State-of-the-art cardio equipment including treadmills, ellipticals, and bikes"
    private let fitnessClassesDescription = "Daily yoga, pilates, and spinning classes"
    private let fitnessAvailableEquipmentDescription = "Full range of strength training equipment"
    private let fitnessFreeWeightsDescription = "Free weights from 5 to 100 lbs"
    private let fitnessGuestPrivilegesDescription = "Complimentary access for all hotel guests"
    private let fitnessOperationHoursDescription = "Open 24 hours with staff from 6 AM to 10 PM"
    private let fitnessOtherServicesDescription = "Personal training and fitness assessments available"
    private let fitnessDescription = "Cardio Equipment,Free Weights"
    
    // Spa data
    private let spaId = "SPA-001"
    private let spaBookNowUrl = "https://spa.marriott.com/book"
    private let spaUrl = "https://spa.marriott.com"
    private let spaName = "Serenity Spa"
    private let spaOperationHoursDescription = "9 AM - 9 PM daily"
    private let spaServices = ["Swedish Massage", "Deep Tissue Massage", "Hot Stone Therapy", "Facial Treatments", "Body Wraps", "Manicure & Pedicure"]
    private let spaAddress = "123 Spa Level, Grand Hotel"
    private let spaCity = "San Francisco"
    private let spaState = "CA"
    private let spaCountryCode = "US"
    private let spaCountry = "United States"
    private let spaPostalCode = "94105"
    private let spaEmail = "spa@grandhotel.com"
    private let spaPhone = "+1 415 555 0200"
    
    // Swimming data
    private let outdoorPoolId = "POOL-001"
    private let outdoorPoolName = "Rooftop Infinity Pool"
    private let outdoorPoolOperationHours = "6 AM - 10 PM (Seasonal)"
    private let outdoorPoolDescription = "Heated outdoor infinity pool with city views"
    private let outdoorPoolDetails = ["Heated year-round", "Towel service", "Poolside bar", "Cabanas available"]
    private let outdoorPoolCategoryCode = "OUTDOOR_POOL"
    private let outdoorPoolCategoryDescription = "Outdoor Pool"
    
    private let indoorPoolId = "POOL-002"
    private let indoorPoolName = "Lap Pool"
    private let indoorPoolOperationHours = "5 AM - 11 PM"
    private let indoorPoolDescription = "25-meter indoor lap pool"
    private let indoorPoolDetails = ["6 lap lanes", "Lifeguard on duty", "Swimming lessons available"]
    private let indoorPoolCategoryCode = "INDOOR_POOL"
    private let indoorPoolCategoryDescription = "Indoor Pool"
    
    // Transportation data
    private let transportationId = "TRANS-001"
    private let transportationAttribute = "PRIMARY"
    private let transportationDescription = "San Francisco International Airport"
    private let transportationDistance = "14 miles"
    private let transportationName = "San Francisco International Airport (SFO)"
    private let transportationTypeCode = "AIRPORT"
    private let transportationTypeDescription = "Airport"
    private let transportationUrl = "https://www.flysfo.com"
    
    // Message data
    private let messageCategoryCode1 = "PROPERTY_MESSAGE"
    private let messageCategoryDescription1 = "Property Message"
    private let messageCategoryCode2 = "RENOVATION"
    private let messageCategoryDescription2 = "Renovation Notice"
    private let messageImage = "https://cdn.hotel.com/messages/renovation-notice.jpg"
    private let messageAlternateImageText = "Spa renovation rendering"
    private let messageText = "We are excited to announce our spa renovation beginning January 2025. The fitness center will remain open."
    private let messageTitle = "Spa Renovation Notice"
    private let messageUrl = "https://hotel.com/renovation-updates"
    
    // MARK: - Test
    
    @Test("Successfully builds complete additional information with all features")
    func testSuccessfulBuilding() throws {
        // Build complete additional information with all components
        let info = MockProperty.AdditionalInformation.Builder()
            // Policy with pet policies
            .policy(
                checkInTime: policyCheckInTime,
                checkOutTime: policyCheckOutTime,
                petsAllowed: true,
                petsPolicyDescription: policyPetsDescription,
                petPolicies: [
                    (
                        refundableFee: petRefundableFee,
                        nonRefundableFee: petNonRefundableFee,
                        numberAllowed: petNumberAllowed,
                        additionalPetFee: petAdditionalFee,
                        maxWeight: petMaxWeight
                    )
                ]
            )
            // Facilities with multiple services
            .facilities {
                FacilityService(
                    categoryType: businessCategoryType,
                    description: businessDescription,
                    details: [
                        (key: businessCenterKey, value: businessCenterValue, lookupId: businessCenterLookupId),
                        (key: printingKey, value: printingValue, lookupId: printingLookupId),
                        (key: conferenceKey, value: conferenceValue, lookupId: conferenceLookupId)
                    ]
                )
                FacilityService(
                    categoryType: parkingCategoryType,
                    description: parkingDescription,
                    details: [
                        (key: selfParkingKey, value: selfParkingValue, lookupId: selfParkingLookupId)
                    ]
                )
            }
            // Fitness with full details
            .fitness {
                FitnessInformationItem(
                    id: fitnessId,
                    name: fitnessName,
                    onProperty: true,
                    url: fitnessUrl,
                    categoryCode: fitnessCategoryCode,
                    categoryDescription: fitnessCategoryDescription,
                    featured: true,
                    details: [
                        FitnessDetail(
                            cardioEquipmentDescription: fitnessCardioDescription,
                            classesDescription: fitnessClassesDescription,
                            availableEquipmentDescription: fitnessAvailableEquipmentDescription,
                            freeWeightsDescription: fitnessFreeWeightsDescription,
                            guestPrivilegesDescription: fitnessGuestPrivilegesDescription,
                            operationHoursDescription: fitnessOperationHoursDescription,
                            otherServicesDescription: fitnessOtherServicesDescription,
                            contactInformation: nil,
                            distanceInformation: nil
                        )
                    ],
                    description: fitnessDescription
                )
            }
            // Spa with contact info
            .spa {
                SpaInformationItem(
                    id: spaId,
                    appointmentRequired: true,
                    bookNowUrl: spaBookNowUrl,
                    url: spaUrl,
                    featured: true,
                    name: spaName,
                    onProperty: true,
                    operationHoursDescription: spaOperationHoursDescription,
                    spaServices: spaServices,
                    contactInformation: CommonData.AdditionalInformation.Contact(
                        address: spaAddress,
                        city: spaCity,
                        stateProvince: spaState,
                        countryCode: spaCountryCode,
                        country: spaCountry,
                        postalCode: spaPostalCode,
                        emails: [spaEmail],
                        phones: [spaPhone]
                    ),
                    distanceInformation: nil
                )
            }
            // Swimming with multiple pools
            .swimming {
                SwimmingInformationItem(
                    id: outdoorPoolId,
                    name: outdoorPoolName,
                    onProperty: true,
                    oeprationHoursDescription: outdoorPoolOperationHours,
                    featured: true,
                    description: outdoorPoolDescription,
                    details: outdoorPoolDetails,
                    categoryCode: outdoorPoolCategoryCode,
                    categoryDescription: outdoorPoolCategoryDescription,
                    contactInformation: nil,
                    distanceInformation: nil
                )
                SwimmingInformationItem(
                    id: indoorPoolId,
                    name: indoorPoolName,
                    onProperty: true,
                    oeprationHoursDescription: indoorPoolOperationHours,
                    featured: false,
                    description: indoorPoolDescription,
                    details: indoorPoolDetails,
                    categoryCode: indoorPoolCategoryCode,
                    categoryDescription: indoorPoolCategoryDescription,
                    contactInformation: nil,
                    distanceInformation: nil
                )
            }
            // Transportation
            .transportation {
                TransportationInformationItem(
                    id: transportationId,
                    attribute: transportationAttribute,
                    description: transportationDescription,
                    distance: transportationDistance,
                    name: transportationName,
                    isPrimaryAirportForProperty: true,
                    typeCode: transportationTypeCode,
                    typeDescription: transportationTypeDescription,
                    url: transportationUrl,
                    vacationsByMarriottAirport: true,
                    contactInformation: nil
                )
            }
            // Messages
            .messages {
                MessageInformationItem(
                    categoryTypes: [
                        (code: messageCategoryCode1, description: messageCategoryDescription1),
                        (code: messageCategoryCode2, description: messageCategoryDescription2)
                    ],
                    image: messageImage,
                    alternateImageText: messageAlternateImageText,
                    text: messageText,
                    title: messageTitle,
                    url: messageUrl
                )
            }
            .build()
        
        // Validate all properties
        
        // Policy
        let policy = try #require(info.policyInformation)
        #expect(policy.checkInTime == policyCheckInTime)
        #expect(policy.checkOutTime == policyCheckOutTime)
        #expect(policy.petsAllowed == true)
        #expect(policy.petsPolicyDescription == policyPetsDescription)
        #expect(policy.petPolicies.count == 1)
        
        let petPolicy = policy.petPolicies[0]
        #expect(petPolicy.refundableFee == petRefundableFee)
        #expect(petPolicy.nonRefundableFee == petNonRefundableFee)
        #expect(petPolicy.numberAllowed == petNumberAllowed)
        #expect(petPolicy.additionalPetFee == petAdditionalFee)
        #expect(petPolicy.maxWeight == petMaxWeight)
        
        // Facilities
        #expect(info.facilitiesInformation.count == 2)
        
        let businessService = info.facilitiesInformation[0]
        #expect(businessService.categoryType == businessCategoryType)
        #expect(businessService.description == businessDescription)
        #expect(businessService.details.count == 3)
        #expect(businessService.details[0].key == businessCenterKey)
        #expect(businessService.details[0].value == businessCenterValue)
        #expect(businessService.details[0].lookupId == businessCenterLookupId)
        
        let parkingService = info.facilitiesInformation[1]
        #expect(parkingService.categoryType == parkingCategoryType)
        #expect(parkingService.description == parkingDescription)
        #expect(parkingService.details.count == 1)
        
        // Fitness
        #expect(info.fitnessInformation.count == 1)
        let fitness = info.fitnessInformation[0]
        #expect(fitness.id == fitnessId)
        #expect(fitness.name == fitnessName)
        #expect(fitness.onProperty == true)
        #expect(fitness.url == fitnessUrl)
        #expect(fitness.categoryCode == fitnessCategoryCode)
        #expect(fitness.featured == true)
        #expect(fitness.details.count == 1)
        #expect(fitness.description == fitnessDescription)
        
        let fitnessDetail = fitness.details[0]
        #expect(fitnessDetail.cardioEquipmentDescription == fitnessCardioDescription)
        #expect(fitnessDetail.classesDescription == fitnessClassesDescription)
        #expect(fitnessDetail.availableEquipmentDescription == fitnessAvailableEquipmentDescription)
        #expect(fitnessDetail.freeWeightsDescription == fitnessFreeWeightsDescription)
        #expect(fitnessDetail.guestPrivilegesDescription == fitnessGuestPrivilegesDescription)
        #expect(fitnessDetail.operationHoursDescription == fitnessOperationHoursDescription)
        #expect(fitnessDetail.otherServicesDescription == fitnessOtherServicesDescription)
        
        // Spa
        #expect(info.spaInformation.count == 1)
        let spa = info.spaInformation[0]
        #expect(spa.id == spaId)
        #expect(spa.appointmentRequired == true)
        #expect(spa.bookNowUrl == spaBookNowUrl)
        #expect(spa.url == spaUrl)
        #expect(spa.featured == true)
        #expect(spa.name == spaName)
        #expect(spa.operationHoursDescription == spaOperationHoursDescription)
        #expect(spa.spaServices == spaServices)
        
        let spaContact = try #require(spa.contactInformation)
        #expect(spaContact.address == spaAddress)
        #expect(spaContact.city == spaCity)
        #expect(spaContact.stateProvince == spaState)
        #expect(spaContact.countryCode == spaCountryCode)
        #expect(spaContact.country == spaCountry)
        #expect(spaContact.postalCode == spaPostalCode)
        #expect(spaContact.emails == [spaEmail])
        #expect(spaContact.phones == [spaPhone])
        
        // Swimming
        #expect(info.swimmingInformation.count == 2)
        
        let outdoorPool = info.swimmingInformation[0]
        #expect(outdoorPool.id == outdoorPoolId)
        #expect(outdoorPool.name == outdoorPoolName)
        #expect(outdoorPool.oeprationHoursDescription == outdoorPoolOperationHours)
        #expect(outdoorPool.featured == true)
        #expect(outdoorPool.description == outdoorPoolDescription)
        #expect(outdoorPool.details == outdoorPoolDetails)
        #expect(outdoorPool.categoryCode == outdoorPoolCategoryCode)
        
        let indoorPool = info.swimmingInformation[1]
        #expect(indoorPool.id == indoorPoolId)
        #expect(indoorPool.name == indoorPoolName)
        #expect(indoorPool.featured == false)
        
        // Transportation
        #expect(info.transportationInformation.count == 1)
        let transport = info.transportationInformation[0]
        #expect(transport.id == transportationId)
        #expect(transport.attribute == transportationAttribute)
        #expect(transport.description == transportationDescription)
        #expect(transport.distance == transportationDistance)
        #expect(transport.name == transportationName)
        #expect(transport.isPrimaryAirportForProperty == true)
        #expect(transport.typeCode == transportationTypeCode)
        #expect(transport.url == transportationUrl)
        #expect(transport.vacationsByMarriottAirport == true)
        
        // Messages
        #expect(info.messages.count == 1)
        let message = info.messages[0]
        #expect(message.categoryTypes.count == 2)
        #expect(message.categoryTypes[0].code == messageCategoryCode1)
        #expect(message.categoryTypes[1].code == messageCategoryCode2)
        #expect(message.image == messageImage)
        #expect(message.alternateImageText == messageAlternateImageText)
        #expect(message.text == messageText)
        #expect(message.title == messageTitle)
        #expect(message.url == messageUrl)
    }
}