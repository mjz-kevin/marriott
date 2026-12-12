// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class ContentQuery: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.ContentQuery
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<ContentQuery>>

  public struct MockFields: Sendable {
    @Field<AemContentByQueryNameResponse>("aemContentByQueryName") public var aemContentByQueryName
  }
}

public extension Mock where O == ContentQuery {
  convenience init(
    aemContentByQueryName: (any AnyMock) = Mock<AemContentByQueryNameResponseSuccess>()
  ) {
    self.init()
    _setEntity(aemContentByQueryName, for: \.aemContentByQueryName)
  }
}
