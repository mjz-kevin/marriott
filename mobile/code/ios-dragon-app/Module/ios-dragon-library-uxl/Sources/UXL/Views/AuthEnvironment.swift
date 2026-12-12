//
//  AuthEnvironment.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 1/24/25.
//
import SwiftUI
import CommonUI
import Common
@preconcurrency import Combine
import Apollo
import OSLog

struct AuthConstants {
    static let activeAccountSource: String = "MRIS"
    static let phoneType: String = "MT"
    static let signInResponseType: String = "code"
    static let signInGrantType: String = "authorization_code"
}

public enum AuthState: Sendable {
    case unknown
    case loggedOut
    case authenticating
    case loggedIn(any GuestData)
}


public enum ElevatedTokenError: Error {
    case userCancelled
}

public protocol AuthAwareObserver {    
    nonisolated func observeAuthState(_ stream: some AsyncSequence<AuthState, Never>) async
}

@Observable
@MainActor
class AuthViewHandler: Identifiable {
    let id: UUID = .init()
    
    var activeDestination: AuthDestination? {
        didSet {
            navigationControl.popToRoot()
        }
    }
    
    var navigationControl: BonvoyNavigationControl = .init()
}

@Observable
@MainActor
public final class AuthEnvironment: @unchecked Sendable {
    let authServices: GuestAuthProvider
    let fetcher: FetcherAsync
    let credentialManager: CredentialManager
    let authStack: Stack<AuthViewHandler>
    
    let rootAuthHandler: AuthViewHandler
    var currentAuthHandler: AuthViewHandler?
    @MainActor
    var userInformationError: String?
    @ObservationIgnored
    var isProfileDataReceived: Bool = false
    
    var authContinuation: CheckedContinuation<Void, any Error>?
    
    public private(set) var showEnrollmentNotifications: Bool = false
    
    @MainActor
    public private(set) var guestDataState: GuestDataState = .unknown {
        didSet {
            switch guestDataState {
                case .unknown:
                    authState = .unknown
                case .signedOut:
                    authState = .loggedOut
                case .enrolling, .authenticating:
                    authState = .authenticating
                case .signedIn(let guest):
                    authState = .loggedIn(guest)
                case .otpRequired(let alternateCustomerId, let securedCode, let emailAddress, let phoneNumber, let mfaOptions, let sessionId):
                    navigationControl.push(SignInNavOptions.otpRequired(alternateCustomerId: alternateCustomerId, securedCode: securedCode, emailAddress: emailAddress ?? "", phoneNumbers: [phoneNumber].compactMap({ $0 }) , mfaOptions: mfaOptions, sessionId: sessionId))
                case .passwordChangeRequired(let altCustomerId, let otpRequired, let sessionId):
                    UXLUtility.log("Password Change Required for: \(altCustomerId) OTPRequired: \(otpRequired)")
                    navigationControl.push(SignInNavOptions.changePassword(token: sessionId))
            }
        }
    }
    
    var isLoginModalPresented: Bool {
        rootAuthHandler.activeDestination == .signIn ||
        currentAuthHandler?.activeDestination == .signIn
    }

    fileprivate func resumeAuthContinuation(throwing error: (any Error)? = nil) {
        guard let continuation = authContinuation else { return }
        authContinuation = nil
        if let error {
            continuation.resume(throwing: error)
        } else {
            continuation.resume()
        }
    }
   
    @MainActor
    public var altCustomerId: String? {
        switch guestDataState {
        case .signedIn(let guest):
            return guest.altCustomerId
        default:
            return nil
        }
    }
    
    public func enrollmentNotificationsDisplayed() {
        showEnrollmentNotifications = false
    }
    
    public func onUserInformation(received: Bool, message: String?) async {
        if received {
            rootAuthHandler.activeDestination = nil
            currentAuthHandler?.activeDestination = nil
            isProfileDataReceived = true
        } else {
            if isLoginModalPresented {
                self.userInformationError = message
            } else {
                try? await signOut()
            }
        }
    }
    
    @ObservationIgnored
    @Published private var authState: AuthState = .unknown
    
