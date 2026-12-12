// EXAMPLE_TRIPS_INTEGRATION.swift
//
// This file demonstrates how the Trips module should integrate with MarriottMobileKey
// for check-in mobile key opt-in functionality.
//
// DO NOT COMPILE THIS FILE - it is for reference only.
// Copy the relevant sections into your actual CheckInScreen.swift implementation.

import SwiftUI
import MarriottMobileKey  // Add this import
import CommonUI

// MARK: - Step 1: Create Trip Extension

/// Extension to convert Trip data to MobileKeyAvailability
/// Add this to a new file: Extensions/Trip+MobileKey.swift in the Trips module
extension Trip {
    /// Builds MobileKeyAvailability from Trip data for check-in opt-in
    ///
    /// - Parameter currentOptIn: Current opt-in preference (from formData)
    /// - Returns: MobileKeyAvailability model for rendering opt-in UI
    func buildMobileKeyAvailability(currentOptIn: Bool = false) -> MobileKeyAvailability {
        MobileKeyAvailability(
            isAvailableAtProperty: stay.mobileKeyService.isEligible,
            isFlagged: false,  // TODO: Check if Trip has fraud risk flag from backend
            flaggedMessage: "When you arrive, please stop by the front desk to enable Mobile Key.",
            hasRequested: stay.mobileKeyService.keyStatus == .requested ||
                         stay.mobileKeyService.keyStatus == .ready,
            isOptedIn: currentOptIn
        )
    }
}

// MARK: - Step 2: Update CheckInScreen

