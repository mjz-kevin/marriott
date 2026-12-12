// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class Phone: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.Phone
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<Phone>>

  public struct MockFields: Sendable {
    @Field<PhoneNumber>("number") public var number
    @Field<PhoneLookup>("type") public var type
  }
}

public extension Mock where O == Phone {
  convenience init(
    number: Mock<PhoneNumber>? = nil,
    type: Mock<PhoneLookup>? = nil
  ) {
    self.init()
    _setEntity(number, for: \.number)
    _setEntity(type, for: \.type)
  }
}
