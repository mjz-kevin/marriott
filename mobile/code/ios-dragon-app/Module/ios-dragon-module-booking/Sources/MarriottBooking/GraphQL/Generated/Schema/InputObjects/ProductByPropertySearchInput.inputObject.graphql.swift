// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Search for products by a property
  struct ProductByPropertySearchInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      propertyId: ID,
      options: ProductSearchOptionsInput
    ) {
      __data = InputDict([
        "propertyId": propertyId,
        "options": options
      ])
    }

    /// Property identifier
    public var propertyId: ID {
      get { __data["propertyId"] }
      set { __data["propertyId"] = newValue }
    }

    /// Search options
    public var options: ProductSearchOptionsInput {
      get { __data["options"] }
      set { __data["options"] = newValue }
    }
  }

}