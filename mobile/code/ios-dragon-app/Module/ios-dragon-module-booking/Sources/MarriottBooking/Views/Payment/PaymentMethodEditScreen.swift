//
//  Payment.swift
//  MarriottBooking
//
//  Created by Tao on 2025/8/14.
//

import SwiftUI
import CommonUI
import Common
import UXL

struct PaymentMethodEditScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    @Environment(\.snackbar) var snackbar
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var state

    var paymentMethod: PaymentMethodInfo?

    @State var formInput: PaymentMethodForm
    @State var creditCardTypes: [PickerData] = [
        PickerData(key: "", label: "")
    ]
    @State var cardPurposeTypes: [PickerData] = [
        PickerData(key: "", label: "")
    ]
    @State var selectedCreditCardTypeCode: String
    @State var cardNumber: String
    @State var expirationDate: String
    @State var cardPurposeChanged: Bool = false
    @State var holderNameChanged: Bool = false
    @State var cvvChanged: Bool = false
    @State var doneButtonClicked: Bool = false
    @State var ctaLoading: Bool = false
    @State var removeCardLoading: Bool = false
    @State var showDeleteCardConfirmation: Bool = false

    @State var showBasicCreditCardInputErrors: Bool = false
    @State var basicCreditCardInputValid: Bool = false

    @State var saveCardToProfile: Bool = false
    @State var isSavingNewCardInEdit: Bool = false

    @FocusState var cardNumberFocused: Bool
    @FocusState var expiratoinDateFocused: Bool
    @FocusState var holderNameFocused: Bool
    
    @State var postalCodeError: String?

    let propertyId: String
    let editMode: Bool
    var isLoggedIn: Bool {
        guard let loggedId = dataStore.guestCustomerId else { return false }
        return true
    }

    init(
        propertyId: String,
        paymentMethod: PaymentMethodInfo?,
    ) {
        self.propertyId = propertyId
        self.selectedCreditCardTypeCode = paymentMethod?.cardType.rawValue ?? ""
        self.paymentMethod = paymentMethod
        if let paymentMethod {
            editMode = true
            self.formInput = PaymentMethodForm(
                expirationMonth: paymentMethod.expirationMonth,
                expirationYear: paymentMethod.expirationYear - 2000,
                primaryCard: paymentMethod.primaryCard ?? false,
                holderName: "",
                postalCode: paymentMethod.postalCode ?? "",
                cardPurposeCode: paymentMethod.cardPurposeCode ?? "",
                cardNickname: paymentMethod.cardNickname ?? ""
            )
            self.cardNumber = getMaskedCreditCardNumber(
                lastFour: String(paymentMethod.cardNumber.suffix(4)),
                cardTypeCode: paymentMethod.cardType.rawValue
            )
            self.expirationDate = "\(String(format: "%02d", paymentMethod.expirationMonth))/\(String(paymentMethod.expirationYear).suffix(2))"

        } else {
            self.editMode = false
            self.formInput = PaymentMethodForm()
            self.cardNumber = ""
            self.expirationDate = ""
        }
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            if loading {
                skeletonView()
            } else {
                BaseCreditCardInput(
                    cardNumber: $cardNumber,
                    expirationMonth: $formInput.expirationMonth,
                    expirationYear: $formInput.expirationYear,
                    selectedCardTypeCode: $selectedCreditCardTypeCode,
                    creditCardTypes: creditCardTypes,
                    showErrors: showBasicCreditCardInputErrors
                ) { valid in
                    basicCreditCardInputValid = valid
                }

                if !editMode {
                    TextInput(
                        .nameOnCard,
                        placeholder: .enterTheNameOnCard,
                        text: $formInput.holderName,
                        errorMessage: holderNameError
                    )
                    .focused($holderNameFocused)
                    .submitLabel(.next)

                    TextInput(
                        .cvvNumber,
                        text: $formInput.cvv,
                        errorMessage: cvvError
                    )
                    .submitLabel(.next)
                }
                
                TextInput(
                    .postalcode,
                    placeholder: .postalcode,
                    text: $formInput.postalCode,
                    errorMessage: postalCodeError
                )
                .textContentType(.postalCode)
                .keyboardType(.asciiCapableNumberPad)
                .submitLabel(.next)
                .onChange(of: formInput.postalCode) { _, newValue in
                    validatePostalCode(newValue)
                }

                if !editMode && isLoggedIn {
                    ListSwitch(isOn: $saveCardToProfile, heading: .reviewReservationPaymentMethodSaveCardToProfile)
                }

                if saveCardToProfile || (editMode && isLoggedIn) {
                    PickerInput(.reviewReservationPaymentMethodCardPurpose,
                                value: $formInput.cardPurposeCode,
                                errorMessage: cardPurposeError,
                                options: cardPurposeTypes,
                                optionSelectionType: .table
                    )
                    .submitLabel(.next)
                    .accessibilityIdentifier("creditCardPurposePicker")

                    TextInput(.reviewReservationPaymentMethodCardNickname, text: $formInput.cardNickname)
                        .submitLabel(.next)
                        .accessibilityIdentifier("creditCardNicknameInput")
                }

                if editMode && isLoggedIn {
                    Toggle(.paymentPrimaryCard, isOn: $formInput.primaryCard)
                        .padding(.top, with: .spaceLarge)
                        .padding(.bottom, with: .demiXLarge)
                        .textStyle(.subtitleLarge)
                        .tint(colorTheme.iconColor.iconDefault.colorValue)
                        .accessibilityIdentifier("primaryToggle")
                    
                    Divider()
                    
                    SecondaryButton(.removeCard, type: .small) {
                        showDeleteCardConfirmation = true
                    }
                    .padding(.top, with: .spaceLarge)
                    .accessibilityIdentifier("removeCardButton")
                }

                Text(.paymentPleaseNote)
                    .textStyle(.subtitleLarge)
                    .padding(.top, with: .spaceXLarge)
                    .accessibilityIdentifier("editCardNoteTitle")

                Text(.editPaymentDescription)
                    .textStyle(.bodyExtraSmall)
                    .padding(.top, with: .spaceMedium)
                    .padding(.bottom, with: .spaceXLarge)
                    .accessibilityIdentifier("addEditSummaryText")

                Spacer()
            }
        }
        .appMargin()
        .scaffold(largeTitle: (editMode ? LocalizedStringResource.editCard : LocalizedStringResource.addACard).toString())
        .foregroundStyle(.theme.text.default)
        .safeAreaInset(edge: .bottom) {
            VStack(space: .spaceSmall) {
                Divider()
                PrimaryButton(.done, type: .large, isLoading: ctaLoading) {
                    doneCtaClicked()
                }
                .disabled(doneButtonClicked && !allFieldsValid)
                .padding(.top, 10)
                .safeAreaPadding([.horizontal, .bottom ])

            }
            .background(colorTheme.backgroundColor.contentBackground.colorValue)
            .transition(.move(edge: .bottom))
        }
        .overlay {
            if removeCardLoading {
                colorTheme.solidOverlayColor.overlaySolid.colorValue
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .overlay {
                        ProgressView()
                            .tint(colorTheme.iconColor.iconDefaultInverse.colorValue)
                    }
            }
        }
        .alert(isPresented: $showDeleteCardConfirmation) {
            Alert(
                title: Text(LocalizedStringResource.removeCard),
                message: Text(LocalizedStringResource.areYouSureYouWantToDeleteThisPaymentMethod),
                primaryButton: .cancel(Text(.cancel)),
                secondaryButton: .destructive(Text(.delete)) {
                    Task {
                        await deletePaymentMethod()
                    }
                }
            )
        }
        .task {
            await loadCreditCardTypes()
        }
        .task {
            await loadCreditCardPurposes()
        }
    }
    
    func validatePostalCode(_ code: String) {
        if !code.isBlank() && code.trimmingCharacters(in: .whitespacesAndNewlines).count >= 10 {
            postalCodeError = LocalizedStringResource.editPaymentInputValidPostalcode.toString()
        } else {
            postalCodeError = nil
        }
    }
    
    func loadCreditCardTypes() async {
        let results = dataStore.loadCreditCardTypes()
        do {
            for try await result in results {
                creditCardTypes = result
                creditCardTypes.insert(PickerData(key: "", label: ""), at: 0)
            }
        } catch {
            print("Error loading Credit Card Types: \(error)")
        }
    }
    
    func loadCreditCardPurposes() async {
        let results = dataStore.loadCreditCardPurposes()
        do {
            for try await result in results {
                cardPurposeTypes = result
                cardPurposeTypes.insert(PickerData(key: "", label: ""), at: 0)
            }
        } catch {
            print("Error loading Credit Card Types: \(error)")
        }
    }

    var cardPurposeError: String? {
        if cardPurposeChanged && formInput.cardPurposeCode.isEmpty {
            return LocalizedStringResource.reviewReservationPaymentMethodCardPurposeError.toString()
        }
        return nil
    }

    var showPrimaryCardToggle: Bool {
        dataStore.paymentMethods.count >= 1
    }

    var cardNumberChanged: Bool {
        paymentMethod?.cardNumber != String(cardNumber.suffix(4)) && editMode
    }

    func editPaymentMethod() async {
        ctaLoading = true

        guard let paymentMethodId = paymentMethod?.id,
              let expirationMonth = formInput.expirationMonth,
              let expirationYearShort = formInput.expirationYear,
              let cardNumber = paymentMethod?.cardNumber
        else {
            ctaLoading = false
            setErrorMessage()
            return
        }

        let expirationYear = 2000 + expirationYearShort

        if dataStore.guestCustomerId == nil {
            if !cardNumberChanged {
                self.cardNumber = cardNumber
            }
            await addPaymentMethod()
        } else {
            if cardNumberChanged {
                await addPaymentMethod()
                if isSavingNewCardInEdit {
                    await deletePaymentMethod(dismissWhenDone: true, showLoading: false)
                }
            } else {
                await handleError {
                    let input = PaymentMethodInput(
                        creditCardNumber: sanitizeCreditCardNumber(cardNumber),
                        expirationYear: expirationYear,
                        expirationMonth: expirationMonth,
                        creditCardTypeCode: selectedCreditCardTypeCode,
                        purposeCode: formInput.cardPurposeCode,
                        preferred: formInput.primaryCard,
                        cardNickname: formInput.cardNickname,
                        revisionToken: paymentMethod?.revisionToken,
                        postalCode: formInput.postalCode.nilIfBlank()
                    )
                    let _ = try await dataStore.editPaymentMethod(for: paymentMethodId, with: input)
                    try await dataStore.fetchDefaultPaymentMethod(state: state)
                    state.payment = dataStore.paymentMethods.first(where: { $0.id == paymentMethodId })

                    dismiss()
                }
            }
        }
    }

    func addPaymentMethod() async {
        ctaLoading = true

        guard let expirationMonth = formInput.expirationMonth, let expirationYearShort = formInput.expirationYear else {
            ctaLoading = false
            setErrorMessage()
            return
        }

        let expirationYear = 2000 + expirationYearShort

        await handleError() {
            let isCardNumberChanged: Bool = cardNumberChanged
            if isLoggedIn && (saveCardToProfile || editMode) {
                try await addPaymentMethodForSignedInUser(expirationMonth: expirationMonth, expirationYear: expirationYear)
            } else {
                try await addPaymentMethodForSignedOutUser(expirationMonth: expirationMonth, expirationYear: expirationYear)
            }
            
            if isCardNumberChanged {
                isSavingNewCardInEdit = true
            } else {
                dismiss()
            }
        }
    }

    func addPaymentMethodForSignedInUser(
        expirationMonth: Int,
        expirationYear: Int
    ) async throws {
        let input = PaymentMethodInput(
            creditCardNumber: sanitizeCreditCardNumber(cardNumber),
            expirationYear: expirationYear,
            expirationMonth: expirationMonth,
            creditCardTypeCode: selectedCreditCardTypeCode,
            purposeCode: formInput.cardPurposeCode,
            preferred: formInput.primaryCard,
            cardNickname: formInput.cardNickname,
            postalCode: formInput.postalCode.nilIfBlank()
        )
        let result = try await dataStore.addPaymentMethod(for: input)
        try await dataStore.fetchDefaultPaymentMethod(state: state)
        state.payment = dataStore.paymentMethods.first(where: { $0.id == result })
    }

    func addPaymentMethodForSignedOutUser(
        expirationMonth: Int,
        expirationYear: Int
    ) async throws {
        let sanitizedCardNumber = sanitizeCreditCardNumber(cardNumber)
        let cardType = selectedCreditCardTypeCode
        let holderName = formInput.holderName
        let cvv = formInput.cvv
        let postalCode = formInput.postalCode.nilIfBlank()
        let propertyId: String = propertyId.nilIfEmpty() ?? state.currentProperty?.id ?? ""
        
        let payment = try await dataStore.addPaymentMethodForSignedOutUser(
            cardNumber: sanitizedCardNumber,
            cardType: cardType,
            holderName: holderName,
            cvv: cvv,
            postalCode: postalCode,
            propertyId: propertyId,
            expirationMonth: expirationMonth,
            expirationYear: expirationYear)
        state.payment = payment
    }

    func setErrorMessage(_ message: String? = nil) {
        print("Error updating payment data: \(String(describing: message))")
        snackbar.show(message: message ?? LocalizedStringResource.ReviewReservation.bookingPaymentEditErrorMessage.toString(),
                      icon: Icon.system(type: .alert),
                      style: .error,
                      duration: .interactive,
                      actions: [.dismiss])
    }

    func handleError(completion: () async throws -> Void) async {
        do {
            try await completion()
        } catch let error as UXL.EAPIError {
            print("API Error: \(error)")
            if case .httpError(_, let data) = error, let data = data {
                do {
                    let errorResponse = try JSONDecoder().decode(PaymentMethodErrorResponse.self, from: data)
                    let errorMessage = errorResponse.messages.first(where: {
                        $0.type?.lowercased() == "user" || $0.type?.lowercased() == "api_error"
                    })
                    setErrorMessage(errorMessage?.message)
                } catch {
                    setErrorMessage()
                }
            } else {
                setErrorMessage()
            }
            ctaLoading = false
        } catch {
            setErrorMessage()
            ctaLoading = false
        }
    }

    func deletePaymentMethod(dismissWhenDone: Bool = true, showLoading: Bool = true) async {
        if showLoading {
            removeCardLoading = true
        }
        guard let paymentMethodId = paymentMethod?.id else { return }
        await handleError {
            try await dataStore.delete(paymentMethodId: paymentMethodId)
            if !dataStore.paymentMethods.compactMap { $0.id }.contains(paymentMethodId) {
                state.payment = nil
            }
            if dismissWhenDone {
                dismiss()
            }
        }
        if showLoading {
            removeCardLoading = false
        }
    }

    func isInFuture(month: Int, year: Int) -> Bool {
        var components = DateComponents()
        components.year = 2000 + year
        components.month = month
        components.day = 1

        let calendar = Calendar.current
        guard let targetDate = calendar.date(from: components) else {
            return false
        }

        let now = Date()
        let currentComponents = calendar.dateComponents([.year, .month], from: now)
        guard let currentDate = calendar.date(from: currentComponents) else {
            return false
        }

        return targetDate > currentDate
    }

    var loading: Bool {
        creditCardTypes.count <= 1 || cardPurposeTypes.count <= 1
    }

    var holderNameError: String? {
        if holderNameChanged && formInput.holderName.isEmpty {
            return LocalizedStringResource.enterTheNameOnCard.toString()
        } else {
            return nil
        }
    }

    var cvvError: String? {
        if cvvChanged && formInput.cvv.count < 3 {
            return LocalizedStringResource.enterAValidCvvNumber.toString()
        } else {
            return nil
        }
    }

    var allFieldsValid: Bool {
        basicCreditCardInputValid && holderNameError == nil && postalCodeError == nil && cvvError == nil
    }

    func doneCtaClicked() {
        showBasicCreditCardInputErrors = true
        validatePostalCode(formInput.postalCode)
        doneButtonClicked = true
        cardPurposeChanged = true
        if !editMode {
            holderNameChanged = true
            cvvChanged = true
        }

        if allFieldsValid {
            Task {
                if editMode {
                    await editPaymentMethod()
                } else {
                    await addPaymentMethod()
                }
            }
        }
    }

    @ViewBuilder
    func skeletonView() -> some View {
        VStack(alignment: .leading, space: .spaceLarge) {
            SkeletonText(size: .small, length: .customWidth(76))
            SkeletonText(size: .small, length: .customWidth(211))
                .padding(.bottom, with: .spaceLarge)

            ForEach(1..<8) { i in
                SkeletonText(size: .small, length: .customWidth(76))
                    .padding(.top, with: .spaceMedium)
                SkeletonText(size: .small, length: .customWidth(211))
                HorizontalDivider()
                    .padding(.top, with: .spaceSmall)
            }
        }
        .padding(.top, with: .demiXLarge)
    }

    func formatTextField(_ string: String, chunkSize: Int, separator: String = " ") -> String {
        let cleaned = string.replacingOccurrences(of: " ", with: "")
        var result = ""

        for (index, character) in cleaned.enumerated() {
            if index > 0 && index % chunkSize == 0 {
                result += separator
            }

            result += String(character)
        }

        return result

    }

    struct PaymentMethodForm: Sendable, Codable, @preconcurrency HasDefaultValue {
        @MainActor static var defaultValue = PaymentMethodForm()

        var expirationMonth: Int?
        var expirationYear: Int?
        var primaryCard: Bool = false
        var holderName: String = ""
        var postalCode: String = ""
        var cardPurposeCode: String = ""
        var cardNickname: String = ""
        var cvv: String = ""
    }
}

extension LocalizedStringResource {
    init(key: StaticString) {
        self.init(key, defaultValue: String.LocalizationValue.init(key.description))
    }
}

public struct FormView<Content: View>: View {
    @Environment(\.colorTheme) var colorTheme

    @State private var scrollOffset: CGFloat = 0

    var title: LocalizedStringResource

    var content: () -> Content

    public init(_ title: LocalizedStringResource, content: @escaping () -> Content) {
        self.title = title
        self.content = content
    }

    public var body: some View {
        TrackableScrollView(title: title) {
            content()
        }
        .background(colorTheme.backgroundColor.contentBackground.colorValue)
        .contentMargins(.horizontal, SpaceToken.appMargin.size)
    }
}

struct PaymentMethodErrorResponse: Codable {
    let messages: [PaymentMethodErrorMessage]
}

struct PaymentMethodErrorMessage: Codable {
    let type: String?
    let message: String?
}
