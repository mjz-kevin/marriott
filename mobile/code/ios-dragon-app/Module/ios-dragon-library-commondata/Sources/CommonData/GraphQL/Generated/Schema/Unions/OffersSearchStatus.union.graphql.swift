// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLCommonGraph.Unions {
  /// Custom error for Offer search
  static let OffersSearchStatus = Union(
    name: "OffersSearchStatus",
    possibleTypes: [
      UXLCommonGraph.Objects.ResponseError.self,
      UXLCommonGraph.Objects.ResponseSuccess.self,
      UXLCommonGraph.Objects.UserInputError.self
    ]
  )
}