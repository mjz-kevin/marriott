import Foundation
import UXL
import MarriottKeys
import Common

///Usage:
///let propertyCode = "shasx"
///let qrvAuthenticator = QRVAuthenticator(
///    authEnvironment: authEnvironment,
///    propertyCode: propertyCode
///)
///let parSession = try await qrvAuthenticator.getSession()
///let redirectContext = try await qrvAuthenticator.authenticate(with: parSession)
///guard let redirectURL = redirectContext.redirectURLRequest.url else {
///    return
///}
///environment.navigationControl.push(WebNav.externalWebView(url: redirectURL.absoluteString))
public struct QRVAuthenticator {
    private let authEnvironment: AuthEnvironment
    private let propertyCode: String
    private let urlSession: URLSession
    private let fetcher: RestAsync
    
    public init(
        authEnvironment: AuthEnvironment,
        propertyCode: String,
        urlSession: URLSession = .shared,
        fetcher: RestAsync
    ) {
        self.authEnvironment = authEnvironment
        self.propertyCode = propertyCode
        self.urlSession = urlSession
        self.fetcher = fetcher
    }
    
    public func getSession() async throws -> QRVSession {
        let request = try GetSessionRequest(baseURL: resolveDestinationURL())
        return try await request.execute(with: urlSession)
    }
    
    private func authenticateSession(
        requestUri: String
    ) async throws -> AuthenticatedPartnerSession {
        let accessToken = try await currentAccessToken()
        let result: Result<Data, EAPIError> = await fetcher.request(
            method: .POST,
            path: Constants.tokenAuthRequestPath,
            headers: [
                Constants.propertyCodeHeader: propertyCode,
                Constants.postClientIDHeader: Constants.partnerClientIDValue
            ],
            params: [:],
            body: EAPIFormURLEncodedBody([
                Constants.requestUriQueryKey: requestUri,
                Constants.accessTokenQueryKey: accessToken
            ])
        )
        
        return try transformResponse(result.get())
    }
    
    public func authenticate(
        with partnerSession: QRVSession
    ) async throws -> AuthenticationRedirectContext {
        let destinationURL = try resolveDestinationURL()
        let authenticatedSession = try await authenticateSession(
            requestUri: partnerSession.requestUri
        )
        let redirectURLRequest = try makeRedirectURLRequest(
            from: authenticatedSession,
            destinationURL: destinationURL
        )
        
        return AuthenticationRedirectContext(
            authenticatedSession: authenticatedSession,
            redirectURLRequest: redirectURLRequest
        )
    }
    
    private func transformResponse(_ data: Data) throws -> AuthenticatedPartnerSession {
        guard let location = try String(data: data, encoding: .utf8),
              let redirectComponents = URLComponents(string: location) else {
            throw QRVAuthenticatorError.missingLocationHeader
        }
        
        let code = redirectComponents.queryItems?.first(where: { $0.name == "code" })?.value ?? ""
        let state = redirectComponents.queryItems?.first(where: { $0.name == "state" })?.value ?? ""
        let redirectUri = redirectComponents.queryItems?.first(where: { $0.name == "iss" })?.value ?? ""
        let clientId = redirectComponents.queryItems?.first(where: { $0.name == "client_id" })?.value ?? ""
        
        guard !code.isEmpty, !state.isEmpty, !redirectUri.isEmpty, !clientId.isEmpty else {
            throw QRVAuthenticatorError.responseParseFailed
        }
        
        return AuthenticatedPartnerSession(
            authorizationCode: code,
            clientId: clientId,
            location: location,
            redirectUri: redirectUri,
            state: state
        )
    }
    
    private func resolveDestinationURL() throws -> URL {
        let url: String = {
            #if DEBUG
            Constants.destinationDevURL
            #else
            Constants.destinationProdURL
            #endif
        }()
        guard let destinationURL = URL(string: url) else {
            throw QRVAuthenticatorError.invalidBaseURL
        }
        return destinationURL
    }
    
    private func makeRedirectURLRequest(
        from authenticatedSession: AuthenticatedPartnerSession,
        destinationURL: URL
    ) throws -> URLRequest {
        let originalURL = URL(string: authenticatedSession.location) ?? destinationURL
        guard var components = URLComponents(url: originalURL, resolvingAgainstBaseURL: false) else {
            throw QRVAuthenticatorError.invalidBaseURL
        }
        
        var queryItems = components.queryItems ?? []
        queryItems.append(URLQueryItem(name: Constants.channelQueryKey, value: Constants.mobileChannelValue))
        queryItems.append(URLQueryItem(name: Constants.redirectURLQueryKey, value: destinationURL.absoluteString))
        queryItems.append(URLQueryItem(name: Constants.localeKey, value: "zh"))
        queryItems.append(URLQueryItem(name: Constants.isBookingKey, value: "true"))
        components.queryItems = queryItems
        
        guard let finalURL = components.url else {
            throw QRVAuthenticatorError.invalidBaseURL
        }
        
        var request = URLRequest(url: finalURL)
        return request
    }
}

