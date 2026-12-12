//
//  CheckInView.swift
//  MarriottTrips
//
//  Created by Nobel on 2025/4/14.
//

import SwiftUI
import CommonUI

@Observable
class CheckInFormData {
    var arrivalTime: LocalTime?
    var requestedCheckoutTime: LocalTime?
    var useMobileKey: Bool
    var housekeeping: Stay.HousekeepingInfo.Option?
    var parking: Stay.ParkingInfo.Option?
    var currency: Stay.CurrencyInfo.Option?
    
    init(
        arrivalTime: LocalTime? = nil,
        requestedCheckoutTime: LocalTime? = nil,
        useMobileKey: Bool = false,
        housekeeping: Stay.HousekeepingInfo.Option? = nil,
        parking: Stay.ParkingInfo.Option? = nil,
        currency: Stay.CurrencyInfo.Option? = nil
    ) {
        self.arrivalTime = arrivalTime
        self.requestedCheckoutTime = requestedCheckoutTime
        self.useMobileKey = useMobileKey
        self.housekeeping = housekeeping
        self.parking = parking
        self.currency = currency
    }
    
    func toCheckInManifest(trip: Trip) throws -> CheckInManifest {
        var errors: [FieldError] = []

        // Arrival time - always required
        let finalArrivalTime: LocalTime
        if let arrivalTime {
            finalArrivalTime = arrivalTime
        } else {
            errors.append(.missingArrivalTime)
            // Placeholder
            finalArrivalTime = try! LocalTime(hour: 16, minute: 0)
        }

        // Parking - required only if options exist
        let finalParking: Stay.ParkingInfo.Option
        if let parking {
            finalParking = parking
        } else if trip.stay.parking.options.isEmpty {
            // Default to no parking, if no options are available to select
            finalParking = .noParking
        } else {
            // Options exist but user hasn't selected one
            errors.append(.missingParkingOption)
            finalParking = .noParking  // Placeholder
        }

        // Housekeeping - required only if stay is eligible
        let finalHousekeeping: Stay.HousekeepingInfo.Option
        if let housekeeping {
            finalHousekeeping = housekeeping
        } else if !trip.stay.isHouseKeepingServiceOffered {
            // Stay not eligible for housekeeping, use default
            finalHousekeeping = .accepted
        } else {
            // Eligible but user hasn't selected
            errors.append(.missingHousekeeping)
            finalHousekeeping = .accepted  // Placeholder
        }

        // Currency - required (at least one option always available)
        let finalCurrency: Stay.CurrencyInfo.Option
        if let currency {
            finalCurrency = currency
        } else {
            // Currency selection is required
            errors.append(.missingCurrency)
            finalCurrency = .local  // Placeholder
        }

        // Throw if any validation errors
        guard errors.isEmpty else {
            throw ValidationErrors(errors: errors)
        }

        return CheckInManifest(
            arrivalTime: finalArrivalTime,
            checkoutTime: requestedCheckoutTime,
            useMobileKey: useMobileKey,
            housekeeping: finalHousekeeping,
            parking: finalParking,
            currency: finalCurrency
        )
    }
    
    enum FieldError: Error {
        case missingArrivalTime
        case missingParkingOption
        case missingHousekeeping
        case missingCurrency
        
        var scrollId: String {
            switch self {
            case .missingArrivalTime:
                return "arrivalTime"
            case .missingParkingOption:
                return "parkingOption"
            case .missingHousekeeping:
                return "housekeeping"
            case .missingCurrency:
                return "currency"
            }
        }
    }
    
    struct ValidationErrors: Error {
        let errors: [FieldError]
    }
}


struct CheckInScreen: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.hotelBrand) private var brandColor
    @Environment(\.navControl) var navControl
    @Environment(\.viewFetcher) var viewFetcher

    // New: Using single formData object
    @State private var formData = CheckInFormData()
    
    // Old: Individual state properties (keeping temporarily for migration)
//    @State var checkInFormData: CheckInFormData = .init()
//    @State private var arrivalTimeSelection: LocalTime? = nil
//    @State private var lateCheckoutTimeSelection: LocalTime? = nil
//    @State private var useMobileKeySelection: Bool = false
//    @State private var useLocalCurrencySelection: Bool? = nil
    
    @State private var scrollPosition = ScrollPosition(edge: .top)
    @State private var scrollOffset: CGFloat = 0
//    @State private var isLoading: Bool = false
    @State private var errorMessage: String? = nil
    @State private var arrivalTimeSheetPresented: Bool = false
    @State private var lateCheckoutSheetPresented: Bool = false
    @State private var mobileKeySheetPresented: Bool = false
    @State private var showArrivalTimeMessage: Bool = false
    @State private var showParkingOptionMessage: Bool = false
    @State private var showLateCheckout: Bool = false
    @State private var hasUserSelectedArrivalTime: Bool = false
    @State private var arrivalSheetPolicy: ArrivalTimePolicy?
    @State private var checkInTimeZone: TimeZone = .current
    
    @UserPreferences(CurrencyPreferences.self) private var currencyPreferences
    
    enum ScrollId: String, Hashable {
        case arrivalTimeMessage = "arrivalTime"
        case parkingOptionMessage = "parkingOption"
    }
    
