// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class RegisterMobilePhoneResponse: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.RegisterMobilePhoneResponse
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<RegisterMobilePhoneResponse>>

  public struct MockFields: Sendable {
    @Field<Bool>("isPhoneUpdated") public var isPhoneUpdated
    @Field<String>("rewardsNumber") public var rewardsNumber
    @Field<[RegisterMobilePhoneResponseStatus?]>("status") public var status
  }
}

public extension Mock where O == RegisterMobilePhoneResponse {
  convenience init(
    isPhoneUpdated: Bool? = nil,
    rewardsNumber: String? = nil,
    status: [(any AnyMock)?]? = nil
  ) {
    self.init()
    _setScalar(isPhoneUpdated, for: \.isPhoneUpdated)
    _setScalar(rewardsNumber, for: \.rewardsNumber)
    _setList(status, for: \.status)
  }
}
