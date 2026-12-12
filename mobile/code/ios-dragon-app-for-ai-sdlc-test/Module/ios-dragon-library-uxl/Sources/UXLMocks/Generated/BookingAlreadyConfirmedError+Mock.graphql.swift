// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class BookingAlreadyConfirmedError: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.BookingAlreadyConfirmedError
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<BookingAlreadyConfirmedError>>

  public struct MockFields: Sendable {
    @Field<String>("code") public var code
    @Field<Int>("httpStatus") public var httpStatus
    @Field<[ResponseMessageContainer]>("messages") public var messages
  }
}

public extension Mock where O == BookingAlreadyConfirmedError {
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
