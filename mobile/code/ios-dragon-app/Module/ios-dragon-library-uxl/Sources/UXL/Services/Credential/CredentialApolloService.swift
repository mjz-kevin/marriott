//
//  CredentialApolloService.swift
//  UXL
//
//  Created by Bain Kennedy on 1/9/25.
//

import Foundation
import Common

@preconcurrency import Apollo


extension UXLGraph.IOSChinaSignInUserQuery: GuestAuthOperation {}
extension UXLGraph.IOSChinaSignInAdaptiveQuery: GuestAuthOperation {}
extension UXLGraph.IOSChinaEnrollGuestMutation: GuestAuthOperation {}
extension UXLGraph.IOSChinaRefreshAccessTokenQuery: GuestAuthOperation {}
extension UXLGraph.IOSChinaChallengeUserAdaptiveQuery: GuestAuthOperation {}
extension UXLGraph.IOSChinaTransliterateQuery: GuestAuthOperation {}



// MARK: - GuestAuthProvider
extension ApolloGQLService: GuestAuthProvider {
    public func guestSignIn(userName: String, password: String) async throws -> SignInResult {
        let signInInput = UXLGraph.SignInUserInput(userName: userName,
                                                   password: password,
                                                   responseType: AuthConstants.signInResponseType,
                                                   scope: authorizationScope,
                                                   state: authorizationState,
                                                   grantType: AuthConstants.signInGrantType,
                                                   deviceInformation: BaseFoundation.deviceIdentifier)
        
        let signInQuery = UXLGraph.IOSChinaSignInUserQuery(input: signInInput)
        let response = try await apolloClient.fetch(query: signInQuery, cachePolicy: .networkOnly)
        guard let signInResponse = response.data?.signInUser else {
            throw UXLError.badServer(LocalizedStringResource.SignIn.serverError.toString())
        }
        
        if let authenticatedUser = signInResponse.asAuthenticatedUser {
            guard let customerId = authenticatedUser.customerId,
                  let alternateCustomerId = authenticatedUser.alternateCustomerId,
                  let accessToken = authenticatedUser.accessToken,
                  let refreshToken = authenticatedUser.refreshToken,
                  let expiresIn = authenticatedUser.expiresIn else {
                if  let code: String = authenticatedUser.status?.first??.asResponseStatus?.code,
                    let message: String = authenticatedUser.status?.first??.displayedMessage {
                    throw UXLError.httpStatus(code: code, message: message)
                }
                throw UXLError.badServer(LocalizedStringResource.SignIn.serverError.toString())
            }
            
            let credentialCodable = CredentialCodable(
                customerId: customerId,
                alternateCustomerId: alternateCustomerId,
                maskedSecuredCode: password.encryptionSecuredCode,
                accessToken: accessToken,
                refreshToken: refreshToken,
                expireTime: TimeInterval(expiresIn))

            await self.credentialManager.setCredential(credentialCodable)
            
            return .authenticatedUser(credentialCodable)
        } else if let otpRequired = signInResponse.asOneTimePasswordRequiredResponse {
            let mfaOptions = otpRequired.mfaOptions?.compactMap { $0 }
            guard let alternateCustomerId = otpRequired.alternateCustomerId,
                  let mfaOptions = mfaOptions,
                  let sessionId = otpRequired.sessionId
            else {
                throw SignInError.unknown
            }
            
            let emailAddress = otpRequired.emailAddress
            var phoneNumber: String? = nil
            
            if let phones = otpRequired.phones {
                phoneNumber = phones.compactMap { $0?.number?.original }.first
            }
            
            return .otpRequired(alternateCustomerId: alternateCustomerId,
                                securedCode: password,
                                emailAddress: emailAddress,
                                phonesNumber: phoneNumber,
                                mfaOptions: mfaOptions,
                                sessionId: sessionId)
            
        } else if let forcePasswordChangeRequired = signInResponse.asForcePasswordChangeResponse {
            guard let alternateCustomerId = forcePasswordChangeRequired.alternateCustomerId,
                  let sessionId = forcePasswordChangeRequired.sessionId else {
                throw SignInError.unknown
            }
            
            let otpRequired = forcePasswordChangeRequired.otpRequired
            
            return .forcePasswordChange(alternateCustomerId: alternateCustomerId,
                                        otpRequired: otpRequired,
                                        sessionId: sessionId)
        } else {
            // Unimplemented Flow.
            UXLUtility.log("Unimplemented flow.", .error)
            throw SignInError.unknown
        }
    }
    
