// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension BookingUXLGraph.Unions {
  /// Possible responses when retrieving a cart by ID
  static let CommerceCartByIdResponse = Union(
    name: "CommerceCartByIdResponse",
    possibleTypes: [
      BookingUXLGraph.Objects.CommerceCart.self,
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