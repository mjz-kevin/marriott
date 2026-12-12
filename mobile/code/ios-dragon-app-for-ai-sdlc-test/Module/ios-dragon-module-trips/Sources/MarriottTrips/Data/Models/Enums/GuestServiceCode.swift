//
//  ServiceCode.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/3/25.
//

import CommonUI

// MARK: - Service Category Identifiers (1.XXX codes)

enum GuestServiceCategoryCode: String, Equatable, CaseIterable, Identifiable, Sendable, Codable {
    var id: Self { self }
    
    case towels = "1.TOW"
    case beddingAndPillows = "1.BAP"
    case bathAmenities = "1.BAA"
    case extraHousekeeping = "1.HOU"
    case valet = "1.VAL"
    case luggageAssistance = "1.LUA"
    case wakeUpCall = "1.WUC"
    case chat = "1.ANE"
    case chatSalesforce = "1.AES"
    case optOutHousekeeping = "1.PFP"  // PassForPoints/OptOutEarnPoints/MakeAGreenChoice
    case roomAmenities = "1.ROA"
    case laundryDryCleaning = "1.LDC"
    case shoeShine = "1.SHS"
    case cribDelivery = "1.CRB"
    case inStaySurvey = "1.INS"
    case mobileDining = "1.MOD"
    case roomService = "1.FBS"
}

// MARK: - Service Identifiers (2.XXX codes and standalone 1.XXX services)

enum GuestServiceCode: String, Equatable, CaseIterable, Identifiable, Sendable, Codable {
    var id: Self { self }
    
    // Standalone services that use 1.XXX codes (both category and service)
    case valet = "1.VAL"
    case luggageAssistance = "1.LUA"
    case chat = "1.ANE"
    case chatSalesforce = "1.AES"
    case inStaySurvey = "1.INS"
    case extraHousekeeping = "1.HOU"
    case mobileDining = "1.MOD" // TODO: - verify if also a service
    case roomService = "1.FBS" // TODO: - verify if also a service
    
    case balaKit = "2.BAK"
    case bathMat = "2.BAM"
    case bathRobe = "2.BTA"
    case bathTowel = "2.BAT"
    case blanket = "2.BLA"
    case bodyLotion = "2.BOL"
    case bodyWash = "2.BOW"
    case bodySalt = "2.BSA"
    case comb = "2.COM"
    case conditioner = "2.CON"
    case cribDelivery = "2.CRD"
    case cottonRounds = "2.CRO"
    case cottonSwabs = "2.CSW"
    case dentalKit = "2.DEK"
    case emeryBoard = "2.EBO"
    case facialCleanser = "2.FCL"
    case featherPillow = "2.FEP"
    case foamPillow = "2.FOP"
    case handTowel = "2.HAT"
    case hangers = "2.HAA"
    case hairbrush = "2.HBR"
    case hairGel = "2.HGE"
    case hypericeKit = "2.HYK"
    case laundryDryCleaning = "2.LAP"
    case loofah = "2.LFH"
    case makeupRemoverWipe = "2.MRW"
    case minibarRefill = "2.MIR"
    case mouthwash = "2.MWA"
    case nailPolishRemover = "2.NPR"
    case optOutHousekeepingPlantATree = "2.PLT"
    case optOutHousekeeping250Points = "2.PPT"
    case optOutHousekeeping500Points = "2.PPF"
    case powerAdapter = "2.POA"
    case robe = "2.ROB"
    case razor = "2.RAZ"
    case shampoo = "2.SHA"
    case shaveCream = "2.SCR"
    case showerCap = "2.SHC"
    case shavingKit = "2.SHK"
    case sheetSet = "2.SHS"
    case shoePolisher = "2.SPO"
    case sewingKit = "2.SKI"
    case slippers = "2.SLA"
    case soap = "2.SOA"
    case shoeShine = "2.SSS"
    case stainRemover = "2.SRE"
    case teaCoffeeReplenishment = "2.TCA"
    case toothbrush = "2.TBR"
    case toothpaste = "2.TPA"
    case vanityKit = "2.VAN"
    case washCloth = "2.WAC"
    case wakeUpCall = "2.WAU"
    case positiveFeedback = "2.POS"
    case negativeFeedback = "2.NEG"
}

extension GuestServiceCategoryCode {

