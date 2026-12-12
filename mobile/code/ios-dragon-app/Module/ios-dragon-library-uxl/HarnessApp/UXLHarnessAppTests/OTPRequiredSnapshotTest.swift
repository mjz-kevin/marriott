//
//  OTPRequiredSnapshotTest.swift
//  UXLHarnessAppTests
//
//  Created by Ryan Tan on 4/4/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import UXL

class OTPRequiredSnapshotTest: BaseSnapshot {

    func testOTPRequired() throws {
        let otp = OTPRequiredScreen(
            alternateCustomerId: "mockAltCustomerId.U1",
            securedCode: "",
            emailAddress: "mock@example.com",
            phoneNumbers: ["+xxxxxxxxxxx"],
            mfaOptions: ["OOB_SMS", "OTP_EMAIL"],
            sessionId: "mock_session_id_for_preview"
        )
        .previewFontLoading()
        .previewLocale()

        verifySnapshotColorScheme(otp)

    }
}
