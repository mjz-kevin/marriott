//
//  MockLookUpByType.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 8/3/25.
//

import Foundation

public struct MockLookUpByType {
    
    public static func editVisa() -> [String: Any] {
        return [
            "data": [
                "lookupsByType": [
                    "__typename": "Lookups",
                    "lookups": [
                        [
                            "__typename": "Lookup",
                            "code": "B",
                            "label": "商务",
                            "description": "商务",
                            "enumCode": "B"
                        ],
                        [
                            "__typename": "Lookup",
                            "code": "P",
                            "label": "个人",
                            "description": "个人",
                            "enumCode": "P"
                        ],
                        [
                            "__typename": "Lookup",
                            "code": "O",
                            "label": "其它",
                            "description": "其它",
                            "enumCode": "O"
                        ]
                    ]
                ]
            ]
        ]
    }
}
