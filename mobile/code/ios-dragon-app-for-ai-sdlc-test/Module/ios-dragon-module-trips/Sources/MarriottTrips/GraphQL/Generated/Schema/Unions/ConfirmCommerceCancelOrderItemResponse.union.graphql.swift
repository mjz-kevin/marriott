// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension TripsUXLGraph.Unions {
  /// This represents all the possible response statuses when confirming the cancellation of an order line item
  static let ConfirmCommerceCancelOrderItemResponse = Union(
    name: "ConfirmCommerceCancelOrderItemResponse",
    possibleTypes: [
      TripsUXLGraph.Objects.CommerceCancelOrderItemSuccessResponse.self,
      TripsUXLGraph.Objects.ResponseError.self,
      TripsUXLGraph.Objects.UserInputError.self,
      TripsUXLGraph.Objects.UnauthenticTravelAgentError.self,
      TripsUXLGraph.Objects.NotFoundError.self,
      TripsUXLGraph.Objects.AuthenticationError.self,
      TripsUXLGraph.Objects.ForbiddenError.self,
      TripsUXLGraph.Objects.InternalServerError.self
    ]
  )
}