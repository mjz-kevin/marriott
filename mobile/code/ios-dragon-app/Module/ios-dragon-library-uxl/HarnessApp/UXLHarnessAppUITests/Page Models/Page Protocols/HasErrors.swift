//
//  HasErrors.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 11/10/25.
//

import UITestUtilities

protocol HasErrors: BasePage {

    // Verification
    func isErrorSnackBarShowing() throws -> Bool
}

@MainActor
extension HasErrors {

    @discardableResult
    func verifySnackBarMessage(matches label: String) -> Self {
        let message = app.descendant(
            withType: .staticText,
            id: "snackbarMessage"
        )
        assert(message.label, equals: label)
        return self
    }

    @discardableResult
    func dismissSnackbar() -> Self {
        app.descendant(withType: .button, id: "snackbarDismissButton")
            .forceTap()
        return self
    }
    
}