//    var isHousekeepingModifiable: Bool {
//        trip.stay.housekeeping.option == nil
//        && trip.lengthOfStay > 1
//        // Special case for 2-day stays with non-daily frequency
//        && !(trip.lengthOfStay == 2 && trip.stay.housekeeping.frequency?.code != .daily)
//    }
    
    var showHousekeepingSection: Bool {
        // Hide section for 1-night stays or 2-night stays with non-daily frequency
        !(trip.lengthOfStay == 1 || (trip.lengthOfStay == 2 && trip.stay.housekeeping.frequency?.code != .daily))
    }

    var guestName: String {
//        trip.reservation?.primaryGuest?.givenName ?? ""
        trip.guestInfo.primaryGuest.givenName ?? ""
    }
    
    // New: Using formData
    var arrivalDescription: String? {
        guard let arrivalTime = formData.arrivalTime else { return String(localized: Localizable.arrivalExpectation) }
        return arrivalTime.formatted(.hourMinute)
    }

    var arrivalTimePolicy: ArrivalTimePolicy {
        ArrivalTimePolicy(
            arrivalDate: trip.arrivalDate,
            timeZone: checkInTimeZone,
            propertyCheckInTime: trip.property.checkInTime,
            now: .now
        )
    }
    
    var checkoutDescription: String? {
        // provide default checkout time
        formData.requestedCheckoutTime = formData.requestedCheckoutTime ?? LocalTime(
            from: trip.standardCheckoutTime(in: checkInTimeZone),
            timeZone: checkInTimeZone
        )
        guard let checkoutTime = formData.requestedCheckoutTime else { return String(localized:  Localizable.noSelectionString) }
        let isLateCheckout = (checkoutTime.hour == 12 && checkoutTime.minute > 0) || checkoutTime.hour > 12
        let lateCheckOutTextSuffix = isLateCheckout ? Localizable.lateCheckOutRequested : Localizable.lateCheckOutStandard
        return "\(checkoutTime.formatted(.hourMinute)) (\(lateCheckOutTextSuffix.toString()))"
    }
    
    var mobileKeyDescription: String {
        if formData.useMobileKey {
            return String(localized: Localizable.mobileKeyRequested)
        } else {
            return String(localized: Localizable.mobileKeyDescription)
        }
    }
    
    // Old: Using individual state properties
//    var arrivalDescription: String? {
//        guard let arrivalTimeSelection else { return String(localized: Localizable.arrivalExpectation) }
//        return arrivalTimeSelection.formatted(.hourMinute)
//    }
//    
//    var checkoutDescription: String? {
//        guard let lateCheckoutTimeSelection else { return String(localized:  Localizable.checkOutExpectation) }
//        return "\(lateCheckoutTimeSelection.formatted(.hourMinute)) (Requested)"
//    }
//    
//    var mobileKeyDescription: String {
//        if useMobileKeySelection {
//            return String(localized: Localizable.mobileKeyRequested)
//        } else {
//            return String(localized: Localizable.mobileKeyDescription)
//        }
//    }
    
    var housekeepingDescription: String? {
        if trip.stay.housekeeping.isModifiable == true {
            return nil
        } else if trip.isShortStay {
            return String(localized: Localizable.houseKeepingUnavailable)
        } else if let option = trip.stay.housekeeping.option, option == .accepted {
            return String(localized: Localizable.houseKeepingPreviouslyAccepted)
        } else {
            return String(localized: Localizable.houseKeepingPreviouslyDeclined)
        }
    }

    var housekeepingFrequency: String {
        var frequency = ""
        switch trip.stay.housekeeping.frequency?.code {
        case .daily:
            frequency = String(localized:Localizable.dailyHousekeepingAcceptBody)
        case .everyOtherDay:
            frequency = String(localized:Localizable.everyOtherDayHousekeepingAcceptBody)
        default:
            break
        }
        return frequency
    }

    var hotelCurrency: String {
        return trip.property.currency ?? "USD"
    }
    
    var parkingOptions: [Stay.ParkingInfo.Option] {
        let propertyAvailableParkingOptions = trip.stay.parking.options
        var allParkingOptions = [Stay.ParkingInfo.Option.noParking]
        allParkingOptions.append(contentsOf: propertyAvailableParkingOptions)
        
        return allParkingOptions
    }
    
    var paymentMethodDescription: String {
        let cardType = trip.paymentMethod.creditCard.type?.description?.uppercased() ?? ""
        let lastFour = trip.paymentMethod.creditCard.lastFourDigits ?? ""
        
        return "\(cardType) ****\(lastFour)\n"
    }
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                headerView
                bodyView
