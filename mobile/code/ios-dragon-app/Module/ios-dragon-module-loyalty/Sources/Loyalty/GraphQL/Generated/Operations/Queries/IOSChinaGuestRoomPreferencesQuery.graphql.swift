// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaGuestRoomPreferencesQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaGuestRoomPreferencesQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaGuestRoomPreferencesQuery($customerId: ID!) { customer(id: $customerId) { __typename revisionToken preferences { __typename roomPreferencePriority { __typename code label } preferences { __typename category { __typename code } description id scope { __typename type { __typename code description } value } } } } }"#
      ))

    public var customerId: ID

    public init(customerId: ID) {
      self.customerId = customerId
    }

    @_spi(Unsafe) public var __variables: Variables? { ["customerId": customerId] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("customer", Customer.self, arguments: ["id": .variable("customerId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaGuestRoomPreferencesQuery.Data.self
      ] }

      /// Retrieve a single customer's full information by ID or from bearer token
      public var customer: Customer { __data["customer"] }

      /// Customer
      ///
      /// Parent Type: `Customer`
      public struct Customer: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Customer }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("revisionToken", String?.self),
          .field("preferences", Preferences?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaGuestRoomPreferencesQuery.Data.Customer.self
        ] }

        /// Customer revisionToken for update flows. Currently this is the ETag that is returned by API and is changed with every update of the customer object.
        public var revisionToken: String? { __data["revisionToken"] }
        /// Preferences
        public var preferences: Preferences? { __data["preferences"] }

        /// Customer.Preferences
        ///
        /// Parent Type: `CustomerPreferences`
        public struct Preferences: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferences }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("roomPreferencePriority", RoomPreferencePriority?.self),
            .field("preferences", [Preference?]?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestRoomPreferencesQuery.Data.Customer.Preferences.self
          ] }

          /// Priority of the room details- ex: 'Bed Type', 'Default'
          public var roomPreferencePriority: RoomPreferencePriority? { __data["roomPreferencePriority"] }
          /// List of preferences - ex: 'amenity, newsapaper etc
          public var preferences: [Preference?]? { __data["preferences"] }

          /// Customer.Preferences.RoomPreferencePriority
          ///
          /// Parent Type: `Lookup`
          public struct RoomPreferencePriority: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("code", String.self),
              .field("label", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestRoomPreferencesQuery.Data.Customer.Preferences.RoomPreferencePriority.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language  label
            public var label: String? { __data["label"] }
          }

          /// Customer.Preferences.Preference
          ///
          /// Parent Type: `CustomerPreference`
          public struct Preference: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreference }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("category", Category?.self),
              .field("description", String?.self),
              .field("id", LoyaltyUXLGraph.ID.self),
              .field("scope", Scope?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestRoomPreferencesQuery.Data.Customer.Preferences.Preference.self
            ] }

            /// Category of the preference - ex: ViewType, BedType
            public var category: Category? { __data["category"] }
            /// Description of the preference ex:'King bed for K1'
            public var description: String? { __data["description"] }
            /// id of the preference ex:'K1'
            public var id: LoyaltyUXLGraph.ID { __data["id"] }
            /// Scope of the preference - ex: property level, brand level
            public var scope: Scope? { __data["scope"] }

            /// Customer.Preferences.Preference.Category
            ///
            /// Parent Type: `Lookup`
            public struct Category: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestRoomPreferencesQuery.Data.Customer.Preferences.Preference.Category.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
            }

            /// Customer.Preferences.Preference.Scope
            ///
            /// Parent Type: `CustomerPreferenceScope`
            public struct Scope: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPreferenceScope }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("type", Type_SelectionSet?.self),
                .field("value", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestRoomPreferencesQuery.Data.Customer.Preferences.Preference.Scope.self
              ] }

              public var type: Type_SelectionSet? { __data["type"] }
              public var value: String? { __data["value"] }

              /// Customer.Preferences.Preference.Scope.Type_SelectionSet
              ///
              /// Parent Type: `Lookup`
              public struct Type_SelectionSet: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("code", String.self),
                  .field("description", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestRoomPreferencesQuery.Data.Customer.Preferences.Preference.Scope.Type_SelectionSet.self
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

}