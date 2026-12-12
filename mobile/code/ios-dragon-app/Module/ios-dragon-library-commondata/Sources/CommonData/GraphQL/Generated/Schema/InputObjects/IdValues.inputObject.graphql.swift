// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Search terms, values vary for each search query
  struct IdValues: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: GraphQLNullable<String> = nil,
      values: GraphQLNullable<[String?]> = nil
    ) {
      __data = InputDict([
        "id": id,
        "values": values
      ])
    }

    /// Unique identifier passed in search queries input
    public var id: GraphQLNullable<String> {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    /// List of values passed in search queries input, against the unique identifier
    public var values: GraphQLNullable<[String?]> {
      get { __data["values"] }
      set { __data["values"] = newValue }
    }
  }

}