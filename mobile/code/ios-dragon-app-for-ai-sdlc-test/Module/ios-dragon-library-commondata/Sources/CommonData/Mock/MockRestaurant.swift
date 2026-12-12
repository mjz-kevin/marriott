//
//  MockRestaurant.swift
//  CommonData
//
//  Created by Paul Kim on 6/9/25.
//

import Foundation

extension MockProperty {
    
    /// Namespace for restaurant-related mock data
    public enum Restaurant { }
}

extension MockProperty.Restaurant {
    
    // MARK: - Sheraton Grand Los Angeles
        
    public static var sheratonGrandLA: [PropertyRestaurant] {
        [
            try! Builder()
                .restaurant(id: "laxgr.5968501", name: "District", productId: "5968501")
                .description("Sample unique farm-to-table cuisine at District, our American restaurant and hotel bar in the heart of downtown LA. Indulge in custom and classic cocktails from an award-winning program famous for out-of-the-box creations.")
                .sittingServed("Open for breakfast, lunch and dinner")
                .serves(breakfast: true, lunch: true, dinner: true)
                .attire("Casual")
                .cuisine("American")
                .onProperty(true)
                .featured(false)
                .reservationRequired(false)
                .url("https://www.districtdtla.com/")
                .reservationUrl("http://www.opentable.com/restaurant/profile/171292/reserve?restref=171292")
                .operatingHours {
                    (DayOfWeek.sunday, hours(("07:00", "10:30"), ("11:30", "23:59")))
                    (DayOfWeek.monday, hours(("06:30", "10:30"), ("11:30", "23:59")))
                    (DayOfWeek.tuesday, hours(("06:30", "10:30"), ("11:30", "23:59")))
                    (DayOfWeek.wednesday, hours(("06:30", "10:30"), ("11:30", "23:59")))
                    (DayOfWeek.thursday, hours(("06:30", "10:30"), ("11:30", "23:59")))
                    (DayOfWeek.friday, hours(("06:30", "10:30"), ("11:30", "23:59")))
                    (DayOfWeek.saturday, hours(("07:00", "10:30"), ("11:30", "23:59")))
                }
                .contact(
                    address: "711 South Hope Street ",
                    city: "Los Angeles",
                    stateProvince: "CA",
                    country: "",
                    countryCode: "",
                    postalCode: "90017",
                    phones: ["+1 213 6123185"],
                    emails: ["events@districtdtla.com"]
                )
                .images {
                    PropertyRestaurant.RestaurantImage(title: "title", alternateDescription: "altDesc", caption: "caption", marketingCaption: "mrktCaption", isPrimary: true, url: "https://cache.marriott.com/is/image/marriotts7prod/ak-nycak-blue-bar-21304-81612:Classic-Hor")
                    PropertyRestaurant.RestaurantImage(title: "title", alternateDescription: "altDesc", caption: "caption", marketingCaption: "mrktCaption", isPrimary: false, url: "https://cache.marriott.com/is/image/marriotts7prod/ak-nycak-lobby-seating-area-17926:Classic-Hor")
                    PropertyRestaurant.RestaurantImage(title: "title", alternateDescription: "altDesc", caption: "caption", marketingCaption: "mrktCaption", isPrimary: false, url: "https://cache.marriott.com/is/image/marriotts7prod/ak-nycak-round-table-seating---16178:Classic-Hor")
                }
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6408958", name: "Hope Street Market", productId: "6408958")
                .description("Our grab-and-go market is located on the Lobby level and available 24 hours a day, seven days a week. Fuel up for downtown Los Angeles with one of our many breakfast items and return in the evening for desserts and alcoholic or non-alcoholic beverages.")
                .serves(breakfast: false, lunch: false, dinner: false)
                .attire("Casual")
                .cuisine("Other")
                .onProperty(true)
                .featured(false)
                .reservationRequired(false)
                .operatingHours {
                    (DayOfWeek.sunday, hours(("00:00", "23:59")))
                    (DayOfWeek.monday, hours(("00:00", "23:59")))
                    (DayOfWeek.tuesday, hours(("00:00", "23:59")))
                    (DayOfWeek.wednesday, hours(("00:00", "23:59")))
                    (DayOfWeek.thursday, hours(("00:00", "23:59")))
                    (DayOfWeek.friday, hours(("00:00", "23:59")))
                    (DayOfWeek.saturday, hours(("00:00", "23:59")))
                }
                .contact(
                    address: "711 South Hope Street ",
                    city: "Los Angeles",
                    stateProvince: "CA",
                    country: "",
                    countryCode: "",
                    postalCode: "90017",
                    phones: ["+1 213 4883500"],
                    emails: []
                )
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6531112", name: "El Patron Cantina", productId: "6531112")
                .description("Bringing authentic flavors from the south to DTLA where you can enjoy amazing mexican food and margaritas.")
                .sittingServed("Open for lunch and dinner")
                .serves(breakfast: false, lunch: true, dinner: true)
                .attire("Smart Casual")
                .cuisine("Mexican")
                .onProperty(false)
                .featured(false)
                .reservationRequired(false)
                .distance(482.8)
                .url("http://www.elpatrondtla.com")
                .operatingHours {
                    // No hours data available - but need to provide empty days
                    (DayOfWeek.sunday, hours())
                    (DayOfWeek.monday, hours())
                    (DayOfWeek.tuesday, hours())
                    (DayOfWeek.wednesday, hours())
                    (DayOfWeek.thursday, hours())
                    (DayOfWeek.friday, hours())
                    (DayOfWeek.saturday, hours())
                }
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6531114", name: "Wokcano Asian Restaurant & Bar", productId: "6531114")
                .description("Outpost of a local chain serving sushi rolls and other Asian-fusion favorites in a lively atmosphere with curbside pickup and delivery available.")
                .sittingServed("Open for lunch and dinner")
                .serves(breakfast: false, lunch: true, dinner: true)
                .attire("Smart Casual")
                .cuisine("Asian")
                .onProperty(false)
                .featured(false)
                .reservationRequired(false)
                .distance(160.93)
                .url("http://wokcanorestaurant.com")
                .operatingHours {
                    // No hours data available - but need to provide empty days
                    (DayOfWeek.sunday, hours())
                    (DayOfWeek.monday, hours())
                    (DayOfWeek.tuesday, hours())
                    (DayOfWeek.wednesday, hours())
                    (DayOfWeek.thursday, hours())
                    (DayOfWeek.friday, hours())
                    (DayOfWeek.saturday, hours())
                }
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6531119", name: "Bottega Louie", productId: "6531119")
                .description("This French restaurant serves pizzas, pastas and small plates in a bright, bustling space, plus weekend brunch and macaroons to-go.")
                .serves(breakfast: false, lunch: false, dinner: false)
                .attire("Smart Casual")
                .cuisine("French")
                .onProperty(false)
                .featured(false)
                .reservationRequired(false)
                .distance(321.87)
                .url("https://www.bottegalouie.com")
                .operatingHours {
                    // No hours data available - but need to provide empty days
                    (DayOfWeek.sunday, hours())
                    (DayOfWeek.monday, hours())
                    (DayOfWeek.tuesday, hours())
                    (DayOfWeek.wednesday, hours())
                    (DayOfWeek.thursday, hours())
                    (DayOfWeek.friday, hours())
                    (DayOfWeek.saturday, hours())
                }
                .contact(
                    address: "700 S. Grand Avenue ",
                    city: "Los Angeles",
                    stateProvince: "CA",
                    country: "",
                    countryCode: "",
                    postalCode: "90017",
                    phones: ["+1 213 8021470"],
                    emails: []
                )
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6531126", name: "Marie's Deli and Cafe", productId: "6531126")
                .description("Pared-down, counter-serve spot selling breakfast and lunch sandwiches, plus salads and espresso drinks.")
                .sittingServed("Open for breakfast and lunch")
                .serves(breakfast: true, lunch: true, dinner: false)
                .attire("Casual")
                .cuisine("Deli")
                .onProperty(false)
                .featured(false)
                .reservationRequired(false)
                .distance(160.93)
                .url("http://www.mariescoffeedeli.com/")
                .operatingHours {
                    (DayOfWeek.monday, hours(("07:00", "15:00")))
                    (DayOfWeek.tuesday, hours(("07:00", "15:00")))
                    (DayOfWeek.wednesday, hours(("07:00", "15:00")))
                    (DayOfWeek.thursday, hours(("07:00", "15:00")))
                    (DayOfWeek.friday, hours(("07:00", "15:00")))
                }
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6697974", name: "Starbuck's at The Bloc", productId: "6697974")
                .description("Starbucks is committed to ethnically sourcing and roasting the highest quality Arabica coffee in the world.")
                .sittingServed("Open for breakfast, lunch and dinner")
                .serves(breakfast: true, lunch: true, dinner: true)
                .attire("Casual")
                .cuisine("Coffee House")
                .onProperty(false)
                .featured(false)
                .reservationRequired(false)
                .distance(160.93)
                .url("https://www.starbucks.com/")
                .operatingHours {
                    // No hours data available - but need to provide empty days
                    (DayOfWeek.sunday, hours())
                    (DayOfWeek.monday, hours())
                    (DayOfWeek.tuesday, hours())
                    (DayOfWeek.wednesday, hours())
                    (DayOfWeek.thursday, hours())
                    (DayOfWeek.friday, hours())
                    (DayOfWeek.saturday, hours())
                }
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6697975", name: "Joey DTLA", productId: "6697975")
                .description("Wrapping the corner of 7th and S Flower St with the largest street level patio in downtown Los Angeles, this space features a theatre kitchen and stunning wine wall.")
                .sittingServed("Open for lunch and dinner")
                .serves(breakfast: false, lunch: true, dinner: true)
                .attire("Smart Casual")
                .cuisine("Multiple cuisines")
                .onProperty(false)
                .featured(false)
                .reservationRequired(false)
                .distance(160.93)
                .url("https://joeyrestaurants.com/location/joey-dtla")
                .operatingHours {
                    (DayOfWeek.sunday, hours(("11:30", "23:00")))
                    (DayOfWeek.monday, hours(("11:30", "23:00")))
                    (DayOfWeek.tuesday, hours(("11:30", "23:00")))
                    (DayOfWeek.wednesday, hours(("11:30", "23:00")))
                    (DayOfWeek.thursday, hours(("11:30", "23:00")))
                    (DayOfWeek.friday, hours(("11:30", "23:00")))
                    (DayOfWeek.saturday, hours(("11:30", "23:00")))
                }
                .contact(
                    address: "700 W. 7th Street unit S430",
                    city: "Los Angeles",
                    stateProvince: "CA",
                    country: "",
                    countryCode: "",
                    postalCode: "90017",
                    phones: ["+1 213 3725335"],
                    emails: []
                )
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6697980", name: "HATCH Yakitori + Bar", productId: "6697980")
                .description("HATCH is a Japanese grill that celebrates yakitori - grilled skewers over binchotan charcoal, a fresh raw bar and creative plates.")
                .sittingServed("Open for lunch and dinner")
                .serves(breakfast: false, lunch: true, dinner: true)
                .attire("Casual")
                .cuisine("Japanese")
                .onProperty(false)
                .featured(false)
                .reservationRequired(false)
                .distance(160.93)
                .url("https://www.hatchyakitori.com/")
                .operatingHours {
                    (DayOfWeek.monday, hours(("11:30", "23:30")))
                    (DayOfWeek.tuesday, hours(("11:30", "23:30")))
                    (DayOfWeek.wednesday, hours(("11:30", "23:30")))
                    (DayOfWeek.thursday, hours(("11:30", "23:30")))
                    (DayOfWeek.friday, hours(("11:30", "23:30")))
                    (DayOfWeek.saturday, hours(("11:30", "23:30")))
                }
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6697982", name: "IHOP", productId: "6697982")
                .description("Whether you're hungry for one of our popular breakfast items, looking for lunch, dinner or late-night dining, IHOP proudly offers take out and delivery options.")
                .sittingServed("Open for breakfast, lunch and dinner")
                .serves(breakfast: true, lunch: true, dinner: true)
                .attire("Casual")
                .cuisine("American")
                .onProperty(false)
                .featured(false)
                .reservationRequired(false)
                .distance(321.87)
                .url("https://restaurants.ihop.com/en-us/ca/los-angeles/breakfast-800-s-flower-st-797")
                .operatingHours {
                    // No hours data available - but need to provide empty days
                    (DayOfWeek.sunday, hours())
                    (DayOfWeek.monday, hours())
                    (DayOfWeek.tuesday, hours())
                    (DayOfWeek.wednesday, hours())
                    (DayOfWeek.thursday, hours())
                    (DayOfWeek.friday, hours())
                    (DayOfWeek.saturday, hours())
                }
                .contact(
                    address: "800 S. Flower St ",
                    city: "Los Angeles",
                    stateProvince: "CA",
                    country: "",
                    countryCode: "",
                    postalCode: "90017",
                    phones: ["+1 213 6291759"],
                    emails: []
                )
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6697983", name: "California Pizza Kitchen", productId: "6697983")
                .description("Chain eatery serving up inventive pizzas, pastas and salads in a modern setting. Patio dining, take-out and delivery options available.")
                .sittingServed("Open for lunch and dinner")
                .serves(breakfast: false, lunch: true, dinner: true)
                .attire("Casual")
                .cuisine("Pizza")
                .onProperty(false)
                .featured(false)
                .reservationRequired(false)
                .distance(321.87)
                .url("https://www.cpk.com/")
                .operatingHours {
                    (DayOfWeek.monday, hours(("11:00", "22:00")))
                    (DayOfWeek.tuesday, hours(("11:00", "22:00")))
                    (DayOfWeek.wednesday, hours(("11:00", "22:00")))
                    (DayOfWeek.thursday, hours(("11:00", "22:00")))
                    (DayOfWeek.friday, hours(("11:00", "22:00")))
                    (DayOfWeek.saturday, hours(("11:00", "22:00")))
                }
                .contact(
                    address: "735 S. Figueroa St. ",
                    city: "Los Angeles",
                    stateProvince: "CA",
                    country: "",
                    countryCode: "",
                    postalCode: "90017",
                    phones: ["+1 213 2288500"],
                    emails: []
                )
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6697984", name: "Baar Baar LA", productId: "6697984")
                .description("Contemporary Indian restaurant with a spirit of a vibrant cocktail bar.")
                .sittingServed("Open for lunch and dinner")
                .serves(breakfast: false, lunch: true, dinner: true)
                .attire("Casual")
                .cuisine("Indian")
                .onProperty(false)
                .featured(false)
                .reservationRequired(false)
                .distance(482.8)
                .url("https://www.baarbaarla.com/")
                .operatingHours {
                    (DayOfWeek.sunday, hours(("11:30", "14:30"), ("17:00", "23:00")))
                    (DayOfWeek.monday, hours(("17:00", "23:00")))
                    (DayOfWeek.tuesday, hours(("17:00", "23:00")))
                    (DayOfWeek.wednesday, hours(("17:00", "23:00")))
                    (DayOfWeek.thursday, hours(("17:00", "23:00")))
                    (DayOfWeek.friday, hours(("17:00", "23:00")))
                    (DayOfWeek.saturday, hours(("17:00", "23:00")))
                }
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6751274", name: "Café Balzac", productId: "6751274")
                .description("Cafe Balzac offers fresh gourmet coffee and espresso drinks, sweet and savory crepes and curated pastries. A little slice of France in the heart of DTLA.")
                .sittingServed("Open for breakfast and lunch")
                .serves(breakfast: true, lunch: true, dinner: false)
                .attire("Casual")
                .cuisine("French")
                .onProperty(false)
                .featured(false)
                .reservationRequired(false)
                .distance(160.93)
                .url("https://www.theblocla.com/retailers/cafe-balzac/")
                .operatingHours {
                    (DayOfWeek.sunday, hours(("11:00", "16:30")))
                    (DayOfWeek.monday, hours(("10:00", "17:00")))
                    (DayOfWeek.tuesday, hours(("10:00", "17:00")))
                    (DayOfWeek.wednesday, hours(("10:00", "17:00")))
                    (DayOfWeek.thursday, hours(("10:00", "17:00")))
                    (DayOfWeek.friday, hours(("10:00", "17:00")))
                    (DayOfWeek.saturday, hours(("10:00", "17:00")))
                }
                .contact(
                    address: "711 South Hope Street ",
                    city: "Los Angeles",
                    stateProvince: "CA",
                    country: "",
                    countryCode: "",
                    postalCode: "90017",
                    phones: [],
                    emails: []
                )
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6806477", name: "SUGARFISH by sushi nozawa", productId: "6806477")
                .description("Celebrated local sushi chain serving traditional rolls & sake in a chic, intimate space.")
                .sittingServed("Open for lunch and dinner")
                .serves(breakfast: false, lunch: true, dinner: true)
                .cuisine("Japanese")
                .onProperty(false)
                .featured(false)
                .reservationRequired(false)
                .distance(160.93)
                .url("https://sugarfishsushi.com/locations/dtla/")
                .reservationUrl("https://sugarfishsushi.com/locations/dtla/")
                .operatingHours {
                    (DayOfWeek.sunday, hours(("12:00", "21:00")))
                    (DayOfWeek.monday, hours(("11:30", "22:00")))
                    (DayOfWeek.tuesday, hours(("11:30", "22:00")))
                    (DayOfWeek.wednesday, hours(("11:30", "22:00")))
                    (DayOfWeek.thursday, hours(("11:30", "22:00")))
                    (DayOfWeek.friday, hours(("11:30", "22:00")))
                }
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6808964", name: "Qwench Juice Bar", productId: "6808964")
                .serves(breakfast: false, lunch: false, dinner: false)
                .cuisine("Other")
                .onProperty(false)
                .featured(false)
                .reservationRequired(false)
                .distance(160.93)
                .url("https://www.qwenchjuice.com/")
                .operatingHours {
                    // No hours data available - but need to provide empty days
                    (DayOfWeek.sunday, hours())
                    (DayOfWeek.monday, hours())
                    (DayOfWeek.tuesday, hours())
                    (DayOfWeek.wednesday, hours())
                    (DayOfWeek.thursday, hours())
                    (DayOfWeek.friday, hours())
                    (DayOfWeek.saturday, hours())
                }
                .build(),
            
            try! Builder()
                .restaurant(id: "laxgr.6869922", name: "Hope Street Bar", productId: "6869922")
                .description("Relax in our elegant hotel bar located off the lobby serving classic and modern cocktails. Specialties at Hope Street Bar include favorites such as Negronis, Manhattans and seasonal Highballs.")
                .sittingServed("Open for dinner")
                .serves(breakfast: false, lunch: false, dinner: true)
                .attire("Casual")
                .cuisine("American")
                .onProperty(true)
                .featured(false)
                .reservationRequired(false)
                .operatingHours {
                    (DayOfWeek.sunday, hours(("17:00", "22:00")))
                    (DayOfWeek.monday, hours(("17:00", "22:00")))
                    (DayOfWeek.tuesday, hours(("17:00", "22:00")))
                    (DayOfWeek.wednesday, hours(("17:00", "22:00")))
                    (DayOfWeek.thursday, hours(("17:00", "22:00")))
                    (DayOfWeek.friday, hours(("17:00", "22:00")))
                    (DayOfWeek.saturday, hours(("17:00", "22:00")))
                }
                .contact(
                    address: "711 South Hope Street ",
                    city: "Los Angeles",
                    stateProvince: "CA",
                    country: "",
                    countryCode: "",
                    postalCode: "90017",
                    phones: [],
                    emails: []
                )
                .build()
        ]
    }
    
    // MARK: - Helpers
    
    /// Returns restaurants for a given property ID
    public static func restaurants(for propertyId: String) -> [PropertyRestaurant] {
        switch propertyId {
        case "LAXGR":
            return sheratonGrandLA
        default:
            return []
        }
    }
}
