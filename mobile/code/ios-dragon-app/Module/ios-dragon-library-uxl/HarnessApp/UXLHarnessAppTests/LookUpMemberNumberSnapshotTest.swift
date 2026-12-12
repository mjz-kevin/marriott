//
//  LookUpMemberNumberSnapshotTest.swift
//  UXLHarnessAppTests
//
//  Created by Ryan Tan on 4/4/25.
//

import SnapshotTesting
import SwiftUI
import XCTest
@testable import UXL

class LookUpMemberNumberSnapshotTest: BaseSnapshot {
    
    func testLookUpMemberNumber() throws {
        let lookUp = LookUpMemberNumberScreen()
            .previewLocale()
            .previewFontLoading()
        
        verifySnapshotColorScheme(lookUp)
    }
}
