import Apollo
import ApolloAPI
import CommonUI
import Common
import MarriottMobileKey
import OSLog
import SwiftUI
import UXL

private let keyMgmtLog = Logger(subsystem: "com.marriott.mobilekey.harness", category: "KeyManagement")

struct KeyViewModel: Identifiable {
    var id: String { "\(propertyCode)_\(confirmationNumber)" }
    var propertyCode: String
    var confirmationNumber: String
}

// MARK: - Trip Model

struct TripItem: Identifiable, Hashable {
    var id: String { "\(propertyCode)_\(confirmationNumber)_\(arrivalDate)" }
    let propertyCode: String
    let confirmationNumber: String
    let arrivalDate: String
    let keyStatus: String?
    let vendor: String?
    let reservationStatus: String?
    let skipTheDeskStatus: String?
    let digitalKeyStatus: String?
    let isKeyLinkedToDevice: Bool?
    let issuedAt: String?
    let expiresAt: String?

    var vendorDisplayName: String {
        guard let vendor else { return "Unknown" }
        switch vendor.uppercased() {
        case "VING": return "Ving (Assa Abloy)"
        case "ONITY": return "Onity"
        case "KABA": return "Saflok (Kaba)"
        default: return vendor
        }
    }
}

struct KeyManagementView: View {
    @Environment(MainEnvironment.self) private var mainEnvironment
    @Environment(\.authEnvironment) private var authEnvironment

    @State private var propertyCode: String = "CAEFN"
    @State private var confirmationNumber: String = "80031718"
    @State private var launchViewModel: KeyViewModel?

    // Trip state
    @State private var trips: [TripItem] = []
    @State private var isLoadingTrips = false
    @State private var isLoadingMore = false
    @State private var tripsError: String?
    @State private var selectedTrip: TripItem?

    // Pagination state
    @State private var hasNextPage = false
    @State private var nextOffset: Int = 0
    @State private var totalTrips: Int = 0
    private let pageSize: Int32 = 10

    var body: some View {
        BonvoyNavigationStack {
            VStack {
                if mainEnvironment.customerId == nil {
                    PrimaryButton("Sign In") {
                        authEnvironment.launchSignIn()
                    }
                } else {
                    loggedInBody
                }
            }
            .navigationTitle("Mobile Key")
            .safeAreaPadding(.spaceRole.appMargin)
            .navigationDestination(item: $selectedTrip) { trip in
                TripDetailView(trip: trip)
            }
        }
    }

    @ViewBuilder
    var loggedInBody: some View {

        ScrollView {
            VStack(spacing: .space.large) {
                // searchSection
                tripsSection

            }
            .padding(.vertical, .space.large)
        }
        .sheet(item: $launchViewModel) { item in
            mainEnvironment.mobileKeyModule.mobileKeyScreen(for: item.propertyCode, confirmationNumber: item.confirmationNumber)
        }
        .task {
            // Only load trips on initial load, rely on refresh button for subsequent loads
            if trips.isEmpty && !isLoadingTrips {
                await loadTrips()
            }
        }
        .toolbar {
            ToolbarItem(placement: .navigationBarTrailing) {
                Button {
                    Task {
                        await logout()
                    }
                } label: {
                    Text("Logout")
                        .foregroundStyle(.theme.text.error)
                }
            }
        }
    }

    // MARK: - Logout

    private func logout() async {
        // Clear credentials from the credential manager
        
        try? await mainEnvironment.authEnvironment.signOut()
        // Clear trip data
        trips = []
        tripsError = nil
    }

    // MARK: - Trips Section

    @ViewBuilder
    private var tripsSection: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            HStack {
                Text("Your Trips")
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)

                Spacer()

