// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input for viewing gift cards
  struct CommercePaymentGiftCardViewGiftCardsFiltersInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      showNewCard: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "showNewCard": showNewCard
      ])
    }

    /// Filter cards by their new card indicator.
    public var showNewCard: GraphQLNullable<Bool> {
      get { __data["showNewCard"] }
      set { __data["showNewCard"] = newValue }
    }
  }

}