// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Guest phone number input parameters
  struct CommerceGuestPhoneInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      number: GraphQLNullable<String> = nil,
      type: GraphQLNullable<GraphQLEnum<PhoneType>> = nil
    ) {
      __data = InputDict([
        "number": number,
        "type": type
      ])
    }

    /// Phone number
    public var number: GraphQLNullable<String> {
      get { __data["number"] }
      set { __data["number"] = newValue }
    }

    /// Phone type - Home, business, mobile, etc.
    public var type: GraphQLNullable<GraphQLEnum<PhoneType>> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }
  }

}