    /// Initialize from HotelOpsStayServiceCategoryType GraphQL enum
    init(from hotelOpsType: TripsUXLGraph.HotelOpsStayServiceCategoryType) throws {
        // Map GraphQL enum to domain category code
        // Only map the category-level types (1.XXX codes)
        switch hotelOpsType {
        case .towels:
            self = .towels
        case .beddingAndPillows:
            self = .beddingAndPillows
        case .bathAmenities:
            self = .bathAmenities
        case .extraHousekeeping:
            self = .extraHousekeeping
        case .valet:
            self = .valet
        case .luggageAssistance:
            self = .luggageAssistance
        case .wakeUpCall:
            self = .wakeUpCall
        case .chatWithUs:
            self = .chat  // Maps to 1.ANE
        case .greenChoice:
            self = .optOutHousekeeping
        case .roomAmenities:
            self = .roomAmenities
        case .laundryDryCleaning:
            self = .laundryDryCleaning
        case .shoeShine:
            self = .shoeShine
        case .cribDelivery:
            self = .cribDelivery
        case .inStaySurvey:
            self = .inStaySurvey
        case .mobileDining:
            self = .mobileDining
        case .roomService:
            self = .roomService
        default:
            // For service-level items (2.XXX codes), map to their parent category
            // These will be handled by the service code mapping
            throw ParseError.invalidEnumValue("\(hotelOpsType)", type: String(describing: Self.Type.self))
        }
    }

    init(from code: String) throws {
        guard let serviceCategoryCode = Self.allCases.first(where: { $0.rawValue == code }) else {
            throw ParseError.invalidEnumValue(code, type: String(describing: Self.Type.self))
        }
        self = serviceCategoryCode
    }

    
    func toHotelOpsStayServiceCategoryType() -> TripsUXLGraph.HotelOpsStayServiceCategoryType {
        switch self {
        case .towels: return .towels
        case .beddingAndPillows: return .beddingAndPillows
        case .bathAmenities: return .bathAmenities
        case .extraHousekeeping: return .extraHousekeeping
        case .valet: return .valet
        case .luggageAssistance: return .luggageAssistance
        case .wakeUpCall: return .wakeUpCall
        case .chat: return .chatWithUs
        case .chatSalesforce: return .chatWithUs
        case .optOutHousekeeping: return .greenChoice
        case .roomAmenities: return .roomAmenities
        case .laundryDryCleaning: return .laundryDryCleaning
        case .shoeShine: return .shoeShine
        case .cribDelivery: return .cribDelivery
        case .inStaySurvey: return .inStaySurvey
        case .mobileDining: return .mobileDining
        case .roomService: return .roomService
        }
    }
}


extension GuestServiceCode {
    /// Convert to Apollo GraphQL enum
    func toHotelOpsStayServiceCategoryType() -> TripsUXLGraph.HotelOpsStayServiceCategoryType {
        switch self {
        // Standalone services (1.XXX codes)
        case .valet: return .valet
        case .luggageAssistance: return .luggageAssistance
        case .chat: return .chatWithUs
        case .chatSalesforce: return .chatWithUs
        case .inStaySurvey: return .inStaySurvey
        case .extraHousekeeping: return .extraHousekeeping
        case .mobileDining: return .mobileDining
        case .roomService: return .roomService
            
        // Specific service options (2.XXX codes)
        case .bathMat: return .bathMat
        case .bathRobe: return .bathrobe
        case .bathTowel: return .bathTowel
        case .blanket: return .blanket
        case .bodyLotion: return .bodyLotion
        case .bodyWash: return .bodyWash
        case .bodySalt: return .bathSalt
        case .comb: return .comb
        case .conditioner: return .conditioner
        case .cribDelivery: return .cribDelivery
        case .cottonRounds: return .cottonRounds
        case .cottonSwabs: return .cottonSwabs
        case .dentalKit: return .dentalKit
        case .emeryBoard: return .emeryBoard
        case .facialCleanser: return .facialCleanser
        case .featherPillow: return .featherPillow
        case .foamPillow: return .foamPillow
        case .handTowel: return .handTowel
        case .hangers: return .extraHangers
        case .hairbrush: return .hairbrush
        case .hairGel: return .hairGel
        case .laundryDryCleaning: return .laundryDryCleaning
        case .loofah: return .loofah
        case .makeupRemoverWipe: return .makeupRemoverWipe
        case .minibarRefill: return .minibarRefill
        case .mouthwash: return .mouthwash
        case .nailPolishRemover: return .nailPolishRemover
        case .optOutHousekeepingPlantATree: return .plantATree
        case .optOutHousekeeping250Points: return .yourChoice250Pts
        case .optOutHousekeeping500Points: return .yourChoice500Pts
        case .powerAdapter: return .powerAdapter
        case .robe: return .robe
        case .razor: return .razor
        case .shampoo: return .shampoo
        case .shaveCream: return .shaveCream
        case .showerCap: return .showerCap
        case .shavingKit: return .shavingKit
        case .sheetSet: return .sheetSet
        case .shoePolisher: return .shoePolisher
        case .sewingKit: return .sewingKit
        case .slippers: return .slippers
        case .soap: return .soap
        case .shoeShine: return .shoeShine
        case .stainRemover: return .stainRemover
        case .teaCoffeeReplenishment: return .teaCoffeeReplenishment
        case .toothbrush: return .toothbrush
        case .toothpaste: return .toothpaste
        case .vanityKit: return .vanityKit
        case .washCloth: return .washcloth
        case .wakeUpCall: return .setTime
        case .positiveFeedback: return .positive
        case .negativeFeedback: return .negative
        case .balaKit: return .balaKit
        case .hypericeKit: return .hypericeKit
        }
    }

