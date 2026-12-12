// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input for customer profile information
  struct HotelOpsCreateDigitalKeyProfileInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      rewardsLevel: String
    ) {
      __data = InputDict([
        "rewardsLevel": rewardsLevel
      ])
    }

    /// The customer's level in the rewards program.
    public var rewardsLevel: String {
      get { __data["rewardsLevel"] }
      set { __data["rewardsLevel"] = newValue }
    }
  }

}