// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class AccountQrCode: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.AccountQrCode
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<AccountQrCode>>

  public struct MockFields: Sendable {
    @Field<String>("encryptedPayLoad") public var encryptedPayLoad
  }
}

public extension Mock where O == AccountQrCode {
  convenience init(
    encryptedPayLoad: String? = nil
  ) {
    self.init()
    _setScalar(encryptedPayLoad, for: \.encryptedPayLoad)
  }
}