//                footerView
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
        .onChange(of: arrivalTimeSheetPresented) { _, isPresented in
            if isPresented {
                arrivalSheetPolicy = makeArrivalSheetPolicy(now: .now)
            } else {
                arrivalSheetPolicy = nil
            }
        }
        .onChange(of: checkInTimeZone) { _, _ in
            guard arrivalTimeSheetPresented else { return }
            let frozenNow = arrivalSheetPolicy?.now ?? .now
            arrivalSheetPolicy = makeArrivalSheetPolicy(now: frozenNow)
        }
        .sheetAdaptable(isPresented: $arrivalTimeSheetPresented) {
            if let arrivalSheetPolicy {
                let initialDate = formData.arrivalTime.map { arrivalSheetPolicy.date(for: $0) }
                TimeModal(
                    trip: trip,
                    arrivalPolicy: arrivalSheetPolicy,
                    timeZone: arrivalSheetPolicy.timeZone,
                    initialSelection: initialDate
                ) { date, timeZone in
                    formData.arrivalTime = LocalTime(from: date, timeZone: timeZone)
                    hasUserSelectedArrivalTime = true
                }
                .environment(trip)
            }
        }
        .sheetAdaptable(isPresented: $lateCheckoutSheetPresented) {
            // New: Using formData
            TimeModal(trip: trip, lateCheckoutTimeZone: checkInTimeZone) { date, timeZone in
                formData.requestedCheckoutTime = LocalTime(from: date, timeZone: timeZone)
                // Also update old state for now
//                lateCheckoutTimeSelection = LocalTime(from: date, timeZone: trip.property.timeZone ?? .current)
            }
            .environment(trip)
            
            // Old: Using individual state
//            TimeModal(trip: trip, type: .lateCheckout, timeZone: trip.property.timeZone ?? .current) { date in
//                lateCheckoutTimeSelection = LocalTime(from: date, timeZone: trip.property.timeZone ?? .current)
//            }
//            .environment(trip)
        }
        .sheetAdaptable(isPresented: $mobileKeySheetPresented) {
            // New: Using formData
            MobileKeyModal { acceptedTerms in
                formData.useMobileKey = true
                // Also update old state for now
//                useMobileKeySelection = true
            }
            
            // Old: Using individual state
//            MobileKeyModal() { acceptedTerms in
//                useMobileKeySelection = true
//            }
        }
        .scrollPosition($scrollPosition)
        .loadTask(id: trip.id) {
            await resolveCheckInTimeZone()
            try await dataStore.send(
                action: .updateTrip(
                    trip,
                    segments: .checkInScreen
                ),
                requestId: "CheckInScreen - fetch - \(trip.confirmationNumber)"
            )

           setInitialFormData()
        }
        .onChange(of: formData.arrivalTime) {
            showArrivalTimeMessage = false
        }
        .onChange(of: formData.parking) {
            showParkingOptionMessage = false
        }
        .task {
            showLateCheckout = await dataStore.checkLateCheckOutEligible(for: trip)
        }
    }
    
    func resolveCheckInTimeZone() async {
        let propertyId = trip.property.id ?? ""
        let bundledTimeZoneName = await dataStore.bundledTimeZoneIdentifier(for: propertyId)
        checkInTimeZone = CheckInHotelTimeZone.resolve(
            orderTimeZoneName: trip.property.timeZoneName,
            bundledTimeZoneName: bundledTimeZoneName
        )
    }

    func makeArrivalSheetPolicy(now: Date) -> ArrivalTimePolicy {
        ArrivalTimePolicy(
            arrivalDate: trip.arrivalDate,
            timeZone: checkInTimeZone,
            propertyCheckInTime: trip.property.checkInTime,
            now: now
        )
    }
    
    func setInitialFormData() {
        let policy = arrivalTimePolicy
        let initialArrivalDate: Date
        if hasUserSelectedArrivalTime, let arrivalTime = formData.arrivalTime {
            initialArrivalDate = policy.clamp(policy.date(for: arrivalTime))
        } else {
            initialArrivalDate = policy.defaultDate(
                estimatedArrivalTime: trip.stay.checkIn.estimatedArrivalTime,
                propertyCheckInTime: trip.property.checkInTime
            )
        }
        formData.arrivalTime = policy.localTime(from: initialArrivalDate)

        if trip.stay.checkInStatus == .checkedInMobile {
            // Already checked in - load values from stay
            let status = trip.stay.checkOut.lateCheckOutRequestStatus

            formData.requestedCheckoutTime = {
                switch status {
                case .requested(let time), .confirmed(let time): return time
                case .none: return nil
                }
            }()
            formData.housekeeping = trip.stay.housekeeping.option ?? .accepted
            formData.parking = trip.stay.parking.options.first { $0.isSelected } ?? .noParking
            formData.currency = trip.stay.currency.selected ?? .local
            // TODO: -
            formData.useMobileKey = trip.stay.mobileKeyService.keyStatus == .requested || trip.stay.mobileKeyService.keyStatus == .ready
        } else {
            // Not checked in yet (checkInEligible) - set defaults
            formData.requestedCheckoutTime = nil
            formData.parking = trip.stay.parking.options.isEmpty ? nil: .noParking
            formData.housekeeping = .accepted
            formData.useMobileKey = false

            // Use alternate if it matches user's preferred, otherwise local
            if let alternate = trip.stay.currency.alternate,
               currencyPreferences.preferredCurrencyCode == alternate.code {
                formData.currency = alternate
            } else {
                formData.currency = .local
            }
        }
    }
    
    var headerView: some View {
        VStack(alignment: .leading, spacing: .space.xLarge) {
            VStack(alignment:.leading, spacing: .space.demiXLarge) {
                Text(Localizable.checkinGreetingText(guestName))
                    .textStyle(.bodyMedium)
                
                VStack(alignment:.leading, spacing: .space.small) {
                    Text(Localizable.confirmationNumberLabel)
                        .textStyle(.overline)
                        .foregroundStyle(.theme.text.alternate)
                    Text(trip.confirmationNumber)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                }
            }
            
            PropertyInformationHeader(contentType: .tripInformation)
        }
        .padding(.horizontal, .spaceRole.appMargin)
        .padding(.bottom, .space.xLarge)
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
                if showLateCheckout {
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
                }
                
                // Mobile key
                if showMobileKeySection {
                    if showMobileKeyToggle {
                        TripsListItem {
                            Text(Localizable.mobileKeyHeader)
                                .textStyle(.subtitleLarge)
                                .foregroundStyle(.theme.text.default)
                        } subtitleContent: {
                            Text(Localizable.mobileKeyDescription)
                                .textStyle(.bodySmall)
                                .foregroundStyle(.theme.text.alternate)
                        } trailingContent: {
                            Toggle("", isOn: $formData.useMobileKey)
                                .frame(width: 60)
                        } footerContent: {
                            Button {
                                
                            } label: {
                                Text(Localizable.mobileKeyIntroduction)
                                    .textStyle(.bodyExtraSmall)
                                    .foregroundStyle(.theme.text.default)
                            }
                        }
                        .onTapGesture {
                            mobileKeySheetPresented = true
                        }
                    } else {
                        TripsListItem {
                            Text(Localizable.mobileKeyHeader)
                                .textStyle(.subtitleLarge)
                                .foregroundStyle(.theme.text.default)
                        } subtitleContent: {
                            // TODO: -
                            Text(mobileKeyStatus ?? "")
                                .textStyle(.bodySmall)
                                .foregroundStyle(.theme.text.alternate)
                        } footerContent: {
                            Button {
                                // TODO: - to mobile key description
                            } label: {
                                Text(Localizable.mobileKeyIntroduction)
                                    .textStyle(.bodyExtraSmall)
                                    .foregroundStyle(.theme.text.default)
                            }
                        }
                    }
                }
                
                // Housekeeping
                if (trip.stay.isHouseKeepingServiceOffered || trip.isShortStay){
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

                // Parking
                if showParkingSection {
                    VStack(spacing: .space.large) {
                        if showParkingOptionMessage {
                            TripsMessageInline(description: String(localized: Localizable.parkingDescription))
                                .id(ScrollId.parkingOptionMessage.rawValue)
                        }
                        
                        VStack(alignment: .leading, spacing: .space.medium) {
                            TripsListItemLarge(
                                title: String(localized: Localizable.parkingSectionTitle),
                                subtitle: String(localized: Localizable.parkingSectionSubtitle)
                            )
                            
                            VStack(alignment: .leading, spacing: 0) {
                                Group {
                                    ForEach(parkingOptions, id: \.code) { parkingOption in
                                        TripsListRadioButton(
                                            tag: parkingOption,
                                            selection: $formData.parking,
                                            title: parkingOption.location ?? "",
                                            body: parkingCostDescription(cost: parkingOption.price),
                                            disclaimer: parkingOption.description
                                        )
                                    }
                                }
                                .padding(.vertical, .space.medium)
                            }
                        }
                    }
                }
            }
            .fullWidthCardStyle(with: .theme.background.content)

//            CurrencySelectionView { currencyOption in
////                useLocalCurrencySelection = (currencyOption == .local)
//                currencySelection = currencyOption
//            }
            
//            CurrencySelectionView(currencyOption: $currencySelection)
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
    
    var showMobileKeySection: Bool {
//        trip.stay.mobileKeyService.isEligible
        false // mobile key is not implemented in the app yet
    }
    
    var showMobileKeyToggle: Bool {
        trip.stay.mobileKeyService.isEligible
        && trip.stay.mobileKeyService.keyStatus != .requested
        && trip.stay.mobileKeyService.keyStatus != .ready
    }
    
    // TODO: - Localize key status
    var mobileKeyStatus: String? {
        String(describing: trip.stay.mobileKeyService.keyStatus)
    }
    
    var showParkingSection: Bool {
        trip.stay.parking.options.count > 0
    }
    
    
    func parkingCostDescription(cost: String?) -> String? {
        guard let cost else { return nil }
        
        return "\(cost) \(trip.property.currency ?? "")/day"
    }
    
    func checkIn() async {
        do {
            let policy = arrivalTimePolicy
            if let arrivalTime = formData.arrivalTime {
                formData.arrivalTime = policy.localTime(from: policy.date(for: arrivalTime))
            }

            // Validate and create manifest using formData
            let manifest = try formData.toCheckInManifest(trip: trip)
            currencyPreferences.preferredCurrencyCode = formData.currency?.code

            try await dataStore.send(
                action: .checkIn(trip, manifest: manifest),
                requestId: "CheckInScreen - check in - \(trip.confirmationNumber)"
            )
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
        } catch {
            errorMessage = String(localized: Localizable.checkInIneligibleError)
        }
    }
    
}

