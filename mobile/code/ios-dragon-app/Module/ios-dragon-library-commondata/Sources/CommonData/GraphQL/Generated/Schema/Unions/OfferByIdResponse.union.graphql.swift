// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLCommonGraph.Unions {
  static let OfferByIdResponse = Union(
    name: "OfferByIdResponse",
    possibleTypes: [
      UXLCommonGraph.Objects.Offer.self,
      UXLCommonGraph.Objects.CustomerNotEligibleError.self,
      UXLCommonGraph.Objects.CustomerSignInRequiredError.self
    ]
  )
}