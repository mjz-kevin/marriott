// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class ForcePasswordChangeResponse: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.ForcePasswordChangeResponse
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<ForcePasswordChangeResponse>>

  public struct MockFields: Sendable {
    @Field<String>("alternateCustomerId") public var alternateCustomerId
    @Field<Bool>("forcePasswordChange") public var forcePasswordChange
    @Field<Bool>("otpRequired") public var otpRequired
    @Field<String>("sessionId") public var sessionId
  }
}

public extension Mock where O == ForcePasswordChangeResponse {
  convenience init(
    alternateCustomerId: String? = nil,
    forcePasswordChange: Bool? = nil,
    otpRequired: Bool = false,
    sessionId: String? = nil
  ) {
    self.init()
    _setScalar(alternateCustomerId, for: \.alternateCustomerId)
    _setScalar(forcePasswordChange, for: \.forcePasswordChange)
    _setScalar(otpRequired, for: \.otpRequired)
    _setScalar(sessionId, for: \.sessionId)
  }
}
