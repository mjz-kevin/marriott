// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaTransportationInformationFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTransportationInformationFragment on Property { __typename transportation { __typename id attribute contactInformation { __typename address { __typename city country { __typename code description } line1 postalCode stateProvince } emails phones } description distance fees { __typename fee type { __typename code description } } name primaryAirport type { __typename code description } url vacationsByMarriottAirport } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("transportation", [Transportation?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTransportationInformationFragment.self
    ] }

    /// Details about any transportation available on/around the property
    public var transportation: [Transportation?]? { __data["transportation"] }

    /// Transportation
    ///
    /// Parent Type: `PropertyTransportation`
    public struct Transportation: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyTransportation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", UXLCommonGraph.ID?.self),
        .field("attribute", String?.self),
        .field("contactInformation", ContactInformation?.self),
        .field("description", String?.self),
        .field("distance", String?.self),
        .field("fees", [Fee?]?.self),
        .field("name", String?.self),
        .field("primaryAirport", Bool?.self),
        .field("type", Type_SelectionSet?.self),
        .field("url", String?.self),
        .field("vacationsByMarriottAirport", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTransportationInformationFragment.Transportation.self
      ] }

      /// Transportion identifier
      public var id: UXLCommonGraph.ID? { __data["id"] }
      /// Attribute describing the transportation
      public var attribute: String? { __data["attribute"] }
      /// Transportation contact information
      public var contactInformation: ContactInformation? { __data["contactInformation"] }
      /// Description of this transportation
      public var description: String? { __data["description"] }
      /// Distance from this transportation
      public var distance: String? { __data["distance"] }
      /// Fees associated with this type of transportation
      public var fees: [Fee?]? { __data["fees"] }
      /// Name of the transportation
      public var name: String? { __data["name"] }
      /// Is this the primary airport for this location?
      public var primaryAirport: Bool? { __data["primaryAirport"] }
      /// Transportation type
      public var type: Type_SelectionSet? { __data["type"] }
      /// Web location for more details
      public var url: String? { __data["url"] }
      public var vacationsByMarriottAirport: Bool? { __data["vacationsByMarriottAirport"] }

      /// Transportation.ContactInformation
      ///
      /// Parent Type: `SimpleContactInformation`
      public struct ContactInformation: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SimpleContactInformation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("address", Address?.self),
          .field("emails", [String?]?.self),
          .field("phones", [String?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTransportationInformationFragment.Transportation.ContactInformation.self
        ] }

        /// Physical address of the property
        public var address: Address? { __data["address"] }
        /// Email addresses for the property
        public var emails: [String?]? { __data["emails"] }
        /// Phone numbers to contact the property
        public var phones: [String?]? { __data["phones"] }

        /// Transportation.ContactInformation.Address
        ///
        /// Parent Type: `Address`
        public struct Address: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Address }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("city", String?.self),
            .field("country", Country?.self),
            .field("line1", String?.self),
            .field("postalCode", String?.self),
            .field("stateProvince", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTransportationInformationFragment.Transportation.ContactInformation.Address.self
          ] }

          /// City name
          public var city: String? { __data["city"] }
          /// Lookup country
          public var country: Country? { __data["country"] }
          /// First part of the address, for example, '10400 Fernwood Road'
          public var line1: String? { __data["line1"] }
          /// Postal (Zip) Code of property
          public var postalCode: String? { __data["postalCode"] }
          /// State or province abbreviation
          public var stateProvince: String? { __data["stateProvince"] }

          /// Transportation.ContactInformation.Address.Country
          ///
          /// Parent Type: `Lookup`
          public struct Country: UXLCommonGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("code", String.self),
              .field("description", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTransportationInformationFragment.Transportation.ContactInformation.Address.Country.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language description
            public var description: String? { __data["description"] }
          }
        }
      }

      /// Transportation.Fee
      ///
      /// Parent Type: `PropertyTransportationFee`
      public struct Fee: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyTransportationFee }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("fee", Double?.self),
          .field("type", Type_SelectionSet?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTransportationInformationFragment.Transportation.Fee.self
        ] }

        /// Transportation fee details
        public var fee: Double? { __data["fee"] }
        /// Transportation fee types
        public var type: Type_SelectionSet? { __data["type"] }

        /// Transportation.Fee.Type_SelectionSet
        ///
        /// Parent Type: `Lookup`
        public struct Type_SelectionSet: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("description", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTransportationInformationFragment.Transportation.Fee.Type_SelectionSet.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
          /// In-language description
          public var description: String? { __data["description"] }
        }
      }

      /// Transportation.Type_SelectionSet
      ///
      /// Parent Type: `Lookup`
      public struct Type_SelectionSet: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("code", String.self),
          .field("description", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTransportationInformationFragment.Transportation.Type_SelectionSet.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
        /// In-language description
        public var description: String? { __data["description"] }
      }
    }
  }

}