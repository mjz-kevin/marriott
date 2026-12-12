//
//  UXLSessionClient.swift
//
//  Created by Matthew Shedlick on 6/14/22.
//  Copyright © 2022 Marriott International Inc. All rights reserved.
//

import Foundation

// Keys for retrieving certificate names from your environment.
// Old Cert Keys
struct PinnedCertKeys {
    static let primaryCertKey = "PINNED_CERT_PRIMARY_IDENTIFIER"
    static let secondaryCertKey = "PINNED_CERT_SECONDARY_IDENTIFIER"
}

/// Actor to handle certificate pinning validation
actor CertificatePinningValidator {
    private let pinnedCertificates: [Data]
    private let pinnedPublicKeys: [SecKey]
    private let pinningEnabled: Bool
    
    init(pinningEnabled: Bool, primaryCertKey: String?, secondaryCertKey: String?) {
        self.pinningEnabled = pinningEnabled
        
        // Load pinned certificate data from the bundle.
        var certNames: [String] = []
        if let primaryCertKey { certNames.append(primaryCertKey) }
        if let secondaryCertKey { certNames.append(secondaryCertKey) }

        self.pinnedCertificates = certNames.compactMap { certName in
            guard let url = Bundle.main.url(forResource: certName, withExtension: "der"),
                  let data = try? Data(contentsOf: url) else { return nil }
            return data
        }
        
        // Extract and cache the public keys from the pinned certificates.
        self.pinnedPublicKeys = pinnedCertificates.compactMap { certificateData in
            Self.extractPublicKey(from: certificateData)
        }
    }
    
    /// Helper: Extracts the public key from certificate data.
    private static func extractPublicKey(from certificateData: Data) -> SecKey? {
        guard let certificate = SecCertificateCreateWithData(nil, certificateData as CFData) else {
            return nil
        }
        var trust: SecTrust?
        let policy = SecPolicyCreateBasicX509()
        guard SecTrustCreateWithCertificates(certificate, policy, &trust) == errSecSuccess,
              let trustObj = trust else { return nil }
        return SecTrustCopyKey(trustObj)
    }
    
    func validateChallenge(_ challenge: URLAuthenticationChallenge) -> (URLSession.AuthChallengeDisposition, URLCredential?) {
        // If the challenge isn't for a server trust (e.g. a 401 response), then:
        // Using .useCredential with nil (instead of .performDefaultHandling) avoids retrying the call
        // and effectively continues without credentials.
        guard challenge.protectionSpace.authenticationMethod == NSURLAuthenticationMethodServerTrust,
              let serverTrust = challenge.protectionSpace.serverTrust else {
            return (.useCredential, nil)
        }
        
        // Standard SSL evaluation using the expected host.
        let host = challenge.protectionSpace.host as CFString
        let policy = SecPolicyCreateSSL(true, host)
        SecTrustSetPolicies(serverTrust, policy)
        
        guard SecTrustEvaluateWithError(serverTrust, nil) else {
            return (.cancelAuthenticationChallenge, nil)
        }
        
        // When pinning is disabled, accept the system's default trust.
        if !pinningEnabled {
            let credential = URLCredential(trust: serverTrust)
            return (.useCredential, credential)
        }
        
        // With pinning enabled, extract the server's public key.
        guard let serverPublicKey = SecTrustCopyKey(serverTrust) else {
            return (.cancelAuthenticationChallenge, nil)
        }
        
        // Compare the server's public key with our pinned keys.
        let foundMatch = pinnedPublicKeys.contains { pinnedKey in
            CFEqual(serverPublicKey, pinnedKey)
        }
        
        if foundMatch {
            let credential = URLCredential(trust: serverTrust)
            return (.useCredential, credential)
        } else {
            return (.cancelAuthenticationChallenge, nil)
        }
    }
}

public final class UXLSessionClient: NSObject, URLSessionDelegate, Sendable {
    private let certificatePinningValidator: CertificatePinningValidator

    public init(pinningEnabled: Bool = true, primaryCertKey: String? = nil, secondaryCertKey: String? = nil) {
        certificatePinningValidator = CertificatePinningValidator(
            pinningEnabled: pinningEnabled,
            primaryCertKey: primaryCertKey,
            secondaryCertKey: secondaryCertKey
        )

        super.init()
    }

    // MARK: URLSessionDelegate
    
    public func urlSession(
        _ session: URLSession,
        didReceive challenge: URLAuthenticationChallenge
    ) async -> (URLSession.AuthChallengeDisposition, URLCredential?) {
        return await certificatePinningValidator.validateChallenge(challenge)
    }

}

