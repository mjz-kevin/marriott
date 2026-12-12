// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension TripsUXLGraph.Unions {
  /// Possible return types for customer orders by status
  static let CustomerOrdersByStatusResponse = Union(
    name: "CustomerOrdersByStatusResponse",
    possibleTypes: [
      TripsUXLGraph.Objects.CommerceOrderConnection.self,
      TripsUXLGraph.Objects.ResponseError.self,
      TripsUXLGraph.Objects.UserInputError.self,
      TripsUXLGraph.Objects.NotFoundError.self,
      TripsUXLGraph.Objects.AuthenticationError.self,
      TripsUXLGraph.Objects.ForbiddenError.self,
      TripsUXLGraph.Objects.BadRequest.self,
      TripsUXLGraph.Objects.InternalServerError.self
    ]
  )
}