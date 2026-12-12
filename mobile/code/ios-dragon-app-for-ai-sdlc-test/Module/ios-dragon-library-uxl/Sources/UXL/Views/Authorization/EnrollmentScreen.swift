//
//  EnrollmentScreen.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 12/12/24.
//

import SwiftUI
import CommonUI
import Common

enum EnrollmentField: Hashable {
    case surname
    case givenName
    case emailAddress
    case phoneNumber
}

struct EnrollmentFieldValidation {
    var givenNameError: String?
    var validateGivenName: Bool = false
    var surnameError: String?
    var validateSurname: Bool = false
    var phoneNumberError: String?
    var validatePhoneNumber: Bool = false
    var emailAddressError: String?
    var validateEmailAddress: Bool = false
    var validateConfirmPassword: Bool = false
}

struct EnrollmentScreen: View {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.appConfig) var appConfig
    @Environment(\.snackbar) var snackbar
    @Environment(\.dismiss) var dismiss
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.analytics) var analytics
    @State var input: EnrollmentInputForm = .init()
    let guestProfile: GuestProfile?

    @FocusState private var focus: EnrollmentField?
    @FocusState private var passwordFocus: PasswordField?
    
    @State private var fieldValidation: EnrollmentFieldValidation = .init()
    @State private var isPasswordValid: Bool = false
    @State private var showVerificationCodeScreen: Bool = false
    @State private var ctaLoading: Bool = false
    @State private var transactionId: String?

    public init(guestProfile: GuestProfile? = nil) {
        self.guestProfile = guestProfile
    }

    var coreRequiredConsentsChecked: Bool {
        input.consentTermsConditions &&
        input.consentCrossBorderDataTransfer &&
        input.consentSensitiveConsentUsage &&
        input.consentPersonalizedInfoExport
    }
    
    var optionalConsentsChecked: Bool {
        input.consentReceiveInfo &&
        input.consentShareInfo
    }
    
    private var isKeyboardVisible: Bool {
        focus != nil || passwordFocus != nil
    }
    
    var canShowBiometricView: Bool {
        BiometricStateManager.sharedStateMgr.biometricAbilityEnabled
    }
    
    private func signInHeaderAccessory() -> AnyView {
        AnyView(
            TertiaryButton(
                .SignIn.signInTitle,
                type: .rightIcon(icon: .system(type: .arrow_forward)),
                action: signInHeaderFromHeader
            )
            .accessibilityIdentifier("enrollmentHeaderSignInCTA")
        )
    }
    
    private func signInHeaderFromHeader() {
        analytics.track(event: UXLAnalytics.EnrollmentModal.signInCTA)
        authEnvironment.switchAuthPresentation(to: .signIn)
    }
    
    var body: some View {
        VStack {
            if guestProfile != nil {
                VStack {
                    guestEnrollMentHeader
                    HorizontalDivider()
                        .padding(.vertical, .space.demiLarge)
                }
                .appMargin()
            }
            VStack(alignment: .leading, space: .demiXLarge) {
                Text(.Enrollment.enrollmentSubtitle)
                    .textStyle(.subtitleSmall)
                    .accessibilityIdentifier("enrollmentSubtitle")
                
                HStack(spacing: SpaceToken.spaceMedium.size) {
                    TextInput(.Enrollment.enrollmentLastNameInputPlaceholder, text: $input.surname, errorMessage: fieldValidation.surnameError)
                        .textContentType(.familyName)
                        .focused($focus, equals: .surname)
                        .onChange(of: input.surname) { _, newValue in
                            validateSurname(value: newValue)
                        }
                        .accessibilityIdentifier("surnameField")
                    
                    TextInput(.Enrollment.enrollmentFirstNameInputPlaceholder, text: $input.givenName, errorMessage: fieldValidation.givenNameError)
                        .textContentType(.givenName)
                        .focused($focus, equals: .givenName)
                        .onChange(of: input.givenName) { _, newValue in
                            validateGivenName(value: newValue)
                        }
                        .accessibilityIdentifier("givenNameField")
                }
                
                /// Grayed out the region section for iOS dark launch
                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(.Enrollment.enrollmentCountryInputPlaceholder)
                        .textStyle(.overline)
                        .foregroundStyle(.theme.text.alternate)
                        .accessibilityIdentifier("countryInputPlaceholder")
                    Text(.Enrollment.enrollmentCountryInputValue)
                        .textStyle(.formInputLarge)
                        .foregroundStyle(.theme.text.alternate)
                        .accessibilityIdentifier("countryInputValue")
                    colorTheme.borderColor.borderAlternate.colorValue.frame(height: 2)
                }
                
                PhoneInput(
                    .Enrollment.enrollmentPhoneNumberInputPlaceholder,
                    phoneNumber: $input.phoneNumber,
                    errorMessage: fieldValidation.phoneNumberError
                )
                .focused($focus, equals: .phoneNumber)
                .onChange(of: input.phoneNumber) { _, newValue in
                    validatePhoneNumber(value: newValue)
                }
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier("phoneNumberField")
                
                TextInput(.Enrollment.enrollmentEmailInputPlaceholder, text: $input.emailAddress, errorMessage: fieldValidation.emailAddressError)
                    .focused($focus, equals: .emailAddress)
                    .textContentType(.emailAddress)
                    .onChange(of: input.emailAddress) { _, newValue in
                        validateEmailAddress(value: newValue)
                    }
                    .accessibilityIdentifier("emailField")
                
                SetPassword(value: $input.password, passwordFocus: $passwordFocus, validateConfirmPassword: fieldValidation.validateConfirmPassword)
                    .textContentType(.password)
                
                if canShowBiometricView {
                    ListSwitch(isOn: $input.enableBiometrics, heading: .Enrollment.enrollmentEnableFaceId)
                }
                
                consentsAgreementView()
                    .safeAreaPadding(.vertical, .space.xLarge)
                    .background(.theme.background.base)
            }
            .appMargin()
            .toolbar {
                ToolbarItem(placement: .keyboard) {
                    HStack {
                        Button("<") { self.prevField() }
                        Button(">") { self.nextField() }
                        Spacer()
                        Button(.Enrollment.enrollmentJoinDone) {
                            if self.focus != nil {
                                self.focus = nil
                            } else {
                                self.passwordFocus = nil
                            }
                        }
                    }
                    .foregroundStyle(.theme.text.default)
                }
            }
        }
        .scaffold(
            largeTitle: LocalizedStringResource.Enrollment.enrollmentTitle.toString(),
            accessory: signInHeaderAccessory()
        )
        .background(.theme.background.content)
        .safeAreaInset(edge: .bottom) {
            if !isKeyboardVisible {
                VStack {
                    HorizontalDivider()
                    PrimaryButton(.Enrollment.enrollmentJoinButtonLabel, type: .large, isLoading: ctaLoading) {
                        submit()
                    }
                    .appMargin()
                    .padding(.vertical, with: .spaceLarge)
                    .accessibilityIdentifier("joinButton")
                }
                .padding(.bottom, 0)
                .background(.theme.background.content)
                .transition(.move(edge: .bottom))
            }
        }
        .sheet(isPresented: $showVerificationCodeScreen) {
            if let transactionId {
                VerificationScreen(
                    type: .init(enrollmentInput: input, transactionId: transactionId, completion: {
                        // if the enrollment is success, will go to sign in directly
                        Task {
                            await handleError {
                                try await authEnvironment.login(
                                    userName: input.completePhoneNumber,
                                    password: input.password ?? "")
                                analytics.track(event: UXLAnalytics.EnrollmentModal.enrollmentSignInCTA)
                            }
                        }
                    })
                )
                .snackbarContainer()
            }
        }
        .onChange(of: authEnvironment.isProfileDataReceived, { _, newValue in
            if newValue == true {
                dismiss()
            }
        })
        .checkBiometric(toggleBioMetricID: $input.enableBiometrics,
                        needSaveBiometricState: false)
        .task {
            if let guestProfile {
                input.givenName = guestProfile.givenName
                input.surname = guestProfile.familyName
                input.emailAddress = guestProfile.email
                input.phoneNumber = guestProfile.phoneNumber
            }
		}
        .onDisappear {
            snackbar.defaultBottomPadding = 0
        }
        .trackViewAnalytics(for: .onAppear) {
            UXLAnalytics.EnrollmentModal.screenViewed
        }
    }

    @ViewBuilder
    var guestEnrollMentHeader: some View {
        func item(icon: Icon, title: LocalizedStringResource) -> some View {
            VStack(alignment: .center, spacing: 11) {
                Image(icon: icon)
                    .resizable()
                    .frame(width: .spaceRole.iconXLarge, height: .spaceRole.iconXLarge)
                    .foregroundStyle(.theme.icon.decorative)
                Text(title)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
            }
        }
        return HStack(alignment: .center) {
            item(icon: .loyalty(type: .mobile_check_in), title: .Enrollment.enrollmentMobileCheckin)
            Spacer()
            item(icon: .loyalty(type: .member_rates), title: .Enrollment.enrollmentMemberRate)
            Spacer()
            item(icon: .loyalty(type: .more_points_on_stays), title: .Enrollment.enrollmentGetPoints)
        }
    }

    @ViewBuilder
    func consentsAgreementView() -> some View {
        VStack(alignment: .leading, space: .spaceMedium) {
            Text(.Enrollment.enrollmentJoinConsentSection2Header)
                .foregroundStyle(.theme.text.alternate)
                .accessibilityIdentifier("consentSection1Header")
            mondatoryConsentsView()
            optionalContentsView()
        }
        .foregroundStyle(.theme.text.alternate)
        .textStyle(.subtitleSmall)
    }
    
    @State var allConsentsChecked = ConsentCheckbox.Selection(checked: false, isManually: false)
    @State var consentProposal: Bool? = nil
    @State var isCoreConsentsHighlighted: Bool = false
    
    @ViewBuilder
    func mondatoryConsentsView() -> some View {
        VStack(alignment: .leading, space: .spaceSmall) {
            ConsentCheckbox(label: .Enrollment.enrollmentAgreeAll, selection:  $allConsentsChecked)
                .textStyle(.subtitleSmall)
                .foregroundStyle(.theme.text.default)
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier("consentEnrollmentAgreeAll")
            
            HStack(space: .appMargin) {
                HorizontalDivider()
                Text(.Enrollment.enrollmentCoreConsentsTitle)
                    .textStyle(.subtitleSmall)
                    .accessibilityIdentifier("enrollmentCoreConsentsTitle")
                HorizontalDivider()
            }
            .padding(.vertical, with: .spaceMedium)
            
            CoreRequiredConsentsView(
                proposal: consentProposal,
                input: $input,
                isHighlighted: $isCoreConsentsHighlighted
            )
            .textStyle(.bodyExtraSmall)
        }
        .onChange(of: allConsentsChecked) { oldValue, newValue in
            if newValue.isManually {
                consentProposal = newValue.checked
            }
        }
        .onChange(of: coreRequiredConsentsChecked && optionalConsentsChecked) { oldValue, newValue in
            consentProposal = nil
            allConsentsChecked = ConsentCheckbox.Selection(checked: newValue, isManually: false)
        }
    }
    
    @State var receivePersonalizedInfoSelection = ConsentCheckbox.Selection(checked: false, isManually: false)
    @State var sharePersonalizedInfoSelection = ConsentCheckbox.Selection(checked: false, isManually: false)
    
    @ViewBuilder
    func optionalContentsView() -> some View {
        VStack(alignment: .leading, space: .spaceSmall) {
            HStack(space: .appMargin) {
                HorizontalDivider()
                Text(.Enrollment.enrollmentOptionalConsentsTitle)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("enrollmentOptionalConsentsTitle")
                HorizontalDivider()
            }
            .padding(.vertical, with: .spaceMedium)
            
            ConsentCheckbox(
                label: .Enrollment.enrollmentJoinConsentReceivePersonalizedInfo,
                selection: $receivePersonalizedInfoSelection
            )
            .accessibilityElement(children: .contain)
            .accessibilityIdentifier("consentReceiveCheckbox")
            
            if let privacyUrl = appConfig.link(for: .aboutPrivacyUrl) {
                ConsentCheckbox(
                    label: .Enrollment.enrollmentJoinConsentSharePersonalizedInfo(privacyUrl),
                    selection:  $sharePersonalizedInfoSelection
                )
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier("consentShareCheckbox")
            }
        }
        .textStyle(.bodyExtraSmall)
        .onChange(of: CoreRequiredConsentsView.Proposal(consentProposal)) { _, newValue in
            guard newValue != .none else { return }

            receivePersonalizedInfoSelection = .init(checked: newValue == .checked, isManually: false)
            sharePersonalizedInfoSelection = .init(checked: newValue == .checked, isManually: false)
        }
        .onChange(of: receivePersonalizedInfoSelection.checked) { oldValue, newValue in
            input.consentReceiveInfo = newValue
        }
        .onChange(of: sharePersonalizedInfoSelection.checked) { oldValue, newValue in
            input.consentShareInfo = newValue
        }
    }
    
    func submit() {
        guard validateFields() else {
            highlightAllRequiredCheckboxes()
            if coreRequiredConsentsChecked == false {
                snackbar.defaultBottomPadding = 86
                snackbar.show(
                    message: LocalizedStringResource.Enrollment.enrollmentCoreConsentsUnfullfilledMessage.toString(),
                    style: .error,
                    actions: [.dismiss]
                )
            }
            return
        }

        self.transactionId = nil
        Task {
            ctaLoading = true
            var isSuccess: Bool = true
            if input.transliteratedSurname == nil || input.transliteratedGivenName == nil {
                isSuccess = await handleError {
                    try await transliterateName()
                }
            }
            if isSuccess {
                do {
                    let registeredFirstCopy = authEnvironment.registerFirstCopy(with: input)
                    for try await copyModel in registeredFirstCopy {
                        if copyModel.isSuccess {
                            if let result = await requestOTP() {
                                self.transactionId = result
                                showVerificationCodeScreen = true
                            }
                        } else {
                            showError(LocalizedStringResource.Enrollment.chinaFirstErrorMainLabelText.toString())
                        }
                    }
                } catch {
                    showError(LocalizedStringResource.Enrollment.chinaFirstErrorMainLabelText.toString())
                }
            }
            ctaLoading = false
        }
    }
    
    func transliterateName() async throws {
        if input.givenName.containsChineseCharacters || input.surname.containsChineseCharacters {
            let result = try await authEnvironment.transliterate([input.givenName, input.surname])
            input.transliteratedGivenName = result[safe: 0]
            input.transliteratedSurname = result[safe: 1]
        }
    }
    
    func requestOTP() async -> String? {
        var result: String?
        await handleError {
            result = try await authEnvironment.requestOTPforPhoneNumber(
                phoneNumber: input.completePhoneNumber,
                emailAddress: input.emailAddress.nilIfBlank()
            )
        }
        return result
    }
    
    func handleError(completion: () async throws -> Void) async -> Bool {
        do {
            try await completion()
            return true
        } catch UXLError.httpStatus(let code, let message) {
            if (code == "phone.duplicate.marriott.account.already.exists") {
                showError(LocalizedStringResource.Enrollment.enrollmentJoinApiErrorDuplicatePhone.toString())
            } else if (code == "email.duplicate.marriott.account.already.exists") {
                showError(LocalizedStringResource.Enrollment.enrollmentJoinApiErrorDuplicateEmailAddress.toString())
            } else if (code == "email.phone.duplicate.marriott.account.already.exists") {
                showError(LocalizedStringResource.Enrollment.enrollmentJoinApiErrorDuplicatePhoneAndEmailAddress.toString())
            } else if (code == "consumers.apicommon.rsa.401") {
                showError(LocalizedStringResource.NeedHelp.otpRsa401ErrorMessage.toString())
            } else {
                showError(message)
            }
            return false
        } catch UXLError.badServer(let message) {
            showError(message)
            return false
        } catch {
            showError(nil)
            return false
        }
    }
    
    func showError(_ message: String?) {
        snackbar.show(message: message ?? LocalizedStringResource.Enrollment.enrollmentJoinApiError.toString(), icon: Icon.system(type: .alert), style: .error, duration: .interactive, actions: [.dismiss])
    }
    
    func validateFields() -> Bool {
        validateGivenName(value: input.givenName)
        validateSurname(value: input.surname)
        validatePhoneNumber(value: input.phoneNumber)
        validateEmailAddress(value: input.emailAddress)
        fieldValidation.validateConfirmPassword = true
        return allRequiredFieldsFullfilled()
    }
    
    func allRequiredFieldsFullfilled() -> Bool {
        return isValid() && input.password?.nilIfEmpty() != nil
    }
    
    func isValid() -> Bool {
        return fieldValidation.givenNameError == nil &&
        fieldValidation.surnameError == nil &&
        fieldValidation.phoneNumberError == nil &&
        fieldValidation.emailAddressError == nil &&
        coreRequiredConsentsChecked
    }
    
    func isInValidLength(for name: String) -> Bool {
        !name.containsChineseCharacters && name.count <= 1
    }
    
    func validateGivenName(value: String) {
        fieldValidation.validateGivenName = true
        if value.isBlank() {
            fieldValidation.givenNameError = LocalizedStringResource.Enrollment.enrollmentJoinValidationErrorFirstName.toString()
        } else if !value.isValidEnrolledName {
            fieldValidation.givenNameError = LocalizedStringResource.Enrollment.enrollmentInvalidNameMessage.toString()
        } else if isInValidLength(for: value) {
            fieldValidation.givenNameError = LocalizedStringResource.Enrollment.enrollmentInvalidNameLengthMessage.toString()
        } else {
            fieldValidation.givenNameError = nil
        }
    } 
    
    func validateSurname(value: String) {
        fieldValidation.validateSurname = true
        if value.isBlank() {
            fieldValidation.surnameError = LocalizedStringResource.Enrollment.enrollmentJoinValidationErrorLastName.toString()
        } else if !value.isValidEnrolledName {
            fieldValidation.surnameError = LocalizedStringResource.Enrollment.enrollmentInvalidNameMessage.toString()
        } else if isInValidLength(for: value) {
            fieldValidation.surnameError = LocalizedStringResource.Enrollment.enrollmentInvalidNameLengthMessage.toString()
        } else {
            fieldValidation.surnameError = nil
        }
    }
    
    func validatePhoneNumber(value: String) {
        fieldValidation.validatePhoneNumber = true
        if value.filter({ $0.isNumber }).count != 11 {
            fieldValidation.phoneNumberError = LocalizedStringResource.Enrollment.enrollmentJoinValidationErrorPhone.toString()
        } else {
            fieldValidation.phoneNumberError = nil
        }
    }
    
    func validateEmailAddress(value: String) {
        fieldValidation.validateEmailAddress = true
        if !value.isEmpty && !value.isValidEmail {
            fieldValidation.emailAddressError = LocalizedStringResource.Enrollment.enrollmentJoinValidationErrorEmailAddress.toString()
        } else {
            fieldValidation.emailAddressError = nil
        }
    }
    
    func highlightAllRequiredCheckboxes() {
        isCoreConsentsHighlighted = true
    }

    func nextField() {
        if let focus {
            switch focus {
            case .surname:
                self.focus = .givenName
            case .givenName:
                self.focus = .phoneNumber
            case .phoneNumber:
                self.focus = .emailAddress
            case .emailAddress:
                self.focus = nil
                self.passwordFocus = .password
            }
        } else if let passwordFocus {
            switch passwordFocus {
            case .password:
                self.passwordFocus = .confirmPassword
            case .confirmPassword:
                self.passwordFocus = nil
                self.focus = .givenName
            }
        }
    }
        
    
    func prevField() {
        if let focus {
            switch focus {
            case .surname:
                self.focus = nil
                self.passwordFocus = .confirmPassword
            case .givenName:
                self.focus = .surname
            case .phoneNumber:
                self.focus = .surname
            case .emailAddress:
                self.focus = .phoneNumber
            }
        } else if let passwordFocus {
            switch passwordFocus {
            case .password:
                self.passwordFocus = nil
                self.focus = .emailAddress
            case .confirmPassword:
                self.passwordFocus = .password
            }
        }
    }
}

