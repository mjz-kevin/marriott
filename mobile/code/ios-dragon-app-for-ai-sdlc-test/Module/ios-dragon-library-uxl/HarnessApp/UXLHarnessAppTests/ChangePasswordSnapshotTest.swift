//
//  ChangePasswordSnapshotTest.swift
//  UXLHarnessAppTests
//
//  Created by Ryan Tan on 4/4/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import UXL

class ChangesPasswordSnapshotTest: BaseSnapshot {

    func testCompleteChangePassword() throws {
        let completeChangePassword = CompleteChangePasswordScreen(
            model: .init(
                username: "",
                firstName: "",
                lastName: "",
                country: "",
                token: "",
                transactionId: "",
                email: "aaa@123.com",
                isEmailExists: true
            )
        )
        .previewLocale()
        .previewFontLoading()

        verifySnapshotColorScheme(
            completeChangePassword,
            on: .init(
                safeArea: .zero,
                size: .init(width: 480, height: 900),
                traits: .init()
            )
        )
    }
}