    public var authStateStream: some AsyncSequence<AuthState, Never> {
        $authState.values
    }
    
    @MainActor
    public func register(module: sending any AuthAwareObserver) async {
        await module.observeAuthState(authStateStream)
    }

    var navigationControl: BonvoyNavigationControl {
        if let currentAuthHandler {
            return currentAuthHandler.navigationControl
        } else {
            return rootAuthHandler.navigationControl
        }
    }
    
    var navigationControlBinding: Binding<BonvoyNavigationControl> {
        Binding(
            get: { self.navigationControl },
            set: {
                if let currentAuthHandler = self.currentAuthHandler {
                    currentAuthHandler.navigationControl = $0
                } else {
                    self.rootAuthHandler.navigationControl = $0
                }
            }
        )
    }
    
    public init(fetcher: FetcherAsync, credentialManager: CredentialManagerActor) {
        /// Temporary fix to just make queries.
        self.fetcher = fetcher
        self.authServices = fetcher as! GuestAuthProvider
        self.credentialManager = credentialManager
        self.authStack = .init()
        
        self.rootAuthHandler = AuthViewHandler()
        
        Task {
            await checkStoredCredentials()
        }
    }

    
    /// Check stored credentials and update auth state accordingly
    @MainActor
    public func checkStoredCredentials() async {
        if let codable = try? await credentialManager.getCredentialCodable() {
            guestDataState = .signedIn(guest: codable)
        } else {
            guestDataState = .signedOut
        }
    }

    @MainActor
    func popAuthContainer() async {
        UXLUtility.log("Popping Auth Handler")
        _ = await authStack.pop()
        currentAuthHandler = await authStack.current()
        if currentAuthHandler != nil { UXLUtility.log("Have another container") }
        
        UXLUtility.log("Auth Stack: \(await authStack.count)")
    }
    
    @MainActor
    public func updateSecuredCode(_ securedCode: String?) async {
        guard let securedCode: String, !securedCode.isBlank() else { return }
        try? await credentialManager.updateCredential(securedCode: securedCode)
    }
    
    func createAuthHandler() async -> AuthViewHandler {
        /// Comment out this line to fix issue with login sheet, eg:
        /// 1. deeplink to hoteldetail screen with unsingedIn state
        /// 2. try to add the hotel to whish list, the login sheet is presented
        /// 3. the whole hoteldetail will be dismissed when the login button is clicked. This is not correct.
//        if let currentAuthHandler { return currentAuthHandler }
        
        UXLUtility.log("Creating Auth Handler")
        let authHandler = AuthViewHandler()
        await authStack.push(authHandler)
        currentAuthHandler = authHandler
        return authHandler
    }
    

    func login(userName: String, password: String) async throws {
        let previousGuestDataState = guestDataState
        guestDataState = .authenticating
        do {
            let signInResult = try await authServices.guestSignIn(userName: userName, password: password)
            
            switch signInResult {
            case .authenticatedUser(let guest):
                guestDataState = .signedIn(guest: guest)
            case .otpRequired(let alternateCustomerId, let password, let emailAddress, let phoneNumber, let mfaOptions, let sessionId):
                guestDataState = .otpRequired(alternateCustomerId: alternateCustomerId, securedCode: password, emailAddress: emailAddress, phoneNumber: phoneNumber, mfaOptions: mfaOptions, sessionId: sessionId)
            case .forcePasswordChange(let alternateCustomerId, let otpRequired, let sessionId):
                guestDataState = .passwordChangeRequired(alternateCustomerId: alternateCustomerId, otpRequired: otpRequired, sessionId: sessionId)
            case .failed(let error):
                guestDataState = previousGuestDataState
                if let error {
                    throw error
                }
            }
        } catch {
            guestDataState = previousGuestDataState
            throw error
        }
    }
    
