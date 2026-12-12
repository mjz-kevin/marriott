// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension BookingUXLGraph.Unions {
  /// Possible success and error responses for available add-ons
  static let HotelRoomAvailableAddOnsRelationship = Union(
    name: "HotelRoomAvailableAddOnsRelationship",
    possibleTypes: [
      BookingUXLGraph.Objects.HotelRoomAvailableAddOns.self,
      BookingUXLGraph.Objects.InvalidStartDateError.self,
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