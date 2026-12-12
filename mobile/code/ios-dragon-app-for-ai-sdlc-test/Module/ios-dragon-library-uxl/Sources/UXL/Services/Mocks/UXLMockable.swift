//
//  UXLMockable.swift
//  UXL
//
//  Created by Bain Kennedy on 10/17/25.
//


import Foundation
import SwiftUI
import Apollo
import Common


// MARK: - Base Protocol

public protocol UXLMockable: Sendable {
    associatedtype Query: GraphQLOperation

    /// A default mock result string (static fallback)
    static var mockResultString: String { get }

    /// Customize the mock result string dynamically based on the query
    func mock(from query: Query) -> String
    
    init()
}

public extension UXLMockable {
    func mock(from query: Query) -> String {
        Self.mockResultString
    }
    
    static func mockedGraphResult(for query: Query) -> GraphQLResponse<Query> {
        let semaphore = DispatchSemaphore(value: 0)
        
        var graphQLResult: GraphQLResponse<Query>? = nil
       
        let jsonString = Self.mockResultString
        
        return try! Task.immediateDetachedTask {
            return try await GraphQLResponse<Query>.mockedJSONResponse(for: query, jsonString: jsonString)
        }
    }
}

// MARK: - Type-Erased Wrapper for Mocking

public protocol AnyMockHandler: Sendable {
    func canHandle(_ query: any GraphQLOperation) -> Bool
    func handle(_ query: any GraphQLOperation) -> String
}

public struct MockHandler<T: UXLMockable>: AnyMockHandler {
    public init() {}

    public func canHandle(_ query: any GraphQLOperation) -> Bool {
        return query is T.Query
    }

    public func handle(_ query: any GraphQLOperation) -> String {
        guard let typedQuery = query as? T.Query else {
            return "// Failed to cast query to expected type"
        }
        let mock = T()
        return mock.mock(from: typedQuery)
    }
}


// MARK: - Registry and Resolver

public struct UXLMockRegistry: Sendable {
    let mocks: [AnyMockHandler]
    
    public init(mockables: [AnyMockHandler] = UXLMockRegistry.defaultMockables) {
        self.mocks = mockables
    }
    
    public func mockResult<Operation: GraphQLOperation>(for query: Operation) -> GraphQLResponse<Operation> {
        
        guard let mockString = resolveMock(for: query) else {
            fatalError("Could not resolve Mock")
        }
        
        let semaphore = DispatchSemaphore(value: 0)
        
        return try! Task.immediateDetachedTask {
            return try await GraphQLResponse.mockedJSONResponse(for: query, jsonString: mockString)
        }
    }
    
    
    private func resolveMock(for query: any GraphQLOperation) -> String? {
        for handler in mocks {
            if handler.canHandle(query) {
                return handler.handle(query)
            }
        }
        return nil
    }
}



// MARK: - Preview Trait System

public protocol UXLMockTrait {
    var mockables: [AnyMockHandler] { get }
}

public struct MockTrait: UXLMockTrait {
    public let mockables: [AnyMockHandler]
    
    public init(mockables: [AnyMockHandler]) {
        self.mockables = mockables
    }
    
    public init(_ mockableTypes: [any UXLMockable.Type]) {
        // We'll use runtime type information to create the appropriate handlers
        var handlers: [AnyMockHandler] = []
        
        for mockableType in mockableTypes {
            // Create a wrapper that knows how to create handlers for this specific type
            let handler = TypeErasedMockHandler(mockableType: mockableType)
            handlers.append(handler)
        }
        
        self.mockables = handlers
    }
}

// A wrapper that can create mock handlers for any UXLMockable type at runtime
private struct TypeErasedMockHandler: AnyMockHandler {
    let mockableType: any UXLMockable.Type
    
    init(mockableType: any UXLMockable.Type) {
        self.mockableType = mockableType
    }
    
    func canHandle(_ query: any GraphQLOperation) -> Bool {
        // We need to check if the query matches the associated Query type
        // This is tricky with existential types, so we'll use a helper
        return mockableType.canHandleQuery(query)
    }
    
    func handle(_ query: any GraphQLOperation) -> String {
        return mockableType.handleQuery(query)
    }
}

// Extension to help with type erasure
extension UXLMockable {
    static func canHandleQuery(_ query: any GraphQLOperation) -> Bool {
        return query is Query
    }
    
    static func handleQuery(_ query: any GraphQLOperation) -> String {
        guard let typedQuery = query as? Query else {
            return "// Failed to cast query to expected type"
        }
        let mock = Self()
        return mock.mock(from: typedQuery)
    }
}



public extension UXLMockRegistry {
    
    nonisolated(unsafe) private static var _defaultMockables: [AnyMockHandler] = []
    
    static var defaultMockables: [AnyMockHandler] {
        get { _defaultMockables }
        set { _defaultMockables = newValue }
    }
    
    /// Apply a mock trait - typically used in preview traits
    static func apply(trait: UXLMockTrait) {
        _defaultMockables = trait.mockables
    }
    
    /// Convenience method for applying multiple mock types directly with an array
    static func setMockables(_ mockableTypes: [any UXLMockable.Type]) {
        let trait = MockTrait(mockableTypes)
        _defaultMockables = trait.mockables
    }
    
    /// Completely replace the default mockables
    static func setDefaultMockables(_ mockables: [AnyMockHandler]) {
        _defaultMockables = mockables
    }
    
    /// Reset to empty mockables
    static func resetToDefaults() {
        _defaultMockables = []
    }
    
    /// Helper method to create a registry from a collection of mockables
    /// Modules can use this to create their own default registries
    static func registry(with mockables: [AnyMockHandler]) -> UXLMockRegistry {
        return UXLMockRegistry(mockables: mockables)
    }
    
    /// Helper method to create a registry from mockable types
    /// Modules can use this to create their own default registries
    static func registry(with mockableTypes: [any UXLMockable.Type]) -> UXLMockRegistry {
        let trait = MockTrait(mockableTypes)
        return UXLMockRegistry(mockables: trait.mockables)
    }
}
