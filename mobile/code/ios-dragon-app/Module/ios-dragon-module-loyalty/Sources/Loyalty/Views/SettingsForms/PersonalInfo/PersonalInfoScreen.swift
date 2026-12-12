//
//  PersonalInfoScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/19/25.
//

import SwiftUI
import CommonUI
import UXL
import Common

struct PersonalInformation {
    var name: String = ""
    var streetAddress1: String = ""
    var streetAddress2: String = ""
    var city: String = ""
    var country: String? = nil
    var stateProvince: String = ""
    var postalCode: String = ""
    var email: String = ""
    var phoneMobile: String = ""
    var phoneHome: String = ""
    var phoneBusiness: String = ""
    var dateOfBirth: String = ""
    var weddingAnniversary: String = ""
    var gender: Gender = Gender.NON_DISCLOSE
}


extension LoyaltyEnvironment {
    func toPersonalInformationForm() -> PersonalInformation? {
        guard let guestInformation else { return nil }
        return guestInformation.personInfo
    }
}

struct PersonalInfoScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var environment
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.appConfig) var appConfig
    @Environment(\.mobileConfig) var mobileConfig
    @Environment(\.dismiss) var dismiss
    @Environment(\.snackbar) var snackbar
    @Environment(\.analytics) var analytics
    
    @State var personalInformation: PersonalInformation = .init()
    @State var initialPersonalInformation: PersonalInformation = .init()
    @State var reenterEmail: String = ""
    
    @State var selectedBirthMonth = 0
    @State var selectedBirthDay = 0
    @State var showBirthdayPicker: Bool = false
    
    @State var selectedWeddingAnniversaryYear = 0
    @State var selectedWeddingAnniversaryMonth = 0
    @State var selectedWeddingAnniversaryDay = 0
    @State var selectedGender: Gender = .NON_DISCLOSE
    @State var showWeddingAnniversaryPicker: Bool = false
    @State var showStateProvincePicker: Bool = false
    @State var selectedState: CommonLookupItem = .init()

    @State var errorEmailAddress: String? = nil
    @State var errorReenterEmailAddress: String? = nil
    @State var errorPhoneNumber: String? = nil
    @State var errorCity: String? = nil
    
    @State var isSaveButtonLoading: Bool = false

    @State var showGenderPicker: Bool = false
    @State var showPhoneAlert: Bool = false
    
    @AppStorage("isGenderDisclosure")
    private var isGenderDisclosure: Bool = false
    
    var customerSupportPhone: String {
        appConfig.phoneNumber(for: .rewardsLoginHelp, locale: LoyaltyUXLConstants.chineseCountryCode) ?? ""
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
    
    var body: some View {
        TrackableScrollView(title: Localizable.personalInfoTitle) {
            VStack(space: .spaceLarge) {
                VStack(alignment: .leading, spacing: 0) {
                    VStack(alignment: .leading, space: .spaceMedium) {
                        Text(Localizable.personalInfoNoticeOne)
                            .accessibilityIdentifier("requiredFieldsText")
                        Text(personalInfoNoticeTwo)
                            .accessibilityIdentifier("changeNameText")
                    }
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
                    
                    if let name = environment.guestInformation?.fullName.capitalized {
                        Text(Localizable.personalInfoNameLabel)
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.alternate)
                            .padding(.top, with: .spaceXLarge)
                            .accessibilityIdentifier("personalInfoNameLabel")
                        Text(name)
                            .textStyle(.bodyLarge)
                            .padding(.top, with: .spaceSmall)
                            .padding(.bottom, with: .spaceLarge)
                            .accessibilityIdentifier("userName")
                    }
//                    // MARK: - Contact Information
                    Group {
                        TextInput(Localizable.personalInfoAddressOne, text: $personalInformation.streetAddress1)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("addressOneInput")
                        TextInput(Localizable.personalInfoAddressTwo, text: $personalInformation.streetAddress2)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("addressTwoInput")
                        TextInput(Localizable.personalInfoCityInput, text: $personalInformation.city, errorMessage: errorCity)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("cityInput")
                            .onChange(of: personalInformation.city) { _, newValue in
                                validateCity(city: newValue)
                            }
                        /// Grayed out the region section for iOS dark launch
                        VStack(alignment: .leading, spacing: .space.medium) {
                            Text(Localizable.personalInfoCountryInput)
                                .textStyle(.overline)
                                .foregroundStyle(.theme.text.alternate)
                                .accessibilityIdentifier("countryInputPlaceholder")
                            Text(Localizable.personalInfoCountryChina)
                                .textStyle(.formInputLarge)
                                .foregroundStyle(.theme.text.alternate)
                                .accessibilityIdentifier("countryChinaValue")
                            colorTheme.borderColor.borderAlternate.colorValue.frame(height: 2)
                        }
                        TextInput(Localizable.personalInfoStateInput, text: $selectedState.label)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("stateInput")
                            .overlay {
                                Button(action: {
                                    showStateProvincePicker = true
                                }) {
                                    selectorView
                                }
                            }
                        TextInput(Localizable.personalInfoZipCodeInput, text: $personalInformation.postalCode)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("zipCodeInput")
                        TextInput(Localizable.personalInfoEmailInput, text: $personalInformation.email, errorMessage: errorEmailAddress)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("emailInput")
                            .onChange(of: personalInformation.email) { _, newValue in
                                validateEmail(email: newValue)
                                validateEmailConfirmation(email: newValue, reenterEmail: reenterEmail)
                            }
                        TextInput(Localizable.personalInfoReEnterEmailInput, text: $reenterEmail, errorMessage: errorReenterEmailAddress)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("reEnterEmailInput")
                            .onChange(of: reenterEmail) { _, newValue in
                                validateEmailConfirmation(email: personalInformation.email, reenterEmail: newValue)
                            }
                        PhoneInput(Localizable.personalInfoMobilePhoneInput, phoneNumber: $personalInformation.phoneMobile, errorMessage: errorPhoneNumber)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("mobilePhoneInput")
                            .onChange(of: personalInformation.phoneMobile) { _, newValue in
                                validatePhoneMobile(phoneMobile: newValue)
                            }
                        PhoneInput(Localizable.personalInfoHomePhoneInput, phoneNumber: $personalInformation.phoneHome)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("homePhoneInput")
                        PhoneInput(Localizable.personalInfoBusinessPhoneInput, phoneNumber: $personalInformation.phoneBusiness)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("businessPhoneInput")
                    }
                    // MARK: - Personal Information
                    Group {
                        VStack(spacing: 0) {
                            TextInput(Localizable.personalInfoDateOfBirth, text: $personalInformation.dateOfBirth)
                                .accessibilityElement(children: .contain)
                                .accessibilityIdentifier("dateOfBirthInput")
                                .overlay {
                                    Button(action: {
                                        showBirthdayPicker = true
                                    }) {
                                        if !personalInformation.dateOfBirth.isEmpty {
                                            Rectangle()
                                                .opacity(0)
                                        } else {
                                            selectorView
                                        }
                                    }
                                    .disabled(!personalInformation.dateOfBirth.isEmpty)
                                    .accessibilityIdentifier("dateOfBirthButton")
                                }
                            
                            
                            Text(personalInfoDobText)
                                .textStyle(.bodyExtraSmall)
                                .foregroundStyle(.theme.text.alternate)
                                .lineLimit(nil)
                                .fixedSize(horizontal: false, vertical: true)
                                .offset(y: -12)
                                .accessibilityIdentifier("dateOfBirthText")
                        }
                        TextInput(Localizable.personalInfoWeddingAnniversary, text: $personalInformation.weddingAnniversary)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("weddingAnniversaryInput")
                            .overlay {
                                Button(action: {
                                    showWeddingAnniversaryPicker = true
                                }) {
                                    selectorView
                                }
                            }
                        TextInput(Localizable.personalInfoGender, text: Binding(get: {
                            selectedGender.label.toString()
                        }, set: { _ in
                        }))
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("genderInput")
                        .overlay {
                            Button(action: {
                                showGenderPicker = true
                            }) {
                                selectorView
                            }
                        }
                    }
                }
                .padding(.bottom, with: .spaceXLarge)
                .frame(maxWidth: .infinity, alignment: .leading)
                
                // MARK: - Additional Support
                additionalSupportView
            }
            .appMargin()
            .backgroundStyle(.theme.background.content)
        }
        .task {
            personalInformation = environment.toPersonalInformationForm() ?? .init()
            if !personalInformation.stateProvince.isBlank() {
                selectedState = mobileConfig.countryRegions.first(where: { element in
                    element.code == personalInformation.stateProvince
                }) ?? .init()
            }
            initialPersonalInformation = personalInformation
            reenterEmail = personalInformation.email
            
            selectedBirthMonth = personalInformation.dateOfBirth.isEmpty ? 0 : Int(personalInformation.dateOfBirth.split(separator: "-")[0])!
            selectedBirthDay = personalInformation.dateOfBirth.isEmpty ? 0 : Int(personalInformation.dateOfBirth.split(separator: "-")[1])!
            
            selectedWeddingAnniversaryYear = personalInformation.weddingAnniversary.isEmpty ? 0 : Int(personalInformation.weddingAnniversary.split(separator: "-")[0])!
            selectedWeddingAnniversaryMonth = personalInformation.weddingAnniversary.isEmpty ? 0 : Int(personalInformation.weddingAnniversary.split(separator: "-")[1])!
            selectedWeddingAnniversaryDay = personalInformation.weddingAnniversary.isEmpty ? 0 : Int(personalInformation.weddingAnniversary.split(separator: "-")[2])!
            selectedGender = isGenderDisclosure ? personalInformation.gender : .NON_DISCLOSE
        }
        .trackViewAnalytics(for: .onAppear, {
            LoyaltyAnalytics.AccountProfile.screenViewed
        })
        .onChange(of: selectedBirthDay) {
            setBirthday()
        }
        .onChange(of: selectedBirthMonth) {
            setBirthday()
        }
        .onChange(of: selectedWeddingAnniversaryDay) {
            setWeddingAnniversary()
        }
        .onChange(of: selectedWeddingAnniversaryMonth) {
            setWeddingAnniversary()
        }
        .onChange(of: selectedWeddingAnniversaryYear) {
            setWeddingAnniversary()
        }
        .onChange(of: selectedState) {
            personalInformation.stateProvince = $1.code
        }
        .onChange(of: selectedGender, {
            personalInformation.gender = $1
        })
        .safeAreaInset(edge: .bottom) {
            VStack {
                HorizontalDivider()
                PrimaryButton(Localizable.personalInfoSaveButtonLabel, isLoading: isSaveButtonLoading) {
                    saveUserData()
                }
                .appMargin()
                .padding(.top, .space.large)
            }
            .background { colorTheme.backgroundColor.contentBackground.colorValue.ignoresSafeArea(edges: .bottom) }
        }
        .sheet(isPresented: $showBirthdayPicker) {
            DatePickerView(selectedDay: $selectedBirthDay, selectedMonth: $selectedBirthMonth)
                .presentationDetents([.height(160)])
        }
        .sheet(isPresented: $showWeddingAnniversaryPicker) {
            DatePickerView(selectedDay: $selectedWeddingAnniversaryDay, selectedMonth: $selectedWeddingAnniversaryMonth, selectedYear: $selectedWeddingAnniversaryYear)
                .presentationDetents([.height(160)])
        }
        .sheet(isPresented: $showStateProvincePicker) {
            LookupPickerTable<CommonLookupItem>(lookupType: .countryRegion, selectedCode: $selectedState)
        }
        .sheet(isPresented: $showGenderPicker) {
            VStack(spacing: 0) {
                HStack(spacing: 0) {
                    Spacer()
                    Button(action: {
                        showGenderPicker = false
                    }, label: {
                        Text(Localizable.done)
                            .textStyle(.buttonLarge)
                            .accessibilityIdentifier("pickerDoneButton")
                    })
                    .buttonStyle(.plain)
                    .frame(alignment: .trailing)
                    .padding(.top, with: .spaceMedium)
                }
                Picker(String(localized: Localizable.personalInfoGender), selection: $selectedGender) {
                    ForEach(Gender.allCases, id: \.self) { gender in
                        Text(gender.label).tag(gender)
                            .accessibilityIdentifier("picker\(gender)Label")
                    }
                }
                .pickerStyle(WheelPickerStyle())
            }
            .appMargin()
            .presentationDetents([.height(160)])
        }
        .hideBonvoyTabBar()
    }
    
    func setBirthday() {
        if selectedBirthDay > 0 && selectedBirthMonth > 0 {
            personalInformation.dateOfBirth = String(format: "%02d-%02d", selectedBirthMonth, selectedBirthDay)
        } else {
            personalInformation.dateOfBirth = ""
        }
    }
    
    func setWeddingAnniversary() {
        if selectedWeddingAnniversaryMonth > 0 && selectedWeddingAnniversaryMonth > 0 && selectedWeddingAnniversaryYear > 0 {
            personalInformation.weddingAnniversary = String(format: "%04d-%02d-%02d", selectedWeddingAnniversaryYear, selectedWeddingAnniversaryMonth, selectedWeddingAnniversaryDay)
        } else {
            personalInformation.weddingAnniversary = ""
        }
    }
    
    func saveUserData() {
        analytics.track(event: LoyaltyAnalytics.AccountProfile.saveCTA)

        validatePhoneMobile(phoneMobile: personalInformation.phoneMobile)
        validateEmail(email: personalInformation.email)
        validateEmailConfirmation(email: personalInformation.email, reenterEmail: reenterEmail)
        validateCity(city: personalInformation.city)
        
        if errorEmailAddress != nil || errorReenterEmailAddress != nil || errorCity != nil || errorPhoneNumber != nil {
            return
        }
        
        Task {
            await updateProfile()
        }
    }
    
    func updateProfile() async {
        
        isSaveButtonLoading = true
        
        async let update2 = updateGender()
        async let update3 = updateBirthday()
        async let update4 = updateWeddingDate()
        var errors = await [update2, update3, update4].compactMap{ $0 }
        
        if errors.isEmpty {
            do {
                if let error = await updateContactInformation() {
                    errors.append(error)
                } else {
                    try await environment.refreshGuestData()
                }
            } catch {
                errors.append(error)
            }
            environment.delegate?.personalInfoUpdated()
        }
        
        isSaveButtonLoading = false
        
        if errors.isEmpty {
            dismiss()
            let message: String = "\(LocalizedStringResource.PersonalInfo.personInfoStoreSuccessMessageTitle.toString())\n\(LocalizedStringResource.PersonalInfo.personInfoStoreSuccessMessageMessage.toString())"
            snackbar.show(
                message: message,
                actions: [.dismiss])
        } else {
            let hrtUserCancelled = errors.contains { $0 is ElevatedTokenError }
            if hrtUserCancelled {
                // 请验证您的身份以保存个人信息修改
                let localizedString = LocalizedStringResource.PersonalInfo.personalInfoUpdateHrtCancelled.toString()
                snackbar.show(message: localizedString, icon: .system(type: .alert), style: .error, actions: [.dismiss])
            } else {
                var errorMessage: String = ""
                if let error: UXLError = errors.filter({ $0 is UXLError }).first as? UXLError {
                    switch error {
                    case .badServer(let message):
                        errorMessage = message ?? ""
                    case .httpError(_, let message):
                        errorMessage = message ?? ""
                    case .unknown:
                        errorMessage = ""
                    }
                } else {
                    errorMessage = errors.filter { !($0 is ElevatedTokenError) }.compactMap { $0.localizedDescription }.joined(separator: "\n")
                }
                snackbar.show(message: errorMessage, icon: .system(type: .alert), style: .error, actions: [.dismiss]) //  Instead of error message ?? String(localized: Localizable.genericApiError)
            }
        }
    }
    
    func updateContactInformation() async -> Error? {
        do {
            if hasContactInformationChanged() {
                try await authEnvironment.withHighRiskTransactionHandling {
                    try await environment.updateContactInformation(personalInformation)
                }
            }
            return nil
        } catch {
            return error
        }
    }
    
    func updateGender() async -> Error? {
        do {
            if initialPersonalInformation.gender != personalInformation.gender {
                try await environment.updateGender(personalInformation.gender.rawValue.nilIfEmpty())
                isGenderDisclosure = personalInformation.gender != .NON_DISCLOSE
            } else if selectedGender != .NON_DISCLOSE {
                isGenderDisclosure = true
            }
            return nil
        } catch {
            return error
        }
    }
    
    func updateBirthday() async -> Error? {
        do {
            if initialPersonalInformation.dateOfBirth != personalInformation.dateOfBirth {
                try await environment.updateBirthday(personalInformation.dateOfBirth.nilIfBlank())
            }
            return nil
        } catch {
            return error
        }
    }
    
    func updateWeddingDate() async -> Error? {
        do {
            if initialPersonalInformation.weddingAnniversary != personalInformation.weddingAnniversary && !personalInformation.weddingAnniversary.isEmpty {
                try await environment.updateWeddingAnniversary(personalInformation.weddingAnniversary)
            }
            return nil
        } catch {
            return error
        }
    }
    
    func hasContactInformationChanged() -> Bool {
        return initialPersonalInformation.phoneHome != personalInformation.phoneHome.formattedChinesePhoneNumber ||
        initialPersonalInformation.phoneMobile != personalInformation.phoneMobile.formattedChinesePhoneNumber ||
        initialPersonalInformation.phoneBusiness != personalInformation.phoneBusiness.formattedChinesePhoneNumber ||
        initialPersonalInformation.email != personalInformation.email ||
        initialPersonalInformation.city != personalInformation.city ||
        initialPersonalInformation.streetAddress1 != personalInformation.streetAddress1 ||
        initialPersonalInformation.streetAddress2 != personalInformation.streetAddress2 ||
        initialPersonalInformation.postalCode != personalInformation.postalCode ||
        initialPersonalInformation.stateProvince != personalInformation.stateProvince
    }
    
    var personalInfoNoticeTwo: AttributedString {
        guard let phoneNumber = appConfig.phoneNumber(for: .oneTimePasswordSupport, locale: "zh") else {
            return AttributedString()
        }
        
        var str = AttributedString(String(localized: Localizable.personalInfoNoticeTwo(phoneNumber: phoneNumber)))
        
        if let range = str.range(of: phoneNumber) {
            str[range].link = URL(string: "tel://\(phoneNumber.filter { !$0.isWhitespace })")
            str[range].foregroundColor = colorTheme.textColor.alternateText.colorValue
            str[range].underlineStyle = .single
        }
        
        return str
    }
    
    var personalInfoDobText: AttributedString {
        let customerSupport = Localizable.customerSupportText
        var dobText = AttributedString(String(localized: Localizable.personalInfoBirthDateDisclosure(customerSupport: customerSupport)))
        
        if let range = dobText.range(of: String(localized: customerSupport)) {
            dobText[range].link = URL(string: "tel://\(customerSupportPhone.filter { !$0.isWhitespace })")
            dobText[range].foregroundColor = colorTheme.textColor.alternateText.colorValue
            dobText[range].underlineStyle = .single
        }
        
        return dobText
    }

    func validatePhoneMobile(phoneMobile: String) {
        errorPhoneNumber = phoneMobile.isBlank() ? Localizable.phoneMobileError.toString() : nil
    }

    func validateEmail(email: String) {
        let emailRegex = /^[A-Z0-9a-z._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/
        let isValid = email.wholeMatch(of: emailRegex) != nil
        errorEmailAddress = isValid ? nil : Localizable.emailAddressError.toString()
    }
    
    func validateEmailConfirmation(email: String, reenterEmail: String) {
        errorReenterEmailAddress = reenterEmail.lowercased() != email.lowercased() ? Localizable.emailReenterAddressError.toString() :nil
    }
    
    func validateCity(city: String) {
        errorCity = city.isBlank() ? Localizable.cityError.toString() : nil
    }
    
    var additionalSupportView: some View {
        VStack(alignment: .leading, space: .spaceMedium) {
            Text(Localizable.personalInfoAdditionalSupportTitle)
                .textStyle(.overline)
                .textCase(.uppercase)
                .foregroundStyle(.theme.text.alternate)
                .accessibilityIdentifier("additionalSupportTitle")
            
            Button(action: {
                showPhoneAlert.toggle()
            }, label: {
                LinkListItem(type: .large, headline: Localizable.personalInfoCustomerSupport, showNavLink: false, trailingIcon: Icon.system(type: .phone), noDivider: true)
            })
            .accessibilityIdentifier("visitHelpCenterText")
            .alert(LocalizedStringResource.PersonalInfo.callPhoneNumberAlertTitle(customerSupportPhone).toString(), isPresented: $showPhoneAlert) {
                Button(Localizable.personalInfoCancel) {}
                Button(LocalizedStringResource.PersonalInfo.personalInfoInCallActionTitle) {
                    if !customerSupportPhone.isBlank() {
                        UIApplication.openPhone(customerSupportPhone)
                    }
                }
            }
            
            NavigationLink(value: PrivacyAccountManagementRoutes.cancelOrDeleteAccount) {
                LinkListItem(headline: Localizable.personalInfoDeleteAccount, noDivider: true)
                    .contentShape(Rectangle())
            }
            .accessibilityIdentifier("deleteAccountText")
        }
        .buttonStyle(.navStyle)
        .padding(.vertical, with: .spaceXLarge)
        .background(.theme.background.base)
    }
}