    init(from code: String) throws {
        guard let serviceCode = Self.allCases.first(where: { $0.rawValue == code }) else {
            throw ParseError.invalidEnumValue(code, type: String(describing: Self.Type.self))
        }
        self = serviceCode
    }

    /// Initialize from HotelOpsStayServiceCategoryType GraphQL enum
    init(from hotelOpsType: TripsUXLGraph.HotelOpsStayServiceCategoryType) throws {
        // Map GraphQL enum to domain service code
        switch hotelOpsType {
        // Standalone services (1.XXX codes)
        case .valet:
            self = .valet
        case .luggageAssistance:
            self = .luggageAssistance
        case .chatWithUs:
            self = .chat  // Maps to 1.ANE
        case .inStaySurvey:
            self = .inStaySurvey
        case .extraHousekeeping:
            self = .extraHousekeeping
        case .mobileDining:
            self = .mobileDining
        case .roomService:
            self = .roomService

        // Service-specific options (2.XXX codes)
        case .bathMat:
            self = .bathMat
        case .bathrobe:
            self = .bathRobe
        case .bathTowel:
            self = .bathTowel
        case .blanket:
            self = .blanket
        case .bodyLotion:
            self = .bodyLotion
        case .bodyWash:
            self = .bodyWash
        case .bathSalt:
            self = .bodySalt
        case .comb:
            self = .comb
        case .conditioner:
            self = .conditioner
        case .cribDelivery:
            self = .cribDelivery
        case .cottonRounds:
            self = .cottonRounds
        case .cottonSwabs:
            self = .cottonSwabs
        case .dentalKit:
            self = .dentalKit
        case .emeryBoard:
            self = .emeryBoard
        case .facialCleanser:
            self = .facialCleanser
        case .featherPillow:
            self = .featherPillow
        case .foamPillow:
            self = .foamPillow
        case .handTowel:
            self = .handTowel
        case .extraHangers:
            self = .hangers
        case .hairbrush:
            self = .hairbrush
        case .hairGel:
            self = .hairGel
        case .laundryDryCleaning:
            self = .laundryDryCleaning
        case .loofah:
            self = .loofah
        case .makeupRemoverWipe:
            self = .makeupRemoverWipe
        case .minibarRefill:
            self = .minibarRefill
        case .mouthwash:
            self = .mouthwash
        case .nailPolishRemover:
            self = .nailPolishRemover
        case .plantATree:
            self = .optOutHousekeepingPlantATree
        case .yourChoice250Pts:
            self = .optOutHousekeeping250Points
        case .yourChoice500Pts:
            self = .optOutHousekeeping500Points
        case .powerAdapter:
            self = .powerAdapter
        case .robe:
            self = .robe
        case .razor:
            self = .razor
        case .shampoo:
            self = .shampoo
        case .shaveCream:
            self = .shaveCream
        case .showerCap:
            self = .showerCap
        case .shavingKit:
            self = .shavingKit
        case .sheetSet:
            self = .sheetSet
        case .shoePolisher:
            self = .shoePolisher
        case .sewingKit:
            self = .sewingKit
        case .slippers:
            self = .slippers
        case .soap:
            self = .soap
        case .shoeShine:
            self = .shoeShine
        case .stainRemover:
            self = .stainRemover
        case .teaCoffeeReplenishment:
            self = .teaCoffeeReplenishment
        case .toothbrush:
            self = .toothbrush
        case .toothpaste:
            self = .toothpaste
        case .vanityKit:
            self = .vanityKit
        case .washcloth:
            self = .washCloth
        case .setTime:
            self = .wakeUpCall
        case .positive:
            self = .positiveFeedback
        case .negative:
            self = .negativeFeedback
        case .balaKit:
            self = .balaKit
        case .hypericeKit:
            self = .hypericeKit

        // These are category codes, not service codes
        case .towels, .beddingAndPillows, .bathAmenities, .wakeUpCall, .greenChoice, .roomAmenities:
            throw ParseError.invalidEnumValue("\(hotelOpsType)", type: String(describing: Self.Type.self))

        // Other unmapped cases
        case .foodDeliveryPickup, .foodDeliveryRequest, .snooze:
            throw ParseError.invalidEnumValue("\(hotelOpsType)", type: String(describing: Self.Type.self))
        }
    }

}

