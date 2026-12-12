//
//  AuthUXLProvider.swift
//  UXL
//
//  Created by Bain Kennedy on 1/9/25.
//

import Foundation

public protocol GuestAuthProvider: Sendable {
    func guestSignIn(userName: String, password: String) async throws -> SignInResult
    func guestSignInAdaptive(otpValue: String, securedCode: String?, sessionId: String) async throws -> SignInResult
    func guestNewEnrollment(enrollmentInfo: EnrollmentInformation, transactionId: String, otp: String) async throws -> CredentialCodable
    func refreshGuestCredentials(with: CredentialCodable) async throws -> CredentialCodable
    func transliterate(sourceText: [String], language: TransliterateLanguage) async throws -> [String]
    func requestChallengeMFA(sessionId: String, alternateCustomerId: String, mfaOption: String, emailAddress: String?, phoneNumber: String?, locale: String, isElevateToken: Bool, isResendOtp: Bool) async throws -> String
}

public enum SignInResult: Sendable {
    case authenticatedUser(CredentialCodable)
    case forcePasswordChange(alternateCustomerId: String, otpRequired: Bool, sessionId: String)
    case otpRequired(alternateCustomerId: String, securedCode: String, emailAddress: String?, phonesNumber: String?, mfaOptions: [String], sessionId: String)
    case failed(error: Error?)
}

public enum RefreshTokenError: Error {
    case invalid
    case expired
}

public enum SignInError: Error {
    case unknown
}

public enum EnrollmentError: Error {
    case unknown
    case httpStatus(code: String? = nil, message: String? = nil)
}

public enum TransliterateError: Error {
    case unknown
}

public enum UXLError: Sendable, Error {
    case unknown
    case badServer(String)
    case needLogin(String)
    case invalidNumber(String)
    case httpStatus(code: String? = nil, message: String? = nil)
}