extension PersonalInfoScreen {
    struct Localizable {
        static var personalInfoTitle: LocalizedStringResource {
            .init(
                "personal_info_title",
                defaultValue: "Personal Information",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info title"
            )
        }
        
        static var personalInfoNoticeOne: LocalizedStringResource {
            .init(
                "personal_info_notice_one",
                defaultValue: "All fields required unless otherwise noted.",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info notice line one"
            )
        }
        
        static func personalInfoNoticeTwo(phoneNumber: String) -> LocalizedStringResource {
            .init(
                "personal_info_notice_two",
                defaultValue: "To change your first or last name, please call us at \(phoneNumber)",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info notice line one"
            )
        }
        
        static var personalInfoNameLabel: LocalizedStringResource {
            .init(
                "personal_info_name_label",
                defaultValue: "Name",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info name label"
            )
        }
        
        static var personalInfoAddressOne: LocalizedStringResource {
            .init(
                "personal_info_address_one",
                defaultValue: "Street Address Line 1 (Optional)",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Address one"
            )
        }
        
        static var personalInfoAddressTwo: LocalizedStringResource {
            .init(
                "personal_info_address_two",
                defaultValue: "Street Address Line 2 (Optional)",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Address two"
            )
        }
        
        static var personalInfoCityInput: LocalizedStringResource {
            .init(
                "personal_info_city_input",
                defaultValue: "City",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info City input"
            )
        }
        
