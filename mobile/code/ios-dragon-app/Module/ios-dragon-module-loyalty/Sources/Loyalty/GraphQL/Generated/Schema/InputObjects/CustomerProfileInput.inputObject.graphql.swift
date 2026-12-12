// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Input for customer profile update, gender only
  struct CustomerProfileInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      gender: GraphQLNullable<GraphQLEnum<Gender>> = nil
    ) {
      __data = InputDict([
        "gender": gender
      ])
    }

    /// Gender
    public var gender: GraphQLNullable<GraphQLEnum<Gender>> {
      get { __data["gender"] }
      set { __data["gender"] = newValue }
    }
  }

}