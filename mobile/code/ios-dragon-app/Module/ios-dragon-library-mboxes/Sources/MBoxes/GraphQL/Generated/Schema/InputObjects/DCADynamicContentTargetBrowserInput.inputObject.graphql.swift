// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentTargetBrowserInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      host: GraphQLNullable<String> = nil,
      webGLRenderer: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "host": host,
        "webGLRenderer": webGLRenderer
      ])
    }

    public var host: GraphQLNullable<String> {
      get { __data["host"] }
      set { __data["host"] = newValue }
    }

    public var webGLRenderer: GraphQLNullable<String> {
      get { __data["webGLRenderer"] }
      set { __data["webGLRenderer"] = newValue }
    }
  }

}