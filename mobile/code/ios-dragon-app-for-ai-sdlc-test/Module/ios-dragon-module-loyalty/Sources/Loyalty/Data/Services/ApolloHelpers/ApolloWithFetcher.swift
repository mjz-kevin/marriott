//
//  ApolloWithFetcher.swift
//  Loyalty
//
//  Created by Bain Kennedy on 4/29/25.
//

import Apollo
import UXL
import Foundation

/// Internal library extension with ApolloAsync to handle base dispatchQueues.
protocol ApolloWithFetcher: ApolloAsync {
    var apolloFetcher: ApolloAsync { get }
}

extension ApolloWithFetcher {
    // Single response fetch - most common case
    func fetch<Query: GraphQLQuery>(query: Query, cachePolicy: CachePolicy.Query.SingleResponse?, requestConfiguration: RequestConfiguration?) async throws -> GraphQLResponse<Query> where Query.ResponseFormat == SingleResponseFormat {
        try await apolloFetcher.fetch(query: query, cachePolicy: cachePolicy, requestConfiguration: requestConfiguration)
    }
    
    // Stream fetch for incremental responses (@defer, cacheAndNetwork, etc.)
    func fetchStream<Query: GraphQLQuery>(query: Query) throws -> AsyncThrowingStream<GraphQLResponse<Query>, Error> {
        try apolloFetcher.fetchStream(query: query)
    }

    // Stream fetch with fetch behavior
    func fetchStream<Query: GraphQLQuery>(query: Query, fetchBehavior: FetchBehavior) throws -> AsyncThrowingStream<GraphQLResponse<Query>, Error> {
        try apolloFetcher.fetchStream(query: query, fetchBehavior: fetchBehavior)
    }

    // Mutation perform
    func perform<Mutation: GraphQLMutation>( mutation: Mutation, requestConfiguration: RequestConfiguration? ) async throws -> GraphQLResponse<Mutation> where Mutation.ResponseFormat == SingleResponseFormat {
        try await apolloFetcher.perform(mutation: mutation, requestConfiguration: requestConfiguration)
    }
}
