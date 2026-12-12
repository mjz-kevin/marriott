// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaSpaInformationFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaSpaInformationFragment on Property { __typename spa { __typename edges { __typename node { __typename id appointmentRequired bookNowURL contactInformation { __typename address { __typename city country { __typename code description } line1 postalCode stateProvince } emails phones } description distanceDetails { __typename description direction unit { __typename code description } value } featured name onProperty operationHours spaServices url } } total } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("spa", Spa?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaSpaInformationFragment.self
    ] }

    /// Details about any spas available on/around the property
    public var spa: Spa? { __data["spa"] }

    /// Spa
    ///
    /// Parent Type: `PropertySpaConnection`
    public struct Spa: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertySpaConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("edges", [Edge?].self),
        .field("total", Int?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSpaInformationFragment.Spa.self
      ] }

      public var edges: [Edge?] { __data["edges"] }
      /// Total count of property spa connection
      public var total: Int? { __data["total"] }

      /// Spa.Edge
      ///
      /// Parent Type: `PropertySpaEdge`
      public struct Edge: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertySpaEdge }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("node", Node?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaSpaInformationFragment.Spa.Edge.self
        ] }

        public var node: Node? { __data["node"] }

        /// Spa.Edge.Node
        ///
        /// Parent Type: `PropertySpa`
        public struct Node: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertySpa }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("id", UXLCommonGraph.ID?.self),
            .field("appointmentRequired", Bool?.self),
            .field("bookNowURL", String?.self),
            .field("contactInformation", ContactInformation?.self),
            .field("description", String?.self),
            .field("distanceDetails", DistanceDetails?.self),
            .field("featured", Bool?.self),
            .field("name", String?.self),
            .field("onProperty", Bool?.self),
            .field("operationHours", String?.self),
            .field("spaServices", [String?]?.self),
            .field("url", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaSpaInformationFragment.Spa.Edge.Node.self
          ] }

          /// Spa identifier
          public var id: UXLCommonGraph.ID? { __data["id"] }
          /// Is an appointment required?
          public var appointmentRequired: Bool? { __data["appointmentRequired"] }
          /// Web location where you can book this spa
          public var bookNowURL: String? { __data["bookNowURL"] }
          /// Spa contact information
          public var contactInformation: ContactInformation? { __data["contactInformation"] }
          /// Description for this spa
          public var description: String? { __data["description"] }
          /// If not on property, how far away is it?
          public var distanceDetails: DistanceDetails? { __data["distanceDetails"] }
          /// Is this a featured spa?
          public var featured: Bool? { __data["featured"] }
          /// Name of the spa
          public var name: String? { __data["name"] }
          /// Is this spa on the property?
          public var onProperty: Bool? { __data["onProperty"] }
          /// Hours of operation
          public var operationHours: String? { __data["operationHours"] }
          /// Services available
          public var spaServices: [String?]? { __data["spaServices"] }
          /// Web location for more spa information
          public var url: String? { __data["url"] }

          /// Spa.Edge.Node.ContactInformation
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
              IOSChinaSpaInformationFragment.Spa.Edge.Node.ContactInformation.self
            ] }

            /// Physical address of the property
            public var address: Address? { __data["address"] }
            /// Email addresses for the property
            public var emails: [String?]? { __data["emails"] }
            /// Phone numbers to contact the property
            public var phones: [String?]? { __data["phones"] }

            /// Spa.Edge.Node.ContactInformation.Address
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
                IOSChinaSpaInformationFragment.Spa.Edge.Node.ContactInformation.Address.self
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

              /// Spa.Edge.Node.ContactInformation.Address.Country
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
                  IOSChinaSpaInformationFragment.Spa.Edge.Node.ContactInformation.Address.Country.self
                ] }

                /// Unique language-independent identifier
                public var code: String { __data["code"] }
                /// In-language description
                public var description: String? { __data["description"] }
              }
            }
          }

          /// Spa.Edge.Node.DistanceDetails
          ///
          /// Parent Type: `PropertyDistanceDetails`
          public struct DistanceDetails: UXLCommonGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyDistanceDetails }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("description", String?.self),
              .field("direction", String?.self),
              .field("unit", Unit?.self),
              .field("value", Double?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaSpaInformationFragment.Spa.Edge.Node.DistanceDetails.self
            ] }

            /// Property distance description
            public var description: String? { __data["description"] }
            /// Property distance direction
            public var direction: String? { __data["direction"] }
            /// Property distance unit
            public var unit: Unit? { __data["unit"] }
            /// Property distance value
            public var value: Double? { __data["value"] }

            /// Spa.Edge.Node.DistanceDetails.Unit
            ///
            /// Parent Type: `Lookup`
            public struct Unit: UXLCommonGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String.self),
                .field("description", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaSpaInformationFragment.Spa.Edge.Node.DistanceDetails.Unit.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }
            }
          }
        }
      }
    }
  }

}