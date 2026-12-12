// DELEGATE_PATTERN_EXAMPLES.swift
//
// This file demonstrates the delegate pattern for mobile key integration
// following the same architecture as SearchCriteriaEditingDelegate
//
// DO NOT COMPILE THIS FILE - it is for reference only.

import SwiftUI
import CommonData  // Only dependency needed in Trips module

// MARK: - App Level Setup

/// App coordinator initializes both modules and passes coordinator
@MainActor
class AppCoordinator: ObservableObject {
    let mobileKeyModule: MobileKeyModule
    let tripsModule: TripsModule

    init(
        uxlFetcher: FetcherAsync,
        credentialManager: CredentialManagerActor
    ) {
        // Initialize mobile key module
        let mobileKeyConfig = MobileKeyModuleConfiguration(
            fetcher: uxlFetcher,
            credentialManager: credentialManager,
            plugins: [
                MobileKeyPluginOnity(),
                MobileKeyPluginVing()
            ]
        )

        self.mobileKeyModule = MobileKeyModule(configuration: mobileKeyConfig)

        // Pass coordinator (implements MobileKeyDelegate) to trips module
        self.tripsModule = TripsModule(
            mobileKeyDelegate: mobileKeyModule.coordinator
        )
    }

    @ViewBuilder
    var rootView: some View {
        NavigationStack {
            tripsModule.tripListScreen()
        }
    }
}

// MARK: - Trips Module Structure

/// Trips module stores and provides the delegate to its views
public class TripsModule {
    private let mobileKeyDelegate: MobileKeyDelegate?
    private let dataStore: DataStore

    public init(
        dataStore: DataStore,
        mobileKeyDelegate: MobileKeyDelegate? = nil
    ) {
        self.dataStore = dataStore
        self.mobileKeyDelegate = mobileKeyDelegate
    }

    // MARK: - View Builders

    @ViewBuilder
    public func tripListScreen() -> some View {
        TripListScreen()
            .environment(dataStore)
    }

    @ViewBuilder
    public func checkInScreen(for trip: Trip) -> some View {
        CheckInScreen(
            trip: trip,
            mobileKeyDelegate: mobileKeyDelegate  // ← Pass delegate
        )
        .environment(dataStore)
    }

    @ViewBuilder
    public func tripDetailsScreen(for trip: Trip) -> some View {
        TripDetailsScreen(
            trip: trip,
            mobileKeyDelegate: mobileKeyDelegate  // ← Pass delegate
        )
        .environment(dataStore)
    }
}

// MARK: - CheckInScreen Integration (Opt-In Flow)

struct CheckInScreen: View {
    let trip: Trip
    let mobileKeyDelegate: MobileKeyDelegate?  // ← Receive delegate

    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(\.navControl) var navControl

    @State private var formData = CheckInFormData()
    @State private var mobileKeyAvailability: MobileKeyAvailabilityData?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                headerView
                bodyView
            }
        }
        .footerButton("Check In") {
            await checkIn()
        }
        .loadTask {
            setInitialFormData()
        }
    }

    var bodyView: some View {
        VStack(spacing: .space.demiLarge) {
            // Arrival time, Check out time, etc...

            // ============================================================
            // MOBILE KEY SECTION - Using Delegate
            // ============================================================
            if let availability = mobileKeyAvailability,
               let delegate = mobileKeyDelegate {

                // Get view from delegate - returns AnyView
                delegate.mobileKeyOptInView(
                    availability: availability,
                    onOptInChange: { isOptedIn in
                        formData.useMobileKey = isOptedIn
                    }
                )
            }

            // Housekeeping, Parking, etc...
        }
    }

    func setInitialFormData() {
        // ... existing setup

        // Create availability data from Trip model
        mobileKeyAvailability = MobileKeyAvailabilityData(
            isAvailableAtProperty: trip.stay.mobileKeyService.isEligible,
            isFlagged: false,  // TODO: Get from backend if available
            flaggedMessage: "When you arrive, please stop by the front desk to enable Mobile Key.",
            hasRequested: trip.stay.mobileKeyService.keyStatus == .requested ||
                         trip.stay.mobileKeyService.keyStatus == .ready,
            isOptedIn: formData.useMobileKey
        )
    }

    func checkIn() async {
        // ... existing check-in logic
        // formData.useMobileKey is already set via callback
    }
}

