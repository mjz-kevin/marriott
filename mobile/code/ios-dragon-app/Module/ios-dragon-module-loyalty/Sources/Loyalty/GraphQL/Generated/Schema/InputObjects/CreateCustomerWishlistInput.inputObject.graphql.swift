// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Create Customer Wishlist Input
  struct CreateCustomerWishlistInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: ID,
      wishlists: [CustomerWishlistInput]
    ) {
      __data = InputDict([
        "customerId": customerId,
        "wishlists": wishlists
      ])
    }

    /// Customer Id
    public var customerId: ID {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    public var wishlists: [CustomerWishlistInput] {
      get { __data["wishlists"] }
      set { __data["wishlists"] = newValue }
    }
  }

}