import Foundation

// MARK: - Consent Config
public struct ConsentConfig: Decodable {
    let precedences: [Precedence]
    let apacCountries: [String]
    let consentGroups: [ConsentGroup]
    let mrtCommon: [String: MRTCommonNode]
    
    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        
        precedences = try container.decode([Precedence].self, forKey: .precedences)
        apacCountries = try container.decode([String].self, forKey: .apacCountries)
        consentGroups = try container.decode([ConsentGroup].self, forKey: .consentGroups)
        mrtCommon = try container.decode([String: MRTCommonNode].self, forKey: .mrtCommon)
    }
    
    enum CodingKeys: String, CodingKey {
        case precedences = "PRECEDENCES"
        case apacCountries = "APACCOUNTRIES"
        case consentGroups = "CONSENTGROUPS"
        case mrtCommon = "MRTCommon"
    }
    
    func validPrecedents(ruleCountry: String, locale: String) -> [Precedence] {
        let items = precedences.filter {
            return ($0.ruleCountry == ruleCountry || ($0.ruleCountry == "APAC" && apacCountries.contains(ruleCountry)) || $0.ruleCountry == "*") && ($0.locale == locale || $0.locale == "*")
        }
        
        return items.sorted { $0.sortOrder < $1.sortOrder }
    }
    
    /// Finds the best matching rule for the given context, country, and locale.
    public func findBestRule(for context: String, country: String, locale: String) -> ConsentGroup? {
        // Prioritize exact match first, then wildcards.
        let validPrecedents = self.validPrecedents(ruleCountry: country, locale: locale)
        
       let bestRule = consentGroups
            .filter { $0.context == context }
            .compactMap { group in
                for precedence in validPrecedents {
                    if precedence.ruleCountry == group.country && precedence.locale == group.locale {
                        return (group, precedence)
                    }
                }
                return nil
            }
            .sorted { $0.1.sortOrder < $1.1.sortOrder }
            .map { $0.0 }
            .first
        
        
        return bestRule
    }
    
    

    /// Resolves an MRTCommon reference like `$$MRTCommon.terms-type.global-statement`
    func resolveReference(_ reference: String) -> MRTCommonNode? {
//        let key = reference.replacingOccurrences(of: "$$MRTCommon.", with: "")
        return nil
    }

}

// MARK: - Precedence
struct Precedence: Decodable {
    let sortOrder: Int
    let ruleCountry: String
    let locale: String
}

// MARK: - ConsentGroup (Rule)
public struct ConsentGroup: Decodable {
    public let country: String
    public let locale: String
    public let context: String
    public let showSelectAll: Bool?
    public let sections: [SectionReference]
    
    let localizedTitles: [String: String]

    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        
        country = try container.decode(String.self, forKey: .country)
        locale = try container.decode(String.self, forKey: .locale)
        context = try container.decode(String.self, forKey: .context)
        showSelectAll = try container.decodeIfPresent(Bool.self, forKey: .showSelectAll)
        sections = try container.decode([SectionReference].self, forKey: .sections)

        // Extract localized titles dynamically
        var titles: [String: String] = [:]
        for key in container.allKeys {
            if key.stringValue.hasPrefix("title_") {
                let localeCode = key.stringValue.replacingOccurrences(of: "title_", with: "")
                let title = try container.decodeIfPresent(String.self, forKey: key) ?? ""
                titles[localeCode] = title
            } else if key.stringValue == "title" {
                titles["en"] = try container.decodeIfPresent(String.self, forKey: key) ?? ""
            }
        }
        self.localizedTitles = titles
    }
    
    enum CodingKeys: String, CodingKey {
        case country, locale, context, showSelectAll, sections
        case title, titleDe = "title_de", titleEs = "title_es", titleFr = "title_fr"
        case titleIt = "title_it", titleJa = "title_ja", titleKo = "title_ko"
        case titleRu = "title_ru", titleZh = "title_zh", titlePt = "title_pt", titleAr = "title_ar"
    }
    
    func getTitle(for locale: String = Locale.current.language.languageCode?.identifier ?? "en") -> String {
        return localizedTitles[locale] ?? localizedTitles["en"] ?? "Unknown Title"
    }
}

// MARK: - SectionReference Enum
public enum SectionReference: Decodable, Identifiable {
    case section(Section)
    case referenceStructure(ReferenceStructure)
    case reference(String)
    case commonItem(MRTCommonItem)
    
