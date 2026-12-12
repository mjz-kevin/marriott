// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class ChallengeUserAdaptiveResponse: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.ChallengeUserAdaptiveResponse
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<ChallengeUserAdaptiveResponse>>

  public struct MockFields: Sendable {
    @Field<String>("sessionId") public var sessionId
    @Field<[ChallengeUserAdaptivepResponseStatus?]>("status") public var status
  }
}

public extension Mock where O == ChallengeUserAdaptiveResponse {
  convenience init(
    sessionId: String? = nil,
    status: [(any AnyMock)?]? = nil
  ) {
    self.init()
    _setScalar(sessionId, for: \.sessionId)
    _setList(status, for: \.status)
  }
}
