//
//  Test.swift
//  Common
//
//  Created by Alan Downs on 11/4/24.
//

import Testing
import SwiftUI
@testable import CommonUI

struct StandardViewTests {
    
    @Suite("ViewTypeConfig tests", .disabled("Color comparison tests do not work"))
    struct ViewTypeConfigTests {
        let theme = DefaultTheme()
        
        @Test func type1ConfigTest() {
            let config = StandardViewType.type1.config(theme: theme)
            #expect(config.borderColor == theme.borderColor.cardBorderDefault.colorValue)
            #expect(config.borderWidth == BorderStyleModifier.BorderWidth.borderWidthThin)
            #expect(config.borderStyle == BorderStyleModifier.BorderStyle.borderStyleSolid)
            #expect(config.borderRadius == BorderStyleModifier.BorderRadius.borderRadiusLarge)
            #expect(config.background == theme.backgroundColor.cardBackground.colorValue)
            #expect(config.shadow == ViewShadowModifier.ShadowType.shadow02)
        }
        
        @Test func type2ConfigTest() {
            let config = StandardViewType.type2.config(theme: theme)
            #expect(config.borderColor == theme.borderColor.borderAlternate.colorValue)
            #expect(config.borderWidth == BorderStyleModifier.BorderWidth.borderWidthThin)
            #expect(config.borderStyle == BorderStyleModifier.BorderStyle.borderStyleDotted)
            #expect(config.borderRadius == BorderStyleModifier.BorderRadius.borderRadiusSmall)
            #expect(config.background == Color.clear)
            #expect(config.shadow == ViewShadowModifier.ShadowType.none)
        }
        
        @Test func type3ConfigTest() {
            let config = StandardViewType.type3.config(theme: theme)
            #expect(config.borderColor == Color.clear)
            #expect(config.borderWidth == BorderStyleModifier.BorderWidth.borderWidthThin)
            #expect(config.borderStyle == BorderStyleModifier.BorderStyle.borderStyleSolid)
            #expect(config.borderRadius == BorderStyleModifier.BorderRadius.borderRadiusMedium)
            #expect(config.background == theme.backgroundColor.baseBackground.colorValue)
            #expect(config.shadow == ViewShadowModifier.ShadowType.none)
        }
    }
}
