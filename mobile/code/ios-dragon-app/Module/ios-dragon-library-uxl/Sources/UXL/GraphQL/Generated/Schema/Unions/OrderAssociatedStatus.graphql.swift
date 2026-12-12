// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLGraph.Unions {
  nonisolated static let OrderAssociatedStatus = Union(
    name: "OrderAssociatedStatus",
    possibleTypes: [
      UXLGraph.Objects.OrderNotFoundError.self,
      UXLGraph.Objects.UserInputError.self,
      UXLGraph.Objects.ResponseError.self,
      UXLGraph.Objects.ResponseSuccess.self
    ]
  )
}