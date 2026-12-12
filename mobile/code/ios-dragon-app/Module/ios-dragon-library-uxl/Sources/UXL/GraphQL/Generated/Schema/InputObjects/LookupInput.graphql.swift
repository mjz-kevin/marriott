// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Lookup input
  nonisolated struct LookupInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      code: String
    ) {
      __data = InputDict([
        "code": code
      ])
    }

    /// Unique code
    public var code: String {
      get { __data["code"] }
      set { __data["code"] = newValue }
    }
  }

}