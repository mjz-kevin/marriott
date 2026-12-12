//
//  Error+NetworkFailure.swift
//  Common
//

import Foundation

public extension Error {
    /// `true` when this error (or a nested underlying error) is a timeout or lost network.
    var isNetworkFailure: Bool {
        isNetworkFailure(depth: 0)
    }

    fileprivate func isNetworkFailure(depth: Int) -> Bool {
        guard depth < 4 else { return false }

        if let urlError = self as? URLError, urlError.isConnectivityFailure {
            return true
        }

        let nsError = self as NSError
        if nsError.domain == NSURLErrorDomain,
           URLError(URLError.Code(rawValue: nsError.code)).isConnectivityFailure {
            return true
        }
        if nsError.domain == NSPOSIXErrorDomain {
            switch nsError.code {
            case Int(ETIMEDOUT), Int(ECONNRESET), Int(ECONNREFUSED), Int(ENETUNREACH):
                return true
            default:
                break
            }
        }
        if let underlying = nsError.userInfo[NSUnderlyingErrorKey] as? Error {
            return underlying.isNetworkFailure(depth: depth + 1)
        }
        return false
    }
}

private extension URLError {
    var isConnectivityFailure: Bool {
        switch code {
        case .timedOut,
             .notConnectedToInternet,
             .networkConnectionLost,
             .cannotConnectToHost,
             .cannotFindHost,
             .dnsLookupFailed:
            true
        default:
            false
        }
    }
}
