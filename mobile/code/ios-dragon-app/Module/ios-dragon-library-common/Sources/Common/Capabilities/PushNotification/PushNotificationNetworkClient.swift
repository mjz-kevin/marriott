//
//  PushNotificationNetworkClient.swift
//  DragonApp
//
//  Created by mai092 on 2025/11/5.
//

import UIKit

// MARK: - Network Errors
enum PushNotificationNetworkError: LocalizedError {
    case invalidURL
    case invalidResponse
    case httpError(statusCode: Int, data: Data?)
    case encodingFailed
    case decodingFailed

    var errorDescription: String? {
        switch self {
        case .invalidURL:
            return "Invalid URL"
        case .invalidResponse:
            return "Invalid response from server"
        case .httpError(let statusCode, _):
            return "HTTP error with status code: \(statusCode)"
        case .encodingFailed:
            return "Failed to encode request"
        case .decodingFailed:
            return "Failed to decode response"
        }
    }
}

// MARK: - Protocol
protocol PushNotificationNetworkClient: Sendable {
    init(configuration: PushNotificationNetworkClientConfiguration)
    func registerClient(params: PushNotificationRegisterParam) async throws
    func trackNotificationClick(messageId: String, deliveryId: String) async throws
}

// MARK: - Configuration
struct PushNotificationNetworkClientConfiguration {
    let registerHost: String
    let trackingHost: String
    let timeout: TimeInterval

    init(
        registerHost: String,
        trackingHost: String,
        timeout: TimeInterval = 30,
    ) {
        self.registerHost = registerHost
        self.trackingHost = trackingHost
        self.timeout = timeout
    }
}

// MARK: - Register Parameters
struct PushNotificationRegisterParam {
    let mobileAppUuid: String
    let registrationToken: String
    let userKey: String
    let deviceInfo: DeviceInfo
    let marketingOptIns: MarketingOptIns

    struct DeviceInfo {
        let name: String
        let model: String
        let brand: String
        let manufacturer: String
        let osName: String
        let osVersion: String
        let osLanguage: String
        let mobileDeviceId: String

        static var current: DeviceInfo {
            DeviceInfo(
                name: UIDevice.current.name,
                model: UIDevice.current.model,
                brand: "Apple",
                manufacturer: "Apple",
                osName: "iOS",
                osVersion: UIDevice.current.systemVersion,
                osLanguage: "zh-CN",
                mobileDeviceId: BaseFoundation.deviceIdentifier
            )
        }
    }

    struct MarketingOptIns {
        let optInInd: Bool
        let mobileMarketingOptInInd: Bool
    }

    init(
        mobileAppUuid: String,
        registrationToken: String,
        userKey: String,
        deviceInfo: DeviceInfo = .current,
        marketingOptIns: MarketingOptIns
    ) {
        self.mobileAppUuid = mobileAppUuid
        self.registrationToken = registrationToken
        self.userKey = userKey
        self.deviceInfo = deviceInfo
        self.marketingOptIns = marketingOptIns
    }

    var appVersion: String {
        Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? ""
    }

}

// MARK: - ACP Implementation
final class ACPPushNotificationNetworkClient: PushNotificationNetworkClient {

    private let configuration: PushNotificationNetworkClientConfiguration
    private let session: URLSession

    init(configuration: PushNotificationNetworkClientConfiguration) {
        self.configuration = configuration

        let sessionConfig = URLSessionConfiguration.default
        sessionConfig.timeoutIntervalForRequest = configuration.timeout
        sessionConfig.timeoutIntervalForResource = configuration.timeout
        self.session = URLSession(configuration: sessionConfig)
    }

    // MARK: - Public Methods

    func registerClient(params: PushNotificationRegisterParam) async throws {
        let endpoint = Endpoint.register(params: params)
        try await performRequest(endpoint)
    }

    func trackNotificationClick(messageId: String, deliveryId: String) async throws {
        let endpoint = Endpoint.trackClick(messageId: messageId, deliveryId: deliveryId)
        try await performRequest(endpoint)
    }

    // MARK: - Private Methods

