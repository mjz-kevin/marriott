// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension ShopUXLGraph {
  /// The query parameters which can be passed to the prequal API
  struct PrequalInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      offerIdentifier: String,
      placementGroup: GraphQLNullable<String> = nil,
      skipChase: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "offerIdentifier": offerIdentifier,
        "placementGroup": placementGroup,
        "skipChase": skipChase
      ])
    }

    /// The offer identifier
    public var offerIdentifier: String {
      get { __data["offerIdentifier"] }
      set { __data["offerIdentifier"] = newValue }
    }

    /// The placement group
    public var placementGroup: GraphQLNullable<String> {
      get { __data["placementGroup"] }
      set { __data["placementGroup"] = newValue }
    }

    /// condition to skipChase
    public var skipChase: GraphQLNullable<Bool> {
      get { __data["skipChase"] }
      set { __data["skipChase"] = newValue }
    }
  }

}