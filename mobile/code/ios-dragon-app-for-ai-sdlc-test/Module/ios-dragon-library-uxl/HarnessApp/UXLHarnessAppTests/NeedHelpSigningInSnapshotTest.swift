//
//  NeedHelpSigningInSnapshotTest.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 4/4/25.
//

import SnapshotTesting
import SwiftUI
import XCTest
@testable import UXL

class NeedHelpSigningInSnapshotTest: BaseSnapshot {
    
    func testNeedHelpSigningIn() throws {
        
        let signInHelp = NeedHelpSigningInScreen()
            .previewFontLoading()
            .previewLocale()
        
        verifySnapshotColorScheme(signInHelp)
    }
}
