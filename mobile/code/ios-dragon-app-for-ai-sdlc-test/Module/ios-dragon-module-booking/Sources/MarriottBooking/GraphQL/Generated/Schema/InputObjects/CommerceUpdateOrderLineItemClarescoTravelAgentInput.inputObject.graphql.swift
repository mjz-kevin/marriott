// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Update order line item input information about claresco travel agent
  struct CommerceUpdateOrderLineItemClarescoTravelAgentInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      propertyId: ID,
      arrivalDate: Date,
      nights: Int32,
      originalGnrCreateDate: Date,
      ratePlanCode: GraphQLEnum<CommerceOrderClarescoTravelAgentRatePlanCode>
    ) {
      __data = InputDict([
        "propertyId": propertyId,
        "arrivalDate": arrivalDate,
        "nights": nights,
        "originalGnrCreateDate": originalGnrCreateDate,
        "ratePlanCode": ratePlanCode
      ])
    }

    /// a valid MARSHA code to identify the reservation location
    public var propertyId: ID {
      get { __data["propertyId"] }
      set { __data["propertyId"] = newValue }
    }

    /// A valid calendar date of the format YYYY-MM-DD
    public var arrivalDate: Date {
      get { __data["arrivalDate"] }
      set { __data["arrivalDate"] = newValue }
    }

    /// The number of nights for the booking. The program has a maximum of four nights
    public var nights: Int32 {
      get { __data["nights"] }
      set { __data["nights"] = newValue }
    }

    /// The Marriott GNRCreateDate in the format YYYY-MM-DD.  This is used with the confirmation number to uniquely identify each reservation
    public var originalGnrCreateDate: Date {
      get { __data["originalGnrCreateDate"] }
      set { __data["originalGnrCreateDate"] = newValue }
    }

    /// Rate code to identify type of travel agent, can be one of H77 (Fam), YX3 (Plan)
    public var ratePlanCode: GraphQLEnum<CommerceOrderClarescoTravelAgentRatePlanCode> {
      get { __data["ratePlanCode"] }
      set { __data["ratePlanCode"] = newValue }
    }
  }

}