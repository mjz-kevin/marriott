// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class CustomerPhone: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.CustomerPhone
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<CustomerPhone>>

  public struct MockFields: Sendable {
    @Field<Lookup>("country") public var country
    @Field<String>("number") public var number
    @Field<Lookup>("type") public var type
  }
}

public extension Mock where O == CustomerPhone {
  convenience init(
    country: Mock<Lookup>? = nil,
    number: String? = nil,
    type: Mock<Lookup>? = nil
  ) {
    self.init()
    _setEntity(country, for: \.country)
    _setScalar(number, for: \.number)
    _setEntity(type, for: \.type)
  }
}
