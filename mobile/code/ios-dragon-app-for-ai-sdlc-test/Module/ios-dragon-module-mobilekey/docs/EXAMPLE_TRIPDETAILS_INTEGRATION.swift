// EXAMPLE_TRIPDETAILS_INTEGRATION.swift
//
// This file demonstrates how the Trips module should integrate with MarriottMobileKey
// for displaying and using mobile keys during a guest's stay.
//
// DO NOT COMPILE THIS FILE - it is for reference only.
// Copy the relevant sections into your actual TripDetails implementation.

import SwiftUI
import MarriottMobileKey  // Add this import
import CommonUI

// MARK: - Step 1: Create Trip Extension for Mobile Key Logic

/// Extension to determine mobile key quick action visibility
/// Add this to a new file: Sources/MarriottTrips/Extensions/Trip+MobileKey.swift
extension Trip {
    /// Determines which mobile key quick action should be shown (if any)
    ///
    /// Business Logic:
    /// - Only show during in-stay phases (dayOfArrival, inStay, checkOutEligible)
    /// - Only show when key status is .ready (downloaded and usable)
    /// - Don't show if property doesn't support mobile key
    ///
    /// - Returns: .unlockDoor if key ready and in-stay, nil otherwise
    var mobileKeyQuickAction: QuickAction? {
        // Check if mobile key is even available at this property
        guard stay.mobileKeyService.isEligible else {
            return nil
        }

        // Determine action based on key status
        switch stay.mobileKeyService.keyStatus {
        case .ready:
            // Key is downloaded and ready to use
            // Only show "Unlock Door" during in-stay phases
            switch phase {
            case .dayOfArrival, .inStay, .checkOutEligible:
                return .unlockDoor

            case .checkInEligible, .checkInModifiable, .preArrival, .past, .cancelled:
                // Not in-stay yet or past stay - don't show unlock
                return nil
            }

        case .requested:
            // Key has been requested but not yet downloaded
            // Don't show action - key is still being prepared
            // TODO: Could show a "Downloading key..." status indicator here
            return nil

        case .eligible:
            // User can request a mobile key
            // This should be handled in check-in flow, not trip details
            // In trip details, we only show unlock for ready keys
            return nil

        case .notEligible, .none:
            return nil
        }
    }

    /// Convenience property to check if user can currently unlock their door
    var canUnlockDoor: Bool {
        mobileKeyQuickAction == .unlockDoor
    }
}

// MARK: - Step 2: Update TripDetailsLayout to Include Mobile Key

/// Extension to compute available quick actions including mobile key
/// Update in: Sources/MarriottTrips/Models/TripDetailsLayout.swift
extension TripDetailsLayout {
    /// Computes available quick actions for current trip state
    /// Mobile key action (when available) is always first (highest priority)
    var availableQuickActions: [QuickAction] {
        var actions: [QuickAction] = []

        // ============================================================
        // MOBILE KEY - HIGHEST PRIORITY (FIRST IN LIST)
        // ============================================================
        if let mobileKeyAction = trip.mobileKeyQuickAction {
            actions.append(mobileKeyAction)
        }

        // ============================================================
        // OTHER QUICK ACTIONS (existing logic)
        // ============================================================

        // Add actions based on trip phase and features
        switch trip.phase {
        case .preArrival, .future:
            actions.append(contentsOf: [
                .getDirections,
                .callUs,
                .addToCalendar,
                .share
            ])

        case .checkInEligible:
            actions.append(contentsOf: [
                .getDirections,
                .requestServices,
                .message,
                .callUs,
                .addToWishlist,
                .share
            ])

        case .dayOfArrival, .inStay:
            // Mobile key already added at top if available
            actions.append(contentsOf: [
                .requestServices,
                .message,
                .orderFood,
                .callUs,
                .getDirections,
                .addToWishlist,
                .share
            ])

        case .checkOutEligible:
            // Mobile key already added at top if available
            actions.append(contentsOf: [
                .requestServices,
                .message,
                .callUs,
                .getDirections,
                .addToWishlist,
                .share
            ])

        case .checkInModifiable:
            actions.append(contentsOf: [
                .getDirections,
                .requestServices,
                .message,
                .callUs,
                .share
            ])

        case .past, .cancelled:
            actions.append(contentsOf: [
                .callUs,
                .addToWishlist,
                .share
            ])
        }

        // Filter out actions that aren't supported for this trip
        return actions.filter { action in
            switch action {
            case .requestServices:
                return !trip.requestableServices.isEmpty
            case .message:
                return trip.property.features.contains(.chat)
            case .orderFood:
                return trip.property.features.contains(.mobileDining)
            default:
                return true
            }
        }
    }
}

