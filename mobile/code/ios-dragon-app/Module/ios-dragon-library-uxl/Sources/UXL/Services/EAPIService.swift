//
// EAPIService
// UXL
//
// Created by Bain Kennedy on 03/31/25
//

import Foundation
import Common

public protocol EAPIRawBodyProviding {
    func formURLEncodedBody() throws -> (data: Data, contentType: String)
}

// If the params of body need to be formated as application/x-www-form-urlencoded(not JSON), wrap the parameters with this type
public struct EAPIFormURLEncodedBody: Codable, Sendable, EAPIRawBodyProviding {
    public let parameters: [String: String]

    public init(_ parameters: [String: String]) {
        self.parameters = parameters
    }

    public func formURLEncodedBody() throws -> (data: Data, contentType: String) {
        let encoded = parameters
            .sorted(by: { $0.key < $1.key })
            .map { key, value in
                "\(Self.escape(key))=\(Self.escape(value))"
            }
            .joined(separator: "&")

        guard let data = encoded.data(using: .utf8) else {
            throw EAPIError.requestFailed
        }
        return (data, "application/x-www-form-urlencoded; charset=utf-8")
    }

    private static func escape(_ string: String) -> String {
        let allowed = CharacterSet(charactersIn: "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~")
        let escaped = string.addingPercentEncoding(withAllowedCharacters: allowed) ?? string
        return escaped.replacingOccurrences(of: "%20", with: "+")
    }
}

public protocol HasDefaultValue {
    static var defaultValue: Self { get }
}

extension Optional: HasDefaultValue {
    public static var defaultValue: Optional<Wrapped> { .none }
}

public protocol RestAsync: Sendable {
    func request<RES: Codable>(method: HTTPMethod, path: String, headers: [String: String]?, params: [String: String]?, cachePolicy: NSURLRequest.CachePolicy) async -> Result<RES, EAPIError>
    func request<REQ: Codable, RES: Codable>(method: HTTPMethod, path: String, headers: [String: String]?, params: [String: String]?, body: REQ?) async -> Result<RES, EAPIError>
    func requestSecurity<RES: Codable>(method: HTTPMethod, path: String, headers: [String: String]?, params: [String: String]?) async -> Result<RES, EAPIError>
    func requestSecurity<REQ: Codable, RES: Codable>(method: HTTPMethod, path: String, headers: [String: String]?, params: [String: String]?, body: REQ?) async -> Result<RES, EAPIError>
}

public extension RestAsync {
    func request<RES: Codable>(method: HTTPMethod, path: String,  params: [String: String]?, cachePolicy: NSURLRequest.CachePolicy = .useProtocolCachePolicy) async -> Result<RES, EAPIError> {
        await request(method: method, path: path, headers: nil, params: params, cachePolicy: cachePolicy)
    }
    func request<REQ: Codable, RES: Codable>(method: HTTPMethod, path: String, params: [String: String]?, body: REQ?) async -> Result<RES, EAPIError> {
        await request(method: method, path: path, headers: nil, params: params, body: body)
    }
    func requestSecurity<RES: Codable>(method: HTTPMethod, path: String,  params: [String: String]?) async -> Result<RES, EAPIError> {
        await requestSecurity(method: method, path: path, headers: nil, params: params)
    }
    func requestSecurity<REQ: Codable, RES: Codable>(method: HTTPMethod, path: String, params: [String: String]?, body: REQ?) async -> Result<RES, EAPIError> {
        await requestSecurity(method: method, path: path, headers: nil, params: params, body: body)
    }
}

public enum EAPIError: Error {
    case unknownHost
    case invalidURL
    case requestFailed//(Error)
    case invalidResponse
    case httpError(statusCode: Int, data: Data?)
    case decodingFailed(Error)
    case encodingFailed(Error)
}

public enum HTTPMethod: String, Hashable, Sendable {
    case GET
    case POST
    case PATCH
    case PUT
    case DELETE
}

struct EmptyBody: Codable { }