    public func guestSignInAdaptive(otpValue: String, securedCode: String?, sessionId: String) async throws -> SignInResult {
        let signInAdaptiveInput = UXLGraph.SignInUserAdaptiveInput(
            otpValue: otpValue,
            sessionId: sessionId,
            responseType: "code",
            scope: authorizationScope,
            state: authorizationState,
            grantType: "authorization_code")
        
        let signInAdaptiveQuery = UXLGraph.IOSChinaSignInAdaptiveQuery(input: signInAdaptiveInput)
        let response = try await apolloClient.fetch(query: signInAdaptiveQuery, cachePolicy: .networkOnly)
        
        guard let signInUserAdaptive = response.data?.signInUserAdaptive else {
            UXLUtility.log("No Sign In User Adaptive", .error)
            return .failed(error: nil)
        }
        
        guard let customerId = signInUserAdaptive.customerId,
              let alternateCustomerId = signInUserAdaptive.alternateCustomerId,
              let accessToken = signInUserAdaptive.accessToken,
              let refreshToken = signInUserAdaptive.refreshToken,
              let expiresIn = signInUserAdaptive.expiresIn else {
            UXLUtility.log("Missing Values", .error)
            throw SignInError.unknown
        }
        
        let credentialCodable = CredentialCodable(
            customerId: customerId,
            alternateCustomerId: alternateCustomerId,
            maskedSecuredCode: securedCode?.encryptionSecuredCode,
            accessToken: accessToken,
            refreshToken: refreshToken,
            expireTime: TimeInterval(expiresIn))
                
        await credentialManager.setCredential(credentialCodable)
        return .authenticatedUser(credentialCodable)
    }
    
