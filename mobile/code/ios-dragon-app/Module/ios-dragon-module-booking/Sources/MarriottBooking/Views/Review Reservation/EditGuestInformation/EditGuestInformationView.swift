//
//  EditGuestInformationView.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/8/15.
//

import SwiftUI
import CommonUI
import UXL
import Observation
import Common

struct EditGuestInformationView: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var bookingState
    @Environment(\.dismiss) var dismiss
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.snackbar) var snackbar
    @Environment(\.mobileConfig) var mobileConfig
    @Environment(BookingState.self) var state

    var guestProfile: GuestProfile
    @State var draftState: GuestProfile = .default
    @State var isSubmitLoading: Bool = false
    @State var showStateProvincePicker: Bool = false
    @State var selectedState: CommonLookupItem = .init()
    @State private var fieldValidation: GuestInfoFieldValidation = .init()
    
    var isLoggedIn: Bool {
        guard let loggedId = dataStore.guestCustomerId else { return false }
        return true
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: .space.demiLarge) {
            if isLoggedIn {
                memberBasicInfo
            } else {
                guestBasicInformation
            }
            
            addressInformation
            
            if let _ = dataStore.guestCustomerId {
                tipsView
            }
        }
        .appMargin()
        .scaffold(largeTitle: LocalizedStringResource.guestInformation.toString())
        .safeAreaInset(edge: .bottom) {
            PrimaryButton(.done, isLoading: isSubmitLoading) {
                Task {
                    await submit()
                }
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.vertical, .spaceRole.cardMarginDefault)
            .background(.theme.background.content)
        }
        .sheet(isPresented: $showStateProvincePicker) {
            LookupPickerTable<CommonLookupItem>(lookupType: .countryRegion, selectedCode: $selectedState)
        }
        .task {
            self.draftState = self.guestProfile.copy()
            if !(guestProfile.state?.isBlank() ?? true) {
                selectedState = mobileConfig.countryRegions.first(where: { element in
                    element.code == guestProfile.state
                }) ?? .init()
            }
        }
        .onChange(of: selectedState.code) { _, newValue in
            draftState.state = newValue
        }
    }

    init(guestProfile: GuestProfile) {
        self.guestProfile = guestProfile
    }

    private var memberBasicInfo: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            Text(.editGuestInfoSubDescription)
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(.theme.text.default)
                .padding(.top, -.space.medium)
                .padding(.bottom, .space.medium)
            if let memberNo = guestProfile.memberNo {
                GuestInfoDisplayField(title: .editGuestMarriottBonvoyNumber, content: memberNo)
            }
            GuestInfoDisplayField(title: .email, content: guestProfile.email)
            GuestInfoDisplayField(title: .familyName, content: guestProfile.familyName)
            GuestInfoDisplayField(title: .givenName, content: guestProfile.givenName)
            TextInput(.editGuestAlternateEmail, text: $draftState.alternateEmail.bound(), errorMessage: fieldValidation.alternateEmailAddressError)
                .textContentType(.emailAddress)
                .onChange(of: draftState.alternateEmail ?? "") { _, newValue in
                    validateAlternateEmailAddress(value: newValue)
                }
                .accessibilityIdentifier("emailField")
            phoneNumber
        }
    }

    private var guestBasicInformation: some View {
        VStack(alignment: .leading) {
            HStack {
                TextInput(.familyName, text: $draftState.familyName, errorMessage: fieldValidation.surnameError)
                    .textContentType(.familyName)
                    .onChange(of: draftState.familyName) { _, newValue in
                        validateSurname(value: newValue)
                    }
                    .accessibilityIdentifier("surnameField")
                TextInput(.givenName, text: $draftState.givenName, errorMessage: fieldValidation.givenNameError)
                    .textContentType(.givenName)
                    .onChange(of: draftState.givenName) { _, newValue in
                        validateGivenName(value: newValue)
                    }
                    .accessibilityIdentifier("givenNameField")
            }
            phoneNumber
            TextInput(.email, text: $draftState.email, errorMessage: fieldValidation.emailAddressError)
                .textContentType(.emailAddress)
                .onChange(of: draftState.email) { _, newValue in
                    validateEmailAddress(value: newValue)
                }
                .accessibilityIdentifier("emailField")
        }
    }

    private var phoneNumber: some View {
        PhoneInput(.phoneNumber,
                   phoneNumber: $draftState.phoneNumber,
                   errorMessage: fieldValidation.phoneNumberError
        )
        .onChange(of: draftState.phoneNumber) { _, newValue in
            validatePhoneNumber(value: newValue)
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("phoneNumberField")
    }

    private var addressInformation: some View {
        VStack(alignment: .leading, spacing: .space.demiLarge) {
            
            VStack(alignment: .leading, spacing: .space.medium) {
                Text(.country)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                Text(.china)
                    .textStyle(.formInputLarge)
                    .foregroundStyle(.theme.text.alternate)
                colorTheme.borderColor.borderAlternate.colorValue.frame(height: 2)
            }
            TextInput(.stateProvince, text: $selectedState.label)
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier("stateInput")
                .overlay {
                    Button(action: {
                        showStateProvincePicker.toggle()
                    }) {
                        selectorView
                    }
                }
            TextInput(.city, text: $draftState.city.bound())
            TextInput(.address1, text: $draftState.address1.bound())
            TextInput(.address2, text: $draftState.address2.bound())
            TextInput(.postalcode, text: $draftState.postalCode.bound())
        }
    }
    
    private var selectorView: some View {
        HStack(alignment: .center) {
            Rectangle()
                .opacity(0)
            Image.icon(.system(type: .arrow_down))
                .resizable()
                .foregroundStyle(.theme.icon.default)
                .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault, alignment: .center)
        }
    }

    private var tipsView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            Text(.pleaseNotice)
                .textStyle(.bodyLarge)
                .foregroundStyle(.theme.text.default)
            Text(.editGuestInfoComment)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
        }

    }

    private var containsChinese: Bool {
        if isLoggedIn {
            containsChineseCharacters(name: draftState.city ?? "") ||
            containsChineseCharacters(name: draftState.address1 ?? "") ||
            containsChineseCharacters(name: draftState.address2 ?? "")
        } else {
            containsChineseCharacters(name: draftState.familyName) ||
            containsChineseCharacters(name: draftState.givenName)  ||
            containsChineseCharacters(name: draftState.city ?? "") ||
            containsChineseCharacters(name: draftState.address1 ?? "") ||
            containsChineseCharacters(name: draftState.address2 ?? "")
        }
    }
    
    func validateFields() -> Bool {
        validateGivenName(value: draftState.givenName)
        validateSurname(value: draftState.familyName)
        validatePhoneNumber(value: draftState.phoneNumber)
        validateEmailAddress(value: draftState.email)
        validateAlternateEmailAddress(value: draftState.alternateEmail ?? "")
        return allRequiredFieldsFullfilled()
    }
    
    func allRequiredFieldsFullfilled() -> Bool {
        isValid()
    }
    
    func isValid() -> Bool {
        fieldValidation.givenNameError == nil &&
        fieldValidation.surnameError == nil &&
        fieldValidation.phoneNumberError == nil &&
        fieldValidation.emailAddressError == nil
    }
    
    func validateEmailAddress(value: String) {
        if !value.isEmpty && !value.isValidEmail {
            fieldValidation.emailAddressError = LocalizedStringResource.editGuestValidationErrorEmailAddress.toString()
        } else {
            fieldValidation.emailAddressError = nil
        }
    }
    
    func validateAlternateEmailAddress(value: String) {
        if !value.isEmpty && !value.isValidEmail {
            fieldValidation.alternateEmailAddressError = LocalizedStringResource.editGuestValidationErrorEmailAddress.toString()
        } else {
            fieldValidation.alternateEmailAddressError = nil
        }
    }
    
    private func validatePhoneNumber(value: String) {
        if value.filter({ $0.isNumber }).count != 11 {
            fieldValidation.phoneNumberError = LocalizedStringResource.editGuestValidationErrorPhone.toString()
        } else {
            fieldValidation.phoneNumberError = nil
        }
    }

    private func transliterateInputs() async throws {
        struct FieldMapping {
            let sourceValue: String
            let destinationKeyPath: WritableKeyPath<GuestProfile, String?>
        }
        var mappings: [FieldMapping] = []

        mappings.append(FieldMapping(
            sourceValue: draftState.givenName,
            destinationKeyPath: \.transliteratedGivenName
        ))
        mappings.append(FieldMapping(
            sourceValue: draftState.familyName,
            destinationKeyPath: \.transliteratedfamilyName
        ))
        if let city = draftState.city {
            mappings.append(FieldMapping(
                sourceValue: city,
                destinationKeyPath: \.transliteratedCity
            ))
        }
        if let address1 = draftState.address1 {
            mappings.append(FieldMapping(
                sourceValue: address1,
                destinationKeyPath: \.transliteratedAddress1
            ))
        }
        if let address2 = draftState.address2 {
            mappings.append(FieldMapping(
                sourceValue: address2,
                destinationKeyPath: \.transliteratedAddress2
            ))
        }

        let input = mappings.compactMap { $0.sourceValue.isEmpty ? nil : $0.sourceValue}
        let result = try await authEnvironment.transliterate(input)

        for (index, mapping) in mappings.enumerated() {
            draftState[keyPath: mapping.destinationKeyPath] = result[safe: index]
        }
    }

    private func containsChineseCharacters(name: String) -> Bool {
        name.containsChineseCharacters
    }

    private func submit() async {
        guard validateFields() else { return }
        
        isSubmitLoading = true
        
        do {
            if containsChinese {
                try await transliterateInputs()
            }

            let propertyId = dataStore.propertyId
            guard !propertyId.isEmpty else { return }
            if let guestId = try await dataStore.createGuest(guestProfile: draftState) {
                draftState.id = guestId
                // Update tempGuestProfile if it exists, otherwise update guestProfile
                if bookingState.tempGuestProfile != nil {
                    bookingState.tempGuestProfile?.copyValues(from: draftState)
                } else {
                    guestProfile.copyValues(from: draftState)
                }
                isSubmitLoading = false
                dismiss()
            }
        } catch TransliterateError.unknown {
            showError(LocalizedStringResource.updateGuestInfomationFailed.toString())
        } catch UXLError.httpStatus(_, let message) {
            showError(message)
        } catch UXLError.badServer(let message) {
            showError(message.nilIfBlank())
        } catch {
            showError(nil)
        }
    }
    
    func showError(_ message: String?) {
        isSubmitLoading = false
        snackbar.show(message: message ?? LocalizedStringResource.ReviewReservation.generalErrorServerMessage.toString(),
                      icon: Icon.system(type: .alert),
                      style: .error,
                      duration: .interactive,
                      actions: [.dismiss])
    }
    
    func validateGivenName(value: String) {
        fieldValidation.validateGivenName = true
        if value.isBlank() {
            fieldValidation.givenNameError = LocalizedStringResource.editGuestValidationErrorFirstName.toString()
        } else if !value.isValidEnrolledName {
            fieldValidation.givenNameError = LocalizedStringResource.editGuestInvalidNameMessage.toString()
        } else if isInValidLength(for: value) {
            fieldValidation.givenNameError = LocalizedStringResource.editGuestInvalidNameLengthMessage.toString()
        } else {
            fieldValidation.givenNameError = nil
        }
    }
    
    func validateSurname(value: String) {
        fieldValidation.validateSurname = true
        if value.isBlank() {
            fieldValidation.surnameError = LocalizedStringResource.editGuestValidationErrorLastName.toString()
        } else if !value.isValidEnrolledName {
            fieldValidation.surnameError = LocalizedStringResource.editGuestInvalidNameMessage.toString()
        } else if isInValidLength(for: value) {
            fieldValidation.surnameError = LocalizedStringResource.editGuestInvalidNameLengthMessage.toString()
        } else {
            fieldValidation.surnameError = nil
        }
    }
    
    func isInValidLength(for name: String) -> Bool {
        !containsChineseCharacters(name: name) && name.count <= 1
    }
}

struct GuestInfoDisplayField: View {
    private let title: LocalizedStringResource
    private let content: String

    init(title: LocalizedStringResource, content: String) {
        self.title = title
        self.content = content
    }

    var body: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text(title)
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(.theme.text.alternate)
            Text(content)
                .textStyle(.bodyLarge)
                .foregroundStyle(.theme.text.default)
        }
    }
}

extension Binding where Value == String? {
    func bound(defaultValue: String = "") -> Binding<String> {
        return Binding<String>(
            get: { self.wrappedValue ?? defaultValue },
            set: { newValue in
                if newValue.isEmpty {
                    self.wrappedValue = nil
                } else {
                    self.wrappedValue = newValue
                }
            }
        )
    }
}

#Preview(traits: .chinese) {
    @Previewable @State var dataStore = DataStore.mockStore()
    
    EditGuestInformationView(guestProfile: .init(memberNo: "1234567",
                                                 familyName: "王",
                                                 givenName: "帅",
                                                 phoneNumber: "13204042020",
                                                 email: "1233@123.com",
                                                 city: "大连",
                                                 address1: "111",
                                                 address2: "222",
                                                 postalCode: "121212"))
        .previewLocale()
        .previewFontLoading()
        .environment(dataStore)
}
