//
//  BottomSheet+JSON.swift
//  MarriottDiscover
//
//  Created by Ethan on 2026/5/19.
//

import Foundation

extension DiscoverUXLGraph {
    
    struct BottomSheetBody: Hashable, Sendable, Codable {
        let overline: String?
        let title: String?
        let body: [String]?
        
        init(overline: String?, title: String?, body: [String]?) {
            self.overline = overline
            self.title = title
            self.body = body
        }
    }
}

extension DiscoverUXLGraph.JSON {
    
    var asBottomSheetBody: DiscoverUXLGraph.BottomSheetBody? {
        guard let dict = value as? [String: Any] else { return nil }
        let overline = dict["overline"] as? String
        let title = dict["title"] as? String
        let body = dict["body"] as? [String]
        return DiscoverUXLGraph.BottomSheetBody(overline: overline, title: title, body: body)
    }
}
