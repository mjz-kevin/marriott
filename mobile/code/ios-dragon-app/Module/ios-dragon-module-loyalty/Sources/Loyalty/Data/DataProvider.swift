//
//  File.swift
//  Loyalty
//
//  Created by Alan Downs on 12/13/24.
//

import Foundation
import Combine
import UXL

protocol DataProvider: Sendable {
    func send(action: DataProviderAction, requestId: String) async throws
    func loginStatePublisher() -> AnyPublisher<LoginState, Never>
    func lookups(by types: [UXLGraph.LookupType]) async throws -> [LookupItem]
}

typealias DataStoreContext = (action: DataProviderAction, requestId: String)

enum DataProviderAction: CustomStringConvertible {
    case logout
    case login(username: String, password: String)
    case enroll(enrollmentInformation: EnrollmentInformation)
    case refreshGuestInformation
    
    var description: String {
        switch self {
        case .logout:
            "Logout"
        case .login:
            "Login"
        case .enroll:
            "Enroll"
        case .refreshGuestInformation:
            "Refresh Guest Information"
        }
    }
}

enum DataProviderError: Error, CustomStringConvertible {
    case logoutError(context: DataStoreContext?, error: Error? = nil)
    case loginError(context: DataStoreContext?, error: Error? = nil)
    case enrollError(context: DataStoreContext?, error: Error? = nil)
    
    
    var description: String {
        switch self {
        case .logoutError(let context, let error):
            return "Context Action: \(context?.action.description ?? "none"), requestId: \(context?.requestId ?? "none") failed to logout error: \(error?.localizedDescription ?? "n/a")"
        case .loginError(let context, let error):
            return "Context Action: \(context?.action.description ?? "none"), requestId: \(context?.requestId ?? "none") failed to login: \(error?.localizedDescription ?? "n/a")"
        case .enrollError(let context, let error):
            return "Context Action: \(context?.action.description ?? "none"), requestId: \(context?.requestId ?? "none") enrollment error: \(error?.localizedDescription ?? "n/a")"
        }
    }
}
