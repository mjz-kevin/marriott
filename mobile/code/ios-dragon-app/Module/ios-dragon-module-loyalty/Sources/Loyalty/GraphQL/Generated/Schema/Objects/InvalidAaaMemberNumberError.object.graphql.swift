// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension LoyaltyUXLGraph.Objects {
  /// This error occurs when user AAA card/membership number length does not contain 16 numeric digits[0-9], or if it contains 16 digits but the Content at index 1 to 3 or at index 4 to 6(1-Based Indexing) is incorrect or number is invalid
  static let InvalidAaaMemberNumberError = ApolloAPI.Object(
    typename: "InvalidAaaMemberNumberError",
    implementedInterfaces: [LoyaltyUXLGraph.Interfaces.ResponseStatus.self],
    keyFields: nil
  )
}