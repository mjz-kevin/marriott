// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Phone input
  struct HotelOpsActiveStayPhoneInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      number: GraphQLNullable<String> = nil,
      countryCode: GraphQLNullable<String> = nil,
      isTermsAndConditionsAccepted: Bool
    ) {
      __data = InputDict([
        "number": number,
        "countryCode": countryCode,
        "isTermsAndConditionsAccepted": isTermsAndConditionsAccepted
      ])
    }

    /// Guest phone number
    public var number: GraphQLNullable<String> {
      get { __data["number"] }
      set { __data["number"] = newValue }
    }

    /// Country code for the guest phone number
    public var countryCode: GraphQLNullable<String> {
      get { __data["countryCode"] }
      set { __data["countryCode"] = newValue }
    }

    /// Indicator if the guest has accepted the terms and conditions for sharing phone numbers
    public var isTermsAndConditionsAccepted: Bool {
      get { __data["isTermsAndConditionsAccepted"] }
      set { __data["isTermsAndConditionsAccepted"] = newValue }
    }
  }

}