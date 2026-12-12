// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLGraph.Unions {
  nonisolated static let EnrollCustomerInlineResponse = Union(
    name: "EnrollCustomerInlineResponse",
    possibleTypes: [
      UXLGraph.Objects.EnrollCustomerInlineSuccessResponse.self,
      UXLGraph.Objects.InvalidPrimaryEmailAddressError.self,
      UXLGraph.Objects.EmailDuplicateError.self,
      UXLGraph.Objects.NonConformingContentError.self,
      UXLGraph.Objects.InvalidMobilePhoneNumberError.self,
      UXLGraph.Objects.CustomerDefaultError.self,
      UXLGraph.Objects.InvalidUSPostalCodeError.self,
      UXLGraph.Objects.UserInputError.self
    ]
  )
}