// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input for customer profile information
  struct HotelOpsProfileInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: ID
    ) {
      __data = InputDict([
        "id": id
      ])
    }

    /// An alternative customer identifier
    public var id: ID {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }
  }

}