                if isLoadingTrips {
                    ProgressView()
                        .scaleEffect(0.8)
                } else {
                    Button {
                        Task { await loadTrips() }
                    } label: {
                        Image(systemName: "arrow.clockwise")
                    }
                }
            }

            if let error = tripsError {
                Text(error)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.error)
                    .padding(.space.small)
                    .frame(maxWidth: .infinity)
                    .background(.theme.background.card)
                    .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
            } else if trips.isEmpty && !isLoadingTrips {
                Text("No active trips found")
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.alternate)
                    .padding(.space.medium)
                    .frame(maxWidth: .infinity)
                    .background(.theme.background.card)
                    .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
            } else {
                VStack(spacing: .space.small) {
                    // Trip count header
                    if totalTrips > 0 {
                        HStack {
                            Text("Showing \(trips.count) of \(totalTrips) trips")
                                .textStyle(.bodySmall)
                                .foregroundStyle(.theme.text.alternate)

                            if isLoadingMore {
                                ProgressView()
                                    .scaleEffect(0.6)
                            }
                        }
                        .frame(maxWidth: .infinity, alignment: .leading)
                    }

                    ForEach(trips) { trip in
                        Button {
                            selectedTrip = trip
                        } label: {
                            TripRowView(trip: trip)
                        }
                        .buttonStyle(.plain)
                        .onAppear {
                            // Auto-fetch next page when last item appears
                            if trip.id == trips.last?.id {
                                Task { await loadMoreTrips() }
                            }
                        }
                    }
                }
            }
        }
    }

    // MARK: - Load Trips

    private func loadTrips() async {
        // Reset pagination state for fresh load
        hasNextPage = false
        nextOffset = 0
        totalTrips = 0
        guard let customerId = mainEnvironment.altCustomerId else {
            tripsError = "No customer ID available"
            return
        }

        isLoadingTrips = true
        tripsError = nil

        do {
            let query = HarnessAppGraph.HarnessAppGatherTripsQuery(
                customerId: customerId,
                commerceOrderStatus: .case(.active),
                limit: .some(pageSize),
                offset: .some(0),
                guestDeviceId: .some(BaseFoundation.deviceIdentifier))

            let response = try await mainEnvironment.fetcher.fetch(
                query: query,
                cachePolicy: nil,
                requestConfiguration: nil
            )

            guard let data = response.data else {
                tripsError = "No data received"
                isLoadingTrips = false
                return
            }

            let (parsedTrips, pageInfo) = parseTripsWithPageInfo(from: data)
            trips = sortTripsByArrivalDateDescending(parsedTrips)
            hasNextPage = pageInfo.hasNextPage
            nextOffset = pageInfo.nextOffset
            totalTrips = pageInfo.total
        } catch {
            tripsError = error.localizedDescription
        }

        isLoadingTrips = false
    }

    private func loadMoreTrips() async {
        guard hasNextPage, !isLoadingMore else { return }

        guard let customerId = mainEnvironment.altCustomerId else { return }

        isLoadingMore = true

        do {
            let query = HarnessAppGraph.HarnessAppGatherTripsQuery(
                customerId: customerId,
                commerceOrderStatus: .case(.active),
                limit: .some(pageSize),
                offset: .some(Int32(nextOffset)),
                guestDeviceId: .some(BaseFoundation.deviceIdentifier))

            let response = try await mainEnvironment.fetcher.fetch(
                query: query,
                cachePolicy: nil,
                requestConfiguration: nil
            )

            guard let data = response.data else {
                isLoadingMore = false
                return
            }

            let (parsedTrips, pageInfo) = parseTripsWithPageInfo(from: data)
            // Append new trips and re-sort the entire list
            var allTrips = trips
            allTrips.append(contentsOf: parsedTrips)
            trips = sortTripsByArrivalDateDescending(allTrips)
            hasNextPage = pageInfo.hasNextPage
            nextOffset = pageInfo.nextOffset
        } catch {
            keyMgmtLog.error("Load more failed: \(error.localizedDescription)")
        }

        isLoadingMore = false
    }

    /// Sort trips by arrival date descending (most recent first)
    private func sortTripsByArrivalDateDescending(_ trips: [TripItem]) -> [TripItem] {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd"

        return trips.sorted { trip1, trip2 in
            let date1 = dateFormatter.date(from: trip1.arrivalDate) ?? .distantPast
            let date2 = dateFormatter.date(from: trip2.arrivalDate) ?? .distantPast
            return date1 > date2  // Descending order
        }
    }

    private struct PageInfo {
        let hasNextPage: Bool
        let nextOffset: Int
        let total: Int
    }

    private func parseTripsWithPageInfo(from data: HarnessAppGraph.HarnessAppGatherTripsQuery.Data) -> ([TripItem], PageInfo) {
        var result: [TripItem] = []

        guard let ordersByStatus = data.customer.ordersByStatus,
              let connection = ordersByStatus.asCommerceOrderConnection else {
            return (result, PageInfo(hasNextPage: false, nextOffset: 0, total: 0))
        }

        let pageInfo = PageInfo(
            hasNextPage: connection.pageInfo?.hasNextPage ?? false,
            nextOffset: connection.pageInfo?.nextOffset ?? 0,
            total: connection.total ?? 0
        )

        for edge in connection.edges {
            guard let node = edge?.node,
                  let items = node.items else { continue }

            for item in items {
                guard let productType = item?.productType,
                      let hotelRoom = productType.asCommerceOrderItemProductTypeHotelRoom,
                      let hotelOps = hotelRoom.hotelOperations else { continue }

                let key = hotelOps.key
                let stay = hotelOps.stay.asHotelOpsStay
                let digitalKey = hotelOps.digitalKey?.asHotelOpsDigitalKeyDetail?.key

                let trip = TripItem(
                    propertyCode: key.propertyCode,
                    confirmationNumber: String(key.confirmationNumber),
                    arrivalDate: String(key.arrivalDate),
                    keyStatus: stay?.digitalKeyInfo?.keyStatus?.rawValue,
                    vendor: stay?.digitalKeyInfo?.vendor?.rawValue,
                    reservationStatus: stay?.stayStatus?.reservationStatus?.rawValue,
                    skipTheDeskStatus: stay?.stayStatus?.skipTheDeskStatus?.rawValue,
                    digitalKeyStatus: digitalKey?.status?.rawValue,
                    isKeyLinkedToDevice: digitalKey?.isKeyLinkedToDevice,
                    issuedAt: digitalKey?.issuedAt.map { String($0) },
                    expiresAt: digitalKey?.expiresAt.map { String($0) }
                )

                result.append(trip)
            }
        }

        return (result, pageInfo)
    }

    // MARK: - Search Section
    @ViewBuilder
    private var searchSection: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Find Your Key")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            VStack(spacing: .space.medium) {
                VStack(alignment: .leading, spacing: .space.small) {
                    Text("Property Code")
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)

                    TextField("e.g., NYCMQ", text: $propertyCode)
                        .textFieldStyle(.roundedBorder)
                        .textInputAutocapitalization(.characters)
                        .autocorrectionDisabled()
                }

                VStack(alignment: .leading, spacing: .space.small) {
                    Text("Confirmation Number")
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)

                    TextField("e.g., ABC123DEF456", text: $confirmationNumber)
                        .textFieldStyle(.roundedBorder)
                        .textInputAutocapitalization(.characters)
                        .autocorrectionDisabled()
                }

                Button(action: {
                    launchViewModel = KeyViewModel(propertyCode: propertyCode, confirmationNumber: confirmationNumber)
                }) {
                    HStack {
                        Image(systemName: "key.fill")
                        Text("Launch Mobile Key")
                    }
                    .frame(maxWidth: .infinity)
                }
                .buttonStyle(.borderedProminent)
                .disabled(propertyCode.isEmpty || confirmationNumber.isEmpty)
            }
            .padding(.space.medium)
            .background(.theme.background.card)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        }
    }


}

