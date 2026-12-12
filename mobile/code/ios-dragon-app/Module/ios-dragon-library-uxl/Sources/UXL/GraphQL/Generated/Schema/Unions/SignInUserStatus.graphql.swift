// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLGraph.Unions {
  /// This represents all possible response statuses for sign in user flow
  nonisolated static let SignInUserStatus = Union(
    name: "SignInUserStatus",
    possibleTypes: [
      UXLGraph.Objects.InvalidUserNameError.self,
      UXLGraph.Objects.InvalidPasswordError.self,
      UXLGraph.Objects.AlternateCustomerIdMissingError.self,
      UXLGraph.Objects.SessionIdMissingError.self,
      UXLGraph.Objects.UserNameMissingError.self,
      UXLGraph.Objects.EventTypeInvalidOrMissingError.self,
      UXLGraph.Objects.IsMfaRechoiceFlagMissingError.self,
      UXLGraph.Objects.InvalidSessionError.self,
      UXLGraph.Objects.SessionExpiredError.self,
      UXLGraph.Objects.MfaOptionsMissingError.self,
      UXLGraph.Objects.PhoneCountryCodeMissingError.self,
      UXLGraph.Objects.UserInputError.self,
      UXLGraph.Objects.ResponseError.self,
      UXLGraph.Objects.ResponseSuccess.self
    ]
  )
}