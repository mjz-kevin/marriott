// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Input to update Customer Email Address
  nonisolated struct CustomerEmailAddressInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      address: GraphQLNullable<String> = nil,
      primary: GraphQLNullable<Bool> = nil,
      format: GraphQLNullable<LookupEmailFormatType> = nil
    ) {
      __data = InputDict([
        "address": address,
        "primary": primary,
        "format": format
      ])
    }

    /// The unique identifier for the consumer. not requird for China
    public var address: GraphQLNullable<String> {
      get { __data["address"] }
      set { __data["address"] = newValue }
    }

    /// Is this primary email address
    public var primary: GraphQLNullable<Bool> {
      get { __data["primary"] }
      set { __data["primary"] = newValue }
    }

    /// Email format type for example: TEXT
    public var format: GraphQLNullable<LookupEmailFormatType> {
      get { __data["format"] }
      set { __data["format"] = newValue }
    }
  }

}