// MARK: - Trip Row View

struct TripRowView: View {
    let trip: TripItem

    var body: some View {
        HStack {
            VStack(alignment: .leading, spacing: .space.small) {
                Text(trip.propertyCode)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.default)

                Text("Arrives: \(trip.arrivalDate)")
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
            }

            Spacer()

            VStack(alignment: .trailing, spacing: .space.small) {
                if trip.vendor != nil {
                    Text(trip.vendorDisplayName)
                        .textStyle(.labelSmall)
                        .foregroundStyle(.theme.text.default)
                }

                Image(systemName: "chevron.right")
                    .foregroundStyle(.theme.text.alternate)
            }
        }
        .padding(.space.medium)
        .background(.theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
    }
}

// MARK: - Trip Detail View

struct TripDetailView: View {
    @Environment(MainEnvironment.self) private var mainEnvironment
    let trip: TripItem

    @State private var launchViewModel: KeyViewModel?
    @State private var isLoading = false

    /// Whether keys have been provisioned for this trip
    private var hasKeysProvisioned: Bool {
        trip.isKeyLinkedToDevice == true || trip.digitalKeyStatus != nil
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: .space.large) {
                // Property Header
                propertySection

                // Digital Key Info
                digitalKeyInfoSection

                // Lock Vendor
                lockVendorSection

                // Status Details
                statusSection

                // Actions
                actionsSection
            }
            .padding(.space.large)
        }
        .navigationTitle("Trip Details")
        .sheet(item: $launchViewModel) { item in
            mainEnvironment.mobileKeyModule.mobileKeyScreen(
                for: item.propertyCode,
                confirmationNumber: item.confirmationNumber
            )
        }
    }

    // MARK: - Property Section

    @ViewBuilder
    private var propertySection: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            Text("Property")
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.alternate)

            VStack(alignment: .leading, spacing: .space.small) {
                Text(trip.propertyCode)
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(.theme.text.default)

                Text("Confirmation: \(trip.confirmationNumber)")
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.alternate)

                Text("Arrival: \(trip.arrivalDate)")
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.alternate)
            }
            .padding(.space.medium)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(.theme.background.card)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        }
    }

    // MARK: - Lock Vendor Section

    @ViewBuilder
    private var lockVendorSection: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            Text("Lock Vendor")
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.alternate)

            HStack {
                Image(systemName: vendorIcon)
                    .font(.title2)
                    .foregroundStyle(.theme.text.default)

                VStack(alignment: .leading, spacing: .space.small) {
                    Text(trip.vendorDisplayName)
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)

                    if let vendor = trip.vendor {
                        Text("Vendor ID: \(vendor)")
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.alternate)
                    }
                }

                Spacer()
            }
            .padding(.space.medium)
            .frame(maxWidth: .infinity)
            .background(.theme.background.card)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        }
    }

    private var vendorIcon: String {
        guard let vendor = trip.vendor?.uppercased() else { return "lock.fill" }
        switch vendor {
        case "VING": return "lock.iphone"
        case "ONITY": return "lock.open.fill"
        case "KABA": return "lock.rectangle.fill"
        default: return "lock.fill"
        }
    }

    // MARK: - Digital Key Info Section

    @ViewBuilder
    private var digitalKeyInfoSection: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            Text("Digital Key Info")
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.alternate)

            VStack(alignment: .leading, spacing: .space.small) {
                infoRow(label: "Key Status", value: trip.keyStatus ?? "Not available")
                infoRow(label: "Digital Key Status", value: trip.digitalKeyStatus ?? "Not available")
                infoRow(label: "Linked to Device", value: trip.isKeyLinkedToDevice == true ? "Yes" : "No")

                if let issuedAt = trip.issuedAt {
                    infoRow(label: "Issued At", value: issuedAt)
                }

                if let expiresAt = trip.expiresAt {
                    infoRow(label: "Expires At", value: expiresAt)
                }
            }
            .padding(.space.medium)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(.theme.background.card)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        }
    }

    // MARK: - Status Section

    @ViewBuilder
    private var statusSection: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            Text("Stay Status")
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.alternate)

            VStack(alignment: .leading, spacing: .space.small) {
                infoRow(label: "Reservation", value: trip.reservationStatus ?? "Unknown")
                infoRow(label: "Skip the Desk", value: trip.skipTheDeskStatus ?? "Unknown")
            }
            .padding(.space.medium)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(.theme.background.card)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        }
    }

    // MARK: - Actions Section

    @ViewBuilder
    private var actionsSection: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            Text("Actions")
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.alternate)

            VStack(spacing: .space.small) {
                Button {
                    Task { await confirmDeviceRegistration() }
                } label: {
                    HStack {
                        Image(systemName: "checkmark.circle")
                        Text("1. Confirm Device Registration")
                    }
                    .frame(maxWidth: .infinity)
                }
                .buttonStyle(.bordered)
                .disabled(isLoading)

                Button {
                    Task { await checkIn() }
                } label: {
                    HStack {
                        Image(systemName: "person.badge.clock")
                        Text("2. Check In")
                    }
                    .frame(maxWidth: .infinity)
                }
                .buttonStyle(.bordered)
                .disabled(isLoading)

                Button {
                    Task { await createDigitalKey() }
                } label: {
                    HStack {
                        Image(systemName: "key.fill")
                        Text("3. Create Digital Key")
                    }
                    .frame(maxWidth: .infinity)
                }
                .buttonStyle(.bordered)
                .disabled(isLoading)

                if hasKeysProvisioned {
                    Button {
                        launchViewModel = KeyViewModel(
                            propertyCode: trip.propertyCode,
                            confirmationNumber: trip.confirmationNumber
                        )
                    } label: {
                        HStack {
                            Image(systemName: "iphone.and.arrow.forward")
                            Text("Launch Mobile Key")
                        }
                        .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.borderedProminent)
                }
            }
            .padding(.space.medium)
            .background(.theme.background.card)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        }
    }

    // MARK: - Action Methods

    @MainActor
    private func confirmDeviceRegistration() async {
        guard let vendorId = trip.vendor else {
            keyMgmtLog.error("Error: No vendor ID available")
            return
        }

        guard let arrivalDate = parseArrivalDate() else {
            keyMgmtLog.error("Error: Could not parse arrival date")
            return
        }

        isLoading = true
        do {
            let success = try await mainEnvironment.mobileKeyModule.confirmDeviceRegistration(
                confirmationNumber: trip.confirmationNumber,
                propertyCode: trip.propertyCode,
                arrivalDate: arrivalDate,
                vendorId: vendorId
            )
            keyMgmtLog.info("Device registration confirmed: \(success)")
        } catch {
            keyMgmtLog.error("Device registration failed: \(error.localizedDescription)")
        }
        isLoading = false
    }

    @MainActor
    private func checkIn() async {
        isLoading = true

        do {
            // Create reservation input
            let reservationInput = HarnessAppGraph.HotelOpsActiveStayReservationInput(
                confirmationNumber: trip.confirmationNumber,
                propertyCode: trip.propertyCode,
                arrivalDate: trip.arrivalDate  // Already in "YYYY-MM-DD" format
            )

            // Create check-in input with default 3:00 PM arrival time
            let checkInInput = HarnessAppGraph.HotelOpsCreateDigitalCheckInInput(
                reservations: [reservationInput],
                isDigitalKeyRequested: .some(true),
                estimatedArrivalTime: "22:00:00",  // 10:00 PM
                source: .init(.mobile)
            )

            // Execute the mutation
            let mutation = HarnessAppGraph.HarnessAppCheckInMutation(input: checkInInput)
            let response = try await mainEnvironment.fetcher.perform(mutation: mutation)

            // Handle the response
            if let data = response.data {
                let checkInResult = data.hotelOperations.guestServices.createDigitalCheckIn

                if let success = checkInResult.asHotelOpsCreateDigitalCheckIn {
                    keyMgmtLog.info("Check In succeeded - Property: \(success.key.propertyCode, privacy: .private), Confirmation: \(success.key.confirmationNumber, privacy: .private)")
                } else if let errorResponse = checkInResult.asHotelOpsCreateDigitalCheckInResponseErrors {
                    // Extract error messages from the nested structure
                    var errorMessages: [String] = []
                    for error in errorResponse.errors {
                        if let responseStatus = error.asResponseStatus {
                            errorMessages.append("Code: \(responseStatus.code)")
                            if let nestedErrors = responseStatus.errors {
                                for nestedError in nestedErrors {
                                    if let message = nestedError.message {
                                        errorMessages.append(message)
                                    }
                                }
                            }
                        }
                    }
                    keyMgmtLog.error("Check In failed with errors: \(errorMessages.joined(separator: ", "))")
                }
            } else if let errors = response.errors {
                let errorMessages = errors.map { $0.localizedDescription }.joined(separator: ", ")
                keyMgmtLog.error("Check In GraphQL errors: \(errorMessages)")
            }
        } catch {
            keyMgmtLog.error("Check In error: \(error.localizedDescription)")
        }

        isLoading = false
    }

    @MainActor
    private func createDigitalKey() async {
        guard let vendorId = trip.vendor else {
            keyMgmtLog.error("Error: No vendor ID available")
            return
        }

        guard let arrivalDate = parseArrivalDate() else {
            keyMgmtLog.error("Error: Could not parse arrival date")
            return
        }

        isLoading = true
        do {
            try await mainEnvironment.mobileKeyModule.createDigitalKey(
                confirmationNumber: trip.confirmationNumber,
                propertyCode: trip.propertyCode,
                arrivalDate: arrivalDate,
                vendorId: vendorId
            )
            keyMgmtLog.info("Digital key created successfully")
        } catch {
            keyMgmtLog.error("Create digital key failed: \(error.localizedDescription)")
        }
        isLoading = false
    }

    // MARK: - Helpers

    private func parseArrivalDate() -> Date? {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.date(from: trip.arrivalDate)
    }

    // MARK: - Helper Views

    @ViewBuilder
    private func infoRow(label: String, value: String) -> some View {
        HStack {
            Text(label)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)

            Spacer()

            Text(value)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
        }
    }
}

#Preview {
    KeyManagementView()
        .environment(MainEnvironment())
}

#Preview("Trip Detail") {
    NavigationStack {
        TripDetailView(trip: TripItem(
            propertyCode: "NYCMQ",
            confirmationNumber: "ABC123456",
            arrivalDate: "2025-01-15",
            keyStatus: "READY",
            vendor: "VING",
            reservationStatus: "CONFIRMED",
            skipTheDeskStatus: "ELIGIBLE",
            digitalKeyStatus: "ACTIVE",
            isKeyLinkedToDevice: true,
            issuedAt: "2025-01-15T10:00:00Z",
            expiresAt: "2025-01-18T12:00:00Z"
        ))
        .environment(MainEnvironment())
    }
}
