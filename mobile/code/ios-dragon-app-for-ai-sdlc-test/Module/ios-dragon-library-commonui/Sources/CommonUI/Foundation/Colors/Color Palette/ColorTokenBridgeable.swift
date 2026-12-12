//
//  File.swift
//  Common
//
//  Created by Alan Downs on 10/9/24.
//

import SwiftUI

/// Defines values necessary for bridging color tokens (names and values in ColorPalette asset catalog) to SwiftUI Color and UIColor.  Provides default computed vars for automatic conformance if the implementation adheres to an enum type with a String raw value.
public protocol ColorTokenBridgeable {
    var colorValue: Color { get }
    var uiColor: UIColor { get }
}

public extension ColorTokenBridgeable where Self: RawRepresentable, Self.RawValue == String {
    /// Color value of the palette token contained in the ColorPalette assset catalog
    var colorValue: Color {
        return Color(self.rawValue, bundle: Bundle.module)
    }
    
    /// UIColor value of the palette token contained in the ColorPalette asset catalog
    var uiColor: UIColor {
        return UIColor(self.colorValue)
    }
}
