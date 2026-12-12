//
//  ScollableHStackTests.swift
//  Common
//
//  Created by Bain Kennedy on 10/22/24.
//

import Testing
import SwiftUI
@testable import CommonUI

struct ScrollableHStackTests {
    
    @Suite("ScrollableHStack Margin Tests")
    struct ScrollableHStackMarginTests {
        @Test func fixedWidthMediumMargin() {
            #expect(ScrollableHStackType.fixedWidthMedium.spacing == SpaceToken.spaceMedium.size)
        }
        
        @Test func fixedWidthLargeMargin() {
            #expect(ScrollableHStackType.fixedWidthLarge.spacing == SpaceToken.spaceLarge.size)
        }
        
        
        @Test("Response Width", arguments: [10, 20, 30, 40, 50]) func fullWidthResponseMargin(margin: CGFloat) {
            #expect(ScrollableHStackType.fullWidthResponsive(margin: margin).spacing == margin * 0.5 )
        }
        
    }
}