struct CoreRequiredConsentsView: View {
    @Environment(\.appConfig) var appConfig
    @Binding var isHighlighted: Bool
    @Binding var input: EnrollmentInputForm
    
    @State var isTermsConditionsChecked = ConsentCheckbox.Selection(checked: false, isManually: false)
    @State var isCrossBorderDataTransferChecked = ConsentCheckbox.Selection(checked: false, isManually: false)
    @State var isSensitiveConsentUsageChecked = ConsentCheckbox.Selection(checked: false, isManually: false)
    @State var isPersonalizedInfoExportChecked = ConsentCheckbox.Selection(checked: false, isManually: false)
    
    let proposal: Proposal
    
    init(
        proposal: Bool? = nil,
        input: Binding<EnrollmentInputForm>,
        isHighlighted: Binding<Bool>
    ) {
        self.proposal = Proposal(proposal)
        self._isHighlighted = isHighlighted
        self._input = input
    }
    
    var body: some View {
        consentCheckboxes
            .onChange(of: proposal) { _, newValue in
                applyProposal(newValue)
            }
            .onChange(of: isTermsConditionsChecked) { _, newValue in
                input.consentTermsConditions = newValue.checked
            }
            .onChange(of: isCrossBorderDataTransferChecked) { _, newValue in
                input.consentCrossBorderDataTransfer = newValue.checked
            }
            .onChange(of: isSensitiveConsentUsageChecked) { _, newValue in
                input.consentSensitiveConsentUsage = newValue.checked
            }
            .onChange(of: isPersonalizedInfoExportChecked) { _, newValue in
                input.consentPersonalizedInfoExport = newValue.checked
            }
    }

