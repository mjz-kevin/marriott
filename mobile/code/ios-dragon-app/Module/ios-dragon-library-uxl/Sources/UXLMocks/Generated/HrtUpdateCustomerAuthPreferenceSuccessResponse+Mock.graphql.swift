// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class HrtUpdateCustomerAuthPreferenceSuccessResponse: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.HrtUpdateCustomerAuthPreferenceSuccessResponse
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<HrtUpdateCustomerAuthPreferenceSuccessResponse>>

  public struct MockFields: Sendable {
    @Field<Bool>("mfaOptIn") public var mfaOptIn
  }
}

public extension Mock where O == HrtUpdateCustomerAuthPreferenceSuccessResponse {
  convenience init(
    mfaOptIn: Bool? = nil
  ) {
    self.init()
    _setScalar(mfaOptIn, for: \.mfaOptIn)
  }
}
