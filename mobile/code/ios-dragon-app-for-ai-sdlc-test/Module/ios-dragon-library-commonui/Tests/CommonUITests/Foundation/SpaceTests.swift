//
//  Test.swift
//  Common
//
//  Created by Alan Downs on 10/21/24.
//

import Testing
@testable import CommonUI

struct SpaceTests {
    @Test("Space Token size should match")
    func spaceTokenSizeTests() {
        #expect(SpaceToken.spaceSmall.size == 4)
        #expect(SpaceToken.spaceMedium.size == 8)
        #expect(SpaceToken.spaceDemiLarge.size == 12)
        #expect(SpaceToken.spaceLarge.size == 16)
        #expect(SpaceToken.demiXLarge.size == 24)
        #expect(SpaceToken.spaceXLarge.size == 32)
        #expect(SpaceToken.spaceXXLarge.size == 64)
        #expect(SpaceToken.spaceXXXLarge.size == 128)
        #expect(SpaceToken.spaceJumbo.size == 256)
    }
}
