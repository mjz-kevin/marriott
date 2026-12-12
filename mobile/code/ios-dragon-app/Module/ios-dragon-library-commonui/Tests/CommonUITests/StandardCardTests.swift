//
//  Test.swift
//  Common
//
//  Created by Alan Downs on 11/4/24.
//

import Testing
import SwiftUI
@testable import CommonUI

struct StandardCardTests {

    @Suite("Card Type Config Tests", .disabled("Color comparison tests do not work"))
    struct StandardCardTypeTests {
        let theme = DefaultTheme()
        
        @Test func type1ConfigTest() {
            let config = StandardCardType.type1.config(theme: theme)
            print("\(config.borderColor.hashValue) == \(theme.borderColor.cardBorderDefault.colorValue.hashValue)")
            #expect(config.borderColor == theme.borderColor.cardBorderDefault.colorValue)
            #expect(config.borderWidth == BorderStyleModifier.BorderWidth.borderWidthThin)
            #expect(config.borderStyle == BorderStyleModifier.BorderStyle.borderStyleSolid)
            #expect(config.borderRadius == BorderStyleModifier.BorderRadius.borderRadiusLarge)
            #expect(config.background == theme.backgroundColor.cardBackground.colorValue)
            #expect(config.shadow == ViewShadowModifier.ShadowType.shadow02)
        }
        
        @Test func type2ConfigTest() {
            let config = StandardCardType.type2.config(theme: theme)
            #expect(config.borderColor == theme.borderColor.cardBorderDefault.colorValue)
            #expect(config.borderWidth == BorderStyleModifier.BorderWidth.borderWidthThin)
            #expect(config.borderStyle == BorderStyleModifier.BorderStyle.borderStyleSolid)
            #expect(config.borderRadius == BorderStyleModifier.BorderRadius.borderRadiusLarge)
            #expect(config.background == theme.backgroundColor.cardBackground.colorValue)
            #expect(config.shadow == ViewShadowModifier.ShadowType.shadow04)
        }
        
        @Test func type3ConfigTest() {
            let config = StandardCardType.type3.config(theme: theme)
            #expect(config.borderColor == theme.borderColor.cardBorderDefault.colorValue)
            #expect(config.borderWidth == BorderStyleModifier.BorderWidth.borderWidthThin)
            #expect(config.borderStyle == BorderStyleModifier.BorderStyle.borderStyleSolid)
            #expect(config.borderRadius == BorderStyleModifier.BorderRadius.borderRadiusCircle(radius: 0.0))
            #expect(config.background == theme.backgroundColor.cardBackground.colorValue)
            #expect(config.shadow == ViewShadowModifier.ShadowType.shadow02)
        }
        
        @Test func type4ConfigTest() {
            let config = StandardCardType.type4.config(theme: theme)
            #expect(config.borderColor == theme.borderColor.cardBorderDefault.colorValue)
            #expect(config.borderWidth == BorderStyleModifier.BorderWidth.borderWidthThin)
            #expect(config.borderStyle == BorderStyleModifier.BorderStyle.borderStyleDotted)
            #expect(config.borderRadius == BorderStyleModifier.BorderRadius.borderRadiusLarge)
            #expect(config.background == Color.clear)
            #expect(config.shadow == ViewShadowModifier.ShadowType.none)
        }
        
        @Test func type5ConfigDefaultTest() {
            let config = StandardCardType.type5().config(theme: theme)
            #expect(config.borderColor == theme.borderColor.cardBorderDefault.colorValue)
            #expect(config.borderWidth == BorderStyleModifier.BorderWidth.borderWidthThin)
            #expect(config.borderStyle == BorderStyleModifier.BorderStyle.borderStyleSolid)
            #expect(config.borderRadius == BorderStyleModifier.BorderRadius.borderRadiusCircle(radius: 1000))
            #expect(config.background == theme.backgroundColor.cardBackground.colorValue)
            #expect(config.shadow == ViewShadowModifier.ShadowType.shadow02)
        }
        
