// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Create order line item NUA requests input - An award-request is aligned to an item ID and award-request code
  struct CommerceCreateOrderLineItemAwardRequestInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      confirmationNumber: String,
      propertyId: String,
      orderRevisionNumber: Int32,
      reservationRevisionNumber: Int32,
      roomTypes: [String],
      nuaSpecialRequestCode: GraphQLEnum<NuaSpecialRequestCode>
    ) {
      __data = InputDict([
        "confirmationNumber": confirmationNumber,
        "propertyId": propertyId,
        "orderRevisionNumber": orderRevisionNumber,
        "reservationRevisionNumber": reservationRevisionNumber,
        "roomTypes": roomTypes,
        "nuaSpecialRequestCode": nuaSpecialRequestCode
      ])
    }

    /// Confirmation number of the room for which update is required - order line item Id
    public var confirmationNumber: String {
      get { __data["confirmationNumber"] }
      set { __data["confirmationNumber"] = newValue }
    }

    /// Property code associated to the reservation
    public var propertyId: String {
      get { __data["propertyId"] }
      set { __data["propertyId"] = newValue }
    }

    /// revision number of the order on which modification is being done. This field can be populated from orderRevisionNumber from retrieve order response
    public var orderRevisionNumber: Int32 {
      get { __data["orderRevisionNumber"] }
      set { __data["orderRevisionNumber"] = newValue }
    }

    /// revision number of the confirmation on which modification is being done. This field can be populated from reservationRevisionNumber in retrieve order response
    public var reservationRevisionNumber: Int32 {
      get { __data["reservationRevisionNumber"] }
      set { __data["reservationRevisionNumber"] = newValue }
    }

    /// The types of rooms available for the property
    public var roomTypes: [String] {
      get { __data["roomTypes"] }
      set { __data["roomTypes"] = newValue }
    }

    /// Special Requests addons (free /chargeable) for a room/Non-room product. These are mostly non guaranteeable
    public var nuaSpecialRequestCode: GraphQLEnum<NuaSpecialRequestCode> {
      get { __data["nuaSpecialRequestCode"] }
      set { __data["nuaSpecialRequestCode"] = newValue }
    }
  }

}