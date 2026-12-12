// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension ShopUXLGraph.Unions {
  /// reponse for getting reslink event by id
  static let GroupsGetReslinkEventByIdResponse = Union(
    name: "GroupsGetReslinkEventByIdResponse",
    possibleTypes: [
      ShopUXLGraph.Objects.GroupsReslinkGuestEventRecord.self,
      ShopUXLGraph.Objects.ResponseError.self,
      ShopUXLGraph.Objects.UserInputError.self
    ]
  )
}