    @ViewBuilder
    private var consentCheckboxes: some View {
        if let termsOfUseUrl = appConfig.link(for: .termsConditionPageTermsOfUseUrl),
            let termsUrl = appConfig.link(for: .termsConditionPageTermsUrl),
            let privacyUrl = appConfig.link(for: .aboutPrivacyUrl) {
            ConsentCheckbox(
                label: .Enrollment.enrollmentJoinConsentJoinInfoText(termsOfUseUrl, termsUrl, privacyUrl),
                selection: $isTermsConditionsChecked,
                highlight: isHighlighted
            )
            .accessibilityElement(children: .contain)
            .accessibilityIdentifier("consentJoinCheckbox")
        }

        ConsentCheckbox(
            label: .Enrollment.enrollmentJoinConsentCrossBorderDataTransfertext,
            selection: $isCrossBorderDataTransferChecked,
            highlight: isHighlighted
        )
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("consentDataTransferCheckbox")

        ConsentCheckbox(
            label: .Enrollment.enrollmentJoinSensitiveConsentUsageText,
            selection: $isSensitiveConsentUsageChecked,
            highlight: isHighlighted
        )
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("consentSensitiveUsageCheckbox")

        ConsentCheckbox(
            label: .Enrollment.enrollmentJoinConsentPersonalizedInfoExportText,
            selection: $isPersonalizedInfoExportChecked,
            highlight: isHighlighted
        )
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("consentPersonalizedInfoCheckbox")
    }