    public init(from decoder: Decoder) throws {
        let container = try decoder.singleValueContainer()
        
        // Attempt to decode as Section first
        
        if let section = try? container.decode(Section.self) {
            self = .section(section)
        }
        else if let referenceStructure = try? container.decode(ReferenceStructure.self) {
            self = .referenceStructure(referenceStructure)
        } // Otherwise, treat it as a string reference
        else if let reference = try? container.decode(String.self) {
            self = .reference(reference)
        } else if let commonItem = try? container.decode(MRTCommonItem.self) {
            self = .commonItem(commonItem)
        }
        // If neither works, throw an error
        else {
            throw DecodingError.typeMismatch(SectionReference.self, DecodingError.Context(
                codingPath: decoder.codingPath,
                debugDescription: "Failed to decode SectionReference"
            ))
        }
    }
    
    public var id: String {
        switch self {
        case .section(let section):
            return "section_\(section.sectionType)_\(String(describing: section.localizedTitles.first))"
        default:
            return UUID().uuidString
        }
    }
}

public struct ReferenceStructure: Decodable {
    let propertiesFrom: String
    
    enum CodingKeys: String, CodingKey {
        case propertiesFrom = "$<<PropertiesFrom"
    }
}

// MARK: - Section
public struct Section: Decodable {
    let title: String?
    let sectionType: String
    let isRequired: Bool
    let needsAllOrNone: Bool
    let sortOrder: Int
    let subscriptionCodes: SubscriptionCode?
    let items: [SectionItem]?
    
    let localizedTitles: [String: String]
    
    
    enum CodingKeys: String, CodingKey {
        case title
        case sectionType
        case isRequired
        case needsAllOrNone
        case sortOrder
        case subscriptionCodes
        case items
        case titleDe = "title_de", titleEs = "title_es", titleFr = "title_fr"
        case titleIt = "title_it", titleJa = "title_ja", titleKo = "title_ko"
        case titleRu = "title_ru", titleZh = "title_zh", titlePt = "title_pt", titleAr = "title_ar"
    }
    
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        self.title = try container.decodeIfPresent(String.self, forKey: .title)
        self.sectionType = try container.decode(String.self, forKey: .sectionType)
        self.isRequired = try container.decode(Bool.self, forKey: .isRequired)
        self.needsAllOrNone = try container.decode(Bool.self, forKey: .needsAllOrNone)
        self.sortOrder = try container.decode(Int.self, forKey: .sortOrder)
        self.subscriptionCodes = try container.decodeIfPresent(SubscriptionCode.self, forKey: .subscriptionCodes)
        self.items = try container.decodeIfPresent([SectionItem].self, forKey: .items)
        
        var titles: [String: String] = [:]
        for key in container.allKeys {
            if key.stringValue.hasPrefix("title_") {
                let localeCode = key.stringValue.replacingOccurrences(of: "title_", with: "")
                let title = try container.decodeIfPresent(String.self, forKey: key) ?? ""
                titles[localeCode] = title
            } else if key.stringValue == "title" {
                titles["en"] = try container.decodeIfPresent(String.self, forKey: key) ?? ""
            }
        }
        self.localizedTitles = titles
    }
    
    

//     Resolves any MRTCommon references inside `items`
//    func resolveItems(using resolver: (String) -> MRTCommonItem?) -> [Item] {
//        return items.compactMap { item in
//            if case .string(let reference) = item, reference.hasPrefix("$$MRTCommon.") {
//                return resolver(reference).map { .mrtCommonItem($0) }
//            }
//            return item
//        }
//    }
}

// MARK: - SubscriptionCode
enum SubscriptionCode: Decodable {
    case string(String)
    case array([String])

    init(from decoder: Decoder) throws {
        let container = try decoder.singleValueContainer()
        if let value = try? container.decode(String.self) {
            self = .string(value)
        } else if let value = try? container.decode([String].self) {
            self = .array(value)
        } else {
            throw DecodingError.typeMismatch(SubscriptionCode.self, DecodingError.Context(codingPath: decoder.codingPath, debugDescription: "Wrong type for SubscriptionCode"))
        }
    }
}

struct SectionItemLinks: Decodable {
    let links: [String]
}

