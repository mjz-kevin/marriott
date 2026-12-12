// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension ShopUXLGraph {
  /// Calendar Search by a property
  struct CalendarSearchByPropertyInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      propertyId: ID,
      options: CalendarSearchOptionsInput
    ) {
      __data = InputDict([
        "propertyId": propertyId,
        "options": options
      ])
    }

    /// Property identifier
    public var propertyId: ID {
      get { __data["propertyId"] }
      set { __data["propertyId"] = newValue }
    }

    /// Search options
    public var options: CalendarSearchOptionsInput {
      get { __data["options"] }
      set { __data["options"] = newValue }
    }
  }

}