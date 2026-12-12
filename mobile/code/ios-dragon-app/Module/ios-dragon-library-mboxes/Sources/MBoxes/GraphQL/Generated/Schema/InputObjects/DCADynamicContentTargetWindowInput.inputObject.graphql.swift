// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentTargetWindowInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      width: GraphQLNullable<Double> = nil,
      height: GraphQLNullable<Double> = nil
    ) {
      __data = InputDict([
        "width": width,
        "height": height
      ])
    }

    public var width: GraphQLNullable<Double> {
      get { __data["width"] }
      set { __data["width"] = newValue }
    }

    public var height: GraphQLNullable<Double> {
      get { __data["height"] }
      set { __data["height"] = newValue }
    }
  }

}