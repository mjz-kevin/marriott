//
//  Opacity.swift
//  CommonUI
//
//  Created by Alan Downs on 10/14/24.
//

import SwiftUI

public extension Color {
    /// Defines opacity token types
    enum Opacity: Double, CaseIterable {
        case opacity07 = 0.07
        case opacity10 = 0.1
        case opacity20 = 0.2
        case opacity30 = 0.3
        case opacity40 = 0.4
        case opacity50 = 0.5
    }
    
    /// Opacity value corresponding to the token.  Applies the opacity to the originating color
    /// - Parameter opacityToken: Opacity value (token)
    /// - Returns: Origin color with the opacity applied
    func opacity(from opacityToken: Opacity) -> Color {
        return self.opacity(opacityToken.rawValue)
    }
}
