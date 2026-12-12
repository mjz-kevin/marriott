//
//  MockAttribute.swift
//  CommonData
//
//  Created by Paul Kim on 6/9/25.
//

import Foundation

extension MockProperty {

    /// Namespace for attribute-related mock data
    public enum Attribute {}
}

extension MockProperty.Attribute {

    // MARK: - Sheraton Grand Los Angeles

    public static var sheratonGrandLA: [CommonData.Attribute] {
        [
            try! Builder()
                .attribute("PHY.55")
                .name("Pet Services")
                .category("services")
                .description("Service Animal Relief Area")
                .noFee()
                .build(),

            try! Builder()
                .attribute("PHY.150")
                .name(
                    "Vision/mobility accessible guestroom w/ communication assistance"
                )
                .category("accessibility")
                .description(
                    "Vision/mobility accessible guestroom w/ communication assistance"
                )
                .noFee()
                .build(),

            try! Builder()
                .attribute("PHY.149")
                .name("Vision accessible guestroom w/ communication assistance")
                .category("accessibility")
                .description(
                    "Vision accessible guestroom w/ communication assistance"
                )
                .noFee()
                .build(),

            try! Builder()
                .attribute("PHY.148")
                .name(
                    "Hearing accessible guestroom w/ communication assistance"
                )
                .category("accessibility")
                .description(
                    "Hearing accessible guestroom w/ communication assistance"
                )
                .noFee()
                .build(),

            try! Builder()
                .attribute("PHY.147")
                .name("Mobility accessible guestroom w/ roll-in shower")
                .category("accessibility")
                .description("Mobility accessible guestroom w/ roll-in shower")
                .noFee()
                .build(),

            try! Builder()
                .attribute("PHY.61")
                .name("Portable communication accessibility equipment")
                .category("accessibility")
                .description("Portable communication accessibility equipment")
                .noFee()
                .build(),

            try! Builder()
                .attribute("PHY.101")
                .name("Full-service, on-site spa services")
                .category("wellness")
                .description("Full-service, on-site spa services")
                .noFee()
                .build(),

            try! Builder()
                .attribute("HAC.94")
                .name("Unlimited local phone calls")
                .category("communication")
                .description("Unlimited local phone calls")
                .noFee()
                .build(),

            try! Builder()
                .attribute("HAC.40")
                .name("Executive level")
                .category("services")
                .description("Executive level")
                .noFee()
                .build(),

            try! Builder()
                .attribute("HAC.166")
                .name("Located on main floor")
                .category("location")
                .description("Located on main floor")
                .noFee()
                .build(),

            try! Builder()
                .attribute("HAC.167")
                .name("Located at ground level")
                .category("location")
                .description("Located at ground level")
                .noFee()
                .build(),

            try! Builder()
                .attribute("HAC.41")
                .name("Exterior corridors")
                .category("design")
                .description("Exterior corridors")
                .noFee()
                .build(),

            try! Builder()
                .attribute("HAC.88")
                .name("Small pets allowed")
                .category("pets")
                .description("Small pets allowed")
                .noFee()
                .build(),

            try! Builder()
                .attribute("HAC.11")
                .name("Ballroom, divisible")
                .category("events")
                .description("Ballroom, divisible")
                .noFee()
                .build(),

            try! Builder()
                .attribute("BUS.30")
                .name("Scanner")
                .category("business")
                .description("Scanner")
                .noFee()
                .build(),

            try! Builder()
                .attribute("BUS.35")
                .name("Shredder")
                .category("business")
                .description("Shredder")
                .noFee()
                .build(),

            try! Builder()
                .attribute("BUS.41")
                .name("Technology Support Staff")
                .category("technology")
                .description("Technology Support Staff")
                .noFee()
                .build(),

            try! Builder()
                .attribute("BUS.66")
                .name("Printer/photocopier rental")
                .category("business")
                .description("Printer/photocopier rental")
                .noFee()
                .build(),

            try! Builder()
                .attribute("BUS.67")
                .name("Projector rental")
                .category("technology")
                .description("Projector rental")
                .noFee()
                .build(),

            try! Builder()
                .attribute("BUS.16")
                .name("Mobile office rental")
                .category("business")
                .description("Mobile office rental")
                .noFee()
                .build(),

            try! Builder()
                .attribute("BUS.3")
                .name("Courier services")
                .category("business")
                .description("Courier services")
                .noFee()
                .build(),

            try! Builder()
                .attribute("BUS.12")
                .name("Freight/package receiving")
                .category("business")
                .description("Freight/package receiving")
                .noFee()
                .build(),

            try! Builder()
                .attribute("BUS.56")
                .name("Mobile phone rental")
                .category("technology")
                .description("Mobile phone rental")
                .noFee()
                .build(),

            try! Builder()
                .attribute("BUS.42")
                .name("Telephone conferencing")
                .category("communication")
                .description("Telephone conferencing")
                .noFee()
                .build(),

            try! Builder()
                .attribute("BUS.48")
                .name("Video conferencing")
                .category("communication")
                .description("Video conferencing")
                .noFee()
                .build(),

            try! Builder()
                .attribute("BUS.70")
                .name("Office supplies")
                .category("business")
                .description("Office supplies")
                .noFee()
                .build(),

            try! Builder()
                .attribute("BUS.31")
                .name("Secretary services")
                .category("business")
                .description("Secretary services")
                .noFee()
                .build(),

            try! Builder()
                .attribute("BUS.27")
                .name("Paging services")
                .category("communication")
                .description("Paging services")
                .noFee()
                .build(),

            try! Builder()
                .attribute("RST.12")
                .name("Cocktail lounge on-site")
                .category("dining")
                .description("Cocktail lounge on-site")
                .noFee()
                .build(),

            try! Builder()
                .attribute("RST.11")
                .name("Catering service on-site")
                .category("dining")
                .description("Catering service on-site")
                .noFee()
                .build(),

            try! Builder()
                .attribute("RST.18")
                .name("Restaurant(s) on-site")
                .category("dining")
                .description("Restaurant(s) on-site")
                .noFee()
                .build(),
        ]
    }

