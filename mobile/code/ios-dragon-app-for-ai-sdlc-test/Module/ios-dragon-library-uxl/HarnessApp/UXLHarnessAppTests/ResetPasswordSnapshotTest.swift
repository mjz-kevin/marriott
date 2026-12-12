//
//  ResetPasswordSnapshotTest.swift
//  UXLHarnessAppTests
//
//  Created by Ryan Tan on 4/4/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import UXL

class ResetPasswordSnapshotTest: BaseSnapshot {

    func testResetPassword() throws {
        let resetPassword = ResetPasswordScreen()
            .previewFontLoading()
            .previewLocale()

        verifySnapshotColorScheme(resetPassword)
    }

    func testResetPasswordByMail() throws {
        let resetPasswordByMail = ResetPasswordByMailScreen()
            .previewFontLoading()
            .previewLocale()

        verifySnapshotColorScheme(resetPasswordByMail)
    }

}