    private func applyProposal(_ newValue: Proposal) {
        guard newValue != .none else { return }

        let selection = ConsentCheckbox.Selection(checked: newValue == .checked, isManually: false)
        isTermsConditionsChecked = selection
        isCrossBorderDataTransferChecked = selection
        isSensitiveConsentUsageChecked = selection
        isPersonalizedInfoExportChecked = selection
    }
}

extension CoreRequiredConsentsView {
    enum Proposal: Equatable {
        case checked
        case unchecked
        case none
        
        init(_ checked: Bool?) {
             self = switch checked {
             case true: .checked
             case false: .unchecked
             case nil: .none
            }
        }
    }
}

struct ConsentCheckbox: View {
    @Environment(\.colorTheme) var colorTheme
    struct Selection: Equatable {
        let checked: Bool
        let isManually: Bool
    }
    var label: LocalizedStringResource
    @Binding var selection: Selection
    @State var isTruncated: Bool = false
    var highlight: Bool = false

    var body: some View {
        HStack(alignment: isTruncated ? .top : .center, space: .spaceLarge) {
            TruncatedTextView(isTruncated: $isTruncated) {
                Text(label)
                    .accessibilityIdentifier("consentCheckboxLabel")
                    .tint(Color.theme.text.default)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            
            Checkbox(isChecked: .constant(selection.checked))
                .checkboxColor(
                    selection.checked ? nil : (highlight ? colorTheme.textColor.errorText.colorValue : nil)
                )
                .allowsHitTesting(false)
        }
        .background(.theme.background.base) /// Add this background to make the Checkbox area tappable, clear color dose not work
        .onTapGesture {
            selection = Selection(checked: !selection.checked, isManually: true)
        }
    }
}

struct TruncatedTextView<Content: View>: View {
    @Environment(\.authEnvironment) var authEnvironment
    let content: Content
    @State var size: CGSize?
    @State var fixedSize: CGSize?
    @Binding var isTruncated: Bool
    
