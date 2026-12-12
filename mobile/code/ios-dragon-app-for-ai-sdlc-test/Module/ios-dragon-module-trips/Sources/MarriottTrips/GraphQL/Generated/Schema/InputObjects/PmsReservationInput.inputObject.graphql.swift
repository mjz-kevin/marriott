// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// The necessary parameters required to pull a hotel booking and its details from the HINT API.
  struct PmsReservationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      propertyCode: String,
      reservationId: ID
    ) {
      __data = InputDict([
        "propertyCode": propertyCode,
        "reservationId": reservationId
      ])
    }

    /// The hotel property to pull events for.
    public var propertyCode: String {
      get { __data["propertyCode"] }
      set { __data["propertyCode"] = newValue }
    }

    /// The reservation id for the property
    public var reservationId: ID {
      get { __data["reservationId"] }
      set { __data["reservationId"] = newValue }
    }
  }

}