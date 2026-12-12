// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Check Out Phone input
  struct HotelOpsCheckOutPhoneInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      number: GraphQLNullable<String> = nil,
      countryCode: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "number": number,
        "countryCode": countryCode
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
  }

}