// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceGuestInfoFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceGuestInfoFragment on CommerceGuestInfo { __typename id isPrimary rewardsNumber addresses { __typename ...iOSChinaTripsCommerceGuestAddressFragment } name { __typename givenName surname title local { __typename givenName surname localeCode } } emails { __typename address isPrimary } phones { __typename number { __typename countryCode original international national display areaCityCode extension number } typeCode typeEnum } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceGuestInfo }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID.self),
      .field("isPrimary", Bool?.self),
      .field("rewardsNumber", String?.self),
      .field("addresses", [Address]?.self),
      .field("name", Name?.self),
      .field("emails", [Email]?.self),
      .field("phones", [Phone]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceGuestInfoFragment.self
    ] }

    /// Identifier for this guest object
    public var id: TripsUXLGraph.ID { __data["id"] }
    /// Whether guest is the reservation owner
    public var isPrimary: Bool? { __data["isPrimary"] }
    /// Rewards number
    public var rewardsNumber: String? { __data["rewardsNumber"] }
    /// Guest's physical addresses
    public var addresses: [Address]? { __data["addresses"] }
    /// Guest's first & last name
    public var name: Name? { __data["name"] }
    /// Guest's email addresses
    public var emails: [Email]? { __data["emails"] }
    /// Guest's phone numbers
    public var phones: [Phone]? { __data["phones"] }

    /// Address
    ///
    /// Parent Type: `CommerceGuestAddress`
    public struct Address: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceGuestAddress }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommerceGuestAddressFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceGuestInfoFragment.Address.self,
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

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommerceGuestAddressFragment: IOSChinaTripsCommerceGuestAddressFragment { _toFragment() }
      }

      public typealias Local = IOSChinaTripsCommerceGuestAddressFragment.Local
    }

    /// Name
    ///
    /// Parent Type: `CommerceGuestName`
    public struct Name: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceGuestName }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("givenName", String?.self),
        .field("surname", String?.self),
        .field("title", String?.self),
        .field("local", Local?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceGuestInfoFragment.Name.self
      ] }

      /// Given (first) name (example: John)
      public var givenName: String? { __data["givenName"] }
      /// Surname (last name) (example: Smith)
      public var surname: String? { __data["surname"] }
      /// Title of the user (example: Mr., Mrs.)
      public var title: String? { __data["title"] }
      /// Guest name in local language
      public var local: Local? { __data["local"] }

      /// Name.Local
      ///
      /// Parent Type: `CommerceGuestNameLocal`
      public struct Local: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceGuestNameLocal }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("givenName", String?.self),
          .field("surname", String?.self),
          .field("localeCode", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceGuestInfoFragment.Name.Local.self
        ] }

        /// Given (first) name
        public var givenName: String? { __data["givenName"] }
        /// Surname (last name)
        public var surname: String? { __data["surname"] }
        /// Locale code to identify local language (example: zh)
        public var localeCode: String? { __data["localeCode"] }
      }
    }

    /// Email
    ///
    /// Parent Type: `CommerceGuestEmail`
    public struct Email: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceGuestEmail }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("address", String?.self),
        .field("isPrimary", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceGuestInfoFragment.Email.self
      ] }

      /// Email address (example: john.doe@marriott.com)
      public var address: String? { __data["address"] }
      /// Whether the email is guest's primary
      public var isPrimary: Bool? { __data["isPrimary"] }
    }

    /// Phone
    ///
    /// Parent Type: `CommerceGuestPhone`
    public struct Phone: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceGuestPhone }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("number", Number?.self),
        .field("typeCode", String?.self),
        .field("typeEnum", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceGuestInfoFragment.Phone.self
      ] }

      /// Phone number
      public var number: Number? { __data["number"] }
      /// phone type code (which is directly return from EAPI or Domain API)
      public var typeCode: String? { __data["typeCode"] }
      /// phone type Enum (Enum values for consistency across EAPI & Domain Api)
      public var typeEnum: String? { __data["typeEnum"] }

      /// Phone.Number
      ///
      /// Parent Type: `PhoneNumber`
      public struct Number: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PhoneNumber }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("countryCode", String?.self),
          .field("original", String?.self),
          .field("international", String?.self),
          .field("national", String?.self),
          .field("display", String?.self),
          .field("areaCityCode", String?.self),
          .field("extension", String?.self),
          .field("number", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceGuestInfoFragment.Phone.Number.self
        ] }

        /// Country calling code, like +1 for US, +91 for IN
        public var countryCode: String? { __data["countryCode"] }
        /// Original Phone number
        public var original: String? { __data["original"] }
        /// Phone number in international format
        public var international: String? { __data["international"] }
        /// Phone number in national format
        public var national: String? { __data["national"] }
        /// Phone number in a format to be displayed on screen
        public var display: String? { __data["display"] }
        /// area city code for the number
        public var areaCityCode: String? { __data["areaCityCode"] }
        /// extension code for the number
        public var `extension`: String? { __data["extension"] }
        /// number without countrycode, area city code and extention
        public var number: String? { __data["number"] }
      }
    }
  }

}