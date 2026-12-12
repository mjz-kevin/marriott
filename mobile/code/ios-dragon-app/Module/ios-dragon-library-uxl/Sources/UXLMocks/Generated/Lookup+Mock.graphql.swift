// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class Lookup: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.Lookup
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<Lookup>>

  public struct MockFields: Sendable {
    @Field<String>("code") public var code
    @Field<String>("description") public var description
    @Field<String>("enumCode") public var enumCode
    @Field<String>("label") public var label
  }
}

public extension Mock where O == Lookup {
  convenience init(
    code: String = "",
    description: String? = nil,
    enumCode: String? = nil,
    label: String? = nil
  ) {
    self.init()
    _setScalar(code, for: \.code)
    _setScalar(description, for: \.description)
    _setScalar(enumCode, for: \.enumCode)
    _setScalar(label, for: \.label)
  }
}
