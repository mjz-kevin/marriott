// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentTargetPropertyInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      token: String
    ) {
      __data = InputDict([
        "token": token
      ])
    }

    public var token: String {
      get { __data["token"] }
      set { __data["token"] = newValue }
    }
  }

}