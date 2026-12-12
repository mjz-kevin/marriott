//
//  VerificatonCodeScreen.swift
//  UXL
//
//  Created by Sebastian Dombrowski on 8/19/25.
//

import SwiftUI
import CommonUI

public struct VerificationTypeModel {
    var enrollmentInput: EnrollmentInputForm?
    var activateAccountInput: ActivateAccountModel?
    var registerPhoneInput: RegisterPhoneModel?
    var transactionId: String
    var completion: (() -> Void)?
    var registerCompletion: ((Bool, String?) -> Void)?
    
    var isEnrollment: Bool {
        enrollmentInput != nil
    }
    
    var isActivateAccount: Bool {
        activateAccountInput != nil
    }
    
    init(enrollmentInput: EnrollmentInputForm? = nil, activateAccountInput: ActivateAccountModel? = nil, transactionId: String, completion: @escaping () -> Void) {
        self.enrollmentInput = enrollmentInput
        self.activateAccountInput = activateAccountInput
        self.transactionId = transactionId
        self.completion = completion
    }
    
    public init(registerPhoneInput: RegisterPhoneModel, transactionId: String, completion: ((Bool, String?) -> Void)?) {
        self.registerPhoneInput = registerPhoneInput
        self.transactionId = transactionId
        self.registerCompletion = completion
    }
}

