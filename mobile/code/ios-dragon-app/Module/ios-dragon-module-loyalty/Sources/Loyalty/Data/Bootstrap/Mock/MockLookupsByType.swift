//
//  MockLookupsByType.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/17/25.
//
import UXL

struct MockLookupsByType: UXLMockable, @unchecked Sendable {
    
    
    typealias Query = LoyaltyUXLGraph.IOSChinaLookupByTypeQuery
    
    
    nonisolated(unsafe) static var mockResultString: String = """
    {
      "data": {
        "lookupsByType": {
          "__typename": "Lookups",
          "lookups": [
            {
              "__typename": "Lookup",
              "code": "B",
              "label": "Business",
              "description": "Business",
              "enumCode": "B"
            },
            {
              "__typename": "Lookup",
              "code": "P",
              "label": "Personal",
              "description": "Personal",
              "enumCode": "P"
            },
            {
              "__typename": "Lookup",
              "code": "O",
              "label": "Other",
              "description": "Other",
              "enumCode": "O"
            }
          ]
        }
      }
    }
    """
}
