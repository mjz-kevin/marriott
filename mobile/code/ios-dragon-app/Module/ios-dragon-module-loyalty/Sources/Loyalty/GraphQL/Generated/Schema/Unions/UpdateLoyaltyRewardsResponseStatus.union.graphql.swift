// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension LoyaltyUXLGraph.Unions {
  /// Custom error for updateLoyaltyRewards
  static let UpdateLoyaltyRewardsResponseStatus = Union(
    name: "UpdateLoyaltyRewardsResponseStatus",
    possibleTypes: [
      LoyaltyUXLGraph.Objects.UserInputError.self,
      LoyaltyUXLGraph.Objects.AuthenticationError.self,
      LoyaltyUXLGraph.Objects.ForbiddenError.self,
      LoyaltyUXLGraph.Objects.NotFoundError.self,
      LoyaltyUXLGraph.Objects.PreconditionFailedError.self,
      LoyaltyUXLGraph.Objects.InternalServerError.self,
      LoyaltyUXLGraph.Objects.ServiceUnavailableError.self,
      LoyaltyUXLGraph.Objects.InvalidPartnerNumberError.self,
      LoyaltyUXLGraph.Objects.NonConformingContentError.self,
      LoyaltyUXLGraph.Objects.ResponseError.self,
      LoyaltyUXLGraph.Objects.ResponseSuccess.self
    ]
  )
}