// MARK: - Item (Now handles MRTCommon references)
enum SectionItem: Decodable {
    case string(String)
    case links(SectionItemLinks)
    case referenceStructure(ReferenceStructure)
    case mrtCommonItem(MRTCommonItem)

    init(from decoder: Decoder) throws {
        let container = try decoder.singleValueContainer()
        if let value = try? container.decode(String.self) {
            self = .string(value)
        } else if let value = try? container.decode(ReferenceStructure.self) {
            self = .referenceStructure(value)
        } else if let value = try? container.decode(MRTCommonItem.self) {
            self = .mrtCommonItem(value)
        } else {
            throw DecodingError.typeMismatch(SectionItem.self, DecodingError.Context(codingPath: decoder.codingPath, debugDescription: "Wrong type for Item"))
        }
    }
}

internal struct DynamicKey: CodingKey {
    var intValue: Int?
    var stringValue: String
    
    init?(intValue: Int) {
        self.intValue = intValue
        self.stringValue = "\(intValue)"
    }
    
    init?(stringValue: String) {
        self.stringValue = stringValue
    }
}


enum MRTCommonNode: Decodable {
    case data(MRTCommonItem)
    case dataSection(Section)
    case container([String: MRTCommonNode])
    
    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: DynamicKey.self)
        
        if container.allKeys.contains(where: { $0.stringValue == "sectionType" }) &&
            container.allKeys.contains(where: { $0.stringValue == "isRequired" }) &&
            container.allKeys.contains(where: { $0.stringValue == "needsAllOrNone" }) {
            let dataSection = try Section(from: decoder)
            self = .dataSection(dataSection)
        } else if container.allKeys.contains(where: { $0.stringValue == "title" }) {
            let data = try MRTCommonItem(from: decoder)
            self = .data(data)
        } else {
            var nodes = [String: MRTCommonNode]()
            for key in container.allKeys {
                let node = try container.decode(MRTCommonNode.self, forKey: key)
                nodes[key.stringValue] = node
            }
            self = .container(nodes)
        }
    }
}



// MARK: - MRTCommonItem (References)
public struct MRTCommonItem: Decodable {
    public let id: Int?
    let type: String?
    let url: String?
    let localizedTitles: [String: String]
    let links: [String]?
    
    enum CodingKeys: String, CodingKey {
        case id, type, url, links
        case title, titleDe = "title_de", titleEs = "title_es", titleFr = "title_fr"
        case titleIt = "title_it", titleJa = "title_ja", titleKo = "title_ko"
        case titleRu = "title_ru", titleZh = "title_zh", titlePt = "title_pt", titleAr = "title_ar"
    }
    
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        
        self.id = try container.decodeIfPresent(Int.self, forKey: .id)
        self.type = try container.decodeIfPresent(String.self, forKey: .type)
        self.url = try container.decodeIfPresent(String.self, forKey: .url)
        self.links = try container.decodeIfPresent( [String].self, forKey: .links)
        
        // Extract localized titles dynamically
        var titles: [String: String] = [:]
        for key in container.allKeys {
            if key.stringValue.hasPrefix("title_") {
                let localeCode = key.stringValue.replacingOccurrences(of: "title_", with: "")
                let title = try container.decodeIfPresent(String.self, forKey: key) ?? ""
                titles[localeCode] = title
            } else if key == .title {
                titles["en"] = try container.decodeIfPresent(String.self, forKey: key) ?? ""
            }
        }
        self.localizedTitles = titles
    }
}


// MARK: - Decoding Example
func decodeConsentConfig(from jsonData: Data) -> ConsentConfig? {
    let decoder = JSONDecoder()
    decoder.keyDecodingStrategy = .convertFromSnakeCase
    return try? decoder.decode(ConsentConfig.self, from: jsonData)
}


public func openRuleSet() throws -> ConsentConfig {
    let decoder = JSONDecoder()
    
    // TODO: - Change back from stripped
    guard let jsonURL = Bundle.module.url(forResource: "consent_config", withExtension: "json") else {
        throw URLError(.resourceUnavailable)
    }
    
    let data = try Data(contentsOf: jsonURL)
    
    do {
        let config = try decoder.decode(ConsentConfig.self, from: data)
        return config
    } catch {
        print("Error parsing: \(error)")
        throw error
    }
    
    
}


