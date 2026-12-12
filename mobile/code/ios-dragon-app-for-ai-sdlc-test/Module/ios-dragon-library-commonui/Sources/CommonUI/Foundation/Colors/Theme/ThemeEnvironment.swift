//
//  File.swift
//  Common
//
//  Created by Alan Downs on 10/9/24.
//

import SwiftUI
import Common

public extension EnvironmentValues {
    /// Environment Key value for theme.  Allows views to easily access the theme defined in the global view context.
    @Entry var colorTheme: Theme = defaultColorTheme
    static let defaultColorTheme = DefaultTheme()
    
    @Entry var hotelBrand: Color.HotelBrand? = nil
    
    @Entry var loyaltyTier: LoyaltyTier? = nil
}

public extension View {
    /// .colorTheme view modifier.  Sets a new environment key theme value into the global view context
    /// - Parameter theme: New theme value to set
    /// - Returns: View with the new theme environment key set
    func colorTheme(_ theme: Theme) -> some View {
        environment(\.colorTheme, theme)
    }
    
    func hotelBrand(_ hotelBrand: Color.HotelBrand) -> some View {
        environment(\.hotelBrand, hotelBrand)
    }
    
    func hotelBrand(from propertyCode: String?) -> some View {
        environment(\.hotelBrand, propertyCode.flatMap(Brand.init(rawValue:))?.brandColor)
    }
    
    func loyaltyTier(_ tier: LoyaltyTier? = nil) -> some View {
        environment(\.loyaltyTier, tier)
    }
}
