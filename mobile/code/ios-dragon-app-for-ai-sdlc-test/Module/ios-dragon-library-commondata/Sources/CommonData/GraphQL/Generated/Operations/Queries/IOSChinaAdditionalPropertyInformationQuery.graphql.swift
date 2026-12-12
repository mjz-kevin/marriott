// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaAdditionalPropertyInformationQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaAdditionalPropertyInformationQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaAdditionalPropertyInformationQuery($propertyId: ID!, $includeFacilities: Boolean! = false, $includeFitness: Boolean! = false, $includePolicies: Boolean! = false, $includeMessages: Boolean! = false, $includeSpa: Boolean! = false, $includeSwimming: Boolean! = false, $includeTransportation: Boolean! = false, $includeAirport: Boolean! = false, $includeAttraction: Boolean! = false) { property(id: $propertyId) { __typename ...iOSChinaFacilitiesInformationFragment @include(if: $includeFacilities) ...iOSChinaFitnessInformationFragment @include(if: $includeFitness) ...iOSChinaPolicyInformationFragment @include(if: $includePolicies) ...iOSChinaSpaInformationFragment @include(if: $includeSpa) ...iOSChinaSwimmingInformationFragment @include(if: $includeSwimming) ...iOSChinaTransportationInformationFragment @include(if: $includeTransportation) ...iOSChinaAirportInformationFragment @include(if: $includeAirport) ...iOSChinaAttractionInformationFragment @include(if: $includeAttraction) messages { __typename ...iOSChinaMessagesInformationFragment @include(if: $includeMessages) } } }"#,
        fragments: [IOSChinaAirportInformationFragment.self, IOSChinaAttractionInformationFragment.self, IOSChinaFacilitiesInformationFragment.self, IOSChinaFitnessInformationFragment.self, IOSChinaMessagesInformationFragment.self, IOSChinaPolicyInformationFragment.self, IOSChinaSpaInformationFragment.self, IOSChinaSwimmingInformationFragment.self, IOSChinaTransportationInformationFragment.self]
      ))

    public var propertyId: ID
    public var includeFacilities: Bool
    public var includeFitness: Bool
    public var includePolicies: Bool
    public var includeMessages: Bool
    public var includeSpa: Bool
    public var includeSwimming: Bool
    public var includeTransportation: Bool
    public var includeAirport: Bool
    public var includeAttraction: Bool

    public init(
      propertyId: ID,
      includeFacilities: Bool = false,
      includeFitness: Bool = false,
      includePolicies: Bool = false,
      includeMessages: Bool = false,
      includeSpa: Bool = false,
      includeSwimming: Bool = false,
      includeTransportation: Bool = false,
      includeAirport: Bool = false,
      includeAttraction: Bool = false
    ) {
      self.propertyId = propertyId
      self.includeFacilities = includeFacilities
      self.includeFitness = includeFitness
      self.includePolicies = includePolicies
      self.includeMessages = includeMessages
      self.includeSpa = includeSpa
      self.includeSwimming = includeSwimming
      self.includeTransportation = includeTransportation
      self.includeAirport = includeAirport
      self.includeAttraction = includeAttraction
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "propertyId": propertyId,
      "includeFacilities": includeFacilities,
      "includeFitness": includeFitness,
      "includePolicies": includePolicies,
      "includeMessages": includeMessages,
      "includeSpa": includeSpa,
      "includeSwimming": includeSwimming,
      "includeTransportation": includeTransportation,
      "includeAirport": includeAirport,
      "includeAttraction": includeAttraction
    ] }

    public struct Data: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("property", Property?.self, arguments: ["id": .variable("propertyId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaAdditionalPropertyInformationQuery.Data.self
      ] }

      /// Retrieve data on a single property
      public var property: Property? { __data["property"] }

      /// Property
      ///
      /// Parent Type: `Property`
      public struct Property: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("messages", Messages?.self),
          .include(if: "includeFacilities", .inlineFragment(IfIncludeFacilities.self)),
          .include(if: "includeFitness", .inlineFragment(IfIncludeFitness.self)),
          .include(if: "includePolicies", .inlineFragment(IfIncludePolicies.self)),
          .include(if: "includeSpa", .inlineFragment(IfIncludeSpa.self)),
          .include(if: "includeSwimming", .inlineFragment(IfIncludeSwimming.self)),
          .include(if: "includeTransportation", .inlineFragment(IfIncludeTransportation.self)),
          .include(if: "includeAirport", .inlineFragment(IfIncludeAirport.self)),
          .include(if: "includeAttraction", .inlineFragment(IfIncludeAttraction.self)),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaAdditionalPropertyInformationQuery.Data.Property.self
        ] }

        /// Property level notices used to inform users about alerts, emergence alerts, promotions, special-events, etc.
        public var messages: Messages? { __data["messages"] }

        public var ifIncludeFacilities: IfIncludeFacilities? { _asInlineFragment() }
        public var ifIncludeFitness: IfIncludeFitness? { _asInlineFragment() }
        public var ifIncludePolicies: IfIncludePolicies? { _asInlineFragment() }
        public var ifIncludeSpa: IfIncludeSpa? { _asInlineFragment() }
        public var ifIncludeSwimming: IfIncludeSwimming? { _asInlineFragment() }
        public var ifIncludeTransportation: IfIncludeTransportation? { _asInlineFragment() }
        public var ifIncludeAirport: IfIncludeAirport? { _asInlineFragment() }
        public var ifIncludeAttraction: IfIncludeAttraction? { _asInlineFragment() }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaFacilitiesInformationFragment: IOSChinaFacilitiesInformationFragment? { _toFragment() }
          public var iOSChinaFitnessInformationFragment: IOSChinaFitnessInformationFragment? { _toFragment() }
          public var iOSChinaPolicyInformationFragment: IOSChinaPolicyInformationFragment? { _toFragment() }
          public var iOSChinaSpaInformationFragment: IOSChinaSpaInformationFragment? { _toFragment() }
          public var iOSChinaSwimmingInformationFragment: IOSChinaSwimmingInformationFragment? { _toFragment() }
          public var iOSChinaTransportationInformationFragment: IOSChinaTransportationInformationFragment? { _toFragment() }
          public var iOSChinaAirportInformationFragment: IOSChinaAirportInformationFragment? { _toFragment() }
          public var iOSChinaAttractionInformationFragment: IOSChinaAttractionInformationFragment? { _toFragment() }
        }

        /// Property.Messages
        ///
        /// Parent Type: `PropertyMessageConnection`
        public struct Messages: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyMessageConnection }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .include(if: "includeMessages", .inlineFragment(IfIncludeMessages.self)),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.Messages.self
          ] }

          public var ifIncludeMessages: IfIncludeMessages? { _asInlineFragment() }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaMessagesInformationFragment: IOSChinaMessagesInformationFragment? { _toFragment() }
          }

          /// Property.Messages.IfIncludeMessages
          ///
          /// Parent Type: `PropertyMessageConnection`
          public struct IfIncludeMessages: UXLCommonGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaAdditionalPropertyInformationQuery.Data.Property.Messages
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyMessageConnection }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaMessagesInformationFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaAdditionalPropertyInformationQuery.Data.Property.Messages.self,
              IOSChinaAdditionalPropertyInformationQuery.Data.Property.Messages.IfIncludeMessages.self,
              IOSChinaMessagesInformationFragment.self
            ] }

            public var edges: [Edge?] { __data["edges"] }
            /// Total count of property message connection
            public var total: Int? { __data["total"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaMessagesInformationFragment: IOSChinaMessagesInformationFragment { _toFragment() }
            }

            public typealias Edge = IOSChinaMessagesInformationFragment.Edge
          }
        }

        /// Property.IfIncludeFacilities
        ///
        /// Parent Type: `Property`
        public struct IfIncludeFacilities: UXLCommonGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaAdditionalPropertyInformationQuery.Data.Property
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaFacilitiesInformationFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.self,
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.IfIncludeFacilities.self,
            IOSChinaFacilitiesInformationFragment.self
          ] }

          /// Property level notices used to inform users about alerts, emergence alerts, promotions, special-events, etc.
          public var messages: Messages? { __data["messages"] }
          /// FacilitiesAndServices of the property
          public var facilitiesAndServices: [FacilitiesAndService?]? { __data["facilitiesAndServices"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaFacilitiesInformationFragment: IOSChinaFacilitiesInformationFragment { _toFragment() }
            public var iOSChinaFitnessInformationFragment: IOSChinaFitnessInformationFragment? { _toFragment() }
            public var iOSChinaPolicyInformationFragment: IOSChinaPolicyInformationFragment? { _toFragment() }
            public var iOSChinaSpaInformationFragment: IOSChinaSpaInformationFragment? { _toFragment() }
            public var iOSChinaSwimmingInformationFragment: IOSChinaSwimmingInformationFragment? { _toFragment() }
            public var iOSChinaTransportationInformationFragment: IOSChinaTransportationInformationFragment? { _toFragment() }
            public var iOSChinaAirportInformationFragment: IOSChinaAirportInformationFragment? { _toFragment() }
            public var iOSChinaAttractionInformationFragment: IOSChinaAttractionInformationFragment? { _toFragment() }
          }

          public typealias FacilitiesAndService = IOSChinaFacilitiesInformationFragment.FacilitiesAndService
        }

        /// Property.IfIncludeFitness
        ///
        /// Parent Type: `Property`
        public struct IfIncludeFitness: UXLCommonGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaAdditionalPropertyInformationQuery.Data.Property
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaFitnessInformationFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.self,
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.IfIncludeFitness.self,
            IOSChinaFitnessInformationFragment.self
          ] }

          /// Property level notices used to inform users about alerts, emergence alerts, promotions, special-events, etc.
          public var messages: Messages? { __data["messages"] }
          /// Details about any fitness centers available on/around the property
          public var fitness: Fitness? { __data["fitness"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaFitnessInformationFragment: IOSChinaFitnessInformationFragment { _toFragment() }
            public var iOSChinaFacilitiesInformationFragment: IOSChinaFacilitiesInformationFragment? { _toFragment() }
            public var iOSChinaPolicyInformationFragment: IOSChinaPolicyInformationFragment? { _toFragment() }
            public var iOSChinaSpaInformationFragment: IOSChinaSpaInformationFragment? { _toFragment() }
            public var iOSChinaSwimmingInformationFragment: IOSChinaSwimmingInformationFragment? { _toFragment() }
            public var iOSChinaTransportationInformationFragment: IOSChinaTransportationInformationFragment? { _toFragment() }
            public var iOSChinaAirportInformationFragment: IOSChinaAirportInformationFragment? { _toFragment() }
            public var iOSChinaAttractionInformationFragment: IOSChinaAttractionInformationFragment? { _toFragment() }
          }

          public typealias Fitness = IOSChinaFitnessInformationFragment.Fitness
        }

        /// Property.IfIncludePolicies
        ///
        /// Parent Type: `Property`
        public struct IfIncludePolicies: UXLCommonGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaAdditionalPropertyInformationQuery.Data.Property
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaPolicyInformationFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.self,
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.IfIncludePolicies.self,
            IOSChinaPolicyInformationFragment.self
          ] }

          /// Property level notices used to inform users about alerts, emergence alerts, promotions, special-events, etc.
          public var messages: Messages? { __data["messages"] }
          /// Policies in place at the property
          public var policies: Policies? { __data["policies"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaPolicyInformationFragment: IOSChinaPolicyInformationFragment { _toFragment() }
            public var iOSChinaFacilitiesInformationFragment: IOSChinaFacilitiesInformationFragment? { _toFragment() }
            public var iOSChinaFitnessInformationFragment: IOSChinaFitnessInformationFragment? { _toFragment() }
            public var iOSChinaSpaInformationFragment: IOSChinaSpaInformationFragment? { _toFragment() }
            public var iOSChinaSwimmingInformationFragment: IOSChinaSwimmingInformationFragment? { _toFragment() }
            public var iOSChinaTransportationInformationFragment: IOSChinaTransportationInformationFragment? { _toFragment() }
            public var iOSChinaAirportInformationFragment: IOSChinaAirportInformationFragment? { _toFragment() }
            public var iOSChinaAttractionInformationFragment: IOSChinaAttractionInformationFragment? { _toFragment() }
          }

          public typealias Policies = IOSChinaPolicyInformationFragment.Policies
        }

        /// Property.IfIncludeSpa
        ///
        /// Parent Type: `Property`
        public struct IfIncludeSpa: UXLCommonGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaAdditionalPropertyInformationQuery.Data.Property
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaSpaInformationFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.self,
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.IfIncludeSpa.self,
            IOSChinaSpaInformationFragment.self
          ] }

          /// Property level notices used to inform users about alerts, emergence alerts, promotions, special-events, etc.
          public var messages: Messages? { __data["messages"] }
          /// Details about any spas available on/around the property
          public var spa: Spa? { __data["spa"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaSpaInformationFragment: IOSChinaSpaInformationFragment { _toFragment() }
            public var iOSChinaFacilitiesInformationFragment: IOSChinaFacilitiesInformationFragment? { _toFragment() }
            public var iOSChinaFitnessInformationFragment: IOSChinaFitnessInformationFragment? { _toFragment() }
            public var iOSChinaPolicyInformationFragment: IOSChinaPolicyInformationFragment? { _toFragment() }
            public var iOSChinaSwimmingInformationFragment: IOSChinaSwimmingInformationFragment? { _toFragment() }
            public var iOSChinaTransportationInformationFragment: IOSChinaTransportationInformationFragment? { _toFragment() }
            public var iOSChinaAirportInformationFragment: IOSChinaAirportInformationFragment? { _toFragment() }
            public var iOSChinaAttractionInformationFragment: IOSChinaAttractionInformationFragment? { _toFragment() }
          }

          public typealias Spa = IOSChinaSpaInformationFragment.Spa
        }

        /// Property.IfIncludeSwimming
        ///
        /// Parent Type: `Property`
        public struct IfIncludeSwimming: UXLCommonGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaAdditionalPropertyInformationQuery.Data.Property
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaSwimmingInformationFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.self,
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.IfIncludeSwimming.self,
            IOSChinaSwimmingInformationFragment.self
          ] }

          /// Property level notices used to inform users about alerts, emergence alerts, promotions, special-events, etc.
          public var messages: Messages? { __data["messages"] }
          /// Details about any swimming opportunities available on/around the property
          public var swimming: Swimming? { __data["swimming"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaSwimmingInformationFragment: IOSChinaSwimmingInformationFragment { _toFragment() }
            public var iOSChinaFacilitiesInformationFragment: IOSChinaFacilitiesInformationFragment? { _toFragment() }
            public var iOSChinaFitnessInformationFragment: IOSChinaFitnessInformationFragment? { _toFragment() }
            public var iOSChinaPolicyInformationFragment: IOSChinaPolicyInformationFragment? { _toFragment() }
            public var iOSChinaSpaInformationFragment: IOSChinaSpaInformationFragment? { _toFragment() }
            public var iOSChinaTransportationInformationFragment: IOSChinaTransportationInformationFragment? { _toFragment() }
            public var iOSChinaAirportInformationFragment: IOSChinaAirportInformationFragment? { _toFragment() }
            public var iOSChinaAttractionInformationFragment: IOSChinaAttractionInformationFragment? { _toFragment() }
          }

          public typealias Swimming = IOSChinaSwimmingInformationFragment.Swimming
        }

        /// Property.IfIncludeTransportation
        ///
        /// Parent Type: `Property`
        public struct IfIncludeTransportation: UXLCommonGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaAdditionalPropertyInformationQuery.Data.Property
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaTransportationInformationFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.self,
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.IfIncludeTransportation.self,
            IOSChinaTransportationInformationFragment.self
          ] }

          /// Property level notices used to inform users about alerts, emergence alerts, promotions, special-events, etc.
          public var messages: Messages? { __data["messages"] }
          /// Details about any transportation available on/around the property
          public var transportation: [Transportation?]? { __data["transportation"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTransportationInformationFragment: IOSChinaTransportationInformationFragment { _toFragment() }
            public var iOSChinaFacilitiesInformationFragment: IOSChinaFacilitiesInformationFragment? { _toFragment() }
            public var iOSChinaFitnessInformationFragment: IOSChinaFitnessInformationFragment? { _toFragment() }
            public var iOSChinaPolicyInformationFragment: IOSChinaPolicyInformationFragment? { _toFragment() }
            public var iOSChinaSpaInformationFragment: IOSChinaSpaInformationFragment? { _toFragment() }
            public var iOSChinaSwimmingInformationFragment: IOSChinaSwimmingInformationFragment? { _toFragment() }
            public var iOSChinaAirportInformationFragment: IOSChinaAirportInformationFragment? { _toFragment() }
            public var iOSChinaAttractionInformationFragment: IOSChinaAttractionInformationFragment? { _toFragment() }
          }

          public typealias Transportation = IOSChinaTransportationInformationFragment.Transportation
        }

        /// Property.IfIncludeAirport
        ///
        /// Parent Type: `Property`
        public struct IfIncludeAirport: UXLCommonGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaAdditionalPropertyInformationQuery.Data.Property
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaAirportInformationFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.self,
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.IfIncludeAirport.self,
            IOSChinaAirportInformationFragment.self
          ] }

          /// Property level notices used to inform users about alerts, emergence alerts, promotions, special-events, etc.
          public var messages: Messages? { __data["messages"] }
          /// Airports near the property
          public var airports: [Airport?]? { __data["airports"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaAirportInformationFragment: IOSChinaAirportInformationFragment { _toFragment() }
            public var iOSChinaFacilitiesInformationFragment: IOSChinaFacilitiesInformationFragment? { _toFragment() }
            public var iOSChinaFitnessInformationFragment: IOSChinaFitnessInformationFragment? { _toFragment() }
            public var iOSChinaPolicyInformationFragment: IOSChinaPolicyInformationFragment? { _toFragment() }
            public var iOSChinaSpaInformationFragment: IOSChinaSpaInformationFragment? { _toFragment() }
            public var iOSChinaSwimmingInformationFragment: IOSChinaSwimmingInformationFragment? { _toFragment() }
            public var iOSChinaTransportationInformationFragment: IOSChinaTransportationInformationFragment? { _toFragment() }
            public var iOSChinaAttractionInformationFragment: IOSChinaAttractionInformationFragment? { _toFragment() }
          }

          public typealias Airport = IOSChinaAirportInformationFragment.Airport
        }

        /// Property.IfIncludeAttraction
        ///
        /// Parent Type: `Property`
        public struct IfIncludeAttraction: UXLCommonGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaAdditionalPropertyInformationQuery.Data.Property
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaAttractionInformationFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.self,
            IOSChinaAdditionalPropertyInformationQuery.Data.Property.IfIncludeAttraction.self,
            IOSChinaAttractionInformationFragment.self
          ] }

          /// Property level notices used to inform users about alerts, emergence alerts, promotions, special-events, etc.
          public var messages: Messages? { __data["messages"] }
          public var attractions: Attractions? { __data["attractions"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaAttractionInformationFragment: IOSChinaAttractionInformationFragment { _toFragment() }
            public var iOSChinaFacilitiesInformationFragment: IOSChinaFacilitiesInformationFragment? { _toFragment() }
            public var iOSChinaFitnessInformationFragment: IOSChinaFitnessInformationFragment? { _toFragment() }
            public var iOSChinaPolicyInformationFragment: IOSChinaPolicyInformationFragment? { _toFragment() }
            public var iOSChinaSpaInformationFragment: IOSChinaSpaInformationFragment? { _toFragment() }
            public var iOSChinaSwimmingInformationFragment: IOSChinaSwimmingInformationFragment? { _toFragment() }
            public var iOSChinaTransportationInformationFragment: IOSChinaTransportationInformationFragment? { _toFragment() }
            public var iOSChinaAirportInformationFragment: IOSChinaAirportInformationFragment? { _toFragment() }
          }

          public typealias Attractions = IOSChinaAttractionInformationFragment.Attractions
        }
      }
    }
  }

}