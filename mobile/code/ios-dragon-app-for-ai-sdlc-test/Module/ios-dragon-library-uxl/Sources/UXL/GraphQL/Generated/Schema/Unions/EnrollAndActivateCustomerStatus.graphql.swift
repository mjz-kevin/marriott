// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLGraph.Unions {
  nonisolated static let EnrollAndActivateCustomerStatus = Union(
    name: "EnrollAndActivateCustomerStatus",
    possibleTypes: [
      UXLGraph.Objects.UserInputError.self,
      UXLGraph.Objects.InvalidPrimaryEmailAddressError.self,
      UXLGraph.Objects.EmailDuplicateError.self,
      UXLGraph.Objects.NonConformingContentError.self,
      UXLGraph.Objects.ProfileMatchError.self,
      UXLGraph.Objects.ProfileAlreadyActivatedError.self,
      UXLGraph.Objects.InvalidMobilePhoneNumberError.self,
      UXLGraph.Objects.CustomerDefaultError.self,
      UXLGraph.Objects.InvalidActivationSourceError.self,
      UXLGraph.Objects.InvalidUSPostalCodeError.self,
      UXLGraph.Objects.DuplicateMarriottAccountError.self,
      UXLGraph.Objects.InvalidOneTimePasswordError.self,
      UXLGraph.Objects.TransactionIdExpiredError.self,
      UXLGraph.Objects.ResponseError.self,
      UXLGraph.Objects.ResponseSuccess.self
    ]
  )
}