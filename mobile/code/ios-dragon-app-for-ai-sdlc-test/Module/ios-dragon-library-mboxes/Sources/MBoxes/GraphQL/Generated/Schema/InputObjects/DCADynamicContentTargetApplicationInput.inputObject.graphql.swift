// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentTargetApplicationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: GraphQLNullable<String> = nil,
      name: GraphQLNullable<String> = nil,
      version: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "id": id,
        "name": name,
        "version": version
      ])
    }

    public var id: GraphQLNullable<String> {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    public var name: GraphQLNullable<String> {
      get { __data["name"] }
      set { __data["name"] = newValue }
    }

    public var version: GraphQLNullable<String> {
      get { __data["version"] }
      set { __data["version"] = newValue }
    }
  }

}