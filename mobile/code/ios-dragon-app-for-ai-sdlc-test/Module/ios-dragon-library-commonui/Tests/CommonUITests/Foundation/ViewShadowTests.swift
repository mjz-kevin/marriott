//
//  Test.swift
//  Common
//
//  Created by Alan Downs on 10/21/24.
//

import Testing
import SwiftUI
@testable import CommonUI

struct ViewShadowTests {

    @Test("Shadow Type Values should match")
    func shadowTypeValuesTest() {
        #expect(ViewShadowModifier.ShadowType.shadow01.values.count == 1)
        #expect(ViewShadowModifier.ShadowType.shadow01.values.first! == (x: 0, y: 7, radius: 20, color: Color(.shadow01)))
        
        #expect(ViewShadowModifier.ShadowType.shadow02.values.count == 1)
        #expect(ViewShadowModifier.ShadowType.shadow02.values.first! == (x: 0, y: 4, radius: 20, color: Color(.shadow02)))
        
        #expect(ViewShadowModifier.ShadowType.shadow03.values.count == 1)
        #expect(ViewShadowModifier.ShadowType.shadow03.values.first! == (x: 0, y: 4, radius: 14, color: Color(.shadow03)))
        
        #expect(ViewShadowModifier.ShadowType.shadow04.values.count == 1)
        #expect(ViewShadowModifier.ShadowType.shadow04.values.first! == (x: 0, y: 2, radius: 10, color: Color(.shadow04)))
        
        #expect(ViewShadowModifier.ShadowType.shadow05.values.count == 3)
        #expect(ViewShadowModifier.ShadowType.shadow05.values[0] == (x: 0, y: 4, radius: 4, color: Color(.shadow0501)))
        #expect(ViewShadowModifier.ShadowType.shadow05.values[1] == (x: 0, y: 4, radius: 4, color: Color(.shadow0502)))
        #expect(ViewShadowModifier.ShadowType.shadow05.values[2] == (x: 1, y: 4, radius: 10, color: Color(.shadow0503)))
    }
}