    func challengeMFA(sessionId: String, alternateCustomerId: String, securedCode: String?, mfaOption: String, emailAddress: String?, phoneNumber: String?, locale: String = "en-US", isResendOtp: Bool = false) async throws {
        let result = try await authServices.requestChallengeMFA(sessionId: sessionId,
                                                                alternateCustomerId: alternateCustomerId,
                                                                mfaOption: mfaOption,
                                                                emailAddress: emailAddress,
                                                                phoneNumber: phoneNumber,
                                                                locale: locale,
                                                                isElevateToken: true,
                                                                isResendOtp: isResendOtp)
        let confirmType: MFAConfirmType = mfaOption.contains("SMS") ? .sms : .email
        navigationControl.push(SignInNavOptions.verifyMFA(sessionId: result, securedCode: securedCode, type: confirmType))
    }
    
    @MainActor
    func confirmIdentity(with otpValue: String, securedCode: String?, sessionId: String) async throws {
        UXLUtility.log("Confirm Identity")
        let result = try await authServices.guestSignInAdaptive(otpValue: otpValue,
                                                                securedCode: securedCode,
                                                                sessionId: sessionId)
        UXLUtility.log("What's going on.")
        if case .authenticatedUser(let guest) = result {
            UXLUtility.log("Have value")
            guestDataState = .signedIn(guest: guest)
            self.resumeAuthContinuation()
            
            (self.currentAuthHandler ?? self.rootAuthHandler).activeDestination = nil
        } else {
            UXLUtility.log("NO Credential Received", .error)
            throw AuthError.noCredential
        }
    }
    
    func resetCustomerPassword(username: String, givenName: String, surname: String, country: String, postalCode: String? = nil) async throws -> ResetPasswordModel {
        let postalCodeNullable: GraphQLNullable<String> = .some("12345")
        let otpPreferenceNullable: GraphQLNullable<GraphQLEnum<UXLGraph.OtpPreference>> = .none
        let input = UXLGraph.ResetCustomerPasswordInput(username: username,
                                                        givenName: givenName,
                                                        surname: surname,
                                                        country: country,
                                                        postalCode: postalCodeNullable,
                                                        otpPreference: otpPreferenceNullable)
        
        let mutation = UXLGraph.IOSChinaResetCustomerPasswordMutation(input: input)
        
        let result = try await fetcher.perform(mutation: mutation)
        
        guard let response = result.data?.resetCustomerPassword else {
            if let error = result.errors?.first?.message {
                throw UXLError.badServer(error)
            }
            throw UXLError.badServer(LocalizedStringResource.ResetPassword.serverError.toString())
        }
        
        let status = response.status?.first??.asResponseStatus
        guard let status = status, status.isSuccess else {
            throw UXLError.httpStatus(code: status?.code, message: status?.displayedMessage)
        }

        return ResetPasswordModel(username: username,
                                  firstName: givenName,
                                  lastName: surname,
                                  country: country,
                                  token: response.token ?? "",
                                  transactionId: response.transactionId ?? "",
                                  email: response.email ?? "",
                                  isEmailExists: response.isEmailExists ?? false)
      
      
    }
    
    func lookupCustomerProfile(email: String, firstName: String, lastName: String, country: String) async throws {
        let sendEmailCodeNullable: GraphQLNullable<Bool> = .some(true)
        let input = UXLGraph.LookupCustomerProfilesInput(email: email,
                                                         firstName: firstName,
                                                         lastName: lastName,
                                                         country: country,
                                                         sendEmail: sendEmailCodeNullable)
        let query = UXLGraph.IOSChinaLookupCustomerQuery(input: input)
        let result = try await fetcher.fetch(query: query, cachePolicy: .networkOnly, requestConfiguration: nil)
        
        guard let response = result.data?.lookupCustomerProfiles else {
            if let error = result.errors?.first?.message {
                throw UXLError.badServer(error)
            }
            throw UXLError.badServer(LocalizedStringResource.ResetPassword.serverError.toString())
        }
        
        let status = response.asResponseStatus
        guard let status = status, status.isSuccess else {
            throw UXLError.httpStatus(code: status?.code, message: status?.displayedMessage)
        }
    }
    
