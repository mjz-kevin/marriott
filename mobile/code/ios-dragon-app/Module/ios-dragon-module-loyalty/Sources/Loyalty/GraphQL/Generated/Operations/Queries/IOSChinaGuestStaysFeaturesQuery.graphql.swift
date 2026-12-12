// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaGuestStaysFeaturesQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaGuestStaysFeaturesQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaGuestStaysFeaturesQuery($customerId: ID!) { customer(id: $customerId) { __typename ...iOSChinaCustomerSummaryForFeaturesFragment } }"#,
        fragments: [IOSChinaCustomerSummaryForFeaturesFragment.self]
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
        IOSChinaGuestStaysFeaturesQuery.Data.self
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
          .fragment(IOSChinaCustomerSummaryForFeaturesFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaGuestStaysFeaturesQuery.Data.Customer.self,
          IOSChinaCustomerSummaryForFeaturesFragment.self
        ] }

        /// Alternate customer id
        public var id: LoyaltyUXLGraph.ID? { __data["id"] }
        /// a comma-delimited list of groups. If one or more group(s) are present, only the attributes in these groups will be returned. If there is only one group, and defined incorrectly, an error response will be returned. If a group(s) is not defined correctly, and there is no individual attribute defined, 207 will be returned.
        public var featuresByGroup: FeaturesByGroup? { __data["featuresByGroup"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaCustomerSummaryForFeaturesFragment: IOSChinaCustomerSummaryForFeaturesFragment { _toFragment() }
        }

        public typealias FeaturesByGroup = IOSChinaCustomerSummaryForFeaturesFragment.FeaturesByGroup
      }
    }
  }

}