        static var personalInfoCountryInput: LocalizedStringResource {
            .init(
                "personal_info_country_input",
                defaultValue: "Country/Region",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Country/Region input"
            )
        }
        
        static var personalInfoStateInput: LocalizedStringResource {
            .init(
                "personal_info_state_input",
                defaultValue: "State/Province",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info State input"
            )
        }
        
        static var personalInfoCancel: LocalizedStringResource {
            .init(
                "personal_info_cancel",
                defaultValue: "Cancel",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Cancel text"
            )
        }
        
        static var personalInfoZipCodeInput: LocalizedStringResource {
            .init(
                "personal_info_postal_code_input",
                defaultValue: "Zip Code",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info State input"
            )
        }
        
        static var personalInfoEmailInput: LocalizedStringResource {
            .init(
                "personal_info_email_input",
                defaultValue: "Email",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info State input"
            )
        }
        
        static var personalInfoReEnterEmailInput: LocalizedStringResource {
            .init(
                "personal_info_re_enter_email_input",
                defaultValue: "Re-enter Email",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info State input"
            )
        }
        
        static var personalInfoMobilePhoneInput: LocalizedStringResource {
            .init(
                "personal_info_mobile_phone_input",
                defaultValue: "Mobile Phone",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Mobile phone input"
            )
        }
        
