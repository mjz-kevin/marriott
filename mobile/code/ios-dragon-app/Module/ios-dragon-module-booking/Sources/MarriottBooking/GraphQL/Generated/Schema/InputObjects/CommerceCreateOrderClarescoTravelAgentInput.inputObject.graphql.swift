// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Create Order input information about claresco travel agent
  struct CommerceCreateOrderClarescoTravelAgentInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      ratePlanCode: GraphQLEnum<CommerceOrderClarescoTravelAgentRatePlanCode>,
      receiptHash: String
    ) {
      __data = InputDict([
        "ratePlanCode": ratePlanCode,
        "receiptHash": receiptHash
      ])
    }

    /// Rate code to identify type of travel agent, can be one of H77 (Fam), YX3 (Plan)
    public var ratePlanCode: GraphQLEnum<CommerceOrderClarescoTravelAgentRatePlanCode> {
      get { __data["ratePlanCode"] }
      set { __data["ratePlanCode"] = newValue }
    }

    /// Receipt hash
    public var receiptHash: String {
      get { __data["receiptHash"] }
      set { __data["receiptHash"] = newValue }
    }
  }

}