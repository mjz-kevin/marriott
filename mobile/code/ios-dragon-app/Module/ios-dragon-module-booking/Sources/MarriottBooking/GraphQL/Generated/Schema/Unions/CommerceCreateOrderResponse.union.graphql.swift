// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension BookingUXLGraph.Unions {
  /// All possible responses when creating an order
  static let CommerceCreateOrderResponse = Union(
    name: "CommerceCreateOrderResponse",
    possibleTypes: [
      BookingUXLGraph.Objects.CommerceOrder.self,
      BookingUXLGraph.Objects.ResponseError.self,
      BookingUXLGraph.Objects.NotFoundError.self,
      BookingUXLGraph.Objects.AuthenticationError.self,
      BookingUXLGraph.Objects.UserInputError.self,
      BookingUXLGraph.Objects.ForbiddenError.self,
      BookingUXLGraph.Objects.BadRequest.self,
      BookingUXLGraph.Objects.InternalServerError.self,
      BookingUXLGraph.Objects.UnauthenticTravelAgentError.self
    ]
  )
}