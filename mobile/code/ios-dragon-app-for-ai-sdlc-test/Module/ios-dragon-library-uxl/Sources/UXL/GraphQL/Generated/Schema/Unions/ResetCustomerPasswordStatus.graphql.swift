// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLGraph.Unions {
  nonisolated static let ResetCustomerPasswordStatus = Union(
    name: "ResetCustomerPasswordStatus",
    possibleTypes: [
      UXLGraph.Objects.UserInputError.self,
      UXLGraph.Objects.PostalCodeRequiredError.self,
      UXLGraph.Objects.UsernameOrEmailRequiredError.self,
      UXLGraph.Objects.AccountNotActivatedError.self,
      UXLGraph.Objects.InvalidActivationSourceError.self,
      UXLGraph.Objects.ProfileMatchError.self,
      UXLGraph.Objects.CustomerDefaultError.self,
      UXLGraph.Objects.NonConformingContentError.self,
      UXLGraph.Objects.ResponseError.self,
      UXLGraph.Objects.ResponseSuccess.self
    ]
  )
}