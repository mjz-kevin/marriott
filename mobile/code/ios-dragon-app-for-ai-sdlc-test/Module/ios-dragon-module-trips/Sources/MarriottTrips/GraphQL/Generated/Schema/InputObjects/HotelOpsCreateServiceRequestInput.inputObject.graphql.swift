// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Represents the necessary details to process a stay service request.
  struct HotelOpsCreateServiceRequestInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      quantity: GraphQLNullable<Int32> = nil,
      service: GraphQLNullable<HotelOpsCreateStayServiceInput> = nil,
      issueDate: GraphQLNullable<DateTime> = nil,
      dueDate: GraphQLNullable<DateTime> = nil,
      maxWaitTime: GraphQLNullable<Int32> = nil,
      requestNote: GraphQLNullable<String> = nil,
      status: GraphQLNullable<GraphQLEnum<HotelOpsServiceRequestStatusType>> = nil
    ) {
      __data = InputDict([
        "quantity": quantity,
        "service": service,
        "issueDate": issueDate,
        "dueDate": dueDate,
        "maxWaitTime": maxWaitTime,
        "requestNote": requestNote,
        "status": status
      ])
    }

    /// The number of items that are being requested.
    public var quantity: GraphQLNullable<Int32> {
      get { __data["quantity"] }
      set { __data["quantity"] = newValue }
    }

    /// The type of service that is being requested
    public var service: GraphQLNullable<HotelOpsCreateStayServiceInput> {
      get { __data["service"] }
      set { __data["service"] = newValue }
    }

    /// The date and time when the service request was issued or submitted.
    public var issueDate: GraphQLNullable<DateTime> {
      get { __data["issueDate"] }
      set { __data["issueDate"] = newValue }
    }

    /// The date by which the service request needs to be completed.
    public var dueDate: GraphQLNullable<DateTime> {
      get { __data["dueDate"] }
      set { __data["dueDate"] = newValue }
    }

    /// The maximum amount of time (in minutes) that the requester is willing to wait for the service request to be fulfilled.
    public var maxWaitTime: GraphQLNullable<Int32> {
      get { __data["maxWaitTime"] }
      set { __data["maxWaitTime"] = newValue }
    }

    /// Any additional information or specific instructions associated with the service request.
    public var requestNote: GraphQLNullable<String> {
      get { __data["requestNote"] }
      set { __data["requestNote"] = newValue }
    }

    /// The current status of the service request.
    public var status: GraphQLNullable<GraphQLEnum<HotelOpsServiceRequestStatusType>> {
      get { __data["status"] }
      set { __data["status"] = newValue }
    }
  }

}