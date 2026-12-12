//
//  Test.swift
//  UXL
//
//  Created by Bain Kennedy on 1/28/25.
//

import Testing
import Apollo
import ApolloTestSupport
import Foundation

@testable import UXL
import UXLMocks


typealias DragonSignInQuery = UXLGraph.IOSChinaSignInUserQuery

extension UXLGraph.IOSChinaSignInUserQuery.Data.SignInUser {
  static func fromAuthenticated(_ frag: AsAuthenticatedUser) -> Self {
    Self(__typename: UXLGraph.Objects.AuthenticatedUser.typename)
  }

  static func fromForcePasswordChange(_ frag: AsForcePasswordChangeResponse) -> Self {
    Self(__typename: UXLGraph.Objects.ForcePasswordChangeResponse.typename)
  }

  static func fromOTP(_ frag: AsOneTimePasswordRequiredResponse) -> Self {
      Self(__typename: UXLGraph.Objects.OneTimePasswordRequiredResponse.typename)
  }
}

struct Test {

    @Test func apolloMockTests() async throws {
        let mockDataURL = try #require(Bundle.module.url(forResource: "dragonSignInRequireOTP", withExtension: "json"))
       
        let input = UXLGraph.SignInUserInput(userName: "jmken093@marriott.com",
                                 password: "Secret1#",
                                 responseType: "",
                                 scope: "",
                                 state: "",
                                 grantType: "",
                                 deviceInformation: UUID().uuidString)
        let query = UXLGraph.IOSChinaSignInUserQuery(input: input)


        let authUser = Mock<AuthenticatedUser>(tokenType: "Bearer")
        let authMock = await UXLGraph.IOSChinaSignInUserQuery.Data.from(authUser)

        let graphQLResult = GraphQLResponse<UXLGraph.IOSChinaSignInUserQuery>(data: authMock,
                                                                            extensions: nil,
                                                                            errors: [],
                                                                            source: .server,
                                                                            dependentKeys: nil)
        
        if let signInUser = graphQLResult.data?.signInUser {
            print("Data: \(signInUser)")
        }
    }
    
    
//    @Test func apolloMockFetcherTests() async throws {
//        let mockDataURL = try #require(MockUXLResponse.dragonSignInRequireOTP.jsonURL)
//        let mockFetcher = MockApolloFetcher(queryURLMap: ["DragonSignInUserQuery": mockDataURL])
//        
//        
//        let result = try await credentialService.guestSignIn(userName: "jmken093@marriott.com", password: "Secret1#")
//        
//        switch result {
//        case .otpRequired(let alternateCustomerId, let emailAddress, let phoneNumber, let mfaOptions, let sessionId):
//            #expect(alternateCustomerId == "896B6B17BC863871AC7FB434B4334D5D6.U1")
//            #expect(emailAddress == "JMKEN093@MARRIOTT.COM")
//            #expect(phoneNumber == "+18053311803")
//            #expect(mfaOptions == ["OOB_SMS", "OTP_EMAIL"])
//            #expect(sessionId == "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJvdGsiOiIzcTFtc2oxZnJtNTQ1NzRwcTVsOTg4bmM5ciIsInJlYWxtIjoiL2N1c3RvbWVyc21mYSIsInNlc3Npb25JZCI6IktXaGtaXzlnTkZHd19JblVULUMwY2VzR2xDTS4qQUFKVFNRQUNNRElBQWxOTEFCeGFWazRyV0VGTkwzcFJMMnh4YlZCeVJpOUJaV2d4UkRGclRHODlBQVIwZVhCbEFBaERWRk5mUVZWVVNBQUNVekVBQWpBeCoiLCJleHAiOjE3MzgxMDIzOTMsImlhdCI6MTczODEwMTc5M30.A5Kw2PnOCKDKGOkC-abHEQ4Sr2qZsTOrOTtz9iuN1Gw")
//        default:
//            #expect(Bool(false), "Wrong Result")
//        }
//    }

    
    @Test func discoverQueryTypes() {
        let queryTypeName = String(describing: UXLGraph.IOSChinaSignInUserQuery.self)

        #expect(queryTypeName == "IOSChinaSignInUserQuery")
    }
}



struct MockApolloFetcher: ApolloAsync {

    
    private var queryURLMap: [String: URL]
    
    init(queryURLMap: [String: URL]) {
        self.queryURLMap = queryURLMap
    }
    
    func fetch<Query>(query: Query, cachePolicy: Apollo.CachePolicy.Query.SingleResponse?, requestConfiguration: Apollo.RequestConfiguration?) async throws -> Apollo.GraphQLResponse<Query> where Query : ApolloAPI.GraphQLQuery, Query.ResponseFormat == ApolloAPI.SingleResponseFormat {
        throw MockApolloFetcherError.notImplemented
    }
    
    func fetchStream<Query>(query: Query) throws -> AsyncThrowingStream<Apollo.GraphQLResponse<Query>, any Error> where Query : ApolloAPI.GraphQLQuery {
        throw MockApolloFetcherError.notImplemented
    }
    
    func perform<Mutation>(mutation: Mutation, requestConfiguration: RequestConfiguration?) async throws -> GraphQLResponse<Mutation> where Mutation : GraphQLMutation, Mutation.ResponseFormat == SingleResponseFormat {
        throw MockApolloFetcherError.notImplemented
    }
}

enum MockApolloFetcherError: Error {
    case notImplemented
    case missingMockDataURL(String)
}
