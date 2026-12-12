// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Represents the input for an order ID and a list of detailed service requests.
  struct HotelOpsCreateStayServiceRequestInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      orderId: GraphQLNullable<ID> = nil,
      reservation: HotelOpsActiveStayReservationInput,
      serviceRequests: [HotelOpsCreateServiceRequestInput],
      source: GraphQLEnum<HotelOpsSourceChannel>
    ) {
      __data = InputDict([
        "orderId": orderId,
        "reservation": reservation,
        "serviceRequests": serviceRequests,
        "source": source
      ])
    }

    /// The unique identifier for the order associated with the service requests.
    public var orderId: GraphQLNullable<ID> {
      get { __data["orderId"] }
      set { __data["orderId"] = newValue }
    }

    /// Details of the active stay reservation
    public var reservation: HotelOpsActiveStayReservationInput {
      get { __data["reservation"] }
      set { __data["reservation"] = newValue }
    }

    /// A list of detailed service requests. Each item in the list contains the necessary details to process a specific service request.
    public var serviceRequests: [HotelOpsCreateServiceRequestInput] {
      get { __data["serviceRequests"] }
      set { __data["serviceRequests"] = newValue }
    }

    /// Source from where the request is received
    public var source: GraphQLEnum<HotelOpsSourceChannel> {
      get { __data["source"] }
      set { __data["source"] = newValue }
    }
  }

}