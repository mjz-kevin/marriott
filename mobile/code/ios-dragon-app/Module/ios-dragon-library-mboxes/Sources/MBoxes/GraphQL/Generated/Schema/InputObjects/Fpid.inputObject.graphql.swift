// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct Fpid: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: String,
      authenticatedState: String,
      primary: Bool
    ) {
      __data = InputDict([
        "id": id,
        "authenticatedState": authenticatedState,
        "primary": primary
      ])
    }

    public var id: String {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    public var authenticatedState: String {
      get { __data["authenticatedState"] }
      set { __data["authenticatedState"] = newValue }
    }

    public var primary: Bool {
      get { __data["primary"] }
      set { __data["primary"] = newValue }
    }
  }

}