    func completeResetCustomerPassword(otpCode: String, token: String, transactionId: String, newPassword: String) async throws -> String {
        let otpCodeNullable: GraphQLNullable<String> = .some(otpCode)
        let tokenCodeNullable: GraphQLNullable<String> = .some(token)
        let transactionIdCodeNullable: GraphQLNullable<String> = .some(transactionId)
        let input = UXLGraph.CompleteCustomerPasswordResetInput(
            token: tokenCodeNullable,
            newPassword: newPassword,
            transactionId: transactionIdCodeNullable,
            otp: otpCodeNullable
        )
        let mutation = UXLGraph.IOSChinaCompleteCustomerPasswordResetMutation(input: input)
        let result = try await fetcher.perform(mutation: mutation)
        
        guard let response = result.data?.completeCustomerPasswordReset else {
            if let error = result.errors?.first?.message {
                throw UXLError.badServer(error)
            }
            throw UXLError.badServer(LocalizedStringResource.ResetPassword.serverError.toString())
        }
        
        let status = response.status?.first??.asResponseStatus
        guard let status = status, status.isSuccess else {
            throw UXLError.httpStatus(code: status?.code, message: status?.displayedMessage)
        }
       
        let email = response.email ?? ""
        return email
    }
    
    func fetchCustomerActivationReadiness(memberNumber: String, firstName: String, lastName: String, countryCode: String) async throws -> ActivateAccountModel {
        let postCodeNullable: GraphQLNullable<String> = .some("")
        let input = UXLGraph.CustomerActivationReadinessInput(
                activationSource: AuthConstants.activeAccountSource,
                username: memberNumber,
                givenName: firstName,
                surname: lastName,
                country: countryCode,
                postalCode: postCodeNullable)
        let query = UXLGraph.IOSChinaCustomerActivationReadinessQuery(customerActivationReadinessInput: input)
        let result = try await fetcher.fetch(query: query, cachePolicy: .networkOnly, requestConfiguration: nil)
        
        guard let response = result.data?.customerActivationReadiness else {
            if let error = result.errors?.first?.message {
                throw UXLError.badServer(error)
            }
            throw UXLError.badServer(LocalizedStringResource.ResetPassword.serverError.toString())
        }
        
        let status = response.status?.first
        guard let status = status, status?.isSuccess ?? false else {
            if let code: String = status??.code {
                if code == "PROFILE_ALREADY_ACTIVATED_ERROR" {
                    throw UXLError.needLogin(status??.displayedMessage ?? "")
                } else if code == "INVALID_ACCOUNT_ID_ERROR" {
                    throw UXLError.invalidNumber(status??.displayedMessage ?? "")
                }
            }
            throw UXLError.httpStatus(code: status??.code ?? "", message: status??.displayedMessage ?? "")
        }
        
        let email: String = response.email ?? ""
        let phone: String = response.number ?? ""
        
        return ActivateAccountModel(
            memberNumber: memberNumber,
            firstName: firstName,
            lastName: lastName,
            country: countryCode,
            email: email,
            phone: phone,
            postCode: "")
    }
    
    func activateCustomer(with model: ActivateAccountModel, otpCode: String? = nil, transactionId: String? = nil) async throws {
        guard let password = model.password, !password.isEmpty else { return }
        let postcode: GraphQLNullable = model.postCode == nil ? .none : .some(model.postCode ?? "")
        let input: UXLGraph.ActivateCustomerInput
        if model.isActiveThroughPhone {
            let isEmailNotEmpty: Bool = !model.email.isEmpty
            let email: GraphQLNullable = isEmailNotEmpty ? .some(UXLGraph.CustomerEmailAddressInput(address: .some(model.email), primary: .some(true))) : .none
            let phone: GraphQLNullable = .some(UXLGraph.CustomerPhoneInput(country: .some(UXLGraph.LookupInput(code: model.country)), number: .some(model.phone), type: .some(UXLGraph.LookupInput(code: AuthConstants.phoneType))))
            input = UXLGraph.ActivateCustomerInput(
                    rewardsNumber: model.memberNumber,
                    activationSource: .some(AuthConstants.activeAccountSource),
                    givenName: model.firstName,
                    surname: model.lastName,
                    emailAddress: email,
                    phone: phone,
                    countryCode:  model.country,
                    postalCode: postcode,
                    password: password,
                    sendEnrollmentEmail: .some(isEmailNotEmpty),
                    otpValidationInput: .some(UXLGraph.OtpValidationInput(transactionId: transactionId ?? "", oneTimePassword: otpCode ?? "")))
        } else {
            input = UXLGraph.ActivateCustomerInput(
                    rewardsNumber: model.memberNumber,
                    activationSource: .some(AuthConstants.activeAccountSource),
                    givenName: model.firstName,
                    surname: model.lastName,
                    emailAddress: .some(UXLGraph.CustomerEmailAddressInput(address: .some(model.email), primary: .some(true))),
                    countryCode:  model.country,
                    postalCode: postcode,
                    password: password)
        }
        
        let mutation = UXLGraph.IOSChinaActivateCustomerMutation(activateCustomerInput: input)
        let result = try await fetcher.perform(mutation: mutation)
        
        guard let response = result.data?.activateCustomer else {
            if let error = result.errors?.first?.message {
                throw UXLError.badServer(error)
            }
            throw UXLError.badServer(LocalizedStringResource.ResetPassword.serverError.toString())
        }
        
        let status = response.status?.first??.asResponseStatus
        guard let status = status, status.isSuccess else {
            throw UXLError.httpStatus(code: status?.code ?? "", message: status?.displayedMessage ?? "")
        }
    }
    
