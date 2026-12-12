// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension BookingUXLGraph.Unions {
  /// TODO: Add description
  static let CommerceProductByIdResponse = Union(
    name: "CommerceProductByIdResponse",
    possibleTypes: [
      BookingUXLGraph.Objects.HotelRoom.self,
      BookingUXLGraph.Objects.ResponseError.self,
      BookingUXLGraph.Objects.EntityNotFoundError.self,
      BookingUXLGraph.Objects.NotFoundError.self,
      BookingUXLGraph.Objects.UserInputError.self,
      BookingUXLGraph.Objects.BadRequest.self,
      BookingUXLGraph.Objects.InternalServerError.self
    ]
  )
}