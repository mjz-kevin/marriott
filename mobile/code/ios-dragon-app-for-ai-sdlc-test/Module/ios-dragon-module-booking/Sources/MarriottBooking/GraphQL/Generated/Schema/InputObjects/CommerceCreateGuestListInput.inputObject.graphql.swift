// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct CommerceCreateGuestListInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      guests: [CommerceCreateGuestInput]
    ) {
      __data = InputDict([
        "guests": guests
      ])
    }

    public var guests: [CommerceCreateGuestInput] {
      get { __data["guests"] }
      set { __data["guests"] = newValue }
    }
  }

}