        static var personalInfoHomePhoneInput: LocalizedStringResource {
            .init(
                "personal_info_home_phone_input",
                defaultValue: "Home Phone",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Home phone input"
            )
        }
        
        static var personalInfoBusinessPhoneInput: LocalizedStringResource {
            .init(
                "personal_info_business_phone_input",
                defaultValue: "Business Phone",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Home phone input"
            )
        }
        
        static var personalInfoDateOfBirth: LocalizedStringResource {
            .init(
                "personal_info_date_of_birth",
                defaultValue: "Date of Birth",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info DOB"
            )
        }
        
        static func personalInfoBirthDateDisclosure(customerSupport: LocalizedStringResource) -> LocalizedStringResource {
            
            .init(
                "personal_info_date_of_birth_disclosure",
                defaultValue: "Date format is mm/dd. Once submitted, date of birth can only be changed by calling \(customerSupport)",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info DOB disclosure"
            )
        }
        
        static var customerSupportText: LocalizedStringResource {
            .init(
                "customer_support_text",
                defaultValue: "Customer Support",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Customer Support text"
            )
        }
        
        static var personalInfoWeddingAnniversary: LocalizedStringResource {
            .init(
                "personal_info_wedding_anniversary",
                defaultValue: "Wedding Anniversary (Optional)",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Wedding Anniversary"
            )
        }
        
