//
//  Test.swift
//  Common
//
//  Created by Alan Downs on 10/21/24.
//

import Testing
import XCTest
import SwiftUI
@testable import CommonUI

struct ColorTokenBridgeableTests {
    // Enum to facilitate testing protocol conformance and default implementations
    fileprivate enum ColorTokenBridgeableColor: String, ColorTokenBridgeable {
        case neutral00 = "neutral-00"
        case neutral10 = "neutral-10"
    }
    
    @Suite("ColorTokenBridgeable Protocol Tests")
    struct ColorTokenBridgeableProtcolTests {
        @Test("ColorTokenBridgeable enum conformance and default implmentations", .disabled("Unreliable test for bridging to UIKit"))
        func colorTokenBridgeableTests() async throws {
            #expect(ColorTokenBridgeableColor.neutral00.colorValue == ColorPaletteToken.Standard.neutral00.colorValue)
            #expect(ColorTokenBridgeableColor.neutral00.uiColor == ColorPaletteToken.Standard.neutral00.uiColor)
        }
    }
    
    @Suite("UnifiedColorScheme Protocol Tests")
    struct UnifiedColorSchemeColorTests {
        let testLightUIColor = UIColor(red: 0, green: 0, blue: 0, alpha: 1)
        let testLightColor = Color(red: 0, green: 0, blue: 0)
        let testDarkUIColor = UIColor(red: 1, green: 1, blue: 1, alpha: 1)
        let testDarkColor = Color(red: 1, green: 1, blue: 1)
        
        @Test("Unified Color Scheme Implementation UIColor Init Tests")
        func unifiedColorSchemeInitFromUIColorTests() async throws {
            let unifiedColor = UnifiedColor(lightColor: testLightUIColor, darkColor: testDarkUIColor)
            
            #expect(unifiedColor.lightColor == testLightUIColor)
            #expect(unifiedColor.darkColor == testDarkUIColor)
        }
        
        @Test("Unified Color Scheme Implementation Color Token Init Tests")
        func unifiedColorSchemeInitFromColorTokenTests() async throws {
            let unifiedColor = UnifiedColor(lightColorToken: ColorTokenBridgeableColor.neutral00, darkColorToken: ColorTokenBridgeableColor.neutral10)
            
            #expect(unifiedColor.lightColor == ColorPaletteToken.Standard.neutral00.uiColor)
            #expect(unifiedColor.darkColor == ColorPaletteToken.Standard.neutral10.uiColor)
        }
        
        // can this be tested? XCUIDevice not accessible in unit tests
//        @Test("Unified Color Scheme Default Implementation Color Value Tests")
//        @MainActor func unifiedColorSchemeValueTests() async throws {
//            let unifiedColor = UnifiedColor(lightColor: testLightUIColor, darkColor: testDarkUIColor)
//            
//            XCUIDevice.shared.appearance = .light
//            #expect(unifiedColor.uiColorValue == testLightUIColor)
//            #expect(unifiedColor.colorValue == testLightColor)
//            
//            XCUIDevice.shared.appearance = .dark
//            #expect(unifiedColor.uiColorValue == testDarkUIColor)
//            #expect(unifiedColor.colorValue == testDarkColor)
//        }
    }

}