// MARK: - Step 3: Update QuickAction with Mobile Key Localizations

/// Add mobile key localizations to QuickAction
/// Update in: Sources/MarriottTrips/Models/QuickAction.swift
extension QuickAction {
    var icon: Icon {
        switch self {
        // ... existing cases
        case .unlockDoor:
            return .system(type: .mobile_key)
        case .requestMobileKey:
            return .system(type: .mobile_key)
        // ... other cases
        }
    }

    var title: LocalizedStringResource {
        switch self {
        // ... existing cases
        case .unlockDoor:
            return QuickAction.Localizable.unlockDoor
        case .requestMobileKey:
            return QuickAction.Localizable.requestMobileKey
        // ... other cases
        }
    }
}

extension QuickAction.Localizable {
    static var unlockDoor: LocalizedStringResource {
        .init(
            "quick_action_unlock_door",
            defaultValue: "Unlock Door",
            table: "QuickActions",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Quick action to unlock hotel room door with mobile key"
        )
    }

    static var requestMobileKey: LocalizedStringResource {
        .init(
            "quick_action_request_mobile_key",
            defaultValue: "Request Mobile Key",
            table: "QuickActions",
            bundle: .atURL(Bundle.module.bundleURL),
            comment: "Quick action to request a mobile key (shown in check-in)"
        )
    }
}

// MARK: - Step 4: Update TripDetailsStaySection

/// Update TripDetailsStaySection to handle mobile key unlock
/// Modify: Sources/MarriottTrips/Views/TripDetails/Sections/TripDetailsStaySection.swift
struct TripDetailsStaySection: View {
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.navControl) private var navControl
    @Environment(\.hotelBrand) var brandColor
    @Environment(\.viewFetcher) var viewFetcher
    @Environment(\.colorTheme) var theme

    // ADD THIS: Mobile key environment
    @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment

    // ... existing properties

    var body: some View {
        GroupBox {
            VStack(spacing: 0) {
                ForEach(trip.detailsLayout.staySectionItems, id: \.self) { item in
                    switch item {
                    case .message:
                        stayMessageView
                    case .checkInOutButton:
                        checkButton
                    case .dates:
                        datesRow
                    case .roomNumbers:
                        roomNumbersList
                    case .quickActions:
                        quickActionsScrollView
                    }
                }
            }
        }
        .groupBoxStyle(.boxShadow)
        // ... existing modifiers
    }

    // ... existing views (stayMessageView, datesRow, etc.)

    // ============================================================
    // UPDATE perform(_:) METHOD - LINES 358-392
    // ============================================================
    func perform(_ action: QuickAction) {
        switch action {
        case .callUs:
            showCallUsDialog = true
        case .addToCalendar:
            // Handled directly by AddToCalendarButton
            return
        case .getDirections:
            showGetDirectionsDialog = true
        case .reserveAnUberRide:
            // TODO: Implement Uber integration
            return
        case .addToWishlist:
            // Handled in wrapper
            return
        case .share:
            // Handled directly by TripShareLink
            return
        case .requestServices:
            navControl.push(TripDestination.serviceRequests)
        case .message:
            showChat = true
        case .orderFood:
            openMobileDining()
        case .unlockDoor:
            handleUnlockDoor()  // ← NEW: Implement unlock
        case .requestMobileKey:
            // Shouldn't happen in trip details (only in check-in)
            // If reached, navigate to check-in
            navControl.push(TripDestination.checkIn)
        case .modifyReservation:
            navControl.push(ExternalDestination.roomListView(trip: trip))
        default:
            return
        }
    }

    // ============================================================
    // NEW METHOD: Handle Unlock Door
    // ============================================================
    /// Handles "Unlock Door" quick action tap
    /// Navigates to mobile key screen which automatically starts unlock sequence
    private func handleUnlockDoor() {
        // Get mobile key module from environment
        guard let mobileKeyModule = mobileKeyEnvironment.mobileKeyModule else {
            print("Error: Mobile key module not initialized")
            // TODO: Show error alert to user
            return
        }

        // Create mobile key screen with auto-unlock
        let mobileKeyScreen = mobileKeyModule.mobileKeyScreen(
            for: trip.property.code,
            confirmationNumber: trip.confirmationNumber
        )

        // Navigate to mobile key screen
        navControl.push(TripDestination.mobileKeyScreen(view: AnyView(mobileKeyScreen)))
    }

    // ... rest of existing methods
}

