// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Cancel and confirm cancel order and order line item input information about claresco travel agent
  struct CommerceCancelOrderClarescoTravelAgentInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      originalGnrCreateDate: Date,
      ratePlanCode: GraphQLEnum<CommerceOrderClarescoTravelAgentRatePlanCode>
    ) {
      __data = InputDict([
        "originalGnrCreateDate": originalGnrCreateDate,
        "ratePlanCode": ratePlanCode
      ])
    }

    /// The date the original booking was made in the format YYYY-MM-DD. This is used along with the confirmation/cancellation number to uniquely identify each reservation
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