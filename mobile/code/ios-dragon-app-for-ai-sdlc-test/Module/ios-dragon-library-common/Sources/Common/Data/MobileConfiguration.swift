//
//  MobileConfiguration.swift
//  Common
//
//  Created by mhou516 on 2025/11/12.
//

import Foundation

public struct MobileConfiguration: Codable, Sendable {
    // LCO
    public var lateCheckOutFileURL: String = ""
    // welcome gift
    public var noWelcomeGiftBrands: String = ""
    public var noEliteGiftUpgradeProperties: String = ""
    // rewards participation
    public var noRewardsParticipationProperties: String = ""
    // rewards level revenue
    public var rewardsAccountRequiredLevelRevenue: String = ""
    // country regions
    public var countryRegions: [CommonLookupItem] = CommonLookups.bundled?.countryRegions ?? []
    public var countries: [CommonLookupItem] = CommonLookups.bundled?.countries ?? []
    public var sensitiveDestinationWordList: [String] = []
    public var citySuggestionMappings: [CitySuggestionMapping] = []
    public var quickFiltersByCity: [QuickFiltersByCity] = []
    public var dynamicHostUrl: String?
    // SRC
    public var chinaAppIdentifier: String?

    // Bear With Us annual processing messaging
    public var nightDetailsBearWithUsMessagingDate: String = ""
    public var nightDetailsBearWithUsMessagingEffectiveYear: String = ""

    // Force Update
    public var enhancedUrgentUpdateVersion: String = ""
    public var enhancedUrgentUpdateTitle: String = ""
    public var enhancedUrgentUpdateMessage: String = ""
    public var enhancedUrgentUpdateIconURL: String = ""
    public var enhancedUrgentUpdateStoreURL: String = ""

    enum CodingKeys: String, CodingKey {
        case lateCheckOutFileURL = "LATE_CHECKOUT_no_late_checkout_properties_v2"
        case noWelcomeGiftBrands = "NoWelcomeGiftBrands"
        case noRewardsParticipationProperties = "NoRewardsParticipationProperties"
        case noEliteGiftUpgradeProperties = "NoEliteGiftUpgradeProperties"
        case rewardsAccountRequiredLevelRevenue = "RewardsAccountRequiredLevelRevenue"
        case enhancedUrgentUpdateVersion = "enhancedUrgentUpdateVersion_ios_mi"
        case enhancedUrgentUpdateTitle = "enhancedUrgentUpdateTitle_mi_zh"
        case enhancedUrgentUpdateMessage = "enhancedUrgentUpdateMessage_mi_zh"
        case enhancedUrgentUpdateIconURL = "enhancedUrgentUpdateIconURL"
        case enhancedUrgentUpdateStoreURL = "enhancedUrgentUpdateStoreURL_ios"
        case sensitiveDestinationWordList
        case citySuggestionMappings = "CitySuggestionMappings"
        case quickFiltersByCity
        case dynamicHostUrl
        case chinaAppIdentifier
        case nightDetailsBearWithUsMessagingDate = "nightDetailsBearWithUsMessagingDate_mm_dd_yyyy"
        case nightDetailsBearWithUsMessagingEffectiveYear
    }
    
