// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaSwimmingInformationFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaSwimmingInformationFragment on Property { __typename swimming { __typename edges { __typename node { __typename id name onProperty operationHours featured description details category { __typename code description } contactInformation { __typename address { __typename city country { __typename code description } line1 postalCode stateProvince } emails phones } distanceDetails { __typename description direction unit { __typename code description } value } } } total } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("swimming", Swimming?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaSwimmingInformationFragment.self
    ] }

    /// Details about any swimming opportunities available on/around the property
    public var swimming: Swimming? { __data["swimming"] }

    /// Swimming
    ///
    /// Parent Type: `PropertySwimmingConnection`
    public struct Swimming: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertySwimmingConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("edges", [Edge?].self),
        .field("total", Int?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSwimmingInformationFragment.Swimming.self
      ] }

      public var edges: [Edge?] { __data["edges"] }
      /// Total count of property swimming connection
      public var total: Int? { __data["total"] }

      /// Swimming.Edge
      ///
      /// Parent Type: `PropertySwimmingEdge`
      public struct Edge: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertySwimmingEdge }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("node", Node?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaSwimmingInformationFragment.Swimming.Edge.self
        ] }

        public var node: Node? { __data["node"] }

        /// Swimming.Edge.Node
        ///
        /// Parent Type: `PropertySwimming`
        public struct Node: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertySwimming }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("id", UXLCommonGraph.ID?.self),
            .field("name", String?.self),
            .field("onProperty", Bool?.self),
            .field("operationHours", String?.self),
            .field("featured", Bool?.self),
            .field("description", String?.self),
            .field("details", [String?]?.self),
            .field("category", Category?.self),
            .field("contactInformation", ContactInformation?.self),
            .field("distanceDetails", DistanceDetails?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaSwimmingInformationFragment.Swimming.Edge.Node.self
          ] }

          /// Swimming option identifier
          public var id: UXLCommonGraph.ID? { __data["id"] }
          /// Name of the swimming option
          public var name: String? { __data["name"] }
          /// Is this swimming option on the property?
          public var onProperty: Bool? { __data["onProperty"] }
          /// Hours of operation
          public var operationHours: String? { __data["operationHours"] }
          /// Is this a featured swimming option?
          public var featured: Bool? { __data["featured"] }
          /// Description of the swimming option
          public var description: String? { __data["description"] }
          /// Swimming details
          public var details: [String?]? { __data["details"] }
          /// Activity category
          public var category: Category? { __data["category"] }
          /// Swimming contact information
          public var contactInformation: ContactInformation? { __data["contactInformation"] }
          /// If not on property, how far away is it?
          public var distanceDetails: DistanceDetails? { __data["distanceDetails"] }

          /// Swimming.Edge.Node.Category
          ///
          /// Parent Type: `Lookup`
          public struct Category: UXLCommonGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("code", String.self),
              .field("description", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaSwimmingInformationFragment.Swimming.Edge.Node.Category.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language description
            public var description: String? { __data["description"] }
          }

          /// Swimming.Edge.Node.ContactInformation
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
              IOSChinaSwimmingInformationFragment.Swimming.Edge.Node.ContactInformation.self
            ] }

            /// Physical address of the property
            public var address: Address? { __data["address"] }
            /// Email addresses for the property
            public var emails: [String?]? { __data["emails"] }
            /// Phone numbers to contact the property
            public var phones: [String?]? { __data["phones"] }

            /// Swimming.Edge.Node.ContactInformation.Address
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
                IOSChinaSwimmingInformationFragment.Swimming.Edge.Node.ContactInformation.Address.self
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

              /// Swimming.Edge.Node.ContactInformation.Address.Country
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
                  IOSChinaSwimmingInformationFragment.Swimming.Edge.Node.ContactInformation.Address.Country.self
                ] }

                /// Unique language-independent identifier
                public var code: String { __data["code"] }
                /// In-language description
                public var description: String? { __data["description"] }
              }
            }
          }

          /// Swimming.Edge.Node.DistanceDetails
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
              IOSChinaSwimmingInformationFragment.Swimming.Edge.Node.DistanceDetails.self
            ] }

            /// Property distance description
            public var description: String? { __data["description"] }
            /// Property distance direction
            public var direction: String? { __data["direction"] }
            /// Property distance unit
            public var unit: Unit? { __data["unit"] }
            /// Property distance value
            public var value: Double? { __data["value"] }

            /// Swimming.Edge.Node.DistanceDetails.Unit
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
                IOSChinaSwimmingInformationFragment.Swimming.Edge.Node.DistanceDetails.Unit.self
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