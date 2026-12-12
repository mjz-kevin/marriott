// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Guest email address input parameters
  struct CommerceGuestEmailInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      address: String,
      isPrimary: GraphQLNullable<Bool> = nil,
      format: GraphQLNullable<GraphQLEnum<EmailFormatType>> = nil
    ) {
      __data = InputDict([
        "address": address,
        "isPrimary": isPrimary,
        "format": format
      ])
    }

    /// Email address
    public var address: String {
      get { __data["address"] }
      set { __data["address"] = newValue }
    }

    /// Is this the primary email address?
    public var isPrimary: GraphQLNullable<Bool> {
      get { __data["isPrimary"] }
      set { __data["isPrimary"] = newValue }
    }

    /// Format - Text, HTML
    public var format: GraphQLNullable<GraphQLEnum<EmailFormatType>> {
      get { __data["format"] }
      set { __data["format"] = newValue }
    }
  }

}