private extension Trip {
    func standardCheckoutTime(in timeZone: TimeZone) -> Date {
        let departureDate = departureDate.startDate(in: timeZone)
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = timeZone
        
        return calendar.date(bySetting: .hour, value: 12, of: departureDate) ?? Date()
    }
}

extension CheckInScreen {
    
    struct TimeModal: View {
        @Environment(\.dismiss) var dismiss
        @State private var dateSelection: Date = .now
        let trip: Trip
        let type: TimeModalType
        let timeZone: TimeZone
        let arrivalPolicy: ArrivalTimePolicy?
        let initialSelection: Date?
        var onSave: (Date, TimeZone) -> Void
        
        enum TimeModalType {
            case arrivalTime
            case lateCheckout
        }
        
        var titleText: String {
            switch type {
            case .arrivalTime:
                String(localized: Localizable.arrivalPickerTitle)
            case .lateCheckout:
                String(localized: Localizable.checkOutPickerTitle)
            }
        }
        
        var descriptionText: String {
            switch type {
            case .arrivalTime:
                let checkInTime = trip.property.checkInTime ?? (try? LocalTime(hour: 16, minute: 0))!
                return String(
                    localized: Localizable.arrivalPickerDescription(
                        checkInTime.formatted(.hourMinute)
                    )
                )
            case .lateCheckout:
                return String(localized: Localizable.checkOutPickerDescription)
            }
        }
        
