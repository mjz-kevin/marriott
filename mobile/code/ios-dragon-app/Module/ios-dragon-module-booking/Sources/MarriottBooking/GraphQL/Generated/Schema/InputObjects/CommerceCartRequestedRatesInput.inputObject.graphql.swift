// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Cart rate overriding inputs
  struct CommerceCartRequestedRatesInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      startDate: Date,
      endDate: Date,
      rate: MonetaryAmountInput
    ) {
      __data = InputDict([
        "startDate": startDate,
        "endDate": endDate,
        "rate": rate
      ])
    }

    /// First date the rate is applicable for
    public var startDate: Date {
      get { __data["startDate"] }
      set { __data["startDate"] = newValue }
    }

    /// Last date of the date range the rate is applicable for (exclusive)
    public var endDate: Date {
      get { __data["endDate"] }
      set { __data["endDate"] = newValue }
    }

    /// Requested base rate
    public var rate: MonetaryAmountInput {
      get { __data["rate"] }
      set { __data["rate"] = newValue }
    }
  }

}