// MARK: - TripDetailsScreen Integration (Unlock Flow)

struct TripDetailsScreen: View {
    let trip: Trip
    let mobileKeyDelegate: MobileKeyDelegate?  // ← Receive delegate

    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(\.navControl) private var navControl

    var body: some View {
        GeometryReader { proxy in
            StickyMenuContainer(
                floatingContent: { floatingNavBar },
                stickyContent: { stickyNavBar }
            ) {
                VStack(spacing: 0) {
                    Spacer().frame(height: proxy.safeAreaInsets.top)
                    TripDetailsHeader()
                    contentSections
                }
            }
        }
    }

    @ViewBuilder
    private var contentSections: some View {
        VStack(spacing: .space.medium) {
            ForEach(trip.detailsLayout.sections) { section in
                switch section {
                case .stay:
                    TripDetailsStaySection(
                        trip: trip,
                        mobileKeyDelegate: mobileKeyDelegate  // ← Pass delegate
                    )
                case .loyalty:
                    TripDetailsLoyaltySection()
                // ... other sections
                }
            }
        }
    }
}

// MARK: - TripDetailsStaySection with Delegate

struct TripDetailsStaySection: View {
    let trip: Trip
    let mobileKeyDelegate: MobileKeyDelegate?  // ← Receive delegate

    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(\.navControl) private var navControl
    @Environment(\.hotelBrand) var brandColor

    var body: some View {
        GroupBox {
            VStack(spacing: 0) {
                ForEach(trip.detailsLayout.staySectionItems, id: \.self) { item in
                    switch item {
                    case .quickActions:
                        quickActionsScrollView
                    // ... other items
                    }
                }
            }
        }
    }

    @ViewBuilder
    private var quickActionsScrollView: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(alignment: .top, spacing: .space.large) {
                ForEach(trip.detailsLayout.availableQuickActions) { action in
                    Button {
                        perform(action)
                    } label: {
                        CircularQuickActionCardView(
                            icon: action.icon,
                            title: action.title,
                            type: brandColor != nil ? .hotelBranded(brandColor!) : .defaultTint,
                            size: 76
                        )
                    }
                }
            }
        }
    }

    func perform(_ action: QuickAction) {
        switch action {
        case .unlockDoor:
            handleUnlockDoor()  // ← Uses delegate
        case .callUs:
            showCallUsDialog = true
        // ... other cases
        default:
            return
        }
    }

    // ============================================================
    // UNLOCK DOOR - Using Delegate
    // ============================================================
    private func handleUnlockDoor() {
        guard let delegate = mobileKeyDelegate else {
            print("Mobile key delegate not available")
            // Could show error alert here
            return
        }

        // Get mobile key screen from delegate - returns AnyView
        let mobileKeyScreen = delegate.mobileKeyScreen(
            for: trip.property.code,
            confirmationNumber: trip.confirmationNumber
        )

        // Navigate to mobile key screen
        navControl.push(TripDestination.mobileKeyScreen(view: mobileKeyScreen))
    }
}

// MARK: - Trip Extension for Mobile Key Logic

extension Trip {
    /// Determines which mobile key quick action should be shown
    var mobileKeyQuickAction: QuickAction? {
        guard stay.mobileKeyService.isEligible else { return nil }

        switch stay.mobileKeyService.keyStatus {
        case .ready:
            // Show unlock action during in-stay phases
            switch phase {
            case .dayOfArrival, .inStay, .checkOutEligible:
                return .unlockDoor
            default:
                return nil
            }
        default:
            return nil
        }
    }
}

// MARK: - Navigation Destination

public enum TripDestination: Hashable, Identifiable {
    case tripList
    case tripDetails(tripId: String)
    case checkIn(tripId: String)
    case checkOut(tripId: String)
    case mobileKeyScreen(view: AnyView)  // ← Add this

    public var id: String {
        switch self {
        case .tripList: return "tripList"
        case .tripDetails(let id): return "tripDetails-\(id)"
        case .checkIn(let id): return "checkIn-\(id)"
        case .checkOut(let id): return "checkOut-\(id)"
        case .mobileKeyScreen: return "mobileKeyScreen"
        }
    }

    public func hash(into hasher: inout Hasher) {
        hasher.combine(id)
    }

    public static func == (lhs: TripDestination, rhs: TripDestination) -> Bool {
        lhs.id == rhs.id
    }
}

