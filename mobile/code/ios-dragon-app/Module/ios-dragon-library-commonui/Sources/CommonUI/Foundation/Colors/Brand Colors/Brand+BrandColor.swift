//
//  Brand+BrandColor.swift
//  CommonUI
//
//  Created by jjin477 on 2026/2/13.
//

import SwiftUI
import Common

extension Brand {

    /// Maps the brand to a `Color.HotelBrand` for color-scheme lookups.
    public var brandColor: Color.HotelBrand {
        switch self {
        case .acHotels:             .acHotels
        case .aloft:                .aloft
        case .apartmentsByMarriott: .apartmentsByMarriott
        case .autographCollection:  .autographCollection
        case .bvlgari:              .bvlgari
        case .cityExpress:          .cityExpress
        case .courtyard:            .courtyard
        case .deltaHotels:          .deltaHotels
        case .designHotels:         .designHotels
        case .edition:              .edition
        case .element:              .element
        case .fairfield:            .fairfield
        case .fourPoints:           .fourPoints
        case .fourPointsFlex:       .fourPointsExpress
        case .gaylordHotels:        .gaylordHotels
        case .homesAndVillas:       .marriottHotels
        case .jwMarriott:           .jwMarriott
        case .leMeridien:           .leMeridien
        case .marriott:             .marriottHotels
        case .marriottExecutiveApartments: .marriottExecutiveApartments
        case .marriottVacationClub: .marriottVacationClub
        case .mgmCollection:        .mgmCollection
        case .moxyHotels:           .moxyHotels
        case .outdoorCollection:    .outdoorCollection
        case .proteaHotels:         .proteaHotels
        case .renaissanceHotels:    .renaissanceHotels
        case .residenceInn:         .residenceInn
        case .seriesByMarriott:     .seriesByMarriott
        case .sheraton:             .sheraton
        case .sheratonVacationClub: .sheratonVacationClub
        case .sonder:               .sonder
        case .springhillSuites:     .springhillSuites
        case .studiores:            .studioRes
        case .stRegis:              .stRegis
        case .theLuxuryCollection:  .theLuxuryCollection
        case .theRitzCarlton:       .theRitzCarlton
        case .towneplaceSuites:     .townePlaceSuites
        case .tributePortfolio:     .tributePortfolio
        case .wHotels:              .wHotels
        case .westin:               .westin
        case .westinVacationClub:   .westinVacationClub
        case .citizenM:             .citizenM
        }
    }

    /// Human-readable brand display name (English).
    public var brandName: String {
        switch self {
        case .acHotels:             "AC Hotels"
        case .aloft:                "Aloft"
        case .apartmentsByMarriott: "Apartments by Marriott Bonvoy"
        case .autographCollection:  "Autograph Collection"
        case .bvlgari:              "Bvlgari"
        case .cityExpress:          "City Express by Marriott"
        case .courtyard:            "Courtyard"
        case .deltaHotels:          "Delta Hotels and Resorts"
        case .designHotels:         "Design Hotels"
        case .edition:              "EDITION"
        case .element:              "Element"
        case .fairfield:            "Fairfield Inn & Suites"
        case .fourPoints:           "Four Points"
        case .fourPointsFlex:       "Four Points Express by Sheraton"
        case .gaylordHotels:        "Gaylord Hotels"
        case .homesAndVillas:       "Homes & Villas by Marriott Bonvoy"
        case .jwMarriott:           "JW Marriott"
        case .leMeridien:           "Le Méridien"
        case .marriott:             "Marriott Hotels and Resorts"
        case .marriottExecutiveApartments: "Marriott Executive Apartments"
        case .marriottVacationClub: "Marriott Vacation Club"
        case .mgmCollection:        "MGM Collection by Marriott Bonvoy"
        case .moxyHotels:           "MOXY Hotels"
        case .outdoorCollection:    "Outdoor Collection"
        case .proteaHotels:         "Protea Hotels"
        case .renaissanceHotels:    "Renaissance Hotels"
        case .residenceInn:         "Residence Inn"
        case .seriesByMarriott:     "Series by Marriott"
        case .sheraton:             "Sheraton"
        case .sheratonVacationClub: "Sheraton Vacation Club"
        case .sonder:               "Sonder"
        case .springhillSuites:     "Springhill Suites"
        case .studiores:            "StudioRes"
        case .stRegis:              "St. Regis"
        case .theLuxuryCollection:  "The Luxury Collection"
        case .theRitzCarlton:       "The Ritz-Carlton"
        case .towneplaceSuites:     "TownPlace Suites"
        case .tributePortfolio:     "Tribute Portfolio"
        case .wHotels:              "W Hotels"
        case .westin:               "The Westin"
        case .westinVacationClub:   "Westin Vacation Club"
        case .citizenM:             "CitizenM"
        }
    }
}
