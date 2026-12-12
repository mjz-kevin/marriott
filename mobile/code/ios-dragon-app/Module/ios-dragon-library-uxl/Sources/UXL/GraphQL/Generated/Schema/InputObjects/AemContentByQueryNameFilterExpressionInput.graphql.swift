// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// AEM Content Query Filter Expression Input
  nonisolated struct AemContentByQueryNameFilterExpressionInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      `operator`: GraphQLNullable<GraphQLEnum<AemContentByQueryNameFilterExpressionOperator>> = nil,
      value: String
    ) {
      __data = InputDict([
        "operator": `operator`,
        "value": value
      ])
    }

    public var `operator`: GraphQLNullable<GraphQLEnum<AemContentByQueryNameFilterExpressionOperator>> {
      get { __data["operator"] }
      set { __data["operator"] = newValue }
    }

    public var value: String {
      get { __data["value"] }
      set { __data["value"] = newValue }
    }
  }

}