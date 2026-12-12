// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaFitnessInformationFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaFitnessInformationFragment on Property { __typename fitness { __typename edges { __typename node { __typename id name onProperty url category { __typename code description } description featured contactInformation { __typename address { __typename city country { __typename code description } line1 postalCode stateProvince } emails phones } distanceDetails { __typename description direction unit { __typename code description } value } operationHours fitnessDetails { __typename cardioEquip classes equipment freeWeights guestPriv services } } } total } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("fitness", Fitness?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaFitnessInformationFragment.self
    ] }

    /// Details about any fitness centers available on/around the property
    public var fitness: Fitness? { __data["fitness"] }

    /// Fitness
    ///
    /// Parent Type: `PropertyFitnessConnection`
    public struct Fitness: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyFitnessConnection }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("edges", [Edge?].self),
        .field("total", Int?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaFitnessInformationFragment.Fitness.self
      ] }

      public var edges: [Edge?] { __data["edges"] }
      /// Total count of property fitness connection
      public var total: Int? { __data["total"] }

      /// Fitness.Edge
      ///
      /// Parent Type: `PropertyFitnessEdge`
      public struct Edge: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyFitnessEdge }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("node", Node?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaFitnessInformationFragment.Fitness.Edge.self
        ] }

        public var node: Node? { __data["node"] }

        /// Fitness.Edge.Node
        ///
        /// Parent Type: `PropertyFitness`
        public struct Node: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyFitness }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("id", String?.self),
            .field("name", String?.self),
            .field("onProperty", Bool?.self),
            .field("url", String?.self),
            .field("category", Category?.self),
            .field("description", String?.self),
            .field("featured", Bool?.self),
            .field("contactInformation", ContactInformation?.self),
            .field("distanceDetails", DistanceDetails?.self),
            .field("operationHours", String?.self),
            .field("fitnessDetails", [FitnessDetail?]?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaFitnessInformationFragment.Fitness.Edge.Node.self
          ] }

          /// Fitness location identifier
          public var id: String? { __data["id"] }
          /// Fitness location name
          public var name: String? { __data["name"] }
          /// Is this fitness location on the property
          public var onProperty: Bool? { __data["onProperty"] }
          /// Web location for more fitness location details
          public var url: String? { __data["url"] }
          /// Activitie category
          public var category: Category? { __data["category"] }
          /// Description of the fitness location
          public var description: String? { __data["description"] }
          /// Is this a featured location?
          public var featured: Bool? { __data["featured"] }
          /// Contact information
          public var contactInformation: ContactInformation? { __data["contactInformation"] }
          /// If not on property, how far away is it?
          public var distanceDetails: DistanceDetails? { __data["distanceDetails"] }
          /// Hours of operation
          public var operationHours: String? { __data["operationHours"] }
          /// Details of the fitness location
          public var fitnessDetails: [FitnessDetail?]? { __data["fitnessDetails"] }

          /// Fitness.Edge.Node.Category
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
              IOSChinaFitnessInformationFragment.Fitness.Edge.Node.Category.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language description
            public var description: String? { __data["description"] }
          }

          /// Fitness.Edge.Node.ContactInformation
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
              IOSChinaFitnessInformationFragment.Fitness.Edge.Node.ContactInformation.self
            ] }

            /// Physical address of the property
            public var address: Address? { __data["address"] }
            /// Email addresses for the property
            public var emails: [String?]? { __data["emails"] }
            /// Phone numbers to contact the property
            public var phones: [String?]? { __data["phones"] }

            /// Fitness.Edge.Node.ContactInformation.Address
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
                IOSChinaFitnessInformationFragment.Fitness.Edge.Node.ContactInformation.Address.self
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

              /// Fitness.Edge.Node.ContactInformation.Address.Country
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
                  IOSChinaFitnessInformationFragment.Fitness.Edge.Node.ContactInformation.Address.Country.self
                ] }

                /// Unique language-independent identifier
                public var code: String { __data["code"] }
                /// In-language description
                public var description: String? { __data["description"] }
              }
            }
          }

          /// Fitness.Edge.Node.DistanceDetails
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
              IOSChinaFitnessInformationFragment.Fitness.Edge.Node.DistanceDetails.self
            ] }

            /// Property distance description
            public var description: String? { __data["description"] }
            /// Property distance direction
            public var direction: String? { __data["direction"] }
            /// Property distance unit
            public var unit: Unit? { __data["unit"] }
            /// Property distance value
            public var value: Double? { __data["value"] }

            /// Fitness.Edge.Node.DistanceDetails.Unit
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
                IOSChinaFitnessInformationFragment.Fitness.Edge.Node.DistanceDetails.Unit.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }
            }
          }

          /// Fitness.Edge.Node.FitnessDetail
          ///
          /// Parent Type: `PropertyFitnessDetail`
          public struct FitnessDetail: UXLCommonGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyFitnessDetail }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("cardioEquip", String?.self),
              .field("classes", String?.self),
              .field("equipment", String?.self),
              .field("freeWeights", String?.self),
              .field("guestPriv", String?.self),
              .field("services", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaFitnessInformationFragment.Fitness.Edge.Node.FitnessDetail.self
            ] }

            /// Cardio equipment details
            public var cardioEquip: String? { __data["cardioEquip"] }
            /// What classes are available?
            public var classes: String? { __data["classes"] }
            /// Equipment available
            public var equipment: String? { __data["equipment"] }
            /// Free weight details
            public var freeWeights: String? { __data["freeWeights"] }
            /// What guest privileges are there at this location?
            public var guestPriv: String? { __data["guestPriv"] }
            /// What other services are available?
            public var services: String? { __data["services"] }
          }
        }
      }
    }
  }

}