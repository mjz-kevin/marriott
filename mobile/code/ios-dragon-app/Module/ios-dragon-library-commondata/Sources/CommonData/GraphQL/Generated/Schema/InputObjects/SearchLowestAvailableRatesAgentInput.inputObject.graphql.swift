// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Search Agent Input
  struct SearchLowestAvailableRatesAgentInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      type: GraphQLNullable<GraphQLEnum<SearchLowestAvailableRatesAgentType>> = nil,
      value: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "type": type,
        "value": value
      ])
    }

    /// Agent type
    public var type: GraphQLNullable<GraphQLEnum<SearchLowestAvailableRatesAgentType>> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    /// Agent identification
    public var value: GraphQLNullable<String> {
      get { __data["value"] }
      set { __data["value"] = newValue }
    }
  }

}