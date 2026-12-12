// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceGuestAddressFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceGuestAddressFragment on CommerceGuestAddress { __typename typeCode typeEnum isPrimary line1 line2 city stateProvinceCode postalCode countryCode local { __typename ...iOSChinaTripsCommerceGuestAddressLocalFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceGuestAddress }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("typeCode", String?.self),
      .field("typeEnum", GraphQLEnum<TripsUXLGraph.CommerceGuestAddressType>?.self),
      .field("isPrimary", Bool?.self),
      .field("line1", String?.self),
      .field("line2", String?.self),
      .field("city", String?.self),
      .field("stateProvinceCode", String?.self),
      .field("postalCode", String?.self),
      .field("countryCode", String?.self),
      .field("local", Local?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceGuestAddressFragment.self
    ] }

    /// Address type - Home, business, etc.
    public var typeCode: String? { __data["typeCode"] }
    /// Address type - HOME, BUSINESS, etc.
    public var typeEnum: GraphQLEnum<TripsUXLGraph.CommerceGuestAddressType>? { __data["typeEnum"] }
    /// Whether the address is guest's primary
    public var isPrimary: Bool? { __data["isPrimary"] }
    /// Street address line (example: 123 Main St)
    public var line1: String? { __data["line1"] }
    /// Apartment number/ PO box line (example: Suite 200)
    public var line2: String? { __data["line2"] }
    /// City (example: Bethesda)
    public var city: String? { __data["city"] }
    /// State/province (example: MD)
    public var stateProvinceCode: String? { __data["stateProvinceCode"] }
    /// Postal code (example: 20814)
    public var postalCode: String? { __data["postalCode"] }
    /// Country code (example: US)
    public var countryCode: String? { __data["countryCode"] }
    /// Guest address in local language
    public var local: Local? { __data["local"] }

    /// Local
    ///
    /// Parent Type: `CommerceGuestAddressLocal`
    public struct Local: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceGuestAddressLocal }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommerceGuestAddressLocalFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceGuestAddressFragment.Local.self,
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

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommerceGuestAddressLocalFragment: IOSChinaTripsCommerceGuestAddressLocalFragment { _toFragment() }
      }
    }
  }

}