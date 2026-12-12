// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Create cart input information about claresco travel agent
  struct CommerceCreateCartClarescoTravelAgentInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      ratePlanCode: GraphQLEnum<CommerceCartClarescoTravelAgentRatePlanCode>
    ) {
      __data = InputDict([
        "ratePlanCode": ratePlanCode
      ])
    }

    /// Rate plan code to identify type of travel agent, can be one of H77 (famtasic), YX3 (plantastic), 7TA (general)
    public var ratePlanCode: GraphQLEnum<CommerceCartClarescoTravelAgentRatePlanCode> {
      get { __data["ratePlanCode"] }
      set { __data["ratePlanCode"] = newValue }
    }
  }

}