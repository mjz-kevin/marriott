// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaGuestAccountActivityQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaGuestAccountActivityQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaGuestAccountActivityQuery($customerId: ID!, $sort: String!, $numberOfMonths: Int!) { customer(id: $customerId) { __typename id loyaltyInformation { __typename rewards { __typename currentPointBalance } accountActivity(sort: $sort, numberOfMonths: $numberOfMonths) { __typename pageInfo { __typename hasNextPage hasPreviousPage previousOffset currentOffset } edges { __typename node { __typename postDate startDate endDate description type { __typename code description } properties { __typename id basicInformation { __typename name brand { __typename code } } contactInformation { __typename address { __typename city country { __typename code description } line1 postalCode stateProvince { __typename code description } } contactNumbers { __typename phoneNumber { __typename original } type { __typename code description } } } } ... on LoyaltyAccountAwardActivity { type { __typename code description } postDate endDate startDate description properties { __typename id } count awardType { __typename code description } actions { __typename status { __typename code description } } } ... on LoyaltyAccountActivity { type { __typename code description } postDate endDate startDate description properties { __typename id } actions { __typename type { __typename code description } actionDate totalEarning } partner { __typename account type { __typename code description } } baseEarning eliteEarning extraEarning totalEarning isQualifyingActivity currency { __typename code description } } } } total } rewardsSummary { __typename monthly(numberOfMonths: $numberOfMonths) { __typename startDate endDate pointsEarned previousPointsBalance endingPointsBalance } yearly { __typename totalNights } } } } }"#
      ))

    public var customerId: ID
    public var sort: String
    public var numberOfMonths: Int32

    public init(
      customerId: ID,
      sort: String,
      numberOfMonths: Int32
    ) {
      self.customerId = customerId
      self.sort = sort
      self.numberOfMonths = numberOfMonths
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "customerId": customerId,
      "sort": sort,
      "numberOfMonths": numberOfMonths
    ] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("customer", Customer.self, arguments: ["id": .variable("customerId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaGuestAccountActivityQuery.Data.self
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
          .field("id", LoyaltyUXLGraph.ID?.self),
          .field("loyaltyInformation", LoyaltyInformation?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaGuestAccountActivityQuery.Data.Customer.self
        ] }

        /// Alternate customer id
        public var id: LoyaltyUXLGraph.ID? { __data["id"] }
        /// Loyalty information
        public var loyaltyInformation: LoyaltyInformation? { __data["loyaltyInformation"] }

        /// Customer.LoyaltyInformation
        ///
        /// Parent Type: `LoyaltyInformation`
        public struct LoyaltyInformation: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyInformation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("rewards", Rewards?.self),
            .field("accountActivity", AccountActivity?.self, arguments: [
              "sort": .variable("sort"),
              "numberOfMonths": .variable("numberOfMonths")
            ]),
            .field("rewardsSummary", RewardsSummary?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.self
          ] }

          /// Rewards details
          public var rewards: Rewards? { __data["rewards"] }
          /// Account Activity details
          public var accountActivity: AccountActivity? { __data["accountActivity"] }
          /// Rewards Summary details
          public var rewardsSummary: RewardsSummary? { __data["rewardsSummary"] }

          /// Customer.LoyaltyInformation.Rewards
          ///
          /// Parent Type: `Rewards`
          public struct Rewards: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Rewards }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("currentPointBalance", Int?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.Rewards.self
            ] }

            /// current balance points
            public var currentPointBalance: Int? { __data["currentPointBalance"] }
          }

          /// Customer.LoyaltyInformation.AccountActivity
          ///
          /// Parent Type: `LoyaltyAccountActivityConnection`
          public struct AccountActivity: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyAccountActivityConnection }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("pageInfo", PageInfo?.self),
              .field("edges", [Edge?].self),
              .field("total", Int?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.self
            ] }

            /// pages related information
            public var pageInfo: PageInfo? { __data["pageInfo"] }
            /// array of details, consists of  nodes
            public var edges: [Edge?] { __data["edges"] }
            /// total number of account activity
            public var total: Int? { __data["total"] }

            /// Customer.LoyaltyInformation.AccountActivity.PageInfo
            ///
            /// Parent Type: `PageInfo`
            public struct PageInfo: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PageInfo }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("hasNextPage", Bool?.self),
                .field("hasPreviousPage", Bool?.self),
                .field("previousOffset", Int?.self),
                .field("currentOffset", Int?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.PageInfo.self
              ] }

              /// When paginating forwards, are there more items?
              public var hasNextPage: Bool? { __data["hasNextPage"] }
              /// When paginating backwards, are there more items?
              public var hasPreviousPage: Bool? { __data["hasPreviousPage"] }
              /// When paginating backwards, the offset to continue.
              public var previousOffset: Int? { __data["previousOffset"] }
              /// When paginating, the current offset for the request.
              public var currentOffset: Int? { __data["currentOffset"] }
            }

            /// Customer.LoyaltyInformation.AccountActivity.Edge
            ///
            /// Parent Type: `LoyaltyAccountActivityEdge`
            public struct Edge: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyAccountActivityEdge }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("node", Node?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.self
              ] }

              public var node: Node? { __data["node"] }

              /// Customer.LoyaltyInformation.AccountActivity.Edge.Node
              ///
              /// Parent Type: `LoyaltyAccountActivityInterface`
              public struct Node: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.LoyaltyAccountActivityInterface }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("postDate", LoyaltyUXLGraph.Date?.self),
                  .field("startDate", LoyaltyUXLGraph.Date?.self),
                  .field("endDate", LoyaltyUXLGraph.Date?.self),
                  .field("description", String?.self),
                  .field("type", Type_SelectionSet?.self),
                  .field("properties", [Property?]?.self),
                  .inlineFragment(AsLoyaltyAccountAwardActivity.self),
                  .inlineFragment(AsLoyaltyAccountActivity.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.self
                ] }

                /// common activity fields - postDate
                public var postDate: LoyaltyUXLGraph.Date? { __data["postDate"] }
                /// start date of the activity
                public var startDate: LoyaltyUXLGraph.Date? { __data["startDate"] }
                /// end date of the activity
                public var endDate: LoyaltyUXLGraph.Date? { __data["endDate"] }
                /// description about the activity
                public var description: String? { __data["description"] }
                /// consumer-account-activity-types
                public var type: Type_SelectionSet? { __data["type"] }
                public var properties: [Property?]? { __data["properties"] }

                public var asLoyaltyAccountAwardActivity: AsLoyaltyAccountAwardActivity? { _asInlineFragment() }
                public var asLoyaltyAccountActivity: AsLoyaltyAccountActivity? { _asInlineFragment() }

                /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.Type_SelectionSet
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
                    IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.Type_SelectionSet.self
                  ] }

                  /// Unique language-independent identifier
                  public var code: String { __data["code"] }
                  /// In-language description
                  public var description: String? { __data["description"] }
                }

                /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property
                ///
                /// Parent Type: `Property`
                public struct Property: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.Property }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("id", LoyaltyUXLGraph.ID.self),
                    .field("basicInformation", BasicInformation?.self),
                    .field("contactInformation", ContactInformation?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.self
                  ] }

                  /// Unique property code
                  public var id: LoyaltyUXLGraph.ID { __data["id"] }
                  /// Essential information about the property
                  public var basicInformation: BasicInformation? { __data["basicInformation"] }
                  /// Contact information for the property
                  public var contactInformation: ContactInformation? { __data["contactInformation"] }

                  /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.BasicInformation
                  ///
                  /// Parent Type: `PropertyBasicInformation`
                  public struct BasicInformation: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.PropertyBasicInformation }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("name", String.self),
                      .field("brand", Brand.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.BasicInformation.self
                    ] }

                    /// Name of the property
                    public var name: String { __data["name"] }
                    /// Brand that the property is affiliated with
                    public var brand: Brand { __data["brand"] }

                    /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.BasicInformation.Brand
                    ///
                    /// Parent Type: `Brand`
                    public struct Brand: LoyaltyUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Brand }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("code", String?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.BasicInformation.Brand.self
                      ] }

                      /// four letter code of Brand
                      public var code: String? { __data["code"] }
                    }
                  }

                  /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.ContactInformation
                  ///
                  /// Parent Type: `PropertyContactInformation`
                  public struct ContactInformation: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PropertyContactInformation }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("address", Address?.self),
                      .field("contactNumbers", [ContactNumber?]?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.ContactInformation.self
                    ] }

                    /// Physical address of the property
                    public var address: Address? { __data["address"] }
                    /// Phone numbers to contact the property
                    public var contactNumbers: [ContactNumber?]? { __data["contactNumbers"] }

                    /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.ContactInformation.Address
                    ///
                    /// Parent Type: `PropertyAddress`
                    public struct Address: LoyaltyUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PropertyAddress }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("city", String?.self),
                        .field("country", Country?.self),
                        .field("line1", String?.self),
                        .field("postalCode", String?.self),
                        .field("stateProvince", StateProvince?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.ContactInformation.Address.self
                      ] }

                      /// City where property is located
                      public var city: String? { __data["city"] }
                      /// Country where property is located
                      public var country: Country? { __data["country"] }
                      /// First part of the address, for example, '10400 Fernwood Road'
                      public var line1: String? { __data["line1"] }
                      /// Postal (Zip) Code of property
                      public var postalCode: String? { __data["postalCode"] }
                      /// State or province where property is located
                      public var stateProvince: StateProvince? { __data["stateProvince"] }

                      /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.ContactInformation.Address.Country
                      ///
                      /// Parent Type: `Lookup`
                      public struct Country: LoyaltyUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .field("code", String.self),
                          .field("description", String?.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.ContactInformation.Address.Country.self
                        ] }

                        /// Unique language-independent identifier
                        public var code: String { __data["code"] }
                        /// In-language description
                        public var description: String? { __data["description"] }
                      }

                      /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.ContactInformation.Address.StateProvince
                      ///
                      /// Parent Type: `Lookup`
                      public struct StateProvince: LoyaltyUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .field("code", String.self),
                          .field("description", String?.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.ContactInformation.Address.StateProvince.self
                        ] }

                        /// Unique language-independent identifier
                        public var code: String { __data["code"] }
                        /// In-language description
                        public var description: String? { __data["description"] }
                      }
                    }

                    /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.ContactInformation.ContactNumber
                    ///
                    /// Parent Type: `ContactNumber`
                    public struct ContactNumber: LoyaltyUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ContactNumber }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("phoneNumber", PhoneNumber?.self),
                        .field("type", Type_SelectionSet?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.ContactInformation.ContactNumber.self
                      ] }

                      /// Phone number in different formats
                      public var phoneNumber: PhoneNumber? { __data["phoneNumber"] }
                      /// Phone type
                      public var type: Type_SelectionSet? { __data["type"] }

                      /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.ContactInformation.ContactNumber.PhoneNumber
                      ///
                      /// Parent Type: `PhoneNumber`
                      public struct PhoneNumber: LoyaltyUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PhoneNumber }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .field("original", String?.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.ContactInformation.ContactNumber.PhoneNumber.self
                        ] }

                        /// Original Phone number
                        public var original: String? { __data["original"] }
                      }

                      /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.ContactInformation.ContactNumber.Type_SelectionSet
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
                          IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.ContactInformation.ContactNumber.Type_SelectionSet.self
                        ] }

                        /// Unique language-independent identifier
                        public var code: String { __data["code"] }
                        /// In-language description
                        public var description: String? { __data["description"] }
                      }
                    }
                  }
                }

                /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountAwardActivity
                ///
                /// Parent Type: `LoyaltyAccountAwardActivity`
                public struct AsLoyaltyAccountAwardActivity: LoyaltyUXLGraph.InlineFragment {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public typealias RootEntityType = IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node
                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyAccountAwardActivity }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("type", Type_SelectionSet?.self),
                    .field("postDate", LoyaltyUXLGraph.Date?.self),
                    .field("endDate", LoyaltyUXLGraph.Date?.self),
                    .field("startDate", LoyaltyUXLGraph.Date?.self),
                    .field("description", String?.self),
                    .field("properties", [Property?]?.self),
                    .field("count", Int?.self),
                    .field("awardType", AwardType?.self),
                    .field("actions", [Action?]?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.self,
                    IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountAwardActivity.self
                  ] }

                  /// consumer-account-activity-types
                  public var type: Type_SelectionSet? { __data["type"] }
                  /// common field types - post date
                  public var postDate: LoyaltyUXLGraph.Date? { __data["postDate"] }
                  /// end date of the activity
                  public var endDate: LoyaltyUXLGraph.Date? { __data["endDate"] }
                  /// start date of the activity
                  public var startDate: LoyaltyUXLGraph.Date? { __data["startDate"] }
                  /// description
                  public var description: String? { __data["description"] }
                  /// list of properties
                  public var properties: [Property?]? { __data["properties"] }
                  /// number of activity
                  public var count: Int? { __data["count"] }
                  /// consumer award types
                  public var awardType: AwardType? { __data["awardType"] }
                  /// account action
                  public var actions: [Action?]? { __data["actions"] }

                  /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountAwardActivity.Type_SelectionSet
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
                      IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountAwardActivity.Type_SelectionSet.self
                    ] }

                    /// Unique language-independent identifier
                    public var code: String { __data["code"] }
                    /// In-language description
                    public var description: String? { __data["description"] }
                  }

                  /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountAwardActivity.Property
                  ///
                  /// Parent Type: `Property`
                  public struct Property: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.Property }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("id", LoyaltyUXLGraph.ID.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountAwardActivity.Property.self,
                      IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.self
                    ] }

                    /// Unique property code
                    public var id: LoyaltyUXLGraph.ID { __data["id"] }
                    /// Essential information about the property
                    public var basicInformation: BasicInformation? { __data["basicInformation"] }
                    /// Contact information for the property
                    public var contactInformation: ContactInformation? { __data["contactInformation"] }

                    public typealias BasicInformation = Node.Property.BasicInformation

                    public typealias ContactInformation = Node.Property.ContactInformation
                  }

                  /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountAwardActivity.AwardType
                  ///
                  /// Parent Type: `Lookup`
                  public struct AwardType: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("code", String.self),
                      .field("description", String?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountAwardActivity.AwardType.self
                    ] }

                    /// Unique language-independent identifier
                    public var code: String { __data["code"] }
                    /// In-language description
                    public var description: String? { __data["description"] }
                  }

                  /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountAwardActivity.Action
                  ///
                  /// Parent Type: `LoyaltyAccountAwardAction`
                  public struct Action: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyAccountAwardAction }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("status", Status?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountAwardActivity.Action.self
                    ] }

                    /// consumer-award-status-types
                    public var status: Status? { __data["status"] }

                    /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountAwardActivity.Action.Status
                    ///
                    /// Parent Type: `Lookup`
                    public struct Status: LoyaltyUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("code", String.self),
                        .field("description", String?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountAwardActivity.Action.Status.self
                      ] }

                      /// Unique language-independent identifier
                      public var code: String { __data["code"] }
                      /// In-language description
                      public var description: String? { __data["description"] }
                    }
                  }
                }

                /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity
                ///
                /// Parent Type: `LoyaltyAccountActivity`
                public struct AsLoyaltyAccountActivity: LoyaltyUXLGraph.InlineFragment {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public typealias RootEntityType = IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node
                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyAccountActivity }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("type", Type_SelectionSet?.self),
                    .field("postDate", LoyaltyUXLGraph.Date?.self),
                    .field("endDate", LoyaltyUXLGraph.Date?.self),
                    .field("startDate", LoyaltyUXLGraph.Date?.self),
                    .field("description", String?.self),
                    .field("properties", [Property?]?.self),
                    .field("actions", [Action?]?.self),
                    .field("partner", Partner?.self),
                    .field("baseEarning", Double?.self),
                    .field("eliteEarning", Double?.self),
                    .field("extraEarning", Double?.self),
                    .field("totalEarning", Double?.self),
                    .field("isQualifyingActivity", Bool?.self),
                    .field("currency", Currency?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.self,
                    IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.self
                  ] }

                  /// consumer-account-activity-types
                  public var type: Type_SelectionSet? { __data["type"] }
                  /// common activity fields - postDate
                  public var postDate: LoyaltyUXLGraph.Date? { __data["postDate"] }
                  /// end date of the activity
                  public var endDate: LoyaltyUXLGraph.Date? { __data["endDate"] }
                  /// start date of the activity
                  public var startDate: LoyaltyUXLGraph.Date? { __data["startDate"] }
                  /// description about the activity
                  public var description: String? { __data["description"] }
                  /// list of properties
                  public var properties: [Property?]? { __data["properties"] }
                  /// account action
                  public var actions: [Action?]? { __data["actions"] }
                  /// partner account
                  public var partner: Partner? { __data["partner"] }
                  /// base earning 
                  public var baseEarning: Double? { __data["baseEarning"] }
                  /// eliter Earning
                  public var eliteEarning: Double? { __data["eliteEarning"] }
                  /// extra earning
                  public var extraEarning: Double? { __data["extraEarning"] }
                  /// total earning
                  public var totalEarning: Double? { __data["totalEarning"] }
                  /// is it qualifying activity
                  public var isQualifyingActivity: Bool? { __data["isQualifyingActivity"] }
                  /// reward currency-types
                  public var currency: Currency? { __data["currency"] }

                  /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.Type_SelectionSet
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
                      IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.Type_SelectionSet.self
                    ] }

                    /// Unique language-independent identifier
                    public var code: String { __data["code"] }
                    /// In-language description
                    public var description: String? { __data["description"] }
                  }

                  /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.Property
                  ///
                  /// Parent Type: `Property`
                  public struct Property: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.Property }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("id", LoyaltyUXLGraph.ID.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.Property.self,
                      IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.Property.self
                    ] }

                    /// Unique property code
                    public var id: LoyaltyUXLGraph.ID { __data["id"] }
                    /// Essential information about the property
                    public var basicInformation: BasicInformation? { __data["basicInformation"] }
                    /// Contact information for the property
                    public var contactInformation: ContactInformation? { __data["contactInformation"] }

                    public typealias BasicInformation = Node.Property.BasicInformation

                    public typealias ContactInformation = Node.Property.ContactInformation
                  }

                  /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.Action
                  ///
                  /// Parent Type: `LoyaltyAccountAction`
                  public struct Action: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyAccountAction }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("type", Type_SelectionSet?.self),
                      .field("actionDate", LoyaltyUXLGraph.Date?.self),
                      .field("totalEarning", Double?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.Action.self
                    ] }

                    public var type: Type_SelectionSet? { __data["type"] }
                    public var actionDate: LoyaltyUXLGraph.Date? { __data["actionDate"] }
                    public var totalEarning: Double? { __data["totalEarning"] }

                    /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.Action.Type_SelectionSet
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
                        IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.Action.Type_SelectionSet.self
                      ] }

                      /// Unique language-independent identifier
                      public var code: String { __data["code"] }
                      /// In-language description
                      public var description: String? { __data["description"] }
                    }
                  }

                  /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.Partner
                  ///
                  /// Parent Type: `LoyaltyPartnerAccount`
                  public struct Partner: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyPartnerAccount }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("account", String?.self),
                      .field("type", Type_SelectionSet?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.Partner.self
                    ] }

                    public var account: String? { __data["account"] }
                    public var type: Type_SelectionSet? { __data["type"] }

                    /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.Partner.Type_SelectionSet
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
                        IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.Partner.Type_SelectionSet.self
                      ] }

                      /// Unique language-independent identifier
                      public var code: String { __data["code"] }
                      /// In-language description
                      public var description: String? { __data["description"] }
                    }
                  }

                  /// Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.Currency
                  ///
                  /// Parent Type: `Lookup`
                  public struct Currency: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("code", String.self),
                      .field("description", String?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.AccountActivity.Edge.Node.AsLoyaltyAccountActivity.Currency.self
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

          /// Customer.LoyaltyInformation.RewardsSummary
          ///
          /// Parent Type: `RewardsSummary`
          public struct RewardsSummary: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.RewardsSummary }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("monthly", [Monthly?]?.self, arguments: ["numberOfMonths": .variable("numberOfMonths")]),
              .field("yearly", [Yearly?]?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.RewardsSummary.self
            ] }

            /// balance details and summary in terms of month
            public var monthly: [Monthly?]? { __data["monthly"] }
            /// yearly summary eg: totalNights, stayNights, paidNights
            public var yearly: [Yearly?]? { __data["yearly"] }

            /// Customer.LoyaltyInformation.RewardsSummary.Monthly
            ///
            /// Parent Type: `LoyaltyMonthlyPointsBalance`
            public struct Monthly: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.LoyaltyMonthlyPointsBalance }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("startDate", LoyaltyUXLGraph.Date?.self),
                .field("endDate", LoyaltyUXLGraph.Date?.self),
                .field("pointsEarned", Double?.self),
                .field("previousPointsBalance", Double?.self),
                .field("endingPointsBalance", Double?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.RewardsSummary.Monthly.self
              ] }

              /// start date of the points
              public var startDate: LoyaltyUXLGraph.Date? { __data["startDate"] }
              /// end date of the points
              public var endDate: LoyaltyUXLGraph.Date? { __data["endDate"] }
              /// points earned in the month
              public var pointsEarned: Double? { __data["pointsEarned"] }
              /// previous balance
              public var previousPointsBalance: Double? { __data["previousPointsBalance"] }
              /// balance at the end of the month
              public var endingPointsBalance: Double? { __data["endingPointsBalance"] }
            }

            /// Customer.LoyaltyInformation.RewardsSummary.Yearly
            ///
            /// Parent Type: `RewardYearlySummary`
            public struct Yearly: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.RewardYearlySummary }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("totalNights", Int?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestAccountActivityQuery.Data.Customer.LoyaltyInformation.RewardsSummary.Yearly.self
              ] }

              /// total number of nights
              public var totalNights: Int? { __data["totalNights"] }
            }
          }
        }
      }
    }
  }

}