    func registerPhone(with model: RegisterPhoneModel, otpCode: String? = nil, transactionId: String? = nil) async throws {
        guard !model.phone.isEmpty || !model.rewardsNumber.isEmpty else { return }
        guard let otpCode, let transactionId, !otpCode.isEmpty && !transactionId.isEmpty else { return }
        
        let input: UXLGraph.RegisterMobilePhoneInput = .init(
            phoneNumber: model.phone,
            transactionId: transactionId,
            rewardsNumber: model.rewardsNumber,
            oneTimePassword: otpCode)
        
        let mutation = UXLGraph.IOSChinaRegisterMobilePhoneMutation(input: input)
        let result = try await fetcher.perform(mutation: mutation)
        
        guard let response = result.data?.registerMobilePhone else {
            if let error = result.errors?.first?.message {
                throw UXLError.badServer(error)
            }
            throw UXLError.badServer(LocalizedStringResource.ResetPassword.serverError.toString())
        }
        
        let status = response.status?.first??.asResponseStatus
        guard let status = status, status.isSuccess else {
            throw UXLError.httpStatus(code: status?.code ?? "", message: status?.displayedMessage ?? "")
        }
    }
    
    public func requestOTPforPhoneNumber(phoneNumber: String, emailAddress: String?, checkAccountAssociation: Bool = true) async throws -> String {
        let inputEmailAddress = GraphQLNullable.from(emailAddress)
        let queryInput = UXLGraph.GenerateAccountOneTimePasswordInput(phoneNumber: phoneNumber,
                                                                      emailAddress: inputEmailAddress,
                                                                      checkAccountAssociation: GraphQLNullable(booleanLiteral: checkAccountAssociation))
        let query = UXLGraph.IOSChinaGenerateAccountOTPQuery(input: queryInput)
        let result = try await fetcher.fetch(query: query, cachePolicy: .networkOnly, requestConfiguration: nil)
        
        if let responseStatus = result.data?.generateAccountOneTimePassword?.asResponseStatus,
            let httpStatus = responseStatus.httpStatus, httpStatus >= 400 {
            throw UXLError.httpStatus(code: responseStatus.displayedCode,
                                      message: responseStatus.displayedMessage)
        }
        
        if let transactionId = result.data?.generateAccountOneTimePassword?.asGenerateAccountOneTimePasswordSuccessResponse?.transactionId {
            return transactionId
        } else {
            throw UXLError.unknown
        }
    }
    