// MARK: - Step 5: Add Mobile Key Navigation Destination

/// Add mobile key screen case to TripDestination enum
/// Update in: Sources/MarriottTrips/Navigation/TripDestination.swift
public enum TripDestination: Hashable, Identifiable {
    case tripList
    case tripDetails(tripId: String)
    case checkIn
    case checkOut
    case serviceRequests
    case notifications
    case mobileKeyScreen(view: AnyView)  // ← ADD THIS

    public var id: String {
        switch self {
        case .tripList:
            return "tripList"
        case .tripDetails(let tripId):
            return "tripDetails-\(tripId)"
        case .checkIn:
            return "checkIn"
        case .checkOut:
            return "checkOut"
        case .serviceRequests:
            return "serviceRequests"
        case .notifications:
            return "notifications"
        case .mobileKeyScreen:  // ← ADD THIS
            return "mobileKeyScreen"
        }
    }

    // Conform to Hashable
    public func hash(into hasher: inout Hasher) {
        hasher.combine(id)
    }

    public static func == (lhs: TripDestination, rhs: TripDestination) -> Bool {
        lhs.id == rhs.id
    }
}

/// Update destination view builder
/// Update in navigation view builder file
extension TripDestination {
    @ViewBuilder
    func view(
        dataStore: DataStore,
        mobileKeyModule: MobileKeyModule?  // Pass module for mobile key screen
    ) -> some View {
        switch self {
        case .tripList:
            TripListScreen()
                .environment(dataStore)

        case .tripDetails(let tripId):
            if let trip = dataStore.trips.first(where: { $0.id == tripId }) {
                TripDetailsScreen()
                    .environment(trip)
                    .environment(dataStore)
                    .environment(mobileKeyModule?.environment ?? .mock())
            } else {
                Text("Trip not found")
            }

        case .checkIn:
            CheckInScreen()
                .environment(dataStore)
                .environment(mobileKeyModule?.environment ?? .mock())

        case .checkOut:
            CheckOutScreen()
                .environment(dataStore)

        case .serviceRequests:
            ServiceRequestsScreen()
                .environment(dataStore)

        case .notifications:
            NotificationsScreen()
                .environment(dataStore)

        case .mobileKeyScreen(let view):  // ← ADD THIS
            view
                .environment(dataStore)
        }
    }
}

// MARK: - Step 6: App-Level Setup

/// Ensure mobile key module is initialized at app level
/// In the main app coordinator or root view
@MainActor
class AppCoordinator: ObservableObject {
    let dataStore: DataStore
    let mobileKeyModule: MobileKeyModule

    init(
        uxlFetcher: FetcherAsync,
        credentialManager: CredentialManagerActor
    ) {
        self.dataStore = DataStore(fetcher: uxlFetcher)

        // Initialize mobile key module
        let mobileKeyConfig = MobileKeyModuleConfiguration(
            fetcher: uxlFetcher,
            credentialManager: credentialManager,
            plugins: [
                MobileKeyPluginOnity(),
                MobileKeyPluginVing()
                // TODO: Add MobileKeyPluginSaflok() when available
            ]
        )

        self.mobileKeyModule = MobileKeyModule(configuration: mobileKeyConfig)
    }

    @ViewBuilder
    var rootView: some View {
        NavigationStack {
            TripListScreen()
                .environment(dataStore)
                .environment(mobileKeyModule.environment)
        }
    }
}

// MARK: - Expected Behavior After Integration

