// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension ShopUXLGraph {
  /// Agent input details
  struct CalendarSearchAgentInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      code: GraphQLNullable<GraphQLEnum<CalendarSearchAgentType>> = nil,
      value: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "code": code,
        "value": value
      ])
    }

    /// agent code
    public var code: GraphQLNullable<GraphQLEnum<CalendarSearchAgentType>> {
      get { __data["code"] }
      set { __data["code"] = newValue }
    }

    /// Any code associated value, if any
    public var value: GraphQLNullable<String> {
      get { __data["value"] }
      set { __data["value"] = newValue }
    }
  }

}