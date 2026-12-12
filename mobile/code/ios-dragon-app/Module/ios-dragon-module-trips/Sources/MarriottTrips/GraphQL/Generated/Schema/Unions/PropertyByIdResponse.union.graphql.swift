// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension TripsUXLGraph.Unions {
  /// The possible responses for property by id
  static let PropertyByIdResponse = Union(
    name: "PropertyByIdResponse",
    possibleTypes: [
      TripsUXLGraph.Objects.Hotel.self,
      TripsUXLGraph.Objects.EntityNotFoundError.self,
      TripsUXLGraph.Objects.UserInputError.self
    ]
  )
}