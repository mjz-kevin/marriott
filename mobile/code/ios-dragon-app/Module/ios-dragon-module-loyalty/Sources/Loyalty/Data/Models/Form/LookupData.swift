import Foundation
import Common

struct CountryLookupData: CommonLookupProtocol {
    let code: String
    let description: String
    let label: String
    let enumCode: String?
}

extension CountryLookupData {
    static func countries() -> [CountryLookupData] {
        guard let url = Bundle.module.url(forResource: "countries", withExtension: "json") else { return [] }
        guard let data = try? Data(contentsOf: url) else { return [] }
        
        let decoder = JSONDecoder()
        let lookupData = try? decoder.decode([CountryLookupData].self, from: data)
        
        return lookupData ?? []
    }
    
    static func phoneCountries() -> [CountryLookupData] {
        guard let url = Bundle.module.url(forResource: "countryDialingCodes", withExtension: "json") else { return [] }
        guard let data = try? Data(contentsOf: url) else { return [] }
        
        let decoder = JSONDecoder()
        let lookupData = try? decoder.decode([CountryLookupData].self, from: data)
        
        return lookupData ?? []
    }
}
