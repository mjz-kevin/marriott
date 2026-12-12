// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class ResponseMessageContainer: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.ResponseMessageContainer
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<ResponseMessageContainer>>

  public struct MockFields: Sendable {
    @Field<ResponseMessage>("user") public var user
  }
}

public extension Mock where O == ResponseMessageContainer {
  convenience init(
    user: Mock<ResponseMessage>? = nil
  ) {
    self.init()
    _setEntity(user, for: \.user)
  }
}
