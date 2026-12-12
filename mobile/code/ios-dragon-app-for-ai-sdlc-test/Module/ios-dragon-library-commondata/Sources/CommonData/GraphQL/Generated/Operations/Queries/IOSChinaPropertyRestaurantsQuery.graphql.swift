// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaPropertyRestaurantsQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaPropertyRestaurantsQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaPropertyRestaurantsQuery($propertyId: ID!, $limit: Int, $offset: Int) { property(id: $propertyId) { __typename restaurants(limit: $limit, offset: $offset) { __typename edges { __typename node { __typename id productId name description basicInformation { __typename name shortDescription isFeatured attire url reservationURL } diningExperience { __typename mealsOffered { __typename isOpenForBreakfast isOpenForDinner isOpenForLunch } cuisines } properties { __typename edges { __typename node { __typename property { __typename id } distance onProperty } } } operationalDetails { __typename requiresReservation sittingServed schedule { __typename sunday { __typename ...iOSChinaDailyOperatingHoursFragment } monday { __typename ...iOSChinaDailyOperatingHoursFragment } tuesday { __typename ...iOSChinaDailyOperatingHoursFragment } wednesday { __typename ...iOSChinaDailyOperatingHoursFragment } thursday { __typename ...iOSChinaDailyOperatingHoursFragment } friday { __typename ...iOSChinaDailyOperatingHoursFragment } saturday { __typename ...iOSChinaDailyOperatingHoursFragment } } } contactInfo { __typename address { __typename line1 city stateProvince country { __typename ...iOSChinaCommonDataCodeDescriptionFragment label } postalCode } contactNumbers { __typename phoneNumber { __typename display } } emails } contactInformation { __typename address { __typename line1 city stateProvince country { __typename ...iOSChinaCommonDataCodeDescriptionFragment label } postalCode } phones emails } media { __typename ...iOSChinaCommonDataDacMediaFragment } } } total } } }"#,
        fragments: [IOSChinaCommonDataCodeDescriptionFragment.self, IOSChinaCommonDataDacImageFragment.self, IOSChinaCommonDataDacMediaFragment.self, IOSChinaCommonDataProductImageFragment.self, IOSChinaDailyOperatingHoursFragment.self]
      ))

    public var propertyId: ID
    public var limit: GraphQLNullable<Int32>
    public var offset: GraphQLNullable<Int32>

    public init(
      propertyId: ID,
      limit: GraphQLNullable<Int32>,
      offset: GraphQLNullable<Int32>
    ) {
      self.propertyId = propertyId
      self.limit = limit
      self.offset = offset
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "propertyId": propertyId,
      "limit": limit,
      "offset": offset
    ] }

    public struct Data: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("property", Property?.self, arguments: ["id": .variable("propertyId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyRestaurantsQuery.Data.self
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
          .field("restaurants", Restaurants?.self, arguments: [
            "limit": .variable("limit"),
            "offset": .variable("offset")
          ]),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyRestaurantsQuery.Data.Property.self
        ] }

        public var restaurants: Restaurants? { __data["restaurants"] }

        /// Property.Restaurants
        ///
        /// Parent Type: `RestaurantConnection`
        public struct Restaurants: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.RestaurantConnection }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("edges", [Edge?].self),
            .field("total", Int?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.self
          ] }

          public var edges: [Edge?] { __data["edges"] }
          /// Total count of restaurant connection
          public var total: Int? { __data["total"] }

          /// Property.Restaurants.Edge
          ///
          /// Parent Type: `RestaurantEdge`
          public struct Edge: UXLCommonGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.RestaurantEdge }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("node", Node?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.self
            ] }

            public var node: Node? { __data["node"] }

            /// Property.Restaurants.Edge.Node
            ///
            /// Parent Type: `Restaurant`
            public struct Node: UXLCommonGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Restaurant }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("id", String?.self),
                .field("productId", String?.self),
                .field("name", String?.self),
                .field("description", String?.self),
                .field("basicInformation", BasicInformation?.self),
                .field("diningExperience", DiningExperience?.self),
                .field("properties", Properties?.self),
                .field("operationalDetails", OperationalDetails?.self),
                .field("contactInfo", ContactInfo?.self),
                .field("contactInformation", ContactInformation?.self),
                .field("media", Media?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.self
              ] }

              /// Restaurant id
              public var id: String? { __data["id"] }
              /// Product id
              public var productId: String? { __data["productId"] }
              /// Restaurant name
              @available(*, deprecated, message: "Use basicInformation.name instead")
              public var name: String? { __data["name"] }
              /// Restaurant description
              @available(*, deprecated, message: "Use basicInformation.description instead")
              public var description: String? { __data["description"] }
              /// Restaurant basic information
              public var basicInformation: BasicInformation? { __data["basicInformation"] }
              /// Restaurant dining experiences
              public var diningExperience: DiningExperience? { __data["diningExperience"] }
              /// Restaurant property references
              public var properties: Properties? { __data["properties"] }
              /// Restaurant operational details
              public var operationalDetails: OperationalDetails? { __data["operationalDetails"] }
              /// Restaurant contact information
              public var contactInfo: ContactInfo? { __data["contactInfo"] }
              /// Restaurant contact information
              @available(*, deprecated, message: "Use contactInfo instead")
              public var contactInformation: ContactInformation? { __data["contactInformation"] }
              /// Restaurant images from DAC API
              public var media: Media? { __data["media"] }

              /// Property.Restaurants.Edge.Node.BasicInformation
              ///
              /// Parent Type: `RestaurantBasicInformation`
              public struct BasicInformation: UXLCommonGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.RestaurantBasicInformation }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("name", String?.self),
                  .field("shortDescription", String?.self),
                  .field("isFeatured", Bool?.self),
                  .field("attire", String?.self),
                  .field("url", String?.self),
                  .field("reservationURL", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.BasicInformation.self
                ] }

                /// Restaurant name
                public var name: String? { __data["name"] }
                /// Restaurant short description
                public var shortDescription: String? { __data["shortDescription"] }
                /// Whether restaurant is a Bonvoy feature
                public var isFeatured: Bool? { __data["isFeatured"] }
                /// Attire formality
                public var attire: String? { __data["attire"] }
                /// Restaurant website url
                public var url: String? { __data["url"] }
                /// Reservation url
                @available(*, deprecated, message: "use reservationUrl instead")
                public var reservationURL: String? { __data["reservationURL"] }
              }

              /// Property.Restaurants.Edge.Node.DiningExperience
              ///
              /// Parent Type: `RestaurantDiningExperience`
              public struct DiningExperience: UXLCommonGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.RestaurantDiningExperience }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("mealsOffered", MealsOffered?.self),
                  .field("cuisines", [String?]?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.DiningExperience.self
                ] }

                /// Meal types offered
                public var mealsOffered: MealsOffered? { __data["mealsOffered"] }
                /// Restaurant cuisines
                public var cuisines: [String?]? { __data["cuisines"] }

                /// Property.Restaurants.Edge.Node.DiningExperience.MealsOffered
                ///
                /// Parent Type: `MealsOffered`
                public struct MealsOffered: UXLCommonGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.MealsOffered }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("isOpenForBreakfast", Bool?.self),
                    .field("isOpenForDinner", Bool?.self),
                    .field("isOpenForLunch", Bool?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.DiningExperience.MealsOffered.self
                  ] }

                  /// If restaurant is open for breakfast
                  public var isOpenForBreakfast: Bool? { __data["isOpenForBreakfast"] }
                  /// If restaurant is open for dinner
                  public var isOpenForDinner: Bool? { __data["isOpenForDinner"] }
                  /// If restaurant is open for lunch
                  public var isOpenForLunch: Bool? { __data["isOpenForLunch"] }
                }
              }

              /// Property.Restaurants.Edge.Node.Properties
              ///
              /// Parent Type: `RestaurantPropertyConnection`
              public struct Properties: UXLCommonGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.RestaurantPropertyConnection }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("edges", [Edge?]?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.Properties.self
                ] }

                public var edges: [Edge?]? { __data["edges"] }

                /// Property.Restaurants.Edge.Node.Properties.Edge
                ///
                /// Parent Type: `RestaurantPropertyEdge`
                public struct Edge: UXLCommonGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.RestaurantPropertyEdge }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("node", Node?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.Properties.Edge.self
                  ] }

                  public var node: Node? { __data["node"] }

                  /// Property.Restaurants.Edge.Node.Properties.Edge.Node
                  ///
                  /// Parent Type: `RestaurantPropertyNode`
                  public struct Node: UXLCommonGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.RestaurantPropertyNode }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("property", Property?.self),
                      .field("distance", String?.self),
                      .field("onProperty", Bool?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.Properties.Edge.Node.self
                    ] }

                    /// Property details
                    public var property: Property? { __data["property"] }
                    /// Distance from hotel, in meters
                    public var distance: String? { __data["distance"] }
                    /// Whether restaurant is on property
                    public var onProperty: Bool? { __data["onProperty"] }

                    /// Property.Restaurants.Edge.Node.Properties.Edge.Node.Property
                    ///
                    /// Parent Type: `Property`
                    public struct Property: UXLCommonGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("id", UXLCommonGraph.ID.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.Properties.Edge.Node.Property.self
                      ] }

                      /// Unique property code
                      public var id: UXLCommonGraph.ID { __data["id"] }
                    }
                  }
                }
              }

              /// Property.Restaurants.Edge.Node.OperationalDetails
              ///
              /// Parent Type: `RestaurantOperationalDetails`
              public struct OperationalDetails: UXLCommonGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.RestaurantOperationalDetails }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("requiresReservation", Bool?.self),
                  .field("sittingServed", String?.self),
                  .field("schedule", Schedule?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.OperationalDetails.self
                ] }

                /// Whether a reservation is required
                public var requiresReservation: Bool? { __data["requiresReservation"] }
                /// Summary of meal times restaurant serves
                public var sittingServed: String? { __data["sittingServed"] }
                /// operation schedule
                public var schedule: Schedule? { __data["schedule"] }

                /// Property.Restaurants.Edge.Node.OperationalDetails.Schedule
                ///
                /// Parent Type: `OperationSchedule`
                public struct Schedule: UXLCommonGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.OperationSchedule }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("sunday", Sunday?.self),
                    .field("monday", Monday?.self),
                    .field("tuesday", Tuesday?.self),
                    .field("wednesday", Wednesday?.self),
                    .field("thursday", Thursday?.self),
                    .field("friday", Friday?.self),
                    .field("saturday", Saturday?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.OperationalDetails.Schedule.self
                  ] }

                  /// working schedule Sunday
                  public var sunday: Sunday? { __data["sunday"] }
                  /// working schedule Monday
                  public var monday: Monday? { __data["monday"] }
                  /// working schedule Tuesday
                  public var tuesday: Tuesday? { __data["tuesday"] }
                  /// working schedule for Wednesday
                  public var wednesday: Wednesday? { __data["wednesday"] }
                  /// working schedule for Thursday
                  public var thursday: Thursday? { __data["thursday"] }
                  /// working schedule for Friday
                  public var friday: Friday? { __data["friday"] }
                  /// working schedule for Saturday
                  public var saturday: Saturday? { __data["saturday"] }

                  /// Property.Restaurants.Edge.Node.OperationalDetails.Schedule.Sunday
                  ///
                  /// Parent Type: `WorkingSchedule`
                  public struct Sunday: UXLCommonGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.WorkingSchedule }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .fragment(IOSChinaDailyOperatingHoursFragment.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.OperationalDetails.Schedule.Sunday.self,
                      IOSChinaDailyOperatingHoursFragment.self
                    ] }

                    /// open and closure hours
                    public var hours: [Hour?]? { __data["hours"] }

                    public struct Fragments: FragmentContainer {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public var iOSChinaDailyOperatingHoursFragment: IOSChinaDailyOperatingHoursFragment { _toFragment() }
                    }

                    public typealias Hour = IOSChinaDailyOperatingHoursFragment.Hour
                  }

                  /// Property.Restaurants.Edge.Node.OperationalDetails.Schedule.Monday
                  ///
                  /// Parent Type: `WorkingSchedule`
                  public struct Monday: UXLCommonGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.WorkingSchedule }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .fragment(IOSChinaDailyOperatingHoursFragment.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.OperationalDetails.Schedule.Monday.self,
                      IOSChinaDailyOperatingHoursFragment.self
                    ] }

                    /// open and closure hours
                    public var hours: [Hour?]? { __data["hours"] }

                    public struct Fragments: FragmentContainer {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public var iOSChinaDailyOperatingHoursFragment: IOSChinaDailyOperatingHoursFragment { _toFragment() }
                    }

                    public typealias Hour = IOSChinaDailyOperatingHoursFragment.Hour
                  }

                  /// Property.Restaurants.Edge.Node.OperationalDetails.Schedule.Tuesday
                  ///
                  /// Parent Type: `WorkingSchedule`
                  public struct Tuesday: UXLCommonGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.WorkingSchedule }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .fragment(IOSChinaDailyOperatingHoursFragment.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.OperationalDetails.Schedule.Tuesday.self,
                      IOSChinaDailyOperatingHoursFragment.self
                    ] }

                    /// open and closure hours
                    public var hours: [Hour?]? { __data["hours"] }

                    public struct Fragments: FragmentContainer {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public var iOSChinaDailyOperatingHoursFragment: IOSChinaDailyOperatingHoursFragment { _toFragment() }
                    }

                    public typealias Hour = IOSChinaDailyOperatingHoursFragment.Hour
                  }

                  /// Property.Restaurants.Edge.Node.OperationalDetails.Schedule.Wednesday
                  ///
                  /// Parent Type: `WorkingSchedule`
                  public struct Wednesday: UXLCommonGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.WorkingSchedule }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .fragment(IOSChinaDailyOperatingHoursFragment.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.OperationalDetails.Schedule.Wednesday.self,
                      IOSChinaDailyOperatingHoursFragment.self
                    ] }

                    /// open and closure hours
                    public var hours: [Hour?]? { __data["hours"] }

                    public struct Fragments: FragmentContainer {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public var iOSChinaDailyOperatingHoursFragment: IOSChinaDailyOperatingHoursFragment { _toFragment() }
                    }

                    public typealias Hour = IOSChinaDailyOperatingHoursFragment.Hour
                  }

                  /// Property.Restaurants.Edge.Node.OperationalDetails.Schedule.Thursday
                  ///
                  /// Parent Type: `WorkingSchedule`
                  public struct Thursday: UXLCommonGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.WorkingSchedule }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .fragment(IOSChinaDailyOperatingHoursFragment.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.OperationalDetails.Schedule.Thursday.self,
                      IOSChinaDailyOperatingHoursFragment.self
                    ] }

                    /// open and closure hours
                    public var hours: [Hour?]? { __data["hours"] }

                    public struct Fragments: FragmentContainer {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public var iOSChinaDailyOperatingHoursFragment: IOSChinaDailyOperatingHoursFragment { _toFragment() }
                    }

                    public typealias Hour = IOSChinaDailyOperatingHoursFragment.Hour
                  }

                  /// Property.Restaurants.Edge.Node.OperationalDetails.Schedule.Friday
                  ///
                  /// Parent Type: `WorkingSchedule`
                  public struct Friday: UXLCommonGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.WorkingSchedule }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .fragment(IOSChinaDailyOperatingHoursFragment.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.OperationalDetails.Schedule.Friday.self,
                      IOSChinaDailyOperatingHoursFragment.self
                    ] }

                    /// open and closure hours
                    public var hours: [Hour?]? { __data["hours"] }

                    public struct Fragments: FragmentContainer {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public var iOSChinaDailyOperatingHoursFragment: IOSChinaDailyOperatingHoursFragment { _toFragment() }
                    }

                    public typealias Hour = IOSChinaDailyOperatingHoursFragment.Hour
                  }

                  /// Property.Restaurants.Edge.Node.OperationalDetails.Schedule.Saturday
                  ///
                  /// Parent Type: `WorkingSchedule`
                  public struct Saturday: UXLCommonGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.WorkingSchedule }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .fragment(IOSChinaDailyOperatingHoursFragment.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.OperationalDetails.Schedule.Saturday.self,
                      IOSChinaDailyOperatingHoursFragment.self
                    ] }

                    /// open and closure hours
                    public var hours: [Hour?]? { __data["hours"] }

                    public struct Fragments: FragmentContainer {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public var iOSChinaDailyOperatingHoursFragment: IOSChinaDailyOperatingHoursFragment { _toFragment() }
                    }

                    public typealias Hour = IOSChinaDailyOperatingHoursFragment.Hour
                  }
                }
              }

              /// Property.Restaurants.Edge.Node.ContactInfo
              ///
              /// Parent Type: `RestaurantContactInformation`
              public struct ContactInfo: UXLCommonGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.RestaurantContactInformation }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("address", Address?.self),
                  .field("contactNumbers", [ContactNumber?]?.self),
                  .field("emails", [String?]?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.ContactInfo.self
                ] }

                /// Physical address of the restaurant
                public var address: Address? { __data["address"] }
                /// Phone numbers to contact the restaurant
                public var contactNumbers: [ContactNumber?]? { __data["contactNumbers"] }
                /// Email addresses for the restaurant
                public var emails: [String?]? { __data["emails"] }

                /// Property.Restaurants.Edge.Node.ContactInfo.Address
                ///
                /// Parent Type: `Address`
                public struct Address: UXLCommonGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Address }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("line1", String?.self),
                    .field("city", String?.self),
                    .field("stateProvince", String?.self),
                    .field("country", Country?.self),
                    .field("postalCode", String?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.ContactInfo.Address.self
                  ] }

                  /// First part of the address, for example, '10400 Fernwood Road'
                  public var line1: String? { __data["line1"] }
                  /// City name
                  public var city: String? { __data["city"] }
                  /// State or province abbreviation
                  public var stateProvince: String? { __data["stateProvince"] }
                  /// Lookup country
                  public var country: Country? { __data["country"] }
                  /// Postal (Zip) Code of property
                  public var postalCode: String? { __data["postalCode"] }

                  /// Property.Restaurants.Edge.Node.ContactInfo.Address.Country
                  ///
                  /// Parent Type: `Lookup`
                  public struct Country: UXLCommonGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("label", String?.self),
                      .fragment(IOSChinaCommonDataCodeDescriptionFragment.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.ContactInfo.Address.Country.self,
                      IOSChinaCommonDataCodeDescriptionFragment.self
                    ] }

                    /// In-language  label
                    public var label: String? { __data["label"] }
                    /// Unique language-independent identifier
                    public var code: String { __data["code"] }
                    /// In-language description
                    public var description: String? { __data["description"] }

                    public struct Fragments: FragmentContainer {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public var iOSChinaCommonDataCodeDescriptionFragment: IOSChinaCommonDataCodeDescriptionFragment { _toFragment() }
                    }
                  }
                }

                /// Property.Restaurants.Edge.Node.ContactInfo.ContactNumber
                ///
                /// Parent Type: `ContactNumber`
                public struct ContactNumber: UXLCommonGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ContactNumber }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("phoneNumber", PhoneNumber?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.ContactInfo.ContactNumber.self
                  ] }

                  /// Phone number in different formats
                  public var phoneNumber: PhoneNumber? { __data["phoneNumber"] }

                  /// Property.Restaurants.Edge.Node.ContactInfo.ContactNumber.PhoneNumber
                  ///
                  /// Parent Type: `PhoneNumber`
                  public struct PhoneNumber: UXLCommonGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PhoneNumber }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("display", String?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.ContactInfo.ContactNumber.PhoneNumber.self
                    ] }

                    /// Phone number in a format to be displayed on screen
                    public var display: String? { __data["display"] }
                  }
                }
              }

              /// Property.Restaurants.Edge.Node.ContactInformation
              ///
              /// Parent Type: `SimpleContactInformation`
              public struct ContactInformation: UXLCommonGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.SimpleContactInformation }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("address", Address?.self),
                  .field("phones", [String?]?.self),
                  .field("emails", [String?]?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.ContactInformation.self
                ] }

                /// Physical address of the property
                public var address: Address? { __data["address"] }
                /// Phone numbers to contact the property
                public var phones: [String?]? { __data["phones"] }
                /// Email addresses for the property
                public var emails: [String?]? { __data["emails"] }

                /// Property.Restaurants.Edge.Node.ContactInformation.Address
                ///
                /// Parent Type: `Address`
                public struct Address: UXLCommonGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Address }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("line1", String?.self),
                    .field("city", String?.self),
                    .field("stateProvince", String?.self),
                    .field("country", Country?.self),
                    .field("postalCode", String?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.ContactInformation.Address.self
                  ] }

                  /// First part of the address, for example, '10400 Fernwood Road'
                  public var line1: String? { __data["line1"] }
                  /// City name
                  public var city: String? { __data["city"] }
                  /// State or province abbreviation
                  public var stateProvince: String? { __data["stateProvince"] }
                  /// Lookup country
                  public var country: Country? { __data["country"] }
                  /// Postal (Zip) Code of property
                  public var postalCode: String? { __data["postalCode"] }

                  /// Property.Restaurants.Edge.Node.ContactInformation.Address.Country
                  ///
                  /// Parent Type: `Lookup`
                  public struct Country: UXLCommonGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("label", String?.self),
                      .fragment(IOSChinaCommonDataCodeDescriptionFragment.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.ContactInformation.Address.Country.self,
                      IOSChinaCommonDataCodeDescriptionFragment.self
                    ] }

                    /// In-language  label
                    public var label: String? { __data["label"] }
                    /// Unique language-independent identifier
                    public var code: String { __data["code"] }
                    /// In-language description
                    public var description: String? { __data["description"] }

                    public struct Fragments: FragmentContainer {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      public var iOSChinaCommonDataCodeDescriptionFragment: IOSChinaCommonDataCodeDescriptionFragment { _toFragment() }
                    }
                  }
                }
              }

              /// Property.Restaurants.Edge.Node.Media
              ///
              /// Parent Type: `ProductMedia`
              public struct Media: UXLCommonGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductMedia }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .fragment(IOSChinaCommonDataDacMediaFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaPropertyRestaurantsQuery.Data.Property.Restaurants.Edge.Node.Media.self,
                  IOSChinaCommonDataDacMediaFragment.self
                ] }

                public var imageConnection: ImageConnection? { __data["imageConnection"] }

                public struct Fragments: FragmentContainer {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public var iOSChinaCommonDataDacMediaFragment: IOSChinaCommonDataDacMediaFragment { _toFragment() }
                }

                public typealias ImageConnection = IOSChinaCommonDataDacMediaFragment.ImageConnection
              }
            }
          }
        }
      }
    }
  }

}