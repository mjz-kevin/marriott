//
//  MockMemberProfile.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/2/25.
//
import UXL

struct MockMemberProfile: UXLMockable {
    typealias Query = LoyaltyUXLGraph.IOSChinaGuestProfileQuery
    
    static var mockResultString: String {
        ambassadorProfileMock
    }
    
    static var memberResultString: String {
        #"""
        {
          "data": {
            "customer": {
              "__typename": "Customer",
              "mfaOptIn": false,
              "revisionToken": "UlNWUEY9NSxQUlNOTD03LFJFVkVOVUU9MCxSQUNDVD0wLFBIT05FPTIsRUxJVEVOSUdIVFM9MCxNUktUPTAsTEVWRUw9MSxFTUFJTD05LENVUlI9MCxOQU1FPTIsQUREUj05LEFTU09DPTAsUlBQR009MSxFWFBJUj0wLERVQUxDVVJSPTAsQUZGST0wLEVMTklHSFQ9MCxOSUdIVFM9MCxSRVFTVD0wLENNTU5PMj0zNg==",
              "loyaltyInformation": {
                "__typename": "LoyaltyInformation",
                "nightlyUpgradeAwards": {
                  "__typename": "NightlyUpgradeAwards",
                  "available": {
                    "__typename": "NightlyUpgradeAward",
                    "details": []
                  }
                },
                "certificates": {
                  "__typename": "LoyaltyCertificateConnection",
                  "edges": [],
                  "total": null
                },
                "customerId": "896B6B17BC863871AC7FB434B4334D5D6.U1",
                "rewards": {
                  "__typename": "Rewards",
                  "achieveLevelReasonCode": null,
                  "number": "558456812",
                  "lifetimePoints": null,
                  "currentPointBalance": 0,
                  "currentPointsBalanceDistribution": null,
                  "currency": {
                    "__typename": "Lookup",
                    "code": "HP",
                    "description": "points"
                  },
                  "programs": [
                    {
                      "__typename": "RewardProgramType",
                      "code": "HGA",
                      "description": "Marriott Bonvoy"
                    }
                  ],
                  "encryptedNumber": null,
                  "level": {
                    "__typename": "Lookup",
                    "code": "R",
                    "description": "Basic"
                  },
                  "levelType": {
                    "__typename": "Lookup",
                    "code": "MRD",
                    "description": "Member"
                  },
                  "nextLevel": {
                    "__typename": "Lookup",
                    "code": "S",
                    "description": "Silver"
                  },
                  "nextLevelType": {
                    "__typename": "Lookup",
                    "code": "SAC",
                    "description": "Silver Elite"
                  },
                  "totalRevenue": null,
                  "otpOverride": null,
                  "partners": [],
                  "enrollmentDate": "2024-07-09",
                  "eliteLifetimeLevel": null,
                  "datePointsExpire": "2026-07-09",
                  "lastQualifyingActivityDate": "2024-03-01",
                  "eliteLifetimeNights": 0,
                  "eliteNightsToAchieveNext": 10,
                  "eliteNightsToRenewCurrent": 0,
                  "fiveStar": null,
                  "vistanaPointsExpired": null,
                  "isExempt": false,
                  "eliteTenure": null,
                  "ambassadorInfo": null
                },
                "suiteNightAwards": {
                  "__typename": "SuiteNightAwards",
                  "total": 0,
                  "used": 0,
                  "forfeit": 0,
                  "available": {
                    "__typename": "SuiteNightAward",
                    "count": 0,
                    "details": []
                  },
                  "expired": {
                    "__typename": "SuiteNightAward",
                    "count": 0,
                    "details": []
                  },
                  "guaranteed": 0,
                  "requested": 0
                },
                "promotions": {
                  "__typename": "LoyaltyPromotionConnection",
                  "edges": [
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 1,
                        "hurdleAchieved": 0,
                        "id": "VV12",
                        "isPropertyPromotion": null,
                        "name": "VV12-Promotion 2025",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "VV12A",
                            "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "stays",
                                "label": null,
                                "description": "STAYS NEEDED",
                                "enumCode": null
                              },
                              "maximumHurdle": 1,
                              "startDate": "2025-04-01",
                              "endDate": "2026-11-24"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "VV12",
                              "offerId": "VV12A",
                              "name": "",
                              "descriptions": []
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 8600,
                        "state": {
                          "__typename": "Lookup",
                          "code": "U",
                          "description": "Unregistered"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 1,
                        "hurdleAchieved": 0,
                        "id": "HE24",
                        "isPropertyPromotion": null,
                        "name": "Q1 GLOBAL PROMOTION 2024",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "HE24A",
                            "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "nights",
                                "label": null,
                                "description": "Identifies a Night Based Promotion",
                                "enumCode": null
                              },
                              "maximumHurdle": 76,
                              "startDate": "2024-02-07",
                              "endDate": "2025-12-31"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "HE24",
                              "offerId": "HE24A",
                              "name": "",
                              "descriptions": [
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "details",
                                  "value": "<ul>\r\n<li><strong>Register now,</strong> then earn from February 13 through April 29, 2024. Registration ends April 15, 2024.</li>\r\n<li><strong>Earn</strong> 1,000 bonus points and 1 bonus Elite Night Credit on each eligible paid night with no earning limits.</li>\r\n<li><strong>Say yes</strong> to higher Elite status and exclusive benefits faster with bonus Elite Night Credits.</li>\r\n<li><strong>Redeem</strong> your bonus points for free nights at extraordinary hotels. Plus, points give you access to unrivaled Marriott Bonvoy Moments™ experiences, room upgrades, and so much more.</li>\r\n</ul>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "max",
                                  "value": "Bonus Points and Bonus Elite Night Credits"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "additional.details",
                                  "value": "<p><strong> Discover over 30 hotel brands and thousands of global destinations with Marriott Bonvoy®.</strong></p>\r\n<p>&nbsp;</p>\r\n<p><img alt=\"Marriott Bonvoy Participating Hotel Brands\" src=\"https://www.marriott.com/Images/Rewards/promotions/EB22/4_Tiers_Brand_Ribbon-EN.png\" style=\"max-width: 100.0%;\"></p>\r\n<p>&nbsp;</p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "short",
                                  "value": "<p><strong>Bonus Points? Higher Elite Status? 1,000 Times. Yes.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "tc",
                                  "value": "<p>Registration of your Marriott Bonvoy® Account is required. Marriott Bonvoy members who register for this promotion by April 15, 2024, will earn 1,000 bonus Points per eligible paid night, plus one bonus Elite Night Credit per eligible paid night, during the 76-night promotion earning period. The promotion earning period is for eligible paid nights completed between February 13, 2024, and April 29, 2024, at participating Marriott Bonvoy properties. Only eligible paid stays completed after registration and during the promotion earning period will qualify toward the promotion. Please note that a hotel must participate in Marriott Bonvoy at the time of the stay to qualify as a stay night under the promotion terms. Award redemption stay nights, including Cash + Points Awards, Free Night Awards, or a Points redemption, are not eligible for the promotion. Rates available through most third-party online retailers and select travel agency rates do not qualify for this promotion (“<a href=\"/loyalty/terms/default.mi#qualifyingratespolicy\">Non-Qualifying Rate</a>”). Stays at The Ritz-Carlton Yacht Collection, Homes &amp; Villas by Marriott Bonvoy®, Marriott Executive Apartments®, and owner-occupied weeks at Marriott Vacation Club®, Grand Residences by Marriott®, Marriott Grand Residence Club®, Sheraton Vacation Club®, Westin Vacation Club®, The Ritz-Carlton Club®, St. Regis Residence Club® and Luxury Collection Residence Club, are not eligible for bonus Points or bonus Elite Night Credits for this promotion. Only one room at one property per night is counted toward a member’s eligible paid nights for the promotion. The 1,000 bonus Points per eligible paid night and one bonus Elite Night Credit per eligible paid night will be awarded to the member’s Account within 7 business days after checkout and will post with the stay. Elite Night Credits will count only toward the status year in which they are posted. A member who elects to earn Miles is not eligible for this promotion. For a list of current participating Marriott Bonvoy properties, visit <span style=\"word-wrap: break-word;\"><a href=\"/loyalty/earn/hotels.mi\">www.marriott.com/loyalty/earn/hotels.mi</a></span>. All Marriott Bonvoy terms and conditions apply. See <span style=\"word-wrap: break-word;\"><a href=\"/loyalty/terms/default.mi\">www.marriott.com/loyalty/terms/default.mi</a></span> for more information. Visit <span style=\"word-wrap: break-word;\"><a href=\"https://www.marriottbonvoy.com/1000timesyes\">www.marriottbonvoy.com/1000timesyes</a></span> or call 888-MARRIOTT (888-627-7468) for complete details.</p>"
                                }
                              ]
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 4595,
                        "state": {
                          "__typename": "Lookup",
                          "code": "U",
                          "description": "Unregistered"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 1,
                        "hurdleAchieved": 0,
                        "id": "FT25",
                        "isPropertyPromotion": null,
                        "name": "Q1 GLOBAL PROMOTION 2025",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [
                          {
                            "__typename": "LoyaltyPromotionEarning",
                            "description": "Rewards Points"
                          },
                          {
                            "__typename": "LoyaltyPromotionEarning",
                            "description": "Bonus Elite Nights"
                          }
                        ],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "FT25A",
                            "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "nights",
                                "label": null,
                                "description": "Identifies a Night Based Promotion",
                                "enumCode": null
                              },
                              "maximumHurdle": 77,
                              "startDate": "2024-09-01",
                              "endDate": "2025-04-28"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "FT25",
                              "offerId": "FT25A",
                              "name": "",
                              "descriptions": [
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "details",
                                  "value": "<ul>\r\n<li><strong>Get</strong> 1,000 bonus points and 1 bonus Elite Night Credit each night.</li>\r\n<li><strong>Register</strong> now through April 14.</li>\r\n<li><strong>Earn</strong> on stays from February 11 through April 28.</li>\r\n<li><strong>Enjoy</strong> more elevated benefits at extraordinary hotels worldwide with bonus Elite Night Credits.</li>\r\n<li><strong>Redeem</strong> bonus points for free nights, unrivaled Marriott Bonvoy Moments™ experiences, room upgrades, and more.</li>\r\n</ul>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "max",
                                  "value": "Unlimited Bonus Points and Elite Night Credits"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "additional.details",
                                  "value": "<p><strong>Discover more: Explore extraordinary brands worldwide.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "short",
                                  "value": "<p><strong>Fast-Track Your Status. Plus, Bonus Points Each Night.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "tc",
                                  "value": "<p>Registration of your Marriott Bonvoy® Account is required. Marriott Bonvoy members who register for this promotion by April 14, 2025, will earn 1,000 bonus Points per eligible paid night, plus one bonus Elite Night Credit per eligible paid night, during the 77-night promotion earning period. The promotion earning period is for eligible paid nights completed between February 11, 2025, and April 28, 2025, and is only for stays booked through Marriott Channels and other Qualifying Channels which include, but are not limited to: Marriott Websites, the Mobile Apps, Participating Properties, and the Customer Engagement Centers. Please note that a hotel must participate in Marriott Bonvoy at the time of the stay to qualify as a night under the promotion terms. Further participation information can be found <a href=\"https://help.marriott.com/s/article/Article-37333\" title=\"https://help.marriott.com/s/article/Article-37333\" target=\"_blank\">here <img src=\"https://www.marriott.com/Images/HWS_Redesign/external_icon.gif\" alt=\"Opens in a new browser window\"></a>. There is no limit to the number of completed eligible paid nights a Member can earn bonus Points and bonus Elite Night Credit on during the promotion earning period. Only eligible paid nights completed after promotion registration and during the promotion earning period will qualify for any bonus Points and bonus Elite Night Credits earned with this promotion. Eligible paid nights at Homes &amp; Villas by Marriott Bonvoy are eligible for promotional credit. For eligible paid nights at Homes &amp; Villas by Marriott Bonvoy, these bonus Points and bonus Elite Night Credits will be posted up to 6 weeks after the promotion earning period ends. Award redemption stay nights, including Cash + Points Awards, Free Night Awards, or a Points redemption, are not eligible for the promotion. Rates available through most third-party online retailers and select travel agency rates do not qualify for this promotion (&quot;<a href=\"/loyalty/terms/default.mi#earn\">Non-Qualifying Rate</a>&quot;). Nights at BVLGARI, The Ritz-Carlton Yacht Collection, Marriott Executive Apartments®, and owner-occupied weeks at Marriott Vacation Club®, Grand Residences by Marriott®, Marriott Grand Residence Club, Sheraton Vacation Club, Westin Vacation Club, The Ritz-Carlton Club, The St. Regis Residence Club, and The Luxury Collection Residence Club, are not eligible for bonus Points or bonus Elite Night Credits for this promotion. Only one room at one property per night is counted toward a member’s eligible paid nights for the promotion. The 1,000 bonus Points and one bonus Elite Night Credit per eligible paid night will be awarded to the member’s Account within 10 business days after checkout and will post with the stay. Elite Night Credits will count only toward the status year in which they are posted. A Member who elects to earn Miles is not eligible for this promotion. Employees of Marriott International, Inc. and its subsidiaries and all other associates working at Marriott franchised, owned, leased, and managed locations are eligible to participate in the promotion and earn bonus Points and bonus Elite Night Credit on eligible paid nights. Marriott reserves the right, in its sole discretion, to prevent, cancel, reconcile, or otherwise refuse to honor any transaction related to the promotion if Marriott suspects there has been fraudulent activity related to the transaction. For a list of current Marriott Bonvoy Participating Properties, visit <a href=\"/loyalty/earn/hotels.mi\" title=\"/loyalty/earn/hotels.mi\">Marriott Bonvoy</a>. All Marriott Bonvoy terms and conditions apply. See <a href=\"/loyalty/terms/default.mi\" title=\"/loyalty/terms/default.mi\">Terms &amp; Conditions</a> for more information. Visit the <a href=\"https://www.marriottbonvoy.com/FastTrack\" title=\"https://www.marriottbonvoy.com/FastTrack\">Fast Track Status </a>or call 888-MARRIOTT (888-627-7468) for complete details.</p>"
                                }
                              ]
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 4594,
                        "state": {
                          "__typename": "Lookup",
                          "code": "U",
                          "description": "Unregistered"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 30,
                        "hurdleAchieved": 0,
                        "id": "PRAP",
                        "isPropertyPromotion": null,
                        "name": "PRA TASTE OF PLAT 2012",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [
                          {
                            "__typename": "LoyaltyPromotionEarning",
                            "description": "Taste of Elite Platinum"
                          }
                        ],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "PRAPA",
                            "name": "TASTE/ELITE PLAT",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "nights",
                                "label": null,
                                "description": "Identifies a Night Based Promotion",
                                "enumCode": null
                              },
                              "maximumHurdle": 30,
                              "startDate": "2012-08-01",
                              "endDate": "2050-01-01"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "PRAP",
                              "offerId": "PRAPA",
                              "name": "",
                              "descriptions": []
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 4044,
                        "state": {
                          "__typename": "Lookup",
                          "code": "U",
                          "description": "Unregistered"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 1,
                        "hurdleAchieved": 0,
                        "id": "SN24",
                        "isPropertyPromotion": null,
                        "name": "Q3 2024 GLOBAL PROMOTION",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [
                          {
                            "__typename": "LoyaltyPromotionEarning",
                            "description": "Rewards Points"
                          }
                        ],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "SN24A",
                            "name": "EARN 2000 POINTS FROM 1ST STAY WITH 2NTS",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "stays",
                                "label": null,
                                "description": "STAYS NEEDED",
                                "enumCode": null
                              },
                              "maximumHurdle": 1,
                              "startDate": "2024-04-01",
                              "endDate": "2026-11-26"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "SN24",
                              "offerId": "SN24A",
                              "name": "",
                              "descriptions": [
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "details",
                                  "value": "<ul>\r\n<li><strong>Get</strong> 2,000 bonus points on each stay of 2 or more nights.</li>\r\n<li><strong>Plus,</strong> earn an additional 2,000 bonus points on each stay of 2 or more nights at MGM Collection with Marriott Bonvoy® destinations.&nbsp;<br>\r\n</li>\r\n<li><strong>Register</strong> now through November 12, 2024.&nbsp;<br>\r\n</li>\r\n<li><strong>Earn</strong> on stays from September 10 through November 26, 2024.</li>\r\n<li><strong>Redeem</strong> for unrivaled Marriott Bonvoy Moments™ experiences, free nights, room upgrades, and more.</li>\r\n</ul>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "max",
                                  "value": "Unlimited Bonus Points"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "additional.details",
                                  "value": "<p><strong>Discover more: Explore extraordinary brands worldwide.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "short",
                                  "value": "<p><strong>Second Night's the Charm.</strong><br>\r\n<strong>Earn up to 4,000 Bonus Points on Each Stay of 2+ Nights.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "tc",
                                  "value": "<p>Registration of your Marriott Bonvoy® Account is required. Marriott Bonvoy Members who register for this promotion by November 12, 2024, will earn 2,000 Marriott Bonvoy bonus Points on each post-registration paid stay of two or more nights at any participating Marriott Bonvoy property, resort, or destination, plus an additional 2,000 Marriott Bonvoy bonus Points on each eligible paid stay of two or more nights at MGM Collection with Marriott Bonvoy destinations (“<a href=\"/marriott-brands/mgm-collection/locations.mi\">MGM Collection</a>”), during the 77-night promotion earning period. To register for this promotion, visit <a href=\"https://marriottbonvoy.com/Earn2Ways\">Earn2Ways</a> or go to your Marriott Bonvoy account and visit the Promotions tab. The promotion earning period is for eligible paid nights completed between September 10, 2024, and November 26, 2024, and is only for stays booked through direct Marriott Bonvoy channels at properties participating in Marriott Bonvoy, including MGM Collection. There is no limit to the number of completed eligible stays of two or more nights a Member can earn bonus Points on during the promotion earning period. Only eligible paid stays completed after promotion&nbsp;registration and during the promotion earning period will qualify for any bonus Points earned with this promotion. Please note that a hotel must participate in Marriott Bonvoy at the time of the stay to qualify as a stay under the promotion terms. A “stay” is defined as consecutive nights spent at the same hotel, regardless of check-in/checkout activity on any Points-eligible rate (“<a href=\"/loyalty/terms/default.mi#qualifyingratespolicy\">Qualifying Rate</a>”). Award redemption stays, including Cash + Points Awards,&nbsp;Free Night Awards, or a Points redemption, are not eligible for the promotion. Rates available through most third-party online retailers and select travel agency rates do not qualify for this promotion (&quot;<a href=\"/loyalty/terms/default.mi#earn\">Non-Qualifying Rate</a>&quot;). Paid stays at Homes &amp; Villas by Marriott Bonvoy are eligible for promotional credit. Stays at BVLGARI, The Ritz-Carlton Yacht Collection, Marriott Executive Apartments®, and owner-occupied weeks at Marriott Vacation Club®, Grand Residences by Marriott®, Marriott Grand Residence Club, Sheraton Vacation Club, Westin Vacation Club, The Ritz-Carlton Club, The St. Regis Residence Club, and The Luxury Collection Residence Club, are not eligible for this promotion. Only one room at one property on each eligible paid stay is counted toward a Member’s eligible paid stay for the promotion. In most cases, stays are posted to the Member’s Account within 10 business days after checkout. After the completed stay posts, the 2,000 bonus Points on each eligible paid stay of two or more nights at participating properties in Marriott Bonvoy will generally be awarded to the Member’s Account within 5 business days. For paid stays at Homes &amp; Villas by Marriott Bonvoy, these bonus Points will be posted up to 6 weeks after the promotion earning period ends. The additional 2,000 bonus Points on each eligible paid stay of two or more nights at an MGM Collection destination, will also be awarded to the Member’s Account up to 6 weeks after the promotion’s earning period ends.&nbsp;A Member who elects to earn Miles is not eligible for this promotion. Employees of Marriott International, Inc. and its subsidiaries and all other associates working at Marriott franchised, owned, leased, and managed locations are eligible to participate in the promotion and earn bonus Points on eligible paid stays. At MGM Resort destinations, guests must be at least 21 years of age with valid government-issued photo identification to check in. For a list of current Marriott Bonvoy Participating Properties, visit <a href=\"/loyalty/earn/hotels.mi\">Marriott Bonvoy</a>. All Marriott Bonvoy terms and conditions apply. See <a href=\"/loyalty/terms/default.mi\">Terms &amp; Conditions</a> for more information. Visit <a href=\"https://marriottbonvoy.com/Earn2Ways\">Earn2Ways</a> or call 888-MARRIOTT (888-627-7468) for complete details.&nbsp;</p>"
                                }
                              ]
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 3549,
                        "state": {
                          "__typename": "Lookup",
                          "code": "RNP",
                          "description": "Registered No Progress"
                        }
                      }
                    }
                  ],
                  "total": 5
                },
                "rewardsSummary": {
                  "__typename": "RewardsSummary",
                  "yearly": [
                    {
                      "__typename": "RewardYearlySummary",
                      "nonStayNights": 0,
                      "nonStayNightsDetails": [
                        {
                          "__typename": "RewardYearlyNonStayNightDetail",
                          "code": "Promotion",
                          "description": "Promotional",
                          "subtotal": 0
                        },
                        {
                          "__typename": "RewardYearlyNonStayNightDetail",
                          "code": "Visa",
                          "description": "Marriott Rewards Credit Card",
                          "subtotal": 0
                        },
                        {
                          "__typename": "RewardYearlyNonStayNightDetail",
                          "code": "Rwd Event",
                          "description": "Rewarding Events",
                          "subtotal": 0
                        }
                      ],
                      "paidNights": 0,
                      "stayNights": 0,
                      "totalNights": 0,
                      "totalRevenue": null,
                      "redemptionNights": 0,
                      "year": 2025
                    }
                  ]
                },
                "programPartners": {
                  "__typename": "ProgramPartners",
                  "associations": null,
                  "coBrands": null,
                  "href": null,
                  "id": null,
                  "links": null,
                  "relationshipList": {
                    "__typename": "ProgramPartnerRelationshipList",
                    "relationships": []
                  }
                }
              },
              "profile": {
                "__typename": "CustomerProfile",
                "name": {
                  "__typename": "CustomerName",
                  "fullName": "BAIN KENNEDY",
                  "givenName": "BAIN",
                  "surname": "KENNEDY"
                },
                "localizedName": null,
                "localizedLanguage": null,
                "birthday": "02-10",
                "gender": null,
                "preferredLanguage": {
                  "__typename": "Lookup",
                  "code": "en",
                  "description": "English"
                }
              },
              "featuresByGroup": {
                "__typename": "CustomerFeatures",
                "ancillaryFeatures": null
              },
              "contactInformation": {
                "__typename": "CustomerContactInformation",
                "phones": [
                  {
                    "__typename": "CustomerPhone",
                    "country": {
                      "__typename": "Lookup",
                      "code": "US",
                      "description": "USA",
                      "enumCode": null,
                      "label": null
                    },
                    "type": {
                      "__typename": "Lookup",
                      "code": "HT",
                      "description": "Home",
                      "enumCode": null,
                      "label": null
                    },
                    "number": "8053763072"
                  },
                  {
                    "__typename": "CustomerPhone",
                    "country": {
                      "__typename": "Lookup",
                      "code": "US",
                      "description": "USA",
                      "enumCode": null,
                      "label": null
                    },
                    "type": {
                      "__typename": "Lookup",
                      "code": "MT",
                      "description": "Mobile",
                      "enumCode": null,
                      "label": null
                    },
                    "number": "8053311803"
                  }
                ],
                "emails": [
                  {
                    "__typename": "CustomerEmailAddress",
                    "address": "JMKEN093@MARRIOTT.COM",
                    "primary": true,
                    "suspendEmailCommunications": false
                  }
                ],
                "addresses": [
                  {
                    "__typename": "CustomerAddress",
                    "type": "HOME",
                    "primary": true,
                    "isMailable": true,
                    "address": {
                      "__typename": "CustomerAddressDetails",
                      "line1": "4282 VIA GABRIELLA",
                      "line2": null,
                      "city": "THOUSAND OAKS",
                      "stateProvince": "CA",
                      "country": {
                        "__typename": "Lookup",
                        "code": "US",
                        "description": "USA",
                        "enumCode": null,
                        "label": null
                      },
                      "postalCode": "91320"
                    }
                  }
                ]
              }
            }
          }
        }
        """#
    }
    
    static var titaniumResultString: String {
        #"""
        {
          "data": {
            "customer": {
              "__typename": "Customer",
              "mfaOptIn": false,
              "revisionToken": "UlNWUEY9NSxQUlNOTD03LFJFVkVOVUU9MCxSQUNDVD0wLFBIT05FPTIsRUxJVEVOSUdIVFM9MCxNUktUPTAsTEVWRUw9MSxFTUFJTD05LENVUlI9MCxOQU1FPTIsQUREUj05LEFTU09DPTAsUlBQR009MSxFWFBJUj0wLERVQUxDVVJSPTAsQUZGST0wLEVMTklHSFQ9MCxOSUdIVFM9MCxSRVFTVD0wLENNTU5PMj0zNg==",
              "loyaltyInformation": {
                "__typename": "LoyaltyInformation",
                "nightlyUpgradeAwards": {
                  "__typename": "NightlyUpgradeAwards",
                  "available": {
                    "__typename": "NightlyUpgradeAward",
                    "details": [
                      {
                        "__typename": "NightlyUpgradeAwardDetail",
                        "count": 10,
                        "expirationDate": "2025-12-31"
                      }
                    ]
                  }
                },
                "certificates": {
                  "__typename": "LoyaltyCertificateConnection",
                  "edges": [
                    {
                      "__typename": "LoyaltyCertificateEdge",
                      "node": {
                        "__typename": "LoyaltyCertificate",
                        "expirationDate": "2025-10-31",
                        "awardType": {
                          "__typename": "Lookup",
                          "description": "BAN Free Night Award 25k Pts",
                          "code": "BN25",
                          "label": null
                        },
                        "benefitKey": "52149358",
                        "certificateKey": "37711170",
                        "certificateNumber": "23794779",
                        "isCancellable": false,
                        "issueDate": "2024-10-31",
                        "numberOfNights": 1,
                        "points": 0,
                        "types": [
                          {
                            "__typename": "Lookup",
                            "code": "promotion",
                            "description": "Promotion",
                            "label": null
                          }
                        ]
                      }
                    },
                    {
                      "__typename": "LoyaltyCertificateEdge",
                      "node": {
                        "__typename": "LoyaltyCertificate",
                        "expirationDate": "2025-10-31",
                        "awardType": {
                          "__typename": "Lookup",
                          "description": "BAN Free Night Award 25k Pts",
                          "code": "BN25",
                          "label": null
                        },
                        "benefitKey": "52149746",
                        "certificateKey": "37686473",
                        "certificateNumber": "24787996",
                        "isCancellable": false,
                        "issueDate": "2024-10-31",
                        "numberOfNights": 1,
                        "points": 0,
                        "types": [
                          {
                            "__typename": "Lookup",
                            "code": "promotion",
                            "description": "Promotion",
                            "label": null
                          }
                        ]
                      }
                    },
                    {
                      "__typename": "LoyaltyCertificateEdge",
                      "node": {
                        "__typename": "LoyaltyCertificate",
                        "expirationDate": "2025-10-31",
                        "awardType": {
                          "__typename": "Lookup",
                          "description": "BAN Free Night Award 25k Pts",
                          "code": "BN25",
                          "label": null
                        },
                        "benefitKey": "52156227",
                        "certificateKey": "37677574",
                        "certificateNumber": "24561375",
                        "isCancellable": false,
                        "issueDate": "2024-10-31",
                        "numberOfNights": 1,
                        "points": 0,
                        "types": [
                          {
                            "__typename": "Lookup",
                            "code": "promotion",
                            "description": "Promotion",
                            "label": null
                          }
                        ]
                      }
                    },
                    {
                      "__typename": "LoyaltyCertificateEdge",
                      "node": {
                        "__typename": "LoyaltyCertificate",
                        "expirationDate": "2025-10-31",
                        "awardType": {
                          "__typename": "Lookup",
                          "description": "BAN Free Night Award 25k Pts",
                          "code": "BN25",
                          "label": null
                        },
                        "benefitKey": "52158871",
                        "certificateKey": "37665043",
                        "certificateNumber": "24482044",
                        "isCancellable": false,
                        "issueDate": "2024-10-31",
                        "numberOfNights": 1,
                        "points": 0,
                        "types": [
                          {
                            "__typename": "Lookup",
                            "code": "promotion",
                            "description": "Promotion",
                            "label": null
                          }
                        ]
                      }
                    },
                    {
                      "__typename": "LoyaltyCertificateEdge",
                      "node": {
                        "__typename": "LoyaltyCertificate",
                        "expirationDate": "2025-10-31",
                        "awardType": {
                          "__typename": "Lookup",
                          "description": "BAN Free Night Award 25k Pts",
                          "code": "BN25",
                          "label": null
                        },
                        "benefitKey": "52152708",
                        "certificateKey": "37613951",
                        "certificateNumber": "23435183",
                        "isCancellable": false,
                        "issueDate": "2024-10-31",
                        "numberOfNights": 1,
                        "points": 0,
                        "types": [
                          {
                            "__typename": "Lookup",
                            "code": "promotion",
                            "description": "Promotion",
                            "label": null
                          }
                        ]
                      }
                    }
                  ],
                  "total": 5
                },
                "customerId": "AC827F646DD75B0BF50DDD46BADF6F638.U1",
                "rewards": {
                  "__typename": "Rewards",
                  "achieveLevelReasonCode": "UP",
                  "number": "525860336",
                  "lifetimePoints": null,
                  "currentPointBalance": 99296909,
                  "currentPointsBalanceDistribution": null,
                  "currency": {
                    "__typename": "Lookup",
                    "code": "HP",
                    "description": "points"
                  },
                  "programs": [
                    {
                      "__typename": "RewardProgramType",
                      "code": "HGA",
                      "description": "Marriott Bonvoy"
                    }
                  ],
                  "encryptedNumber": null,
                  "level": {
                    "__typename": "Lookup",
                    "code": "P",
                    "description": "Platinum"
                  },
                  "levelType": {
                    "__typename": "Lookup",
                    "code": "PAC",
                    "description": "Platinum Elite"
                  },
                  "nextLevel": {
                    "__typename": "Lookup",
                    "code": "P",
                    "description": "Platinum"
                  },
                  "nextLevelType": {
                    "__typename": "Lookup",
                    "code": "PPC",
                    "description": "Titanium Elite"
                  },
                  "totalRevenue": 38773,
                  "otpOverride": null,
                  "partners": [],
                  "enrollmentDate": "2023-08-01",
                  "eliteLifetimeLevel": null,
                  "datePointsExpire": "2025-08-01",
                  "lastQualifyingActivityDate": "2024-03-01",
                  "eliteLifetimeNights": 18,
                  "eliteNightsToAchieveNext": 57,
                  "eliteNightsToRenewCurrent": 32,
                  "fiveStar": null,
                  "vistanaPointsExpired": null,
                  "isExempt": false,
                  "eliteTenure": {
                    "__typename": "RewardEliteTenure",
                    "details": [
                      {
                        "__typename": "RewardEliteLevelTenureType",
                        "years": 2,
                        "code": "elite-gold-tenure",
                        "description": "Elite Gold Tenure"
                      },
                      {
                        "__typename": "RewardEliteLevelTenureType",
                        "years": 1,
                        "code": "elite-platinum-tenure",
                        "description": "Elite Platinum Tenure"
                      },
                      {
                        "__typename": "RewardEliteLevelTenureType",
                        "years": 3,
                        "code": "elite-silver-tenure",
                        "description": "Elite Silver Tenure"
                      }
                    ]
                  }
                },
                "suiteNightAwards": {
                  "__typename": "SuiteNightAwards",
                  "total": 10,
                  "used": 0,
                  "forfeit": 0,
                  "available": {
                    "__typename": "SuiteNightAward",
                    "count": 10,
                    "details": [
                      {
                        "__typename": "SuiteNightAwardDetail",
                        "count": 10,
                        "issueDate": "2024-10-30",
                        "expirationDate": "2025-12-31"
                      }
                    ]
                  },
                  "expired": {
                    "__typename": "SuiteNightAward",
                    "count": 0,
                    "details": []
                  },
                  "guaranteed": 0,
                  "requested": 0
                },
                "promotions": {
                  "__typename": "LoyaltyPromotionConnection",
                  "edges": [
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 1,
                        "hurdleAchieved": 0,
                        "id": "VV12",
                        "isPropertyPromotion": null,
                        "name": "VV12-Promotion 2025",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "VV12A",
                            "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "stays",
                                "label": null,
                                "description": "STAYS NEEDED",
                                "enumCode": null
                              },
                              "maximumHurdle": 1,
                              "startDate": "2025-04-01",
                              "endDate": "2026-11-24"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "VV12",
                              "offerId": "VV12A",
                              "name": "",
                              "descriptions": []
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 8600,
                        "state": {
                          "__typename": "Lookup",
                          "code": "U",
                          "description": "Unregistered"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 1,
                        "hurdleAchieved": 0,
                        "id": "SN24",
                        "isPropertyPromotion": null,
                        "name": "Q3 2024 GLOBAL PROMOTION",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [
                          {
                            "__typename": "LoyaltyPromotionEarning",
                            "description": "Rewards Points"
                          }
                        ],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "SN24A",
                            "name": "EARN 2000 POINTS FROM 1ST STAY WITH 2NTS",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "stays",
                                "label": null,
                                "description": "STAYS NEEDED",
                                "enumCode": null
                              },
                              "maximumHurdle": 1,
                              "startDate": "2024-04-01",
                              "endDate": "2026-11-26"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "SN24",
                              "offerId": "SN24A",
                              "name": "",
                              "descriptions": [
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "details",
                                  "value": "<ul>\r\n<li><strong>Get</strong> 2,000 bonus points on each stay of 2 or more nights.</li>\r\n<li><strong>Plus,</strong> earn an additional 2,000 bonus points on each stay of 2 or more nights at MGM Collection with Marriott Bonvoy® destinations.&nbsp;<br>\r\n</li>\r\n<li><strong>Register</strong> now through November 12, 2024.&nbsp;<br>\r\n</li>\r\n<li><strong>Earn</strong> on stays from September 10 through November 26, 2024.</li>\r\n<li><strong>Redeem</strong> for unrivaled Marriott Bonvoy Moments™ experiences, free nights, room upgrades, and more.</li>\r\n</ul>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "max",
                                  "value": "Unlimited Bonus Points"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "additional.details",
                                  "value": "<p><strong>Discover more: Explore extraordinary brands worldwide.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "short",
                                  "value": "<p><strong>Second Night's the Charm.</strong><br>\r\n<strong>Earn up to 4,000 Bonus Points on Each Stay of 2+ Nights.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "tc",
                                  "value": "<p>Registration of your Marriott Bonvoy® Account is required. Marriott Bonvoy Members who register for this promotion by November 12, 2024, will earn 2,000 Marriott Bonvoy bonus Points on each post-registration paid stay of two or more nights at any participating Marriott Bonvoy property, resort, or destination, plus an additional 2,000 Marriott Bonvoy bonus Points on each eligible paid stay of two or more nights at MGM Collection with Marriott Bonvoy destinations (“<a href=\"/marriott-brands/mgm-collection/locations.mi\">MGM Collection</a>”), during the 77-night promotion earning period. To register for this promotion, visit <a href=\"https://marriottbonvoy.com/Earn2Ways\">Earn2Ways</a> or go to your Marriott Bonvoy account and visit the Promotions tab. The promotion earning period is for eligible paid nights completed between September 10, 2024, and November 26, 2024, and is only for stays booked through direct Marriott Bonvoy channels at properties participating in Marriott Bonvoy, including MGM Collection. There is no limit to the number of completed eligible stays of two or more nights a Member can earn bonus Points on during the promotion earning period. Only eligible paid stays completed after promotion&nbsp;registration and during the promotion earning period will qualify for any bonus Points earned with this promotion. Please note that a hotel must participate in Marriott Bonvoy at the time of the stay to qualify as a stay under the promotion terms. A “stay” is defined as consecutive nights spent at the same hotel, regardless of check-in/checkout activity on any Points-eligible rate (“<a href=\"/loyalty/terms/default.mi#qualifyingratespolicy\">Qualifying Rate</a>”). Award redemption stays, including Cash + Points Awards,&nbsp;Free Night Awards, or a Points redemption, are not eligible for the promotion. Rates available through most third-party online retailers and select travel agency rates do not qualify for this promotion (&quot;<a href=\"/loyalty/terms/default.mi#earn\">Non-Qualifying Rate</a>&quot;). Paid stays at Homes &amp; Villas by Marriott Bonvoy are eligible for promotional credit. Stays at BVLGARI, The Ritz-Carlton Yacht Collection, Marriott Executive Apartments®, and owner-occupied weeks at Marriott Vacation Club®, Grand Residences by Marriott®, Marriott Grand Residence Club, Sheraton Vacation Club, Westin Vacation Club, The Ritz-Carlton Club, The St. Regis Residence Club, and The Luxury Collection Residence Club, are not eligible for this promotion. Only one room at one property on each eligible paid stay is counted toward a Member’s eligible paid stay for the promotion. In most cases, stays are posted to the Member’s Account within 10 business days after checkout. After the completed stay posts, the 2,000 bonus Points on each eligible paid stay of two or more nights at participating properties in Marriott Bonvoy will generally be awarded to the Member’s Account within 5 business days. For paid stays at Homes &amp; Villas by Marriott Bonvoy, these bonus Points will be posted up to 6 weeks after the promotion earning period ends. The additional 2,000 bonus Points on each eligible paid stay of two or more nights at an MGM Collection destination, will also be awarded to the Member’s Account up to 6 weeks after the promotion’s earning period ends.&nbsp;A Member who elects to earn Miles is not eligible for this promotion. Employees of Marriott International, Inc. and its subsidiaries and all other associates working at Marriott franchised, owned, leased, and managed locations are eligible to participate in the promotion and earn bonus Points on eligible paid stays. At MGM Resort destinations, guests must be at least 21 years of age with valid government-issued photo identification to check in. For a list of current Marriott Bonvoy Participating Properties, visit <a href=\"/loyalty/earn/hotels.mi\">Marriott Bonvoy</a>. All Marriott Bonvoy terms and conditions apply. See <a href=\"/loyalty/terms/default.mi\">Terms &amp; Conditions</a> for more information. Visit <a href=\"https://marriottbonvoy.com/Earn2Ways\">Earn2Ways</a> or call 888-MARRIOTT (888-627-7468) for complete details.&nbsp;</p>"
                                }
                              ]
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 4596,
                        "state": {
                          "__typename": "Lookup",
                          "code": "U",
                          "description": "Unregistered"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 1,
                        "hurdleAchieved": 0,
                        "id": "HE24",
                        "isPropertyPromotion": null,
                        "name": "Q1 GLOBAL PROMOTION 2024",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "HE24A",
                            "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "nights",
                                "label": null,
                                "description": "Identifies a Night Based Promotion",
                                "enumCode": null
                              },
                              "maximumHurdle": 76,
                              "startDate": "2024-02-07",
                              "endDate": "2025-12-31"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "HE24",
                              "offerId": "HE24A",
                              "name": "",
                              "descriptions": [
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "details",
                                  "value": "<ul>\r\n<li><strong>Register now,</strong> then earn from February 13 through April 29, 2024. Registration ends April 15, 2024.</li>\r\n<li><strong>Earn</strong> 1,000 bonus points and 1 bonus Elite Night Credit on each eligible paid night with no earning limits.</li>\r\n<li><strong>Say yes</strong> to higher Elite status and exclusive benefits faster with bonus Elite Night Credits.</li>\r\n<li><strong>Redeem</strong> your bonus points for free nights at extraordinary hotels. Plus, points give you access to unrivaled Marriott Bonvoy Moments™ experiences, room upgrades, and so much more.</li>\r\n</ul>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "max",
                                  "value": "Bonus Points and Bonus Elite Night Credits"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "additional.details",
                                  "value": "<p><strong> Discover over 30 hotel brands and thousands of global destinations with Marriott Bonvoy®.</strong></p>\r\n<p>&nbsp;</p>\r\n<p><img alt=\"Marriott Bonvoy Participating Hotel Brands\" src=\"https://www.marriott.com/Images/Rewards/promotions/EB22/4_Tiers_Brand_Ribbon-EN.png\" style=\"max-width: 100.0%;\"></p>\r\n<p>&nbsp;</p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "short",
                                  "value": "<p><strong>Bonus Points? Higher Elite Status? 1,000 Times. Yes.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "tc",
                                  "value": "<p>Registration of your Marriott Bonvoy® Account is required. Marriott Bonvoy members who register for this promotion by April 15, 2024, will earn 1,000 bonus Points per eligible paid night, plus one bonus Elite Night Credit per eligible paid night, during the 76-night promotion earning period. The promotion earning period is for eligible paid nights completed between February 13, 2024, and April 29, 2024, at participating Marriott Bonvoy properties. Only eligible paid stays completed after registration and during the promotion earning period will qualify toward the promotion. Please note that a hotel must participate in Marriott Bonvoy at the time of the stay to qualify as a stay night under the promotion terms. Award redemption stay nights, including Cash + Points Awards, Free Night Awards, or a Points redemption, are not eligible for the promotion. Rates available through most third-party online retailers and select travel agency rates do not qualify for this promotion (“<a href=\"/loyalty/terms/default.mi#qualifyingratespolicy\">Non-Qualifying Rate</a>”). Stays at The Ritz-Carlton Yacht Collection, Homes &amp; Villas by Marriott Bonvoy®, Marriott Executive Apartments®, and owner-occupied weeks at Marriott Vacation Club®, Grand Residences by Marriott®, Marriott Grand Residence Club®, Sheraton Vacation Club®, Westin Vacation Club®, The Ritz-Carlton Club®, St. Regis Residence Club® and Luxury Collection Residence Club, are not eligible for bonus Points or bonus Elite Night Credits for this promotion. Only one room at one property per night is counted toward a member’s eligible paid nights for the promotion. The 1,000 bonus Points per eligible paid night and one bonus Elite Night Credit per eligible paid night will be awarded to the member’s Account within 7 business days after checkout and will post with the stay. Elite Night Credits will count only toward the status year in which they are posted. A member who elects to earn Miles is not eligible for this promotion. For a list of current participating Marriott Bonvoy properties, visit <span style=\"word-wrap: break-word;\"><a href=\"/loyalty/earn/hotels.mi\">www.marriott.com/loyalty/earn/hotels.mi</a></span>. All Marriott Bonvoy terms and conditions apply. See <span style=\"word-wrap: break-word;\"><a href=\"/loyalty/terms/default.mi\">www.marriott.com/loyalty/terms/default.mi</a></span> for more information. Visit <span style=\"word-wrap: break-word;\"><a href=\"https://www.marriottbonvoy.com/1000timesyes\">www.marriottbonvoy.com/1000timesyes</a></span> or call 888-MARRIOTT (888-627-7468) for complete details.</p>"
                                }
                              ]
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 4595,
                        "state": {
                          "__typename": "Lookup",
                          "code": "U",
                          "description": "Unregistered"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 30,
                        "hurdleAchieved": 0,
                        "id": "PRAP",
                        "isPropertyPromotion": null,
                        "name": "PRA TASTE OF PLAT 2012",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [
                          {
                            "__typename": "LoyaltyPromotionEarning",
                            "description": "Taste of Elite Platinum"
                          }
                        ],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "PRAPA",
                            "name": "TASTE/ELITE PLAT",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "nights",
                                "label": null,
                                "description": "Identifies a Night Based Promotion",
                                "enumCode": null
                              },
                              "maximumHurdle": 30,
                              "startDate": "2012-08-01",
                              "endDate": "2050-01-01"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "PRAP",
                              "offerId": "PRAPA",
                              "name": "",
                              "descriptions": []
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 4044,
                        "state": {
                          "__typename": "Lookup",
                          "code": "U",
                          "description": "Unregistered"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 3,
                        "hurdleAchieved": 2,
                        "id": "FT25",
                        "isPropertyPromotion": null,
                        "name": "Q1 GLOBAL PROMOTION 2025",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [
                          {
                            "__typename": "LoyaltyPromotionEarning",
                            "description": "Rewards Points"
                          },
                          {
                            "__typename": "LoyaltyPromotionEarning",
                            "description": "Bonus Elite Nights"
                          }
                        ],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "FT25A",
                            "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 03",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "nights",
                                "label": null,
                                "description": "Identifies a Night Based Promotion",
                                "enumCode": null
                              },
                              "maximumHurdle": 77,
                              "startDate": "2024-09-01",
                              "endDate": "2025-04-28"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "FT25",
                              "offerId": "FT25A",
                              "name": "",
                              "descriptions": [
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "details",
                                  "value": "<ul>\r\n<li><strong>Get</strong> 1,000 bonus points and 1 bonus Elite Night Credit each night.</li>\r\n<li><strong>Register</strong> now through April 14.</li>\r\n<li><strong>Earn</strong> on stays from February 11 through April 28.</li>\r\n<li><strong>Enjoy</strong> more elevated benefits at extraordinary hotels worldwide with bonus Elite Night Credits.</li>\r\n<li><strong>Redeem</strong> bonus points for free nights, unrivaled Marriott Bonvoy Moments™ experiences, room upgrades, and more.</li>\r\n</ul>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "max",
                                  "value": "Unlimited Bonus Points and Elite Night Credits"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "additional.details",
                                  "value": "<p><strong>Discover more: Explore extraordinary brands worldwide.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "short",
                                  "value": "<p><strong>Fast-Track Your Status. Plus, Bonus Points Each Night.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "tc",
                                  "value": "<p>Registration of your Marriott Bonvoy® Account is required. Marriott Bonvoy members who register for this promotion by April 14, 2025, will earn 1,000 bonus Points per eligible paid night, plus one bonus Elite Night Credit per eligible paid night, during the 77-night promotion earning period. The promotion earning period is for eligible paid nights completed between February 11, 2025, and April 28, 2025, and is only for stays booked through Marriott Channels and other Qualifying Channels which include, but are not limited to: Marriott Websites, the Mobile Apps, Participating Properties, and the Customer Engagement Centers. Please note that a hotel must participate in Marriott Bonvoy at the time of the stay to qualify as a night under the promotion terms. Further participation information can be found <a href=\"https://help.marriott.com/s/article/Article-37333\" title=\"https://help.marriott.com/s/article/Article-37333\" target=\"_blank\">here <img src=\"https://www.marriott.com/Images/HWS_Redesign/external_icon.gif\" alt=\"Opens in a new browser window\"></a>. There is no limit to the number of completed eligible paid nights a Member can earn bonus Points and bonus Elite Night Credit on during the promotion earning period. Only eligible paid nights completed after promotion registration and during the promotion earning period will qualify for any bonus Points and bonus Elite Night Credits earned with this promotion. Eligible paid nights at Homes &amp; Villas by Marriott Bonvoy are eligible for promotional credit. For eligible paid nights at Homes &amp; Villas by Marriott Bonvoy, these bonus Points and bonus Elite Night Credits will be posted up to 6 weeks after the promotion earning period ends. Award redemption stay nights, including Cash + Points Awards, Free Night Awards, or a Points redemption, are not eligible for the promotion. Rates available through most third-party online retailers and select travel agency rates do not qualify for this promotion (&quot;<a href=\"/loyalty/terms/default.mi#earn\">Non-Qualifying Rate</a>&quot;). Nights at BVLGARI, The Ritz-Carlton Yacht Collection, Marriott Executive Apartments®, and owner-occupied weeks at Marriott Vacation Club®, Grand Residences by Marriott®, Marriott Grand Residence Club, Sheraton Vacation Club, Westin Vacation Club, The Ritz-Carlton Club, The St. Regis Residence Club, and The Luxury Collection Residence Club, are not eligible for bonus Points or bonus Elite Night Credits for this promotion. Only one room at one property per night is counted toward a member’s eligible paid nights for the promotion. The 1,000 bonus Points and one bonus Elite Night Credit per eligible paid night will be awarded to the member’s Account within 10 business days after checkout and will post with the stay. Elite Night Credits will count only toward the status year in which they are posted. A Member who elects to earn Miles is not eligible for this promotion. Employees of Marriott International, Inc. and its subsidiaries and all other associates working at Marriott franchised, owned, leased, and managed locations are eligible to participate in the promotion and earn bonus Points and bonus Elite Night Credit on eligible paid nights. Marriott reserves the right, in its sole discretion, to prevent, cancel, reconcile, or otherwise refuse to honor any transaction related to the promotion if Marriott suspects there has been fraudulent activity related to the transaction. For a list of current Marriott Bonvoy Participating Properties, visit <a href=\"/loyalty/earn/hotels.mi\" title=\"/loyalty/earn/hotels.mi\">Marriott Bonvoy</a>. All Marriott Bonvoy terms and conditions apply. See <a href=\"/loyalty/terms/default.mi\" title=\"/loyalty/terms/default.mi\">Terms &amp; Conditions</a> for more information. Visit the <a href=\"https://www.marriottbonvoy.com/FastTrack\" title=\"https://www.marriottbonvoy.com/FastTrack\">Fast Track Status </a>or call 888-MARRIOTT (888-627-7468) for complete details.</p>"
                                }
                              ]
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 3547,
                        "state": {
                          "__typename": "Lookup",
                          "code": "RE",
                          "description": "Registered Some Earnings"
                        }
                      }
                    }
                  ],
                  "total": 5
                },
                "rewardsSummary": {
                  "__typename": "RewardsSummary",
                  "yearly": [
                    {
                      "__typename": "RewardYearlySummary",
                      "nonStayNights": 2,
                      "nonStayNightsDetails": [
                        {
                          "__typename": "RewardYearlyNonStayNightDetail",
                          "code": "Promotion",
                          "description": "Promotional",
                          "subtotal": 2
                        },
                        {
                          "__typename": "RewardYearlyNonStayNightDetail",
                          "code": "Visa",
                          "description": "Marriott Rewards Credit Card",
                          "subtotal": 0
                        },
                        {
                          "__typename": "RewardYearlyNonStayNightDetail",
                          "code": "Rwd Event",
                          "description": "Rewarding Events",
                          "subtotal": 0
                        }
                      ],
                      "paidNights": 5,
                      "stayNights": 16,
                      "totalNights": 18,
                      "totalRevenue": 38773,
                      "redemptionNights": 11,
                      "year": 2025
                    }
                  ]
                },
                "programPartners": {
                  "__typename": "ProgramPartners",
                  "associations": null,
                  "coBrands": null,
                  "href": null,
                  "id": null,
                  "links": null,
                  "relationshipList": {
                    "__typename": "ProgramPartnerRelationshipList",
                    "relationships": []
                  }
                }
              },
              "profile": {
                "__typename": "CustomerProfile",
                "name": {
                  "__typename": "CustomerName",
                  "fullName": "CYNTHIA STAFFORD",
                  "givenName": "CYNTHIA",
                  "surname": "STAFFORD"
                },
                "localizedName": null,
                "localizedLanguage": null,
                "birthday": "01-01",
                "gender": null,
                "preferredLanguage": {
                  "__typename": "Lookup",
                  "code": "en",
                  "description": "English"
                }
              },
                "featuresByGroup": {
                    "__typename": "CustomerFeatures",
                    "ancillaryFeatures": null
                },
              "contactInformation": {
                "__typename": "CustomerContactInformation",
                "phones": [
                  {
                    "__typename": "CustomerPhone",
                    "country": {
                      "__typename": "Lookup",
                      "code": "US",
                      "description": "USA",
                      "enumCode": null,
                      "label": null
                    },
                    "type": {
                      "__typename": "Lookup",
                      "code": "MT",
                      "description": "Mobile",
                      "enumCode": null,
                      "label": null
                    },
                    "number": "1234567890"
                  }
                ],
                "emails": [
                  {
                    "__typename": "CustomerEmailAddress",
                    "address": "CYNTHIA_S@YOPMAIL.COM",
                    "primary": true,
                    "suspendEmailCommunications": false
                  }
                ],
                "addresses": [
                  {
                    "__typename": "CustomerAddress",
                    "type": "HOME",
                    "primary": true,
                    "isMailable": true,
                    "address": {
                      "__typename": "CustomerAddressDetails",
                      "line1": "11 12TH STREET",
                      "line2": null,
                      "city": "NEW YORK",
                      "stateProvince": "NY",
                      "country": {
                        "__typename": "Lookup",
                        "code": "US",
                        "description": "USA",
                        "enumCode": null,
                        "label": null
                      },
                      "postalCode": "12361"
                    }
                  }
                ]
              }
            }
          }
        }
        """#
    }
    
    static var ambassadorProfileMock: String {
        #"""
        {
          "data": {
            "customer": {
              "__typename": "Customer",
              "mfaOptIn": false,
              "revisionToken": "UlNWUEY9NSxQUlNOTD03LFJFVkVOVUU9MCxSQUNDVD0wLFBIT05FPTIsRUxJVEVOSUdIVFM9MCxNUktUPTAsTEVWRUw9MSxFTUFJTD05LENVUlI9MCxOQU1FPTIsQUREUj05LEFTU09DPTAsUlBQR009MSxFWFBJUj0wLERVQUxDVVJSPTAsQUZGST0wLEVMTklHSFQ9MCxOSUdIVFM9MCxSRVFTVD0wLENNTU5PMj0zNg==",
              "loyaltyInformation": {
                "__typename": "LoyaltyInformation",
                "nightlyUpgradeAwards": {
                  "__typename": "NightlyUpgradeAwards",
                  "available": {
                    "__typename": "NightlyUpgradeAward",
                    "details": [
                      {
                        "__typename": "NightlyUpgradeAwardDetail",
                        "count": 10,
                        "expirationDate": "2025-12-31"
                      }
                    ]
                  }
                },
                "certificates": {
                  "__typename": "LoyaltyCertificateConnection",
                  "edges": [
                    {
                      "__typename": "LoyaltyCertificateEdge",
                      "node": {
                        "__typename": "LoyaltyCertificate",
                        "expirationDate": "2025-10-31",
                        "awardType": {
                          "__typename": "Lookup",
                          "description": "BAN Free Night Award 25k Pts",
                          "code": "BN25",
                          "label": null
                        },
                        "benefitKey": "52128978",
                        "certificateKey": "37704175",
                        "certificateNumber": "23794795",
                        "isCancellable": false,
                        "issueDate": "2024-10-31",
                        "numberOfNights": 1,
                        "points": 0,
                        "types": [
                          {
                            "__typename": "Lookup",
                            "code": "promotion",
                            "description": "Promotion",
                            "label": null
                          }
                        ]
                      }
                    },
                    {
                      "__typename": "LoyaltyCertificateEdge",
                      "node": {
                        "__typename": "LoyaltyCertificate",
                        "expirationDate": "2025-10-31",
                        "awardType": {
                          "__typename": "Lookup",
                          "description": "BAN Free Night Award 25k Pts",
                          "code": "BN25",
                          "label": null
                        },
                        "benefitKey": "52158113",
                        "certificateKey": "37693655",
                        "certificateNumber": "24871360",
                        "isCancellable": false,
                        "issueDate": "2024-10-31",
                        "numberOfNights": 1,
                        "points": 0,
                        "types": [
                          {
                            "__typename": "Lookup",
                            "code": "promotion",
                            "description": "Promotion",
                            "label": null
                          }
                        ]
                      }
                    },
                    {
                      "__typename": "LoyaltyCertificateEdge",
                      "node": {
                        "__typename": "LoyaltyCertificate",
                        "expirationDate": "2025-10-31",
                        "awardType": {
                          "__typename": "Lookup",
                          "description": "BAN Free Night Award 25k Pts",
                          "code": "BN25",
                          "label": null
                        },
                        "benefitKey": "52159905",
                        "certificateKey": "37686475",
                        "certificateNumber": "24788002",
                        "isCancellable": false,
                        "issueDate": "2024-10-31",
                        "numberOfNights": 1,
                        "points": 0,
                        "types": [
                          {
                            "__typename": "Lookup",
                            "code": "promotion",
                            "description": "Promotion",
                            "label": null
                          }
                        ]
                      }
                    },
                    {
                      "__typename": "LoyaltyCertificateEdge",
                      "node": {
                        "__typename": "LoyaltyCertificate",
                        "expirationDate": "2025-10-31",
                        "awardType": {
                          "__typename": "Lookup",
                          "description": "BAN Free Night Award 25k Pts",
                          "code": "BN25",
                          "label": null
                        },
                        "benefitKey": "52153970",
                        "certificateKey": "37670424",
                        "certificateNumber": "24346819",
                        "isCancellable": false,
                        "issueDate": "2024-10-31",
                        "numberOfNights": 1,
                        "points": 0,
                        "types": [
                          {
                            "__typename": "Lookup",
                            "code": "promotion",
                            "description": "Promotion",
                            "label": null
                          }
                        ]
                      }
                    }
                  ],
                  "total": 4
                },
                "customerId": "A704CE9086AF11B6720A682FF79E9D503.U1",
                "rewards": {
                  "__typename": "Rewards",
                  "achieveLevelReasonCode": "UP",
                  "number": "526964228",
                  "lifetimePoints": null,
                  "currentPointBalance": 99912237,
                  "currentPointsBalanceDistribution": null,
                  "currency": {
                    "__typename": "Lookup",
                    "code": "HP",
                    "description": "points"
                  },
                  "programs": [
                    {
                      "__typename": "RewardProgramType",
                      "code": "HGA",
                      "description": "Marriott Bonvoy"
                    }
                  ],
                  "encryptedNumber": null,
                  "level": {
                    "__typename": "Lookup",
                    "code": "P",
                    "description": "Platinum"
                  },
                  "levelType": {
                    "__typename": "Lookup",
                    "code": "PFR",
                    "description": "Ambassador Elite"
                  },
                  "nextLevel": null,
                  "nextLevelType": null,
                  "totalRevenue": 5392,
                  "otpOverride": null,
                  "partners": [],
                  "enrollmentDate": "2023-07-03",
                  "eliteLifetimeLevel": null,
                  "datePointsExpire": "2025-07-03",
                  "lastQualifyingActivityDate": "2024-03-01",
                  "eliteLifetimeNights": 89,
                  "eliteNightsToAchieveNext": 0,
                  "eliteNightsToRenewCurrent": 12,
                  "fiveStar": null,
                  "vistanaPointsExpired": null,
                  "isExempt": false,
                  "eliteTenure": {
                    "__typename": "RewardEliteTenure",
                    "details": [
                      {
                        "__typename": "RewardEliteLevelTenureType",
                        "years": 1,
                        "code": "elite-gold-tenure",
                        "description": "Elite Gold Tenure"
                      },
                      {
                        "__typename": "RewardEliteLevelTenureType",
                        "years": 1,
                        "code": "elite-platinum-tenure",
                        "description": "Elite Platinum Tenure"
                      },
                      {
                        "__typename": "RewardEliteLevelTenureType",
                        "years": 1,
                        "code": "elite-silver-tenure",
                        "description": "Elite Silver Tenure"
                      }
                    ]
                  },
                  "ambassadorInfo": null
                },
                "suiteNightAwards": {
                  "__typename": "SuiteNightAwards",
                  "total": 10,
                  "used": 0,
                  "forfeit": 0,
                  "available": {
                    "__typename": "SuiteNightAward",
                    "count": 10,
                    "details": [
                      {
                        "__typename": "SuiteNightAwardDetail",
                        "count": 10,
                        "issueDate": "2024-10-30",
                        "expirationDate": "2025-12-31"
                      }
                    ]
                  },
                  "expired": {
                    "__typename": "SuiteNightAward",
                    "count": 0,
                    "details": []
                  },
                  "guaranteed": 0,
                  "requested": 0
                },
                "promotions": {
                  "__typename": "LoyaltyPromotionConnection",
                  "edges": [
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 1,
                        "hurdleAchieved": 0,
                        "id": "VV12",
                        "isPropertyPromotion": null,
                        "name": "VV12-Promotion 2025",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "VV12A",
                            "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "stays",
                                "label": null,
                                "description": "STAYS NEEDED",
                                "enumCode": null
                              },
                              "maximumHurdle": 1,
                              "startDate": "2025-04-01",
                              "endDate": "2026-11-24"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "VV12",
                              "offerId": "VV12A",
                              "name": "",
                              "descriptions": []
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 8600,
                        "state": {
                          "__typename": "Lookup",
                          "code": "U",
                          "description": "Unregistered"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 1,
                        "hurdleAchieved": 0,
                        "id": "HE24",
                        "isPropertyPromotion": null,
                        "name": "Q1 GLOBAL PROMOTION 2024",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "HE24A",
                            "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "nights",
                                "label": null,
                                "description": "Identifies a Night Based Promotion",
                                "enumCode": null
                              },
                              "maximumHurdle": 76,
                              "startDate": "2024-02-07",
                              "endDate": "2025-12-31"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "HE24",
                              "offerId": "HE24A",
                              "name": "",
                              "descriptions": [
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "details",
                                  "value": "<ul>\r\n<li><strong>Register now,</strong> then earn from February 13 through April 29, 2024. Registration ends April 15, 2024.</li>\r\n<li><strong>Earn</strong> 1,000 bonus points and 1 bonus Elite Night Credit on each eligible paid night with no earning limits.</li>\r\n<li><strong>Say yes</strong> to higher Elite status and exclusive benefits faster with bonus Elite Night Credits.</li>\r\n<li><strong>Redeem</strong> your bonus points for free nights at extraordinary hotels. Plus, points give you access to unrivaled Marriott Bonvoy Moments™ experiences, room upgrades, and so much more.</li>\r\n</ul>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "max",
                                  "value": "Bonus Points and Bonus Elite Night Credits"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "additional.details",
                                  "value": "<p><strong> Discover over 30 hotel brands and thousands of global destinations with Marriott Bonvoy®.</strong></p>\r\n<p>&nbsp;</p>\r\n<p><img alt=\"Marriott Bonvoy Participating Hotel Brands\" src=\"https://www.marriott.com/Images/Rewards/promotions/EB22/4_Tiers_Brand_Ribbon-EN.png\" style=\"max-width: 100.0%;\"></p>\r\n<p>&nbsp;</p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "short",
                                  "value": "<p><strong>Bonus Points? Higher Elite Status? 1,000 Times. Yes.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "tc",
                                  "value": "<p>Registration of your Marriott Bonvoy® Account is required. Marriott Bonvoy members who register for this promotion by April 15, 2024, will earn 1,000 bonus Points per eligible paid night, plus one bonus Elite Night Credit per eligible paid night, during the 76-night promotion earning period. The promotion earning period is for eligible paid nights completed between February 13, 2024, and April 29, 2024, at participating Marriott Bonvoy properties. Only eligible paid stays completed after registration and during the promotion earning period will qualify toward the promotion. Please note that a hotel must participate in Marriott Bonvoy at the time of the stay to qualify as a stay night under the promotion terms. Award redemption stay nights, including Cash + Points Awards, Free Night Awards, or a Points redemption, are not eligible for the promotion. Rates available through most third-party online retailers and select travel agency rates do not qualify for this promotion (“<a href=\"/loyalty/terms/default.mi#qualifyingratespolicy\">Non-Qualifying Rate</a>”). Stays at The Ritz-Carlton Yacht Collection, Homes &amp; Villas by Marriott Bonvoy®, Marriott Executive Apartments®, and owner-occupied weeks at Marriott Vacation Club®, Grand Residences by Marriott®, Marriott Grand Residence Club®, Sheraton Vacation Club®, Westin Vacation Club®, The Ritz-Carlton Club®, St. Regis Residence Club® and Luxury Collection Residence Club, are not eligible for bonus Points or bonus Elite Night Credits for this promotion. Only one room at one property per night is counted toward a member’s eligible paid nights for the promotion. The 1,000 bonus Points per eligible paid night and one bonus Elite Night Credit per eligible paid night will be awarded to the member’s Account within 7 business days after checkout and will post with the stay. Elite Night Credits will count only toward the status year in which they are posted. A member who elects to earn Miles is not eligible for this promotion. For a list of current participating Marriott Bonvoy properties, visit <span style=\"word-wrap: break-word;\"><a href=\"/loyalty/earn/hotels.mi\">www.marriott.com/loyalty/earn/hotels.mi</a></span>. All Marriott Bonvoy terms and conditions apply. See <span style=\"word-wrap: break-word;\"><a href=\"/loyalty/terms/default.mi\">www.marriott.com/loyalty/terms/default.mi</a></span> for more information. Visit <span style=\"word-wrap: break-word;\"><a href=\"https://www.marriottbonvoy.com/1000timesyes\">www.marriottbonvoy.com/1000timesyes</a></span> or call 888-MARRIOTT (888-627-7468) for complete details.</p>"
                                }
                              ]
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 4595,
                        "state": {
                          "__typename": "Lookup",
                          "code": "U",
                          "description": "Unregistered"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 30,
                        "hurdleAchieved": 0,
                        "id": "PRAP",
                        "isPropertyPromotion": null,
                        "name": "PRA TASTE OF PLAT 2012",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [
                          {
                            "__typename": "LoyaltyPromotionEarning",
                            "description": "Taste of Elite Platinum"
                          }
                        ],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "PRAPA",
                            "name": "TASTE/ELITE PLAT",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "nights",
                                "label": null,
                                "description": "Identifies a Night Based Promotion",
                                "enumCode": null
                              },
                              "maximumHurdle": 30,
                              "startDate": "2012-08-01",
                              "endDate": "2050-01-01"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "PRAP",
                              "offerId": "PRAPA",
                              "name": "",
                              "descriptions": []
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 4044,
                        "state": {
                          "__typename": "Lookup",
                          "code": "U",
                          "description": "Unregistered"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 1,
                        "hurdleAchieved": 0,
                        "id": "SN24",
                        "isPropertyPromotion": null,
                        "name": "Q3 2024 GLOBAL PROMOTION",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [
                          {
                            "__typename": "LoyaltyPromotionEarning",
                            "description": "Rewards Points"
                          }
                        ],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "SN24A",
                            "name": "EARN 2000 POINTS FROM 1ST STAY WITH 2NTS",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "stays",
                                "label": null,
                                "description": "STAYS NEEDED",
                                "enumCode": null
                              },
                              "maximumHurdle": 1,
                              "startDate": "2024-04-01",
                              "endDate": "2026-11-26"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "SN24",
                              "offerId": "SN24A",
                              "name": "",
                              "descriptions": [
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "details",
                                  "value": "<ul>\r\n<li><strong>Get</strong> 2,000 bonus points on each stay of 2 or more nights.</li>\r\n<li><strong>Plus,</strong> earn an additional 2,000 bonus points on each stay of 2 or more nights at MGM Collection with Marriott Bonvoy® destinations.&nbsp;<br>\r\n</li>\r\n<li><strong>Register</strong> now through November 12, 2024.&nbsp;<br>\r\n</li>\r\n<li><strong>Earn</strong> on stays from September 10 through November 26, 2024.</li>\r\n<li><strong>Redeem</strong> for unrivaled Marriott Bonvoy Moments™ experiences, free nights, room upgrades, and more.</li>\r\n</ul>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "max",
                                  "value": "Unlimited Bonus Points"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "additional.details",
                                  "value": "<p><strong>Discover more: Explore extraordinary brands worldwide.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "short",
                                  "value": "<p><strong>Second Night's the Charm.</strong><br>\r\n<strong>Earn up to 4,000 Bonus Points on Each Stay of 2+ Nights.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "tc",
                                  "value": "<p>Registration of your Marriott Bonvoy® Account is required. Marriott Bonvoy Members who register for this promotion by November 12, 2024, will earn 2,000 Marriott Bonvoy bonus Points on each post-registration paid stay of two or more nights at any participating Marriott Bonvoy property, resort, or destination, plus an additional 2,000 Marriott Bonvoy bonus Points on each eligible paid stay of two or more nights at MGM Collection with Marriott Bonvoy destinations (“<a href=\"/marriott-brands/mgm-collection/locations.mi\">MGM Collection</a>”), during the 77-night promotion earning period. To register for this promotion, visit <a href=\"https://marriottbonvoy.com/Earn2Ways\">Earn2Ways</a> or go to your Marriott Bonvoy account and visit the Promotions tab. The promotion earning period is for eligible paid nights completed between September 10, 2024, and November 26, 2024, and is only for stays booked through direct Marriott Bonvoy channels at properties participating in Marriott Bonvoy, including MGM Collection. There is no limit to the number of completed eligible stays of two or more nights a Member can earn bonus Points on during the promotion earning period. Only eligible paid stays completed after promotion&nbsp;registration and during the promotion earning period will qualify for any bonus Points earned with this promotion. Please note that a hotel must participate in Marriott Bonvoy at the time of the stay to qualify as a stay under the promotion terms. A “stay” is defined as consecutive nights spent at the same hotel, regardless of check-in/checkout activity on any Points-eligible rate (“<a href=\"/loyalty/terms/default.mi#qualifyingratespolicy\">Qualifying Rate</a>”). Award redemption stays, including Cash + Points Awards,&nbsp;Free Night Awards, or a Points redemption, are not eligible for the promotion. Rates available through most third-party online retailers and select travel agency rates do not qualify for this promotion (&quot;<a href=\"/loyalty/terms/default.mi#earn\">Non-Qualifying Rate</a>&quot;). Paid stays at Homes &amp; Villas by Marriott Bonvoy are eligible for promotional credit. Stays at BVLGARI, The Ritz-Carlton Yacht Collection, Marriott Executive Apartments®, and owner-occupied weeks at Marriott Vacation Club®, Grand Residences by Marriott®, Marriott Grand Residence Club, Sheraton Vacation Club, Westin Vacation Club, The Ritz-Carlton Club, The St. Regis Residence Club, and The Luxury Collection Residence Club, are not eligible for this promotion. Only one room at one property on each eligible paid stay is counted toward a Member’s eligible paid stay for the promotion. In most cases, stays are posted to the Member’s Account within 10 business days after checkout. After the completed stay posts, the 2,000 bonus Points on each eligible paid stay of two or more nights at participating properties in Marriott Bonvoy will generally be awarded to the Member’s Account within 5 business days. For paid stays at Homes &amp; Villas by Marriott Bonvoy, these bonus Points will be posted up to 6 weeks after the promotion earning period ends. The additional 2,000 bonus Points on each eligible paid stay of two or more nights at an MGM Collection destination, will also be awarded to the Member’s Account up to 6 weeks after the promotion’s earning period ends.&nbsp;A Member who elects to earn Miles is not eligible for this promotion. Employees of Marriott International, Inc. and its subsidiaries and all other associates working at Marriott franchised, owned, leased, and managed locations are eligible to participate in the promotion and earn bonus Points on eligible paid stays. At MGM Resort destinations, guests must be at least 21 years of age with valid government-issued photo identification to check in. For a list of current Marriott Bonvoy Participating Properties, visit <a href=\"/loyalty/earn/hotels.mi\">Marriott Bonvoy</a>. All Marriott Bonvoy terms and conditions apply. See <a href=\"/loyalty/terms/default.mi\">Terms &amp; Conditions</a> for more information. Visit <a href=\"https://marriottbonvoy.com/Earn2Ways\">Earn2Ways</a> or call 888-MARRIOTT (888-627-7468) for complete details.&nbsp;</p>"
                                }
                              ]
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 3549,
                        "state": {
                          "__typename": "Lookup",
                          "code": "RNP",
                          "description": "Registered No Progress"
                        }
                      }
                    },
                    {
                      "__typename": "LoyaltyPromotionEdge",
                      "node": {
                        "__typename": "LoyaltyPromotion",
                        "earningDescription": null,
                        "hurdleBalance": 77,
                        "hurdleAchieved": 77,
                        "id": "FT25",
                        "isPropertyPromotion": null,
                        "name": "Q1 GLOBAL PROMOTION 2025",
                        "sourceOfEnrollment": null,
                        "autoRegistered": false,
                        "earnings": [
                          {
                            "__typename": "LoyaltyPromotionEarning",
                            "description": "Rewards Points"
                          },
                          {
                            "__typename": "LoyaltyPromotionEarning",
                            "description": "Bonus Elite Nights"
                          }
                        ],
                        "offers": [
                          {
                            "__typename": "LoyaltyPromotionOffer",
                            "id": "FT25A",
                            "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 77",
                            "hurdle": {
                              "__typename": "LoyaltyPromotionHurdle",
                              "hurdleType": {
                                "__typename": "Lookup",
                                "code": "nights",
                                "label": null,
                                "description": "Identifies a Night Based Promotion",
                                "enumCode": null
                              },
                              "maximumHurdle": 77,
                              "startDate": "2024-09-01",
                              "endDate": "2025-04-28"
                            },
                            "descriptions": {
                              "__typename": "PromotionOfferDescriptions",
                              "promotionId": "FT25",
                              "offerId": "FT25A",
                              "name": "",
                              "descriptions": [
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "details",
                                  "value": "<ul>\r\n<li><strong>Get</strong> 1,000 bonus points and 1 bonus Elite Night Credit each night.</li>\r\n<li><strong>Register</strong> now through April 14.</li>\r\n<li><strong>Earn</strong> on stays from February 11 through April 28.</li>\r\n<li><strong>Enjoy</strong> more elevated benefits at extraordinary hotels worldwide with bonus Elite Night Credits.</li>\r\n<li><strong>Redeem</strong> bonus points for free nights, unrivaled Marriott Bonvoy Moments™ experiences, room upgrades, and more.</li>\r\n</ul>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "max",
                                  "value": "Unlimited Bonus Points and Elite Night Credits"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "additional.details",
                                  "value": "<p><strong>Discover more: Explore extraordinary brands worldwide.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "short",
                                  "value": "<p><strong>Fast-Track Your Status. Plus, Bonus Points Each Night.</strong></p>"
                                },
                                {
                                  "__typename": "PromotionDescription",
                                  "key": "tc",
                                  "value": "<p>Registration of your Marriott Bonvoy® Account is required. Marriott Bonvoy members who register for this promotion by April 14, 2025, will earn 1,000 bonus Points per eligible paid night, plus one bonus Elite Night Credit per eligible paid night, during the 77-night promotion earning period. The promotion earning period is for eligible paid nights completed between February 11, 2025, and April 28, 2025, and is only for stays booked through Marriott Channels and other Qualifying Channels which include, but are not limited to: Marriott Websites, the Mobile Apps, Participating Properties, and the Customer Engagement Centers. Please note that a hotel must participate in Marriott Bonvoy at the time of the stay to qualify as a night under the promotion terms. Further participation information can be found <a href=\"https://help.marriott.com/s/article/Article-37333\" title=\"https://help.marriott.com/s/article/Article-37333\" target=\"_blank\">here <img src=\"https://www.marriott.com/Images/HWS_Redesign/external_icon.gif\" alt=\"Opens in a new browser window\"></a>. There is no limit to the number of completed eligible paid nights a Member can earn bonus Points and bonus Elite Night Credit on during the promotion earning period. Only eligible paid nights completed after promotion registration and during the promotion earning period will qualify for any bonus Points and bonus Elite Night Credits earned with this promotion. Eligible paid nights at Homes &amp; Villas by Marriott Bonvoy are eligible for promotional credit. For eligible paid nights at Homes &amp; Villas by Marriott Bonvoy, these bonus Points and bonus Elite Night Credits will be posted up to 6 weeks after the promotion earning period ends. Award redemption stay nights, including Cash + Points Awards, Free Night Awards, or a Points redemption, are not eligible for the promotion. Rates available through most third-party online retailers and select travel agency rates do not qualify for this promotion (&quot;<a href=\"/loyalty/terms/default.mi#earn\">Non-Qualifying Rate</a>&quot;). Nights at BVLGARI, The Ritz-Carlton Yacht Collection, Marriott Executive Apartments®, and owner-occupied weeks at Marriott Vacation Club®, Grand Residences by Marriott®, Marriott Grand Residence Club, Sheraton Vacation Club, Westin Vacation Club, The Ritz-Carlton Club, The St. Regis Residence Club, and The Luxury Collection Residence Club, are not eligible for bonus Points or bonus Elite Night Credits for this promotion. Only one room at one property per night is counted toward a member’s eligible paid nights for the promotion. The 1,000 bonus Points and one bonus Elite Night Credit per eligible paid night will be awarded to the member’s Account within 10 business days after checkout and will post with the stay. Elite Night Credits will count only toward the status year in which they are posted. A Member who elects to earn Miles is not eligible for this promotion. Employees of Marriott International, Inc. and its subsidiaries and all other associates working at Marriott franchised, owned, leased, and managed locations are eligible to participate in the promotion and earn bonus Points and bonus Elite Night Credit on eligible paid nights. Marriott reserves the right, in its sole discretion, to prevent, cancel, reconcile, or otherwise refuse to honor any transaction related to the promotion if Marriott suspects there has been fraudulent activity related to the transaction. For a list of current Marriott Bonvoy Participating Properties, visit <a href=\"/loyalty/earn/hotels.mi\" title=\"/loyalty/earn/hotels.mi\">Marriott Bonvoy</a>. All Marriott Bonvoy terms and conditions apply. See <a href=\"/loyalty/terms/default.mi\" title=\"/loyalty/terms/default.mi\">Terms &amp; Conditions</a> for more information. Visit the <a href=\"https://www.marriottbonvoy.com/FastTrack\" title=\"https://www.marriottbonvoy.com/FastTrack\">Fast Track Status </a>or call 888-MARRIOTT (888-627-7468) for complete details.</p>"
                                }
                              ]
                            }
                          }
                        ],
                        "progressTracked": true,
                        "ranking": 1547,
                        "state": {
                          "__typename": "Lookup",
                          "code": "PEMA",
                          "description": "Promotion Ended Max Achieve"
                        }
                      }
                    }
                  ],
                  "total": 5
                },
                "rewardsSummary": {
                  "__typename": "RewardsSummary",
                  "yearly": [
                    {
                      "__typename": "RewardYearlySummary",
                      "nonStayNights": 77,
                      "nonStayNightsDetails": [
                        {
                          "__typename": "RewardYearlyNonStayNightDetail",
                          "code": "Promotion",
                          "description": "Promotional",
                          "subtotal": 77
                        },
                        {
                          "__typename": "RewardYearlyNonStayNightDetail",
                          "code": "Visa",
                          "description": "Marriott Rewards Credit Card",
                          "subtotal": 0
                        },
                        {
                          "__typename": "RewardYearlyNonStayNightDetail",
                          "code": "Rwd Event",
                          "description": "Rewarding Events",
                          "subtotal": 0
                        }
                      ],
                      "paidNights": 8,
                      "stayNights": 11,
                      "totalNights": 88,
                      "totalRevenue": 5392,
                      "redemptionNights": 3,
                      "year": 2025
                    }
                  ]
                },
                "programPartners": {
                  "__typename": "ProgramPartners",
                  "associations": [
                    {
                      "__typename": "ProgramPartnerAssociation",
                      "association": {
                        "__typename": "Association",
                        "code": "AM",
                        "codeType": null,
                        "description": "AMBASSADOR"
                      }
                    },
                    {
                      "__typename": "ProgramPartnerAssociation",
                      "association": {
                        "__typename": "Association",
                        "code": "RS",
                        "codeType": "1O",
                        "description": "RZ Residence Owner"
                      }
                    }
                  ],
                  "coBrands": [],
                  "href": "https://gatewaydsaptst1.marriott.com/v2/consumers/A704CE9086AF11B6720A682FF79E9D503.U1/program-partners",
                  "id": "A704CE9086AF11B6720A682FF79E9D503.U1.program-partners",
                  "links": [
                    {
                      "__typename": "ProgramPartnerLink",
                      "rel": "consumers",
                      "href": "https://gatewaydsaptst1.marriott.com/v2/consumers/A704CE9086AF11B6720A682FF79E9D503.U1"
                    }
                  ],
                  "relationshipList": {
                    "__typename": "ProgramPartnerRelationshipList",
                    "relationships": [
                      {
                        "__typename": "ProgramPartnerRelationship",
                        "relationshipId": "2c73aa44-992d-4ef0-974b-cff21af4b75c.UBER",
                        "relationshipType": {
                          "__typename": "ProgramPartnerRelationshipType",
                          "code": "UBER",
                          "lookup": "https://apigw.foundational-akana-test1.tst.cld.marriott.com/v3/lookups/relationship-types"
                        },
                        "relatedEntityId": "e7fc97e9-9821-4c43-9a4a-2e8fd3ec23a7",
                        "attributes": null
                      }
                    ]
                  }
                }
              },
              "profile": {
                "__typename": "CustomerProfile",
                "name": {
                  "__typename": "CustomerName",
                  "fullName": "AJAY PANDEY",
                  "givenName": "AJAY",
                  "surname": "PANDEY"
                },
                "localizedName": null,
                "localizedLanguage": null,
                "birthday": "12-12",
                "gender": null,
                "preferredLanguage": null,
                "featuresByGroup": {
                    "__typename": "CustomerFeatures",
                    "ancillaryFeatures": null
                }
              },
                "featuresByGroup": {
                    "__typename": "CustomerFeatures",
                    "ancillaryFeatures": null
                },
              "contactInformation": {
                "__typename": "CustomerContactInformation",
                "phones": [
                  {
                    "__typename": "CustomerPhone",
                    "country": {
                      "__typename": "Lookup",
                      "code": "MX",
                      "description": "Mexico",
                      "enumCode": null,
                      "label": null
                    },
                    "type": {
                      "__typename": "Lookup",
                      "code": "MT",
                      "description": "Mobile",
                      "enumCode": null,
                      "label": null
                    },
                    "number": "1234567891"
                  }
                ],
                "emails": [
                  {
                    "__typename": "CustomerEmailAddress",
                    "address": "ANITA.THAKUR@MARRIOTT-SP.COM",
                    "primary": true,
                    "suspendEmailCommunications": false
                  }
                ],
                "addresses": [
                  {
                    "__typename": "CustomerAddress",
                    "type": "HOME",
                    "primary": true,
                    "isMailable": true,
                    "address": {
                      "__typename": "CustomerAddressDetails",
                      "line1": "123 NORWAY",
                      "line2": null,
                      "city": "HERNDON",
                      "stateProvince": null,
                      "country": {
                        "__typename": "Lookup",
                        "code": "MX",
                        "description": "Mexico",
                        "enumCode": null,
                        "label": null
                      },
                      "postalCode": "44100"
                    }
                  }
                ]
              }
            }
          }
        }
        
        """#
    }
}
