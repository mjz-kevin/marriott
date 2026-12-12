//
//  EnrollmentSnapshotTest.swift
//  UXLHarnessAppTests
//
//  Created by Ryan Tan on 4/3/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import UXL

class EnrollmentSnapshotTest: BaseSnapshot {

    func testEnrollmentWithConsent() throws {

        @State var input: EnrollmentInputForm = .init()
        
        let consent = EnrollmentScreen()
            .previewLocale()
            .previewFontLoading()

        verifySnapshotColorScheme(
            consent,
            on: .init(
                safeArea: .zero,
                size: .init(width: 480, height: 1300),
                traits: .init()
            )
        )

    }
}
