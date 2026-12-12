// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class CustomerProfile: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.CustomerProfile
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<CustomerProfile>>

  public struct MockFields: Sendable {
    @Field<Lookup>("localizedLanguage") public var localizedLanguage
    @Field<CustomerName>("name") public var name
  }
}

public extension Mock where O == CustomerProfile {
  convenience init(
    localizedLanguage: Mock<Lookup>? = nil,
    name: Mock<CustomerName>? = nil
  ) {
    self.init()
    _setEntity(localizedLanguage, for: \.localizedLanguage)
    _setEntity(name, for: \.name)
  }
}
