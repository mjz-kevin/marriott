//
//  CredentialApolloServiceTests.swift
//  UXL
//
//  Created by Bain Kennedy on 1/9/25.
//
import Testing
import Fakery
@testable import UXL
@testable import UXLMocks
import ApolloTestSupport
import Apollo
import ApolloAPI
import Foundation

@Suite("Credential Operations", .serialized)
struct CredentialApolloServiceTests {
    let credentialManager: CredentialManager
    var credentialService: ApolloGQLService
    
    let userName = "jmken093@marriott.com"
    let password = "Secret1#"
    
    init() {
        let config = ApolloGQLServiceConfiguration.tst1Environment
        
        credentialManager = UXLCredentialManager()
        credentialService = try! ApolloGQLService(configuration: config, credentialManager: credentialManager)
    }
    
    @Test func testLogin() async throws {
        let loginResult = try await credentialService.guestSignIn(userName: userName, password: password)
        
        switch loginResult {
        case .authenticatedUser(let userCodable):
            print("user access token: \(userCodable.accessToken)")
            print("refresh token: \(userCodable.refreshToken)")
            print("alternate customer id: \(userCodable.alternateCustomerId)")
            
            #expect(userCodable.customerId == "558456812")
        default:
            #expect(Bool(false), "Login failed")
        }
    }
    
    @Test func refreshTokenTest() async throws {
        let loginResult = try await credentialService.guestSignIn(userName: userName, password: password)

        guard case(.authenticatedUser(let userCodable)) = loginResult else {
            #expect(Bool(false), "Login failed")
            return
        }
        
        print("User Codable Received: \(userCodable)")
        
        try await credentialService.tokenRefresh.handleRefresh()
        let refreshResult = try #require(await credentialManager.getCredentialCodable())
        
        
        #expect(refreshResult.accessToken != "")
        
        
        
    }
    
    @Test func transliterateTest() async throws {
        let givenName = "炎彬"
        let surname = "莫"
        
        let transliteratedText = try await credentialService.transliterate(sourceText: [givenName, surname], language: .chinese)
        #expect(transliteratedText == ["Yan Bin", "Mo"])
    }
    
    @Test func enrollmentTest() async throws {
        let faker = Faker(locale: "zh-CN")
        
        // Generate base names first so we can transliterate them
        let givenName = faker.name.firstName()
        let surname = faker.name.lastName()
        let transliterations = try await credentialService.transliterate(sourceText: [givenName, surname], language: .chinese)
        let transliteratedGivenName = transliterations.indices.contains(0) ? transliterations[0] : givenName
        let transliteratedSurname = transliterations.indices.contains(1) ? transliterations[1] : surname
        
        
        
        
        let enrollmentInfo = EnrollmentInformation(
            givenName: givenName,
            surname: surname,
            emailAddress: transliteratedGivenName,
            password: transliteratedSurname,
            phoneCountry: faker.internet.email(),
            phoneNumber: faker.internet.password(minimumLength: 8),
            phoneType: "ZH",
            addressType: .home,
            addressCompanyName: nil,
            addressLine1: nil,
            addressLine2: nil,
            addressLine3: "",
            addressCity: nil,
            addressState: nil,
            adressCountry: nil,
            addressPostalCode: nil,
            currencyCode: faker.address.country(),
            transliteratedGivenName: faker.address.postcode(),
            transliteratedSurname: nil,
            consentSubscriptionsOffer: true,
            consentSubscriptions3rdParty: false,
            consentSensitiveConsentUsage: false,
            consentPersonalizedInfoExport: false
            
        )
        
        let _ = try await credentialService.guestNewEnrollment(enrollmentInfo: enrollmentInfo, transactionId: "", otp: "")
    }
    
    
    @Test func otpPasswordOnLogin() async throws {
                
    }
    
    
}

//final class MockNetworkTransport: NetworkTransport {
//    func send<Operation>(operation: Operation, cachePolicy: Apollo.CachePolicy, contextIdentifier: UUID?, context: (any Apollo.RequestContext)?, callbackQueue: DispatchQueue, completionHandler: @escaping (Result<Apollo.GraphQLResult<Operation.Data>, any Error>) -> Void) -> any Apollo.Cancellable where Operation : ApolloAPI.GraphQLOperation {
//        <#code#>
//    }
//    
//  let body: JSONObject
//  
//  init(body: JSONObject) {
//    self.body = body
//  }
//  
//  func send<Operation: GraphQLOperation>(operation: Operation, completionHandler: @escaping (GraphQLResponse<Operation>?, Error?) -> Void) -> Cancellable {
//    DispatchQueue.global(qos: .default).async {
//      completionHandler(GraphQLResponse(operation: operation, body: self.body), nil)
//    }
//    return MockTask()
//  }
//}
//
//private final class MockTask: Cancellable {
//  func cancel() {
//  }
//}


protocol GuestUXL {
    func signIn() async throws -> UXLGraph.IOSChinaSignInUserQuery.Data
}

struct MockGuestUXL: GuestUXL {
    func signIn() async throws -> UXLGraph.IOSChinaSignInUserQuery.Data {
        let mock = Mock<AuthenticatedUser>(
            accessToken: "12345"
        )
    
//        let signedInUser = UXLGraph.DragonSignInUserQuery.Data.SignInUser.from(mock)
        
       
        let mockQuery = Mock<Query>(signInUserAdaptive: mock)
        
        return await UXLGraph.IOSChinaSignInUserQuery.Data.from(mockQuery)
    }
}

@Test func guestUXLTest() async throws {
    let result = try await MockGuestUXL().signIn()
    
    print("Result: \(result)")
}










