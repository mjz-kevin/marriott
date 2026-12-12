// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension TripsUXLGraph.Unions {
  /// This represents all the possible response statuses for cancel order line item mutation
  static let CommerceCancelOrderItemResponse = Union(
    name: "CommerceCancelOrderItemResponse",
    possibleTypes: [
      TripsUXLGraph.Objects.CommerceCancelOrderItemConfirmationRequiredResponse.self,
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