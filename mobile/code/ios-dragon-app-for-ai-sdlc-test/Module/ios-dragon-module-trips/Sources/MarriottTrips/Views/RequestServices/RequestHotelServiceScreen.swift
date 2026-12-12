//
//  RequestHotelServiceScreen.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/13/2025.
//

import SwiftUI
import CommonUI

@Observable
class HotelServiceRequestForm {
    let option: GuestServiceOption
    var requestNote: String = ""
    var dueDate: Date?
    var comment: String = ""
    
    init(option: GuestServiceOption) {
        self.option = option
    }
    
    func configure(timeZone: TimeZone) {
        switch option.service.code {
        case .wakeUpCall:
            // Set default wake-up time to 8 AM tomorrow
            let calendar = Calendar.gregorian(in: timeZone)
            let tomorrow = LocalDate.today(in: timeZone).adding(days: 1)
            
            var components = DateComponents()
            components.year = tomorrow.year
            components.month = tomorrow.month
            components.day = tomorrow.day
            components.hour = 8
            components.minute = 0
            components.second = 0
            components.timeZone = timeZone
            dueDate = calendar.date(from: components)
            
        default:
            // No special configuration needed for other services
            break
        }
    }
    
    func toRequestInput() throws -> ServiceRequestInput {
        var errors: [FieldError] = []
        
        // Check if request note is required and not provided
        if option.isRequestNoteRequired && requestNote.isEmpty {
            errors.append(.missingRequestNote)
        }
        
        // Check if due date is allowed but not provided
        if option.isDueDateAllowed && dueDate == nil {
            errors.append(.missingDueDate)
        }
        
        if !errors.isEmpty {
            throw ValidationErrors(errors: errors)
        }
        
        return ServiceRequestInput(
            service: option,
            quantity: nil,
            requestNote: requestNote.isEmpty ? nil : requestNote,
            maxWaitTime: nil,  // Not used in UI, always nil
            dueDate: dueDate
        )
    }
    
    enum FieldError: Error {
        case missingRequestNote
        case missingDueDate
        
        var message: String {
            switch self {
            case .missingRequestNote: return "Please enter required details"
            case .missingDueDate: return "Please select a time"
            }
        }
    }
    
    struct ValidationErrors: Error {
        let errors: [FieldError]
    }
}


struct TimePickerConfig: Identifiable {
    let id = UUID()
    let header: LocalizedStringResource
    let text: LocalizedStringResource
    let defaultTime: Date
}

struct RequestHotelServiceScreen: View {

    @Environment(Trip.self) private var trip
    @Environment(\.navControl) private var navControl
    @Environment(\.snackbar) private var snackbar
    @Environment(DataStore.self) private var dataStore: DataStore
    @State private var scrollOffset: CGFloat = 0

    @State private var isLoading = false
    @State private var timePickerConfig: TimePickerConfig? = nil
    @State private var requestNoteError: String? = nil
    @State private var dueDateError: String? = nil
    
    @State var form: HotelServiceRequestForm
    
    let option: GuestServiceOption
    
    init(option: GuestServiceOption) {
        self.option = option
        self._form = State(initialValue: HotelServiceRequestForm(option: option))
    }
    
    var serviceCode: GuestServiceCode { option.service.code }
    var serviceDescription: String? { option.service.description }
    var navigationTitle: String { option.category?.description ?? option.service.description ?? "" }

