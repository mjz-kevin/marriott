// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension HarnessAppGraph.Unions {
  /// Possible return types for customer orders by status
  static let CustomerOrdersByStatusResponse = Union(
    name: "CustomerOrdersByStatusResponse",
    possibleTypes: [
      HarnessAppGraph.Objects.CommerceOrderConnection.self,
      HarnessAppGraph.Objects.ResponseError.self,
      HarnessAppGraph.Objects.UserInputError.self,
      HarnessAppGraph.Objects.NotFoundError.self,
      HarnessAppGraph.Objects.AuthenticationError.self,
      HarnessAppGraph.Objects.ForbiddenError.self,
      HarnessAppGraph.Objects.BadRequest.self,
      HarnessAppGraph.Objects.InternalServerError.self
    ]
  )
}