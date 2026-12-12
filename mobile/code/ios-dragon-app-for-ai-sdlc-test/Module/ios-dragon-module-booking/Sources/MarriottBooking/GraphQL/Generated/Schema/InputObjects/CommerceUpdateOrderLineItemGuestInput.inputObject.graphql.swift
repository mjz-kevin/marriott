// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Guest info updates per order line item or confirmation number
  struct CommerceUpdateOrderLineItemGuestInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      additionalGuests: GraphQLNullable<[CommerceUpdateOrderLineItemGuestInfoInput]> = nil,
      primaryGuest: GraphQLNullable<CommerceUpdateOrderLineItemGuestInfoInput> = nil,
      rewardsNumber: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "additionalGuests": additionalGuests,
        "primaryGuest": primaryGuest,
        "rewardsNumber": rewardsNumber
      ])
    }

    /// Additional Guests in the room
    public var additionalGuests: GraphQLNullable<[CommerceUpdateOrderLineItemGuestInfoInput]> {
      get { __data["additionalGuests"] }
      set { __data["additionalGuests"] = newValue }
    }

    /// Primary guest
    public var primaryGuest: GraphQLNullable<CommerceUpdateOrderLineItemGuestInfoInput> {
      get { __data["primaryGuest"] }
      set { __data["primaryGuest"] = newValue }
    }

    /// Rewards number
    public var rewardsNumber: GraphQLNullable<String> {
      get { __data["rewardsNumber"] }
      set { __data["rewardsNumber"] = newValue }
    }
  }

}