// We may want to make this a class so that we can have weak references to some items like ApolloGQLService
final class EAPIService: Sendable, RestAsync {
    let host: String
    let scheme: String
    let port: Int?

    let basicCredential: BasicCredential
    let credentialManager: CredentialManager

    let refreshOperation: ApolloCredentialRefreshOperation?
    let session: URLSession
    let interceptorPipeline: EAPIInterceptorPipeline

    var acceptLanguage: String {
        Locale.currentAppLocale.acceptLanguageValue ?? "zh-CN"
    }

    init(graphURL: String, basicCredential: BasicCredential, credentialManager: CredentialManager, refreshOperation: ApolloCredentialRefreshOperation? = nil, interceptors: [EAPIInterceptor]) throws {
        guard let components = URLComponents(string: graphURL), let host = components.host else { throw EAPIError.unknownHost }
        self.host = host
        self.scheme = components.scheme ?? "https"
        self.port = components.port

        self.basicCredential = basicCredential
        self.credentialManager = credentialManager
        self.refreshOperation = refreshOperation
        self.interceptorPipeline = EAPIInterceptorPipeline(interceptors: interceptors)

        // TODO need to wire up for things like Cert Pinnings
        self.session = URLSession.shared
    }

    private func constructUrl(path: String, params: [String: String]?) throws -> URL {
        var constructor = URLComponents()

        constructor.scheme = scheme
        constructor.host = host
        constructor.port = port
        constructor.path = path

        if let params {
            let queryItems = params.map { URLQueryItem(name: $0.key, value: $0.value) }
            constructor.queryItems = queryItems
        }

        guard let url = constructor.url else { throw EAPIError.invalidURL }

        return url
    }

    func request<RES: Codable>(method: HTTPMethod,
                               path: String,
                               headers: [String: String]?,
                               params: [String : String]? = nil,
                               cachePolicy: NSURLRequest.CachePolicy = .useProtocolCachePolicy) async -> Result<RES, EAPIError> {
        let emptyBody: EmptyBody? = nil

        return await request(method: method,
                             path: path,
                             headers: headers,
                             params: params,
                             body: emptyBody,
                             retryOnUnauthorized: true,
                             cachePolicy: cachePolicy)
    }

    func request<REQ: Codable, RES: Codable>(method: HTTPMethod,
                                             path: String,
                                             headers: [String: String]?,
                                             params: [String: String]? = nil,
                                             body: REQ) async -> Result<RES, EAPIError> {
        return await request(method: method,
                        path: path,
                        headers: headers,
                        params: params,
                        body: body,
                        retryOnUnauthorized: true)
    }

    func requestSecurity<RES: Codable>(method: HTTPMethod,
                                       path: String,
                                       headers: [String: String]?,
                                       params: [String: String]?) async -> Result<RES, EAPIError> {
        let emptyBody: EmptyBody? = nil
        return await request(method: method,
                             path: path,
                             headers: headers,
                             params: params,
                             body: emptyBody,
                             retryOnUnauthorized: true)
    }

    func requestSecurity<REQ, RES>(method: HTTPMethod,
                                   path: String,
                                   headers: [String : String]?,
                                   params: [String : String]?,
                                   body: REQ?) async -> Result<RES, EAPIError> where REQ : Decodable, REQ : Encodable, RES : Decodable, RES : Encodable {
        return await request(method: method,
                        path: path,
                        headers: headers,
                        params: params,
                        body: body,
                        retryOnUnauthorized: true)
    }



