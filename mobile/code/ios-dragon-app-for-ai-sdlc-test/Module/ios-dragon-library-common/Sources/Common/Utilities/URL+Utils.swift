//
//  URL+Utils.swift
//  Common
//
//  Created by Ethan on 2025/10/27.
//

import Foundation

public extension URL {

    var queryParameters: [String: String?] {
        guard let components = URLComponents(url: self, resolvingAgainstBaseURL: false) else { return [:] }
        return components.queryParameters
    }

    var compactQueryParameters: [String: String] {
        queryParameters.compactMapValues({ $0 })
    }
    
    var isHttpsURL: Bool {
        return scheme?.lowercased() == "https"
    }
    
    var hasFragment: Bool {
        guard let fragment = fragment(percentEncoded: false), !fragment.isEmpty else { return false }
        return true
    }
    
    var withoutFragment: URL? {
        var components = URLComponents(url: self, resolvingAgainstBaseURL: false)
        components?.fragment = nil
        return components?.url
    }

    /// Whether this URL uses an HTTP or HTTPS scheme (i.e. a web URL).
    var isWebURL: Bool {
        scheme == "https" || scheme == "http"
    }
    
    var lowercasedQueryParameters: [String: String] {
        compactQueryParameters.reduce(into: [String: String]()) { result, pair in
            result[pair.key.lowercased()] = pair.value
        }
    }
}

extension URL {
    public init(cachePath: String) {
        self = AppContentConfigManager.shared.configuration.cacheHostURL.appending(path: cachePath)
    }
}

private extension URLComponents {

    var queryParameters: [String: String?] {
        (queryItems ?? []).reduce(into: [String: String?](), { $0[$1.name] = $1.value })
    }
}
