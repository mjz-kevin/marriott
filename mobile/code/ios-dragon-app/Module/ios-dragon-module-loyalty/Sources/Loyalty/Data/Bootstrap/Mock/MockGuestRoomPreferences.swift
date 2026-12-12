//
//  MockLookupsByType.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/17/25.
//
import UXL

struct MockGuestRoomPreferences: UXLMockable, @unchecked Sendable {
    
    
    typealias Query = LoyaltyUXLGraph.IOSChinaGuestRoomPreferencesQuery
    
    
    nonisolated(unsafe) static var mockResultString: String = """
    {
      "data": {
        "customer": {
          "__typename": "Customer",
          "revisionToken": "UlNWUEY9OSxQUlNOTD0xMCxSRVZFTlVFPTAsUkFDQ1Q9MCxQSE9ORT0yLEVMSVRFTklHSFRTPTAsTVJLVD0wLExFVkVMPTEsRU1BSUw9MTksQ1VSUj0wLE5BTUU9OCxBRERSPTE4LEFTU09DPTAsUlBQR009MSxFWFBJUj0wLERVQUxDVVJSPTAsQUZGST0wLEVMTklHSFQ9MCxOSUdIVFM9MCxSRVFTVD0wLENNTU5PMj0zNg==",
          "preferences": {
            "__typename": "CustomerPreferences",
            "roomPreferencePriority": null,
            "preferences": [
              {
                "__typename": "CustomerPreference",
                "category": {
                  "__typename": "Lookup",
                  "code": "feather"
                },
                "description": "Feather free room",
                "id": "B5",
                "scope": {
                  "__typename": "CustomerPreferenceScope",
                  "type": {
                    "__typename": "Lookup",
                    "code": "default",
                    "description": "Default"
                  },
                  "value": ""
                }
              },
              {
                "__typename": "CustomerPreference",
                "category": {
                  "__typename": "Lookup",
                  "code": "toiletry"
                },
                "description": "Extra towels",
                "id": "E6",
                "scope": {
                  "__typename": "CustomerPreferenceScope",
                  "type": {
                    "__typename": "Lookup",
                    "code": "default",
                    "description": "Default"
                  },
                  "value": ""
                }
              },
              {
                "__typename": "CustomerPreference",
                "category": {
                  "__typename": "Lookup",
                  "code": "accessibility"
                },
                "description": "Mobility Accessible Room with Tub",
                "id": "A5",
                "scope": {
                  "__typename": "CustomerPreferenceScope",
                  "type": {
                    "__typename": "Lookup",
                    "code": "default",
                    "description": "Default"
                  },
                  "value": ""
                }
              },
              {
                "__typename": "CustomerPreference",
                "category": {
                  "__typename": "Lookup",
                  "code": "smoking"
                },
                "description": "Non-smoking room",
                "id": "N3",
                "scope": {
                  "__typename": "CustomerPreferenceScope",
                  "type": {
                    "__typename": "Lookup",
                    "code": "default",
                    "description": "Default"
                  },
                  "value": ""
                }
              },
              {
                "__typename": "CustomerPreference",
                "category": {
                  "__typename": "Lookup",
                  "code": "floor"
                },
                "description": "High floor",
                "id": "H1",
                "scope": {
                  "__typename": "CustomerPreferenceScope",
                  "type": {
                    "__typename": "Lookup",
                    "code": "default",
                    "description": "Default"
                  },
                  "value": ""
                }
              },
              {
                "__typename": "CustomerPreference",
                "category": {
                  "__typename": "Lookup",
                  "code": "pillow"
                },
                "description": "Foam pillows",
                "id": "F2",
                "scope": {
                  "__typename": "CustomerPreferenceScope",
                  "type": {
                    "__typename": "Lookup",
                    "code": "default",
                    "description": "Default"
                  },
                  "value": ""
                }
              },
              {
                "__typename": "CustomerPreference",
                "category": {
                  "__typename": "Lookup",
                  "code": "amenity"
                },
                "description": "Refrigerator",
                "id": "R4",
                "scope": {
                  "__typename": "CustomerPreferenceScope",
                  "type": {
                    "__typename": "Lookup",
                    "code": "default",
                    "description": "Default"
                  },
                  "value": ""
                }
              }
            ]
          }
        }
      }
    }
    """
}
