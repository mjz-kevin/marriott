// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class PersistentCartIntegrationError: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.PersistentCartIntegrationError
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<PersistentCartIntegrationError>>

  public struct MockFields: Sendable {
    @Field<String>("code") public var code
    @Field<Int>("httpStatus") public var httpStatus
    @Field<[ResponseMessageContainer]>("messages") public var messages
  }
}

public extension Mock where O == PersistentCartIntegrationError {
  convenience init(
    code: String = "",
    httpStatus: Int? = nil,
    messages: [Mock<ResponseMessageContainer>] = []
  ) {
    self.init()
    _setScalar(code, for: \.code)
    _setScalar(httpStatus, for: \.httpStatus)
    _setList(messages, for: \.messages)
  }
}