        static var personalInfoGender: LocalizedStringResource {
            .init(
                "personal_info_gender",
                defaultValue: "Gender",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Gender"
            )
        }
        
        static var personalInfoSaveButtonLabel: LocalizedStringResource {
            .init(
                "personal_info_save_button_label",
                defaultValue: "Save",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Save Button label"
            )
        }
        
        static var personalInfoAdditionalSupportTitle: LocalizedStringResource {
            .init(
                "personal_info_additional_support",
                defaultValue: "Additional Support",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Additional Support title"
            )
        }
        
        static var personalInfoVisitHelpCenterText: LocalizedStringResource {
            .init(
                "personal_info_visit_help_center",
                defaultValue: "Visit Help Center",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Visit Help Center"
            )
        }
        
        static var personalInfoCustomerSupport: LocalizedStringResource {
            .init(
                "personal_info_customer_support",
                defaultValue: "Customer Support",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Customer Support"
            )
        }
        
        static var personalInfoDeleteAccount: LocalizedStringResource {
            .init(
                "personal_info_cancel_delete_account",
                defaultValue: "Cancel or Delete Account",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Cancel or Delete Account"
            )
        }
        
        static var personalInfoCountryChina: LocalizedStringResource {
            .init(
                "personal_info_country_china",
                defaultValue: "China",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Country - China"
            )
        }
        
        static var done: LocalizedStringResource {
            .init(
                "date_and_month_picker_done",
                defaultValue: "Done",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Date and Month Picker - Done"
            )
        }

        static var phoneMobileError: LocalizedStringResource {
            .init(
                "personal_info_phone_mobile_error",
                defaultValue: "Enter a valid phone number",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info phone mobile Error"
            )
        }

        static var emailAddressError: LocalizedStringResource {
            .init(
                "personal_info_email_address_error",
                defaultValue: "Enter a valid email address",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Email Address Error"
            )
        }
        
        static var emailReenterAddressError: LocalizedStringResource {
            .init(
                "personal_info_reenter_email_address_error",
                defaultValue: "Email doesn't match",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info Re-enter Email Address Error"
            )
        }
        
        static var cityError: LocalizedStringResource {
            .init(
                "personal_info_city_error",
                defaultValue: "Enter a valid city",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info City"
            )
        }
        
        static var genericApiError: LocalizedStringResource {
            .init(
                "personal_info_api_error",
                defaultValue: "Oops! Something went wrong.",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Personal Info API Error"
            )
        }
    }
    
}

#Preview("Personal Info Screen", traits: .english, .loyalty) {
    NavigationStack {
        PersonalInfoScreen()
    }
}
