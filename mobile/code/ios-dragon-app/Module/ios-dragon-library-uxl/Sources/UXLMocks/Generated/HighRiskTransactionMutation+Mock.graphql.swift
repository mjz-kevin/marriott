// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class HighRiskTransactionMutation: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.HighRiskTransactionMutation
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<HighRiskTransactionMutation>>

  public struct MockFields: Sendable {
    @Field<HrtUpdateCustomerAuthPreferenceResponse>("updateCustomerAuthPreference") public var updateCustomerAuthPreference
  }
}

public extension Mock where O == HighRiskTransactionMutation {
  convenience init(
    updateCustomerAuthPreference: (any AnyMock)? = nil
  ) {
    self.init()
    _setEntity(updateCustomerAuthPreference, for: \.updateCustomerAuthPreference)
  }
}
