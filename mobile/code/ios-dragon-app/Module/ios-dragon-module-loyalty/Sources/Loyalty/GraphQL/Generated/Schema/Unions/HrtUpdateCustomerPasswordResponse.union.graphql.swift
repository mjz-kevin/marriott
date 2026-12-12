// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension LoyaltyUXLGraph.Unions {
  static let HrtUpdateCustomerPasswordResponse = Union(
    name: "HrtUpdateCustomerPasswordResponse",
    possibleTypes: [
      LoyaltyUXLGraph.Objects.HrtUpdateCustomerPasswordSuccessResponse.self,
      LoyaltyUXLGraph.Objects.ElevatedTokenRequiredError.self,
      LoyaltyUXLGraph.Objects.UserInputError.self,
      LoyaltyUXLGraph.Objects.StaleDataError.self,
      LoyaltyUXLGraph.Objects.RewardsNumOrEmailFieldError.self,
      LoyaltyUXLGraph.Objects.InvalidPasswordError.self,
      LoyaltyUXLGraph.Objects.PasswordMatchesWithHistoryError.self,
      LoyaltyUXLGraph.Objects.OldPasswordRequiredFieldError.self,
      LoyaltyUXLGraph.Objects.CustomerDefaultError.self,
      LoyaltyUXLGraph.Objects.NonConformingContentError.self,
      LoyaltyUXLGraph.Objects.NewPasswordRequiredError.self,
      LoyaltyUXLGraph.Objects.InvalidOtpError.self,
      LoyaltyUXLGraph.Objects.TransactionIdExpiredError.self,
      LoyaltyUXLGraph.Objects.ResponseError.self,
      LoyaltyUXLGraph.Objects.ResponseSuccess.self,
      LoyaltyUXLGraph.Objects.ValidateTokenExpiredTokenError.self
    ]
  )
}