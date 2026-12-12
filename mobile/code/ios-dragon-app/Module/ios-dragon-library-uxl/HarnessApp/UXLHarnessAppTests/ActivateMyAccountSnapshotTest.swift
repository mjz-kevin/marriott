//
//  ActivateMyAccountSnapshotTest.swift
//  UXLHarnessAppTests
//
//  Created by Ryan Tan on 4/3/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import UXL

class ActivateMyAccountSnapshotTest: BaseSnapshot {

    func testActivateAccount() throws {

        let activateAccount = ActivateMyAccountScreen()
            .previewLocale()
            .previewFontLoading()

        verifySnapshotColorScheme(activateAccount)
    }

    func testActivateAccountPassword() throws {

        let activateAccountPassword = ActiveMyAccountPasswordScreen(
            model:
                .init(
                    memberNumber: "1234212",
                    firstName: "123",
                    lastName: "231",
                    country: "CN",
                    email: "2341@123.com",
                    phone: "123 2134 2344",
                    postCode: ""
                )
        )
        .previewLocale()
        .previewFontLoading()

        verifySnapshotColorScheme(
            activateAccountPassword,
            on: .init(
                safeArea: .zero,
                size: .init(width: 480, height: 900),
                traits: .init()
            )
        )
    }

}
