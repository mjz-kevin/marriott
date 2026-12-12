//
//  OTPRequiredScreen.swift
//  UXL
//
//  Created by Bain Kennedy on 1/29/25.
//

import SwiftUI
import CommonUI
import Common

struct OTPRequiredScreen: View {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.appConfig) var appConfig
    @Environment(\.snackbar) var snackbar

    let phoneNumberFormatter: PhoneNumberFormatter = try! PhoneNumberFormatter()
    
    private struct MFASelection: Identifiable, Hashable, Equatable {
        var id: UUID = UUID()
        var mfaOption: String
        var emailAddress: String?
        var phoneNumber: String?
        
        func label(formatter: PhoneNumberFormatter) -> String {
            if let emailAddress {
                return "\(LocalizedStringResource.SignIn.otpEmailLabel.toString()) \(emailAddress.maskedEmail(showingFirst: 2))"
            } else if let phoneNumber {
                let phoneNum = formatter.format(number: phoneNumber, country: "US")
                return "\(LocalizedStringResource.SignIn.otpSmsLabel.toString()) \(phoneNum.secureFormatForDisplay())"
            } else {
                return "No Option"
            }
        }
        
        static func == (lhs: MFASelection, rhs: MFASelection) -> Bool {
            lhs.mfaOption == rhs.mfaOption && lhs.emailAddress == rhs.emailAddress && lhs.phoneNumber == rhs.phoneNumber
        }
    }
    
    var alternateCustomerId: String = ""
    var emailAddress: String?
    var phoneNumbers: [String]? = []
    var mfaOptions: [String] = []
    var sessionId: String = ""
    var securedCode: String?
    
    private var mfaSelectionItems: [MFASelection]
    @State private var mfaSelection: MFASelection?
    @State private var showGuidePage: Bool = false
    @State private var hasSentOtp: Bool = false
    
    private static func defaultMFASelection(from items: [MFASelection]) -> MFASelection? {
        items.first { $0.mfaOption.uppercased().contains("SMS") } ?? items.first
    }
    
    init(alternateCustomerId: String = "", securedCode: String?, emailAddress: String? = nil, phoneNumbers: [String]? = [], mfaOptions: [String] = [], sessionId: String) {
        self.alternateCustomerId = alternateCustomerId
        self.emailAddress = emailAddress
        self.phoneNumbers = phoneNumbers
        self.mfaOptions = mfaOptions
        self.sessionId = sessionId
        self.securedCode = securedCode
        var items: [MFASelection] = []
        for phoneNumber in phoneNumbers ?? [] {
            items.append(MFASelection(mfaOption: "OOB_SMS", phoneNumber: phoneNumber))
        }
        if let emailAddress {
            items.append(MFASelection(mfaOption: "OTP_EMAIL", emailAddress: emailAddress))
        }
        self.mfaSelectionItems = items
        self._mfaSelection = State(initialValue: Self.defaultMFASelection(from: items))
    }
    
    private func currentSecuredCode() async -> String? {
        var currentPassword = securedCode
        if currentPassword == nil || currentPassword?.isBlank() ?? true {
            currentPassword = try? await authEnvironment.getCredentialSecuredCode()
        }
        return currentPassword
    }
    
    var body: some View {
        VStack(alignment: .leading, space: .spaceLarge) {
            Text(.SignIn.otpInfoText)
                .foregroundStyle(.theme.text.default)
                .textStyle(.bodyMedium)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, .space.large)
                .accessibilityIdentifier("infoText")
            
            HStack {
                Text(.SignIn.otpSendCodeLabel)
                    .textStyle(.bodyExtraSmall)
                    .accessibilityIdentifier("sendCodeLabel")
                Icon.system(type: .information).image
                    .resizable()
                    .frame(width: .space.large, height: .space.large)
                    .accessibilityIdentifier("infoIcon")
                Spacer()
            }
            .foregroundStyle(.theme.text.alternate)
            .onTapGesture {
                showGuidePage.toggle()
            }
            
            VStack(alignment: .leading, space: .spaceLarge) {
                VStack(alignment: .leading, space: .spaceLarge) {
                    ForEach(mfaSelectionItems) { option in
                        RadioButton(tag: option,
                                    selection: $mfaSelection,
                                    label: option.label(formatter: phoneNumberFormatter))
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("\(option.mfaOption.lowercased())RadioButton")
                            .textStyle(.subtitleLarge)
                        Divider()
                    }
                }
                TertiaryButton(.SignIn.otpTermsOfUseLabel, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                    if let url: String = appConfig.link(for: .smsTermsConditionPageUrl) {
                        authEnvironment.navigationControl.push(SignInNavOptions.webView(url: url))
                    }
                }
                .frame(maxWidth: .infinity)
                .accessibilityIdentifier("termsOfUseButton")
            }
            .padding(.vertical, with: .spaceLarge)
        }
        .appMargin()
        .scaffold(largeTitle: LocalizedStringResource.SignIn.otpTitle.toString())
        .sheet(isPresented: $showGuidePage, content: {
            OTPGuidePage()
                .presentationDragIndicator(.visible)
                .presentationDetents([.fraction(0.30)])
                .presentationCornerRadius(.borderRadius.xLarge)
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier("otpTooltip")
        })
        .safeAreaInset(edge: .bottom) {
            VStack(alignment: .center) {
                Divider()
                Text(.SignIn.otpDataRatesLabel)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.default)
                    .padding(.top, .space.large)
                    .accessibilityIdentifier("dataRatesLabel")
                PrimaryButton(.SignIn.otpSendCodeButtonLabel) {
                    sendOtpCode()
                }
                .accessibilityIdentifier("sendCodeButton")
                .padding(.vertical, .space.large)
                .appMargin()
            }
        }
        .background(.theme.background.content)
    }
    
    private func sendOtpCode() {
        guard let mfaSelection else { return }
        Task {
            var currentSecuredcode: String? = await currentSecuredCode()
            await handleError {
                try await authEnvironment.challengeMFA(
                    sessionId: sessionId,
                    alternateCustomerId: alternateCustomerId,
                    securedCode: currentSecuredcode,
                    mfaOption: mfaSelection.mfaOption,
                    emailAddress: mfaSelection.emailAddress,
                    phoneNumber: mfaSelection.phoneNumber,
                    isResendOtp: hasSentOtp)
                hasSentOtp = true
            }
        }
    }
    
    @MainActor
    private func handleError(completion: () async throws -> Void) async {
        do {
            try await completion()
        } catch UXLError.httpStatus(let _, let message) {
            showMessage(message)
        } catch {
            showMessage()
        }
    }
    
    @MainActor
    private func showMessage(_ message: String? = nil) {
        snackbar.show(message: message ?? LocalizedStringResource.NeedHelp.otpRsa401ErrorMessage.toString(),
                      icon: Icon.system(type: .alert),
                      style: .error,
                      duration: .automatic,
                      actions: [.dismiss])
    }
}

