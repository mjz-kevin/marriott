# Dragon Bonvoy iOS App

A modular iOS hospitality application built with SwiftUI for the Chinese market, integrating Dragon's service modules representing Core Vertical.

Testing git submodule in workspace

## Project Structure

```
DragonApp/                  # Main iOS application Source Directory
├── Views/                  # Application Views
│   ├── ContentView.swift   # Content View
│   ├── LoadingView.swift   # Loading View / Shown during initialization
│   ├── MainView.swift      # Primary App Screen / Tab View
├── MainEnvironment.swift   # Module Configuration and Initialization
└── DragonBonvoyApp.swift   # Main Application Entry Point

Package Dependencies/
├── ios-dragon-module-loyalty/
├── ios-dragon-module-shop/
├── ios-dragon-module-trips/
├── ios-dragon-module-booking/
└── ios-dragon-library-commondata
└── ios-dragon-library-uxl
└── ios-dragon-library-commonui
└── ios-dragon-library-common/
```

## Architecture

### Modular Design
- **Main App**: Integration point for all modules
- **Modules**: Independent business verticals (Shop, Loyalty, Trips, Booking)
- **Libraries**: Shared functionality (CommonUI, UXL, CommonData, Common, UITest)

### Current Modules
- **Loyalty** - Bonvoy rewards program
- **Shop** - Hotel search and portal to booking
- **Trips** - Trip management 
- **Booking** - Booking management
- **UXL** - Authentication and user experience

## Development

### Scheme Mapping
| Scheme Name | Environment | Base URL | Client ID (Region) | Keys Source |
| ----- | ----- | ----- | ----- | ----- |
| TST1 | TST1 | https://gatewaydsaptst1.marriott.com/v1/graph | CN | Keys Library |
| TST1_CI | TST1 | https://gatewaydsaptst1.marriott.com/v1/graph/ci | CN | Keys Library |
| TST1_US | TST1 | https://gatewaydsaptst1.marriott.com/v1/graph | US | UXL |
| TST1_US_CI | TST1 | https://gatewaydsaptst1.marriott.com/v1/graph/ci | US | UXL |
| PERF1 | PERF1 | https://gatewaydsapprf1.marriott.com/v1/graph | CN | Keys Library |
| PROD | PROD | https://gatewaydsapprd.marriott.com/v1/graph | CN | Vault Key Generation |

### Testing
Run tests through Xcode using test plans:
- `SnapshotTests.xctestplan` - Visual regression
- `Acceptance.xctestplan` - UI acceptance

### Module Development
Each module has its own harness app for isolated development:
- LoyaltyHarnessApp
- ShopHarnessApp
- UXLHarnessApp

### Environment
Currently configured for `tst1Environment` (test environment), other environments will be configured via `CI`

## Key Technologies
- SwiftUI (iOS 18+)
- Apollo iOS (GraphQL/UXL)
- Swift Package Manager
- Modular architecture

## Important Notes
- **Multi-repo**: Each package is a separate repository
- **Localization**: All text defaults to English with Chinese translations

## CBDT
Refer to the CBDT environment documentation here:
- Development: https://marriottcloud.atlassian.net/wiki/spaces/GTI/pages/2399735355/Development+Environment
- Test: https://marriottcloud.atlassian.net/wiki/spaces/GTI/pages/2413756484/Test+Environment
- Staging: https://marriottcloud.atlassian.net/wiki/spaces/GTI/pages/2637135960/Staging+Environment

### Current Pubic GQL Interceptor Endpoints
| Environment | Host URL |
| ----- | ----- |
| Test | https://cbdt-cn-test.ack.red.dev.ali.marriott.com |
| Staging | https://cbdt-cn-stg.lz-ack-shared-perf-r.ali.marriott.com |