//
//  AppState.swift
//  UXLHarnessApp
//
//  Created by Paul Kim on 12/16/24.
//

import Observation
import UXL
import Combine
import Foundation
import MarriottKeys

@Observable
@MainActor
class AppState {
    let authEnvironment: AuthEnvironment
    
    private let apolloService: ApolloGQLService
    
    var authState: AuthState = .unknown
    
    var loginCallbackCounter: Int = 0
    
    
    var enhancedSecurity: Bool = false
    
    /// 1. Because errorStream never terminates, any enclosing tasks remain indefinitely alive, unless explicitly
    /// cancelled or used inside .task on a View, which cancels tasks on disappear. So we would have to be careful
    /// about how errorStream is consumed.
    var errorStream: AsyncStream<Error>

    /// 2. My opinion is that a combine publisher is a better choice here.
    var errorSubject = PassthroughSubject<Error, Never>()
    
    /// 3. But still feel that errors are better encapsulated in the state type it pertains to and propagated along,
    /// because it seems like in a lot of cases, error states would invalid a good state.

    /// 4. If the concern is about recoverable errors affecting good state, what if there's a middle ground by separating out recoverable errors?
    var recoverableErrorSubject = PassthroughSubject<RecoverableError, Never>()
     
    var cancellables = Set<AnyCancellable>()
    
    init(keychainStorage: Bool = false) throws {
        let credentialManager = keychainStorage ? CredentialManagerActor.withKeychain : CredentialManagerActor.noStorage
        let keys = try KeyRing.getDefaultKeys()
        let config = ApolloGQLServiceConfiguration.appConfig(keys: keys)
        
        self.apolloService = try ApolloGQLService(configuration: config, credentialManager: credentialManager)
        // Just to keep compiler happy for the examples above
        self.errorStream = AsyncStream<Error> { _ in }
        
        self.authEnvironment = AuthEnvironment(fetcher: apolloService,
                                            credentialManager: credentialManager)        
        
        Task {
            await authEnvironment.register(module: self)
        }
        
        Task {
            for try await _ in await credentialManager.observeGuestData() {
                loginCallbackCounter += 1
            }
        }
        
    }
    
    func paymentMethodsEAPICall() async throws -> [UXLPaymentMethod] {
        guard case .loggedIn(let data) = authState else { return [] }

        let altCustomerId = data.altCustomerId

        let path = "/v3/consumers/\(altCustomerId)/payment-methods"
        let params = ["version": "3.1"]

        let result: Result<PaymentMethodsResponse, EAPIError> = await apolloService.request(method: .GET, path: path, params: params)

        switch result {
        case .failure(let error):
            print("Error: \(error)")
            throw error 
        case .success(let response):
            return response.paymentMethods
        }
    }
    
    
    func guestInformationAPICall() async throws -> UXLGraph.IOSChinaGuestInformationQuery.Data.Customer? {
        guard case .loggedIn(let guestData) = authState else { return nil }

        let altCustomerId = guestData.altCustomerId

        let query = UXLGraph.IOSChinaGuestInformationQuery(id: altCustomerId)

        let result = try await apolloService.fetch(query: query, cachePolicy: .networkOnly)

        return result.data?.customer
    }
    
    func toggleGuestAuthPreferences(optIn: Bool) async throws {
        guard case .loggedIn(let guestData) = authState else {
            return
        }
        
        let altCustomerId = guestData.altCustomerId
        
        
        let mutation = UXLGraph.IOSChinaMutateGuestAuthPreferencesMutation(input: .init(customerId: altCustomerId, mfaOptIn: optIn))

        _ = try await apolloService.perform(mutation: mutation)
        
        
    }
}

struct PaymentMethodsResponse: Codable {
    var id: String 
    var href: String 
    var paymentMethods: [UXLPaymentMethod] 
}

struct UXLPaymentMethod: Codable {
    var paymentMethodId: String 
    var href: String 
    var preferred: Bool 
    var panLast4: String 
    var nickname: String 
    var revisionToken: String 
    var tokenizedPAN: String 
    var freedomPayToken: String 
    
}

extension AppState: @MainActor AuthAwareObserver {
    func observeAuthState(_ stream: some AsyncSequence<UXL.AuthState, Never>) async {
        for await authState in stream {
            await updateAuthState(authState)
        }
    }
    
    private func updateAuthState(_ state: AuthState) {
        self.authState = state
    }
}

protocol RecoverableError: Error { }

