// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// feature code and value to add for consumer
  struct CustomerFeaturesInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      value: String,
      code: GraphQLEnum<ConsumerFeatureTypes>
    ) {
      __data = InputDict([
        "value": value,
        "code": code
      ])
    }

    /// input value for the feature group
    public var value: String {
      get { __data["value"] }
      set { __data["value"] = newValue }
    }

    /// enum to select of feature type
    public var code: GraphQLEnum<ConsumerFeatureTypes> {
      get { __data["code"] }
      set { __data["code"] = newValue }
    }
  }

}