    func enrollGuest(input: EnrollmentInputForm, transactionId: String, otp: String) async throws {
        let enrollmentInput: EnrollmentInformation = .init(givenName: input.givenName,
                                                           surname: input.surname,
                                                           emailAddress: input.emailAddress,
                                                           password: input.password,
                                                           phoneCountry: "CN",
                                                           phoneNumber: input.phoneNumberWithoutPrefix,
                                                           phoneType: input.phoneType,
                                                           addressType: .home,
                                                           adressCountry: "CN",
                                                           addressPostalCode: nil,
                                                           transliteratedGivenName: input.transliteratedGivenName,
                                                           transliteratedSurname: input.transliteratedSurname,
                                                           consentSubscriptionsOffer: input.consentReceiveInfo,
                                                           consentSubscriptions3rdParty: input.consentShareInfo,
                                                           consentTermsConditions: input.consentTermsConditions,
                                                           consentCrossBorderDataTransfer: input.consentCrossBorderDataTransfer,
                                                           consentSensitiveConsentUsage: input.consentSensitiveConsentUsage,
                                                           consentPersonalizedInfoExport: input.consentPersonalizedInfoExport
        )
        
        let result = try await authServices.guestNewEnrollment(enrollmentInfo: enrollmentInput, transactionId: transactionId, otp: otp)
        showEnrollmentNotifications = true
        UXLUtility.log("Enrollment success: \(result)")
    }
    
    public func transliterate(_ values: [String]) async throws -> [String] {
        return try await authServices.transliterate(sourceText: values, language: .chinese)
    }
    
    public func completeChangePassword(token: String, newPassword: String, enableFaceID: Bool) async throws {
        
    }
    
    public func highRiskTransaction(errorData: ElevatedTokenErrorData, continuation: CheckedContinuation<Void, any Error>) async throws {
        resumeAuthContinuation(throwing: ElevatedTokenError.userCancelled)
        self.authContinuation = continuation
        
        if let currentAuthHandler, altCustomerId == nil {
            currentAuthHandler.activeDestination = .elevatedTokenError(errorData: errorData)
        } else {
            rootAuthHandler.activeDestination = .elevatedTokenError(errorData: errorData)
        }
    }
    
    public func getCredentialMemberName() async throws -> String? {
        try await credentialManager.getCredentialMemberName()
    }
    
    public func getCredentialSecuredCode() async throws -> String? {
        try await credentialManager.getCredentialSecuredCode()
    }
    
    public func getAccessToken() async throws -> String? {
        try await credentialManager.getAccessToken()
    }
    
    @MainActor
    public func signOut() async throws {
        await credentialManager.clearCredential()
        withAnimation {
            triggerSignOut()
        }
    }
    
    public func triggerSignOut() {
        self.isProfileDataReceived = false
        self.guestDataState = .signedOut
        authContinuation = nil
    }
    
    @MainActor
    public func launchSignIn() {
        if let currentAuthHandler {
            currentAuthHandler.activeDestination = .signIn
        } else {
            rootAuthHandler.activeDestination = .signIn
        }
    }
    
    @MainActor
    public func launchEnrollment(guestProfile: GuestProfile? = nil) {
        if let currentAuthHandler {
            currentAuthHandler.activeDestination = .enrollment(guestProfile: guestProfile)
        } else {
            rootAuthHandler.activeDestination = .enrollment(guestProfile: guestProfile)
        }
    }
    
    /// Dismisses the current auth sheet, then presents a different auth destination (sign-in ↔ enrollment switch).
    @MainActor
    func switchAuthPresentation(to destination: AuthDestination) {
        let handler = currentAuthHandler ?? rootAuthHandler
        handler.activeDestination = nil
        DispatchQueue.main.async {
            handler.activeDestination = destination
        }
    }
    
    @MainActor
    public func dismissAuthView() {
        DispatchQueue.main.asyncAfter(deadline: .now() + 3) {
            self.rootAuthHandler.activeDestination = nil
        }
    }
    
    func firstCopyService() throws -> EnrollmentFirstCopyService {
        EnrollmentFirstCopyImplService(restSync: fetcher)
    }
    
    func registerFirstCopy(with input: EnrollmentInputForm) -> AsyncThrowingStream<FirstCopyResponseModel, any Error> {
        do {
            let service = try firstCopyService()
            return service.firstCopyEnrollment(with: input)
        } catch {
            return AsyncThrowingStream { continuation in
                continuation.finish(throwing: error)
            }
        }
    }
}

