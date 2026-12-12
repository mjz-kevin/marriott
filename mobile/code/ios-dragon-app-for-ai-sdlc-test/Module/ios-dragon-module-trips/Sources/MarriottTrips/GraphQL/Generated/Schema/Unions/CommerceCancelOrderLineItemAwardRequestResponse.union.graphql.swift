// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension TripsUXLGraph.Unions {
  /// All possible responses when cancelling NUA request for an order line item
  static let CommerceCancelOrderLineItemAwardRequestResponse = Union(
    name: "CommerceCancelOrderLineItemAwardRequestResponse",
    possibleTypes: [
      TripsUXLGraph.Objects.ResponseSuccess.self,
      TripsUXLGraph.Objects.ResponseError.self,
      TripsUXLGraph.Objects.NotFoundError.self,
      TripsUXLGraph.Objects.AuthenticationError.self,
      TripsUXLGraph.Objects.UserInputError.self,
      TripsUXLGraph.Objects.ForbiddenError.self,
      TripsUXLGraph.Objects.BadRequest.self,
      TripsUXLGraph.Objects.PreconditionFailedError.self,
      TripsUXLGraph.Objects.InvalidOrderIdError.self,
      TripsUXLGraph.Objects.InvalidOrderLineItemIdError.self,
      TripsUXLGraph.Objects.InternalServerError.self
    ]
  )
}