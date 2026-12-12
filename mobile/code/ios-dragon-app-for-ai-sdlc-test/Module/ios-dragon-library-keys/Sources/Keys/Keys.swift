public enum KeyRing { }

public protocol Keys: Sendable {
    var apiClientId: String {get}
    var apiClientSecret: String {get}
    var baseUrl: String {get}
}

public struct APIKeys: Keys, Codable, Sendable {
    public let apiClientId: String
    public let apiClientSecret: String
    public let baseUrl: String

    public init(apiClientId: String, apiClientSecret: String, baseUrl: String) {
        self.apiClientId = apiClientId
        self.apiClientSecret = apiClientSecret
        self.baseUrl = baseUrl
    }
}

#if DEBUG
public extension APIKeys {
    static let tst1: APIKeys = APIKeyMaterial.makeKeys(
        clientId: APIKeyMaterial.Encoded.ClientID.cnMarriottIOS,
        secret: APIKeyMaterial.Encoded.Secret.cnMarriott,
        baseUrl: APIKeyMaterial.Encoded.BaseURL.tst1
    )

    static let stage: APIKeys = APIKeyMaterial.makeKeys(
        clientId: APIKeyMaterial.Encoded.ClientID.marriottIOS,
        secret: APIKeyMaterial.Encoded.Secret.marriottNonPerf,
        baseUrl: APIKeyMaterial.Encoded.BaseURL.stage
    )

    static let perf: APIKeys = APIKeyMaterial.makeKeys(
        clientId: APIKeyMaterial.Encoded.ClientID.marriottIOS,
        secret: APIKeyMaterial.Encoded.Secret.marriottPerf,
        baseUrl: APIKeyMaterial.Encoded.BaseURL.perf
    )

    static let cbdtStage: APIKeys = APIKeyMaterial.makeKeys(
        clientId: APIKeyMaterial.Encoded.ClientID.marriottIOS,
        secret: APIKeyMaterial.Encoded.Secret.marriottNonPerf,
        baseUrl: APIKeyMaterial.Encoded.BaseURL.cbdtStage
    )

    static let cbdtPerf: APIKeys = APIKeyMaterial.makeKeys(
        clientId: APIKeyMaterial.Encoded.ClientID.marriottIOS,
        secret: APIKeyMaterial.Encoded.Secret.marriottPerf,
        baseUrl: APIKeyMaterial.Encoded.BaseURL.cbdtPerf
    )
}
#endif
