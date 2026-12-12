// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input for viewing gift cards
  struct CommercePaymentGiftCardViewGiftCardsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: ID,
      email: GraphQLNullable<String> = nil,
      filters: GraphQLNullable<CommercePaymentGiftCardViewGiftCardsFiltersInput> = nil
    ) {
      __data = InputDict([
        "customerId": customerId,
        "email": email,
        "filters": filters
      ])
    }

    /// Customer ID
    public var customerId: ID {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    /// Email
    public var email: GraphQLNullable<String> {
      get { __data["email"] }
      set { __data["email"] = newValue }
    }

    /// Optional filters to apply when retrieving gift cards.
    public var filters: GraphQLNullable<CommercePaymentGiftCardViewGiftCardsFiltersInput> {
      get { __data["filters"] }
      set { __data["filters"] = newValue }
    }
  }

}