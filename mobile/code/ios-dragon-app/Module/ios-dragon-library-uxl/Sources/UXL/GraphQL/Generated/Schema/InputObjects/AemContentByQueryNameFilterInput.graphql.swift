// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// AEM Content Query Filter Input
  nonisolated struct AemContentByQueryNameFilterInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      expressions: [AemContentByQueryNameFilterExpressionInput],
      name: String,
      `operator`: GraphQLNullable<GraphQLEnum<AemContentByQueryNameFilterOperator>> = nil
    ) {
      __data = InputDict([
        "expressions": expressions,
        "name": name,
        "operator": `operator`
      ])
    }

    public var expressions: [AemContentByQueryNameFilterExpressionInput] {
      get { __data["expressions"] }
      set { __data["expressions"] = newValue }
    }

    public var name: String {
      get { __data["name"] }
      set { __data["name"] = newValue }
    }

    public var `operator`: GraphQLNullable<GraphQLEnum<AemContentByQueryNameFilterOperator>> {
      get { __data["operator"] }
      set { __data["operator"] = newValue }
    }
  }

}