    // TODO: Handle Localization for Accpet-Language
    // TODO: Rules for X-Device-Tracking-Token
    // TODO: Retry on need to refresh auth token
    // TODO: Better invalidResponse Data handling
    func request<REQ: Codable, RES: Codable>(method: HTTPMethod = .GET,
                                             path: String,
                                             headers: [String: String]? = nil,
                                             params: [String: String]? = nil,
                                             body: REQ? = nil,
                                             retryOnUnauthorized: Bool,
                                             cachePolicy: NSURLRequest.CachePolicy = .useProtocolCachePolicy) async -> Result<RES, EAPIError> {
        guard let requestURL = try? constructUrl(path: path, params: params) else {
            return .failure(.invalidURL)
        }

        var urlRequest = URLRequest(url: requestURL, cachePolicy: cachePolicy, timeoutInterval: 30.0)

        urlRequest.httpMethod = method.rawValue

        // Headers to ADD
        urlRequest.setValue(BaseFoundation.deviceIdentifier, forHTTPHeaderField: "X-Device-ID")
        urlRequest.setValue("", forHTTPHeaderField: "X-Device-Tracking-Token")
        urlRequest.setValue(acceptLanguage, forHTTPHeaderField: "Accept-Language")
        urlRequest.setValue(UUID().uuidString, forHTTPHeaderField: "MessageID")

        do {
            if basicCredential.needsAuthHeader {
                urlRequest.setValue(try await currentAuthHeaderValue(), forHTTPHeaderField: URLRequest.HeaderKey.Authorization)
            }
        } catch {
            UXLUtility.log("Could not fetch Authentication Header", .error)
            return .failure(.requestFailed)
        }

        if let body, type(of: body) != EmptyBody?.self {
            do {
                if let rawBody = body as? EAPIRawBodyProviding {
                    let result = try rawBody.formURLEncodedBody()
                    urlRequest.httpBody = result.data
                    urlRequest.setValue(result.contentType, forHTTPHeaderField: "Content-Type")
                } else {
                    let httpBodyData = try JSONEncoder().encode(body)
                    urlRequest.httpBody = httpBodyData
                    urlRequest.setValue("application/json", forHTTPHeaderField: "Content-Type")
                }
            } catch {
                return .failure(.encodingFailed(error))
            }
        }

        if let headers {
            for (key, value) in headers {
                urlRequest.setValue(value, forHTTPHeaderField: key)
            }
        }
        let modifiedURLRequest: URLRequest
        do {
            modifiedURLRequest = try await interceptorPipeline.perform(urlRequest)
        } catch {
            return .failure(.requestFailed)
        }

        let delegate = EAPISessionTaskDelegate(interceptorPipeline: interceptorPipeline)
        guard let (rawData, rawResponse) = try? await session.data(for: modifiedURLRequest, delegate: delegate) else {
            return .failure(.requestFailed)
        }

        guard let rawHTTPResponse = rawResponse as? HTTPURLResponse else {
            return .failure(.invalidResponse)
        }

        let (data, httpResponse): (Data, HTTPURLResponse)
        do {
            (data, httpResponse) = try await interceptorPipeline.processResponse(
                request: modifiedURLRequest,
                response: rawHTTPResponse,
                data: rawData,
                retryWith: { retryRequest in
                    let finalRequest = try await interceptorPipeline.perform(retryRequest)
                    guard
                        let (retryData, retryURLResponse) = try? await session.data(for: finalRequest),
                        let retryHTTPResponse = retryURLResponse as? HTTPURLResponse
                    else {
                        throw EAPIError.requestFailed
                    }
                    return try await interceptorPipeline.processResponse(
                        request: finalRequest,
                        response: retryHTTPResponse,
                        data: retryData,
                        retryWith: { _ in
                            throw EAPIError.requestFailed
                        }
                    )
                }
            )
        } catch {
            return .failure(.requestFailed)
        }

        if httpResponse.statusCode == 204 {
            return .success(UXLEmptyResponse() as! RES)
        } else if (200...299).contains(httpResponse.statusCode) {
            if let data = data as? RES { return .success(data) }
            do {
                let decoder = JSONDecoder()

                decoder.dateDecodingStrategy = .custom { decoder throws -> Date in
                    let container = try decoder.singleValueContainer()
                    let raw = try container.decode(String.self)

                    if let date = DateParser.parse(raw) {
                        return date
                    } else {
                        // give a clear DecodingError if nothing matched
                        throw DecodingError.dataCorruptedError(
                            in: container,
                            debugDescription: "Invalid date format: “\(raw)”"
                        )
                    }
                }

                let items = try decoder.decode(RES.self, from: data)
                return .success(items)
            } catch let error {
                return .failure(.decodingFailed(error))
            }
        } else if httpResponse.statusCode == 401 && retryOnUnauthorized {
            guard let refreshOperation else {
                return .failure(.httpError(statusCode: 401, data: data))
            }
            do {
                let _ = try await refreshOperation.handleRefresh()

                // Try the request after refreshing, retryOnauthorized must be set to false
                return await request(
                    method: method,
                    path: path,
                    headers: headers,
                    params: params,
                    body: body,
                    retryOnUnauthorized: false
                ) // must be false to stop
            } catch {
                return .failure(.httpError(statusCode: 401, data: data))
            }
        } else {
            return .failure(.httpError(statusCode: httpResponse.statusCode, data: data))
        }
    }