        init(
            trip: Trip,
            arrivalPolicy: ArrivalTimePolicy,
            timeZone: TimeZone,
            initialSelection: Date? = nil,
            onSave: @escaping (Date, TimeZone) -> Void
        ) {
            self.trip = trip
            self.type = .arrivalTime
            self.timeZone = timeZone
            self.arrivalPolicy = arrivalPolicy
            self.initialSelection = initialSelection
            self.onSave = onSave

            let selection = initialSelection.map { arrivalPolicy.normalizedSelection(from: $0) }
                ?? arrivalPolicy.defaultDate(
                    estimatedArrivalTime: trip.stay.checkIn.estimatedArrivalTime,
                    propertyCheckInTime: trip.property.checkInTime
                )
            _dateSelection = State(initialValue: selection)
        }

        init(
            trip: Trip,
            lateCheckoutTimeZone timeZone: TimeZone,
            onSave: @escaping (Date, TimeZone) -> Void
        ) {
            self.trip = trip
            self.type = .lateCheckout
            self.timeZone = timeZone
            self.arrivalPolicy = nil
            self.initialSelection = nil
            self.onSave = onSave
            _dateSelection = State(initialValue: trip.standardCheckoutTime(in: timeZone))
        }

        private var clampedDateSelection: Binding<Date> {
            Binding(
                get: { dateSelection },
                set: { newValue in
                    guard let arrivalPolicy else {
                        dateSelection = newValue
                        return
                    }
                    let valid = arrivalPolicy.normalizedSelection(from: newValue)
                    dateSelection = valid
                }
            )
        }
        
        var body: some View {
            VStack {
                HStack {
                    Spacer()
                        .frame(maxWidth: .infinity)
                    
                    Text(titleText)
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)
                        .fixedSize(horizontal: true, vertical: false)
                        .accessibilityIdentifier("tooltipSubtitle")
                    
                    HStack {
                        Spacer()
                        Icon.system(type: .clear).image
                            .resizable()
                            .frame(width: 24, height: 24)
                            .foregroundStyle(.theme.icon.default)
                            .onTapGesture {
                                dismiss()
                            }
                            .accessibilityIdentifier("dismissButton")
                    }
                    .frame(maxWidth: .infinity)

                }
                .frame(maxWidth: .infinity)
                .padding(.horizontal, 32)
                .padding(.top, with: .demiXLarge)
                
                HorizontalDivider()
                
                VStack {
                    Text(descriptionText)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)
                        .multilineTextAlignment(.leading)
                    if type == .arrivalTime, let arrivalPolicy {
                        ArrivalDateTimePicker(
                            selection: clampedDateSelection,
                            policy: arrivalPolicy,
                            timeZone: timeZone
                        )
                    } else {
                        DatePicker("", selection: $dateSelection, displayedComponents: .hourAndMinute)
                            .datePickerStyle(.wheel)
                            .labelsHidden()
                            .environment(\.timeZone, timeZone)
                    }
                }
                .padding(.horizontal, 32)
                
                HorizontalDivider()
                
