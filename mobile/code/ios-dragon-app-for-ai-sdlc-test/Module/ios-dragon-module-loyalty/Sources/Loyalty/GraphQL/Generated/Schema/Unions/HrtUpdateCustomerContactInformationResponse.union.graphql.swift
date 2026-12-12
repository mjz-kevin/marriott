// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension LoyaltyUXLGraph.Unions {
  /// Response for Hrt update customer contact information with all errors
  static let HrtUpdateCustomerContactInformationResponse = Union(
    name: "HrtUpdateCustomerContactInformationResponse",
    possibleTypes: [
      LoyaltyUXLGraph.Objects.HrtUpdateCustomerContactInformationSuccessResponse.self,
      LoyaltyUXLGraph.Objects.ElevatedTokenRequiredError.self,
      LoyaltyUXLGraph.Objects.UserInputError.self,
      LoyaltyUXLGraph.Objects.StaleDataError.self,
      LoyaltyUXLGraph.Objects.InvalidHomePhoneNumberError.self,
      LoyaltyUXLGraph.Objects.InvalidBusinessPhoneNumberError.self,
      LoyaltyUXLGraph.Objects.InvalidMobilePhoneNumberError.self,
      LoyaltyUXLGraph.Objects.InvalidPrimaryEmailAddressError.self,
      LoyaltyUXLGraph.Objects.EmailusageRequiredError.self,
      LoyaltyUXLGraph.Objects.InvalidStateError.self,
      LoyaltyUXLGraph.Objects.InvalidUSPostalCodeError.self,
      LoyaltyUXLGraph.Objects.NoPostalCodeError.self,
      LoyaltyUXLGraph.Objects.EmailDuplicateError.self,
      LoyaltyUXLGraph.Objects.DuplicateMarriottAccountError.self,
      LoyaltyUXLGraph.Objects.AddressTokenMismatchError.self,
      LoyaltyUXLGraph.Objects.EmailTokenMismatchError.self,
      LoyaltyUXLGraph.Objects.PhoneTokenMismatchError.self,
      LoyaltyUXLGraph.Objects.CustomerDefaultError.self,
      LoyaltyUXLGraph.Objects.PreconditionFailedError.self,
      LoyaltyUXLGraph.Objects.ResponseError.self,
      LoyaltyUXLGraph.Objects.ResponseSuccess.self
    ]
  )
}