extension QRVAuthenticator {
    public enum Constants {
        static let getMethod = "GET"
        static let postMethod = "POST"
        
        public static let destinationDevURL = "https://test.businesstravel.marriott.com"
        public static let destinationProdURL = "https://businesstravel.marriott.com"
        
        static let sessionRequestPath = "/api/auth/par"
        static let tokenAuthRequestPath = "/v3/auth/token-auth"
        
        static let requestUriQueryKey = "requestUri"
        static let accessTokenQueryKey = "accessToken"
        static let sessionRedirectURLQueryKey = "webPageRedirectionUrl"
        static let redirectURLQueryKey = "redirect_url"
        static let channelQueryKey = "channel"
        static let localeKey = "locale"
        static let isBookingKey = "isBooking"
        static let mobileChannelValue = "MOBILE"
        
        static let postClientIDHeader = "Client-Id"
        static let partnerClientIDValue = "HRQRV_AUTH"
        static let propertyCodeHeader = "x-property-code"
    }
    
    public struct QRVSession: Codable, Sendable {
        let expiresIn: Int
        let requestUri: String
        let clientId: String
    }
    
    public struct AuthenticatedPartnerSession: Codable, Sendable {
        let authorizationCode: String
        let clientId: String
        let location: String
        let redirectUri: String
        let state: String
    }
    
    public struct AuthenticationRedirectContext: Sendable {
        public let authenticatedSession: AuthenticatedPartnerSession
        public let redirectURLRequest: URLRequest
    }
    
    enum QRVAuthenticatorError: Error {
        case invalidBaseURL
        case invalidResponse
        case authFailed
        case responseParseFailed
        case missingLocationHeader
        case invalidAuthorizationHeader
        case missingAccessToken
    }
    
    final class GetSessionRequest {
        private let baseURL: URL
        
        init(baseURL: URL) {
            self.baseURL = baseURL
        }
        
        func execute(with session: URLSession) async throws -> QRVSession {
            guard var components = URLComponents(url: baseURL.appending(path: Constants.sessionRequestPath), resolvingAgainstBaseURL: false) else {
                throw QRVAuthenticatorError.invalidBaseURL
            }
            
            components.queryItems = [
                URLQueryItem(name: Constants.sessionRedirectURLQueryKey, value: baseURL.absoluteString)
            ]
            guard let url = components.url else {
                throw QRVAuthenticatorError.invalidBaseURL
            }
            
            var request = URLRequest(url: url)
            request.httpMethod = Constants.getMethod
            
            let (data, response) = try await session.data(for: request)
            guard let httpResponse = response as? HTTPURLResponse,
                  (200...299).contains(httpResponse.statusCode) else {
                throw QRVAuthenticatorError.authFailed
            }
            
            guard let responseObject = try JSONSerialization.jsonObject(with: data) as? [String: Any] else {
                throw QRVAuthenticatorError.invalidResponse
            }
            guard responseObject["code"] == nil else {
                throw QRVAuthenticatorError.authFailed
            }
            guard let expiresInString = responseObject["expires_in"] as? String,
                  let expiresIn = Int(expiresInString),
                  let requestUri = responseObject["request_uri"] as? String,
                  let clientId = responseObject["client_id"] as? String else {
                throw QRVAuthenticatorError.responseParseFailed
            }
            
            return QRVSession(expiresIn: expiresIn, requestUri: requestUri, clientId: clientId)
        }
    }
}

extension QRVAuthenticator {
    private func currentAccessToken() async throws -> String {
        guard let accessToken = try await authEnvironment.getAccessToken(),
              !accessToken.isEmpty else {
            throw QRVAuthenticatorError.missingAccessToken
        }
        return accessToken
    }
}

extension QRVAuthenticator {
    public struct AuthInterceptor: EAPIInterceptor {
        public init() { }
        
        public func interceptRedirection(_ originalRequest: URLRequest, response: HTTPURLResponse, newRequest request: URLRequest) async -> URLRequest? {
            return isAuthRequest(originalRequest) ? nil : request
        }
        
        public func interceptResponse(request: URLRequest, response: HTTPURLResponse, data: Data, retryWith: (URLRequest) async throws -> (Data, HTTPURLResponse)) async throws -> (Data, HTTPURLResponse) {
            guard isAuthRequest(request) else { return (data, response) }
            guard let url = response.url, let location = response.value(forHTTPHeaderField: "Location"), let data = location.data(using: .utf8) else {
                throw QRVAuthenticatorError.missingLocationHeader
            }
            
            var headerFields: [String: String] = [:]
            for (key, value) in response.allHeaderFields {
                if let stringKey = key as? String {
                    headerFields[stringKey] = value as? String
                }
            }
            
            guard let newResponse = HTTPURLResponse(url: url, statusCode: 200, httpVersion: "", headerFields: headerFields) else {
                return (data, response)
            }
            
            return (data, newResponse)
        }
        
        func isAuthRequest(_ request: URLRequest) -> Bool {
            return request.url?.path().lowercased() == Constants.tokenAuthRequestPath
        }
    }
}
