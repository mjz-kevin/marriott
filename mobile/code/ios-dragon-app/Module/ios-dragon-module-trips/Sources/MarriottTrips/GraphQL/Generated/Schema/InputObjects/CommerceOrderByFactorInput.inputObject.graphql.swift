// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Input data for retrieving a order by various factor
  struct CommerceOrderByFactorInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      confirmationNumber: ID,
      firstName: String,
      lastName: String,
      startDate: Date,
      includeSiblingReservations: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "confirmationNumber": confirmationNumber,
        "firstName": firstName,
        "lastName": lastName,
        "startDate": startDate,
        "includeSiblingReservations": includeSiblingReservations
      ])
    }

    /// Confirmation number or a Cancellation number of a room, to be retrieved.
    public var confirmationNumber: ID {
      get { __data["confirmationNumber"] }
      set { __data["confirmationNumber"] = newValue }
    }

    /// Order owner's first name - guest user has to provide the first name
    public var firstName: String {
      get { __data["firstName"] }
      set { __data["firstName"] = newValue }
    }

    /// Order owner's last name - guest user has to provide the last name
    public var lastName: String {
      get { __data["lastName"] }
      set { __data["lastName"] = newValue }
    }

    /// Order start date - guest user has to provide the check-in date
    public var startDate: Date {
      get { __data["startDate"] }
      set { __data["startDate"] = newValue }
    }

    /// Whether to fetch sibling reservations
    public var includeSiblingReservations: GraphQLNullable<Bool> {
      get { __data["includeSiblingReservations"] }
      set { __data["includeSiblingReservations"] = newValue }
    }
  }

}