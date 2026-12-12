// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLGraph.Unions {
  nonisolated static let UpdateCustomerPasswordStatus = Union(
    name: "UpdateCustomerPasswordStatus",
    possibleTypes: [
      UXLGraph.Objects.UserInputError.self,
      UXLGraph.Objects.StaleDataError.self,
      UXLGraph.Objects.RewardsNumOrEmailFieldError.self,
      UXLGraph.Objects.InvalidPasswordError.self,
      UXLGraph.Objects.PasswordMatchesWithHistoryError.self,
      UXLGraph.Objects.OldPasswordRequiredFieldError.self,
      UXLGraph.Objects.CustomerDefaultError.self,
      UXLGraph.Objects.NonConformingContentError.self,
      UXLGraph.Objects.NewPasswordRequiredError.self,
      UXLGraph.Objects.InvalidOtpError.self,
      UXLGraph.Objects.TransactionIdExpiredError.self,
      UXLGraph.Objects.ResponseError.self,
      UXLGraph.Objects.ResponseSuccess.self,
      UXLGraph.Objects.ValidateTokenExpiredTokenError.self,
      UXLGraph.Objects.InvalidOneTimePasswordError.self
    ]
  )
}