    public func guestNewEnrollment(enrollmentInfo: EnrollmentInformation, transactionId: String, otp: String) async throws -> CredentialCodable {
        /**
         init(
           enrollmentType: GraphQLNullable<GraphQLEnum<EnrollmentType>> = nil,
           givenName: String,
           surname: String,
           localizedName: GraphQLNullable<CustomerNameInput> = nil,
           localizedLanguage: GraphQLNullable<LookupInput> = nil,
           emailAddress: GraphQLNullable<CustomerEmailAddressInput> = nil,
           phone: GraphQLNullable<CustomerPhoneInput> = nil,
           addresses: GraphQLNullable<[EnrollCustomerAddressInput?]> = nil,
           password: GraphQLNullable<String> = nil,
           communicationPreferences: GraphQLNullable<[EnrollmentCommunicationPreference?]> = nil,
           enrollmentSource: GraphQLNullable<String> = nil,
           currencyCode: GraphQLNullable<String> = nil,
           programs: GraphQLNullable<[EnrollmentRewardsProgramInput?]> = nil,
           sendEnrollmentEmail: GraphQLNullable<Bool> = nil,
           privacyConsents: GraphQLNullable<[EnrollmentPrivacyConsents?]> = nil,
           redirectUri: String,
           scope: String,
           state: String,
           deviceInformation: String,
           orderId: GraphQLNullable<String> = nil,
           startDate: GraphQLNullable<Date> = nil,
           promotionIds: GraphQLNullable<[ID]> = nil,
           otpValidationInput: GraphQLNullable<OtpValidationInput> = nil,
           preferredLanguage: GraphQLNullable<String> = nil
         )
         */
        
        // Hold on localizedName
        // Hold on LocalizedLanguage
        
        let surname = enrollmentInfo.transliteratedSurname?.nilIfBlank() ?? enrollmentInfo.surname
        let givenName = enrollmentInfo.transliteratedGivenName?.nilIfBlank() ?? enrollmentInfo.givenName
        // localized given name and sure name
        let localizedName: GraphQLNullable = .some(UXLGraph.CustomerNameInput(givenName: enrollmentInfo.givenName, surname: enrollmentInfo.surname))
        
        var emailInput: GraphQLNullable<UXLGraph.CustomerEmailAddressInput>
        
        if let emailAddress = enrollmentInfo.emailAddress {
            emailInput = .some(UXLGraph.CustomerEmailAddressInput(
                address: .some(emailAddress),
                primary: .some(true)
            ))
        } else {
            emailInput = .null
        }
        var phoneInput: GraphQLNullable<UXLGraph.CustomerPhoneInput> = .null
        if let phoneNumber = enrollmentInfo.phoneNumber {
            phoneInput = GraphQLNullable.from(UXLGraph.CustomerPhoneInput(country: GraphQLNullable.some(.init(code: "CN")), number: .some(phoneNumber), type: .some(.init(code: enrollmentInfo.phoneType ?? AuthConstants.phoneType))))
        }
        
        let subscriptionsOffer = UXLGraph.EnrollmentCommunicationPreference(type: .some(UXLGraph.LookupInput(code: "subscriptionsOffer")), optIn: .some(enrollmentInfo.consentSubscriptionsOffer))
        let subscriptions3rdParty = UXLGraph.EnrollmentCommunicationPreference(type: .some(UXLGraph.LookupInput(code: "subscriptions3rdParty")), optIn: .some(enrollmentInfo.consentSubscriptions3rdParty))
        let communicationPreferences: GraphQLNullable<[UXLGraph.EnrollmentCommunicationPreference?]> = .some([subscriptionsOffer, subscriptions3rdParty])
        let address: UXLGraph.EnrollCustomerAddressDetailsInput = .init(type: .some(.case(.home)) , country: "CN")
        let customerAddressInput: UXLGraph.EnrollCustomerAddressInput = .init(primary: true, address: .some(address))
//        let privacyConsents = [UXLGraph.EnrollmentPrivacyConsents(optIn: true, code: )]
        let privacyConsents: [UXLGraph.EnrollmentPrivacyConsents] = [
            UXLGraph.EnrollmentPrivacyConsents(
                optIn: .some(
                    enrollmentInfo.consentTermsConditions &&
                    enrollmentInfo.consentCrossBorderDataTransfer &&
                    enrollmentInfo.consentSensitiveConsentUsage &&
                    enrollmentInfo.consentPersonalizedInfoExport
                ),
                code: .some(.case(.coreRequiredConsent))
            )
        ]
        let localizedLanguage = UXLGraph.LookupInput(code: "zh")
        let programs: [UXLGraph.EnrollmentRewardsProgramInput] = [
            .init(code: "HGA", preferred: true)
        ]
        let otpValidationInput = GraphQLNullable.from(UXLGraph.OtpValidationInput(transactionId: transactionId, oneTimePassword: otp))
        
        let enrollmentInput = UXLGraph.EnrollCustomerInlineInput(givenName: givenName,
                                                                 surname: surname,
                                                                 localizedName: localizedName, // add localized name for non-english country person
                                                                 localizedLanguage: .some(localizedLanguage),
                                                                 emailAddress: emailInput,
                                                                 phone: phoneInput,
                                                                 addresses: .some([customerAddressInput]),
                                                                 password: enrollmentInfo.password ?? nil,
                                                                 communicationPreferences: communicationPreferences,
                                                                 enrollmentSource: "MRMB",
                                                                 currencyCode: "HP",
                                                                 programs: .some(programs),
                                                                 sendEnrollmentEmail: .some(false),
                                                                 privacyConsents: .some(privacyConsents),
                                                                 redirectUri: redirectUri,
                                                                 scope: authorizationScope,
                                                                 state: authorizationState,
                                                                 deviceInformation: BaseFoundation.deviceIdentifier,
                                                                 otpValidationInput: otpValidationInput,
                                                                 preferredLanguage: .some("zh")
        )
        
        let mutation = UXLGraph.IOSChinaEnrollGuestMutation(input: enrollmentInput)
        let response = try await apolloClient.perform(mutation: mutation)
        
        guard let signInResult = response.data?.enrollCustomerInline else {
            throw UXLError.unknown
        }
        
        if let responseStatus = response.data?.enrollCustomerInline?.asResponseStatus, let httpStatus = responseStatus.httpStatus, httpStatus >= 400 {
            throw UXLError.httpStatus(code: responseStatus.displayedCode, message: responseStatus.displayedMessage)
        }
        
        let inlineResult = signInResult.asEnrollCustomerInlineSuccessResponse
        guard let customerId = inlineResult?.rewardsNumber,
              let alternateCustomerId = inlineResult?.customer?.id,
              let accessToken = inlineResult?.accessToken,
              let refreshToken = inlineResult?.refreshToken,
              let expiresIn = inlineResult?.expiresIn else {
            throw UXLError.unknown
        }
              
        let expirationTimeInterval = TimeInterval(expiresIn).expiresFromNow()
        let password: String? = enrollmentInfo.password
        let credentialCodable = CredentialCodable(
            customerId: customerId,
            alternateCustomerId: alternateCustomerId,
            maskedSecuredCode: password?.encryptionSecuredCode,
            accessToken: accessToken,
            refreshToken: refreshToken,
            expireTime: expirationTimeInterval
        )
        
        return credentialCodable
    }
    
