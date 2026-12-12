// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension TripsUXLGraph.Unions {
  /// The difference kinds of responses possible when associating an order to a member profile
  static let CommerceAddOrderToProfileResponse = Union(
    name: "CommerceAddOrderToProfileResponse",
    possibleTypes: [
      TripsUXLGraph.Objects.CommerceOrder.self,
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