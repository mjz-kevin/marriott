// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension TripsUXLGraph.Unions {
  /// All possible responses when creating NUA request for an order line item
  static let CommerceCreateOrderLineItemAwardRequestResponse = Union(
    name: "CommerceCreateOrderLineItemAwardRequestResponse",
    possibleTypes: [
      TripsUXLGraph.Objects.ResponseSuccess.self,
      TripsUXLGraph.Objects.ResponseError.self,
      TripsUXLGraph.Objects.NotFoundError.self,
      TripsUXLGraph.Objects.AuthenticationError.self,
      TripsUXLGraph.Objects.UserInputError.self,
      TripsUXLGraph.Objects.ForbiddenError.self,
      TripsUXLGraph.Objects.BadRequest.self,
      TripsUXLGraph.Objects.InvalidOrderIdError.self,
      TripsUXLGraph.Objects.InvalidItemIdError.self,
      TripsUXLGraph.Objects.InvalidRoomTypeError.self,
      TripsUXLGraph.Objects.ReservationNotModifiableError.self,
      TripsUXLGraph.Objects.InternalServerError.self
    ]
  )
}