extension GuestServiceCategoryCode {
    static let amenityCategories: [GuestServiceCategoryCode] = [.towels, .beddingAndPillows, .bathAmenities, .roomAmenities]
    static let hotelServiceCategories: [GuestServiceCategoryCode] = [.extraHousekeeping, .valet, .luggageAssistance, .wakeUpCall, .laundryDryCleaning, .cribDelivery, .shoeShine]

    var isAmenityCategory: Bool {
        Self.amenityCategories.contains(self)
    }

    var isHotelServiceCategory: Bool {
        Self.hotelServiceCategories.contains(self)
    }

    var icon: Icon? {
        .hospitality(type: hospitalityIconType)
    }

    // TODO: - Need to verify
    var hospitalityIconType: Icon.Hospitality {
        switch self {
        case .towels: return .bath_towel
        case .beddingAndPillows: return .blanket
        case .bathAmenities: return .body_wash
        case .extraHousekeeping: return .maid_service
        case .valet: return .valet
        case .luggageAssistance: return .luggage
        case .wakeUpCall: return .wake_up_call
        case .chat: return .maid_service
        case .chatSalesforce: return .maid_service
        case .optOutHousekeeping: return .maid_service
        case .roomAmenities: return .hangers
        case .laundryDryCleaning: return .laundry_services
        case .shoeShine: return .shoe_shine
        case .cribDelivery: return .rollaway_crib
        case .inStaySurvey: return .maid_service
        case .mobileDining: return .breakfast
        case .roomService: return .breakfast
        }
    }
}


extension GuestServiceCode {
    var icon: Icon? {
        .hospitality(type: hospitalityIconType)
    }
    
    // TODO: - Need to verify
    var hospitalityIconType: Icon.Hospitality {
        switch self {
        // Standalone services (1.XXX codes)
        case .valet: return .valet
        case .luggageAssistance: return .luggage
        case .chat: return .maid_service
        case .chatSalesforce: return .maid_service
        case .inStaySurvey: return .maid_service
        case .extraHousekeeping: return .maid_service
        case .mobileDining: return .breakfast
        case .roomService: return .breakfast
            
        // Specific service options (2.XXX codes)
        case .bathMat: return .bath_mat
        case .bathRobe: return .robe
        case .bathTowel: return .bath_towel
        case .blanket: return .blanket
        case .bodyLotion: return .body_lotion
        case .bodyWash: return .body_wash
        case .bodySalt: return .body_wash
        case .comb: return .comb
        case .conditioner: return .conditioner
        case .cribDelivery: return .rollaway_crib
        case .cottonRounds: return .vanity_kit
        case .cottonSwabs: return .vanity_kit
        case .dentalKit: return .dental_kit
        case .emeryBoard: return .vanity_kit
        case .facialCleanser: return .body_wash
        case .featherPillow: return .feather_pillow
        case .foamPillow: return .foam_pillow
        case .handTowel: return .hand_towels
        case .hangers: return .hangers
        case .hairbrush: return .vanity_kit
        case .hairGel: return .vanity_kit
        case .laundryDryCleaning: return .laundry_services
        case .loofah: return .body_wash
        case .makeupRemoverWipe: return .vanity_kit
        case .minibarRefill: return .mini_bar
        case .mouthwash: return .dental_kit
        case .nailPolishRemover: return .vanity_kit
        case .optOutHousekeepingPlantATree: return .maid_service
        case .optOutHousekeeping250Points: return .maid_service
        case .optOutHousekeeping500Points: return .maid_service
        case .powerAdapter: return .power_supply
        case .robe: return .robe
        case .razor: return .shaving_kit
        case .shampoo: return .shampoo
        case .shaveCream: return .shaving_kit
        case .showerCap: return .shower_cap
        case .shavingKit: return .shaving_kit
        case .sheetSet: return .sheet_set
        case .shoePolisher: return .shoe_shine
        case .sewingKit: return .vanity_kit
        case .slippers: return .slippers
        case .soap: return .soap
        case .shoeShine: return .shoe_shine
        case .stainRemover: return .laundry_services
        case .teaCoffeeReplenishment: return .breakfast
        case .toothbrush: return .dental_kit
        case .toothpaste: return .dental_kit
        case .vanityKit: return .vanity_kit
        case .washCloth: return .washcloth
        case .wakeUpCall: return .wake_up_call
        case .positiveFeedback: return .maid_service
        case .negativeFeedback: return .maid_service
        case .balaKit: return .maid_service
        case .hypericeKit: return .maid_service
        }
    }
}