    public init(from decoder: Decoder) throws {
        let values = try decoder.container(keyedBy: CodingKeys.self)
        
        lateCheckOutFileURL = try values.decodeIfPresent(String.self, forKey: .lateCheckOutFileURL) ?? ""
        noWelcomeGiftBrands = try values.decodeIfPresent(String.self, forKey: .noWelcomeGiftBrands) ?? ""
        noRewardsParticipationProperties = try values.decodeIfPresent(String.self, forKey: .noRewardsParticipationProperties) ?? ""
        noEliteGiftUpgradeProperties = try values.decodeIfPresent(String.self, forKey: .noEliteGiftUpgradeProperties) ?? ""
        rewardsAccountRequiredLevelRevenue = try values.decodeIfPresent(String.self, forKey: .rewardsAccountRequiredLevelRevenue) ?? ""        
        enhancedUrgentUpdateVersion = try values.decodeIfPresent(String.self, forKey: .enhancedUrgentUpdateVersion) ?? ""
        enhancedUrgentUpdateTitle = try values.decodeIfPresent(String.self, forKey: .enhancedUrgentUpdateTitle) ?? ""
        enhancedUrgentUpdateMessage = try values.decodeIfPresent(String.self, forKey: .enhancedUrgentUpdateMessage) ?? ""
        enhancedUrgentUpdateIconURL = try values.decodeIfPresent(String.self, forKey: .enhancedUrgentUpdateIconURL) ?? ""
        enhancedUrgentUpdateStoreURL = try values.decodeIfPresent(String.self, forKey: .enhancedUrgentUpdateStoreURL) ?? ""
        
        let rawSensitiveDestinationWordList = try values.decodeIfPresent([String].self, forKey: .sensitiveDestinationWordList) ?? []
        sensitiveDestinationWordList = rawSensitiveDestinationWordList.map { word in
            word.isBase64Encoded ? word.base64DecodedNoWrap : word
        }
        citySuggestionMappings = try values.decodeIfPresent(
            [CitySuggestionMapping].self,
            forKey: .citySuggestionMappings
        ) ?? Self.bundled?.citySuggestionMappings ?? []
        quickFiltersByCity = try values.decodeIfPresent([QuickFiltersByCity].self, forKey: .quickFiltersByCity) ?? []
        dynamicHostUrl = try values.decodeIfPresent(String.self, forKey: .dynamicHostUrl)
        chinaAppIdentifier = try values.decodeIfPresent(String.self, forKey: .chinaAppIdentifier)
        nightDetailsBearWithUsMessagingDate = try values.decodeIfPresent(String.self, forKey: .nightDetailsBearWithUsMessagingDate) ?? ""
        nightDetailsBearWithUsMessagingEffectiveYear = try values.decodeIfPresent(String.self, forKey: .nightDetailsBearWithUsMessagingEffectiveYear) ?? ""
    }

    public init() {}

    public static let bundled: MobileConfiguration? = {
        guard let url = Bundle.module.url(forResource: "mobileconfig_cn", withExtension: "json"),
              let data = try? Data(contentsOf: url)
        else { return nil }
        let decoder = JSONDecoder()
        return try? decoder.decode(MobileConfiguration.self, from: data)
    }()
}

public protocol CommonLookupProtocol: Codable, Identifiable, Equatable, Sendable {
    var code: String { get }
    var description: String { get }
    var label: String { get }
    var id: String { get }
}

public extension CommonLookupProtocol {
    var id: String {
        code
    }
}

struct CommonLookups: Codable, Sendable {
    var id: String
    var countryRegionType: CommonLookupType
    var countriesType: CommonLookupType

    enum CodingKeys: String, CodingKey {
        case id = "id"
        case countryRegionType = "lookups.countryregion-types"
        case countriesType = "lookups.country-types"
    }

    static let bundled: CommonLookups? = {
        guard let url = Bundle.module.url(forResource: "lookups", withExtension: "json"),
              let data = try? Data(contentsOf: url) else { return nil }
        return try? JSONDecoder().decode(CommonLookups.self, from: data)
    }()

    var countryRegions: [CommonLookupItem] {
        countryRegionType.data.sorted { left, right in
            left.description < right.description
        }
    }
    
    var countries: [CommonLookupItem] {
        countriesType.data.sorted { left, right in
            left.description < right.description
        }
    }
}

struct CommonLookupType: Codable, Sendable {
    var label: String
    var data: [CommonLookupItem]
}

public struct CommonLookupItem: CommonLookupProtocol {
    public var code: String
    public var label: String
    public var description: String
    public var country: String?
    
    public init(code: String = "", label: String = "", description: String = "", country: String = "") {
        self.code = code
        self.label = label
        self.description = description
        self.country = country
    }
}

public struct QuickFiltersByCity: Codable, Sendable{
    public var aliases: [String]
    public var amenities: [String]
}
