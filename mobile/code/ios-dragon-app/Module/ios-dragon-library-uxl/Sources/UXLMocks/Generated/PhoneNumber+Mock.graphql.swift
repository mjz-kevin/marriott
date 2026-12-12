// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class PhoneNumber: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.PhoneNumber
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<PhoneNumber>>

  public struct MockFields: Sendable {
    @Field<String>("areaCityCode") public var areaCityCode
    @Field<String>("countryCode") public var countryCode
    @Field<String>("display") public var display
    @Field<String>("extension") public var `extension`
    @Field<String>("international") public var international
    @Field<String>("national") public var national
    @Field<String>("number") public var number
    @Field<String>("original") public var original
  }
}

public extension Mock where O == PhoneNumber {
  convenience init(
    areaCityCode: String? = nil,
    countryCode: String? = nil,
    display: String? = nil,
    `extension`: String? = nil,
    international: String? = nil,
    national: String? = nil,
    number: String? = nil,
    original: String? = nil
  ) {
    self.init()
    _setScalar(areaCityCode, for: \.areaCityCode)
    _setScalar(countryCode, for: \.countryCode)
    _setScalar(display, for: \.display)
    _setScalar(`extension`, for: \.`extension`)
    _setScalar(international, for: \.international)
    _setScalar(national, for: \.national)
    _setScalar(number, for: \.number)
    _setScalar(original, for: \.original)
  }
}
