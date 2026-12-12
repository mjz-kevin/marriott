// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// The necessary parameters required to pull a hotel booking and its folio details from the HINT API.
  struct PmsReservationFolioInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cursorId: String,
      propertyCode: String,
      reservationId: String,
      folioId: String
    ) {
      __data = InputDict([
        "cursorId": cursorId,
        "propertyCode": propertyCode,
        "reservationId": reservationId,
        "folioId": folioId
      ])
    }

    public var cursorId: String {
      get { __data["cursorId"] }
      set { __data["cursorId"] = newValue }
    }

    /// The hotel property to pull events for.
    public var propertyCode: String {
      get { __data["propertyCode"] }
      set { __data["propertyCode"] = newValue }
    }

    /// The reservation id for the property
    public var reservationId: String {
      get { __data["reservationId"] }
      set { __data["reservationId"] = newValue }
    }

    /// The folio id for the reservation
    public var folioId: String {
      get { __data["folioId"] }
      set { __data["folioId"] = newValue }
    }
  }

}