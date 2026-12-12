# Common

A shared Swift package providing common utilities, data models, formatters, and base functionality for the Dragon iOS application modules.

## Overview

The Common library serves as the foundation layer for the Dragon iOS modular architecture, providing essential utilities, data models, and services that are shared across all modules.

## Installation

Add the Common library as a dependency in your `Package.swift`:

```swift
dependencies: [
    .package(path: "../ios-dragon-library-common")
]
```

## Architecture

The Common library is organized into several functional areas:

- **Capabilities** - Device capability detection (biometrics)
- **Data** - Configuration management and data models  
- **Formatters** - Date, number, and phone number formatting
- **Location** - Location and distance utilities
- **Utilities** - General-purpose utilities and extensions
- **Views** - Base environment and module entry views
- **DependencyInjection** - Lightweight dependency injection system

## API Reference

### Capabilities

#### BiometricSecurity

Provides biometric authentication detection and management.

```swift
import Common

// Detect available biometric type
let manager = BiometricAuthManager()
let biometricType = manager.detectBiometricType()

switch biometricType {
case .faceID:
    print("Face ID available")
case .touchID:
    print("Touch ID available")
case .none:
    print("No biometric authentication available")
}
```

**Types:**
- `BiometricType`: `.none`, `.touchID`, `.faceID`
- `BiometricAuthManager`: Main manager for biometric detection
- `BiometricAuthenticating`: Protocol for custom implementations

### Data Management

#### AppConfiguration

Manages application configuration with remote fetch, caching, and fallback support.

```swift
import Common

// Initialize service
let configService = AppConfigurationService()

// Load configuration (async)
let config = try await configService.loadConfiguration()

// Get specific link
let customerServiceLink = config.mobileNativeAppLinks.link(for: .customerService, locale: "zh")

// Check link availability
let hasChineseSupport = config.mobileNativeAppLinks.hasLink(for: .customerService, locale: "zh")
```

**Key Classes:**
- `AppConfigurationService`: Main service for configuration management
- `AppConfiguration`: Configuration data structure
- `MobileNativeAppLinks`: Link management with locale support
- `AppLinkName`: Enum of all available link types (70+ brand and service links)

#### AppLinkService

Higher-level service for building URLs with program and locale support.

```swift
import Common

let linkService = AppLinkService(configurationService: configService)

// Build URL with locale support
if let url = await linkService.buildURL(for: .customerService, locale: "zh", program: "bonvoy") {
    // Use the URL
}

// Check available locales
let locales = await linkService.availableLocales(for: .marriottBonvoyShops)
```

#### SwiftUI Environment Integration

Access AppConfiguration directly in SwiftUI views using the environment. The configuration automatically loads from the bundled JSON and updates with remote data in the background:

```swift
import Common
import SwiftUI

// No setup needed! Configuration loads automatically
struct MyApp: App {
    var body: some Scene {
        WindowGroup {
            ContentView()
            // AppConfiguration is immediately available with bundled data
            // and automatically updates with remote data when available
        }
    }
}

// Access in any view - always non-optional
struct MyView: View {
    @Environment(\.appConfig) var appConfig
    
    var body: some View {
        VStack {
            // Direct access to links - no optional unwrapping needed
            if let customerServiceLink = appConfig.mobileNativeAppLinks.link(for: .customerService, locale: "zh") {
                Link("Customer Service", destination: URL(string: customerServiceLink)!)
            }
            
            // Links are available immediately from bundled configuration
            if let bonvoyLink = appConfig.mobileNativeAppLinks.link(for: .marriottBonvoyShops) {
                Link("Bonvoy Shops", destination: URL(string: bonvoyLink)!)
            }
        }
    }
}

// Alternative: Use convenience methods on EnvironmentValues
struct AnotherView: View {
    @Environment(\.self) var environment
    
    var body: some View {
        VStack {
            // Convenience methods - cleaner syntax
            if let link = environment.link(for: .customerService, locale: "zh") {
                Link("Support", destination: URL(string: link)!)
            }
            
            // Check link availability
            if environment.hasLink(for: .customerService, locale: "zh") {
                Text("Chinese support available")
            }
            
            // Get available locales
            let locales = environment.availableLocales(for: .customerService)
            ForEach(locales, id: \.self) { locale in
                Text("Available in: \(locale)")
            }
        }
    }
}

// Optional: Manually refresh configuration
struct SettingsView: View {
    @Environment(\.self) var environment
    
    var body: some View {
        Button("Refresh Configuration") {
            Task {
                await SharedAppConfigurationManager.shared.refresh()
            }
        }
    }
}

// Optional: Override with custom configuration if needed
struct CustomConfigView: View {
    var body: some View {
        MyContentView()
            .appConfiguration(myCustomConfiguration)
    }
}
```

