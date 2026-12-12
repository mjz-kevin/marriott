// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class CustomerActivationReadinessResponse: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.CustomerActivationReadinessResponse
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<CustomerActivationReadinessResponse>>

  public struct MockFields: Sendable {
    @Field<String>("email") public var email
    @Field<String>("number") public var number
    @Field<[Lookup?]>("programs") public var programs
    @Field<[ResponseStatus?]>("status") public var status
  }
}

public extension Mock where O == CustomerActivationReadinessResponse {
  convenience init(
    email: String? = nil,
    number: String? = nil,
    programs: [Mock<Lookup>?]? = nil,
    status: [(any AnyMock)?]? = nil
  ) {
    self.init()
    _setScalar(email, for: \.email)
    _setScalar(number, for: \.number)
    _setList(programs, for: \.programs)
    _setList(status, for: \.status)
  }
}