    var body: some View {
        TrackableScrollView(title: .init(stringLiteral: navigationTitle)) {
            VStack(spacing: .space.demiXLarge) {
                if let subtitle {
                    Text(subtitle)
                        .textStyle(.bodyMedium)
                        .foregroundStyle(.theme.text.default)
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
                VStack(spacing: .space.large) {
                    // Show request note field if required
                    if option.isRequestNoteRequired {
                        TextInput("", placeholder: requestNotePlaceholderText, text: $form.requestNote, errorMessage: requestNoteError)
                    }
                    
                    // time input
                    if showTimeInputField {
                        timeInputView
                    }
                    
                    // comments
                    TextInput("", placeholder: Localizable.commentsPlaceHolder, text: $form.comment, errorMessage: nil)
                }
            }
            .padding(.horizontal, .spaceRole.appMargin)
        }
        .background(.theme.background.content)
        .scrollIndicators(.hidden)
        .footerButton(submitButtonTitle) {
            // Clear previous errors
            requestNoteError = nil
            dueDateError = nil
            
            do {
                let requestInput = try form.toRequestInput()
                
                let status = try await dataStore.send(
                    action: .requestServices(trip, inputs: [requestInput]),
                    requestId: "RequestHotelServiceScreen - requestServices \(trip.confirmationNumber)"
                )
                
                snackbar.defaultBottomPadding += 16
                switch status {
                case .success:
                    snackbar.show(
                        message: LocalizedStringResource.GuestServices.submitSuccess.toString(),
                        style: .standard,
                        actions: [.dismiss]
                    )
                    navControl.pop()
                case .partial:
                    snackbar.show(
                        message: "Something's gone wrong. Check \"My Requests\" for info.",
                        icon: nil,
                        style: .standard,
                        duration: .automatic,
                        actions: [.dismiss]
                    )
                    navControl.pop()
                case .failure:
                    snackbar.show(
                        message: "We're having trouble submitting your request. Please contact the front desk.",
                        style: .error,
                        actions: [.dismiss]
                    )
                    navControl.pop()
                }
            } catch let error as HotelServiceRequestForm.ValidationErrors {
                // Show field-specific errors
                for fieldError in error.errors {
                    switch fieldError {
                    case .missingRequestNote:
                        requestNoteError = fieldError.message
                    case .missingDueDate:
                        dueDateError = fieldError.message
                    }
                }
            } catch {
                snackbar.show(
                    message: "We're having trouble submitting your request. Please contact the front desk.",
                    style: .error,
                    actions: [.dismiss]
                )
            }
        }
        .sheetAdaptable(item: $timePickerConfig) { config in
            TimeWheelPickerView(
                selectedTime: $form.dueDate,
                defaultTime: config.defaultTime,
                header: config.header,
                text: config.text
            )
        }
        .environment(\.timeZone, timeZone)
        .onAppear {
            form.configure(timeZone: timeZone)
        }
    }
    
    var timeZone: TimeZone {
        trip.property.timeZone ?? .current
    }
    
}

extension RequestHotelServiceScreen {
    
    var subtitle: LocalizedStringResource? {
        switch serviceCode {
        case .valet: Localizable.valetDescription
        case .luggageAssistance: Localizable.luggageAssistanceDescription
        case .wakeUpCall: Localizable.wakeUpCallDescription
        case .shoeShine: Localizable.shoeShineDescription
        case .extraHousekeeping: Localizable.housekeepingDescription
        case .laundryDryCleaning: Localizable.laundryDescription
        case .cribDelivery: Localizable.cribDeliveryDescription
        default: nil
        }
    }
    
    var submitButtonTitle: LocalizedStringResource {
        switch serviceCode {
        case .valet: Localizable.requestValetSubmitButtonLabel
        case .luggageAssistance: Localizable.requestLuggageAssistanceSubmitButtonLabel
        case .wakeUpCall: Localizable.requestWakeUpCallSubmitButtonLabel
        default: Localizable.defaultSubmitButtonLabel
        }
    }
    
//    var requestNotePlaceholder: LocalizedStringResource {
//        // Provide better UX messaging based on service type
//        switch serviceCode {
//        case .valet: Localizable.valetPlaceHolder
//        default: "Enter details"
//        }
//    }
    
    var showTimeInputField: Bool {
        option.isDueDateAllowed
    }
    
    var timeInputFieldPlaceholderText: LocalizedStringResource {
        option.service.description.map(LocalizedStringResource.init) ?? Localizable.defaultTimeInputPlaceholderLabel
    }
    
    var showRequestNoteInputField: Bool {
        option.isRequestNoteRequired
    }
    
