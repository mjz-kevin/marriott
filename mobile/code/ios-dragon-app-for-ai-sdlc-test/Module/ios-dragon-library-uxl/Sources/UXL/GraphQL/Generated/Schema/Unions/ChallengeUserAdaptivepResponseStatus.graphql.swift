// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLGraph.Unions {
  nonisolated static let ChallengeUserAdaptivepResponseStatus = Union(
    name: "ChallengeUserAdaptivepResponseStatus",
    possibleTypes: [
      UXLGraph.Objects.InvalidSessionError.self,
      UXLGraph.Objects.UserInputError.self,
      UXLGraph.Objects.ResponseError.self,
      UXLGraph.Objects.ResponseSuccess.self,
      UXLGraph.Objects.SessionExpiredError.self
    ]
  )
}