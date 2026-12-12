// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Check Out Email input
  struct HotelOpsCheckOutEmailInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      address: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "address": address
      ])
    }

    /// Guest email address
    public var address: GraphQLNullable<String> {
      get { __data["address"] }
      set { __data["address"] = newValue }
    }
  }

}