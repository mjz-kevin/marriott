//
//  ElevatedTokenOperation.swift
//  UXL
//
//  Created by Bain Kennedy on 2025-10-28.
//  Copyright © 2025 Marriott International. All rights reserved.
//

import Foundation
import Apollo
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

/// Marker protocol for GraphQL operations that can return `ElevatedTokenRequiredError`.
///
/// Usage:
/// ```swift
/// extension IOSChinaMutateGuestAuthPreferencesMutation: ElevatedTokenOperation {}
/// extension IOSChinaMutateGuestAuthPreferencesMutation.Data.SomeField: ElevatedTokenErrorExtractable {
///     func extractElevatedTokenError() -> ElevatedTokenErrorData? {
///         return asElevatedTokenRequiredError?.fragments.iOSChinaElevatedTokenRequiredErrorFragment.toElevatedTokenErrorData()
///     }
/// }
/// ```
public protocol ElevatedTokenOperation: GraphQLOperation where Data: SelectionSet {
    static func extractFromRootData(_ data: Any) -> ElevatedTokenErrorData?
}

public protocol ElevatedTokenErrorExtractable {
    func extractElevatedTokenError() -> ElevatedTokenErrorData?
}

public protocol HighRiskTransactionHandler: Sendable {
    func handleElevatedTokenRequired(_ errorData: ElevatedTokenErrorData) async throws
}
