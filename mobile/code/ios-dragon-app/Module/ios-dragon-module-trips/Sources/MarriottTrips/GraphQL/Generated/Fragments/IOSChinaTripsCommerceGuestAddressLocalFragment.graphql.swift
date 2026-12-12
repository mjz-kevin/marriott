// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceGuestAddressLocalFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceGuestAddressLocalFragment on CommerceGuestAddressLocal { __typename line1 line2 line3 city stateProvinceCode postalCode countryCode localeCode }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceGuestAddressLocal }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("line1", String?.self),
      .field("line2", String?.self),
      .field("line3", String?.self),
      .field("city", String?.self),
      .field("stateProvinceCode", String?.self),
      .field("postalCode", String?.self),
      .field("countryCode", String?.self),
      .field("localeCode", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceGuestAddressLocalFragment.self
    ] }

    /// Street address line (example: 123 Main St)
    public var line1: String? { __data["line1"] }
    /// Apartment number/ PO box line (example: Suite 200)
    public var line2: String? { __data["line2"] }
    /// Additional info for address
    public var line3: String? { __data["line3"] }
    /// City (example: Bethesda)
    public var city: String? { __data["city"] }
    /// State/province (example: MD)
    public var stateProvinceCode: String? { __data["stateProvinceCode"] }
    /// Postal code (example: 20814)
    public var postalCode: String? { __data["postalCode"] }
    /// Country code (example: US)
    public var countryCode: String? { __data["countryCode"] }
    /// Locale code to identify local language (example: zh)
    public var localeCode: String? { __data["localeCode"] }
  }

}