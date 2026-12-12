//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 2/24/25.
//

import SwiftUI
import CommonUI

struct FindReservationScreen: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(\.navControl) var navControl

    @State private var firstName: String = ""
    @State private var lastName: String = ""
    @State private var confirmationNumber: String = ""
    @State private var checkInDate: Date? = nil

    @State private var inputValid: Bool = false
    @State private var confirmationNumberErrorMessage: String? = nil
    @State private var isLoading: Bool = false
    @State private var showError: Bool = false
    @State private var errorCount: Int = 0
    @State private var shouldShowInfo: Bool = false

    @FocusState private var focusedField: FocusField?

    enum FocusField: Hashable {
        case firstName
        case lastName
        case confirmationNumber
        case checkInDate
    }
    
    var errorMessage: LocalizedStringResource {
        if errorCount < 2 {
            Localizable.tryAgainErrorMessage
        } else {
            Localizable.customerServiceErrorMessage()
        }
    }
    
    var confirmationNumberGuideView: some View {
        BonvoyNavigationStack {
            VStack(alignment: .center, spacing: .space.xLarge) {
                Text(LocalizedStringResource.FindReservation.findReservationGuideTitle)
                    .textStyle(.subtitleExtraLarge)
                    .padding(.top, .space.xLarge)
                    
                Text(LocalizedStringResource.FindReservation.findReservationGuideContentOne)
                    .textStyle(.bodyMedium)
                Text(LocalizedStringResource.FindReservation.findReservationGuideContentTwo)
                    .textStyle(.bodyMedium)
                    .padding(.top, -.space.large)
                
                PrimaryButton(CheckInConfirmationScreen.Localizable.doneButtonText) {
                    shouldShowInfo.toggle()
                }
                .padding(.bottom, .space.xLarge)
            }
            .foregroundStyle(.theme.text.default)
            .appMargin()
            .scaffold(title: "")
        }
        .presentationDragIndicator(.visible)
        .presentationCornerRadius(30)
        .presentationDetents([.fraction(0.4)])
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            Text(Localizable.findReservationExplanation)
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.default)
                .accessibilityIdentifier("findReservationBody")
            formView
        }
        .appMargin()
        .scaffold(largeTitle: Localizable.findReservationTitle.toString())
        .background (.theme.background.content)
        .hideBonvoyTabBar()
        .safeAreaInset(edge: .bottom, content: {
            footerView
                .overlay(
                    errorToast
                )
        })
        .sheet(isPresented: $shouldShowInfo, content: {
            confirmationNumberGuideView
        })
        .task {
            if let loyaltyInfo = dataStore.loyaltyInfo {
                firstName = loyaltyInfo.givenName
                lastName = loyaltyInfo.surname
            }
        }
        .trackViewAnalytics(for: .onAppear) {
            TripsAnalytics.TripsFindReservation.screenViewed
        }
    }
    
    var formView: some View {
        VStack(spacing: .space.demiXLarge) {
            // first name, last name
            HStack(spacing: .space.medium) {
                TextInput(Localizable.findReservationLastName, text: $lastName, errorMessage: nil)
                    .accessibilityIdentifier("lastNameField")
                    .focused($focusedField, equals: .lastName)
                    .submitLabel(.next)
                    .onSubmit { focusedField = .confirmationNumber }
                    .onChange(of: lastName) {
                        validateInputs()
                    }
                
                TextInput(Localizable.findReservationFirstName, text: $firstName, errorMessage: nil)
                    .accessibilityIdentifier("firstNameField")
                    .focused($focusedField, equals: .firstName)
                    .submitLabel(.next)
                    .onSubmit { focusedField = .lastName }
                    .onChange(of: firstName) {
                        validateInputs()
                    }
            }

            ConfirmationNumberInput(Localizable.findReservationConfirmationNumber, text: $confirmationNumber, shouldShowInfo: $shouldShowInfo, errorMessage: confirmationNumberErrorMessage)
                .focused($focusedField, equals: .confirmationNumber)
                .submitLabel(.next)
                .onSubmit { focusedField = .checkInDate }
                .onChange(of: confirmationNumber) {
                    validateConfirmationNumber()
                    validateInputs()
                }

            DateInput(Localizable.findReservationCheckInDate, date: $checkInDate, errorMessage: nil)
                .focused($focusedField, equals: .checkInDate)
                .submitLabel(.done)
                .onChange(of: checkInDate) {
                    validateInputs()
                }
        }
    }
    
    var footerView: some View {
        VStack {
            Color.theme.uiElement.divider
                .frame(height: 1)
            
            PrimaryButton(Localizable.findReservationContinueCTA, type: .large, isLoading: isLoading) {
                guard let checkInDate else { return }
                guard confirmationNumberErrorMessage == nil else { return }
                
                isLoading = true
                
                Task {
                    do {
                        let foundTrip = try await dataStore.send(
                            action: .findTrip(confirmationNumber: confirmationNumber, firstName: firstName, lastName: lastName, startDate: checkInDate),
                            requestId: "FindReservationScreen - findTrip \(confirmationNumber)"
                        )

                        isLoading = false
                        navControl.push(TripsDestination.tripContainer(rootDestination: .yourReservation, with: foundTrip))
                        
                    } catch {
                        errorCount += 1
                        showError = true
                        isLoading = false
                    }
                }
            }
            .padding(.vertical, 16)
            .padding(.horizontal, .space.xLarge)
            .disabled(inputValid == false)
            .accessibilityIdentifier("continueButton")
        }
    }
    
    @ViewBuilder var errorToast: some View {
        if showError {
            VStack(alignment: .center) {
                HStack(alignment: .top, spacing: .space.large) {
                    Icon.system(type: .alert)
                        .image
                        .resizable()
                        .frame(width: 24, height: 24)
                        .foregroundStyle(.theme.icon.actionInverse)
                        .accessibilityIdentifier("errorToastIcon")
                    
                    Text(errorMessage)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.defaultInverse)
                        .multilineTextAlignment(.leading)
                        .frame(maxWidth: .infinity)
                        .accessibilityIdentifier("errorToastMessage")
                    
                    Button {
                        showError = false
                    } label: {
                        Icon.system(type: .clear)
                            .image
                            .resizable()
                            .frame(width: 24, height: 24)
                            .foregroundStyle(.theme.icon.actionInverse)
                    }
                    .accessibilityIdentifier("dismissToastButton")
                }
                .padding(.space.large)
            }
            .background(.theme.background.messageError)
            .cornerRadius(.borderRadius.medium)
            .frame(height: 72)
            .padding(.horizontal, .space.xLarge)
            .padding(.bottom, 170)
            .shadow(color: .black.opacity(0.07), radius: 10, x: 0, y: 4)
            .accessibilityElement(children: .contain)
            .accessibilityIdentifier("reservationErrorToast")
        } else {
            EmptyView()
        }
    }
    
    func validateConfirmationNumber() {
        guard confirmationNumber.isEmpty == false else {
            confirmationNumberErrorMessage = nil
            return
        }
        
        if confirmationNumber.count != 8 {
            confirmationNumberErrorMessage =  String(localized: Localizable.findReservationConfirmationLength)
        } else {
            confirmationNumberErrorMessage = nil
        }
    }
    
    func validateInputs() {
        let firstNameValid = firstName.isEmpty == false
        let lastNameValid = lastName.isEmpty == false
        
        let confirmationNumberValid = confirmationNumber.isEmpty == false &&
                                      confirmationNumber.range(of: "^[0-9]*$", options: .regularExpression) != nil &&
                                      confirmationNumber.count == 8
        
        let checkInDateValid = checkInDate != nil
        
        inputValid = firstNameValid &&
                     lastNameValid &&
                     confirmationNumberValid &&
                     checkInDateValid
    }
}

