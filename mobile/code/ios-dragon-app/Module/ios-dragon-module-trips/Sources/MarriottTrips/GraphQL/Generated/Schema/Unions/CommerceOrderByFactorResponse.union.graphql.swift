// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension TripsUXLGraph.Unions {
  /// Possible responses when retrieving an order by factors
  static let CommerceOrderByFactorResponse = Union(
    name: "CommerceOrderByFactorResponse",
    possibleTypes: [
      TripsUXLGraph.Objects.CommerceOrder.self,
      TripsUXLGraph.Objects.ResponseError.self,
      TripsUXLGraph.Objects.NotFoundError.self,
      TripsUXLGraph.Objects.AuthenticationError.self,
      TripsUXLGraph.Objects.UserInputError.self,
      TripsUXLGraph.Objects.ForbiddenError.self,
      TripsUXLGraph.Objects.BadRequest.self,
      TripsUXLGraph.Objects.InternalServerError.self
    ]
  )
}