    func currentAuthHeaderValue() async throws -> String {
        guard let accessToken = try await self.credentialManager.getAccessToken() else {
            return basicCredential.basicAuthHeader
        }

        return "Bearer \(accessToken)"
    }
}

final class EAPISessionTaskDelegate: NSObject, URLSessionTaskDelegate {
    
    let interceptorPipeline: EAPIInterceptorPipeline
    
    init(interceptorPipeline: EAPIInterceptorPipeline) {
        self.interceptorPipeline = interceptorPipeline
    }
    
    func urlSession(_ session: URLSession, task: URLSessionTask, willPerformHTTPRedirection response: HTTPURLResponse, newRequest request: URLRequest) async -> URLRequest? {
        guard let originalRequest = task.currentRequest else { return request }
        return await interceptorPipeline.interceptRedirection(originalRequest, response: response, newRequest: request)
    }
}

public struct UXLEmptyResponse: Codable {}

public protocol EAPIInterceptor: Sendable {
    
    func interceptRedirection(_ originalRequest: URLRequest, response: HTTPURLResponse, newRequest request: URLRequest) async -> URLRequest?
    
    func interceptRequest(_ request: URLRequest) async throws -> URLRequest

    func interceptResponse(
        request: URLRequest,
        response: HTTPURLResponse,
        data: Data,
        retryWith: @Sendable (URLRequest) async throws -> (Data, HTTPURLResponse)
    ) async throws -> (Data, HTTPURLResponse)
}

public extension EAPIInterceptor {
    func interceptRedirection(_ originalRequest: URLRequest, response: HTTPURLResponse, newRequest request: URLRequest) async -> URLRequest? {
        request
    }
    
    func interceptRequest(_ request: URLRequest) async throws -> URLRequest {
        request
    }

    func interceptResponse(
        request: URLRequest,
        response: HTTPURLResponse,
        data: Data,
        retryWith: @Sendable (URLRequest) async throws -> (Data, HTTPURLResponse)
    ) async throws -> (Data, HTTPURLResponse) {
        (data, response)
    }
}

public final class EAPIInterceptorPipeline: Sendable {
    private let interceptors: [EAPIInterceptor]

    init(interceptors: [EAPIInterceptor]) {
        self.interceptors = interceptors
    }

    func interceptRedirection(_ originalRequest: URLRequest, response: HTTPURLResponse, newRequest request: URLRequest) async -> URLRequest? {
        for intercepter in interceptors {
            let result = await intercepter.interceptRedirection(originalRequest, response: response, newRequest: request)
            if result != request {
                return result
            }
        }
        return request
    }
    
    func perform(_ request: URLRequest) async throws -> URLRequest {
        var modifiedRequest = request
        for interceptor in interceptors {
            modifiedRequest = try await interceptor.interceptRequest(modifiedRequest)
        }
        return modifiedRequest
    }

    func processResponse(
        request: URLRequest,
        response: HTTPURLResponse,
        data: Data,
        retryWith: @Sendable (URLRequest) async throws -> (Data, HTTPURLResponse)
    ) async throws -> (Data, HTTPURLResponse) {
        var current = (data, response)
        for interceptor in interceptors {
            let (d, r) = current
            current = try await interceptor.interceptResponse(
                request: request,
                response: r,
                data: d,
                retryWith: retryWith
            )
        }
        return current
    }
}
