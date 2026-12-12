// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Input to retrieve order by confirmation number
  struct CommerceOrderByConfirmationNumberInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      confirmationNumber: String,
      includeSiblingReservations: GraphQLNullable<Bool> = nil,
      numberType: GraphQLNullable<GraphQLEnum<CommerceOrderConfirmationNumberTypeInput>> = nil,
      currentOnly: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "confirmationNumber": confirmationNumber,
        "includeSiblingReservations": includeSiblingReservations,
        "numberType": numberType,
        "currentOnly": currentOnly
      ])
    }

    /// Guest user has to provide the reservation number
    public var confirmationNumber: String {
      get { __data["confirmationNumber"] }
      set { __data["confirmationNumber"] = newValue }
    }

    /// Whether to fetch sibling reservations
    public var includeSiblingReservations: GraphQLNullable<Bool> {
      get { __data["includeSiblingReservations"] }
      set { __data["includeSiblingReservations"] = newValue }
    }

    /// Type of reservation number
    public var numberType: GraphQLNullable<GraphQLEnum<CommerceOrderConfirmationNumberTypeInput>> {
      get { __data["numberType"] }
      set { __data["numberType"] = newValue }
    }

    /// if true, the search results will include only current reservations; otherwise, both current and historical reservations will be included. Defaults to true (i.e. only current reservations).
    public var currentOnly: GraphQLNullable<Bool> {
      get { __data["currentOnly"] }
      set { __data["currentOnly"] = newValue }
    }
  }

}