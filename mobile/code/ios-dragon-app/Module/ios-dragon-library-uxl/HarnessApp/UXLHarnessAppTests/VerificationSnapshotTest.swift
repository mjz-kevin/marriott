//
//  VerificationSnapshotTest.swift
//  UXLHarnessAppTests
//
//  Created by Ryan Tan on 11/5/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import UXL

class VerificationSnapshotTest: BaseSnapshot {

    func testVerifyId() throws {

        let verifyId = VerificationScreen(
            type: .init(
                enrollmentInput: .init(),
                transactionId: "",
                completion: {}
            )
        )
        .previewFontLoading()
        .previewLocale()

        verifySnapshotColorScheme(verifyId)
    }

    func testVerifyPhone() throws {

        let verifyPhone = VerificationScreen(
            type: .init(
                activateAccountInput: .init(
                    memberNumber: "",
                    firstName: "",
                    lastName: "",
                    country: "",
                    postCode: nil
                ),
                transactionId: "",
                completion: {

                }
            )
        )
        .previewFontLoading()
        .previewLocale()

        verifySnapshotColorScheme(verifyPhone)
    }
}
