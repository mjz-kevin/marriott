//
//  PaymentMethodEditScreen.swift
//  MarriottTrips
//
//  Created by jjin477 on 2026/1/13.
//

import SwiftUI
import CommonUI
import Common
import UXL

struct PaymentMethodEditScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    @Environment(\.snackbar) var snackbar
    @Environment(\.analytics) var analytics
    @Environment(DataStore.self) var dataStore
    
    let paymentMethodInfo: PaymentMethodInfo?
    let editMode: Bool
    let showPrimaryCardToggle: Bool
    
    @State var formInput: PaymentMethodForm
    @State var creditCardTypes: [PickerData] = [PickerData(key: "", label: "")]
    @State var cardPurposeTypes: [PickerData] = [PickerData(key: "", label: "")]
    @State var selectedCreditCardTypeCode: String
    @State var cardNumber: String
    @State var postalCodeError: String?
    @State var cardPurposeChanged: Bool = false
    @State var doneButtonClicked: Bool = false
    @State var ctaLoading: Bool = false
    @State var removeCardLoading: Bool = false
    @State var showDeleteCardConfirmation: Bool = false
    @State var showBasicCreditCardInputErrors: Bool = false
    @State var basicCreditCardInputValid: Bool = false
    @State var isSavingNewCardInEdit: Bool = false
    
    init(paymentMethodInfo: PaymentMethodInfo?, totalCardCount: Int) {
        if let paymentMethodInfo {
            editMode = true
            self.formInput = PaymentMethodForm(
                expirationMonth: paymentMethodInfo.expirationMonth,
                expirationYear: paymentMethodInfo.expirationYear - 2000,
                cardNickname: paymentMethodInfo.cardNickname ?? "",
                primaryCard: paymentMethodInfo.primaryCard,
                cardPurposeCode: paymentMethodInfo.cardPurposeCode ?? ""
            )
            self.cardNumber = getMaskedCreditCardNumber(lastFour: paymentMethodInfo.cardNumber, cardTypeCode: paymentMethodInfo.cardType.rawValue)
            self.showPrimaryCardToggle = !paymentMethodInfo.primaryCard
        } else {
            self.editMode = false
            self.formInput = PaymentMethodForm()
            self.cardNumber = ""
            self.showPrimaryCardToggle = totalCardCount >= 1
        }
        self.paymentMethodInfo = paymentMethodInfo
        self.selectedCreditCardTypeCode = paymentMethodInfo?.cardType.rawValue ?? ""
    }
    
    var body: some View {
        TrackableScrollView(title: editMode ? LocalizedStringResource.PaymentMethodSelection.editCardTitle : LocalizedStringResource.PaymentMethodSelection.addCard) {
            VStack(alignment: .leading, spacing: 0) {
                if loading {
                    skeletonView()
                } else {
                    if editMode {
                        Text(LocalizedStringResource.PaymentMethodSelection.editCardText)
                            .textStyle(.bodyExtraSmall)
                            .accessibilityIdentifier("addEditCardSubtitle")
                        
                        Divider()
                            .padding(.top, with: .spaceLarge)
                    }
                    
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
                    
                    TextInput(
                        LocalizedStringResource.PaymentMethodSelection.zipCodeInput,
                        placeholder: LocalizedStringResource.PaymentMethodSelection.zipCodeInput,
                        text: $formInput.postalCode,
                        errorMessage: postalCodeError
                    )
                    .textContentType(.postalCode)
                    .keyboardType(.asciiCapableNumberPad)
                    .submitLabel(.next)
                    .onChange(of: formInput.postalCode) { _, newValue in
                        validatePostalCode(newValue)
                    }
                    
                    PickerInput(LocalizedStringResource.PaymentMethodSelection.paymentPurpose,
                                value: $formInput.cardPurposeCode,
                                errorMessage: cardPurposeError,
                                options: cardPurposeTypes,
                                optionSelectionType: .table
                    )
                    .submitLabel(.next)
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("creditCardPurposePicker")
                    
                    TextInput(LocalizedStringResource.PaymentMethodSelection.cardNicknameInput, text: $formInput.cardNickname)
                        .submitLabel(.next)
                        .accessibilityIdentifier("creditCardNicknameInput")
                    
                    if showPrimaryCardToggle {
                        Toggle(String(localized: LocalizedStringResource.PaymentMethodSelection.primaryCardToggleLabel), isOn: $formInput.primaryCard)
                            .padding(.bottom, with: .demiXLarge)
                            .textStyle(.subtitleLarge)
                            .tint(colorTheme.iconColor.iconDefault.colorValue)
                            .accessibilityIdentifier("primaryToggle")
                    }
                    
                    if editMode {
                        SecondaryButton(LocalizedStringResource.PaymentMethodSelection.ctaRemoveCard, type: .small) {
                            showDeleteCardConfirmation = true
                        }
                        .accessibilityIdentifier("removeCardButton")
                    }
                    
                    Text(LocalizedStringResource.PaymentMethodSelection.noteTitle)
                        .textStyle(.subtitleLarge)
                        .padding(.top, with: .spaceXLarge)
                        .accessibilityIdentifier("editCardNoteTitle")
                    
                    Text(LocalizedStringResource.PaymentMethodSelection.editSummaryText)
                        .textStyle(.bodyExtraSmall)
                        .padding(.top, with: .spaceMedium)
                        .padding(.bottom, with: .spaceXLarge)
                        .accessibilityIdentifier("addEditSummaryText")
                    Spacer()
                }
            }
        }
        .contentMargins(.horizontal, SpaceToken.appMargin.size)
        .foregroundStyle(.theme.text.default)
        .safeAreaInset(edge: .bottom) {
            VStack(space: .spaceSmall) {
                Divider()
                saveButton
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
                title: Text(LocalizedStringResource.PaymentMethodSelection.removeCardDialogTitle),
                message: Text(LocalizedStringResource.PaymentMethodSelection.removeCardDialogMessage),
                primaryButton: .cancel(Text(LocalizedStringResource.PaymentMethodSelection.removeCardDialogCancel)),
                secondaryButton: .destructive(Text(LocalizedStringResource.PaymentMethodSelection.removeCardDialogDelete)) {
                    Task {
                        await deletePaymentMethod()
                    }
                }
            )
        }
        .hideBonvoyTabBar()
        .task {
            await loadCreditCardTypes()
            
        }
        .task {
            await loadCreditCardPurposes()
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
    
    var saveButtonView: some View {
        PrimaryButton(LocalizedStringResource.PaymentMethodSelection.doneButtonLabel, type: .large, isLoading: ctaLoading) {
            doneCtaClicked()
            if !editMode {
//                analytics.track(event: LoyaltyAnalytics.AccountProfile.saveBankCardCTA)
            }
        }
        .accessibilityIdentifier("doneButton")
        .disabled(doneButtonClicked && !allFieldsValid)
        .padding(.top, 10)
        .safeAreaPadding([.horizontal, .bottom ])
    }
    
    @ViewBuilder
    var saveButton: some View {
        saveButtonView
    }
    
    var cardNumberChanged: Bool {
        paymentMethodInfo?.cardNumber != String(cardNumber.suffix(4)) && editMode
    }
    
    func validatePostalCode(_ code: String) {
        if code.isBlank() || code.nilIfBlank()?.count ?? 0 >= 10 {
            postalCodeError = LocalizedStringResource.PaymentMethodSelection.editPaymentInputValidPostalcode.toString()
        } else {
            postalCodeError = nil
        }
    }
    
    func editPaymentMethod() async {
        ctaLoading = true
        guard let paymentMethodId = paymentMethodInfo?.id,
              let revisionToken = paymentMethodInfo?.revisionToken,
              let expirationMonth = formInput.expirationMonth,
              let expirationYear = formInput.expirationYear else {
            ctaLoading = false
            setErrorMessage()
            return
        }
        
        if cardNumberChanged {
            await addPaymentMethod()
            if isSavingNewCardInEdit {
                await deletePaymentMethod(showLoading: false)
            }
        } else {
            await handleError {
                let input = PaymentMethodInput(
                    creditCardNumber: sanitizeCreditCardNumber(cardNumber),
                    expirationYear: 2000 + expirationYear,
                    expirationMonth: expirationMonth,
                    creditCardTypeCode: selectedCreditCardTypeCode,
                    purposeCode: formInput.cardPurposeCode,
                    preferred: formInput.primaryCard,
                    cardNickname: formInput.cardNickname,
                    revisionToken: revisionToken,
                    postalCode: formInput.postalCode
                )
                
                _ = try await dataStore.editPaymentMethod(for: paymentMethodId, with: input)                
                dismiss()
            }
        }
    }
    
    
    func addPaymentMethod() async {
        ctaLoading = true
        guard let expirationMonth = formInput.expirationMonth, let expirationYear = formInput.expirationYear else {
            ctaLoading = false
            setErrorMessage()
            return
        }
        let cardType = selectedCreditCardTypeCode
        let sanitizedCardNumber = sanitizeCreditCardNumber(cardNumber)
        
        await handleError() {
            let isCardNumberChanged: Bool = cardNumberChanged
            let input = PaymentMethodInput(
                creditCardNumber: sanitizedCardNumber,
                expirationYear: 2000 + expirationYear,
                expirationMonth: expirationMonth,
                creditCardTypeCode: cardType,
                purposeCode: formInput.cardPurposeCode,
                preferred: formInput.primaryCard,
                cardNickname: formInput.cardNickname,
                postalCode: formInput.postalCode
            )
            _ = try await dataStore.addPaymentMethod(for: input)
            if isCardNumberChanged {
                isSavingNewCardInEdit = true
            } else {
                dismiss()
            }
        }
    }
    
    func setErrorMessage(_ message: String? = nil) {
        print("Error updating payment data: \(String(describing: message))")
        snackbar.show(message: message ?? String(localized: LocalizedStringResource.PaymentMethodSelection.editErrorMessage), icon: Icon.system(type: .alert), style: .error, duration: .interactive, actions: [.dismiss])
    }
    
    func handleError(completion: () async throws -> Void) async {
        do {
            try await completion()
            ctaLoading = false
        } catch let error as UXL.EAPIError {
            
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
    
    func deletePaymentMethod(showLoading: Bool = true) async {
        if showLoading {
            removeCardLoading = true
        }
        guard let paymentMethodId = paymentMethodInfo?.id else { return }
        await handleError {
            try await dataStore.delete(paymentMethodId: paymentMethodId)
            dismiss()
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
    
    var cardPurposeError: String? {
        if cardPurposeChanged && formInput.cardPurposeCode.isEmpty {
            return String(localized: LocalizedStringResource.PaymentMethodSelection.purposeError)
        } else {
            return nil
        }
    }
    
    var allFieldsValid: Bool {
        basicCreditCardInputValid && !formInput.cardPurposeCode.isEmpty && postalCodeError == nil
    }
    
    func doneCtaClicked() {
        showBasicCreditCardInputErrors = true
        validatePostalCode(formInput.postalCode)
        doneButtonClicked = true
        cardPurposeChanged = true
        
        if allFieldsValid {
            if editMode {
                Task {
                    await editPaymentMethod()
                }
            } else {
                Task {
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
        var cardNickname: String = ""
        var primaryCard: Bool = false
        var cardPurposeCode: String = ""
        var postalCode: String = ""
    }
}

struct PaymentMethodErrorResponse: Codable {
    let messages: [PaymentMethodErrorMessage]
}

struct PaymentMethodErrorMessage: Codable {
    let type: String?
    let message: String?
}

extension LocalizedStringResource {
    init(key: StaticString) {
        self.init(key, defaultValue: String.LocalizationValue.init(key.description))
    }
}

