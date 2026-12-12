import Foundation

@testable import Loyalty
@preconcurrency import UXL
import PlaygroundSupport
import Apollo

// Accept all challenges from Charles or Proxyman for self-signed certificates

final class NetworkSSLProxyingSessionClient: URLSessionClient {
    override func urlSession(_ session: URLSession,
                         task: URLSessionTask,
                         didReceive challenge: URLAuthenticationChallenge,
                         completionHandler: @escaping (URLSession.AuthChallengeDisposition, URLCredential?) -> Void) {
        completionHandler(.useCredential, URLCredential(trust: challenge.protectionSpace.serverTrust!))
    }
}


let current = PlaygroundPage.current
current.needsIndefiniteExecution = true

let credentialManager = UXLCredentialManager()

let apolloClient = try! ApolloGQLService(configuration: .tst1Environment, credentialManager: credentialManager, client: NetworkSSLProxyingSessionClient())

let loyaltyModule = LoyaltyModule(configuration: .init(uxlClient: apolloClient))
let loyaltyEnvironment = loyaltyModule.environment

let authEnvironment = AuthEnvironment(authServices: apolloClient)


let uxlService = UXLService(apolloService: apolloClient)


Task {
    do {
        
        let signInResult = try await apolloClient.guestSignIn(userName: "", password: "")
        
        if case .authenticatedUser(let credentialCodable) = signInResult {
            let altCustomerId = credentialCodable.altCustomerId
            
            
            let golfFeature = PreferenceFeatureGroup.golf
            
            let lookupStayFeatures = try await uxlService.lookups(by: golfFeature.lookupType)
            
            print("Stay Features: \(lookupStayFeatures)")
            
            current.finishExecution()
        }
    } catch {
        print("Error: \(error)")
        current.finishExecution()
    }
    
}