    private func performRequest(_ endpoint: Endpoint) async throws {
        let host = switch endpoint {
            case .register: configuration.registerHost
            case .trackClick: configuration.trackingHost
        }

        guard let url = endpoint.url(baseURL: host) else {
            throw PushNotificationNetworkError.invalidURL
        }

        var request = URLRequest(url: url)
        request.httpMethod = endpoint.method.rawValue

        endpoint.headers.forEach { key, value in
            request.setValue(value, forHTTPHeaderField: key)
        }

        if let body = endpoint.body {
            request.httpBody = body
        }

        let (data, response) = try await session.data(for: request)

        try validateResponse(response, data: data)

        print("push notification registeration response \(String(data: data, encoding: .utf8) ?? "")")

    }

    private func validateResponse(_ response: URLResponse, data: Data) throws {
        guard let httpResponse = response as? HTTPURLResponse else {
            throw PushNotificationNetworkError.invalidResponse
        }

        guard (200...299).contains(httpResponse.statusCode) else {
            throw PushNotificationNetworkError.httpError(
                statusCode: httpResponse.statusCode,
                data: data
            )
        }
    }
}

// MARK: - Endpoint Definition
extension ACPPushNotificationNetworkClient {

    enum HTTPMethod: String {
        case GET
        case POST
    }

    enum Endpoint {
        case register(params: PushNotificationRegisterParam)
        case trackClick(messageId: String, deliveryId: String)

        var path: String {
            switch self {
            case .register:
                return "/nms/mobile/1/registerIOS.jssp"
            case .trackClick:
                return "/r/"
            }
        }

        var method: HTTPMethod {
            switch self {
            case .register:
                return .POST
            case .trackClick:
                return .GET
            }
        }

        var headers: [String: String] {
            switch self {
            case .register:
                return ["Content-Type": "application/x-www-form-urlencoded; charset=utf-8"]
            case .trackClick:
                return [:]
            }
        }

        var body: Data? {
            switch self {
            case .register(let params):
                return buildRegisterBody(params)
            case .trackClick:
                return nil
            }
        }

        func url(baseURL: String) -> URL? {
            var components = URLComponents(string: baseURL + path)

            switch self {
            case .trackClick(let messageId, let deliveryId):
                let rawId = "h\(messageId),\(deliveryId),2"
                var allowed1 = CharacterSet.urlQueryAllowed
                allowed1.remove(charactersIn: ",")

                guard let onceEncoded = rawId.addingPercentEncoding(withAllowedCharacters: allowed1) else {
                    return nil
                }
                var allowed2 = CharacterSet.urlQueryAllowed
                allowed2.remove(charactersIn: "%")

                guard let twiceEncoded = onceEncoded.addingPercentEncoding(withAllowedCharacters: allowed2) else {
                    return nil
                }

                components?.percentEncodedQuery = "id=\(twiceEncoded)"
            case .register:
                break
            }

            return components?.url
        }

        // MARK: - Request Body Builders

        private func buildRegisterBody(_ params: PushNotificationRegisterParam) -> Data? {
            let additionalParams = buildAdditionalParamsXML(params)

            var components = URLComponents()
            components.queryItems = [
                URLQueryItem(name: "mobileAppUuid", value: params.mobileAppUuid),
                URLQueryItem(name: "registrationToken", value: params.registrationToken),
                URLQueryItem(name: "userKey", value: params.userKey),
                URLQueryItem(name: "deviceName", value: params.deviceInfo.name),
                URLQueryItem(name: "deviceModel", value: params.deviceInfo.model),
                URLQueryItem(name: "deviceBrand", value: params.deviceInfo.brand),
                URLQueryItem(name: "deviceManufacturer", value: params.deviceInfo.manufacturer),
                URLQueryItem(name: "osName", value: params.deviceInfo.osName),
                URLQueryItem(name: "osVersion", value: params.deviceInfo.osVersion),
                URLQueryItem(name: "additionalParams", value: additionalParams)
            ]

            return components.percentEncodedQuery?.data(using: .utf8)
        }

        private func buildAdditionalParamsXML(_ params: PushNotificationRegisterParam) -> String {
            """
            <additionalParams>
              <param name="DeviceID" value="\(params.deviceInfo.mobileDeviceId)"/>
              <param name="appLang" value="\(params.deviceInfo.osLanguage)"/>
              <param name="appVersion" value="\(params.appVersion)"/>
              <param name="optInInd" value="\(params.marketingOptIns.optInInd ? "1" : "0")"/>
              <param name="mobileMarketingOptInInd" value="\(params.marketingOptIns.mobileMarketingOptInInd ? "1" : "0")"/>
            </additionalParams>
            """
        }
    }
}
