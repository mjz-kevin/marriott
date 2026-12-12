//
//  LookupsMapping.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/28/25.
//
import UXL

extension UXLGraph.IOSChinaLookupsByTypeQuery.Data.LookupsByType {
    func mapType(for typeId: UXLGraph.LookupType) -> LookupGroup? {
        guard let label = self.label else { return nil }
        
        let lookupValues: [UXLGraph.IOSChinaLookupsByTypeQuery.Data.LookupsByType.Lookup] = (self.lookups ?? []).compactMap { $0 }
        let values = lookupValues.compactMap { item in
            return LookupItem(code: item.code,
                              description: item.description,
                              label: item.label,
                              enumCode: item.enumCode)
        }
        
        
        return LookupGroup(id: typeId, label: label, lookupItems: values)
    }
    
}
