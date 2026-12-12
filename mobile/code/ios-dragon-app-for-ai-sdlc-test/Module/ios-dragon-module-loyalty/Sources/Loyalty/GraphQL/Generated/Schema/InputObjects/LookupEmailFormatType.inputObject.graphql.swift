// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Lookup as input format
  struct LookupEmailFormatType: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      code: GraphQLNullable<GraphQLEnum<EmailForamtType>> = nil
    ) {
      __data = InputDict([
        "code": code
      ])
    }

    public var code: GraphQLNullable<GraphQLEnum<EmailForamtType>> {
      get { __data["code"] }
      set { __data["code"] = newValue }
    }
  }

}