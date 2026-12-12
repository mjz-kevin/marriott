// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaCustomerAuthMetadataQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaCustomerAuthMetadata"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaCustomerAuthMetadata($rewardNumber: String!) { customerAuthMetadata(rewardNumber: $rewardNumber) { __typename isAccountActivated isMobileAuthEnabled } }"#
      ))

    public var rewardNumber: String

    public init(rewardNumber: String) {
      self.rewardNumber = rewardNumber
    }

    @_spi(Unsafe) public var __variables: Variables? { ["rewardNumber": rewardNumber] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("customerAuthMetadata", CustomerAuthMetadata?.self, arguments: ["rewardNumber": .variable("rewardNumber")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCustomerAuthMetadataQuery.Data.self
      ] }

      /// Customer auth metadata
      public var customerAuthMetadata: CustomerAuthMetadata? { __data["customerAuthMetadata"] }

      /// CustomerAuthMetadata
      ///
      /// Parent Type: `CustomerAuthMetadata`
      public struct CustomerAuthMetadata: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerAuthMetadata }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("isAccountActivated", Bool?.self),
          .field("isMobileAuthEnabled", Bool?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCustomerAuthMetadataQuery.Data.CustomerAuthMetadata.self
        ] }

        public var isAccountActivated: Bool? { __data["isAccountActivated"] }
        public var isMobileAuthEnabled: Bool? { __data["isMobileAuthEnabled"] }
      }
    }
  }

}