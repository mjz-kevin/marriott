//
//  Test.swift
//  Common
//
//  Created by Alan Downs on 10/21/24.
//

import Testing
@testable import CommonUI

struct BorderTests {
    
    @Suite("Border Dash Validation")
    struct BorderDashTests {
        @Test func borderStyleSolidTest() async throws {
            let values = BorderStyleModifier.BorderStyle.borderStyleSolid.borderDash
            #expect(values == [1, 0])
        }
        
        @Test func borderStyleDottedest() async throws {
            let values = BorderStyleModifier.BorderStyle.borderStyleDotted.borderDash
            #expect(values == [2, 6])
        }
    }
    
    @Suite("Border Width Validation")
    struct BorderWidthTests {
        @Test func borderWidthHairlineTest() async throws {
            let width = BorderStyleModifier.BorderWidth.borderWidthHairline.width
            #expect(width == 0.5)
        }
        
        @Test func borderWidthThinTest() async throws {
            let width = BorderStyleModifier.BorderWidth.borderWidthThin.width
            #expect(width == 1.0)
        }
        
        @Test func borderWidthStandardTest() async throws {
            let width = BorderStyleModifier.BorderWidth.borderWidthStandard.width
            #expect(width == 1.5)
        }
        
        @Test func borderWidthMediumTest() async throws {
            let width = BorderStyleModifier.BorderWidth.borderWidthMedium.width
            #expect(width == 2.0)
        }
        
        @Test func borderWidthThickTest() async throws {
            let width = BorderStyleModifier.BorderWidth.borderWidthThick.width
            #expect(width == 4.0)
        }
    }
    
    @Suite("Border Radius Validation")
    struct BorderRadiusTests {
        @Test func borderRadiusXXSmallTest() async throws {
            let radius = BorderStyleModifier.BorderRadius.borderRadiusXXSmall.radius
            #expect(radius == 2.0)
        }
        
        @Test func borderRadiusXSmallTest() async throws {
            let radius = BorderStyleModifier.BorderRadius.borderRadiusXSmall.radius
            #expect(radius == 4.0)
        }
        
        @Test func borderRadiusSmallTest() async throws {
            let radius = BorderStyleModifier.BorderRadius.borderRadiusSmall.radius
            #expect(radius == 6.0)
        }
        
        @Test func borderRadiusMediumTest() async throws {
            let radius = BorderStyleModifier.BorderRadius.borderRadiusMedium.radius
            #expect(radius == 8.0)
        }
        
        @Test func borderRadiusLargeTest() async throws {
            let radius = BorderStyleModifier.BorderRadius.borderRadiusLarge.radius
            #expect(radius == 14.0)
        }
        
        @Test func borderRadiusXLargeTest() async throws {
            let radius = BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius
            #expect(radius == 24.0)
        }
        
        @Test func borderRadiusCircleTests() async throws {
            let radius = BorderStyleModifier.BorderRadius.borderRadiusCircle(radius: 100.0).radius
            #expect(radius == 50.0)
        }
        
        @Test func borderRadiusCardSharpTests() async throws {
            let radius = BorderStyleModifier.BorderRadius.borderRadiusCardSharp.radius
            #expect(radius == 0.0)
        }
        
        @Test func borderRadiusCardDefaultsTests() async throws {
            let radius = BorderStyleModifier.BorderRadius.borderRadiusCardDefault.radius
            #expect(radius == 14.0)
        }
        
        @Test func borderRadiusCardSmallTests() async throws {
            let radius = BorderStyleModifier.BorderRadius.borderRadiusCardSmall.radius
            #expect(radius == 6.0)
        }
        
        @Test func borderRadiusAllCasesTests() async throws {
            let allCases: [BorderStyleModifier.BorderRadius] = [
                .borderRadiusXXSmall,
                .borderRadiusXSmall,
                .borderRadiusSmall,
                .borderRadiusMedium,
                .borderRadiusLarge,
                .borderRadiusXLarge,
                .borderRadiusCircle(radius: 0),
                .borderRadiusCardSharp,
                .borderRadiusCardDefault,
                .borderRadiusCardSmall
            ]
            
            let radiusAllCases = BorderStyleModifier.BorderRadius.allCases
            
            #expect(allCases == radiusAllCases)
        }
    }
    
    @Suite("BorderStyleModifier Validation")
    struct BorderStyleModifierTests {
        @MainActor @Test func borderStyleModifierInitTest() {
            let modifier = BorderStyleModifier(color: .red, borderStyle: .borderStyleSolid, borderWidth: .borderWidthHairline, borderRadius: .borderRadiusCardDefault)
            
            #expect(modifier.color == .red)
            #expect(modifier.borderStyle == .borderStyleSolid)
            #expect(modifier.borderWidth == .borderWidthHairline)
            #expect(modifier.borderRadius == .borderRadiusCardDefault)
        }
    }
}


