//
//  HighRiskTransactionInterceptor.swift
//  UXL
//
//  Created by Bain Kennedy on 2025-10-22.
//  Copyright © 2025 Marriott International. All rights reserved.
//

import Foundation
import Apollo
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

/// Detects and handles `ElevatedTokenRequiredError` from high-risk transaction mutations.
struct HighRiskTransactionInterceptor: GraphQLInterceptor {
    private let fallbackHandler: HighRiskTransactionHandler?

    init(fallbackHandler: HighRiskTransactionHandler? = nil) {
        self.fallbackHandler = fallbackHandler
    }

    func intercept<Request>(
        request: Request,
        next: @Sendable (Request) async -> Apollo.InterceptorResultStream<Request>
    ) async throws -> Apollo.InterceptorResultStream<Request> where Request: Apollo.GraphQLRequest {

        return await next(request).map { parsedResult in
            guard Request.Operation.self is any ElevatedTokenOperation.Type else {
                return parsedResult
            }

            guard let data = parsedResult.result.data else {
                return parsedResult
            }

            if let errorData = self.extractElevatedTokenError(from: data, operation: Request.Operation.self) {
                if let handler = self.resolveHandler() {
                    try await withCheckedThrowingContinuation { continuation in
                        Task {
                            do {
                                try await handler.handleElevatedTokenRequired(errorData)
                                continuation.resume()
                            } catch {
                                UXLUtility.log("⚠️ HighRiskTransactionInterceptor: Handler error - \(error)", .error)
                                continuation.resume(throwing: error)
                            }
                        }
                    }
                    
                    throw RequestChain.Retry(request: request)
                } else {
                    UXLUtility.log("⚠️ HighRiskTransactionInterceptor: Elevated token error detected but no handler available")
                    UXLUtility.log("   Session ID: \(errorData.sessionId ?? "nil")")
                    UXLUtility.log("   Tip: Use HighRiskTransactionContext.$current.withValue() to bind a handler")
                }
            }

            return parsedResult
        }
    }

    /// Handler resolution: TaskLocal → fallback → nil
    private func resolveHandler() -> HighRiskTransactionHandler? {
        return HighRiskTransactionContext.current ?? fallbackHandler
    }

    private func extractElevatedTokenError<Operation: GraphQLOperation>(
        from data: Operation.Data,
        operation: Operation.Type
    ) -> ElevatedTokenErrorData? {
        guard let elevatedTokenOp = operation as? any ElevatedTokenOperation.Type else {
            return nil
        }
        
        return elevatedTokenOp.extractFromRootData(data) ??  nil
    }
}

extension ElevatedTokenOperation {
    static func extractFromRootData(_ data: Any) -> ElevatedTokenErrorData? {
        guard let typedData = data as? Self.Data else {
            return nil
        }

        let dataDict = typedData.__data
        let fields = dataDict._data

        for (_, value) in fields {
            if let extractable = value as? ElevatedTokenErrorExtractable {
                if let errorData = extractable.extractElevatedTokenError() {
                    return errorData
                }
            }

            if let nestedDict = value as? DataDict {
                for (_, nestedValue) in nestedDict._data {
                    if let extractable = nestedValue as? ElevatedTokenErrorExtractable {
                        if let errorData = extractable.extractElevatedTokenError() {
                            return errorData
                        }
                    }
                }
            }
        }

        return nil
    }
}

extension ElevatedTokenOperation where Self: GraphQLOperation {}