/*
 After implementing the above changes:

 1. **Trip Details Screen - Before Check-In**:
    - No mobile key quick action shown
    - User completes check-in with mobile key opted in

 2. **Trip Details Screen - After Check-In (Key Ready)**:
    - "Unlock Door" appears as FIRST quick action (highest priority)
    - Circular card with mobile key icon
    - Label: "Unlock Door"

 3. **User Taps "Unlock Door"**:
    - navigates to mobile key screen (full screen)
    - Mobile key screen automatically:
      - Checks Bluetooth permissions
      - Checks device security (passcode/biometric)
      - Starts BLE scan for nearby locks
      - Filters by RSSI (proximity check)
      - Sends unlock command to lock
      - Shows result (success animation or error)

 4. **Error Scenarios**:
    - Bluetooth off: Mobile key screen shows "Turn on Bluetooth" prompt
    - No permission: Mobile key screen shows permission request
    - Too far from door: "Move closer to door" message
    - Lock timeout: "Door lock didn't respond" with retry option

 5. **Key States**:
    - .notEligible: No quick action
    - .eligible: No quick action (handled in check-in)
    - .requested: No quick action (key downloading)
    - .ready: "Unlock Door" quick action visible

 */

// MARK: - Testing Examples

#Preview("Trip Details - Mobile Key Ready") {
    @Previewable @State var trip = TripBuilder.inStay

    // Configure trip with mobile key ready
    trip.stay.mobileKeyService = Stay.MobileKeyService(
        isEligible: true,
        keyStatus: .ready,
        vendor: .ving
    )

    trip.stay.rooms = [
        Stay.Room(
            number: "1234",
            type: "Deluxe King"
        )
    ]

    return TripDetailsStaySection()
        .environment(trip)
        .environment(DataStore.mockStore())
        .environment(MobileKeyEnvironment.mock(
            isBluetoothEnabled: true,
            bluetoothAuthorized: true,
            hasPasscode: true
        ))
        .hotelBrand(.sheraton)
}

#Preview("Trip Details - Key Requested (Not Ready)") {
    @Previewable @State var trip = TripBuilder.dayOfArrival

    // Key requested but not yet downloaded
    trip.stay.mobileKeyService = Stay.MobileKeyService(
        isEligible: true,
        keyStatus: .requested,  // ← Key downloading, don't show unlock yet
        vendor: .ving
    )

    return TripDetailsStaySection()
        .environment(trip)
        .environment(DataStore.mockStore())
        .environment(MobileKeyEnvironment.mock())
        .hotelBrand(.westin)
}

#Preview("Trip Details - Not Eligible") {
    @Previewable @State var trip = TripBuilder.inStay

    // Property doesn't support mobile key
    trip.stay.mobileKeyService = Stay.MobileKeyService(
        isEligible: false,  // ← No mobile key support
        keyStatus: .notEligible,
        vendor: nil
    )

    return TripDetailsStaySection()
        .environment(trip)
        .environment(DataStore.mockStore())
        .environment(MobileKeyEnvironment.mock())
        .hotelBrand(.fairfield)
}

#Preview("Trip Details - Pre-Arrival (Key Ready but Not In-Stay)") {
    @Previewable @State var trip = TripBuilder.preArrival

    // Key is ready, but trip hasn't started yet
    trip.stay.mobileKeyService = Stay.MobileKeyService(
        isEligible: true,
        keyStatus: .ready,  // Ready but phase is preArrival
        vendor: .onity
    )

    return TripDetailsStaySection()
        .environment(trip)
        .environment(DataStore.mockStore())
        .environment(MobileKeyEnvironment.mock())
        .hotelBrand(.courtyard)
}

// MARK: - Integration Checklist

/*
 ✅ Step 1: Create Trip+MobileKey.swift extension
 ✅ Step 2: Update TripDetailsLayout.availableQuickActions
 ✅ Step 3: Add mobile key localizations to QuickAction
 ✅ Step 4: Update TripDetailsStaySection.perform(_:)
 ✅ Step 5: Add handleUnlockDoor() method
 ✅ Step 6: Add mobileKeyScreen destination to TripDestination
 ✅ Step 7: Update destination view builder
 ✅ Step 8: Inject MobileKeyEnvironment at navigation level
 ✅ Step 9: Ensure MobileKeyModule initialized at app level

 Testing Checklist:
 ☐ "Unlock Door" appears when keyStatus == .ready and in-stay
 ☐ "Unlock Door" does NOT appear before check-in
 ☐ "Unlock Door" does NOT appear when keyStatus == .requested
 ☐ Tapping "Unlock Door" navigates to mobile key screen
 ☐ Mobile key screen auto-starts unlock sequence
 ☐ Bluetooth permission prompts work correctly
 ☐ Success/error states display correctly
 ☐ Navigation back to trip details works
 */
