// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class CustomerName: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.CustomerName
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<CustomerName>>

  public struct MockFields: Sendable {
    @Field<String>("givenName") public var givenName
    @Field<String>("middleName") public var middleName
    @Field<String>("surname") public var surname
  }
}

public extension Mock where O == CustomerName {
  convenience init(
    givenName: String = "",
    middleName: String? = nil,
    surname: String = ""
  ) {
    self.init()
    _setScalar(givenName, for: \.givenName)
    _setScalar(middleName, for: \.middleName)
    _setScalar(surname, for: \.surname)
  }
}
