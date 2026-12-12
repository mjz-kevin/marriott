// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Input search Promote
  struct SearchPromote: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      type: GraphQLNullable<GraphQLEnum<PromoteOption>> = nil,
      values: GraphQLNullable<[String?]> = nil
    ) {
      __data = InputDict([
        "type": type,
        "values": values
      ])
    }

    /// Type to promote by
    public var type: GraphQLNullable<GraphQLEnum<PromoteOption>> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    /// Values to promote
    public var values: GraphQLNullable<[String?]> {
      get { __data["values"] }
      set { __data["values"] = newValue }
    }
  }

}