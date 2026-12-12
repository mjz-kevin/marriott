//
//  BasicCredential.swift
//  UXL
//
//  Created by Bain Kennedy on 10/22/25.
//

public struct BasicCredential: Sendable {
    var clientId: String {
        getClientId()
    }
    public var basicAuthHeader: String {
        let credentials = "\(clientId):\(getClientSecret())"
        let encodedCredentials = credentials.data(using: .utf8)?.base64EncodedString() ?? ""
        return BasicToken(encodedCredentials)
    }
    var needsAuthHeader: Bool {
        !clientId.isBlank()
    }
    
    private let getClientId: @Sendable () -> String
    private let getClientSecret: @Sendable () -> String
    
    public init(
        clientId: @autoclosure @escaping @Sendable () -> String,
        clientSecret: @autoclosure @escaping @Sendable () -> String
    ) {
        self.getClientId = clientId
        self.getClientSecret = clientSecret
    }
}
