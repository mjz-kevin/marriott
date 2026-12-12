// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class UpdateCustomerPasswordResponse: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.UpdateCustomerPasswordResponse
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<UpdateCustomerPasswordResponse>>

  public struct MockFields: Sendable {
    @Field<String>("email") public var email
    @Field<[UpdateCustomerPasswordStatus?]>("status") public var status
  }
}

public extension Mock where O == UpdateCustomerPasswordResponse {
  convenience init(
    email: String? = nil,
    status: [(any AnyMock)?]? = nil
  ) {
    self.init()
    _setScalar(email, for: \.email)
    _setList(status, for: \.status)
  }
}
