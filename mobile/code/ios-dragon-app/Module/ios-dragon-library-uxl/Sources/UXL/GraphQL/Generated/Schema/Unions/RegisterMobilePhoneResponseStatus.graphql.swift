// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLGraph.Unions {
  /// This Represents all possible response statuses for registering a mobile phone for multi-factor authentication
  nonisolated static let RegisterMobilePhoneResponseStatus = Union(
    name: "RegisterMobilePhoneResponseStatus",
    possibleTypes: [
      UXLGraph.Objects.UserInputError.self,
      UXLGraph.Objects.InvalidPhoneNumberError.self,
      UXLGraph.Objects.ResponseError.self,
      UXLGraph.Objects.ResponseSuccess.self,
      UXLGraph.Objects.TransactionIdExpiredError.self,
      UXLGraph.Objects.PhoneNumNotRegisteredError.self
    ]
  )
}