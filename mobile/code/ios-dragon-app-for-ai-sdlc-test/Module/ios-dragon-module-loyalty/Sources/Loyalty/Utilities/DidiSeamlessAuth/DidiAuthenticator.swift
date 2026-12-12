//
//  DidiAuthenticator.swift
//  CommonData
//
//  Created by iwang632 on 2026/5/27.
//

import Foundation
import SwiftUI

public struct DidiAuthenticator {
    private let accessToken: String
    private let basicAuth: String
    private let webPageRedirectionUrl: String
    private let urlSession: URLSession

    private static var destinationURLPath: String {
        #if DEBUG
        Constants.destinationDevURL
        #else
        Constants.destinationProdURL
        #endif
    }
    
    private static var didiAuthErrorURLPath: String {
        destinationURLPath.appending(DidiAuthenticator.Constants.sessionRequestErrorPath)
    }
    
    public static var benefitsURLPath: String {
        if var destinationURLComponents: URLComponents = .init(string: destinationURLPath) {
            destinationURLComponents.queryItems = [
                .init(name: Constants.utmSource, value: Constants.utmSourceValue),
                .init(name: Constants.utmMedium, value: Constants.utmMediumValue),
                .init(name: Constants.utmCampaign, value: Constants.utmCampaignValue)
            ]
            return destinationURLComponents.url?.absoluteString ?? destinationURLPath
        }
        return destinationURLPath
    }
    
    public static func isDidiDestinationURL(with url: String) -> Bool {
        url.lowercased().hasPrefix(Self.destinationURLPath.lowercased())
    }

    public init(
        accessToken: String,
        basicAuth: String,
        webPageRedirectionUrl: String? = nil,
        urlSession: URLSession = .shared
    ) {
        self.accessToken = accessToken
        self.basicAuth = basicAuth
        self.webPageRedirectionUrl = webPageRedirectionUrl ?? Self.destinationURLPath
        self.urlSession = urlSession
    }

    /// POST `/api/auth/v1/seamless-auth/authorize` and return the `redirectUrl` from the JSON body.
    public func authenticate() async -> URL? {
        guard let errorURL: URL = .init(string: Self.didiAuthErrorURLPath),
              let baseURL = Self.resolveSessionRequestBaseURL() else { return nil }
        do {
            let url = baseURL.appending(path: Constants.sessionRequestPath)
            
            var request = URLRequest(url: url)
            request.httpMethod = Constants.postMethod
            request.timeoutInterval = Constants.sessionTimeout
            request.setValue(Constants.postClientContentTypeHeaderValue, forHTTPHeaderField: Constants.postClientContentTypeHeader)
            request.setValue(Constants.postClientIDHeaderValue, forHTTPHeaderField: Constants.postClientIDHeader)
            request.setValue(basicAuth, forHTTPHeaderField: Constants.postClientAuthorizationHeader)
            
            let requestBody = DidiAuthenticateRequestSession(
                webPageRedirectionUrl: webPageRedirectionUrl,
                accessToken: accessToken,
                clientId: Constants.requestClientId
            )
            request.httpBody = try JSONEncoder().encode(requestBody)
            
            let (data, response) = try await urlSession.data(for: request)
            guard let httpResponse = response as? HTTPURLResponse,
                  (200...299).contains(httpResponse.statusCode) else {
                return errorURL
            }
            
            let session = try JSONDecoder().decode(DidiAuthenticateSession.self, from: data)
            guard let redirectUrlString = session.redirectUrl,
                  let redirectUrl = URL(string: redirectUrlString) else {
                return errorURL
            }
            return redirectUrl
        } catch is CancellationError {
            return nil
        } catch {
            return errorURL
        }
    }

    private static func resolveSessionRequestBaseURL() -> URL? {
        let urlString: String = {
            #if DEBUG
            Constants.apiDevURL
            #else
            Constants.apiProdURL
            #endif
        }()
        return URL(string: urlString)
    }
}

extension DidiAuthenticator {
    enum Constants {
        static let postMethod = "POST"
        static let sessionTimeout: TimeInterval = 30

        static let apiDevURL = "https://travelpartner-api-stg.marriott.com.cn"
        static let apiProdURL = "https://travelpartner-api.marriott.com.cn"
        static let destinationDevURL = "https://travelpartner-stg.marriott.com.cn/didi"
        static let destinationProdURL = "https://travelpartner.marriott.com.cn/didi"

        static let sessionRequestPath = "/api/auth/v1/seamless-auth/authorize"
        static let sessionRequestErrorPath = "/auth-error"

        static let postClientAuthorizationHeader = URLRequest.HeaderKey.Authorization
        /// Matches curl: `-H 'client_id: ios_app'`
        static let postClientIDHeader = "client_id"
        static let postClientIDHeaderValue = "ios_app"
        static let postClientContentTypeHeader = "Content-Type"
        static let postClientContentTypeHeaderValue = "application/json"

        // a temporary client id, will change to 'cn_marriott_alliance' in the future
        static let requestClientId = "marriott_mcom"
        static let utmSource = "utm_source"
        static let utmSourceValue = "app_ios"
        static let utmMedium = "utm_medium"
        static let utmMediumValue = "memberbenefit"
        static let utmCampaign = "utm_campaign"
        static let utmCampaignValue = "didi2026"
    }

    struct DidiAuthenticateSession: Codable, Sendable {
        var redirectUrl: String?
    }

    struct DidiAuthenticateRequestSession: Codable, Sendable {
        var webPageRedirectionUrl: String
        var accessToken: String
        var clientId: String
    }
}
