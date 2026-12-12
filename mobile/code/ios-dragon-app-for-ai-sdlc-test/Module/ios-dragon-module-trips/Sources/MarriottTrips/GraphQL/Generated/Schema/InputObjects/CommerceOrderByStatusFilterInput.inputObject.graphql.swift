// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Filter orders
  struct CommerceOrderByStatusFilterInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      byPropertyId: GraphQLNullable<CommerceOrderByStatusFilterByPropertyIdInput> = nil,
      byReservationType: GraphQLNullable<[GraphQLEnum<CommerceOrderByStatusFilterByReservationTypeInput>]> = nil
    ) {
      __data = InputDict([
        "byPropertyId": byPropertyId,
        "byReservationType": byReservationType
      ])
    }

    public var byPropertyId: GraphQLNullable<CommerceOrderByStatusFilterByPropertyIdInput> {
      get { __data["byPropertyId"] }
      set { __data["byPropertyId"] = newValue }
    }

    public var byReservationType: GraphQLNullable<[GraphQLEnum<CommerceOrderByStatusFilterByReservationTypeInput>]> {
      get { __data["byReservationType"] }
      set { __data["byReservationType"] = newValue }
    }
  }

}