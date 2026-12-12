//
//  File.swift
//  Common
//
//  Created by Alan Downs on 10/4/24.
//

import SwiftUI

/// Defines an interface for providing a SwiftUI Color and UIColor which respects the current color scheme  from defined discrete light and dark mode colors.  Default implementations are provided for retriving the color values.  LightColor and DarkColor need to be specified.
public protocol UnifiedColorSchemeColor: Sendable {
    var uiColorValue: UIColor { get }
    var colorValue: Color { get }
    var lightColor: UIColor { get }
    var darkColor: UIColor { get }
}

public extension UnifiedColorSchemeColor {
    /// UIColor based on color scheme (either light or dark color)
    var uiColorValue: UIColor {
        return UIColor { traitCollection in
            return traitCollection.userInterfaceStyle == .light ? self.lightColor : self.darkColor
        }
    }
    
    /// SwiftUI Color based on color scheme (either light or dark color)
    var colorValue: Color {
        return Color(self.uiColorValue)
    }
}

/// Implementation of a UnifiedColorSchemeColor, used for providing a single point to get the UIColor/Color value respecting the current color scheme.
public struct UnifiedColor: UnifiedColorSchemeColor {
    public var lightColor: UIColor
    public var darkColor: UIColor
    
    /// Creates a UnifiedColor based on UIColor values.
    /// - Parameters:
    ///   - lightColor: UIColor value to use when the color scheme is light
    ///   - darkColor: UIColor value to use when the color scheme is dark
    public init(lightColor: UIColor, darkColor: UIColor) {
        self.lightColor = lightColor
        self.darkColor = darkColor
    }
    
    /// Creates a UnifiedColor based on ColorToken values as specified in the figma design system
    /// - Parameters:
    ///   - lightColorToken: ColorToken value to use when the color scheme is light
    ///   - darkColorToken: ColorToken value to use when the color scheme is dark
    public init(lightColorToken: ColorTokenBridgeable, darkColorToken: ColorTokenBridgeable) {
        self.lightColor = lightColorToken.uiColor
        self.darkColor = darkColorToken.uiColor
    }
}

