// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension BookingUXLGraph.Unions {
  /// All possible rate amounts modes for hotel room rate details
  static let CommerceCartProductHrrdRate = Union(
    name: "CommerceCartProductHrrdRate",
    possibleTypes: [
      BookingUXLGraph.Objects.RateAmountCash.self,
      BookingUXLGraph.Objects.RateAmountCashAndPoints.self,
      BookingUXLGraph.Objects.RateAmountPoints.self
    ]
  )
}