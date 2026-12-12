// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension BookingUXLGraph.Unions {
  /// Possible responses when creating a cart
  static let CommerceCreateCartResponse = Union(
    name: "CommerceCreateCartResponse",
    possibleTypes: [
      BookingUXLGraph.Objects.CommerceCreateCartResults.self,
      BookingUXLGraph.Objects.ResponseError.self,
      BookingUXLGraph.Objects.NotFoundError.self,
      BookingUXLGraph.Objects.AuthenticationError.self,
      BookingUXLGraph.Objects.UserInputError.self,
      BookingUXLGraph.Objects.ForbiddenError.self,
      BookingUXLGraph.Objects.BadRequest.self
    ]
  )
}