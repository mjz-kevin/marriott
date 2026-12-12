// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Reservation related indicators
  struct CommerceCreateCartItemGroupIndicatorInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      isForceSell: GraphQLNullable<Bool> = nil,
      isRateOverride: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "isForceSell": isForceSell,
        "isRateOverride": isRateOverride
      ])
    }

    /// Whether the rate is being sold despite no available inventory
    public var isForceSell: GraphQLNullable<Bool> {
      get { __data["isForceSell"] }
      set { __data["isForceSell"] = newValue }
    }

    /// Whether the rate is modified with a different amount
    public var isRateOverride: GraphQLNullable<Bool> {
      get { __data["isRateOverride"] }
      set { __data["isRateOverride"] = newValue }
    }
  }

}