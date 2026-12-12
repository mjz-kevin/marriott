// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentMboxInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      name: String,
      localeOfContent: String,
      parameters: GraphQLNullable<[DCADynamicContentMboxParametersInput]> = nil
    ) {
      __data = InputDict([
        "name": name,
        "localeOfContent": localeOfContent,
        "parameters": parameters
      ])
    }

    public var name: String {
      get { __data["name"] }
      set { __data["name"] = newValue }
    }

    public var localeOfContent: String {
      get { __data["localeOfContent"] }
      set { __data["localeOfContent"] = newValue }
    }

    public var parameters: GraphQLNullable<[DCADynamicContentMboxParametersInput]> {
      get { __data["parameters"] }
      set { __data["parameters"] = newValue }
    }
  }

}