// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaUserContactInformationFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaUserContactInformationFragment on CustomerContactInformation { __typename phones { __typename country { __typename ...iOSChinaCodeLookupFragment } type { __typename ...iOSChinaCodeLookupFragment } number } emails { __typename address primary suspendEmailCommunications } addresses { __typename type primary isMailable address { __typename line1 line2 city stateProvince country { __typename ...iOSChinaCodeLookupFragment } postalCode } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerContactInformation }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("phones", [Phone?]?.self),
      .field("emails", [Email?]?.self),
      .field("addresses", [Address?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaUserContactInformationFragment.self
    ] }

    /// Phone numbers
    public var phones: [Phone?]? { __data["phones"] }
    /// Email addresses
    public var emails: [Email?]? { __data["emails"] }
    /// Physical addresses
    public var addresses: [Address?]? { __data["addresses"] }

    /// Phone
    ///
    /// Parent Type: `CustomerPhone`
    public struct Phone: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPhone }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("country", Country?.self),
        .field("type", Type_SelectionSet?.self),
        .field("number", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaUserContactInformationFragment.Phone.self
      ] }

      /// list of countries, to choose the code (prefix) number - ex: India - +91, Canada - +1
      public var country: Country? { __data["country"] }
      /// Type of the phone number
      public var type: Type_SelectionSet? { __data["type"] }
      /// Phone number
      public var number: String? { __data["number"] }

      /// Phone.Country
      ///
      /// Parent Type: `Lookup`
      public struct Country: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaCodeLookupFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaUserContactInformationFragment.Phone.Country.self,
          IOSChinaCodeLookupFragment.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
        /// In-language description
        public var description: String? { __data["description"] }
        /// The enumeration code for this lookup value
        public var enumCode: String? { __data["enumCode"] }
        /// In-language  label
        public var label: String? { __data["label"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaCodeLookupFragment: IOSChinaCodeLookupFragment { _toFragment() }
        }
      }

      /// Phone.Type_SelectionSet
      ///
      /// Parent Type: `Lookup`
      public struct Type_SelectionSet: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaCodeLookupFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaUserContactInformationFragment.Phone.Type_SelectionSet.self,
          IOSChinaCodeLookupFragment.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
        /// In-language description
        public var description: String? { __data["description"] }
        /// The enumeration code for this lookup value
        public var enumCode: String? { __data["enumCode"] }
        /// In-language  label
        public var label: String? { __data["label"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaCodeLookupFragment: IOSChinaCodeLookupFragment { _toFragment() }
        }
      }
    }

    /// Email
    ///
    /// Parent Type: `CustomerEmailAddress`
    public struct Email: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerEmailAddress }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("address", String.self),
        .field("primary", Bool?.self),
        .field("suspendEmailCommunications", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaUserContactInformationFragment.Email.self
      ] }

      /// Email address
      public var address: String { __data["address"] }
      /// Is this primary email address
      public var primary: Bool? { __data["primary"] }
      /// suspend email communication status
      public var suspendEmailCommunications: Bool? { __data["suspendEmailCommunications"] }
    }

    /// Address
    ///
    /// Parent Type: `CustomerAddress`
    public struct Address: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerAddress }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("type", GraphQLEnum<LoyaltyUXLGraph.AddressType>?.self),
        .field("primary", Bool?.self),
        .field("isMailable", Bool?.self),
        .field("address", Address?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaUserContactInformationFragment.Address.self
      ] }

      /// Address type - Home or Business - enum AddressType
      public var type: GraphQLEnum<LoyaltyUXLGraph.AddressType>? { __data["type"] }
      /// Is this the primary address
      public var primary: Bool? { __data["primary"] }
      /// Is this a mailable address
      public var isMailable: Bool? { __data["isMailable"] }
      /// Address details
      public var address: Address? { __data["address"] }

      /// Address.Address
      ///
      /// Parent Type: `CustomerAddressDetails`
      public struct Address: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerAddressDetails }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("line1", String?.self),
          .field("line2", String?.self),
          .field("city", String?.self),
          .field("stateProvince", String?.self),
          .field("country", Country?.self),
          .field("postalCode", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaUserContactInformationFragment.Address.Address.self
        ] }

        /// First part of the address, for example, '10400 Fernwood Road'
        public var line1: String? { __data["line1"] }
        /// Second line for additional address information
        public var line2: String? { __data["line2"] }
        /// City
        public var city: String? { __data["city"] }
        /// State or province
        public var stateProvince: String? { __data["stateProvince"] }
        /// Country
        public var country: Country? { __data["country"] }
        /// Postal (Zip) code of customer
        public var postalCode: String? { __data["postalCode"] }

        /// Address.Address.Country
        ///
        /// Parent Type: `Lookup`
        public struct Country: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaCodeLookupFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaUserContactInformationFragment.Address.Address.Country.self,
            IOSChinaCodeLookupFragment.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
          /// In-language description
          public var description: String? { __data["description"] }
          /// The enumeration code for this lookup value
          public var enumCode: String? { __data["enumCode"] }
          /// In-language  label
          public var label: String? { __data["label"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaCodeLookupFragment: IOSChinaCodeLookupFragment { _toFragment() }
          }
        }
      }
    }
  }

}