    var requestNotePlaceholderText: LocalizedStringResource {
        option.service.description.map(LocalizedStringResource.init) ?? Localizable.defaultRequestNotePlaceholderLabel
    }
    
    var timePickerHeader: LocalizedStringResource {
        switch serviceCode {
        case .wakeUpCall: LocalizedStringResource.GuestServices.wakeUpTime
        default: "Select Time"
        }
    }
    
    var timePickerText: LocalizedStringResource {
        switch serviceCode {
        case .wakeUpCall: Localizable.wakeUpCallDescription
        default: "Please select your preferred time."
        }
    }
    
    
    
//    @ViewBuilder
//    var additionalInputView: some View {
//        VStack(spacing: .space.large) {
//
//            
//            
//        }
//    }
    
    @ViewBuilder
    var timeInputView: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            InputWrapper(title: Localizable.timeInputHeaderLabel) {
                HStack {
                    if let dueDate = form.dueDate {
                        Text(dueDate, format: .date.time.hourMinute)
                            .foregroundStyle(.theme.text.default)
                    } else {
                        Text(timeInputFieldPlaceholderText)
                            .foregroundStyle(.theme.text.alternate)
                    }
                    Spacer()
                    Image(systemName: "chevron.down")
                        .foregroundStyle(.theme.icon.default)
                }
            }
            .onTapGesture {
                timePickerConfig = TimePickerConfig(
                    header: timePickerHeader,
                    text: timePickerText,
                    defaultTime: form.dueDate ?? .now
                )
            }
            
            if let dueDateError {
                Text(dueDateError)
                    .textStyle(.errorSmall)
                    .foregroundStyle(.theme.text.error)
                    .padding(.horizontal, .space.medium)
            }
        }
    }
    
}

extension GuestServiceCode {
        
//    var subtitle: String? {
//        switch self {
//        case .valet: String(localized: RequestHotelServiceScreen.Localizable.valetDescription)
//        case .luggageAssistance: String(localized: RequestHotelServiceScreen.Localizable.luggageAssistanceDescription)
//        case .wakeUpCall: String(localized: RequestHotelServiceScreen.Localizable.wakeUpCallDescription)
//        case .shoeShine: String(localized: RequestHotelServiceScreen.Localizable.shoeShineDescription)
//        case .extraHousekeeping: String(localized: RequestHotelServiceScreen.Localizable.extraHousekeepingDescription)
//        case .laundryDryCleaning: String(localized: RequestHotelServiceScreen.Localizable.laundryDescription)
//        case .cribDelivery: String(localized: RequestHotelServiceScreen.Localizable.cribDeliveryDescription)
//        default: nil
//        }
//    }
        
    // TODO: not sure where we find these
//    var primaryActionTitle: String {
//        switch self {
//        case .valet: "Request Car"
//        case .luggageAssistance: "Request Assistance"
//        case .wakeUpCall: "Wake Me"
//        default: String(localized: RequestHotelServiceScreen.Localizable.submitButtonLabel)
//        }
//    }
    
//    @MainActor
//    @ViewBuilder var additionalInputView: some View {
//        switch self {
//        case .valet:
//            TextInput("", placeholder: RequestHotelServiceScreen.Localizable.valetPlaceHolder, text: .constant(""), isSecured: false, errorMessage: nil)
//        case .wakeUpCall:
//            TextInput("", placeholder: RequestHotelServiceScreen.Localizable.timePlaceHolder, text: .constant(""), isSecured: false, errorMessage: nil)
//        default:
//            EmptyView()
//        }
//    }

}

extension RequestHotelServiceScreen {
    struct Localizable {
        static var commentsPlaceHolder: LocalizedStringResource {
            return .init(
                "comments_placeholder",
                defaultValue: "Comments (Optional)",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Comments placeholder"
            )
        }
        
//        static var valetPlaceHolder: LocalizedStringResource {
//            return .init(
//                "valet_placeholder",
//                defaultValue: "Valet Ticket Number",
//                table: "Guest Services",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Valet ticket number placeholder"
//            )
//        }
        
//        static var timePlaceHolder: LocalizedStringResource {
//            return .init(
//                "time_placeholder",
//                defaultValue: "Time",
//                table: "Guest Services",
//                bundle: .atURL(Bundle.module.bundleURL),
//                comment: "Time placeholder"
//            )
//        }
        
