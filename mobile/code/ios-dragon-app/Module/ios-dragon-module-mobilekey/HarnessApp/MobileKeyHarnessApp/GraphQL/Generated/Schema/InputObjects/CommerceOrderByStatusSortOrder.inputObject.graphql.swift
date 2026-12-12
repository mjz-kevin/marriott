// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension HarnessAppGraph {
  /// Sort order of order by status by field and ascending/descending
  struct CommerceOrderByStatusSortOrder: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      direction: GraphQLNullable<GraphQLEnum<SortDirection>> = nil,
      field: GraphQLNullable<GraphQLEnum<CommerceOrderSortField>> = nil
    ) {
      __data = InputDict([
        "direction": direction,
        "field": field
      ])
    }

    public var direction: GraphQLNullable<GraphQLEnum<SortDirection>> {
      get { __data["direction"] }
      set { __data["direction"] = newValue }
    }

    public var field: GraphQLNullable<GraphQLEnum<CommerceOrderSortField>> {
      get { __data["field"] }
      set { __data["field"] = newValue }
    }
  }

}