// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentTargetAddressInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      url: GraphQLNullable<String> = nil,
      referringUrl: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "url": url,
        "referringUrl": referringUrl
      ])
    }

    public var url: GraphQLNullable<String> {
      get { __data["url"] }
      set { __data["url"] = newValue }
    }

    public var referringUrl: GraphQLNullable<String> {
      get { __data["referringUrl"] }
      set { __data["referringUrl"] = newValue }
    }
  }

}