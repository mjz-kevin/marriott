// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class ResponseMessage: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.ResponseMessage
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<ResponseMessage>>

  public struct MockFields: Sendable {
    @Field<String>("details") public var details
    @Field<String>("field") public var field
    @Field<String>("id") public var id
    @Field<String>("message") public var message
    @Field<String>("type") public var type
  }
}

public extension Mock where O == ResponseMessage {
  convenience init(
    details: String? = nil,
    field: String? = nil,
    id: String? = nil,
    message: String? = nil,
    type: String? = nil
  ) {
    self.init()
    _setScalar(details, for: \.details)
    _setScalar(field, for: \.field)
    _setScalar(id, for: \.id)
    _setScalar(message, for: \.message)
    _setScalar(type, for: \.type)
  }
}
