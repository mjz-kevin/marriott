//
//  MockAdditionalInformation.swift
//  CommonData
//
//  Created by Paul Kim on 6/8/25.
//

import Foundation

extension MockProperty {
    
    /// Namespace for additional information related mock data
    public enum AdditionalInformation { }
}

extension MockProperty.AdditionalInformation {
    
    public static var sheratonGrandLA: CommonData.AdditionalInformation {
        Builder()
            .policy(
                checkInTime: "16:00",
                checkOutTime: "12:00",
                petsAllowed: true,
                petsPolicyDescription: "Dogs only, 25lbs or less.",
                petPolicies: [
                    (refundableFee: nil, nonRefundableFee: 75.0, numberAllowed: 1, additionalPetFee: nil, maxWeight: nil)
                ]
            )
            .facilities {
                // Catering services
                FacilityService(categoryType: "CAT.3", description: "Coffee Break", details: [])
                FacilityService(categoryType: "CAT.7", description: "Dinner", details: [])
                FacilityService(categoryType: "CAT.5", description: "Afternoon Break", details: [])
                FacilityService(categoryType: "CAT.6", description: "Reception", details: [])
                FacilityService(categoryType: "CAT.1", description: "Continental Breakfast", details: [])
                FacilityService(categoryType: "CAT.2", description: "Full Breakfast", details: [])
                FacilityService(categoryType: "CAT.4", description: "Lunch", details: [])
                
                // Business services
                FacilityService(categoryType: "BUS.1", description: "Computers", details: [])
                FacilityService(categoryType: "BUS.28", description: "Printers", details: [])
                FacilityService(categoryType: "BUS.57", description: "Network/Internet printing", details: [])
                FacilityService(categoryType: "BUS.2", description: "Copy service", details: [])
                FacilityService(categoryType: "BUS.9", description: "Fax service", details: [])
                FacilityService(categoryType: "BUS.64", description: "Post/parcel", details: [])
                FacilityService(categoryType: "BUS.62", description: "Overnight delivery/pickup", details: [])
                FacilityService(categoryType: "BUSKOR.72", description: "Full business center, onsite", details: [])
                FacilityService(categoryType: "BUS.71", description: "Full-service business center", details: [])
                
                // Accessibility features
                FacilityService(categoryType: "SEC.36", description: "Elevators", details: [])
                FacilityService(categoryType: "PHY.102B", description: "No transfer showers available", details: [])
                FacilityService(categoryType: "HAC.258", description: "Mobility accessible rooms", details: [(key: "All Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.45", description: "TV with close-captioning", details: [])
                FacilityService(categoryType: "PHY.29", description: "Service animals are welcome", details: [])
                FacilityService(categoryType: "PHY.3", description: "Vanities, accessible", details: [(key: "All Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.17", description: "Deadbolt locks, lowered", details: [(key: "Some Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.26", description: "Viewports, lowered", details: [(key: "Some Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.32", description: "Toilet seat at wheelchair height", details: [(key: "All Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.38", description: "Bathroom grab bars", details: [(key: "Some Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.39", description: "Alarm clock telephone ringers", details: [(key: "All Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.116", description: "TTY/TTD available", details: [(key: "Some Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.44", description: "Bathtub seat", details: [(key: "Some Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.115", description: "Shower wand, adjustable", details: [(key: "Some Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.114", description: "Bathtub grab bars", details: [(key: "Some Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.113", description: "Electrical outlets, lowered", details: [(key: "All Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.112", description: "Door night guards, lowered", details: [(key: "Some Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.110", description: "Roll-in shower", details: [(key: "Some Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.151", description: "Valet parking for vehicles outfitted for drivers in wheelchairs", details: [])
                FacilityService(categoryType: "PHY.111", description: "Doors with lever handles", details: [(key: "All Rooms/Suites", value: "", lookupId: "")])
                FacilityService(categoryType: "PHY.62", description: "Hearing accessible rooms and/or kits", details: [(key: "Some Rooms/Suites", value: "", lookupId: "")])
                
                // ADA compliance
                FacilityService(categoryType: "ADA.2", description: "Restaurant(s)/Lounge(s)", details: [(key: "All restaurants and lounges are accessible", value: "", lookupId: "")])
                FacilityService(categoryType: "ADA.3", description: "Meeting spaces and ballrooms", details: [(key: "All meeting space is accessible", value: "", lookupId: "")])
                FacilityService(categoryType: "ADA.12", description: "Accessible route from public entrance to accessible guest rooms", details: [(key: "is accessible", value: "", lookupId: "")])
                FacilityService(categoryType: "ADA.13", description: "Not all accessible guest rooms have a 32 inch wide opening", details: [(key: "is accessible", value: "", lookupId: "")])
                FacilityService(categoryType: "ADA.6", description: "Fitness Center", details: [(key: "is accessible", value: "", lookupId: "")])
                FacilityService(categoryType: "ADA.7", description: "Business Center", details: [(key: "Yes", value: "", lookupId: "")])
                FacilityService(categoryType: "ADA.9", description: "Registration desk", details: [(key: "is accessible", value: "", lookupId: "")])
                FacilityService(categoryType: "ADA.10", description: "Registration Desk Pathway", details: [(key: "Yes", value: "", lookupId: "")])
                
                // Hotel amenities
                FacilityService(categoryType: "", description: "Foreign exchange, nearby", details: [])
                FacilityService(categoryType: "HAC.249B", description: "Grab-n-Go breakfast, fee from", details: [(key: "8 USD", value: "", lookupId: "")])
                FacilityService(categoryType: "HAC.252B", description: "Hot breakfast, fee from", details: [(key: "15 USD", value: "", lookupId: "")])
                FacilityService(categoryType: "HAC.159", description: "Continental breakfast, fee from", details: [(key: "16 USD", value: "", lookupId: "")])
                FacilityService(categoryType: "HAC.161", description: "Full American breakfast, fee from", details: [(key: "22 USD", value: "", lookupId: "")])
                FacilityService(categoryType: "HAC.68", description: "Parking", details: [])
                FacilityService(categoryType: "HAC.63", description: "Off-site parking", details: [])
                FacilityService(categoryType: "HAC.170", description: "Concierge Lounge Hours", details: [])
                FacilityService(categoryType: "HAC.92", description: "Can In-Room Safe hold a standard size laptop", details: [])
                FacilityService(categoryType: "HAC.188", description: "Cocktail lounge with light fare", details: [])
                FacilityService(categoryType: "HAC.97", description: "Valet parking", details: [])
                FacilityService(categoryType: "HAC.129", description: "Valet same day dry cleaning", details: [])
                FacilityService(categoryType: "HAC.137", description: "Coffee/tea in-room", details: [])
                FacilityService(categoryType: "HAC.143", description: "Local restaurant dinner delivery", details: [])
                FacilityService(categoryType: "HAC.145", description: "Newspaper in lobby", details: [])
                FacilityService(categoryType: "HAC.78", description: "Safe deposit boxes, front desk", details: [])
                FacilityService(categoryType: "HAC.268", description: "All public areas non-smoking", details: [])
                FacilityService(categoryType: "HAC.45", description: "Gift/newsstand", details: [])
                FacilityService(categoryType: "HAC.98", description: "Vending machines", details: [])
                FacilityService(categoryType: "HAC.152", description: "Limousine service", details: [])
                FacilityService(categoryType: "HAC.77", description: "Room service", details: [])
                FacilityService(categoryType: "HAC.96", description: "Valet dry-cleaning", details: [(key: "Back in 7 Days", value: "", lookupId: "")])
                
                // Housekeeping
                FacilityService(categoryType: "HACKOR.50", description: "Housekeeping", details: [
                    (key: "Housekeeping Frequency", value: "Daily", lookupId: "2069"),
                    (key: "Housekeeping Baseline", value: "Not Participating", lookupId: "2071"),
                    (key: "Housekeeping Service Description", value: "Full", lookupId: "2070")
                ])
                FacilityService(categoryType: "HACKOR.50", description: "Housekeeping service daily", details: [])
                
                // Other amenities
                FacilityService(categoryType: "", description: "Bed frame height in mobility-accessible rooms can be adjusted upon request", details: [])
                FacilityService(categoryType: "", description: "This hotel has a smoke-free policy", details: [])
                
                // Car rental
                FacilityService(categoryType: "", description: "Car Rental, Nearby", details: [(key: "Hertz, 1-213-765-8659", value: "", lookupId: "")])
                FacilityService(categoryType: "", description: "Car Rental, Nearby", details: [(key: "Avis, 1-800-331-1212", value: "", lookupId: "")])
                FacilityService(categoryType: "", description: "Car Rental, Nearby", details: [(key: "Budget, 1-800-527-7000", value: "", lookupId: "")])
            }
            .fitness {
                FitnessInformationItem(
                    id: "laxgr.5968468",
                    name: "Sheraton Fitness",
                    onProperty: true,
                    url: nil,
                    categoryCode: "RST.23",
                    categoryDescription: "Fitness center on-site",
                    featured: false,
                    details: [
                        FitnessDetail(
                            cardioEquipmentDescription: "Cardiovascular Equipment",
                            classesDescription: nil,
                            availableEquipmentDescription: nil,
                            freeWeightsDescription: "Free weights",
                            guestPrivilegesDescription: nil,
                            operationHoursDescription: "24 Hours, 7 days a week",
                            otherServicesDescription: nil,
                            contactInformation: nil,
                            distanceInformation: nil
                        )
                    ],
                    description: "Cardio Equipment,Free Weights"
                )
                FitnessInformationItem(
                    id: "laxgr.6530996",
                    name: "LA Fitness",
                    onProperty: false,
                    url: "https://www.lafitness.com/Pages/clubhome.aspx?clubid=1211&utm_source=google&utm_medium=googlemaps&utm_campaign=maps",
                    categoryCode: "RST.21",
                    categoryDescription: "Fitness center off-site",
                    featured: false,
                    details: [
                        FitnessDetail(
                            cardioEquipmentDescription: "Cardiovascular Equipment",
                            classesDescription: nil,
                            availableEquipmentDescription: nil,
                            freeWeightsDescription: "Free weights",
                            guestPrivilegesDescription: nil,
                            operationHoursDescription: nil,
                            otherServicesDescription: nil,
                            contactInformation: nil,
                            distanceInformation: CommonData.AdditionalInformation.Distance(
                                description: "0.1 mi",
                                direction: "",
                                unitCode: "mi",
                                unitDescription: "Miles",
                                value: 0.1
                            )
                        )
                    ],
                    description: "Cardio Equipment,Free Weights"
                )
            }
            .spa {
                SpaInformationItem(
                    id: "laxgr.6530993",
                    appointmentRequired: false,
                    bookNowUrl: nil,
                    url: "https://www.desuar.com/",
                    featured: false,
                    name: "DESUAR Spa",
                    onProperty: false,
                    operationHoursDescription: "Mon,Tue,Wed,Thu,Fri,Sun: 11:00 AM - 07:00 PM",
                    spaServices: [
                        "Body scrub",
                        "Couple's Massage",
                        "Facials",
                        "Massages",
                        "Therapy baths",
                        "Waxing"
                    ],
                    contactInformation: CommonData.AdditionalInformation.Contact(
                        address: "",
                        city: "",
                        stateProvince: "",
                        countryCode: "",
                        country: "",
                        postalCode: "",
                        emails: [],
                        phones: ["+1 213 2657908"]
                    ),
                    distanceInformation: CommonData.AdditionalInformation.Distance(
                        description: "0.6 mi",
                        direction: "",
                        unitCode: "mi",
                        unitDescription: "Miles",
                        value: 0.6
                    )
                )
                SpaInformationItem(
                    id: "laxgr.6807251",
                    appointmentRequired: false,
                    bookNowUrl: "https://spa.ritzcarlton.com/#/en-US/LosAngeles/spa/",
                    url: "https://www.ritzcarlton.com/en/hotels/california/los-angeles/spa",
                    featured: false,
                    name: "The Ritz-Carlton Spa, Los Angeles",
                    onProperty: false,
                    operationHoursDescription: "Fri,Sat,Sun: 10:00 AM - 06:00 PM, Mon,Thu: 10:00 AM - 05:00 PM",
                    spaServices: [
                        "Body scrub",
                        "Body wrap",
                        "Couple's Massage",
                        "Eye Treatments",
                        "Facials",
                        "Foot bath",
                        "Lip Treatments",
                        "Makeup Services",
                        "Manicures/pedicures",
                        "Massages",
                        "Men's services",
                        "Waxing"
                    ],
                    contactInformation: CommonData.AdditionalInformation.Contact(
                        address: "",
                        city: "",
                        stateProvince: "",
                        countryCode: "",
                        country: "",
                        postalCode: "",
                        emails: ["RC_LosAngelesSpaConcierge@marriott.com"],
                        phones: ["+1 213 7634400"]
                    ),
                    distanceInformation: CommonData.AdditionalInformation.Distance(
                        description: "0.6 mi",
                        direction: "",
                        unitCode: "mi",
                        unitDescription: "Miles",
                        value: 0.6
                    )
                )
            }
            .swimming {
                SwimmingInformationItem(
                    id: "laxgr.32679",
                    name: "Santa Monica Beach",
                    onProperty: false,
                    oeprationHoursDescription: nil,
                    featured: false,
                    description: nil,
                    details: [],
                    categoryCode: "RST.5",
                    categoryDescription: "Beach",
                    contactInformation: CommonData.AdditionalInformation.Contact(
                        address: "",
                        city: "",
                        stateProvince: "",
                        countryCode: "",
                        country: "",
                        postalCode: "",
                        emails: [],
                        phones: []
                    ),
                    distanceInformation: CommonData.AdditionalInformation.Distance(
                        description: "15.0 mi",
                        direction: "",
                        unitCode: "mi",
                        unitDescription: "Miles",
                        value: 15.0
                    )
                )
                SwimmingInformationItem(
                    id: "laxgr.32680",
                    name: "Malibu Beach",
                    onProperty: false,
                    oeprationHoursDescription: nil,
                    featured: false,
                    description: nil,
                    details: [],
                    categoryCode: "RST.5",
                    categoryDescription: "Beach",
                    contactInformation: CommonData.AdditionalInformation.Contact(
                        address: "",
                        city: "",
                        stateProvince: "",
                        countryCode: "",
                        country: "",
                        postalCode: "",
                        emails: [],
                        phones: []
                    ),
                    distanceInformation: CommonData.AdditionalInformation.Distance(
                        description: "25.0 mi",
                        direction: "",
                        unitCode: "mi",
                        unitDescription: "Miles",
                        value: 25.0
                    )
                )
                SwimmingInformationItem(
                    id: "laxgr.32681",
                    name: "Venice Beach",
                    onProperty: false,
                    oeprationHoursDescription: nil,
                    featured: false,
                    description: nil,
                    details: [],
                    categoryCode: "RST.5",
                    categoryDescription: "Beach",
                    contactInformation: CommonData.AdditionalInformation.Contact(
                        address: "",
                        city: "",
                        stateProvince: "",
                        countryCode: "",
                        country: "",
                        postalCode: "",
                        emails: [],
                        phones: []
                    ),
                    distanceInformation: CommonData.AdditionalInformation.Distance(
                        description: "16.0 mi",
                        direction: "",
                        unitCode: "mi",
                        unitDescription: "Miles",
                        value: 16.0
                    )
                )
            }
            .transportation {
                // Airports
                TransportationInformationItem(
                    id: "LAX",
                    attribute: "TRP.17",
                    description: "Estimated taxi fare: 70.00 USD (one way);Get on I-105 E,3 min (1.4 mi). Continue on I-105 E. Take I-110 N to W 6th St. Take the 4th St/9th St/3rd St/6th St exit from CA-110,16 min (15.8 mi). Follow W 6th St and S Hope St to your destination.;On Time Transportation Network; fee: 60.00 USD (one way) ;on request; PHONE: 1 855-463-5252",
                    distance: "18.0 mi SW",
                    name: "Los Angeles International Airport (LAX)",
                    isPrimaryAirportForProperty: true,
                    typeCode: "Airport",
                    typeDescription: "Airport",
                    url: nil,
                    vacationsByMarriottAirport: true,
                    contactInformation: nil
                )
                TransportationInformationItem(
                    id: "BUR",
                    attribute: "TRP.17",
                    description: "Estimated taxi fare: 70.00 USD (one way);Get on US-101 S/Hollywood Fwy in Los Angeles from N Hollywood Way and Barham Blvd, 16 min for (5.5 miles), Take the Interstate 110 S exit from CA-110/Harbor Fwy, 17 min for (8.7 miles), Continue on W 6th St. Drive to S Hope St, 3 min (0.3 miles);On Time Transportation Network; fee: 50.00 USD (one way) ;on request; PHONE: 1 818-8408840",
                    distance: "15.0 mi NW",
                    name: "Hollywood Burbank Airport (BUR)",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Airport",
                    typeDescription: "Airport",
                    url: nil,
                    vacationsByMarriottAirport: false,
                    contactInformation: nil
                )
                TransportationInformationItem(
                    id: "LGB",
                    attribute: "TRP.17",
                    description: "Estimated taxi fare: 90.00 USD (one way);Get on I-405 S, 4 min for (1.2 mi), Follow I-405 S and US-101 S. Take the Interstate 110 S exit from CA-110/Harbor Fwy, 30 min for (19.5 miles), Continue on W 6th St. Drive to S Hope St, 3 min for (0.3 miles);On Time Transportation Network; fee: 75.00 USD (one way) ;on request; PHONE: 1 562-570-2600",
                    distance: "26.0 mi S",
                    name: "Long Beach Airport (LGB)",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Airport",
                    typeDescription: "Airport",
                    url: nil,
                    vacationsByMarriottAirport: false,
                    contactInformation: nil
                )
                TransportationInformationItem(
                    id: "ONT",
                    attribute: "TRP.17",
                    description: "Estimated taxi fare: 100.00 USD (one way);Get on I-10 W, 4 min for (1.7 miles), Continue on I-10 W to Los Angeles. Take the Interstate 110 S exit from CA-110/Harbor Fwy, 43 min for (39.9 miles), Continue on W 6th St. Drive to S Hope St, 3 min for (0.3 miles);On Time Transportation Network; fee: 115.00 USD (one way) ;on request; PHONE: 1 909-544-5300",
                    distance: "44.0 mi E",
                    name: "Ontario International Airport (ONT)",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Airport",
                    typeDescription: "Airport",
                    url: nil,
                    vacationsByMarriottAirport: false,
                    contactInformation: nil
                )
                TransportationInformationItem(
                    id: "SNA",
                    attribute: "TRP.17",
                    description: "Estimated taxi fare: 130.00 USD (one way);Get on I-405 N, 2 min (1.0 miles), Follow I-405 N and I-110 N/Harbor Fwy to W 6th St in Los Angeles. Take the 6th St/9th St exit from CA-110, 27 min for (23.3 miles), Continue on W 6th St. Drive to S Hope St, 3 min for (0.3 miles);On Time Transportation Network; fee: 90.00 USD (one way) ;on request; PHONE: 1 949-252-5200",
                    distance: "46.0 mi SE",
                    name: "John Wayne Airport-Orange County (SNA)",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Airport",
                    typeDescription: "Airport",
                    url: nil,
                    vacationsByMarriottAirport: false,
                    contactInformation: nil
                )
                
                // Train stations
                TransportationInformationItem(
                    id: "QUNDLjUxfFVuaW9uIFN0YXRpb24",
                    attribute: "ACC.51",
                    description: nil,
                    distance: "2.0 mi",
                    name: "Union Station",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Train Station",
                    typeDescription: "Train Station",
                    url: "http://www.unionstationla.com/visit",
                    vacationsByMarriottAirport: false,
                    contactInformation: CommonData.AdditionalInformation.Contact(
                        address: "800 N. Alamenda St.",
                        city: "Los Angeles",
                        stateProvince: "California",
                        countryCode: "",
                        country: "",
                        postalCode: "90012",
                        emails: [],
                        phones: ["+12136200115"]
                    )
                )
                TransportationInformationItem(
                    id: "QUNDLjUxfEFtdHJhayBUcmFpbiBTdGF0aW9u",
                    attribute: "ACC.51",
                    description: nil,
                    distance: "2.0 mi",
                    name: "Amtrak Train Station",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Train Station",
                    typeDescription: "Train Station",
                    url: "https://metrolinktrains.com/rider-info/general-info/stations/glendale",
                    vacationsByMarriottAirport: false,
                    contactInformation: nil
                )
                
                // Subway station
                TransportationInformationItem(
                    id: "QUNDLjQ5fDd0aCBTdHJlZXQgTWV0cm8gQ2VudGVyIFN0YXRpb24",
                    attribute: "ACC.49",
                    description: nil,
                    distance: "0.2 mi",
                    name: "7th Street Metro Center Station",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Subway Station",
                    typeDescription: "Subway Station",
                    url: "https://www.metro.net/",
                    vacationsByMarriottAirport: false,
                    contactInformation: CommonData.AdditionalInformation.Contact(
                        address: "660 S Figueroa St",
                        city: "Los Angeles",
                        stateProvince: "California",
                        countryCode: "",
                        country: "",
                        postalCode: "90017",
                        emails: [],
                        phones: ["+18003666883"]
                    )
                )
                
                // Bus stations
                TransportationInformationItem(
                    id: "QUNDLjh8TG9zIEFuZ2VsZXMgQnVzIFN0YXRpb24",
                    attribute: "ACC.8",
                    description: nil,
                    distance: "1.7 mi",
                    name: "Los Angeles Bus Station",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Bus Station",
                    typeDescription: "Bus Station",
                    url: "http://locations.greyhound.com/bus-stations/US/Los-Angeles/bus-station/bus-station-892001",
                    vacationsByMarriottAirport: false,
                    contactInformation: CommonData.AdditionalInformation.Contact(
                        address: "1716 E 7th St",
                        city: "Los Angeles",
                        stateProvince: "California",
                        countryCode: "",
                        country: "",
                        postalCode: "90021",
                        emails: [],
                        phones: ["+12136298401"]
                    )
                )
                
                // Local bus stops
                TransportationInformationItem(
                    id: "QUNDLjEwMnxGbG93ZXIgU3QgYW5kIDd0aCBTdA",
                    attribute: "ACC.102",
                    description: nil,
                    distance: "0.1 mi NW",
                    name: "Flower St and 7th St",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Local Bus Stops",
                    typeDescription: "Local Bus Stops",
                    url: "http://www.avta.com/",
                    vacationsByMarriottAirport: false,
                    contactInformation: CommonData.AdditionalInformation.Contact(
                        address: "Flower Street and 7th Street",
                        city: "Los Angeles",
                        stateProvince: "",
                        countryCode: "",
                        country: "",
                        postalCode: "90017",
                        emails: [],
                        phones: []
                    )
                )
                TransportationInformationItem(
                    id: "QUNDLjEwMnw3dGggU3QgYW5kIEZsb3dlcg",
                    attribute: "ACC.102",
                    description: nil,
                    distance: "0.1 mi NW",
                    name: "7th St and Flower",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Local Bus Stops",
                    typeDescription: "Local Bus Stops",
                    url: "https://www.ladottransit.com/",
                    vacationsByMarriottAirport: false,
                    contactInformation: CommonData.AdditionalInformation.Contact(
                        address: "7th Street and Flower Street",
                        city: "Los Angeles",
                        stateProvince: "",
                        countryCode: "",
                        country: "",
                        postalCode: "90017",
                        emails: [],
                        phones: []
                    )
                )
                TransportationInformationItem(
                    id: "QUNDLjEwMnw3dGggYW5kIEhvcGU",
                    attribute: "ACC.102",
                    description: nil,
                    distance: "0.1 mi NE",
                    name: "7th and Hope",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Local Bus Stops",
                    typeDescription: "Local Bus Stops",
                    url: "https://www.bigbluebus.com/",
                    vacationsByMarriottAirport: false,
                    contactInformation: CommonData.AdditionalInformation.Contact(
                        address: "7th and Hope Street",
                        city: "Los Angeles",
                        stateProvince: "",
                        countryCode: "",
                        country: "",
                        postalCode: "90017",
                        emails: [],
                        phones: []
                    )
                )
                
                // Car rental
                TransportationInformationItem(
                    id: "SEFDLjE1fEhlcnR6LCAxLTIxMy03NjUtODY1OQ",
                    attribute: "HAC.15",
                    description: nil,
                    distance: nil,
                    name: "Hertz, 1-213-765-8659",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Car Rental, Nearby",
                    typeDescription: "",
                    url: nil,
                    vacationsByMarriottAirport: false,
                    contactInformation: nil
                )
                TransportationInformationItem(
                    id: "SEFDLjE1fEF2aXMsIDEtODAwLTMzMS0xMjEy",
                    attribute: "HAC.15",
                    description: nil,
                    distance: nil,
                    name: "Avis, 1-800-331-1212",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Car Rental, Nearby",
                    typeDescription: "",
                    url: nil,
                    vacationsByMarriottAirport: false,
                    contactInformation: nil
                )
                TransportationInformationItem(
                    id: "SEFDLjE1fEJ1ZGdldCwgMS04MDAtNTI3LTcwMDA",
                    attribute: "HAC.15",
                    description: nil,
                    distance: nil,
                    name: "Budget, 1-800-527-7000",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Car Rental, Nearby",
                    typeDescription: "",
                    url: nil,
                    vacationsByMarriottAirport: false,
                    contactInformation: nil
                )
                
                // Parking
                TransportationInformationItem(
                    id: "SEFDLjY4fEdhcmFnZSBoZWlnaHQgbGltaXQgNiBmZWV0",
                    attribute: "HAC.68",
                    description: "Garage height limit 6 feet",
                    distance: nil,
                    name: "",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Parking",
                    typeDescription: "Parking",
                    url: nil,
                    vacationsByMarriottAirport: false,
                    contactInformation: nil
                )
                TransportationInformationItem(
                    id: "SEFDLjk3fFZhbGV0IHBhcmtpbmcsIGZlZTogNTQuMDAgVVNEIGRhaWx5",
                    attribute: "HAC.97",
                    description: nil,
                    distance: nil,
                    name: "Valet parking, fee: 54.00 USD daily",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Valet Parking",
                    typeDescription: "Valet Parking",
                    url: nil,
                    vacationsByMarriottAirport: false,
                    contactInformation: nil
                )
                TransportationInformationItem(
                    id: "SEFDLjYzfE9mZi1zaXRlIHBhcmtpbmcsIGZlZTogMTIuMDAgVVNEIGhvdXJseSwgNDkuMDAgVVNEIGRhaWx5",
                    attribute: "HAC.63",
                    description: nil,
                    distance: nil,
                    name: "Off-site parking, fee: 12.00 USD hourly, 49.00 USD daily",
                    isPrimaryAirportForProperty: false,
                    typeCode: "Off-site parking",
                    typeDescription: "Off-site parking",
                    url: nil,
                    vacationsByMarriottAirport: false,
                    contactInformation: nil
                )
            }
            .messages {
                MessageInformationItem(
                    categoryTypes: [(code: "alerts", description: "Property Alerts")],
                    image: nil,
                    alternateImageText: nil,
                    text: "Daily destination fee incl. activities etc. Fee will be added to redemption stays, cannot pay with points.",
                    title: nil,
                    url: nil
                )
                MessageInformationItem(
                    categoryTypes: [(code: "alerts", description: "Property Alerts")],
                    image: nil,
                    alternateImageText: nil,
                    text: "Upon early departure, an Early Departure Charge of one night's room and applicable tax applies.",
                    title: nil,
                    url: nil
                )
            }
            .build()
    }
    
    /// Get all available mock additional information
    public static var all: [CommonData.AdditionalInformation] {
        [sheratonGrandLA]
    }
    
    /// Get additional information by property ID
    public static func withPropertyId(_ id: String) -> CommonData.AdditionalInformation? {
        switch id {
        case "LAXGR": return sheratonGrandLA
        default: return nil
        }
    }
}
