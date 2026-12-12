// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Communication input
  struct HotelOpsActiveStayCommunicationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      emails: GraphQLNullable<[HotelOpsActiveStayEmailInput]> = nil,
      phones: GraphQLNullable<[HotelOpsActiveStayPhoneInput]> = nil
    ) {
      __data = InputDict([
        "emails": emails,
        "phones": phones
      ])
    }

    /// List of guest email addresses
    public var emails: GraphQLNullable<[HotelOpsActiveStayEmailInput]> {
      get { __data["emails"] }
      set { __data["emails"] = newValue }
    }

    /// List of guest phone numbers
    public var phones: GraphQLNullable<[HotelOpsActiveStayPhoneInput]> {
      get { __data["phones"] }
      set { __data["phones"] = newValue }
    }
  }

}