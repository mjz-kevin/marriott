//
//  MockPromotionsData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 9/9/25.
//

import Foundation

public struct MockPromotionsData {
    
    public static func newPromos() -> [String: Any] {
        return [
            "id": "5D1D684C4A15C61D0D154F106B9EE3195.U1.promotions",
            "href": "https://gatewaydsaptst1.marriott.com/v2/consumers/5D1D684C4A15C61D0D154F106B9EE3195.U1/promotions",
            "promotions": [
                [
                    "id": "SN24",
                    "name": "Q3 2024 GLOBAL PROMOTION",
                    "ranking": 4596,
                    "hurdleBalance": 1,
                    "state": [
                        "code": "U",
                        "description": "Unregistered",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-state-types"
                    ],
                    "progressTracked": true,
                    "earningLimited": false,
                    "autoRegistered": false,
                    "hurdleAchieved": 0,
                    "offers": [
                        [
                            "id": "SN24A",
                            "name": "EARN 2000 POINTS FROM 1ST STAY WITH 2NTS",
                            "startDate": "2024-04-01",
                            "endDate": "2026-11-26",
                            "hurdleType": [
                                "code": "stays",
                                "description": "STAYS NEEDED",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-hurdle-types"
                            ],
                            "maximumHurdle": 1
                        ]
                    ],
                    "earnings": [
                        [
                            "type": [
                                "code": "HP",
                                "description": "Rewards Points",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-earning-types"
                            ],
                            "description": "Rewards Points",
                            "quantity": 0
                        ]
                    ]
                ],
                [
                    "id": "HE24",
                    "name": "Q1 GLOBAL PROMOTION 2024",
                    "ranking": 4595,
                    "hurdleBalance": 1,
                    "state": [
                        "code": "U",
                        "description": "Unregistered",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-state-types"
                    ],
                    "progressTracked": true,
                    "earningLimited": true,
                    "autoRegistered": false,
                    "hurdleAchieved": 0,
                    "offers": [
                        [
                            "id": "HE24A",
                            "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                            "startDate": "2024-02-07",
                            "endDate": "2025-12-31",
                            "hurdleType": [
                                "code": "nights",
                                "description": "Identifies a Night Based Promotion",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-hurdle-types"
                            ],
                            "maximumHurdle": 76
                        ]
                    ],
                    "earnings": []
                ],
                [
                    "id": "FT25",
                    "name": "Q1 GLOBAL PROMOTION 2025",
                    "ranking": 4594,
                    "hurdleBalance": 1,
                    "state": [
                        "code": "U",
                        "description": "Unregistered",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-state-types"
                    ],
                    "progressTracked": true,
                    "earningLimited": true,
                    "autoRegistered": false,
                    "hurdleAchieved": 0,
                    "offers": [
                        [
                            "id": "FT25A",
                            "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                            "startDate": "2024-09-01",
                            "endDate": "2025-12-31",
                            "hurdleType": [
                                "code": "nights",
                                "description": "Identifies a Night Based Promotion",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-hurdle-types"
                            ],
                            "maximumHurdle": 77
                        ]
                    ],
                    "earnings": [
                        [
                            "type": [
                                "code": "HP",
                                "description": "Rewards Points",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-earning-types"
                            ],
                            "description": "Rewards Points",
                            "quantity": 0
                        ],
                        [
                            "type": [
                                "code": "NT",
                                "description": "Bonus Elite Nights",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-earning-types"
                            ],
                            "description": "Bonus Elite Nights",
                            "quantity": 0
                        ]
                    ]
                ],
                [
                    "id": "PRAP",
                    "name": "PRA TASTE OF PLAT 2012",
                    "ranking": 4044,
                    "hurdleBalance": 30,
                    "state": [
                        "code": "U",
                        "description": "Unregistered",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-state-types"
                    ],
                    "progressTracked": true,
                    "earningLimited": true,
                    "autoRegistered": false,
                    "hurdleAchieved": 0,
                    "offers": [
                        [
                            "id": "PRAPA",
                            "name": "TASTE/ELITE PLAT",
                            "startDate": "2012-08-01",
                            "endDate": "2050-01-01",
                            "hurdleType": [
                                "code": "nights",
                                "description": "Identifies a Night Based Promotion",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-hurdle-types"
                            ],
                            "maximumHurdle": 30
                        ]
                    ],
                    "earnings": [
                        [
                            "type": [
                                "code": "TA",
                                "description": "Taste of Elite Platinum",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-earning-types"
                            ],
                            "description": "Taste of Elite Platinum",
                            "quantity": 0
                        ]
                    ]
                ]
            ],
            "links": [
                [
                    "rel": "consumers",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/consumers/5D1D684C4A15C61D0D154F106B9EE3195.U1"
                ],
                [
                    "rel": "promotions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24"
                ],
                [
                    "rel": "promotions.offers",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24/offers"
                ],
                [
                    "rel": "promotions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24"
                ],
                [
                    "rel": "promotions.offers",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24/offers"
                ],
                [
                    "rel": "promotions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/FT25"
                ],
                [
                    "rel": "promotions.offers",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/FT25/offers"
                ],
                [
                    "rel": "promotions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP"
                ],
                [
                    "rel": "promotions.offers",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP/offers"
                ]
            ],
            "total": 4,
            "promotions.descriptions": [
                [
                    "id": "SN24.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24/descriptions",
                    "name": "Earn 2 Ways on 2-Night Stays",
                    "descriptions": [],
                    "links": [
                        [
                            "id": "SN24",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24"
                        ]
                    ]
                ],
                [
                    "id": "HE24.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24/descriptions",
                    "name": "Earn 1,000 Bonus Points & 1 Bonus Elite Night Credit Each Night.",
                    "descriptions": [],
                    "links": [
                        [
                            "id": "HE24",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24"
                        ]
                    ]
                ],
                [
                    "id": "FT25.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/FT25/descriptions",
                    "name": "Earn 1,000 bonus points and 1 bonus Elite Night Credit each night.",
                    "descriptions": [],
                    "links": [
                        [
                            "id": "FT25",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/FT25"
                        ]
                    ]
                ],
                [
                    "id": "PRAP.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP/descriptions",
                    "descriptions": [],
                    "links": [
                        [
                            "id": "PRAP",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP"
                        ]
                    ]
                ]
            ],
            "promotions.media": [
                [
                    "id": "SN24.media",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24/media",
                    "dataSource": "CTS",
                    "images": [
                        [
                            "type": [
                                "code": "promotion-image",
                                "description": "Promotion Image",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/image-types"
                            ],
                            "name": "pdt-Q324-GP-PC-4000x2670-Hero-365867071223919.jpg",
                            "url": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-digital/digital-merchandising/global/en_us/hero/assets/pdt-Q324-GP-PC-4000x2670-Hero-365867071223919.jpg",
                            "alternateText": "Fountains outside the Bellagio at golden hour."
                        ],
                        [
                            "type": [
                                "code": "promotion-hero-image",
                                "description": "Promotion Hero Image",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/image-types"
                            ],
                            "name": "lc-lasbl-lake-bellagio-45089:Feature-Hor",
                            "url": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/lc-lasbl-lake-bellagio-45089:Feature-Hor",
                            "altImageName": "pdt-Q324-GP-PC-4000x2670-Hero-365867071223919.jpg",
                            "altImageUrl": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-digital/digital-merchandising/global/en_us/hero/assets/pdt-Q324-GP-PC-4000x2670-Hero-365867071223919.jpg",
                            "alternateText": "Fountains outside the Bellagio at golden hour."
                        ]
                    ],
                    "links": [
                        [
                            "id": "SN24",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24"
                        ]
                    ],
                    "total": 2
                ],
                [
                    "id": "HE24.media",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24/media",
                    "dataSource": "CTS",
                    "images": [
                        [
                            "type": [
                                "code": "promotion-image",
                                "description": "Promotion Image",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/image-types"
                            ],
                            "name": "bonvoy-q12024-gp-app-thumb13231-18595.jpg",
                            "url": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12024-gp-app-thumb13231-18595.jpg",
                            "alternateText": "Filmstrip of iconic hotel photos featuring brand logos in them."
                        ],
                        [
                            "type": [
                                "code": "promotion-hero-image",
                                "description": "Promotion Hero Image",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/image-types"
                            ],
                            "name": "bonvoy-q12024-gp-hero-en34505-45313:Feature-Hor",
                            "url": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/bonvoy-q12024-gp-hero-en34505-45313:Feature-Hor",
                            "altImageName": "bonvoy-q12024-gp-app-thumb13231-18595.jpg",
                            "altImageUrl": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12024-gp-app-thumb13231-18595.jpg",
                            "alternateText": "Filmstrip of iconic hotel photos featuring brand logos in them."
                        ]
                    ],
                    "links": [
                        [
                            "id": "HE24",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24"
                        ]
                    ],
                    "total": 2
                ],
                [
                    "id": "FT25.media"
                ],
                [
                    "id": "PRAP.media",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP/media",
                    "dataSource": "CTS",
                    "images": [],
                    "links": [
                        [
                            "id": "PRAP",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP"
                        ]
                    ],
                    "total": 0
                ]
            ],
            "promotions.offers.descriptions": [
                [
                    "id": "SN24A.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24/offers/SN24A/descriptions",
                    "descriptions": [
                        [
                            "key": "details",
                            "value": "<ul>\r\n<li><strong>Get</strong> 2,000 bonus points on each stay of 2 or more nights.</li>\r\n<li><strong>Plus,</strong> earn an additional 2,000 bonus points on each stay of 2 or more nights at MGM Collection with Marriott Bonvoy® destinations.&nbsp;<br>\r\n</li>\r\n<li><strong>Register</strong> now through November 12, 2024.&nbsp;<br>\r\n</li>\r\n<li><strong>Earn</strong> on stays from September 10 through November 26, 2024.</li>\r\n<li><strong>Redeem</strong> for unrivaled Marriott Bonvoy Moments™ experiences, free nights, room upgrades, and more.</li>\r\n</ul>"
                        ],
                        [
                            "key": "max",
                            "value": "Unlimited Bonus Points"
                        ],
                        [
                            "key": "additional.details",
                            "value": "<p><strong>Discover more: Explore extraordinary brands worldwide.</strong></p>"
                        ],
                        [
                            "key": "short",
                            "value": "<p><strong>Second Night's the Charm.</strong><br>\r\n<strong>Earn up to 4,000 Bonus Points on Each Stay of 2+ Nights.</strong></p>"
                        ],
                        [
                            "key": "tc",
                            "value": "<p>Registration of your Marriott Bonvoy® Account is required. Marriott Bonvoy Members who register for this promotion by November 12, 2024, will earn 2,000 Marriott Bonvoy bonus Points on each post-registration paid stay of two or more nights at any participating Marriott Bonvoy property, resort, or destination, plus an additional 2,000 Marriott Bonvoy bonus Points on each eligible paid stay of two or more nights at MGM Collection with Marriott Bonvoy destinations (“<a href=\"/marriott-brands/mgm-collection/locations.mi\">MGM Collection</a>”), during the 77-night promotion earning period. To register for this promotion, visit <a href=\"http://marriottbonvoy.com/Earn2Ways\">Earn2Ways</a> or go to your Marriott Bonvoy account and visit the Promotions tab. The promotion earning period is for eligible paid nights completed between September 10, 2024, and November 26, 2024, and is only for stays booked through direct Marriott Bonvoy channels at properties participating in Marriott Bonvoy, including MGM Collection. There is no limit to the number of completed eligible stays of two or more nights a Member can earn bonus Points on during the promotion earning period. Only eligible paid stays completed after promotion&nbsp;registration and during the promotion earning period will qualify for any bonus Points earned with this promotion. Please note that a hotel must participate in Marriott Bonvoy at the time of the stay to qualify as a stay under the promotion terms. A “stay” is defined as consecutive nights spent at the same hotel, regardless of check-in/checkout activity on any Points-eligible rate (“<a href=\"/loyalty/terms/default.mi#qualifyingratespolicy\">Qualifying Rate</a>”). Award redemption stays, including Cash + Points Awards,&nbsp;Free Night Awards, or a Points redemption, are not eligible for the promotion. Rates available through most third-party online retailers and select travel agency rates do not qualify for this promotion (&quot;<a href=\"/loyalty/terms/default.mi#earn\">Non-Qualifying Rate</a>&quot;). Paid stays at Homes &amp; Villas by Marriott Bonvoy are eligible for promotional credit. Stays at BVLGARI, The Ritz-Carlton Yacht Collection, Marriott Executive Apartments®, and owner-occupied weeks at Marriott Vacation Club®, Grand Residences by Marriott®, Marriott Grand Residence Club, Sheraton Vacation Club, Westin Vacation Club, The Ritz-Carlton Club, The St. Regis Residence Club, and The Luxury Collection Residence Club, are not eligible for this promotion. Only one room at one property on each eligible paid stay is counted toward a Member’s eligible paid stay for the promotion. In most cases, stays are posted to the Member’s Account within 10 business days after checkout. After the completed stay posts, the 2,000 bonus Points on each eligible paid stay of two or more nights at participating properties in Marriott Bonvoy will generally be awarded to the Member’s Account within 5 business days. For paid stays at Homes &amp; Villas by Marriott Bonvoy, these bonus Points will be posted up to 6 weeks after the promotion earning period ends. The additional 2,000 bonus Points on each eligible paid stay of two or more nights at an MGM Collection destination, will also be awarded to the Member’s Account up to 6 weeks after the promotion’s earning period ends.&nbsp;A Member who elects to earn Miles is not eligible for this promotion. Employees of Marriott International, Inc. and its subsidiaries and all other associates working at Marriott franchised, owned, leased, and managed locations are eligible to participate in the promotion and earn bonus Points on eligible paid stays. At MGM Resort destinations, guests must be at least 21 years of age with valid government-issued photo identification to check in. For a list of current Marriott Bonvoy Participating Properties, visit <a href=\"/loyalty/earn/hotels.mi\">Marriott Bonvoy</a>. All Marriott Bonvoy terms and conditions apply. See <a href=\"/loyalty/terms/default.mi\">Terms &amp; Conditions</a> for more information. Visit <a href=\"http://marriottbonvoy.com/Earn2Ways\">Earn2Ways</a> or call 888-MARRIOTT (888-627-7468) for complete details.&nbsp;</p>"
                        ]
                    ],
                    "links": [
                        [
                            "id": "SN24",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24"
                        ],
                        [
                            "id": "SN24A",
                            "rel": "promotions.offers",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24/offers/SN24A"
                        ]
                    ],
                    "dataSource": "CTS"
                ],
                [
                    "id": "HE24A.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24/offers/HE24A/descriptions",
                    "descriptions": [
                        [
                            "key": "details",
                            "value": "<ul>\r\n<li><strong>Register now,</strong> then earn from February 13 through April 29, 2024. Registration ends April 15, 2024.</li>\r\n<li><strong>Earn</strong> 1,000 bonus points and 1 bonus Elite Night Credit on each eligible paid night with no earning limits.</li>\r\n<li><strong>Say yes</strong> to higher Elite status and exclusive benefits faster with bonus Elite Night Credits.</li>\r\n<li><strong>Redeem</strong> your bonus points for free nights at extraordinary hotels. Plus, points give you access to unrivaled Marriott Bonvoy Moments™ experiences, room upgrades, and so much more.</li>\r\n</ul>"
                        ],
                        [
                            "key": "max",
                            "value": "Bonus Points and Bonus Elite Night Credits"
                        ],
                        [
                            "key": "additional.details",
                            "value": "<p><strong> Discover over 30 hotel brands and thousands of global destinations with Marriott Bonvoy®.</strong></p>\r\n<p>&nbsp;</p>\r\n<p><img alt=\"Marriott Bonvoy Participating Hotel Brands\" src=\"https://www.marriott.com/Images/Rewards/promotions/EB22/4_Tiers_Brand_Ribbon-EN.png\" style=\"max-width: 100.0%;\"></p>\r\n<p>&nbsp;</p>"
                        ],
                        [
                            "key": "short",
                            "value": "<p><strong>Bonus Points? Higher Elite Status? 1,000 Times. Yes.</strong></p>"
                        ],
                        [
                            "key": "tc",
                            "value": "<p>Registration of your Marriott Bonvoy® Account is required. Marriott Bonvoy members who register for this promotion by April 15, 2024, will earn 1,000 bonus Points per eligible paid night, plus one bonus Elite Night Credit per eligible paid night, during the 76-night promotion earning period. The promotion earning period is for eligible paid nights completed between February 13, 2024, and April 29, 2024, at participating Marriott Bonvoy properties. Only eligible paid stays completed after registration and during the promotion earning period will qualify toward the promotion. Please note that a hotel must participate in Marriott Bonvoy at the time of the stay to qualify as a stay night under the promotion terms. Award redemption stay nights, including Cash + Points Awards, Free Night Awards, or a Points redemption, are not eligible for the promotion. Rates available through most third-party online retailers and select travel agency rates do not qualify for this promotion (“<a href=\"/loyalty/terms/default.mi#qualifyingratespolicy\">Non-Qualifying Rate</a>”). Stays at The Ritz-Carlton Yacht Collection, Homes &amp; Villas by Marriott Bonvoy®, Marriott Executive Apartments®, and owner-occupied weeks at Marriott Vacation Club®, Grand Residences by Marriott®, Marriott Grand Residence Club®, Sheraton Vacation Club®, Westin Vacation Club®, The Ritz-Carlton Club®, St. Regis Residence Club® and Luxury Collection Residence Club, are not eligible for bonus Points or bonus Elite Night Credits for this promotion. Only one room at one property per night is counted toward a member’s eligible paid nights for the promotion. The 1,000 bonus Points per eligible paid night and one bonus Elite Night Credit per eligible paid night will be awarded to the member’s Account within 7 business days after checkout and will post with the stay. Elite Night Credits will count only toward the status year in which they are posted. A member who elects to earn Miles is not eligible for this promotion. For a list of current participating Marriott Bonvoy properties, visit <span style=\"word-wrap: break-word;\"><a href=\"/loyalty/earn/hotels.mi\">www.marriott.com/loyalty/earn/hotels.mi</a></span>. All Marriott Bonvoy terms and conditions apply. See <span style=\"word-wrap: break-word;\"><a href=\"/loyalty/terms/default.mi\">www.marriott.com/loyalty/terms/default.mi</a></span> for more information. Visit <span style=\"word-wrap: break-word;\"><a href=\"http://www.marriottbonvoy.com/1000timesyes\">www.marriottbonvoy.com/1000timesyes</a></span> or call 888-MARRIOTT (888-627-7468) for complete details.</p>"
                        ]
                    ],
                    "links": [
                        [
                            "id": "HE24",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24"
                        ],
                        [
                            "id": "HE24A",
                            "rel": "promotions.offers",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24/offers/HE24A"
                        ]
                    ],
                    "dataSource": "CTS"
                ],
                [
                    "id": "FT25A.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/FT25/offers/FT25A/descriptions",
                    "descriptions": [],
                    "links": [
                        [
                            "id": "FT25",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/FT25"
                        ],
                        [
                            "id": "FT25A",
                            "rel": "promotions.offers",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/FT25/offers/FT25A"
                        ]
                    ]
                ],
                [
                    "id": "PRAPA.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP/offers/PRAPA/descriptions",
                    "descriptions": [],
                    "links": [
                        [
                            "id": "PRAP",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP"
                        ],
                        [
                            "id": "PRAPA",
                            "rel": "promotions.offers",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP/offers/PRAPA"
                        ]
                    ]
                ]
            ]
        ]
    }
    
