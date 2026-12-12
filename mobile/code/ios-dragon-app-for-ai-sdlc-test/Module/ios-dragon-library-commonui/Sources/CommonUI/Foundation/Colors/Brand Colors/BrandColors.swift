//
//  Colors.swift
//  Common
//
//  Created by Alan Downs on 10/1/24.
//

import SwiftUI
import Common

public extension Color {
    /// Representation of the hotel brands with unique color schemes as outlined in: https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit
    /// Each brand maps to a corresponding color asset catalog with color sets that match the BrandColor type
    enum HotelBrand: String, CaseIterable {
        case acHotels = "ACHotels"
        case aloft = "Aloft"
        case apartmentsByMarriott = "ApartmentsByMarriott"
        case autographCollection = "AutographCollection"
        case bvlgari = "Bvlgari"
        case cityExpress = "CityExpress"
        case courtyard = "Courtyard"
        case deltaHotels = "DeltaHotels"
        case designHotels = "DesignHotels"
        case edition = "Edition"
        case element = "Element"
        case fairfield = "Fairfield"
        case fourPoints = "FourPoints"
        case fourPointsExpress = "FourPointsExpress"
        case gaylordHotels = "GaylordHotels"
        case jwMarriott = "JWMarriott"
        case leMeridien = "LeMeridien"
        case marriottExecutiveApartments = "MarriottExecutiveApartments"
        case marriottHotels = "MarriottHotels"
        case mgmCollection = "MGMCollection"
        case marriottVacationClub = "MarriottVacationClub"
        case moxyHotels = "MoxyHotels"
        case proteaHotels = "ProteaHotels"
        case renaissanceHotels = "RenaissanceHotels"
        case residenceInn = "ResidenceInn"
        case sheraton = "Sheraton"
        case sonder = "Sonder"
        case springhillSuites = "SpringhillSuites"
        case stRegis = "StRegis"
        case theRitzCarlton = "TheRitzCarlton"
        case theLuxuryCollection = "TheLuxuryCollection"
        case townePlaceSuites = "TownePlaceSuites"
        case tributePortfolio = "TributePortfolio"
        case wHotels = "WHotels"
        case westin = "Westin"
        case theRitzCarltonReserve = "TheRitzCarltonReserve"
        case sheratonVacationClub = "SheratonVacationClub"
        case westinVacationClub = "WestinVacationClub"
        case studioRes = "StudioRes"
        case seriesByMarriott = "SeriesByMarriott"
        case citizenM = "CitizenM"
        case outdoorCollection = "OutdoorCollection"

        /// Representation of the specific colors for hotel brands with custom color schemes as outlined in: https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=10374-1152&m=dev
        public enum BrandColor: String, CaseIterable, Sendable {
            case brandActionBackground
            case brandActionReverse
            case brandIcon
            case brandTextLink
            case brandBackground
        }
        
        /// Retrieves a specific color for hotels with defined color schemes
        /// - Parameter type: BrandColor type, specifies color category for the hotel color scheme
        /// - Returns: Designated color for the hotel brand and color type
        public func category(_ type: Color.HotelBrand.BrandColor) -> Color {
            return Color("\(self.rawValue)/\(type.rawValue)", bundle: .module)
        }
    }
    
    init?(brandCode: String) {
        guard let brand = Brand(rawValue: brandCode) else {
            return nil
        }
        self = brand.brandColor.category(.brandIcon)
    }
}
