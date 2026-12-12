//
//  SignInSnapshotTest.swift
//  UXLHarnessAppTests
//
//  Created by Ryan Tan on 4/4/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import UXL

class SignInSnapshotTest: BaseSnapshot {

    func testSignIn() throws {

        let signIn = SignInScreen()
            .previewFontLoading()
            .previewLocale()

        verifySnapshotColorScheme(signIn)
    }
}
