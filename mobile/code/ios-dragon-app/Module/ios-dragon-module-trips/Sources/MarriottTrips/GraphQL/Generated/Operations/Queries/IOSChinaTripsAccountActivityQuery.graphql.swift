// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsAccountActivityQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaTripsAccountActivityQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaTripsAccountActivityQuery($customerId: ID!, $sort: String!, $numberOfMonths: Int!) { customer(id: $customerId) { __typename loyaltyInformation { __typename ...iOSChinaTripsLoyaltyInformationFragment } } }"#,
        fragments: [IOSChinaTripsAccountActivityFragment.self, IOSChinaTripsLoyaltyInformationFragment.self]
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

    public struct Data: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("customer", Customer.self, arguments: ["id": .variable("customerId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsAccountActivityQuery.Data.self
      ] }

      /// Retrieve a single customer's full information by ID or from bearer token
      public var customer: Customer { __data["customer"] }

      /// Customer
      ///
      /// Parent Type: `Customer`
      public struct Customer: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Customer }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("loyaltyInformation", LoyaltyInformation?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsAccountActivityQuery.Data.Customer.self
        ] }

        /// Loyalty information
        public var loyaltyInformation: LoyaltyInformation? { __data["loyaltyInformation"] }

        /// Customer.LoyaltyInformation
        ///
        /// Parent Type: `LoyaltyInformation`
        public struct LoyaltyInformation: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.LoyaltyInformation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaTripsLoyaltyInformationFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsAccountActivityQuery.Data.Customer.LoyaltyInformation.self,
            IOSChinaTripsLoyaltyInformationFragment.self
          ] }

          /// Account Activity details
          public var accountActivity: AccountActivity? { __data["accountActivity"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsLoyaltyInformationFragment: IOSChinaTripsLoyaltyInformationFragment { _toFragment() }
          }

          public typealias AccountActivity = IOSChinaTripsLoyaltyInformationFragment.AccountActivity
        }
      }
    }
  }

}