import Foundation

public enum GatewayEnvironment {
    public static let prf1BaseURL = "https://gatewaydsapprf1.marriott.com"
    public static let prodBaseURL = "https://gatewaydsapprd.marriott.com"

    public static var configBaseURL: String {
        #if DEBUG
        "\(prf1BaseURL)/mobile-dev"
        #else
        "\(prodBaseURL)/mobile"
        #endif
    }
}
