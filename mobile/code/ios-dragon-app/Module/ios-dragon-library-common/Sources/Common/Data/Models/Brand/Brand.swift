//
//  Brand.swift
//  Common
//
//  Created by jjin477 on 2026/2/13.
//

import Foundation

public enum Brand: String, Sendable, CaseIterable, Identifiable {
    case acHotels = "AR" // https://ac-hotels.marriott.com/
    case aloft = "AL" // https://aloft-hotels.marriott.com/
    case apartmentsByMarriott = "BA" // https://www.marriott.com/marriott-brands/apartments-by-marriott-bonvoy.mi
    case autographCollection = "AK" // https://autograph-hotels.marriott.com/
    case bvlgari = "BG" // https://www.bulgarihotels.com
    case cityExpress = "XE" // https://www.marriott.com/marriott-brands/city-express.mi
    case courtyard = "CY" // https://courtyard.marriott.com/
    case deltaHotels = "DE" // https://delta-hotels.marriott.com/
    case designHotels = "DS" // https://design-hotels.marriott.com/
    case edition = "EB" // https://www.editionhotels.com/
    case element = "EL" // https://element-hotels.marriott.com/
    case fairfield = "FI" // http://fairfield.marriott.com/
    case fourPoints = "FP" // https://four-points.marriott.com/
    case fourPointsFlex = "XF" // https://www.marriott.com/marriott-brands/four-points-flex.mi
    case gaylordHotels = "GE" // https://www.marriott.com/gaylord-hotels/travel.mi
    case homesAndVillas = "HV" // https://homes-and-villas.marriott.com/
    case jwMarriott = "JW" // https://jw-marriott.marriott.com/
    case leMeridien = "MD" // https://le-meridien.marriott.com/
    case marriott = "MC" // https://marriott-hotels.marriott.com/
    case marriottExecutiveApartments = "ER" // https://www.marriott.com/executive-apartments/travel.mi
    case marriottVacationClub = "MV" // https://marriottvacationclub.marriott.com
    case mgmCollection = "MG" // https://www.marriott.com/marriott-brands/mgm-collection.mi
    case moxyHotels = "OX" // http://moxy-hotels.marriott.com/
    case proteaHotels = "PR" // https://protea.marriott.com/
    case renaissanceHotels = "BR" // https://renaissance-hotels.marriott.com/
    case residenceInn = "RI" // https://residence-inn.marriott.com/
    case seriesByMarriott = "SE" // TODO: New, TBC
    case sheraton = "SI" // https://sheraton.marriott.com/
    case sheratonVacationClub = "SV" // https://sheratonvacationclub.marriott.com
    case sonder = "SN" // https://www.sonder.com/partners/marriott/home?utm_source=marriott&utm_medium=brand-bar&utm_campaign=sonder-marriott
    case springhillSuites = "SH" // https://springhillsuites.marriott.com/
    case studiores = "RS" // https://www.marriott.com/brands/studiores.mi
    case stRegis = "XR" // https://st-regis.marriott.com/
    case theLuxuryCollection = "LC" // https://the-luxury-collection.marriott.com/
    case theRitzCarlton = "RZ" // https://www.ritzcarlton.com/
    case towneplaceSuites = "TS" // https://www.marriott.com/brands/towneplace-suites.mi
    case tributePortfolio = "TX" // https://tribute-portfolio.marriott.com/
    case wHotels = "WH" // https://w-hotels.marriott.com/
    case westin = "WI" // https://westin.marriott.com/
    case westinVacationClub = "WV" // https://westinvacationclub.marriott.com
    case outdoorCollection = "OC" // TODO: New, TBC
    case citizenM = "CM"

    public var id: String { rawValue }

    public init?(code: String) {
        self.init(rawValue: code.uppercased())
    }

    public var tier: BrandTier? {
        switch self {
        // MARK: Luxury [6]
        case .edition,
             .jwMarriott,
             .stRegis,
             .theLuxuryCollection,
             .theRitzCarlton,
             .wHotels:
                .luxury

        // MARK: Premium [12]
        case .autographCollection,
             .deltaHotels,
             .designHotels,
             .gaylordHotels,
             .leMeridien,
             .marriott,
             .marriottVacationClub,
             .mgmCollection,
             .renaissanceHotels,
             .sheraton,
             .tributePortfolio,
             .outdoorCollection,
             .westin:
                .premium

        // MARK: Select [8]
        case .citizenM,
             .fourPoints,
             .proteaHotels,
             .fairfield,
             .courtyard,
             .aloft,
             .acHotels,
             .moxyHotels,
             .springhillSuites:
                .select

        // MARK: Longer Stays [6]
        case .apartmentsByMarriott,
             .element,
             .marriottExecutiveApartments,
             .residenceInn,
             .studiores,
             .towneplaceSuites:
                .longerStays

        // MARK: MidScale to a tier [3]
        case .cityExpress,
             .fourPointsFlex,
             .seriesByMarriott:
                .midScale

        // MARK: Brands not yet assigned to a tier [5]
        case .sheratonVacationClub,
                .sonder,
                .bvlgari,
                .homesAndVillas,
                .westinVacationClub:
                    nil
        }
    }

    public static func brands(for tier: BrandTier) -> [Brand] {
        allCases.filter { $0.tier == tier }
    }
}

// MARK: - BrandTier convenience

extension BrandTier {
    public var brands: [Brand] {
        Brand.brands(for: self)
    }
}
