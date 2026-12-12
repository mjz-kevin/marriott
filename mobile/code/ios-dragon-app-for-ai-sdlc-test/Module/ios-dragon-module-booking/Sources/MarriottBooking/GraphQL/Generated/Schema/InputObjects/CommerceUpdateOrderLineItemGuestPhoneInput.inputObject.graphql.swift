// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Guest phone number input parameters
  struct CommerceUpdateOrderLineItemGuestPhoneInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      countryCode: GraphQLNullable<String> = nil,
      isPrimary: GraphQLNullable<Bool> = nil,
      number: GraphQLNullable<String> = nil,
      type: GraphQLNullable<GraphQLEnum<PhoneType>> = nil
    ) {
      __data = InputDict([
        "countryCode": countryCode,
        "isPrimary": isPrimary,
        "number": number,
        "type": type
      ])
    }

    /// Phone number country code like +1, +91
    public var countryCode: GraphQLNullable<String> {
      get { __data["countryCode"] }
      set { __data["countryCode"] = newValue }
    }

    /// Indicator to represent primary phone
    public var isPrimary: GraphQLNullable<Bool> {
      get { __data["isPrimary"] }
      set { __data["isPrimary"] = newValue }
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