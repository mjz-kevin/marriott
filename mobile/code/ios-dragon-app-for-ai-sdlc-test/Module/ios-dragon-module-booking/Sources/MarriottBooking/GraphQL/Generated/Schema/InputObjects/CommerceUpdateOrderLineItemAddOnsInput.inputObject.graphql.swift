// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Special Requests addons (free /chargeable) for a room/Non-room product. These are mostly non-guaranteeable
  struct CommerceUpdateOrderLineItemAddOnsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      endDate: GraphQLNullable<Date> = nil,
      requestCode: String,
      startDate: GraphQLNullable<Date> = nil
    ) {
      __data = InputDict([
        "endDate": endDate,
        "requestCode": requestCode,
        "startDate": startDate
      ])
    }

    /// End date of the special request add-on, YYYY-MM-DD
    public var endDate: GraphQLNullable<Date> {
      get { __data["endDate"] }
      set { __data["endDate"] = newValue }
    }

    /// Request code of special request preference or add-on, for example N2
    public var requestCode: String {
      get { __data["requestCode"] }
      set { __data["requestCode"] = newValue }
    }

    /// Start date of the special request add-on, YYYY-MM-DD
    public var startDate: GraphQLNullable<Date> {
      get { __data["startDate"] }
      set { __data["startDate"] = newValue }
    }
  }

}