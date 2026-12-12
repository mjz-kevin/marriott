// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension TripsUXLGraph.Unions {
  /// All possible rate amounts modes for hotel room rate details
  static let CommerceOrderProductHrrdRate = Union(
    name: "CommerceOrderProductHrrdRate",
    possibleTypes: [
      TripsUXLGraph.Objects.RateAmountCash.self,
      TripsUXLGraph.Objects.RateAmountCashAndPoints.self,
      TripsUXLGraph.Objects.RateAmountPoints.self
    ]
  )
}