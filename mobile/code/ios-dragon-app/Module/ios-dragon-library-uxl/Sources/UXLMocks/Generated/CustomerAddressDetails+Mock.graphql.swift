// @generated
// This file was automatically generated and should not be edited.

import ApolloTestSupport
@testable import UXL

nonisolated public final class CustomerAddressDetails: MockObject {
  public static let objectType: ApolloAPI.Object = UXLGraph.Objects.CustomerAddressDetails
  public static let _mockFields = MockFields()
  public typealias MockValueCollectionType = Array<Mock<CustomerAddressDetails>>

  public struct MockFields: Sendable {
    @Field<String>("city") public var city
    @Field<Lookup>("country") public var country
    @Field<String>("line1") public var line1
    @Field<String>("line2") public var line2
    @Field<String>("line3") public var line3
    @Field<String>("postalCode") public var postalCode
    @Field<String>("stateProvince") public var stateProvince
  }
}

public extension Mock where O == CustomerAddressDetails {
  convenience init(
    city: String? = nil,
    country: Mock<Lookup>? = nil,
    line1: String? = nil,
    line2: String? = nil,
    line3: String? = nil,
    postalCode: String? = nil,
    stateProvince: String? = nil
  ) {
    self.init()
    _setScalar(city, for: \.city)
    _setEntity(country, for: \.country)
    _setScalar(line1, for: \.line1)
    _setScalar(line2, for: \.line2)
    _setScalar(line3, for: \.line3)
    _setScalar(postalCode, for: \.postalCode)
    _setScalar(stateProvince, for: \.stateProvince)
  }
}
