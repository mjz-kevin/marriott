//
//  BrandLogo.swift
//  CommonUI
//
//  Created by Nobel on 2025/9/9.
//

import SwiftUI
import Common

/// `BrandLogo` is now a typealias for `Brand` (defined in Common).
/// The logo mapping is provided via the `Brand` extension below.
public typealias BrandLogo = Brand

extension Brand {
    var logo: Logo {
        switch self {
        case .acHotels:
            .acHotels
        case .aloft:
            .aloft
        case .apartmentsByMarriott:
            .apartmentsByMarriott
        case .autographCollection:
            .autographCollection
        case .bvlgari:
            .bvlgari
        case .cityExpress:
            .cityExpress
        case .courtyard:
            .courtyard
        case .deltaHotels:
            .deltaHotels
        case .designHotels:
            .designHotels
        case .edition:
            .edition
        case .element:
            .element
        case .fairfield:
            .fairfield
        case .fourPoints:
            .fourPoints
        case .fourPointsFlex:
            .fourPointsFlex
        case .gaylordHotels:
            .gaylordHotels
        case .homesAndVillas:
            .homesAndVillas
        case .jwMarriott:
            .jwMarriott
        case .leMeridien:
            .leMeridien
        case .marriott:
            .marriott
        case .marriottExecutiveApartments:
            .marriottExecutiveApartments
        case .marriottVacationClub:
            .marriottVacationClub
        case .mgmCollection:
            .mgmCollection
        case .moxyHotels:
            .moxyHotels
        case .outdoorCollection:
            .outdoorCollection
        case .proteaHotels:
            .proteaHotels
        case .renaissanceHotels:
            .renaissanceHotels
        case .residenceInn:
            .residenceInn
        case .seriesByMarriott:
            .seriesByMarriott
        case .sheraton:
            .sheraton
        case .sheratonVacationClub:
            .sheratonVacationClub
        case .sonder:
            .sonder
        case .springhillSuites:
            .springhillSuites
        case .studiores:
            .studiores
        case .stRegis:
            .stRegis
        case .theLuxuryCollection:
            .theLuxuryCollection
        case .theRitzCarlton:
            .theRitzCarlton
        case .towneplaceSuites:
            .towneplaceSuites
        case .tributePortfolio:
            .tributePortfolio
        case .wHotels:
            .wHotels
        case .westin:
            .westin
        case .westinVacationClub:
            .westinVacationClub
        case .citizenM:
            .citizenM
        }
    }

    /// Returns all brands belonging to the given tier (convenience alias for `Brand.brands(for:)`).
    public static func logos(for tier: BrandTier) -> [Brand] {
        brands(for: tier)
    }
}

public enum PropertyLogo: String, CaseIterable {
    // https://www.figma.com/design/krMl3o9ok1UYZ7ff2vtWhU/GC-System?node-id=2451-34317&t=Tldmr0NaR9NA0hUg-1
    case theRitzCarltonHotelArtsBarcelona = "BCNRZ"
    case theRitzCarltonResidencesWaikikiBeach = "HNLRR"
    case theRitzCarltonPenhaLongaResort = "LISRZ"
    case theRitzCarltonAlBustanPalace = "MCTRZ"
    case theRitzCarltonMontreal = "YULRM"
    case theRitzCarltonSharqVillageAndSpa = "DOHSQ"
    
    // Ritz-Carlton Reserve
    // https://www.ritzcarlton.com/en/hotels-and-resorts/ritz-carlton-reserve/
    // https://www.figma.com/design/krMl3o9ok1UYZ7ff2vtWhU/GC-System?node-id=2430-42348&t=Tldmr0NaR9NA0hUg-1
    case ritzCarltonReserveResidencesAtDoradoBeach = "SJUDB"
    case ritzCarltonReserveDoradoBeach = "SJUDO"
    case ritzCarltonReserveHigashiyama = "CTSRZ"
    case ritzCarltonReserveMandapa = "DPSUB"
    case ritzCarltonReserveNekajui = "LIRRZ"
    case ritzCarltonReserveNujuma = "EJHRZ"
    case ritzCarltonReservePhulayBay = "KBVRZ"
    case ritzCarltonReserveRissaiValley = "JZHRZ"
    case ritzCarltonReserveZadun = "SJDZR"
    
    var logo: Logo {
        switch self {
        case .theRitzCarltonHotelArtsBarcelona:
            .theRitzCarltonHotelArtsBarcelona
        case .theRitzCarltonResidencesWaikikiBeach:
            .theRitzCarltonResidencesWaikikiBeach
        case .theRitzCarltonPenhaLongaResort:
            .theRitzCarltonPenhaLongaResort
        case .theRitzCarltonAlBustanPalace:
            .theRitzCarltonAlBustanPalace
        case .theRitzCarltonMontreal:
            .theRitzCarltonMontreal
        case .theRitzCarltonSharqVillageAndSpa:
            .theRitzCarltonSharqVillageAndSpa
        case .ritzCarltonReserveResidencesAtDoradoBeach, .ritzCarltonReserveDoradoBeach:
            .ritzCarltonReserveDoradoBeach
        case .ritzCarltonReserveHigashiyama:
            .ritzCarltonReserveHigashiyama
        case .ritzCarltonReserveMandapa:
            .ritzCarltonReserveMandapa
        case .ritzCarltonReserveNekajui:
            .ritzCarltonReserveNekajui
        case .ritzCarltonReserveNujuma:
            .ritzCarltonReserveNujuma
        case .ritzCarltonReservePhulayBay:
            .ritzCarltonReservePhulayBay
        case .ritzCarltonReserveRissaiValley:
            .ritzCarltonReserveRissaiValley
        case .ritzCarltonReserveZadun:
            .ritzCarltonReserveZadun
        }
    }
    
    public static func include(property code: String) -> Bool {
        Self(code: code) != nil
    }
    
    public init?(code: String) {
        self.init(rawValue: code.uppercased())
    }
}
