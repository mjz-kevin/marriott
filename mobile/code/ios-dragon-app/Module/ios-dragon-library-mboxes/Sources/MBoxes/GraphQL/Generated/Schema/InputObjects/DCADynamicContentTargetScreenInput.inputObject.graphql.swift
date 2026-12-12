// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentTargetScreenInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      width: GraphQLNullable<Double> = nil,
      height: GraphQLNullable<Double> = nil,
      colorDepth: GraphQLNullable<Double> = nil,
      pixelRatio: GraphQLNullable<Double> = nil,
      orientation: GraphQLNullable<GraphQLEnum<DCADynamicContentTargetScreenOrientationInput>> = nil
    ) {
      __data = InputDict([
        "width": width,
        "height": height,
        "colorDepth": colorDepth,
        "pixelRatio": pixelRatio,
        "orientation": orientation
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

    public var colorDepth: GraphQLNullable<Double> {
      get { __data["colorDepth"] }
      set { __data["colorDepth"] = newValue }
    }

    public var pixelRatio: GraphQLNullable<Double> {
      get { __data["pixelRatio"] }
      set { __data["pixelRatio"] = newValue }
    }

    public var orientation: GraphQLNullable<GraphQLEnum<DCADynamicContentTargetScreenOrientationInput>> {
      get { __data["orientation"] }
      set { __data["orientation"] = newValue }
    }
  }

}