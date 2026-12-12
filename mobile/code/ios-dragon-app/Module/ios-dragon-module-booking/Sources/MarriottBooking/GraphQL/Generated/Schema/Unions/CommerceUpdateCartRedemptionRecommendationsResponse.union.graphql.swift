// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension BookingUXLGraph.Unions {
  /// Add or update a cart with certificate or award recommendations
  static let CommerceUpdateCartRedemptionRecommendationsResponse = Union(
    name: "CommerceUpdateCartRedemptionRecommendationsResponse",
    possibleTypes: [
      BookingUXLGraph.Objects.CommerceUpdateCartRedemptionRecommendationsResults.self,
      BookingUXLGraph.Objects.ResponseError.self,
      BookingUXLGraph.Objects.UserInputError.self,
      BookingUXLGraph.Objects.NotFoundError.self,
      BookingUXLGraph.Objects.AuthenticationError.self,
      BookingUXLGraph.Objects.BadRequest.self,
      BookingUXLGraph.Objects.ForbiddenError.self,
      BookingUXLGraph.Objects.InternalServerError.self
    ]
  )
}