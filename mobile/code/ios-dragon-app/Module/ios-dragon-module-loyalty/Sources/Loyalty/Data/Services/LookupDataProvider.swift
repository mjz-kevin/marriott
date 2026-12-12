//
//  LookupDataProvider.swift
//  Loyalty
//
//  Created by Bain Kennedy on 12/13/24.
//

@preconcurrency import UXL

typealias LookupType = UXLGraph.LookupType
extension LookupType: @retroactive Codable { }


struct LookupItem: Sendable, Codable, Hashable {
    /// Unique language-independent identifier
    let code: String
    /// In-language description
    let description: String?
    /// In-language  label
    let label: String?
    /// The enumeration code for this lookup value
    let enumCode: String?
}

struct LookupGroup: Sendable, Codable, Hashable {
   
    let id: LookupType
    let label: String
    let lookupItems: [LookupItem]
   
}

extension Array where Element == LookupGroup {
    func toFeatureValues(for type: LookupType) -> [FeatureValue] {
        return self.first(where: {
            $0.id == type
        })?.lookupItems.compactMap { item in
            guard let label = item.label else { return nil }
            return FeatureValue(code: item.code, label: label)
        } ?? []
    }
    
    func codes(for type: LookupType, selectedCodes: Set<String>) -> Array<String> {
        let items = self.first(where: {
            $0.id == type
        })?.lookupItems
        return Array<String>(selectedCodes.filter { code in
            items?.map { $0.code }.contains(code) == true
        })
    }
    
    func codes(for type: LookupType, selectedCodes: [String]) -> Array<String> {
        codes(for: type, selectedCodes: Set(selectedCodes))
    }
}


protocol LookupDataProvider: Sendable {
    func lookupByType(for type: LookupType) async throws -> [LookupItem]
    func lookupByTypes(for types: [LookupType]) async throws -> [LookupItem]
}