                PrimaryButton(Localizable.saveButtonLabel) {
                    if type == .arrivalTime, let arrivalPolicy {
                        let validDate = arrivalPolicy.normalizedSelection(from: dateSelection)
                        onSave(validDate, timeZone)
                    } else {
                        onSave(dateSelection, timeZone)
                    }
                    dismiss()
                }
                .frame(maxWidth: .infinity)
                .padding(.horizontal, with: .appMargin)
                .padding(.top, 16)
                .padding(.bottom, with: .demiXLarge)
            }
        }
    }
    
    struct MobileKeyModal: View {
        @Environment(\.dismiss) var dismiss
        var onSave: (Bool) -> Void
        
        @State private var acceptedTerms: Bool = false
        
        var body: some View {
            VStack {
                Rectangle()
                    .frame(width: 42, height: 4)
                    .foregroundStyle(.theme.icon.alternate)
                    .cornerRadius(2.5)
                    .padding()
                
                HStack {
                    Text(Localizable.mobileKeyModalTitle)
                        .textStyle(.titleSmall)
                        .foregroundStyle(.theme.text.default)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    
                    Spacer()
                    
                    Icon.system(type: .clear).image
                        .resizable()
                        .frame(width: 24, height: 24)
                        .foregroundStyle(.theme.icon.default)
                        .onTapGesture {
                            dismiss()
                        }
                        .accessibilityIdentifier("dismissButton")
                }
                .frame(maxWidth: .infinity)
                .padding(.horizontal, 32)
                
                HorizontalDivider()
                
                VStack {
                    Text("\(Localizable.mobileKeyModalMessage1)\n\(Localizable.mobileKeyModalMessage2)")
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)
                        .multilineTextAlignment(.leading)
                    HorizontalDivider()
                    
                    HStack {
                        Text(Localizable.mobileKeyModalAcceptText)
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.default)
                            .multilineTextAlignment(.leading)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        Toggle("", isOn: $acceptedTerms)
                            .frame(width: 60)
                    }
                }
                .padding(.horizontal, 32)
                
                HorizontalDivider()
                
                PrimaryButton(Localizable.mobileKeyModalRequestButton) {
                    onSave(acceptedTerms)
                    dismiss()
                }
                .disabled(acceptedTerms == false)
                .frame(maxWidth: .infinity)
                .padding(.horizontal, with: .appMargin)
                .padding(.top, 16)
                .padding(.bottom, with: .demiXLarge)
            }
        }
    }
}

extension CheckInScreen {
    struct Localizable {
        static var checkInTitle: LocalizedStringResource {
            return .init(
                "check_in_title",
                defaultValue: "Check In",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In page title"
            )
        }
        
        static func checkinGreetingText(_ guestName: String) -> LocalizedStringResource {
            return .init(
                "check_in_greeting_text",
                defaultValue: "Hi \(guestName). Let's get you checked in for your stay.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In greeting text"
            )
        }
        
        static var confirmationNumberLabel: LocalizedStringResource {
            return .init(
                "check_in_confirmation_number_label",
                defaultValue: "CONFIRMATION NUMBER",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In Confirmation Number"
            )
        }
        
        static var checkInTripInfoGuests: LocalizedStringResource {
            return .init(
                "check_in_trip_information_guests",
                defaultValue: "Guests Per Room",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In Trip Information Guests per room"
            )
        }
        
        static var roomNumberLabel: LocalizedStringResource {
            return .init(
                "check_in_room_number_label",
                defaultValue: "Rooms",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In Trip Information Rooms label"
            )
        }
        
        static var arrivalTimeHeader: LocalizedStringResource {
            return .init(
                "check_in_arrival_time_header",
                defaultValue: "Arrival Time",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In arrival time header"
            )
        }
        
        static var arrivalExpectation: LocalizedStringResource {
            return .init(
                "check_in_arrival_expectation",
                defaultValue: "When can we expect you?",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In arrival description text"
            )
        }
        
        static var arrivalPickerTitle: LocalizedStringResource {
            return .init(
                "check_in_arrival_picker_title",
                defaultValue: "Arrival Time",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In arrival Arrival Time title"
            )
        }
        
        static func arrivalPickerDescription(_ checkInTime: String) -> LocalizedStringResource {
            return .init(
                "check_in_arrival_picker_description",
                defaultValue: "Please give an hour’s notice if you’re arriving before \(checkInTime) and 30 minutes if you’re arriving after.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In arrival time picker description"
            )
        }
        
        static var selectArrivalTime: LocalizedStringResource {
            return .init(
                "check_in_select_arrival_time",
                defaultValue: "Please select an arrival time.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In select arrival time text"
            )
        }
        
        static var checkOutHeader: LocalizedStringResource {
            return .init(
                "check_out_header",
                defaultValue: "Late Checkout",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check Out header"
            )
        }
        
        static var noSelectionString: LocalizedStringResource {
            return .init(
                "no_selection_string",
                defaultValue: "None",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "no selection string"
            )
        }
        
        static var checkOutPickerTitle: LocalizedStringResource {
            return .init(
                "check_out_picker_title",
                defaultValue: "Late Checkout",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check Out picker title"
            )
        }
        
        static var checkOutPickerDescription: LocalizedStringResource {
            return .init(
                "check_out_picker_description",
                defaultValue: "We’ll do our best to accommodate you upon arrival.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In arrival Arrival Time title"
            )
        }
        
        static var saveButtonLabel: LocalizedStringResource {
            return .init(
                "check_out_picker_save_button_label",
                defaultValue: "Save",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In time picker save button label"
            )
        }
        