    // MARK: - Sheraton Grand Los Angeles

    public static var jwMarriottShanghai: [CommonData.Attribute] {
        [
            try! Builder().attribute("HAC.103")
                .description("Multilingual staff")
                .noFee()
                .type(code: "Amenity", description: "Amenity")
                .build(),

            try! Builder().attribute("CAT.2")
                .category("Catering")
                .description("Full Breakfast")
                .noFee()
                .name("Catering")
                .type(code: "catering", description: "catering")
                .build(),

            try! Builder().attribute("CAT.5")
                .category("Catering")
                .description("Afternoon Break")
                .noFee()
                .name("Catering")
                .type(code: "catering", description: "catering")
                .build(),

            try! Builder().attribute("CAT.6")
                .category("Catering")
                .description("Reception")
                .noFee()
                .name("Catering")
                .type(code: "catering", description: "catering")
                .build(),

            try! Builder().attribute("CAT.6")
                .category("Catering")
                .description("Reception")
                .noFee()
                .name("Catering")
                .type(code: "catering", description: "catering")
                .build(),

            try! Builder().attribute("CAT.1")
                .category("Catering")
                .description("Continental Breakfast")
                .noFee()
                .name("Catering")
                .type(code: "catering", description: "catering")
                .build(),

            try! Builder().attribute("CAT.3")
                .category("Catering")
                .description("Coffee Break")
                .noFee()
                .name("Catering")
                .type(code: "catering", description: "catering")
                .build(),

            try! Builder().attribute("CAT.7")
                .category("Catering")
                .description("Dinner")
                .noFee()
                .name("Catering")
                .type(code: "catering", description: "catering")
                .build(),

            try! Builder().attribute("CAT.4")
                .category("Catering")
                .description("Lunch")
                .noFee()
                .name("Catering")
                .type(code: "catering", description: "catering")
                .build(),

            try! Builder().attribute("HAC.166")
                .category("Guest Facilities")
                .description("Barber")
                .noFee()
                .name("Guest Facilities")
                .type(code: "Amenity", description: "Amenity")
                .build(),

            try! Builder().attribute("HAC.111")
                .description("Pharmacy")
                .noFee()
                .type(code: "Amenity", description: "Amenity")
                .build(),

            try! Builder().attribute("HAC.7")
                .category("Guest Services")
                .description("Cash machine/ATM")
                .noFee()
                .name("Guest Services")
                .type(code: "Amenity", description: "Amenity")
                .build(),

            try! Builder().attribute("HAC.348")
                .category("Guest Facilities")
                .description("Health & Beauty Services")
                .noFee()
                .name("Guest Facilities")
                .type(code: "Amenity", description: "Amenity")
                .build(),

            try! Builder().attribute("HAC.157")
                .category("Guest Services")
                .description("Buffet breakfast fee from")
                .fee(
                    amount: 228,
                    currencyCode: "CNY",
                    value: "229",
                    valueDecimalPoint: 0,
                    description: "Buffet breakfast fee from"
                )
                .name("Guest Services")
                .type(code: "Amenity", description: "Amenity")
                .build(),

            try! Builder().attribute("HAC.159")
                .category("Guest Services")
                .description("Continental breakfast fee from")
                .fee(
                    amount: 128,
                    currencyCode: "CNY",
                    value: "128",
                    valueDecimalPoint: 0,
                    description: "Continental breakfast fee from"
                )
                .name("Guest Services")
                .type(code: "Amenity", description: "Amenity")
                .build(),

            try! Builder().attribute("RMA.102")
                .category("General Room Amenities")
                .description("Pull-out sofa bed")
                .noFee()
                .name("General Room Amenities")
                .type(code: "Amenity", description: "Amenity")
                .build(),

            try! Builder().attribute("HAC.47")
                .category("제한 사항")
                .description("This hotel has a smoke-free policy")
                .noFee()
                .name("제한 사항")
                .type(code: "Amenity", description: "Amenity")
                .build(),

            try! Builder().attribute("ADA.116")
                .category("Accessibility")
                .description("Accessible Self-parking")
                .noFee()
                .group(id: "AHF", name: "Accessibility")
                .name("Accessibility")
                .type(code: "facility", description: "facility")
                .build(),

            try! Builder().attribute("HAC.258B")
                .description("No Mobility accessible rooms")
                .noFee()
                .type(code: "Amenity", description: "Amenity")
                .build(),

            try! Builder().attribute("Highlights")
                .category("Business/Group Highlight")
                .description(
                    "Host your next professional meetings in our 17 function rooms on the same floor."
                )
                .noFee()
                .name("Business/Group Highlight")
                .type(code: "highlights", description: "highlights")
                .build(),

            try! Builder().attribute("Highlights")
                .category("Business/Group Highlight")
                .description(
                    "Brighten your conferences with business-friendly amenities in the divisible 600 sq.m. Grand Ballroom"
                )
                .noFee()
                .name("Business/Group Highlight")
                .type(code: "highlights", description: "highlights")
                .build(),

            try! Builder().attribute("Highlights")
                .category("Business/Group Highlight")
                .description(
                    "Energize your business gathering with customized menus from coffee breaks to multi-course meals."
                )
                .noFee()
                .name("Business/Group Highlight")
                .type(code: "highlights", description: "highlights")
                .build(),

            try! Builder().attribute("Highlights")
                .category("Business/Group Highlight")
                .description(
                    "Our JW event concierges are on hand to help you organize your conference from start to finish."
                )
                .noFee()
                .name("Business/Group Highlight")
                .type(code: "highlights", description: "highlights")
                .build(),

            try! Builder().attribute("Highlights")
                .category("Guest Room Highlights")
                .description(
                    "Settle in for a restful stay in our luxury hotel rooms and suites superbly located in downtown Puxi"
                )
                .noFee()
                .name("Guest Room Highlights")
                .type(code: "highlights", description: "highlights")
                .build(),

            try! Builder().attribute("Highlights")
                .category("Guest Room Highlights")
                .description(
                    "Upgrade to our luxurious suite with enhanced amenities and Executive Lounge access."
                )
                .noFee()
                .name("Guest Room Highlights")
                .type(code: "highlights", description: "highlights")
                .build(),

            try! Builder().attribute("Highlights")
                .category("Guest Room Highlights")
                .description(
                    "Experience stunning city view of Shanghai's downtown in our spacious room."
                )
                .noFee()
                .name("Guest Room Highlights")
                .type(code: "highlights", description: "highlights")
                .build(),

            try! Builder().attribute("Highlights")
                .category("Local Area Highlight")
                .description(
                    "Nanjing Road Pedestrian Walkway - Historic and famed commercial streets in Shanghai."
                )
                .noFee()
                .name("Local Area Highlight")
                .type(code: "highlights", description: "highlights")
                .build(),

            try! Builder().attribute("Highlights")
                .category("Local Area Highlight")
                .description(
                    "Xintiandi is a fashionable pedestrian block composed of Shikumen and modern architecture style."
                )
                .noFee()
                .name("Local Area Highlight")
                .type(code: "highlights", description: "highlights")
                .build(),

            try! Builder().attribute("Highlights")
                .category("Local Area Highlight")
                .description(
                    "Discover local Shanghai - Enjoy a sightseeing bus tour from our hotel in downtown."
                )
                .noFee()
                .name("Local Area Highlight")
                .type(code: "highlights", description: "highlights")
                .build(),

            try! Builder().attribute("Highlights")
                .category("Local Area Highlight")
                .description(
                    "The Oriental Pearl Radio & TV Tower - Symbolic venues and tourism resource in Shanghai."
                )
                .noFee()
                .name("Local Area Highlight")
                .type(code: "highlights", description: "highlights")
                .build(),

            try! Builder().attribute("Highlights")
                .category("Local Area Highlight")
                .description(
                    "Yu Garden - The only Ming-dynasty garden preserved in the old urban area of Shanghai."
                )
                .noFee()
                .name("Local Area Highlight")
                .type(code: "highlights", description: "highlights")
                .build(),

            try! Builder().attribute("HAC.26")
                .category("Guest Services")
                .description("Foreign exchange")
                .name("Guest Services")
                .noFee()
                .type(code: "Amenity", description: "Amenity")
                .build(),
            
            try! Builder().attribute("SEC.36")
                .category("Accessibility")
                .description("Elevators")
                .noFee()
                .group(id: "AHF", name: nil)
                .name("Accessibility")
                .type(code: "SEC", description: nil)
                .build(),
        ]
    }

    // MARK: - Helpers

    /// Returns attributes for a given property ID
    public static func attributes(for propertyId: String) -> [CommonData
        .Attribute]
    {
        switch propertyId {
        case "LAXGR":
            return sheratonGrandLA
        default:
            return []
        }
    }
}
