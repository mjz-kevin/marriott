//
//  MockAccountActivity.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/5/25.
//
import UXL

struct MockAccountActivity: UXLMockable {
    typealias Query = LoyaltyUXLGraph.IOSChinaGuestAccountActivityQuery
    
    
    func mock(from query: Query) -> String {
        print("I am here!")
        return Self.mockResultString
    }
    
    static var mockResultString: String {
        """
        {
          "data": {
            "customer": {
              "__typename": "Customer",
              "id": "D0ECA93A97A4F41EEB3D036DCDE8EEBC5.U1",
              "loyaltyInformation": {
                "__typename": "LoyaltyInformation",
                "rewards": {
                  "__typename": "Rewards",
                  "currentPointBalance": 288695
                },
                "accountActivity": {
                  "__typename": "LoyaltyAccountActivityConnection",
                  "pageInfo": null,
                  "edges": [
                    {
                      "__typename": "LoyaltyAccountActivityEdge",
                      "node": {
                        "__typename": "LoyaltyAccountActivity",
                        "postDate": "2025-05-06",
                        "startDate": "2025-05-05",
                        "endDate": "2025-05-06",
                        "description": "CY MONTREAL AIRPORT",
                        "type": {
                          "__typename": "Lookup",
                          "code": "STAY",
                          "description": "Hotel Stay"
                        },
                        "properties": [
                          {
                            "__typename": "Hotel",
                            "id": "YULAP",
                            "basicInformation": {
                              "__typename": "HotelBasicInformation",
                              "name": "Courtyard Montreal Airport",
                              "brand": {
                                "__typename": "Brand",
                                "code": null
                              }
                            },
                            "contactInformation": {
                              "__typename": "PropertyContactInformation",
                              "address": {
                                "__typename": "PropertyAddress",
                                "city": "Montreal",
                                "country": {
                                  "__typename": "Lookup",
                                  "code": "CA",
                                  "description": "Canada"
                                },
                                "line1": "7000 Place Robert-Joncas",
                                "postalCode": "H4M 2Z5",
                                "stateProvince": {
                                  "__typename": "Lookup",
                                  "code": "QC",
                                  "description": "Quebec"
                                }
                              },
                              "contactNumbers": [
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+18883395339"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "reservation",
                                    "description": "Reservation"
                                  }
                                },
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+15143392788"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "fax",
                                    "description": "Fax"
                                  }
                                },
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+15143395333"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "phone",
                                    "description": "Phone"
                                  }
                                },
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+15143395606"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "sales fax",
                                    "description": "Sales Fax"
                                  }
                                },
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+15143395425"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "sales",
                                    "description": "Sales Phone"
                                  }
                                }
                              ]
                            }
                          }
                        ],
                        "actions": [
                          {
                            "__typename": "LoyaltyAccountAction",
                            "type": {
                              "__typename": "Lookup",
                              "code": "canceled",
                              "description": "Canceled"
                            },
                            "actionDate": "2025-05-05",
                            "totalEarning": 10839
                          }
                        ],
                        "partner": null,
                        "baseEarning": 7226,
                        "eliteEarning": 3613,
                        "extraEarning": 0,
                        "totalEarning": 10839,
                        "isQualifyingActivity": true,
                        "currency": {
                          "__typename": "Lookup",
                          "code": "HP",
                          "description": "points"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyAccountActivityEdge",
                      "node": {
                        "__typename": "LoyaltyAccountActivity",
                        "postDate": "2025-05-04",
                        "startDate": "2025-05-02",
                        "endDate": "2025-05-03",
                        "description": "CY MONTREAL AIRPORT",
                        "type": {
                          "__typename": "Lookup",
                          "code": "STAY",
                          "description": "Hotel Stay"
                        },
                        "properties": [
                          {
                            "__typename": "Hotel",
                            "id": "YULAP",
                            "basicInformation": {
                              "__typename": "HotelBasicInformation",
                              "name": "Courtyard Montreal Airport",
                              "brand": {
                                "__typename": "Brand",
                                "code": null
                              }
                            },
                            "contactInformation": {
                              "__typename": "PropertyContactInformation",
                              "address": {
                                "__typename": "PropertyAddress",
                                "city": "Montreal",
                                "country": {
                                  "__typename": "Lookup",
                                  "code": "CA",
                                  "description": "Canada"
                                },
                                "line1": "7000 Place Robert-Joncas",
                                "postalCode": "H4M 2Z5",
                                "stateProvince": {
                                  "__typename": "Lookup",
                                  "code": "QC",
                                  "description": "Quebec"
                                }
                              },
                              "contactNumbers": [
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+18883395339"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "reservation",
                                    "description": "Reservation"
                                  }
                                },
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+15143392788"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "fax",
                                    "description": "Fax"
                                  }
                                },
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+15143395333"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "phone",
                                    "description": "Phone"
                                  }
                                },
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+15143395606"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "sales fax",
                                    "description": "Sales Fax"
                                  }
                                },
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+15143395425"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "sales",
                                    "description": "Sales Phone"
                                  }
                                }
                              ]
                            }
                          }
                        ],
                        "actions": [
                          {
                            "__typename": "LoyaltyAccountAction",
                            "type": {
                              "__typename": "Lookup",
                              "code": "canceled",
                              "description": "Canceled"
                            },
                            "actionDate": "2025-05-02",
                            "totalEarning": 5243
                          }
                        ],
                        "partner": null,
                        "baseEarning": 3495,
                        "eliteEarning": 1748,
                        "extraEarning": 0,
                        "totalEarning": 5243,
                        "isQualifyingActivity": true,
                        "currency": {
                          "__typename": "Lookup",
                          "code": "HP",
                          "description": "points"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyAccountActivityEdge",
                      "node": {
                        "__typename": "LoyaltyAccountActivity",
                        "postDate": "2025-05-01",
                        "startDate": "2025-04-29",
                        "endDate": "2025-04-30",
                        "description": "CY MONTREAL AIRPORT",
                        "type": {
                          "__typename": "Lookup",
                          "code": "STAY",
                          "description": "Hotel Stay"
                        },
                        "properties": [
                          {
                            "__typename": "Hotel",
                            "id": "YULAP",
                            "basicInformation": {
                              "__typename": "HotelBasicInformation",
                              "name": "Courtyard Montreal Airport",
                              "brand": {
                                "__typename": "Brand",
                                "code": null
                              }
                            },
                            "contactInformation": {
                              "__typename": "PropertyContactInformation",
                              "address": {
                                "__typename": "PropertyAddress",
                                "city": "Montreal",
                                "country": {
                                  "__typename": "Lookup",
                                  "code": "CA",
                                  "description": "Canada"
                                },
                                "line1": "7000 Place Robert-Joncas",
                                "postalCode": "H4M 2Z5",
                                "stateProvince": {
                                  "__typename": "Lookup",
                                  "code": "QC",
                                  "description": "Quebec"
                                }
                              },
                              "contactNumbers": [
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+18883395339"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "reservation",
                                    "description": "Reservation"
                                  }
                                },
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+15143392788"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "fax",
                                    "description": "Fax"
                                  }
                                },
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+15143395333"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "phone",
                                    "description": "Phone"
                                  }
                                },
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+15143395606"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "sales fax",
                                    "description": "Sales Fax"
                                  }
                                },
                                {
                                  "__typename": "ContactNumber",
                                  "phoneNumber": {
                                    "__typename": "PhoneNumber",
                                    "original": "+15143395425"
                                  },
                                  "type": {
                                    "__typename": "Lookup",
                                    "code": "sales",
                                    "description": "Sales Phone"
                                  }
                                }
                              ]
                            }
                          }
                        ],
                        "actions": [
                          {
                            "__typename": "LoyaltyAccountAction",
                            "type": {
                              "__typename": "Lookup",
                              "code": "canceled",
                              "description": "Canceled"
                            },
                            "actionDate": "2025-04-29",
                            "totalEarning": 10307
                          }
                        ],
                        "partner": null,
                        "baseEarning": 6871,
                        "eliteEarning": 3436,
                        "extraEarning": 0,
                        "totalEarning": 10307,
                        "isQualifyingActivity": true,
                        "currency": {
                          "__typename": "Lookup",
                          "code": "HP",
                          "description": "points"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyAccountActivityEdge",
                      "node": {
                        "__typename": "LoyaltyAccountActivity",
                        "postDate": "2025-03-13",
                        "startDate": "2025-03-13",
                        "endDate": null,
                        "description": "PREMIER VISA ANNIV FREE NIGHT UP TO 25K POINTS",
                        "type": {
                          "__typename": "Lookup",
                          "code": "RWD EVENT",
                          "description": "Rewards"
                        },
                        "properties": [],
                        "actions": [
                          {
                            "__typename": "LoyaltyAccountAction",
                            "type": {
                              "__typename": "Lookup",
                              "code": "canceled",
                              "description": "Canceled"
                            },
                            "actionDate": "2025-03-13",
                            "totalEarning": 0
                          }
                        ],
                        "partner": null,
                        "baseEarning": 0,
                        "eliteEarning": 0,
                        "extraEarning": 0,
                        "totalEarning": 0,
                        "isQualifyingActivity": false,
                        "currency": {
                          "__typename": "Lookup",
                          "code": "HP",
                          "description": "points"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyAccountActivityEdge",
                      "node": {
                        "__typename": "LoyaltyAccountActivity",
                        "postDate": "2025-03-13",
                        "startDate": "2025-03-13",
                        "endDate": null,
                        "description": "PREMIER VISA ANNIV FREE NIGHT UP TO 25K POINTS",
                        "type": {
                          "__typename": "Lookup",
                          "code": "RWD EVENT",
                          "description": "Rewards"
                        },
                        "properties": [],
                        "actions": [
                          {
                            "__typename": "LoyaltyAccountAction",
                            "type": {
                              "__typename": "Lookup",
                              "code": "canceled",
                              "description": "Canceled"
                            },
                            "actionDate": "2025-03-13",
                            "totalEarning": 0
                          }
                        ],
                        "partner": null,
                        "baseEarning": 0,
                        "eliteEarning": 0,
                        "extraEarning": 0,
                        "totalEarning": 0,
                        "isQualifyingActivity": false,
                        "currency": {
                          "__typename": "Lookup",
                          "code": "HP",
                          "description": "points"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyAccountActivityEdge",
                      "node": {
                        "__typename": "LoyaltyAccountActivity",
                        "postDate": "2025-03-13",
                        "startDate": "2025-03-13",
                        "endDate": null,
                        "description": "PREMIER VISA ANNIV FREE NIGHT UP TO 25K POINTS",
                        "type": {
                          "__typename": "Lookup",
                          "code": "RWD EVENT",
                          "description": "Rewards"
                        },
                        "properties": [],
                        "actions": [
                          {
                            "__typename": "LoyaltyAccountAction",
                            "type": {
                              "__typename": "Lookup",
                              "code": "canceled",
                              "description": "Canceled"
                            },
                            "actionDate": "2025-03-13",
                            "totalEarning": 0
                          }
                        ],
                        "partner": null,
                        "baseEarning": 0,
                        "eliteEarning": 0,
                        "extraEarning": 0,
                        "totalEarning": 0,
                        "isQualifyingActivity": false,
                        "currency": {
                          "__typename": "Lookup",
                          "code": "HP",
                          "description": "points"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyAccountActivityEdge",
                      "node": {
                        "__typename": "LoyaltyAccountActivity",
                        "postDate": "2025-03-13",
                        "startDate": "2025-03-13",
                        "endDate": null,
                        "description": "PREMIER VISA ANNIV FREE NIGHT UP TO 25K POINTS",
                        "type": {
                          "__typename": "Lookup",
                          "code": "RWD EVENT",
                          "description": "Rewards"
                        },
                        "properties": [],
                        "actions": [
                          {
                            "__typename": "LoyaltyAccountAction",
                            "type": {
                              "__typename": "Lookup",
                              "code": "canceled",
                              "description": "Canceled"
                            },
                            "actionDate": "2025-03-13",
                            "totalEarning": 0
                          }
                        ],
                        "partner": null,
                        "baseEarning": 0,
                        "eliteEarning": 0,
                        "extraEarning": 0,
                        "totalEarning": 0,
                        "isQualifyingActivity": false,
                        "currency": {
                          "__typename": "Lookup",
                          "code": "HP",
                          "description": "points"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyAccountActivityEdge",
                      "node": {
                        "__typename": "LoyaltyAccountActivity",
                        "postDate": "2025-03-13",
                        "startDate": "2025-03-13",
                        "endDate": null,
                        "description": "PREMIER VISA ANNIV FREE NIGHT UP TO 25K POINTS",
                        "type": {
                          "__typename": "Lookup",
                          "code": "RWD EVENT",
                          "description": "Rewards"
                        },
                        "properties": [],
                        "actions": [
                          {
                            "__typename": "LoyaltyAccountAction",
                            "type": {
                              "__typename": "Lookup",
                              "code": "canceled",
                              "description": "Canceled"
                            },
                            "actionDate": "2025-03-13",
                            "totalEarning": 0
                          }
                        ],
                        "partner": null,
                        "baseEarning": 0,
                        "eliteEarning": 0,
                        "extraEarning": 0,
                        "totalEarning": 0,
                        "isQualifyingActivity": false,
                        "currency": {
                          "__typename": "Lookup",
                          "code": "HP",
                          "description": "points"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyAccountActivityEdge",
                      "node": {
                        "__typename": "LoyaltyAccountActivity",
                        "postDate": "2025-03-13",
                        "startDate": "2025-03-13",
                        "endDate": null,
                        "description": "PREMIER VISA ANNIV FREE NIGHT UP TO 25K POINTS",
                        "type": {
                          "__typename": "Lookup",
                          "code": "RWD EVENT",
                          "description": "Rewards"
                        },
                        "properties": [],
                        "actions": [
                          {
                            "__typename": "LoyaltyAccountAction",
                            "type": {
                              "__typename": "Lookup",
                              "code": "canceled",
                              "description": "Canceled"
                            },
                            "actionDate": "2025-03-13",
                            "totalEarning": 0
                          }
                        ],
                        "partner": null,
                        "baseEarning": 0,
                        "eliteEarning": 0,
                        "extraEarning": 0,
                        "totalEarning": 0,
                        "isQualifyingActivity": false,
                        "currency": {
                          "__typename": "Lookup",
                          "code": "HP",
                          "description": "points"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyAccountActivityEdge",
                      "node": {
                        "__typename": "LoyaltyAccountActivity",
                        "postDate": "2025-03-13",
                        "startDate": "2025-03-13",
                        "endDate": null,
                        "description": "PREMIER VISA ANNIV FREE NIGHT UP TO 25K POINTS",
                        "type": {
                          "__typename": "Lookup",
                          "code": "RWD EVENT",
                          "description": "Rewards"
                        },
                        "properties": [],
                        "actions": [
                          {
                            "__typename": "LoyaltyAccountAction",
                            "type": {
                              "__typename": "Lookup",
                              "code": "canceled",
                              "description": "Canceled"
                            },
                            "actionDate": "2025-03-13",
                            "totalEarning": 0
                          }
                        ],
                        "partner": null,
                        "baseEarning": 0,
                        "eliteEarning": 0,
                        "extraEarning": 0,
                        "totalEarning": 0,
                        "isQualifyingActivity": false,
                        "currency": {
                          "__typename": "Lookup",
                          "code": "HP",
                          "description": "points"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyAccountActivityEdge",
                      "node": {
                        "__typename": "LoyaltyAccountActivity",
                        "postDate": "2025-03-13",
                        "startDate": "2025-03-13",
                        "endDate": null,
                        "description": "PREMIER VISA ANNIV FREE NIGHT UP TO 25K POINTS",
                        "type": {
                          "__typename": "Lookup",
                          "code": "RWD EVENT",
                          "description": "Rewards"
                        },
                        "properties": [],
                        "actions": [
                          {
                            "__typename": "LoyaltyAccountAction",
                            "type": {
                              "__typename": "Lookup",
                              "code": "canceled",
                              "description": "Canceled"
                            },
                            "actionDate": "2025-03-13",
                            "totalEarning": 0
                          }
                        ],
                        "partner": null,
                        "baseEarning": 0,
                        "eliteEarning": 0,
                        "extraEarning": 0,
                        "totalEarning": 0,
                        "isQualifyingActivity": false,
                        "currency": {
                          "__typename": "Lookup",
                          "code": "HP",
                          "description": "points"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyAccountActivityEdge",
                      "node": {
                        "__typename": "LoyaltyAccountActivity",
                        "postDate": "2025-03-13",
                        "startDate": "2025-03-13",
                        "endDate": null,
                        "description": "PREMIER VISA ANNIV FREE NIGHT UP TO 25K POINTS",
                        "type": {
                          "__typename": "Lookup",
                          "code": "RWD EVENT",
                          "description": "Rewards"
                        },
                        "properties": [],
                        "actions": [
                          {
                            "__typename": "LoyaltyAccountAction",
                            "type": {
                              "__typename": "Lookup",
                              "code": "canceled",
                              "description": "Canceled"
                            },
                            "actionDate": "2025-03-13",
                            "totalEarning": 0
                          }
                        ],
                        "partner": null,
                        "baseEarning": 0,
                        "eliteEarning": 0,
                        "extraEarning": 0,
                        "totalEarning": 0,
                        "isQualifyingActivity": false,
                        "currency": {
                          "__typename": "Lookup",
                          "code": "HP",
                          "description": "points"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyAccountActivityEdge",
                      "node": {
                        "__typename": "LoyaltyAccountActivity",
                        "postDate": "2025-03-13",
                        "startDate": "2025-03-13",
                        "endDate": null,
                        "description": "PREMIER VISA ANNIV FREE NIGHT UP TO 25K POINTS",
                        "type": {
                          "__typename": "Lookup",
                          "code": "RWD EVENT",
                          "description": "Rewards"
                        },
                        "properties": [],
                        "actions": [
                          {
                            "__typename": "LoyaltyAccountAction",
                            "type": {
                              "__typename": "Lookup",
                              "code": "canceled",
                              "description": "Canceled"
                            },
                            "actionDate": "2025-03-13",
                            "totalEarning": 0
                          }
                        ],
                        "partner": null,
                        "baseEarning": 0,
                        "eliteEarning": 0,
                        "extraEarning": 0,
                        "totalEarning": 0,
                        "isQualifyingActivity": false,
                        "currency": {
                          "__typename": "Lookup",
                          "code": "HP",
                          "description": "points"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyAccountActivityEdge",
                      "node": {
                        "__typename": "LoyaltyAccountActivity",
                        "postDate": "2025-03-12",
                        "startDate": "2025-03-12",
                        "endDate": null,
                        "description": "ADJUSTMENT - POSITIVE",
                        "type": {
                          "__typename": "Lookup",
                          "code": "BONUS",
                          "description": "Bonus"
                        },
                        "properties": [],
                        "actions": [
                          {
                            "__typename": "LoyaltyAccountAction",
                            "type": {
                              "__typename": "Lookup",
                              "code": "canceled",
                              "description": "Canceled"
                            },
                            "actionDate": "2025-03-12",
                            "totalEarning": 250000
                          }
                        ],
                        "partner": null,
                        "baseEarning": 0,
                        "eliteEarning": 0,
                        "extraEarning": 250000,
                        "totalEarning": 250000,
                        "isQualifyingActivity": false,
                        "currency": {
                          "__typename": "Lookup",
                          "code": "HP",
                          "description": "points"
                        }
                      }
                    }
                  ],
                  "total": 14
                },
                "rewardsSummary": {
                  "__typename": "RewardsSummary",
                  "monthly": [
                    {
                      "__typename": "LoyaltyMonthlyPointsBalance",
                      "startDate": "2025-05-01",
                      "endDate": "2025-05-16",
                      "pointsEarned": 16082,
                      "previousPointsBalance": 272613,
                      "endingPointsBalance": 288695
                    },
                    {
                      "__typename": "LoyaltyMonthlyPointsBalance",
                      "startDate": "2025-04-01",
                      "endDate": "2025-04-30",
                      "pointsEarned": 10307,
                      "previousPointsBalance": 262306,
                      "endingPointsBalance": 272613
                    },
                    {
                      "__typename": "LoyaltyMonthlyPointsBalance",
                      "startDate": "2025-03-01",
                      "endDate": "2025-03-31",
                      "pointsEarned": 250000,
                      "previousPointsBalance": 12306,
                      "endingPointsBalance": 262306
                    },
                    {
                      "__typename": "LoyaltyMonthlyPointsBalance",
                      "startDate": "2025-02-01",
                      "endDate": "2025-02-28",
                      "pointsEarned": 0,
                      "previousPointsBalance": 12306,
                      "endingPointsBalance": 12306
                    },
                    {
                      "__typename": "LoyaltyMonthlyPointsBalance",
                      "startDate": "2025-01-01",
                      "endDate": "2025-01-31",
                      "pointsEarned": 0,
                      "previousPointsBalance": 12306,
                      "endingPointsBalance": 12306
                    },
                    {
                      "__typename": "LoyaltyMonthlyPointsBalance",
                      "startDate": "2024-12-01",
                      "endDate": "2024-12-31",
                      "pointsEarned": 0,
                      "previousPointsBalance": 12306,
                      "endingPointsBalance": 12306
                    },
                    {
                      "__typename": "LoyaltyMonthlyPointsBalance",
                      "startDate": "2024-11-01",
                      "endDate": "2024-11-30",
                      "pointsEarned": 0,
                      "previousPointsBalance": 12306,
                      "endingPointsBalance": 12306
                    },
                    {
                      "__typename": "LoyaltyMonthlyPointsBalance",
                      "startDate": "2024-10-01",
                      "endDate": "2024-10-31",
                      "pointsEarned": 0,
                      "previousPointsBalance": 12306,
                      "endingPointsBalance": 12306
                    },
                    {
                      "__typename": "LoyaltyMonthlyPointsBalance",
                      "startDate": "2024-09-01",
                      "endDate": "2024-09-30",
                      "pointsEarned": 0,
                      "previousPointsBalance": 12306,
                      "endingPointsBalance": 12306
                    },
                    {
                      "__typename": "LoyaltyMonthlyPointsBalance",
                      "startDate": "2024-08-01",
                      "endDate": "2024-08-31",
                      "pointsEarned": 0,
                      "previousPointsBalance": 12306,
                      "endingPointsBalance": 12306
                    },
                    {
                      "__typename": "LoyaltyMonthlyPointsBalance",
                      "startDate": "2024-07-01",
                      "endDate": "2024-07-31",
                      "pointsEarned": 0,
                      "previousPointsBalance": 12306,
                      "endingPointsBalance": 12306
                    },
                    {
                      "__typename": "LoyaltyMonthlyPointsBalance",
                      "startDate": "2024-06-01",
                      "endDate": "2024-06-30",
                      "pointsEarned": 0,
                      "previousPointsBalance": 12306,
                      "endingPointsBalance": 12306
                    }
                  ],
                  "yearly": [
                    {
                      "__typename": "RewardYearlySummary",
                      "totalNights": 4
                    }
                  ]
                }
              }
            }
          }
        }
        """
    }
}
