//
//  File.swift
//  Loyalty
//
//  Created by Alan Downs on 12/13/24.
//

import Foundation
import Combine
import UXL

final class MockDataStore: DataProvider {
    func lookups(by types: [UXL.UXLGraph.LookupType]) async throws -> [LookupItem] {
        return []
    }
    
    func send(action: DataProviderAction, requestId: String) async throws {
        
    }
    
    func loginStatePublisher() -> AnyPublisher<LoginState, Never> {
        Empty().eraseToAnyPublisher()
    }
}