enum AuthDestination {
    case signIn
    case enrollment(guestProfile: GuestProfile?)
    case elevatedTokenError(errorData: ElevatedTokenErrorData)
}

extension AuthDestination: NavigationDestination {
    var view: some View {
        switch self {
        case .signIn:
            SignInScreen()
        case .enrollment(let guestProfile):
            EnrollmentScreen(guestProfile: guestProfile)
        case .elevatedTokenError(let errorData):
            // TODO: Replace with proper ElevatedTokenMFAScreen
            VStack(spacing: .space.large) {
                Text("Elevated Authentication Required")
                    .textStyle(.titleSmall)
                if let email = errorData.emailAddress {
                    Text("Email: \(email.maskedEmail(showingFirst: 2))")
                }
                if let phone = errorData.displayPhoneNumber {
                    Text("Phone: \(phone)")
                }
                Text("MFA Options: \(errorData.mfaOptions.joined(separator: ", "))")
                    .textStyle(.bodySmall)
            }
            .padding(.space.large)
            
        }

    }
}

private let authLogger = Logger(subsystem: "com.marriott.dragon", category: "AuthEnvironment")

/// A view wrapper that manages its own AuthViewHandler for layered modal presentations.
/// This ensures each modal layer (sheet/fullScreenCover) has its own authentication flow
/// without interfering with parent or child layers.
@MainActor
public struct AuthLayerView<Content: View>: View {
    let authEnvironment: AuthEnvironment
    let content: () -> Content

    @State private var createdHandler: Bool = false
    @State private var layerHandler: AuthViewHandler?

    public init(authEnvironment: AuthEnvironment, @ViewBuilder content: @escaping () -> Content) {
        self.authEnvironment = authEnvironment
        self.content = content
    }

    public var body: some View {
        VStack {
            if let layerHandler {
                @Bindable var handler = layerHandler
                content()
                    .environment(\.authEnvironment, authEnvironment)
                    .sheet(item: $handler.activeDestination) { dest in
                        AuthorizationScreen(firstScreen: dest)
                            .snackbarContainer()
                    }
            }
        }
        .task {
            guard !createdHandler else { return }
            self.createdHandler = true
            // Create and register this layer's handler
            layerHandler = await authEnvironment.createAuthHandler()
        }
    }
}

public extension View {
    @MainActor
    func authEnvironment(_ authEnvironment: AuthEnvironment, caller: StaticString = #fileID, line: Int = #line) -> some View {
        if let err = AuthEnvironmentRegistry.shared.install(environment: authEnvironment, caller: caller) {
            authLogger.warning("\(err.description, privacy: .public) at line \(line)")
        }

        // Root level captures the initial handler and only watches that handler's destination
        // This prevents duplicate sheet presentations when child layers are stacked
        
        @Bindable var rootHandler = authEnvironment.rootAuthHandler

        return self
            .sheet(item: $rootHandler.activeDestination, onDismiss: {
                authEnvironment.resumeAuthContinuation(throwing: ElevatedTokenError.userCancelled)
            }) { dest in
                AuthorizationScreen(firstScreen: dest)
                    .snackbarContainer()
            }
            .environment(\.authEnvironment, authEnvironment)
    }

    @MainActor
    func sheetWithAuth<Item: Identifiable>(
        item: Binding<Item?>,
        environment authEnvironment: AuthEnvironment,
        onDismiss: @MainActor @escaping () -> Void = {},
        content: @MainActor @escaping (Item) -> some View
    ) -> some View {
        // We mirror SwiftUI's sheet(item:) but scope navigation to an AuthViewHandler

        return self.sheet(item: item, onDismiss: {
            // Ensure stack is popped even if dismissed via swipe
            Task {
                await authEnvironment.popAuthContainer()
            }
            onDismiss()
        }, content: { value in
            // Provide the same auth environment and navigation context
            // Each layer gets its own handler managed by AuthLayerView
            AuthLayerView(authEnvironment: authEnvironment) {
                content(value)
            }
        })
    }
    
