// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension BookingUXLGraph.Unions {
  /// Possible responses when deleting a cart
  static let CommerceDeleteCartResponse = Union(
    name: "CommerceDeleteCartResponse",
    possibleTypes: [
      BookingUXLGraph.Objects.ResponseSuccess.self,
      BookingUXLGraph.Objects.ResponseError.self,
      BookingUXLGraph.Objects.NotFoundError.self,
      BookingUXLGraph.Objects.AuthenticationError.self,
      BookingUXLGraph.Objects.UserInputError.self,
      BookingUXLGraph.Objects.ForbiddenError.self,
      BookingUXLGraph.Objects.BadRequest.self,
      BookingUXLGraph.Objects.InternalServerError.self
    ]
  )
}