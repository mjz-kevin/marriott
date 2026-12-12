// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class CustomerPreference: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.CustomerPreference
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<CustomerPreference>>

  public struct MockFields: Sendable {
    @Field<Lookup>("category") public var category
    @Field<String>("description") public var description
    @Field<UXLGraph.ID>("id") public var id
    @Field<CustomerPreferenceScope>("scope") public var scope
  }
}

public extension Mock where O == CustomerPreference {
  convenience init(
    category: Mock<Lookup>? = nil,
    description: String? = nil,
    id: UXLGraph.ID = "",
    scope: Mock<CustomerPreferenceScope>? = nil
  ) {
    self.init()
    _setEntity(category, for: \.category)
    _setScalar(description, for: \.description)
    _setScalar(id, for: \.id)
    _setEntity(scope, for: \.scope)
  }
}