    public func refreshGuestCredentials(with credential: CredentialCodable) async throws -> CredentialCodable {
        let refreshTokenValue = credential.refreshToken
        let refreshTokenInput = UXLGraph.RefreshAccessTokenInput(grantType: "refresh_token",
                                                                 redirectUri: "https://www.marriott.com",
                                                                 refreshToken: refreshTokenValue)
        let refreshTokenQuery = UXLGraph.IOSChinaRefreshAccessTokenQuery(input: refreshTokenInput)
        let response = try await apolloClient.fetch(query: refreshTokenQuery, cachePolicy: .networkOnly)
        
        guard let refreshToken = response.data?.refreshAccessToken else {
            throw RefreshTokenError.invalid
        }
        
        guard let accessToken = refreshToken.accessToken,
                let expiresIn = refreshToken.expiresIn else {
            throw RefreshTokenError.invalid
        }
        
        let expiresInDateInterval = Date().addingTimeInterval(TimeInterval(expiresIn)).timeIntervalSinceReferenceDate
        let newCredentialCodable = CredentialCodable(
            customerId: credential.customerId,
            alternateCustomerId: credential.alternateCustomerId,
            maskedSecuredCode: credential.maskedSecuredCode,
            accessToken: accessToken,
            refreshToken: refreshTokenValue,
            expireTime: expiresInDateInterval)
        
        return newCredentialCodable
    }
    
    public func requestChallengeMFA(sessionId: String,
                                    alternateCustomerId: String,
                                    mfaOption: String,
                                    emailAddress: String? = nil,
                                    phoneNumber: String? = nil,
                                    locale: String = "en-US",
                                    isElevateToken: Bool = false,
                                    isResendOtp: Bool = false) async throws -> String {
        let emailValue: GraphQLNullable<String>
        let phoneNumberValue: GraphQLNullable<String>
        
        if let emailAddress = emailAddress {
            emailValue = .some(emailAddress)
        } else {
            emailValue = .none
        }
        
        if let phoneNumber = phoneNumber {
            phoneNumberValue = .some(phoneNumber)
        } else {
            phoneNumberValue = .none
        }
        
        let queryInput = UXLGraph.ChallengeUserAdaptiveInput(locale: locale, isResendOtp: isResendOtp, sessionId: sessionId, alternateCustomerId: alternateCustomerId, emailAddress: emailValue, phoneNumber: phoneNumberValue, mfaOption: .init(rawValue: mfaOption))
        let query = UXLGraph.IOSChinaChallengeUserAdaptiveQuery(input: queryInput)
        let result = try await apolloClient.fetch(query: query, cachePolicy: .networkOnly)
        
        if let sessionId = result.data?.challengeUserAdaptive.sessionId {
            return sessionId
        } else {
            UXLUtility.log("An Error has occurred", .error)
            if let responseStatus = result.data?.challengeUserAdaptive.status?.first??.asResponseStatus,
               let message = responseStatus.displayedMessage {
                throw UXLError.httpStatus(code: responseStatus.code, message: message)
            }
            throw UXLError.badServer("")
        }
    }
   
    public func guestSignOut() async {
        await credentialManager.clearCredential()
    }
    
    public func transliterate(sourceText: [String], language: TransliterateLanguage = .chinese) async throws -> [String] {
        let sourceLanguage = language.sourceLanguage
        let targetLanguage = TransliterateLanguage.english.targetLanguage
        
        let transliterateInput = UXLGraph.TransliterateInput(sourceLanguage: sourceLanguage, targetLanguage: targetLanguage, sourceText: sourceText)
        let transliterateQuery = UXLGraph.IOSChinaTransliterateQuery(input: .some(transliterateInput))
        let transliterateResult = try await apolloClient.fetch(query: transliterateQuery, cachePolicy: .networkOnly)

        guard let transliterate = transliterateResult.data?.transliterate else {
            throw TransliterateError.unknown
        }
        
        return transliterate.transliteratedText?.compactMap { $0 } ?? []
    }
    
    var redirectUri: String {
        "https://www.marriott.com"
    }
    
    var authorizationState: String {
        "unused"
    }
    
    var authorizationScope: String {
        "READ_CONSUMERS WRITE_CONSUMERS READ_LOCATIONS WRITE_TRIPS READ_TRIPS READ_STAYS WRITE_STAYS admin:READ_OTP admin:WRITE_OTP admin:AUTHENTICATE_PHONE MANAGE_ACCT_AUTH_E INVOKE_GRAPH_QRY_B"
    }
}

extension TimeInterval {
    func expiresFromNow() -> TimeInterval {
        Date().addingTimeInterval(self).timeIntervalSince1970
    }
}
