//
//  GraphQLProvider.swift
//  UXL
//
//  Created by Alan Downs on 11/15/24.
//

import Foundation
import Apollo
import Combine

/// Interface for an apollo/graphql service
public protocol GraphQLProvider: AnyObject, FetcherAsync { }

public protocol FetcherAsync: ApolloAsync, RestAsync { }

/// Interface for apollo async support - Apollo 2.0 native async/await API
public protocol ApolloAsync: Sendable {
    // Single response fetch - most common case
    func fetch<Query: GraphQLQuery>(query: Query, cachePolicy: CachePolicy.Query.SingleResponse?, requestConfiguration: RequestConfiguration?) async throws -> GraphQLResponse<Query> where Query.ResponseFormat == SingleResponseFormat
    
    // Stream fetch for incremental responses (@defer, cacheAndNetwork, etc.)
    func fetchStream<Query: GraphQLQuery>(query: Query) throws -> AsyncThrowingStream<GraphQLResponse<Query>, Error>

    // Stream fetch with fetch behavior
    func fetchStream<Query: GraphQLQuery>(query: Query, fetchBehavior: FetchBehavior) throws -> AsyncThrowingStream<GraphQLResponse<Query>, Error>

    // Mutation perform
    func perform<Mutation: GraphQLMutation>( mutation: Mutation, requestConfiguration: RequestConfiguration? ) async throws -> GraphQLResponse<Mutation> where Mutation.ResponseFormat == SingleResponseFormat
}

public extension ApolloAsync {
    func fetch<Query:GraphQLQuery>(query: Query, cachePolicy: CachePolicy.Query.SingleResponse = .networkOnly) async throws -> GraphQLResponse<Query> where Query.ResponseFormat == SingleResponseFormat {
        return try await fetch(query: query, cachePolicy: cachePolicy, requestConfiguration: .init(requestTimeout: 20, writeResultsToCache: cachePolicy != .networkOnly))
    }
    
    func perform<Mutation: GraphQLMutation>(mutation: Mutation) async throws -> GraphQLResponse<Mutation> where Mutation.ResponseFormat == SingleResponseFormat {
        return try await perform(mutation: mutation, requestConfiguration: .init(requestTimeout: 30, writeResultsToCache: false))
    }
}


/// Errors emitted by a GraphQLService implementation
public enum GraphQLServiceError: Error {
    case nilSelf
    case invalidURL
    case responseDataMissing
    case sdkError
}



// MARK: - Apollo 2.0 Adapter Extensions
struct ContextIdentifier: Identifiable {
    let id: UUID
}

extension TaskLocal where Value == ContextIdentifier? {
  @TaskLocal
  static var contextIdentifier: ContextIdentifier?
}
