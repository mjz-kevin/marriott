// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Add-ons input on a product along with the room number
  struct CommerceCartAddOnsByRoomInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      addOnDetails: GraphQLNullable<[CommerceCartAddOnsInput]> = nil,
      ordinal: Int32
    ) {
      __data = InputDict([
        "addOnDetails": addOnDetails,
        "ordinal": ordinal
      ])
    }

    /// Requested add-ons for DSP and Marsha properties, plus, only non-guaranteed ones for ACRS properties
    public var addOnDetails: GraphQLNullable<[CommerceCartAddOnsInput]> {
      get { __data["addOnDetails"] }
      set { __data["addOnDetails"] = newValue }
    }

    /// Ordinal or room number to which this request code needs to be associated with
    public var ordinal: Int32 {
      get { __data["ordinal"] }
      set { __data["ordinal"] = newValue }
    }
  }

}