    init(isTruncated: Binding<Bool>, @ViewBuilder content: @escaping () -> Content) {
        self.content = content()
        self._isTruncated = isTruncated
    }
    
    var body: some View {
        content
            .background {
                content.fixedSize()
                    .opacity(0)
                    .allowsHitTesting(false)
                    .onGeometryChange(for: CGSize.self, of: \.size) { newValue in
                        fixedSize = newValue
                    }
            }
            .contentShape(Rectangle())
            .onGeometryChange(for: CGSize.self, of: \.size) { newValue in
                size = newValue
            }
            .onChange(of: [size, fixedSize]) { oldValue, newValue in
                guard let `size` = newValue.first.flatMap(\.self), let fixedSize = newValue.last.flatMap(\.self) else {
                    return
                }
                isTruncated = fixedSize.height < size.height
            }
            .environment(\.openURL, OpenURLAction { url in
                // url link in the app
                if let _ = URL(string: url.absoluteString) {
                    authEnvironment.navigationControl.push(SignInNavOptions.webView(url: url.absoluteString))
                    return .handled
                }
                // others
                return .systemAction(url)
              })
    }
}

struct EnrollmentAgreement {
    var code: String
    var description: String
}

@MainActor
struct EnrollmentInputForm: Sendable {
    var givenName: String = ""
    var surname: String = ""
    var phoneNumber: String = ""
    var phoneType: String = AuthConstants.phoneType
    var emailAddress: String = ""
    var password: String? = ""
    var consentReceiveInfo: Bool = false
    var consentShareInfo: Bool = false
    var transliteratedGivenName: String?
    var transliteratedSurname: String?
    var consentTermsConditions: Bool = false
    var consentCrossBorderDataTransfer: Bool = false
    var consentSensitiveConsentUsage: Bool = false
    var consentPersonalizedInfoExport: Bool = false
    var enableBiometrics: Bool = true
    var agreements: [EnrollmentAgreement] = []
    var completePhoneNumber: String {
        phoneNumberWithoutPrefix.formattedStringForCNPhone
    }
    var phoneNumberWithoutPrefix: String {
        phoneNumber.formattedCNPhoneWithoutPrefix
    }
}

#Preview {
    @Previewable @State var showModal: Bool = true
    BonvoyNavigationStack {
        VStack {
            Button("Show Enrollment Form") { showModal.toggle() }
        }
        .sheet(isPresented: $showModal) {
            NavigationStack {
                EnrollmentScreen()
            }
        }
        .previewLocale("zh", showControl: false)
    }
}
