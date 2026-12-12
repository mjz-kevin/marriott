//
//  SignInScreen.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 12/12/24.
//

import SwiftUI
import Common
import CommonUI
import SafariServices

enum SignInField: Hashable {
    case userName
    case password
}

struct SignInScreen: View {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.snackbar) var snackbar
    @Environment(\.analytics) var analytics
    
    @FocusState private var focus: SignInField?
    @State var storedUserMemberId: String?
    @State var storedUserPassword: String?
    @State var userName: String = ""
    @State var password: String = ""
    @State var userNameErrorMessage: String? 
    @State var passwordErrorMessage: String?
    @State var processing: Bool = false
    @State var showWebView: Bool = false
    @State var animatedShow: Bool = false
    @State var toggleBioMetricID: Bool
    @State private var networkGate = NetworkAvailabilityGate()
    
    @State var topErrorMessage: String = "" {
        didSet {
            processing = false
        }
    }
    
    init() {
        toggleBioMetricID = BiometricStateManager.sharedStateMgr.biometricToggledOn
    }
    
    private func validateUserName(value: String) {
        userNameErrorMessage = value.isBlank() ? LocalizedStringResource.SignIn.loginPageInvalidUsername.toString() : nil
    }
    
    private func validatePassword(value: String) {
        passwordErrorMessage = value.isBlank() ? LocalizedStringResource.SignIn.loginPageInvalidPassword.toString() : nil
    }
    
    private var canShowBiometricView: Bool {
        BiometricStateManager.sharedStateMgr.biometricAbilityEnabled
    }
    
    private var isSubmitEnabled: Bool {
        let enabled: Bool = !userName.isBlank() && (!password.isBlank() || (canShowBiometricView && toggleBioMetricID && !(storedUserPassword?.isBlank() ?? true)))
        if enabled {
            userNameErrorMessage = nil
            passwordErrorMessage = nil
        } else {
            validatePassword(value: password)
            validateUserName(value: userName)
        }
        return enabled
    }
    
    private var signInUserName: String {
        var memberName: String = ""
        if let storedUserMemberId: String, userName == storedUserMemberId.maskedMemberId {
            memberName = storedUserMemberId
        } else {
            memberName = userName.formattedLoginUserName
        }
        return memberName
    }
    
    @MainActor
    private func handleError(completion: () async throws -> Void) async {
        do {
            try await completion()
        } catch let error where error.isNetworkFailure {
            topErrorMessage = LocalizedStringResource.SignIn.loginPoorNetworkError.toString()
        } catch UXLError.httpStatus(let code, let message) {
            if code?.lowercased() == "invalid_password_error" {
                topErrorMessage = message ?? LocalizedStringResource.SignIn.cnLoginPageUsernameOrPasswordError.toString()
            } else if code?.lowercased() == "force.change.password.without.hurdle" || code?.lowercased() == "force.change.password.with.hurdle" {
                topErrorMessage = message ?? LocalizedStringResource.SignIn.forceChangePasswordError.toString()
            } else {
                topErrorMessage = message ?? ""
            }
        } catch UXLError.badServer(let message) {
            topErrorMessage = message
        } catch {
            showError(nil)
        }
    }
    
    private func showError(_ message: String?) {
        processing = false
        let message: String = message ?? LocalizedStringResource.Enrollment.enrollmentJoinApiError.toString()
        snackbar.show(message: message,
                      icon: Icon.system(type: .alert),
                      style: .error,
                      duration: .interactive,
                      actions: [.dismiss])
    }
    
    private func joinMarriottFromHeader() {
        analytics.track(event: UXLAnalytics.SignInModal.joinCTA)
        authEnvironment.switchAuthPresentation(to: .enrollment(guestProfile: nil))
    }
    
    private func joinMarriottHeaderAccessory() -> AnyView {
        AnyView(
            TertiaryButton(
                .SignIn.signInJoinMarriottBonvoyTitle,
                type: .rightIcon(icon: .system(type: .arrow_forward)),
                action: joinMarriottFromHeader
            )
            .accessibilityIdentifier("joinMarriottHeaderCTA")
        )
    }
    
    @MainActor
    private func autoLoginWithBiometric() {
        guard let storedUserMemberId: String,
              let storedUserPassword: String,
              canShowBiometricView && toggleBioMetricID else { return }
        BiometricStateManager.sharedStateMgr.authenticate { success, error in
            Task { @MainActor in
                if success {
                    signIn(userName: storedUserMemberId, password: storedUserPassword)
                }
                if let error = error as? NSError {
                    topErrorMessage = error.localizedDescription
                }
            }
        }
    }

    private func signIn(userName: String, password: String) {
        topErrorMessage = ""
        processing = true
        Task { @MainActor in
            networkGate.requestValidation()
            guard await networkGate.validate() else {
                topErrorMessage = LocalizedStringResource.SignIn.loginOfflineError.toString()
                return
            }

            await handleError {
                try await authEnvironment.login(userName: userName, password: password)
            }
        }
    }
    
    var body: some View {
        
        VStack(spacing: 0) {
            VStack(space: .spaceXLarge) {
                VStack(alignment: .trailing, space: .demiXLarge) {
                    if !topErrorMessage.isEmpty {
                        MessageInline(message: topErrorMessage)
                            .accessibilityIdentifier("topErrorMessage")
                            .onTapGesture {
                                if topErrorMessage == LocalizedStringResource.SignIn.forceChangePasswordError.toString() {
                                    authEnvironment.navigationControl.push(SignInNavOptions.resetPassword)
                                }
                            }
                    }
                    
                    TextInput(.SignIn.signInEmailPlaceholder, text: $userName, errorMessage: userNameErrorMessage)
                        .textContentType(.username)
                        .autocapitalization(.none)
                        .focused($focus, equals: .userName)
                        .onChange(of: userName) { _, newValue in
                            validateUserName(value: newValue)
                        }
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("userNameField")
                    
                    TextInput(.SignIn.signInPasswordPlaceholder, text: $password, isSecured: true, errorMessage: passwordErrorMessage)
                        .textContentType(.password)
                        .focused($focus, equals: .password)
                        .onChange(of: password) { _, newValue in
                            validatePassword(value: newValue)
                        }
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("pwField")
                    
                    TertiaryButtonNavigation(.SignIn.signInForgotPasswordButtonLabel, type: .rightIcon(icon: .system(type: .arrow_forward)), value: SignInNavOptions.resetPassword)
                        .padding(.top, -.space.xLarge)
                        .accessibilityIdentifier("forgotPwButton")
                    
                    if canShowBiometricView {
                        ListSwitch(isOn: $toggleBioMetricID, heading: .ResetPassword.enableFaceIdToggleTitle)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("touchIdToggle")
                    }
                }
            }
            .padding(.bottom, .space.xLarge)
            .background(colorTheme.backgroundColor.contentBackground.colorValue)
            
            VStack {
                HorizontalDivider()
                PrimaryButton(.SignIn.signInButtonLabel, type: .large, isLoading: processing) {
                    analytics.track(event: UXLAnalytics.SignInModal.signInCTA)
                    guard isSubmitEnabled else { return }
                    if canShowBiometricView && toggleBioMetricID {
                        BiometricStateManager.sharedStateMgr.authenticate { success, error in
                            DispatchQueue.main.async {
                                if success {
                                    signIn(userName: signInUserName, password: password)
                                }
                                if let error = error as? NSError {
                                    toggleBioMetricID = false
                                    topErrorMessage = error.localizedDescription
                                }
                            }
                        }
                    } else {
                        signIn(userName: signInUserName, password: password)
                    }
                }
                .padding(.bottom, with: .spaceLarge)
                .padding(.top, with: .spaceMedium)
                .accessibilityIdentifier("signInButton")
            }
            .background(.theme.background.content)
            
            VStack {
                HorizontalDivider()
                NavigationLink(value: SignInNavOptions.activateAccount) {
                    LinkListItem(type: .large,
                                 headline: .NeedHelp.needHelpActivateAccountTitle,
                                 secondary: .NeedHelp.needHelpActivateAccountSubtitle,
                                 noDivider: true)
                    .multilineTextAlignment(.leading)
                }
                .trackInteractionAnalytics(for: .onTap, {
                    UXLAnalytics.SignInModal.activateAccountCTA
                })
                .accessibilityIdentifier("activateAccountCTAButton")
            }
            .background(colorTheme.backgroundColor.contentBackground.colorValue)
            
            VStack {
                NavigationLink(value: SignInNavOptions.helpSigningIn) {
                    LinkListItem(type: .large, headline: .SignIn.signInNeedHelpSigningInTitle)
                }
                .accessibilityIdentifier("needHelpButton")
                
                DataPrivacyCenterLinListItem()
                    .accessibilityIdentifier("privacyStatementButton")
                HorizontalDivider()
            }
            .textStyle(.buttonLarge)
            .tint(colorTheme.textColor.defaultText.colorValue)
        }
        .safeAreaPadding(.horizontal, 32)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .scrollDismissesKeyboard(.interactively)
        .scaffold(
            largeTitle: LocalizedStringResource.SignIn.signInTitle.toString(),
            accessory: joinMarriottHeaderAccessory()
        )
        .background(colorTheme.backgroundColor.baseBackground.colorValue)
        .overlay {
            if processing {
                ProgressView()
                    .tint(.white)
                    .padding()
                    .background {
                        RoundedRectangle(cornerRadius: 10)
                            .fill(Color.black.opacity(0.45))
                    }
            }
        }
        .task {
            if let memberName: String = try? await authEnvironment.getCredentialMemberName() {
                self.storedUserMemberId = memberName
                self.userName = memberName.maskedMemberId
            }
            if let password: String = try? await authEnvironment.getCredentialSecuredCode() {
                self.storedUserPassword = password
            }

            autoLoginWithBiometric()
        }
        .onChange(of: authEnvironment.userInformationError) { _, newValue in
            if let message = newValue?.nilIfBlank() {
                showError(message)
                authEnvironment.userInformationError = nil
            }
        }
        .onChange(of: BiometricStateManager.sharedStateMgr.biometricToggledOn, { _, newValue in
            if newValue {
                topErrorMessage = ""
            }
        })
        .checkBiometric(toggleBioMetricID: $toggleBioMetricID)
        .onDisappear {
            processing = false
        }
        .trackViewAnalytics(for: .onAppear) {
            UXLAnalytics.SignInModal.screenViewed
        }
    }
}

#Preview("Auth Screen Test", traits: .english) {
    @Previewable @Environment(\.authEnvironment) var authEnvironment
    VStack {
        Button {
            authEnvironment.launchSignIn()
        } label: {
            Text("Sign In")
        }
    }
    .authEnvironment(authEnvironment)
    .task {
        authEnvironment.launchSignIn()
    }
}
