// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Currency option input
  struct HotelOpsActiveStayCurrencyInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      code: GraphQLNullable<String> = nil,
      displayName: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "code": code,
        "displayName": displayName
      ])
    }

    /// Currency code supported by the property
    public var code: GraphQLNullable<String> {
      get { __data["code"] }
      set { __data["code"] = newValue }
    }

    /// Currency name/description
    public var displayName: GraphQLNullable<String> {
      get { __data["displayName"] }
      set { __data["displayName"] = newValue }
    }
  }

}