// MARK: - Testing Examples

/// Mock delegate for testing
@MainActor
class MockMobileKeyDelegate: MobileKeyDelegate {
    var optInViewCallCount = 0
    var mobileKeyScreenCallCount = 0
    var lastAvailability: MobileKeyAvailabilityData?
    var lastPropertyCode: String?
    var lastConfirmationNumber: String?

    func mobileKeyOptInView(
        availability: MobileKeyAvailabilityData,
        onOptInChange: @escaping (Bool) -> Void
    ) -> AnyView {
        optInViewCallCount += 1
        lastAvailability = availability

        return AnyView(
            VStack {
                Text("Mock Opt-In View")
                Button("Opt In") {
                    onOptInChange(true)
                }
            }
        )
    }

    func mobileKeyScreen(
        for propertyCode: String,
        confirmationNumber: String
    ) -> AnyView {
        mobileKeyScreenCallCount += 1
        lastPropertyCode = propertyCode
        lastConfirmationNumber = confirmationNumber

        return AnyView(
            Text("Mock Mobile Key Screen")
        )
    }

    func areSystemRequirementsMet() -> Bool {
        return true
    }

    func systemRequirementsStatus() -> [String: Bool] {
        return [
            "bluetooth_enabled": true,
            "bluetooth_authorized": true,
            "passcode_set": true,
            "two_factor_enabled": true
        ]
    }

    func refreshSystemState() {
        // Mock does nothing
    }
}

// MARK: - Test Example

class CheckInScreenTests: XCTestCase {
    func testMobileKeyOptInView() async {
        // Arrange
        let mockDelegate = MockMobileKeyDelegate()
        let trip = TripBuilder.checkInEligible
        let checkInScreen = CheckInScreen(
            trip: trip,
            mobileKeyDelegate: mockDelegate
        )

        // Act
        // ... render view and interact

        // Assert
        XCTAssertEqual(mockDelegate.optInViewCallCount, 1)
        XCTAssertNotNil(mockDelegate.lastAvailability)
        XCTAssertTrue(mockDelegate.lastAvailability!.isAvailableAtProperty)
    }

    func testUnlockDoorAction() {
        // Arrange
        let mockDelegate = MockMobileKeyDelegate()
        let trip = TripBuilder.inStay
        let staySection = TripDetailsStaySection(
            trip: trip,
            mobileKeyDelegate: mockDelegate
        )

        // Act
        staySection.perform(.unlockDoor)

        // Assert
        XCTAssertEqual(mockDelegate.mobileKeyScreenCallCount, 1)
        XCTAssertEqual(mockDelegate.lastPropertyCode, trip.property.code)
        XCTAssertEqual(mockDelegate.lastConfirmationNumber, trip.confirmationNumber)
    }
}

// MARK: - Preview Examples

#Preview("Check-In with Mobile Key") {
    // Note: Previews can't use real delegate, so views should handle nil
    CheckInScreen(
        trip: TripBuilder.checkInEligible,
        mobileKeyDelegate: nil  // nil is okay for previews
    )
}

#Preview("Trip Details with Unlock") {
    TripDetailsScreen(
        trip: TripBuilder.inStay,
        mobileKeyDelegate: nil  // nil is okay for previews
    )
}

// MARK: - Integration Summary

/*
 Delegate Pattern Integration Flow:

 1. App Level:
    - Initialize MobileKeyModule
    - Get coordinator from module.coordinator
    - Pass coordinator to TripsModule

 2. Trips Module Level:
    - Store delegate (MobileKeyDelegate protocol)
    - Pass delegate to views that need mobile key functionality

 3. View Level:
    - Receive delegate as parameter
    - Call delegate methods to get views
    - Handle nil delegate gracefully

 Benefits:
 ✅ Trips only imports CommonData (no MobileKey dependency)
 ✅ Easy to test with mock delegates
 ✅ Follows established patterns (SearchCriteriaEditingDelegate)
 ✅ Loose coupling between modules
 ✅ Implementation details hidden

 Key Files:
 - CommonData/Protocols/MobileKeyDelegate.swift (protocol)
 - MarriottMobileKey/MobileKeyCoordinator.swift (implementation)
 - MarriottMobileKey/MobileKeyModule.swift (exposes coordinator)
 - Trips module views (use delegate)
 */
