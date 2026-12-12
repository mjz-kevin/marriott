// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentTargetAudienceManagerInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      locationHint: GraphQLNullable<String> = nil,
      blob: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "locationHint": locationHint,
        "blob": blob
      ])
    }

    public var locationHint: GraphQLNullable<String> {
      get { __data["locationHint"] }
      set { __data["locationHint"] = newValue }
    }

    public var blob: GraphQLNullable<String> {
      get { __data["blob"] }
      set { __data["blob"] = newValue }
    }
  }

}