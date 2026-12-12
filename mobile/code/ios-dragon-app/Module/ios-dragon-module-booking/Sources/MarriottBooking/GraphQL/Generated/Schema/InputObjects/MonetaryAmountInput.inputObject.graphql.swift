// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Monetary amount in rate amounts
  struct MonetaryAmountInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      currency: String,
      value: Int32,
      valueDecimalPoint: Int32
    ) {
      __data = InputDict([
        "currency": currency,
        "value": value,
        "valueDecimalPoint": valueDecimalPoint
      ])
    }

    /// Currency for the value
    public var currency: String {
      get { __data["currency"] }
      set { __data["currency"] = newValue }
    }

    /// Value
    public var value: Int32 {
      get { __data["value"] }
      set { __data["value"] = newValue }
    }

    /// Number of decimal points to apply to the value
    public var valueDecimalPoint: Int32 {
      get { __data["valueDecimalPoint"] }
      set { __data["valueDecimalPoint"] = newValue }
    }
  }

}