**Key Benefits:**
- **Immediate Availability**: Bundled configuration loads instantly on first access
- **Auto-Updates**: Remote configuration loads in background and updates automatically
- **No Optional Handling**: Configuration is always available, never nil
- **Zero Setup**: Works out of the box with no app-level configuration needed
- **Fallback Strategy**: Bundled → Cached → Remote with graceful degradation

#### Data Models

**Loyalty Models:**
```swift
import Common

// Loyalty tier with progression tracking
let tier = LoyaltyTier.platinum
print(tier.name) // "Platinum Elite"
print(tier.nightsRequired) // 50
print(tier.nextLoyaltyTier) // .titanium

// Get milestones for tier
let milestones = LoyaltyTier.loyaltyMilestones(for: .gold) // [0, 10, 25]

// Tier level types
let levelType = LoyaltyTierLevelType.PLATINUM_LIFETIME_MEMBER
print(levelType.loyaltyTier) // .platinum
print(levelType.isLifetime) // true
```

**Payment Models:**
```swift
import Common

let cardInfo = PaymentCardInfo(
    cardNumber: "1234567890123456",
    cardType: .visa,
    expirationMonth: 12,
    expirationYear: 2025,
    cardNickname: "My Visa",
    primaryCard: true
)
```

### Formatters

#### Date Formatting

```swift
import Common

let date = Date()

// Built-in formatters
let longFormat = date.string(format: .long)

// ISO8601 with fractional seconds
let isoString = date.iso8601WithFractional

// Date arithmetic
let futureDate = date.adding(.day, value: 7)

// Current date string for GraphQL
let currentDateString = String.currentDate
```

#### Date Parsing

```swift
import Common

// Parse various date formats
let date1 = DateParser.parse("2025-03-15T10:30:45.123Z")
let date2 = DateParser.parse("Mar 15, 2025")
let date3 = "2025-03-15".parsedDate

// Handles ISO8601 with/without fractional seconds and natural language
```

#### Number Formatting

```swift
import Common

let number = 1234
let formattedInt = number.string(format: .plain) // "1,234"

let double = 1234.56
let formattedDouble = double.string() // Uses .plain by default
```

#### Phone Number Formatting

```swift
import Common

let formatter = try PhoneNumberFormatter()

// Format phone number with auto-detection
if let phoneNumber = formatter.format("+1234567890") {
    print(phoneNumber.formatted) // "(234) 567-890"
    print(phoneNumber.formattedWithCountry) // "+1 (234) 567-890"
    print(phoneNumber.secureFormatForDisplay()) // "+1 (234) 567-•••0"
}

// Format with specific country
let phoneNumber = formatter.format(number: "1234567890", country: "US")
```

### Location & Distance

```swift
import Common
import CoreLocation

let coord1 = CLLocationCoordinate2D(latitude: 40.7128, longitude: -74.0060) // NYC
let coord2 = CLLocationCoordinate2D(latitude: 34.0522, longitude: -118.2437) // LA

// Calculate distance
let distanceInMeters = coord1.distance(to: coord2)

// Create measurement
let measurement = Measurement.distance(distanceInMeters)
```

### Utilities

#### Array Extensions

```swift
import Common

let array = [1, 2, 3]

// Safe subscripting
if let item = array[safe: 5] {
    print("Won't execute - index out of bounds")
} else {
    print("Safely handled out of bounds access")
}
```

#### Mapper System

