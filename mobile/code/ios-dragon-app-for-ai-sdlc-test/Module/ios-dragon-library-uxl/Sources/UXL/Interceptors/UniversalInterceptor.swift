//
//  UniversalHeaderInterceptor.swift
//  UXLHarnessApp
//
//  Created by Matt Shedlick on 10/24/2023.
//  Modified by Bain Kennedy on 12/10/2024.
//

import Foundation
import Apollo
import ApolloAPI
import SwiftUI
import Common

struct UniversalHeaderInterceptor: GraphQLInterceptor {
    static let defaultAcceptLanguageValue = "zh-CN"
    
    func intercept<Request>(request: Request, next: @Sendable (Request) async -> Apollo.InterceptorResultStream<Request>) async throws -> Apollo.InterceptorResultStream<Request> where Request : Apollo.GraphQLRequest {
        
        var mutatingRequest = request
            
        // Add Basic Header
        mutatingRequest.addHeader(name: "x-device-id", value: BaseFoundation.deviceIdentifier)
        mutatingRequest.addHeader(name: "x-request-id", value: UUID().uuidString)
        mutatingRequest.addHeader(name: "Accept", value: "application/json")
        mutatingRequest.addHeader(name: "Accept-Language", value: TaskLocal.requestLocale.acceptLanguageValue ?? Self.defaultAcceptLanguageValue)
           
        let userAgent = await Self.userAgent
        mutatingRequest.addHeader(name: "User-Agent", value: userAgent)
        return await next(mutatingRequest)
    }
    
    // User-Agent Header; see http://www.w3.org/Protocols/rfc2616/rfc2616-sec14.html#sec14.43
    @MainActor
    static let userAgent: String = {
        let executable = Bundle.main.infoDictionary?["com.marriott.ios.china.userAgentBase"] ?? Bundle.main.infoDictionary?[kCFBundleExecutableKey as String] ?? Bundle.main.infoDictionary?[kCFBundleIdentifierKey as String] ?? "Unknown executable name"
        let appVersion = Bundle.main.infoDictionary?["CFBundleShortVersionString"] ?? Bundle.main.infoDictionary?[kCFBundleVersionKey as String] ?? "Unknown version"
#if os(iOS)
        let model = UIDevice.current.model
        let systemVersion = UIDevice.current.systemVersion
        let scale = String(format: "%0.2f", UIScreen.main.scale)
        return "\(executable)/\(appVersion) (\(model); iOS \(systemVersion); Scale/\(scale))"
#elseif os(watchOS)
        let model = WKInterfaceDevice.current.model
        let systemVersion = WKInterfaceDevice.current.systemVersion
        let scale = String(format: "%0.2f", WKInterfaceDevice.main.screenScale)
        return "\(executable)/\(appVersion) (\(model); watchOS \(systemVersion); Scale/\(scale)"
#elseif os(macOS)
        let systemVersion = NSProcessInfo.operatingSystemVersionString
        return "\(executable)/\(appVersion) (\(model); Mac OS X \(systemVersion)"
#else
        return ""
#endif
    }()
    
}


// TODO: move to common
public extension Locale {
    
    static let defaultLocale = Locale(languageCode: .chinese, languageRegion: .chinaMainland)
    
    static let supportedLocales: [Locale] = [
        Locale(languageCode: .chinese, languageRegion: .chinaMainland),
        Locale(languageCode: .english, languageRegion: .unitedStates)
    ]
    
    static let currentAppLocale: Locale = {
        let match = supportedLocales.first { Locale.current.language.languageCode == $0.language.languageCode }
        return match ?? defaultLocale
    }()
    
    var acceptLanguageValue: String? {
        guard let languageCode = language.languageCode?.identifier,
              let languageRegion = region?.identifier else {
            return nil
        }
        return "\(languageCode)-\(languageRegion)"
    }
    
}


//struct UniversalHeaderInterceptor: HTTPInterceptor {
//
//    var id: String = UUID().uuidString
//
//    var basicCredential: BasicCredential
//

//

//
//
//    func intercept(request: URLRequest, next: (URLRequest) async throws -> HTTPResponse) async throws -> HTTPResponse {
//
//        let operationName = type(of: request.operation).operationName
//
//        // append the operation name to the end of the endpoint if missing
//        // We go into this block on a first time through and skip it on retries
//        // which originate from the interceptor chain (i.e. those due
//        // to access and refresh token fetches happening in line).
//        // NB this does not work for access token refreshes which have
//        // been cancelled immediately above.
//        if !request.graphQLEndpoint.path.contains(operationName) {
//            request.graphQLEndpoint = request.graphQLEndpoint
//                .appendingPathComponent("query")
//                .appendingPathComponent(operationName)
//
//        }
//
////        request.addHeader(name: "Authorization", value: basicCredential.basicAuthHeader)
////        request.addHeader(name: "Accept", value: "application/json")
//        request.addHeader(name: "apollographql-client-name", value: basicCredential.clientId)
//
//        // Add Basic Header
//        request.addHeader(name: "X-Device-ID", value: BaseFoundation.deviceIdentifier)
//        // UXL has informed us this should always be the constant string "marriott_ios_client",
//        // unrelated to the client ID in the Basic auth header
//        // client-version should be the app version.
//        let appVersion = Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "Test"
//
//        request.addHeader(name: "apollographql-client-version", value: appVersion)
//        request.addHeader(name: "x-request-id", value: UUID().uuidString)
//        request.addHeader(name: "graphql-operation-name", value: operationName)
//        var targetLocale: Locale
//        if let context = request.context as? UXLRequestContext,
//           let locale = context.locale {
//            targetLocale = locale
//        } else {
//            targetLocale = Locale.currentAppLocale
//        }
//        request.addHeader(name: "Accept-Language", value: targetLocale.acceptLanguageValue ?? Self.defaultAcceptLanguageValue)
//
//        chain.proceedAsync(request: request, response: response, interceptor: self, completion: completion)
//    }
//
//}

