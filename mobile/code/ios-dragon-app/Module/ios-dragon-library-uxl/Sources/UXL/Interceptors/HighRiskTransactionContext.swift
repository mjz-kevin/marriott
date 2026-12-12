//
//  HighRiskTransactionContext.swift
//  UXL
//
//  Created by Bain Kennedy on 2025-10-29.
//  Copyright © 2025 Marriott International. All rights reserved.
//

import Foundation

/// Task-local storage for high-risk transaction handlers.
///
/// Usage:
/// ```swift
/// await authEnvironment.withHighRiskTransactionHandling {
///     try await apolloService.perform(mutation: mutation)
/// }
/// ```
public enum HighRiskTransactionContext {
    @TaskLocal public static var current: HighRiskTransactionHandler?
}

extension HighRiskTransactionContext {
    public static func withHandler<T>(
        _ handler: HighRiskTransactionHandler,
        operation: () async throws -> T
    ) async rethrows -> T {
        try await $current.withValue(handler, operation: operation)
    }

    public static var isHandlerAvailable: Bool {
        current != nil
    }
}

