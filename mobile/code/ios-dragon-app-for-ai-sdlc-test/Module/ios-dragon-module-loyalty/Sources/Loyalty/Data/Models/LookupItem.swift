//
//  LookupItem.swift
//  Loyalty
//
//  Created by Bain Kennedy on 12/23/24.
//

import UXL

//public struct LookupItem: Identifiable, Sendable {
//    public var id: String { code }
//    public let code: String
//    public let description: String?
//    public let label: String?
//    public let enumCode: String?
//}



typealias UXLLookupItem = UXLGraph.IOSChinaLookupsByTypeQuery.Data.LookupsByType.Lookup

extension UXLLookupItem {
    var toLookupItem: LookupItem {
        LookupItem(code: code, description: description, label: label, enumCode: enumCode)
    }
}