public struct VerificationScreen: View {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.appConfig) var appConfig
    @Environment(\.snackbar) var snackbar
    @Environment(\.dismiss) var dismiss
    
    var typeModel: VerificationTypeModel
    
    @State private var verificationCode: String = ""
    @State private var verificationCodeError: String?
    @State private var ctaLoading: Bool = false
    @State private var transactionId: String?
    @State private var verificationText: LocalizedStringResource
    
    @State private var timeRemaining = 60
    @State private var isCountingDown = false
    @State private var resendLoading = false
    
    var isEnabled: Bool {
        !verificationCode.isEmpty && verificationCode.count == 6
    }
    
    public init(type: VerificationTypeModel) {
        self.typeModel = type
        self.verificationText = .Enrollment.enrollmentVerificaitonCodeCtaVerify
    }
    
    var title: String {
        if typeModel.enrollmentInput != nil || typeModel.registerPhoneInput != nil {
            return LocalizedStringResource.Enrollment.enrollmentVerificaitonCodeTitle.toString()
        } else if typeModel.activateAccountInput != nil {
            return LocalizedStringResource.Enrollment.enrollmentVerifyMobilePhone.toString()
        }
        return ""
    }
    
    var transactionIdString: String {
        transactionId ?? typeModel.transactionId
    }
    
    private func validateVerificationCode(_ value: String) {
        verificationCodeError = value.isBlank() || value.count != 6 ? LocalizedStringResource.ResetPassword.otpcodeErrorInputVerificationCode.toString() : nil
    }
    
    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            VStack(alignment: .leading, spacing: 0) {
                VStack(alignment: .leading, space: .spaceMedium) {
                    Text(.Enrollment.enrollmentVerificaitonCodeSubtitle)
                        .textStyle(.labelExtraSmall)
                    TextInput(.Enrollment.enrollmentVerificaitonCodeInput, text: $verificationCode, errorMessage: verificationCodeError)
                        .overlay(alignment: .trailing) {
                            SecondaryButton(isCountingDown ? .Enrollment.enrollmentVerificaitonCodeResendCountdown(timeRemaining) : .Enrollment.enrollmentVerificaitonCodeResend, type: .small) {
                                    resend()
                                }
                            .background(.theme.background.content)
                            .disabled(isCountingDown || resendLoading)
                        }
                        .onChange(of: verificationCode) { _, newValue in
                            validateVerificationCode(newValue)
                        }
                    PrimaryButton(verificationText, type: .large, isLoading: ctaLoading){
                        submit()
                    }
                    .disabled(!isEnabled)
                    .padding(.bottom, .space.xLarge)
                }
            }
            .background(.theme.background.content)
            
            VStack(alignment: .leading, spacing: 0) {
                Text(LocalizedStringResource.NeedHelp.needMoreHelpText)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                CustomerSupportLinListItem()
                    .accessibilityIdentifier("helpButton")
                Spacer()
            }
            .padding(.vertical, .space.demiXLarge)
            .background(.theme.background.base)
            
            Spacer()
        }
        .appMargin()
        .scaffold(largeTitle: title)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(.theme.background.base)
        .task {
            startCountdown(from: 60)
        }
        .onChange(of: authEnvironment.isProfileDataReceived) { _, newValue in
            if typeModel.enrollmentInput != nil, newValue == true {
                ctaLoading = false
            }
        }
    }
    
    func submit() {
        guard isEnabled else { return }
        Task {
            ctaLoading = true
            await handleError {
                if let enrollmentInput: EnrollmentInputForm = typeModel.enrollmentInput {
                    try await authEnvironment.enrollGuest(input: enrollmentInput, transactionId: transactionIdString, otp: verificationCode)
                    verificationText = LocalizedStringResource.Enrollment.enrollmentNowJoining
                    typeModel.completion?()
                } else if let activeAccountForm: ActivateAccountModel = typeModel.activateAccountInput {
                    try await authEnvironment.activateCustomer(with: activeAccountForm, otpCode: verificationCode, transactionId: transactionIdString)
                    typeModel.completion?()
                } else if let registerPhoneInput = typeModel.registerPhoneInput, !transactionIdString.isEmpty {
                    try await authEnvironment.registerPhone(with: registerPhoneInput, otpCode: verificationCode, transactionId: transactionIdString)
                    typeModel.registerCompletion?(true, nil)
                    dismiss()
                }
            }
            if typeModel.enrollmentInput == nil {
                ctaLoading = false
            }
        }
    }
    
    @MainActor
    func handleError(completion: () async throws -> Void) async {
        do {
            try await completion()
        } catch UXLError.badServer(let message) {
            showError(message)
        } catch UXLError.httpStatus(let code, let message) {
            if (code == "consumers.apicommon.rsa.401") {
                showError(LocalizedStringResource.NeedHelp.otpRsa401ErrorMessage.toString())
            } else {
                showError(message)
            }
        } catch {
            showError(nil)
        }
    }
    
    func resend() {
        Task {
            resendLoading = true
            var transactionId: String = ""
            await handleError {
                if let enrollmentInput: EnrollmentInputForm = typeModel.enrollmentInput {
                    transactionId = try await authEnvironment.requestOTPforPhoneNumber(
                        phoneNumber: enrollmentInput.completePhoneNumber,
                        emailAddress: enrollmentInput.emailAddress.nilIfBlank()
                    )
                } else if let activeAccountForm: ActivateAccountModel = typeModel.activateAccountInput {
                    transactionId = try await authEnvironment.requestOTPforPhoneNumber(
                        phoneNumber: activeAccountForm.phone.formattedStringForCNPhone,
                        emailAddress: nil,
                        checkAccountAssociation: false
                    )
                } else if let registerPhoneInput = typeModel.registerPhoneInput {
                    transactionId = try await authEnvironment.requestOTPforPhoneNumber(
                        phoneNumber: registerPhoneInput.phone.formattedStringForCNPhone,
                        emailAddress: nil,
                        checkAccountAssociation: true
                    )
                }
                self.transactionId = transactionId
                startCountdown(from: 60)
            }
            resendLoading = false
        }
    }
    
    func startCountdown(from start: Int) {
        isCountingDown = true
        timeRemaining = start
        Task {
            while timeRemaining > 0 {
                try? await Task.sleep(for: .seconds(1))
                timeRemaining -= 1
            }
            isCountingDown = false
        }
    }
    
    func showError(_ message: String?) {
        if let _ = typeModel.registerPhoneInput {
            dismiss()
            typeModel.registerCompletion?(false, message)
        } else {
            ctaLoading = false
            snackbar.show(message: message?.nilIfBlank() ?? LocalizedStringResource.Enrollment.enrollmentJoinApiError.toString(), icon: Icon.system(type: .alert), style: .error, duration: .interactive, actions: [.dismiss])
        }
    }
}

#Preview(traits: .chinese) {
    @Previewable @State var showModal: Bool = true
    BonvoyNavigationStack {
        VStack {
            Button("Show Enrollment Form") { showModal.toggle() }
        }
        .sheet(isPresented: $showModal) {
            NavigationStack {
                VerificationScreen(
                    type:.init(
                        enrollmentInput: .init(),
                        transactionId: "",
                        completion: {}
                    ))
            }
        }
    }
    .snackbarContainer()
}

#Preview(traits: .chinese) {
    NavigationStack {
        VerificationScreen(
            type: .init(
                activateAccountInput: .init(
                    memberNumber: "",
                    firstName: "",
                    lastName: "",
                    country: "",
                    postCode: nil),
                transactionId: "",
                completion: {
                    
                }))
    }
}
