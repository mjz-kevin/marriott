// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Information about when the guest is estimated to check-in or check-out the property
  struct CommerceUpdateOrderLineItemArrivalDepartureInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      text: GraphQLNullable<String> = nil,
      time: Time,
      date: Date
    ) {
      __data = InputDict([
        "text": text,
        "time": time,
        "date": date
      ])
    }

    /// Comments/information related to arrival/departure
    public var text: GraphQLNullable<String> {
      get { __data["text"] }
      set { __data["text"] = newValue }
    }

    /// Arrival/Departure time in HH:MM:SS format. This time as per the Hotel Property's Locale/Timezone
    public var time: Time {
      get { __data["time"] }
      set { __data["time"] = newValue }
    }

    /// Date of Arrival/Departure to/from hotel in YYYY-MM-DD format
    public var date: Date {
      get { __data["date"] }
      set { __data["date"] = newValue }
    }
  }

}