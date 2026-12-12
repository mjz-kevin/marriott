//
//  File.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/10/13.
//  

import SwiftUI
import CommonUI

extension ThemeStyle.GradientOverlay {
    static var discover: LinearGradient {
        LinearGradient(
            colors: [ColorPaletteToken.Standard.neutral00.colorValue.opacity(0),
                     ColorPaletteToken.Standard.neutral00.colorValue.opacity(0.55),
                     ColorPaletteToken.Standard.neutral00.colorValue.opacity(0.55)],
            startPoint: .top,
            endPoint: .bottom
        )
    }
}
