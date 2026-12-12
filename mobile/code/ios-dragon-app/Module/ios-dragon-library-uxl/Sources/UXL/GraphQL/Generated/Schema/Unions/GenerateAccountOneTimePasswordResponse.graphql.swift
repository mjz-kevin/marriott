// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLGraph.Unions {
  /// This represents all possible response for verifying customer contact information and sending OTP
  nonisolated static let GenerateAccountOneTimePasswordResponse = Union(
    name: "GenerateAccountOneTimePasswordResponse",
    possibleTypes: [
      UXLGraph.Objects.GenerateAccountOneTimePasswordSuccessResponse.self,
      UXLGraph.Objects.UserInputError.self,
      UXLGraph.Objects.EmailDuplicateError.self,
      UXLGraph.Objects.InvalidPhoneNumberError.self,
      UXLGraph.Objects.ResponseError.self
    ]
  )
}