extension FindReservationScreen {
    struct Localizable {
        static var findReservationTitle: LocalizedStringResource {
            .init(
                "find_reservation_title",
                defaultValue: "Find a Reservation",
                table: "Find Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Find Reservation Screen title"
            )
        }
        
        static var findReservationExplanation: LocalizedStringResource {
            .init(
                "find_reservation_explanation",
                defaultValue: "Missing a reservation? Add it here to view and manage your upcoming hotel stay.",
                table: "Find Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Find Reservation Screen explanation"
            )
        }
        
        static var findReservationFirstName: LocalizedStringResource {
            .init(
                "find_reservation_first_name",
                defaultValue: "FIRST NAME",
                table: "Find Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Find Reservation first name field"
            )
        }
        
        static var findReservationLastName: LocalizedStringResource {
            .init(
                "find_reservation_last_name",
                defaultValue: "LAST NAME",
                table: "Find Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Find Reservation last name field"
            )
        }
        
        static var findReservationConfirmationNumber: LocalizedStringResource {
            .init(
                "find_reservation_confirmation_number",
                defaultValue: "CONFIRMATION NUMBER",
                table: "Find Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Find Reservation confirmation number field"
            )
        }
        
        static var findReservationConfirmationNumberSubtitle: LocalizedStringResource {
            .init(
                "find_reservation_confirmation_number_subtitle",
                defaultValue: "Marriott-booked reservations only contain numbers.",
                table: "Find Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Find Reservation confirmation number subtitle"
            )
        }
        
        static var findReservationCheckInDate: LocalizedStringResource {
            .init(
                "find_reservation_check_in_date",
                defaultValue: "CHECK IN DATE",
                table: "Find Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Find Reservation check in date input"
            )
        }
        
        static var findReservationContinueCTA: LocalizedStringResource {
            .init(
                "find_reservation_continue_button",
                defaultValue: "Continue",
                table: "Find Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Find Reservation Continue CTA"
            )
        }
        
        static var findReservationConfirmationLength: LocalizedStringResource {
            .init(
                "find_reservation_confirmation_length",
                defaultValue: "The confirmation number should be 8 digits long",
                table: "Find Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Find Reservation Confirmation length error."
            )
        }
        
        static var tryAgainErrorMessage: LocalizedStringResource {
            .init(
                "find_reservation_try_again",
                defaultValue: "Sorry, we could not find that reservation. Please try again.",
                table: "Find Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Find Reservation 'Try Again' Error Message"
            )
        }
        
        static func customerServiceErrorMessage() -> LocalizedStringResource {
            let phoneNumber = "+1 800-468-4000"
            return .init(
                "find_reservation_customer_service",
                defaultValue: "Need some help? Please call Customer Care at \(phoneNumber).",
                table: "Find Reservation",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Find Reservation Customer Service Error Message"
            )
        }
    }
}

#Preview(traits: .chinese) {
    BonvoyNavigationStack {
        FindReservationScreen()
            .previewFontLoading()
            .environment(DataStore.mockStore())        
    }
}


//Task {
//    try? await dataStore.send(action: .findExistingReservation, requestId: "LoggedOutScreen: Find Existing Reservation")
//}