        static var valetDescription: LocalizedStringResource {
            return .init(
                "valet_description",
                defaultValue: "Ready to roll? Give us 20 minutes and we'll bring your car around.",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Valet description"
            )
        }
        
        static var luggageAssistanceDescription: LocalizedStringResource {
            return .init(
                "luggage_assistance_description",
                defaultValue: "Let us do the heavy lifting of carrying your bags to or from your room. We can even store your bags at the concierge desk.",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Luggage Assistance description"
            )
        }
        
        static var wakeUpCallDescription: LocalizedStringResource {
            return .init(
                "wake_up_call_description",
                defaultValue: "Give us the time. We'll give you a call.",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wake up call description"
            )
        }
        
        static var shoeShineDescription: LocalizedStringResource {
            return .init(
                "shoe_shine_description",
                defaultValue: "Add some polish to your look with our shoe shine service.",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Shoe shine description"
            )
        }
        
        static var housekeepingDescription: LocalizedStringResource {
            return .init(
                "extra_housekeeping_description",
                defaultValue: "Life can be messy. Extra housekeeping takes care of that.",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Housekeeping description"
            )
        }
        
        static var laundryDescription: LocalizedStringResource {
            return .init(
                "laundry_description",
                defaultValue: "Picked up from your door. Returned fresh and clean.",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Laundry description"
            )
        }
        
        static var cribDeliveryDescription: LocalizedStringResource {
            return .init(
                "crib_delivery_description",
                defaultValue: "Request a crib for your child so everyone can sleep tight.",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Crib Delivery description"
            )
        }
        
        static var defaultSubmitButtonLabel: LocalizedStringResource {
            return .init(
                "default_submit_button_label",
                defaultValue: "Submit",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Default submit button label"
            )
        }
        
        static var requestValetSubmitButtonLabel: LocalizedStringResource {
            return .init(
                "request_valet_submit_button_label",
                defaultValue: "Request Car",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Request Valet submit button label"
            )
        }
        
        static var requestWakeUpCallSubmitButtonLabel: LocalizedStringResource {
            return .init(
                "request_wake_up_call_submit_button_label",
                defaultValue: "Wake Me",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Request Wake Up Call submit button label"
            )
        }
        
        static var requestLuggageAssistanceSubmitButtonLabel: LocalizedStringResource {
            return .init(
                "request_luggage_assistance_submit_button_label",
                defaultValue: "Request Assistance",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Request Luggage Assistance submit button label"
            )
        }
        
        static var timeInputHeaderLabel: LocalizedStringResource {
            return .init(
                "time_input_header_label",
                defaultValue: "Time",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Time input header label"
            )
        }
        
        static var defaultTimeInputPlaceholderLabel: LocalizedStringResource {
            return .init(
                "default_time_input_placeholder_label",
                defaultValue: "Set Time",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Default time input placeholder label"
            )
        }
        
        static var defaultRequestNotePlaceholderLabel: LocalizedStringResource {
            return .init(
                "default_request_note_placeholder_label",
                defaultValue: "Enter Details",
                table: "Guest Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Default request note placeholder label"
            )
        }
    }
}


#Preview("Request Hotel Service") {
    let mockService = GuestServiceOption(
        service: Lookup(code: .wakeUpCall, description: "Wake-Up Call"),
        category: Lookup(code: .wakeUpCall, description: "Wake-Up Call"),
        isDueDateAllowed: true,
        isRequestNoteRequired: false,
        minCount: 1,
        maxCount: 1
    )

    BonvoyNavigationStack {
        RequestHotelServiceScreen(option: mockService)
    }
    .previewLocale(Locale.current.identifier, showControl: true)
    .trip(TripBuilder.inStay)
    .environment(DataStore.mockStore())
}
