// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Sort options for lowest available rates search
  struct SearchLowestAvailableRatesSort: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      fields: GraphQLNullable<[SearchLowestAvailableRatesSortOrder?]> = nil
    ) {
      __data = InputDict([
        "fields": fields
      ])
    }

    public var fields: GraphQLNullable<[SearchLowestAvailableRatesSortOrder?]> {
      get { __data["fields"] }
      set { __data["fields"] = newValue }
    }
  }

}