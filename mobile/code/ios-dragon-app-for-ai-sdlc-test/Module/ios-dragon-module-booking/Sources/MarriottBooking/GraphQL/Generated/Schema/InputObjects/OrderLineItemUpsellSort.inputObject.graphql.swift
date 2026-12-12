// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Choose a rate mode enum and then sort by amount from upsells.rates of the upsells products
  struct OrderLineItemUpsellSort: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      rateAmountMode: GraphQLEnum<UpsellRateMode>,
      direction: GraphQLEnum<SortDirection>
    ) {
      __data = InputDict([
        "rateAmountMode": rateAmountMode,
        "direction": direction
      ])
    }

    /// a single rate mode enum to filter on
    public var rateAmountMode: GraphQLEnum<UpsellRateMode> {
      get { __data["rateAmountMode"] }
      set { __data["rateAmountMode"] = newValue }
    }

    /// Sort direction, increasing or decreasing order of price - by default increasing
    public var direction: GraphQLEnum<SortDirection> {
      get { __data["direction"] }
      set { __data["direction"] = newValue }
    }
  }

}