        static var mobileKeyHeader: LocalizedStringResource {
            return .init(
                "mobile_key_header",
                defaultValue: "Mobile Key",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile Key header"
            )
        }
        
        static var mobileKeyRequested: LocalizedStringResource {
            return .init(
                "check_out_mobile_key_requested",
                defaultValue: "Requested",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile Key Requested status"
            )
        }

        static var lateCheckOutRequested: LocalizedStringResource {
            return .init(
                "late_check_out_requested",
                defaultValue: "Requested",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Late Check Out Requested"
            )
        }
        
        static var lateCheckOutStandard: LocalizedStringResource {
            return .init(
                "late_check_out_starndard",
                defaultValue: "Starndard",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Late Check Out Starndard"
            )
        }

        static var mobileKeyDescription: LocalizedStringResource {
            return .init(
                "check_out_mobile_key_description",
                defaultValue: "Use Mobile Key to unlock your room and places around the hotel.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile Key description text"
            )
        }

        static var mobileKeyIntroduction: LocalizedStringResource {
            return .init(
                "check_out_mobile_key_introduction",
                defaultValue: "What is Mobile Key?",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile Key introduction text"
            )
        }

        static var mobileKeyModalTitle: LocalizedStringResource {
            return .init(
                "check_out_mobile_key_modal_title",
                defaultValue: "Almost There",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile Key modal title"
            )
        }
        
        static var mobileKeyModalMessage1: LocalizedStringResource {
            return .init(
                "check_out_mobile_key_modal_message1",
                defaultValue: "Before we can deliver your Mobile Key, please accept the terms and conditions.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile Key modal message 1 "
            )
        }
        
        static var mobileKeyModalMessage2: LocalizedStringResource {
            return .init(
                "check_out_mobile_key_modal_message2",
                defaultValue: "Once requested, please visit the front desk so we can enable your Mobile Key.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile Key modal message 2"
            )
        }
        
        static var mobileKeyModalAcceptText: LocalizedStringResource {
            return .init(
                "check_out_mobile_key_modal_accept_text",
                defaultValue: "I accept the Terms of Use required to use Mobile Key.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile Key modal accept text"
            )
        }
        
        static var mobileKeyModalRequestButton: LocalizedStringResource {
            return .init(
                "check_out_mobile_key_modal_request_button",
                defaultValue: "Request Mobile Key",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Mobile Key modal request button label"
            )
        }
        
        static var housekeepingHeader: LocalizedStringResource {
            return .init(
                "housekeeping_header",
                defaultValue: "Housekeeping",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Housekeeping header"
            )
        }
        
        static var housekeepingAcceptLabel: LocalizedStringResource {
            return .init(
                "housekeeping_accept_label",
                defaultValue: "Accept",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Housekeeping Accept Label"
            )
        }
        
        static var dailyHousekeepingAcceptBody: LocalizedStringResource {
            return .init(
                "housekeeping_accept_body_daily",
                defaultValue: "Provide housekeeping services every day of my stay.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Housekeeping Accept body - daily"
            )
        }

        static var everyOtherDayHousekeepingAcceptBody: LocalizedStringResource {
            return .init(
                "housekeeping_accept_body_every_other_day",
                defaultValue: "Provide housekeeping services every other day of my stay.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Housekeeping Accept body - every other day"
            )
        }

        static var housekeepingDeclineLabel: LocalizedStringResource {
            return .init(
                "housekeeping_decline_label",
                defaultValue: "Decline",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Housekeeping Decline Label"
            )
        }
        
        static var housekeepingDeclineBody: LocalizedStringResource {
            return .init(
                "housekeeping_decline_body",
                defaultValue: "Do not provide housekeeping services during my stay.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Housekeeping Decline body"
            )
        }

        static var houseKeepingPreviouslyDeclined: LocalizedStringResource {
            return .init(
                "house_keeping_previously_declined",
                defaultValue: "You previously declined service. To adjust this preference, send us a chat or stop by the front desk.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Housekeeping previously declined"
            )
        }

        static var houseKeepingPreviouslyAccepted: LocalizedStringResource {
            return .init(
                "house_keeping_previously_accepted",
                defaultValue: "You previously accepted service. To adjust this preference, send us a chat or stop by the front desk.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Housekeeping previously accepted"
            )
        }

        static var houseKeepingUnavailable: LocalizedStringResource {
            return .init(
                "house_keeping_unavailable",
                defaultValue: "Due to the length of your stay, housekeeping services will be provided after checkout.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Housekeeping unavailable"
            )
        }
        
//        static var checkinPreparingLabel: LocalizedStringResource {
//            return .init(
//                "check_in_preparing_label",
//                defaultValue: "Check In - Preparing",
//                table: "Check In",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Check In preparing label (ad-hoc translation)"
//            )
//        }
        
        static var parkingDescription: LocalizedStringResource {
            return .init(
                "parking_description",
                defaultValue: "Please select a parking option.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Check In parking description"
            )
        }
        