Advanced utility for safely navigating nested data structures:

```swift
import Common

struct User {
    let profile: Profile?
    let orders: [Order]
}
struct Profile {
    let name: String?
    let address: Address?
}
struct Address {
    let street: String
}
struct Order {
    let items: [Item]
    let total: Double?
}
struct Item {
    let name: String
    let price: Double
}

let user: User = // ... your data

// Safe navigation with automatic error propagation
let streetName = try Mapper(from: user)
    .profile
    .address
    .street
    .getValue()

// Working with arrays
let itemNames = Mapper(from: user)
    .orders
    .items
    .name
    .getValues() // Returns [String]

// Find specific items
let expensiveItem = try Mapper(from: user)
    .orders
    .items
    .first { $0.price > 100.0 }
    .getValue()

// Validation
let validatedUser = try Mapper(from: user)
    .validate { $0.profile?.name != nil }
    .getValue()

// Convenient operators
let name = Mapper(from: user).profile.name^? // Optional extraction
let street = Mapper(from: user).profile.address.street ^?? "Unknown" // With default
```

### Dependency Injection

Lightweight actor-based dependency injection:

```swift
import Common

// Define injection key
struct DatabaseKey: InjectionKey {
    static var currentValue: DatabaseProtocol = MockDatabase()
}

// Register dependency
let container = InjectedActors.shared
await container.register(DatabaseKey.self, value: RealDatabase())

// Resolve dependency
let database = await container.resolve(DatabaseKey.self)
```

### Views & Environment

#### Module Integration

```swift
import Common
import SwiftUI

// Base module setup
class MyModule {
    let environment: MainEnvironment
    
    init() {
        let dataController = MyDataController()
        environment = MainEnvironment(dataController: dataController)
    }
    
    @MainActor
    @ViewBuilder 
    func mainView() -> some View {
        MyModuleView()
            .environment(environment)
    }
}

// In your views
struct MyView: View {
    @Environment(MainEnvironment.self) private var environment
    
    var body: some View {
        Button("Update") {
            environment.execute(action: .updateTestValue)
        }
    }
}
```

## Service Request Types

The library includes comprehensive service request categories for hotel operations:

```swift
import Common

// Towel categories
ServiceRequestCategoryType.TOWELS_CATEGORY
ServiceRequestCategoryType.BATH_TOWEL_SUB_CATEGORY

// Room amenities
ServiceRequestCategoryType.ROOM_AMENITIES_CATEGORY
ServiceRequestCategoryType.MINIBAR_REFILL_ROOM_AMENITIES_SUB_CATEGORY

// Services
ServiceRequestCategoryType.HOUSEKEEPING_CATEGORY
ServiceRequestCategoryType.LAUNDRY_DRY_CLEANING_CATEGORY
```

## Localization Support

All user-facing strings support localization following the project's localization patterns:

```swift
// Overlay labels
let overlayText = StyledOverlayLabelType.memberExclusive.overlayText
// Returns: LocalizedStringResource with "Member Exclusive" default

// Loyalty tiers  
let tierName = LoyaltyTier.platinum.localizedName
// Returns: LocalizedStringResource with proper localization support
```

## Error Handling

The library provides comprehensive error handling:

```swift
// App configuration errors
catch AppConfigurationError.invalidResponse {
    // Handle network response errors
}
catch AppConfigurationError.decodingFailed(let error) {
    // Handle JSON decoding errors
}

// Mapper errors
catch MapperError.missingValue {
    // Handle missing required values
}
catch MapperError.validationFailed {
    // Handle validation failures
}
```

## Testing Support

The library includes test utilities and mock implementations:

```swift
// Mock data service for testing
let mockService = MockDataService()
let testValue = mockService.updateTestValue()

// Test module for development
let testModule = TestModule()
let view = testModule.entryView()
```

## Requirements

- iOS 17.0+
- Swift 6.0+
- Xcode 16.0+

## Thread Safety

All public APIs are thread-safe and marked with appropriate concurrency annotations. The library uses Swift's modern concurrency features including `async/await`, `Sendable`, and actors where appropriate.