    @MainActor
    func sheetWithAuth(
        isPresented: Binding<Bool>,
        environment authEnvironment: AuthEnvironment,
        onDismiss: @MainActor @escaping () -> Void = {},
        @ViewBuilder content: @MainActor @escaping () -> some View
    ) -> some View {
        return self.sheet(isPresented: isPresented) {
            Task {
                await authEnvironment.popAuthContainer()
            }
            onDismiss()
        } content: {
            AuthLayerView(authEnvironment: authEnvironment) {
                content()
            }
        }
    }

    @MainActor
    func fullScreenCoverWithAuth<Item: Identifiable>(
        item: Binding<Item?>,
        environment authEnvironment: AuthEnvironment,
        onDismiss: @MainActor @escaping () -> Void = {},
        content: @MainActor @escaping (Item) -> some View
    ) -> some View {
        return self.fullScreenCover(item: item, onDismiss: {
            Task {
                await authEnvironment.popAuthContainer()
            }
            onDismiss()
        }, content: { value in
            AuthLayerView(authEnvironment: authEnvironment) {
                content(value)
            }
        })
    }


    @MainActor
    func fullScreenCoverWithAuth(
        isPresented: Binding<Bool>,
        environment authEnvironment: AuthEnvironment,
        onDismiss: @MainActor @escaping () -> Void = {},
        content: @MainActor @escaping () -> some View
    ) -> some View {
        return self.fullScreenCover(isPresented: isPresented, onDismiss: {
            Task {
                await authEnvironment.popAuthContainer()
            }
            onDismiss()
        }, content: {
            AuthLayerView(authEnvironment: authEnvironment) {
                content()
            }
        })
    }

}

// Create an environment key that
@MainActor
private struct AuthEnvironmentKey: @preconcurrency EnvironmentKey {
    static let defaultValue: AuthEnvironment = .init(fetcher: FetcherDefault(),
                                                     credentialManager: CredentialManagerActor.noStorage)
}

public extension EnvironmentValues {
    var authEnvironment: AuthEnvironment {
        get { self[AuthEnvironmentKey.self] }
        set { self[AuthEnvironmentKey.self] = newValue }
    }
}

struct ResetPasswordModel: Sendable, Hashable {
    let username: String
    let firstName: String
    let lastName: String
    let country: String
    let token: String
    let transactionId: String
    let email: String
    let isEmailExists: Bool
    
    var canGoToNextReset: Bool {
        !token.isEmpty && !transactionId.isEmpty
    }
}

struct ActivateAccountModel: Sendable, Hashable {
    let memberNumber: String
    let firstName: String
    let lastName: String
    let country: String
    var email: String = ""
    var phone: String = ""
    let postCode: String?
    var password: String?
    
    var isActiveThroughPhone: Bool {
        !memberNumber.isEmpty && !firstName.isEmpty && !lastName.isEmpty && !country.isEmpty && !(password?.isEmpty ?? true) && !phone.isEmpty
    }
    
    var isActiveThroughEmail: Bool {
        !memberNumber.isEmpty && !firstName.isEmpty && !lastName.isEmpty && !country.isEmpty && !email.isEmpty && !(password?.isEmpty ?? true)
    }
}

public struct RegisterPhoneModel: Sendable, Hashable {
    let phone: String
    let rewardsNumber: String
    
    public init(phone: String, rewardsNumber: String) {
        self.phone = phone
        self.rewardsNumber = rewardsNumber
    }
}

extension AuthEnvironment {
    /// Binds this AuthEnvironment as the high-risk transaction handler for the operation.
    @MainActor
    public func withHighRiskTransactionHandling<T>(
         _ operation: @Sendable () async throws -> T
    ) async rethrows -> T {
        try await HighRiskTransactionContext.withHandler(self, operation: operation)
    }
}

extension AuthEnvironment: HighRiskTransactionHandler {
    @MainActor
    public func handleElevatedTokenRequired(_ errorData: ElevatedTokenErrorData) async throws {
        do {
            try await withCheckedThrowingContinuation { continuation in
                Task {
                    try await self.highRiskTransaction(errorData: errorData, continuation: continuation)
                }
            }
            
        } catch {
            UXLUtility.log("⚠️ AuthEnvironment: Failed to handle elevated token requirement - \(error)", .error)
            throw error
        }
    }
}
