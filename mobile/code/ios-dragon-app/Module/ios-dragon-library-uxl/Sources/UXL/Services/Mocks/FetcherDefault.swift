//
//  FetcherDefault.swift
//  UXL
//
//  Created by mai092 on 2026/4/9.
//

import Foundation
import Apollo

public class FetcherDefault: GraphQLProvider, GuestAuthProvider, @unchecked Sendable {
    public func guestSignIn(userName: String, password: String) async throws -> SignInResult {
        throw UXLError.unknown
    }

    public func guestSignInAdaptive(otpValue: String, securedCode: String?, sessionId: String) async throws -> SignInResult {
        throw UXLError.unknown
    }

    public func guestNewEnrollment(enrollmentInfo: EnrollmentInformation, transactionId: String, otp: String) async throws -> CredentialCodable {
        throw UXLError.unknown
    }

    public func refreshGuestCredentials(with: CredentialCodable) async throws -> CredentialCodable {
        throw UXLError.unknown
    }

    public func transliterate(sourceText: [String], language: TransliterateLanguage) async throws -> [String] {
        throw UXLError.unknown
    }

    public func requestChallengeMFA(sessionId: String, alternateCustomerId: String, mfaOption: String, emailAddress: String?, phoneNumber: String?, locale: String, isElevateToken: Bool, isResendOtp: Bool) async throws -> String {
        throw UXLError.unknown
    }

    public func requestSecurity<REQ, RES>(method: HTTPMethod, path: String, headers: [String : String]?, params: [String : String]?, body: REQ?) async -> Result<RES, EAPIError> where REQ : Decodable, REQ : Encodable, RES : Decodable, RES : Encodable {
        .failure(EAPIError.unknownHost)
    }

    public func requestSecurity<RES>(method: HTTPMethod, path: String, headers: [String : String]?, params: [String : String]?) async -> Result<RES, EAPIError> where RES : Decodable, RES : Encodable {
        .failure(EAPIError.unknownHost)
    }

    public func perform<Mutation>(mutation: Mutation, requestConfiguration: Apollo.RequestConfiguration?) async throws -> Apollo.GraphQLResponse<Mutation> where Mutation : ApolloAPI.GraphQLMutation, Mutation.ResponseFormat == ApolloAPI.SingleResponseFormat {
        throw UXLError.unknown
    }

    public func request<REQ, RES>(method: HTTPMethod, path: String, headers: [String : String]?, params: [String : String]?, body: REQ?) async -> Result<RES, EAPIError> where REQ : Decodable, REQ : Encodable, RES : Decodable, RES : Encodable {
        .failure(EAPIError.unknownHost)
    }

    public func fetch<Query>(query: Query, cachePolicy: Apollo.CachePolicy.Query.SingleResponse?, requestConfiguration: Apollo.RequestConfiguration?) async throws -> Apollo.GraphQLResponse<Query> where Query : ApolloAPI.GraphQLQuery, Query.ResponseFormat == ApolloAPI.SingleResponseFormat {
        throw UXLError.unknown
    }

    public func fetchStream<Query>(query: Query) throws -> AsyncThrowingStream<Apollo.GraphQLResponse<Query>, any Error> where Query : ApolloAPI.GraphQLQuery {
        throw UXLError.unknown
    }

    public func fetchStream<Query>(query: Query, fetchBehavior: Apollo.FetchBehavior) throws -> AsyncThrowingStream<Apollo.GraphQLResponse<Query>, any Error> where Query : ApolloAPI.GraphQLQuery {
        throw UXLError.unknown
    }

    public func request<RES>(method: HTTPMethod, path: String, headers: [String : String]?, params: [String : String]?, cachePolicy: NSURLRequest.CachePolicy) async -> Result<RES, EAPIError> where RES : Decodable, RES : Encodable {
        .failure(EAPIError.unknownHost)
    }
}
