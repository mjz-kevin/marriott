// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Check Out Communication input
  struct HotelOpsCheckOutCommunicationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      emails: GraphQLNullable<[HotelOpsCheckOutEmailInput]> = nil,
      phones: GraphQLNullable<[HotelOpsCheckOutPhoneInput]> = nil
    ) {
      __data = InputDict([
        "emails": emails,
        "phones": phones
      ])
    }

    /// List of guest email addresses
    public var emails: GraphQLNullable<[HotelOpsCheckOutEmailInput]> {
      get { __data["emails"] }
      set { __data["emails"] = newValue }
    }

    /// List of guest phone numbers
    public var phones: GraphQLNullable<[HotelOpsCheckOutPhoneInput]> {
      get { __data["phones"] }
      set { __data["phones"] = newValue }
    }
  }

}