struct CheckInScreen: View {
    // Existing environment and state
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.hotelBrand) private var brandColor
    @Environment(\.navControl) var navControl
    @Environment(\.viewFetcher) var viewFetcher

    // ADD THIS: Mobile key environment (injected from navigation)
    @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment

    @State private var formData = CheckInFormData()

    // ADD THIS: State for mobile key availability
    @State private var mobileKeyAvailability: MobileKeyAvailability?

    // Existing state...
    @State private var scrollPosition = ScrollPosition(edge: .top)
    @State private var scrollOffset: CGFloat = 0
    @State private var errorMessage: String? = nil
    @State private var arrivalTimeSheetPresented: Bool = false
    @State private var lateCheckoutSheetPresented: Bool = false

    // REMOVE THIS (no longer needed - mobile key module handles sheets):
    // @State private var mobileKeySheetPresented: Bool = false

    @State private var showArrivalTimeMessage: Bool = false
    @State private var showParkingOptionMessage: Bool = false

    @AppStorage("preferredCurrency") private var preferredCurrencyCode: String?

    // ... rest of CheckInScreen properties

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                headerView
                bodyView
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
        .footerButton(Localizable.checkInTitle) {
            await checkIn()
        }
        .showToast($errorMessage)
        .onScrollOffsetChange { scrollOffset = $0 }
        .scaffold(largeTitle: String(localized: Localizable.checkInTitle))
        .background(.theme.background.base)
        .sheetAdaptable(isPresented: $arrivalTimeSheetPresented) {
            TimeModal(trip: trip, type: .arrivalTime, timeZone: trip.property.timeZone ?? .current) { date in
                formData.arrivalTime = LocalTime(from: date, timeZone: trip.property.timeZone ?? .current)
            }
            .environment(trip)
        }
        .sheetAdaptable(isPresented: $lateCheckoutSheetPresented) {
            TimeModal(trip: trip, type: .lateCheckout, timeZone: trip.property.timeZone ?? .current) { date in
                formData.requestedCheckoutTime = LocalTime(from: date, timeZone: trip.property.timeZone ?? .current)
            }
            .environment(trip)
        }
        // REMOVE THIS BLOCK (mobile key module handles its own sheets):
        // .sheetAdaptable(isPresented: $mobileKeySheetPresented) {
        //     MobileKeyModal { acceptedTerms in
        //         formData.useMobileKey = true
        //     }
        // }
        .scrollPosition($scrollPosition)
        .loadTask(id: trip.id) {
            try await dataStore.send(
                action: .fetchTrip(
                    trip: trip,
                    options: .checkInScreen
                ),
                requestId: ""
            )

            setInitialFormData()
        }
        .onChange(of: formData.arrivalTime) {
            showArrivalTimeMessage = false
        }
        .onChange(of: formData.parking) {
            showParkingOptionMessage = false
        }
    }

    var bodyView: some View {
        VStack(spacing: .space.demiLarge) {
            Group {
                // Arrival time
                VStack(spacing: .space.large) {
                    if showArrivalTimeMessage {
                        TripsMessageInline(description: String(localized: Localizable.selectArrivalTime))
                            .id(ScrollId.arrivalTimeMessage.rawValue)
                    }

                    TripsListItem {
                        Text(Localizable.arrivalTimeHeader)
                            .textStyle(.subtitleLarge)
                            .foregroundStyle(.theme.text.default)
                    } subtitleContent: {
                        Text(arrivalDescription ?? "")
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.alternate)
                    } trailingContent: {
                        Image(icon: .system(type: .arrow_right))
                            .frame(
                                width: .spaceRole.iconSmall,
                                height: .spaceRole.iconSmall
                            )
                    }
                    .onTapGesture {
                        arrivalTimeSheetPresented = true
                    }
                }

                // Check out time
                TripsListItem {
                    Text(Localizable.checkOutHeader)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                } subtitleContent: {
                    Text(checkoutDescription ?? "")
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)
                } trailingContent: {
                    Image(icon: .system(type: .arrow_right))
                        .frame(
                            width: .spaceRole.iconSmall,
                            height: .spaceRole.iconSmall
                        )
                }
                .onTapGesture {
                    lateCheckoutSheetPresented = true
                }

                // ============================================================
                // MOBILE KEY SECTION - REPLACE LINES 450-495 WITH THIS:
                // ============================================================
                if let availability = mobileKeyAvailability {
                    MobileKeyOptInView(
                        availability: Binding(
                            get: { availability },
                            set: { mobileKeyAvailability = $0 }
                        ),
                        onOptInChange: { isOptedIn in
                            // Update form data when user toggles opt-in
                            formData.useMobileKey = isOptedIn
                        }
                    )
                }
                // ============================================================
                // END MOBILE KEY SECTION
                // ============================================================

                // Housekeeping
                if (trip.stay.isHouseKeepingServiceOffered || trip.isShortStay) {
                    VStack(alignment: .leading, spacing: .space.medium) {
                        TripsListItemLarge(title: String(localized: Localizable.housekeepingHeader), subtitle: housekeepingDescription)

                        if trip.stay.housekeeping.isModifiable {
                            Group {
                                TripsListRadioButton(
                                    tag: Stay.HousekeepingInfo.Option.accepted,
                                    selection: $formData.housekeeping,
                                    title: String(localized: Localizable.housekeepingAcceptLabel),
                                    body: "\(housekeepingFrequency) \(trip.stay.housekeeping.frequency?.description ?? "")"
                                )
                                TripsListRadioButton(
                                    tag: Stay.HousekeepingInfo.Option.declined,
                                    selection: $formData.housekeeping,
                                    title: String(localized: Localizable.housekeepingDeclineLabel),
                                    body: String(localized: Localizable.housekeepingDeclineBody)
                                )
                            }
                            .padding(.vertical, .space.medium)
                        }
                    }
                }

                // Parking section...
                // Currency section...
                // Billing section...
            }
            .fullWidthCardStyle(with: .theme.background.content)

            CurrencySelectionView(currencyOption: $formData.currency)

            VStack(alignment: .leading, spacing: 0) {
                TripsListItem {
                    Text(Localizable.billingSectionTitle)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                } trailingContent: {
                    HStack {
                        Text(paymentMethodDescription)
                            .textStyle(.subtitleSmall)
                    }
                }

                Text(Localizable.billingSectionSubtitle)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
            }
            .fullWidthCardStyle(with: .theme.background.content)

            CheckInBenefitView()
        }
    }

    // ============================================================
    // UPDATE setInitialFormData() - LINES 342-374
    // ============================================================
    func setInitialFormData() {
        switch trip.phase {
        case .checkInEligible, .dayOfArrival:
            // Not checked in yet - set defaults
            formData.arrivalTime = nil
            formData.requestedCheckoutTime = nil
            formData.parking = trip.stay.parking.options.isEmpty ? .noParking : nil
            formData.housekeeping = .accepted
            formData.useMobileKey = false

            // ADD THIS: Initialize mobile key availability
            mobileKeyAvailability = trip.buildMobileKeyAvailability(
                currentOptIn: false
            )

            // Currency setup...
            if let alternate = trip.stay.currency.alternate,
               preferredCurrencyCode == alternate.code {
                formData.currency = alternate
            } else {
                formData.currency = .local
            }

        case .checkInModifiable:
            // Already checked in - load values from stay
            formData.arrivalTime = trip.stay.checkIn.estimatedArrivalTime
            formData.requestedCheckoutTime = (trip.stay.checkOut.lateCheckOutRequestStatus == .requested || trip.stay.checkOut.lateCheckOutRequestStatus == .confirmed) ? trip.stay.checkOut.estimatedDepartureTime : nil
            formData.housekeeping = trip.stay.housekeeping.option ?? .accepted
            formData.parking = trip.stay.parking.options.first { $0.isSelected } ?? .noParking
            formData.currency = trip.stay.currency.selected ?? .local

            let isKeyRequestedOrReady = trip.stay.mobileKeyService.keyStatus == .requested ||
                                       trip.stay.mobileKeyService.keyStatus == .ready
            formData.useMobileKey = isKeyRequestedOrReady

            // ADD THIS: Initialize mobile key availability with current state
            mobileKeyAvailability = trip.buildMobileKeyAvailability(
                currentOptIn: isKeyRequestedOrReady
            )

        case .past, .cancelled:
            errorMessage = String(localized: Localizable.checkInIneligibleError)
            return
        default:
            return
        }
    }

    // ============================================================
    // REMOVE THESE COMPUTED PROPERTIES (no longer needed)
    // ============================================================
    // var showMobileKeySection: Bool {
    //     trip.stay.mobileKeyService.isEligible
    // }
    //
    // var showMobileKeyToggle: Bool {
    //     trip.stay.mobileKeyService.isEligible
    //     && trip.stay.mobileKeyService.keyStatus != .requested
    //     && trip.stay.mobileKeyService.keyStatus != .ready
    // }
    //
    // var mobileKeyStatus: String? {
    //     String(describing: trip.stay.mobileKeyService.keyStatus)
    // }

    func checkIn() async {
        do {
            // Validate and create manifest using formData
            let manifest = try formData.toCheckInManifest(trip: trip)
            preferredCurrencyCode = formData.currency?.code

            let _ = try await dataStore.checkIn(trip: trip, manifest: manifest)

            navControl.push(TripDestination.checkInConfirmation(manifest: manifest))
        } catch let error as CheckInFormData.ValidationErrors {
            print(error)
            // Handle validation errors - show messages and scroll

            // Show error messages for missing fields
            showArrivalTimeMessage = error.errors.contains(.missingArrivalTime)
            showParkingOptionMessage = error.errors.contains(.missingParkingOption)

            // Scroll to first error
            if let firstError = error.errors.first {
                withAnimation {
                    scrollPosition.scrollTo(id: firstError.scrollId)
                }
            }
        } catch let error as CheckInError {
            // Use the error message from the API if available, otherwise use default
            switch error {
            case .userInput(let message),
                 .unauthenticatedTravelAgent(let message),
                 .invalidOrderId(let message),
                 .invalidOrderLineItemId(let message),
                 .arrivalTimeNotice(let message),
                 .invalidParkingOption(let message),
                 .unknown(_, let message):
                errorMessage = message ?? String(localized: Localizable.checkInIneligibleError)
            }
        } catch {
            errorMessage = String(localized: Localizable.checkInIneligibleError)
        }
    }

    // ============================================================
    // REMOVE MobileKeyModal struct (lines 793-861)
    // The mobile key module provides its own setup UI
    // ============================================================

    // Keep TimeModal and other existing helper views...
}