        @Test func type5ConfigWithColorTest() {
            let config = StandardCardType.type5(backgroundColor: Color.red).config(theme: theme)
            #expect(config.borderColor == theme.borderColor.cardBorderDefault.colorValue)
            #expect(config.borderWidth == BorderStyleModifier.BorderWidth.borderWidthThin)
            #expect(config.borderStyle == BorderStyleModifier.BorderStyle.borderStyleSolid)
            #expect(config.borderRadius == BorderStyleModifier.BorderRadius.borderRadiusCircle(radius: 1000))
            #expect(config.background == Color.red)
            #expect(config.shadow == ViewShadowModifier.ShadowType.shadow02)
        }
        
        @Test func type6ConfigTest() {
            let config = StandardCardType.type6.config(theme: theme)
            #expect(config.borderColor == theme.borderColor.cardBorderDefault.colorValue)
            #expect(config.borderWidth == BorderStyleModifier.BorderWidth.borderWidthThin)
            #expect(config.borderStyle == BorderStyleModifier.BorderStyle.borderStyleSolid)
            #expect(config.borderRadius == BorderStyleModifier.BorderRadius.borderRadiusSmall)
            #expect(config.background == theme.backgroundColor.cardBackground.colorValue)
            #expect(config.shadow == ViewShadowModifier.ShadowType.shadow02)
        }
        
        @Test func type7ConfigTest() {
            let config = StandardCardType.type7.config(theme: theme)
            #expect(config.borderColor == theme.borderColor.cardBorderDefault.colorValue)
            #expect(config.borderWidth == BorderStyleModifier.BorderWidth.borderWidthThin)
            #expect(config.borderStyle == BorderStyleModifier.BorderStyle.borderStyleDotted)
            #expect(config.borderRadius == BorderStyleModifier.BorderRadius.borderRadiusSmall)
            #expect(config.background == Color.clear)
            #expect(config.shadow == ViewShadowModifier.ShadowType.none)
        }
        
        @Test func type8ConfigTest() {
            let config = StandardCardType.type8.config(theme: theme)
            #expect(config.borderColor == theme.borderColor.borderAlternate.colorValue)
            #expect(config.borderWidth == BorderStyleModifier.BorderWidth.borderWidthThin)
            #expect(config.borderStyle == BorderStyleModifier.BorderStyle.borderStyleDotted)
            #expect(config.borderRadius == BorderStyleModifier.BorderRadius.borderRadiusXSmall)
            #expect(config.background == Color.clear)
            #expect(config.shadow == ViewShadowModifier.ShadowType.none)
        }
        
        @Test func type9ConfigTest() {
            let config = StandardCardType.type9.config(theme: theme)
            #expect(config.borderColor == theme.borderColor.borderDefault.colorValue)
            #expect(config.borderWidth == BorderStyleModifier.BorderWidth.borderWidthThin)
            #expect(config.borderStyle == BorderStyleModifier.BorderStyle.borderStyleSolid)
            #expect(config.borderRadius == BorderStyleModifier.BorderRadius.borderRadiusLarge)
            #expect(config.background == Color.clear)
            #expect(config.shadow == ViewShadowModifier.ShadowType.none)
        }
        
        @Test func type10ConfigTest() {
            let config = StandardCardType.type10.config(theme: theme)
            #expect(config.borderColor == theme.borderColor.cardBorderDefault.colorValue)
            #expect(config.borderWidth == BorderStyleModifier.BorderWidth.borderWidthThin)
            #expect(config.borderStyle == BorderStyleModifier.BorderStyle.borderStyleSolid)
            #expect(config.borderRadius == BorderStyleModifier.BorderRadius.borderRadiusLarge)
            #expect(config.background == Color.clear)
            #expect(config.shadow == ViewShadowModifier.ShadowType.none)
        }
    }
}

extension UIColor {
    func equals(_ object: Any?) -> Bool {
        guard let rhs = object as? UIColor else { return false }
        
        var lhsR: CGFloat = 0
        var lhsG: CGFloat = 0
        var lhsB: CGFloat = 0
        var lhsA: CGFloat = 0
        getRed(&lhsR, green: &lhsG, blue: &lhsB, alpha: &lhsA)
        
        var rhsR: CGFloat = 0
        var rhsG: CGFloat = 0
        var rhsB: CGFloat = 0
        var rhsA: CGFloat = 0
        rhs.getRed(&rhsR, green: &rhsG, blue: &rhsB, alpha: &rhsA)
        
        return  lhsR == rhsR && lhsG == rhsG && lhsB == rhsB && lhsA == rhsA
    }
}
