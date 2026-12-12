// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// AEM Content Query Input
  nonisolated struct AemContentByQueryNameInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      filters: GraphQLNullable<[AemContentByQueryNameFilterInput]> = nil,
      locale: GraphQLNullable<String> = nil,
      queryName: String
    ) {
      __data = InputDict([
        "filters": filters,
        "locale": locale,
        "queryName": queryName
      ])
    }

    public var filters: GraphQLNullable<[AemContentByQueryNameFilterInput]> {
      get { __data["filters"] }
      set { __data["filters"] = newValue }
    }

    public var locale: GraphQLNullable<String> {
      get { __data["locale"] }
      set { __data["locale"] = newValue }
    }

    public var queryName: String {
      get { __data["queryName"] }
      set { __data["queryName"] = newValue }
    }
  }

}