// MARK: - Step 3: Inject Environment at Navigation Level

struct TripsCoordinator: View {
    let mobileKeyModule: MobileKeyModule  // Passed from app coordinator

    var body: some View {
        NavigationStack {
            TripListView()
        }
    }

    @ViewBuilder
    func checkInView(for trip: Trip) -> some View {
        CheckInScreen()
            .environment(trip)
            .environment(dataStore)
            .environment(mobileKeyModule.environment)  // ← Inject environment here
    }
}

// MARK: - Step 4: App-Level Setup

@MainActor
class AppCoordinator: ObservableObject {
    let mobileKeyModule: MobileKeyModule

    init(
        uxlFetcher: FetcherAsync,
        credentialManager: CredentialManagerActor
    ) {
        // Initialize mobile key module
        let config = MobileKeyModuleConfiguration(
            fetcher: uxlFetcher,
            credentialManager: credentialManager,
            plugins: [
                MobileKeyPluginOnity(),
                MobileKeyPluginVing()
                // TODO: Add MobileKeyPluginSaflok() when available
            ]
        )

        self.mobileKeyModule = MobileKeyModule(configuration: config)
    }
}

// MARK: - Expected Behavior After Integration

/*
 After implementing the above changes, the CheckInScreen will:

 1. **Show Mobile Key Section** (if eligible):
    - Available state: Toggle to opt in/out
    - Setup incomplete: Warning icon, tap opens setup sheet
    - Already requested: Checkmark with "requested" message
    - Flagged: "Front desk required" message
    - Unavailable: Section hidden

 2. **Handle System Requirements**:
    - Automatically checks Bluetooth, passcode, 2FA
    - Shows setup sheet when requirements not met
    - Updates state when user returns from setup

 3. **Track Opt-In State**:
    - formData.useMobileKey updated via callback
    - Used in checkIn() submission
    - Persisted in CheckInManifest

 4. **No Changes to Backend Logic**:
    - Check-in submission unchanged
    - Mobile key registration handled separately (future work)
 */
