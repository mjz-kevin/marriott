// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Reservation input
  struct HotelOpsActiveStayReservationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      confirmationNumber: String,
      propertyCode: String,
      arrivalDate: Date,
      creationDate: GraphQLNullable<DateTime> = nil,
      departureDate: GraphQLNullable<Date> = nil
    ) {
      __data = InputDict([
        "confirmationNumber": confirmationNumber,
        "propertyCode": propertyCode,
        "arrivalDate": arrivalDate,
        "creationDate": creationDate,
        "departureDate": departureDate
      ])
    }

    /// The Marriott Confirmation number obtained from RDS upon successful creation of reservation.
    /// For eg: 88997865. Maximum length of the attribute: 60, Minimum length of the attribute: 1
    public var confirmationNumber: String {
      get { __data["confirmationNumber"] }
      set { __data["confirmationNumber"] = newValue }
    }

    /// Unique code assigned to the property
    public var propertyCode: String {
      get { __data["propertyCode"] }
      set { __data["propertyCode"] = newValue }
    }

    /// Guest selected date of arrival during reservation creation in the format of YYYY-MM-DD (example: 2024-01-27)
    public var arrivalDate: Date {
      get { __data["arrivalDate"] }
      set { __data["arrivalDate"] = newValue }
    }

    /// Reservation created date
    public var creationDate: GraphQLNullable<DateTime> {
      get { __data["creationDate"] }
      set { __data["creationDate"] = newValue }
    }

    /// The date of departure for the reservation. The date format is YYYY-MM-DD.
    public var departureDate: GraphQLNullable<Date> {
      get { __data["departureDate"] }
      set { __data["departureDate"] = newValue }
    }
  }

}