        static var parkingSectionTitle: LocalizedStringResource {
            return .init(
                "parking_section_title",
                defaultValue: "Choose a Parking Option",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Parking section title"
            )
        }
        
        
        static var parkingSectionSubtitle: LocalizedStringResource {
            return .init(
                "parking_section_subtitle",
                defaultValue: "Select your preferred parking option. Parking is based on availability and additional fees may apply.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Parking section subtitle"
            )
        }
        
        // Parking options may be coming from data
        static var parkingOptionDeclined: LocalizedStringResource {
            return .init(
                "parking_option_no_parking",
                defaultValue: "No Parking",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Parking declined"
            )
        }
        
        static var parkingOptionSelf: LocalizedStringResource {
            return .init(
                "parking_option_self_parking",
                defaultValue: "Self Parking",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Parking option - self parking"
            )
        }
        
        static var parkingOptionSelfBody: LocalizedStringResource {
            return .init(
                "parking_option_self_parking_body",
                defaultValue: "Free",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Parking option body - self parking"
            )
        }
        
        static var parkingOptionValet: LocalizedStringResource {
            return .init(
                "parking_option_valet_parking",
                defaultValue: "Valet Parking",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Parking option - valet parking"
            )
        }
        
        static var currencySectionTitle: LocalizedStringResource {
            return .init(
                "currency_section_title",
                defaultValue: "Currency",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Currency section title"
            )
        }
        
        static var currencySectionSubtitle: LocalizedStringResource {
            return .init(
                "currency_section_subtitle",
                defaultValue: "Select your preferred currency for charges.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Currency section subtitle"
            )
        }
        
        static var currencyLocalLabel: LocalizedStringResource {
            return .init(
                "currency_local_label",
                defaultValue: "Local",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Currency Local label"
            )
        }
        
        static func currencyLocalBody(_ currency: String) -> LocalizedStringResource {
            return .init(
                "currency_local_body",
                defaultValue: "View charges in the hotel's local currency, \(currency)",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Currency Local body"
            )
        }
        
        static var currencyAlternateLabel: LocalizedStringResource {
            return .init(
                "currency_alternate_label",
                defaultValue: "Alternate",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Currency Alternate label"
            )
        }
        
        static var currencyAlternateBody: LocalizedStringResource {
            return .init(
                "currency_alternate_body",
                defaultValue: "View charges in the same currency as your other credit card charges.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Currency Alternate body"
            )
        }
        
        static var billingSectionTitle: LocalizedStringResource {
            return .init(
                "billing_section_title",
                defaultValue: "Billing Information",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Billing section title"
            )
        }
        
        static var billingSectionSubtitle: LocalizedStringResource {
            return .init(
                "billing_section_subtitle",
                defaultValue: "Your credit card will be charged for this stay. If you want to use a different card, give us a call or stop by the front desk.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Billing section subtitle"
            )
        }
        
        static var platinumEliteBenefits: LocalizedStringResource {
            return .init(
                "platinum_elite_benefits",
                defaultValue: "Platinum Elite Benefits",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Platinum Elite Benefits text"
            )
        }
        
        static var complementaryUpgradeEligible: LocalizedStringResource {
            return .init(
                "complimentary_upgrade_eligible_title",
                defaultValue: "Eligible for Complimentary Upgrade",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Eligible for Complimentary Upgrade text"
            )
        }
        
        static var complementaryUpgradeBody: LocalizedStringResource {
            return .init(
                "complimentary_upgrade_eligible_body",
                defaultValue: "Based on room availability at check-in, we’ll do our best to upgrade your room.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Eligible for Complimentary Upgrade body"
            )
        }
        
        static var requestLateCheckoutTitle: LocalizedStringResource {
            return .init(
                "request_late_checkout_title",
                defaultValue: "Request Late Checkout",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Request Late Checkout title"
            )
        }
        
        static var requestLateCheckoutBody: LocalizedStringResource {
            return .init(
                "request_late_checkout_body",
                defaultValue: "As a Platinum Elite member, your benefits include priority late checkout. We’ll do our best to accommodate your request upon your arrival.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Request Late Checkout body"
            )
        }
        
        static var arrivalGiftTitle: LocalizedStringResource {
            return .init(
                "arrival_gift_title",
                defaultValue: "Arrival Gift",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Arrival Gift Title"
            )
        }
        
        static var arrivalGiftBody: LocalizedStringResource {
            return .init(
                "arrival_gift_body",
                defaultValue: "Enjoy a welcome gift of 1,000 points. If you prefer the food and beverage item, let us know when you arrive.",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Arrival Gift body"
            )
        }

        static var checkInIneligibleError: LocalizedStringResource {
            return .init(
                "check_in_ineligible_error",
                defaultValue: "This trip is not eligible for check-in",
                table: "Check In",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Error message when trip is not eligible for check-in"
            )
        }
    }
}

#Preview("Check In") {
    BonvoyNavigationStack {
        CheckInScreen()
            .environment(DataStore.mockStore())
            .environment(\.viewFetcher, ViewFetcher.mockFetcher)
            .previewLocale(Locale.current.identifier, showControl: true)
            .trip(TripBuilder.checkInEligible)
    }
}
