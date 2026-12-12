//
//  ConfirmYourIdentitySnapshotTest.swift
//  UXLHarnessAppTests
//
//  Created by Ryan Tan on 4/4/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import UXL

class ConfirmYourIdentitySnapshotTest: BaseSnapshot {

    func testConfirmIdentitySMS() throws {
        let confirmSMS = ConfirmYourIdentityScreen(
            sessionId: "",
            confirmBy: .sms
        )
        .previewLocale()
        .previewFontLoading()

        verifySnapshotColorScheme(confirmSMS)
    }

    func testConfirmIdentityEmail() throws {
        let confirmEmail = ConfirmYourIdentityScreen(
            sessionId: "",
            confirmBy: .email
        )

        .previewLocale()
        .previewFontLoading()

        verifySnapshotColorScheme(confirmEmail)
    }
}
