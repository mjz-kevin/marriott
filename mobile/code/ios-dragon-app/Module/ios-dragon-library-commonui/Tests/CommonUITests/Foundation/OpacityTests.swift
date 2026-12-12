//
//  Test.swift
//  Common
//
//  Created by Alan Downs on 10/21/24.
//

import Testing
import SwiftUI
@testable import CommonUI

struct OpacityTests {

    @Test("Opacity Token Keys should match")
    func opacityTokenKeysTest() async throws {
        #expect(Color.Opacity.opacity07.rawValue == 0.07)
        #expect(Color.Opacity.opacity10.rawValue == 0.1)
        #expect(Color.Opacity.opacity20.rawValue == 0.2)
        #expect(Color.Opacity.opacity30.rawValue == 0.3)
        #expect(Color.Opacity.opacity40.rawValue == 0.4)
        #expect(Color.Opacity.opacity50.rawValue == 0.5)
    }
    
    @Test("Opacity Types should produce correct color with opacity")
    func opacityTokenColorAssetTest() async throws {
        let testColor = Color(red: 0.3, green: 0.4, blue: 0.5)
        
        #expect(testColor.opacity(from: .opacity10) == testColor.opacity(0.1))
    }
}