    public static func newPromoRegister() -> [String: Any] {
        return [
            "promotions": [["id": "SN24"]]
        ]
    }
    
    public static func newPromosRegistered() -> [String: Any] {
        return [
            "id": "5D1D684C4A15C61D0D154F106B9EE3195.U1.promotions",
            "href": "https://gatewaydsaptst1.marriott.com/v2/consumers/5D1D684C4A15C61D0D154F106B9EE3195.U1/promotions",
            "promotions": [
                [
                    "id": "SN24",
                    "name": "Q3 2024 GLOBAL PROMOTION",
                    "ranking": 4596,
                    "hurdleBalance": 1,
                    "state": [
                        "code": "IP",
                        "description": "Registration In Progress",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-state-types"
                    ],
                    "progressTracked": true,
                    "earningLimited": false,
                    "autoRegistered": false,
                    "hurdleAchieved": 0,
                    "offers": [
                        [
                            "id": "SN24A",
                            "name": "EARN 2000 POINTS FROM 1ST STAY WITH 2NTS",
                            "startDate": "2024-04-01",
                            "endDate": "2026-11-26",
                            "hurdleType": [
                                "code": "stays",
                                "description": "STAYS NEEDED",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-hurdle-types"
                            ],
                            "maximumHurdle": 1
                        ]
                    ],
                    "earnings": [
                        [
                            "type": [
                                "code": "HP",
                                "description": "Rewards Points",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-earning-types"
                            ],
                            "description": "Rewards Points",
                            "quantity": 0
                        ]
                    ]
                ],
                [
                    "id": "HE24",
                    "name": "Q1 GLOBAL PROMOTION 2024",
                    "ranking": 4595,
                    "hurdleBalance": 1,
                    "state": [
                        "code": "U",
                        "description": "Unregistered",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-state-types"
                    ],
                    "progressTracked": true,
                    "earningLimited": true,
                    "autoRegistered": false,
                    "hurdleAchieved": 0,
                    "offers": [
                        [
                            "id": "HE24A",
                            "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                            "startDate": "2024-02-07",
                            "endDate": "2025-12-31",
                            "hurdleType": [
                                "code": "nights",
                                "description": "Identifies a Night Based Promotion",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-hurdle-types"
                            ],
                            "maximumHurdle": 76
                        ]
                    ],
                    "earnings": []
                ],
                [
                    "id": "FT25",
                    "name": "Q1 GLOBAL PROMOTION 2025",
                    "ranking": 4594,
                    "hurdleBalance": 1,
                    "state": [
                        "code": "U",
                        "description": "Unregistered",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-state-types"
                    ],
                    "progressTracked": true,
                    "earningLimited": true,
                    "autoRegistered": false,
                    "hurdleAchieved": 0,
                    "offers": [
                        [
                            "id": "FT25A",
                            "name": "1K POINTS & 1 ELITE NIGHT/NT SEG 01",
                            "startDate": "2024-09-01",
                            "endDate": "2025-12-31",
                            "hurdleType": [
                                "code": "nights",
                                "description": "Identifies a Night Based Promotion",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-hurdle-types"
                            ],
                            "maximumHurdle": 77
                        ]
                    ],
                    "earnings": [
                        [
                            "type": [
                                "code": "HP",
                                "description": "Rewards Points",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-earning-types"
                            ],
                            "description": "Rewards Points",
                            "quantity": 0
                        ],
                        [
                            "type": [
                                "code": "NT",
                                "description": "Bonus Elite Nights",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-earning-types"
                            ],
                            "description": "Bonus Elite Nights",
                            "quantity": 0
                        ]
                    ]
                ],
                [
                    "id": "PRAP",
                    "name": "PRA TASTE OF PLAT 2012",
                    "ranking": 4044,
                    "hurdleBalance": 30,
                    "state": [
                        "code": "U",
                        "description": "Unregistered",
                        "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-state-types"
                    ],
                    "progressTracked": true,
                    "earningLimited": true,
                    "autoRegistered": false,
                    "hurdleAchieved": 0,
                    "offers": [
                        [
                            "id": "PRAPA",
                            "name": "TASTE/ELITE PLAT",
                            "startDate": "2012-08-01",
                            "endDate": "2050-01-01",
                            "hurdleType": [
                                "code": "nights",
                                "description": "Identifies a Night Based Promotion",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-hurdle-types"
                            ],
                            "maximumHurdle": 30
                        ]
                    ],
                    "earnings": [
                        [
                            "type": [
                                "code": "TA",
                                "description": "Taste of Elite Platinum",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/promotion-earning-types"
                            ],
                            "description": "Taste of Elite Platinum",
                            "quantity": 0
                        ]
                    ]
                ]
            ],
            "links": [
                [
                    "rel": "consumers",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/consumers/5D1D684C4A15C61D0D154F106B9EE3195.U1"
                ],
                [
                    "rel": "promotions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24"
                ],
                [
                    "rel": "promotions.offers",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24/offers"
                ],
                [
                    "rel": "promotions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24"
                ],
                [
                    "rel": "promotions.offers",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24/offers"
                ],
                [
                    "rel": "promotions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/FT25"
                ],
                [
                    "rel": "promotions.offers",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/FT25/offers"
                ],
                [
                    "rel": "promotions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP"
                ],
                [
                    "rel": "promotions.offers",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP/offers"
                ]
            ],
            "total": 4,
            "promotions.descriptions": [
                [
                    "id": "SN24.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24/descriptions",
                    "name": "Earn 2 Ways on 2-Night Stays",
                    "descriptions": [],
                    "links": [
                        [
                            "id": "SN24",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24"
                        ]
                    ]
                ],
                [
                    "id": "HE24.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24/descriptions",
                    "name": "Earn 1,000 Bonus Points & 1 Bonus Elite Night Credit Each Night.",
                    "descriptions": [],
                    "links": [
                        [
                            "id": "HE24",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24"
                        ]
                    ]
                ],
                [
                    "id": "FT25.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/FT25/descriptions",
                    "name": "Earn 1,000 bonus points and 1 bonus Elite Night Credit each night.",
                    "descriptions": [],
                    "links": [
                        [
                            "id": "FT25",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/FT25"
                        ]
                    ]
                ],
                [
                    "id": "PRAP.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP/descriptions",
                    "descriptions": [],
                    "links": [
                        [
                            "id": "PRAP",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP"
                        ]
                    ]
                ]
            ],
            "promotions.media": [
                [
                    "id": "SN24.media",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24/media",
                    "dataSource": "CTS",
                    "images": [
                        [
                            "type": [
                                "code": "promotion-image",
                                "description": "Promotion Image",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/image-types"
                            ],
                            "name": "pdt-Q324-GP-PC-4000x2670-Hero-365867071223919.jpg",
                            "url": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-digital/digital-merchandising/global/en_us/hero/assets/pdt-Q324-GP-PC-4000x2670-Hero-365867071223919.jpg",
                            "alternateText": "Fountains outside the Bellagio at golden hour."
                        ],
                        [
                            "type": [
                                "code": "promotion-hero-image",
                                "description": "Promotion Hero Image",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/image-types"
                            ],
                            "name": "lc-lasbl-lake-bellagio-45089:Feature-Hor",
                            "url": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/lc-lasbl-lake-bellagio-45089:Feature-Hor",
                            "altImageName": "pdt-Q324-GP-PC-4000x2670-Hero-365867071223919.jpg",
                            "altImageUrl": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-digital/digital-merchandising/global/en_us/hero/assets/pdt-Q324-GP-PC-4000x2670-Hero-365867071223919.jpg",
                            "alternateText": "Fountains outside the Bellagio at golden hour."
                        ]
                    ],
                    "links": [
                        [
                            "id": "SN24",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24"
                        ]
                    ],
                    "total": 2
                ],
                [
                    "id": "HE24.media",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24/media",
                    "dataSource": "CTS",
                    "images": [
                        [
                            "type": [
                                "code": "promotion-image",
                                "description": "Promotion Image",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/image-types"
                            ],
                            "name": "bonvoy-q12024-gp-app-thumb13231-18595.jpg",
                            "url": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12024-gp-app-thumb13231-18595.jpg",
                            "alternateText": "Filmstrip of iconic hotel photos featuring brand logos in them."
                        ],
                        [
                            "type": [
                                "code": "promotion-hero-image",
                                "description": "Promotion Hero Image",
                                "lookup": "https://gatewaydsaptst1.marriott.com/v2/lookups/image-types"
                            ],
                            "name": "bonvoy-q12024-gp-hero-en34505-45313:Feature-Hor",
                            "url": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/bonvoy-q12024-gp-hero-en34505-45313:Feature-Hor",
                            "altImageName": "bonvoy-q12024-gp-app-thumb13231-18595.jpg",
                            "altImageUrl": AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12024-gp-app-thumb13231-18595.jpg",
                            "alternateText": "Filmstrip of iconic hotel photos featuring brand logos in them."
                        ]
                    ],
                    "links": [
                        [
                            "id": "HE24",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24"
                        ]
                    ],
                    "total": 2
                ],
                [
                    "id": "FT25.media"
                ],
                [
                    "id": "PRAP.media",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP/media",
                    "dataSource": "CTS",
                    "images": [],
                    "links": [
                        [
                            "id": "PRAP",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP"
                        ]
                    ],
                    "total": 0
                ]
            ],
            "promotions.offers.descriptions": [
                [
                    "id": "SN24A.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24/offers/SN24A/descriptions",
                    "descriptions": [
                        [
                            "key": "details",
                            "value": "<ul>\r\n<li><strong>Get</strong> 2,000 bonus points on each stay of 2 or more nights.</li>\r\n<li><strong>Plus,</strong> earn an additional 2,000 bonus points on each stay of 2 or more nights at MGM Collection with Marriott Bonvoy® destinations.&nbsp;<br>\r\n</li>\r\n<li><strong>Register</strong> now through November 12, 2024.&nbsp;<br>\r\n</li>\r\n<li><strong>Earn</strong> on stays from September 10 through November 26, 2024.</li>\r\n<li><strong>Redeem</strong> for unrivaled Marriott Bonvoy Moments™ experiences, free nights, room upgrades, and more.</li>\r\n</ul>"
                        ],
                        [
                            "key": "max",
                            "value": "Unlimited Bonus Points"
                        ],
                        [
                            "key": "additional.details",
                            "value": "<p><strong>Discover more: Explore extraordinary brands worldwide.</strong></p>"
                        ],
                        [
                            "key": "short",
                            "value": "<p><strong>Second Night's the Charm.</strong><br>\r\n<strong>Earn up to 4,000 Bonus Points on Each Stay of 2+ Nights.</strong></p>"
                        ],
                        [
                            "key": "tc",
                            "value": "<p>Registration of your Marriott Bonvoy® Account is required. Marriott Bonvoy Members who register for this promotion by November 12, 2024, will earn 2,000 Marriott Bonvoy bonus Points on each post-registration paid stay of two or more nights at any participating Marriott Bonvoy property, resort, or destination, plus an additional 2,000 Marriott Bonvoy bonus Points on each eligible paid stay of two or more nights at MGM Collection with Marriott Bonvoy destinations (“<a href=\"/marriott-brands/mgm-collection/locations.mi\">MGM Collection</a>”), during the 77-night promotion earning period. To register for this promotion, visit <a href=\"http://marriottbonvoy.com/Earn2Ways\">Earn2Ways</a> or go to your Marriott Bonvoy account and visit the Promotions tab. The promotion earning period is for eligible paid nights completed between September 10, 2024, and November 26, 2024, and is only for stays booked through direct Marriott Bonvoy channels at properties participating in Marriott Bonvoy, including MGM Collection. There is no limit to the number of completed eligible stays of two or more nights a Member can earn bonus Points on during the promotion earning period. Only eligible paid stays completed after promotion&nbsp;registration and during the promotion earning period will qualify for any bonus Points earned with this promotion. Please note that a hotel must participate in Marriott Bonvoy at the time of the stay to qualify as a stay under the promotion terms. A “stay” is defined as consecutive nights spent at the same hotel, regardless of check-in/checkout activity on any Points-eligible rate (“<a href=\"/loyalty/terms/default.mi#qualifyingratespolicy\">Qualifying Rate</a>”). Award redemption stays, including Cash + Points Awards,&nbsp;Free Night Awards, or a Points redemption, are not eligible for the promotion. Rates available through most third-party online retailers and select travel agency rates do not qualify for this promotion (&quot;<a href=\"/loyalty/terms/default.mi#earn\">Non-Qualifying Rate</a>&quot;). Paid stays at Homes &amp; Villas by Marriott Bonvoy are eligible for promotional credit. Stays at BVLGARI, The Ritz-Carlton Yacht Collection, Marriott Executive Apartments®, and owner-occupied weeks at Marriott Vacation Club®, Grand Residences by Marriott®, Marriott Grand Residence Club, Sheraton Vacation Club, Westin Vacation Club, The Ritz-Carlton Club, The St. Regis Residence Club, and The Luxury Collection Residence Club, are not eligible for this promotion. Only one room at one property on each eligible paid stay is counted toward a Member’s eligible paid stay for the promotion. In most cases, stays are posted to the Member’s Account within 10 business days after checkout. After the completed stay posts, the 2,000 bonus Points on each eligible paid stay of two or more nights at participating properties in Marriott Bonvoy will generally be awarded to the Member’s Account within 5 business days. For paid stays at Homes &amp; Villas by Marriott Bonvoy, these bonus Points will be posted up to 6 weeks after the promotion earning period ends. The additional 2,000 bonus Points on each eligible paid stay of two or more nights at an MGM Collection destination, will also be awarded to the Member’s Account up to 6 weeks after the promotion’s earning period ends.&nbsp;A Member who elects to earn Miles is not eligible for this promotion. Employees of Marriott International, Inc. and its subsidiaries and all other associates working at Marriott franchised, owned, leased, and managed locations are eligible to participate in the promotion and earn bonus Points on eligible paid stays. At MGM Resort destinations, guests must be at least 21 years of age with valid government-issued photo identification to check in. For a list of current Marriott Bonvoy Participating Properties, visit <a href=\"/loyalty/earn/hotels.mi\">Marriott Bonvoy</a>. All Marriott Bonvoy terms and conditions apply. See <a href=\"/loyalty/terms/default.mi\">Terms &amp; Conditions</a> for more information. Visit <a href=\"http://marriottbonvoy.com/Earn2Ways\">Earn2Ways</a> or call 888-MARRIOTT (888-627-7468) for complete details.&nbsp;</p>"
                        ]
                    ],
                    "links": [
                        [
                            "id": "SN24",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24"
                        ],
                        [
                            "id": "SN24A",
                            "rel": "promotions.offers",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/SN24/offers/SN24A"
                        ]
                    ],
                    "dataSource": "CTS"
                ],
                [
                    "id": "HE24A.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24/offers/HE24A/descriptions",
                    "descriptions": [
                        [
                            "key": "details",
                            "value": "<ul>\r\n<li><strong>Register now,</strong> then earn from February 13 through April 29, 2024. Registration ends April 15, 2024.</li>\r\n<li><strong>Earn</strong> 1,000 bonus points and 1 bonus Elite Night Credit on each eligible paid night with no earning limits.</li>\r\n<li><strong>Say yes</strong> to higher Elite status and exclusive benefits faster with bonus Elite Night Credits.</li>\r\n<li><strong>Redeem</strong> your bonus points for free nights at extraordinary hotels. Plus, points give you access to unrivaled Marriott Bonvoy Moments™ experiences, room upgrades, and so much more.</li>\r\n</ul>"
                        ],
                        [
                            "key": "max",
                            "value": "Bonus Points and Bonus Elite Night Credits"
                        ],
                        [
                            "key": "additional.details",
                            "value": "<p><strong> Discover over 30 hotel brands and thousands of global destinations with Marriott Bonvoy®.</strong></p>\r\n<p>&nbsp;</p>\r\n<p><img alt=\"Marriott Bonvoy Participating Hotel Brands\" src=\"https://www.marriott.com/Images/Rewards/promotions/EB22/4_Tiers_Brand_Ribbon-EN.png\" style=\"max-width: 100.0%;\"></p>\r\n<p>&nbsp;</p>"
                        ],
                        [
                            "key": "short",
                            "value": "<p><strong>Bonus Points? Higher Elite Status? 1,000 Times. Yes.</strong></p>"
                        ],
                        [
                            "key": "tc",
                            "value": "<p>Registration of your Marriott Bonvoy® Account is required. Marriott Bonvoy members who register for this promotion by April 15, 2024, will earn 1,000 bonus Points per eligible paid night, plus one bonus Elite Night Credit per eligible paid night, during the 76-night promotion earning period. The promotion earning period is for eligible paid nights completed between February 13, 2024, and April 29, 2024, at participating Marriott Bonvoy properties. Only eligible paid stays completed after registration and during the promotion earning period will qualify toward the promotion. Please note that a hotel must participate in Marriott Bonvoy at the time of the stay to qualify as a stay night under the promotion terms. Award redemption stay nights, including Cash + Points Awards, Free Night Awards, or a Points redemption, are not eligible for the promotion. Rates available through most third-party online retailers and select travel agency rates do not qualify for this promotion (“<a href=\"/loyalty/terms/default.mi#qualifyingratespolicy\">Non-Qualifying Rate</a>”). Stays at The Ritz-Carlton Yacht Collection, Homes &amp; Villas by Marriott Bonvoy®, Marriott Executive Apartments®, and owner-occupied weeks at Marriott Vacation Club®, Grand Residences by Marriott®, Marriott Grand Residence Club®, Sheraton Vacation Club®, Westin Vacation Club®, The Ritz-Carlton Club®, St. Regis Residence Club® and Luxury Collection Residence Club, are not eligible for bonus Points or bonus Elite Night Credits for this promotion. Only one room at one property per night is counted toward a member’s eligible paid nights for the promotion. The 1,000 bonus Points per eligible paid night and one bonus Elite Night Credit per eligible paid night will be awarded to the member’s Account within 7 business days after checkout and will post with the stay. Elite Night Credits will count only toward the status year in which they are posted. A member who elects to earn Miles is not eligible for this promotion. For a list of current participating Marriott Bonvoy properties, visit <span style=\"word-wrap: break-word;\"><a href=\"/loyalty/earn/hotels.mi\">www.marriott.com/loyalty/earn/hotels.mi</a></span>. All Marriott Bonvoy terms and conditions apply. See <span style=\"word-wrap: break-word;\"><a href=\"/loyalty/terms/default.mi\">www.marriott.com/loyalty/terms/default.mi</a></span> for more information. Visit <span style=\"word-wrap: break-word;\"><a href=\"http://www.marriottbonvoy.com/1000timesyes\">www.marriottbonvoy.com/1000timesyes</a></span> or call 888-MARRIOTT (888-627-7468) for complete details.</p>"
                        ]
                    ],
                    "links": [
                        [
                            "id": "HE24",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24"
                        ],
                        [
                            "id": "HE24A",
                            "rel": "promotions.offers",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/HE24/offers/HE24A"
                        ]
                    ],
                    "dataSource": "CTS"
                ],
                [
                    "id": "FT25A.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/FT25/offers/FT25A/descriptions",
                    "descriptions": [],
                    "links": [
                        [
                            "id": "FT25",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/FT25"
                        ],
                        [
                            "id": "FT25A",
                            "rel": "promotions.offers",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/FT25/offers/FT25A"
                        ]
                    ]
                ],
                [
                    "id": "PRAPA.descriptions",
                    "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP/offers/PRAPA/descriptions",
                    "descriptions": [],
                    "links": [
                        [
                            "id": "PRAP",
                            "rel": "promotions",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP"
                        ],
                        [
                            "id": "PRAPA",
                            "rel": "promotions.offers",
                            "href": "https://gatewaydsaptst1.marriott.com/v2/promotions/PRAP/offers/PRAPA"
                        ]
                    ]
                ]
            ]
        ]
    }
}

