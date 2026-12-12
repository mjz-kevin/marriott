# ios-dragon-library-uitest

A comprehensive iOS UI testing library for XCTest, designed to simplify UI test development.

[![Swift 6.0+](https://img.shields.io/badge/Swift-6.0+-orange.svg)](https://swift.org)
[![iOS 18+](https://img.shields.io/badge/iOS-18+-blue.svg)](https://www.apple.com/ios/)

## Features

- **Type-Safe Page Objects**: Enum-based element mapping with compile-time safety
- **Mock Server**: GraphQL/REST mocking with variable matching
- **Smart Element Queries**: Wait for states, verified taps, intelligent scrolling
- **Test Users**: Pre-configured accounts (Member → Ambassador Elite)
- **Specialized Controls**: Pickers, date pickers, switches, keyboard management
- **Bilingual Support**: English and Chinese locales
- **Fluent Assertions**: Chainable assertion methods

## Installation

Add via Xcode: **File → Add Package Dependencies** → Enter repository URL

Or add to `Package.swift`:
```swift
dependencies: [
    .package(url: "https://github.com/yourusername/ios-dragon-library-uitest.git", from: "1.0.0")
]
```

## Quick Start

### 1. Create a Test Case

```swift
import XCTest
import UITestUtilities
import CoreTestUtilities

class LoginTests: TestCase {
    func testLoginWithGoldEliteMember() throws {
        let loginPage = LoginPage(app: app)

        loginPage
            .assertIsShowing()
            .loginWith(
                emailMember: TestUsers.goldElite.email,
                password: TestUsers.goldElite.password
            )

        let homePage = HomePage(app: app)
        try homePage.assertIsShowing()
    }
}
```

### 2. Define a Page Object

```swift
class LoginPage: BasePageObject<LoginPage.Elements> {
    enum Elements: String, ElementMappable {
        case emailField = "userNameField"
        case passwordField = "passwordField"
        case signInButton = "signInButton"

        var elementType: XCUIElement.ElementType {
            switch self {
            case .emailField: return .textField
            case .passwordField: return .secureTextField
            case .signInButton: return .button
            }
        }
    }

    override func isShowing() throws -> Bool {
        return element(.signInButton).exists
    }

    func loginWith(emailMember: String, password: String) -> Self {
        element(.emailField).enterText(emailMember)
        element(.passwordField).enterText(password)
        element(.signInButton).tap()
        return self
    }
}
```

## Key Features

### Test Users
Pre-configured accounts across all loyalty tiers:
```swift
TestUsers.silverElite       // 99,999,999 points
TestUsers.goldElite         // 99,642,209 points
TestUsers.platinumElite     // 99,684,999 points
TestUsers.titaniumElite     // 99,876,832 points
TestUsers.ambassadorElite   // 99,926,832 points
```

### Mock Server
```swift
let mockServer = MockGraphQLServer(bundle: Bundle(for: type(of: self)))
try mockServer.start()

// Register mocks
mockServer.registerMockFile(named: "iOSChinaGuestProfileQuery")
mockServer.registerMockFile(
    named: "iOSChinaSignInUserQuery",
    variables: ["memberNumber": "526964228"]
)
```

### Element State Waiting
```swift
// Wait for specific states
submitButton.waitForState(.hittable, timeout: 5)
emailField.waitForState(.hasKeyboardFocus, timeout: 3)
```

### Verified Tap
```swift
// Ensures tap triggers UI change (with auto-retry)
button.forceTap(timeout: 5, attempts: 3)
```

### Smart Scrolling
```swift
tableView.scrollTo(
    element: targetCell,
    direction: .down,
    safeArea: true,  // Respects safe areas
    maxScroll: 10
)
```

### Keyboard Management
```swift
emailField.enterText("user@marriott.com")
app.dismissKeyboard()  // Tries multiple strategies
```

## Common Patterns

### Fluent Assertions
```swift
profilePage
    .assertIsShowing()
    .assertTrue(nameLabel.exists)
    .assert(pointsLabel.label, equals: "99,642,209")
```

### Element Order Verification
```swift
class HotelCardPage: BasePageObject<Elements>, OrderVerifiable {
    func verifyLayout() {
        verifyOrder([.name, .rating, .price], orientation: .vertical)
    }
}
```

### Container Scoping
```swift
let sheet = app.sheets.firstMatch
let filterPage = FilterPage(app: app, container: sheet)
```

## Requirements

- iOS 18.0+
- Swift 6.0+
- Xcode 16.0+
- Swifter 1.4.7+ (for mock server)

## License

[Your License Here]

---

**Built for the Dragon Platform**
