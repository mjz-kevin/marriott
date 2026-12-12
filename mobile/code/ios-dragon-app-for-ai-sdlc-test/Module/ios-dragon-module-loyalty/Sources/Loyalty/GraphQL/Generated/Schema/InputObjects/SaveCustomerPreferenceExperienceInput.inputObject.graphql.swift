// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// feature Customer Experience and customerId
  struct SaveCustomerPreferenceExperienceInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: ID,
      liveEvents: CustomerPreferenceExperienceInput
    ) {
      __data = InputDict([
        "customerId": customerId,
        "liveEvents": liveEvents
      ])
    }

    /// customerId for which feature needs to be added
    public var customerId: ID {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    /// customer feature type live-events and value details
    public var liveEvents: CustomerPreferenceExperienceInput {
      get { __data["liveEvents"] }
      set { __data["liveEvents"] = newValue }
    }
  }

}