struct OTPGuidePage: View {
    @Environment(\.dismiss) var dismiss
    @Environment(\.appConfig) var appConfig
    @Environment(\.authEnvironment) var authEnvironment
    
    var body: some View {
        VStack(alignment: .leading, spacing: .space.xLarge) {
            Text(LocalizedStringResource.SignIn.otpGuideContentLabel)
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.default)
                .padding(.top, .space.large)
                .accessibilityIdentifier("guideContentLabel")
            TertiaryButton(LocalizedStringResource.SignIn.otpContactUsLabel, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                if let url: String = appConfig.link(for: .loyaltyProgramCustomerSupportUrl) {
                    dismiss()
                    authEnvironment.navigationControl.push(SignInNavOptions.webView(url: url))
                }
            }
            .accessibilityIdentifier("contactUsButton")
            Spacer()
        }
        .appMargin()
        .scaffold(title: LocalizedStringResource.SignIn.otpSendCodeLabel.toString())
        .padding(.vertical, .space.large)
        .background(.theme.background.content)
    }
}

#Preview {
    BonvoyNavigationStack {
        OTPRequiredScreen(
            alternateCustomerId: "mockAltCustomerId.U1",
            securedCode: "",
            emailAddress: "mock@example.com",
            phoneNumbers: ["+xxxxxxxxxxx"],
            mfaOptions: ["OOB_SMS", "OTP_EMAIL"],
            sessionId: "mock_session_id_for_preview"
        )
        .navigationDestination(SignInNavOptions.self)
    }
    .previewLocale()
}
