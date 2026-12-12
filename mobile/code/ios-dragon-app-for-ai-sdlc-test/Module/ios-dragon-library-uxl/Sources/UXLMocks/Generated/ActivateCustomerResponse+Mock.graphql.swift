// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class ActivateCustomerResponse: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.ActivateCustomerResponse
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<ActivateCustomerResponse>>

  public struct MockFields: Sendable {
    @Field<String>("rewardsNumber") public var rewardsNumber
    @Field<[EnrollAndActivateCustomerStatus?]>("status") public var status
  }
}

public extension Mock where O == ActivateCustomerResponse {
  convenience init(
    rewardsNumber: String? = nil,
    status: [(any AnyMock)?]? = nil
  ) {
    self.init()
    _setScalar(rewardsNumber, for: \.rewardsNumber)
    _setList(status, for: \.status)
  }
}
