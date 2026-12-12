// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaGuestQRCodeQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaGuestQRCodeQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaGuestQRCodeQuery($customerId: ID!, $deviceId: String) { customer(id: $customerId) { __typename qrCode(deviceId: $deviceId) { __typename encryptedPayLoad expireDateTime frstn lstn lvlTypeId refId eliteLvl acctStat accountId dateDTM } } }"#
      ))

    public var customerId: ID
    public var deviceId: GraphQLNullable<String>

    public init(
      customerId: ID,
      deviceId: GraphQLNullable<String>
    ) {
      self.customerId = customerId
      self.deviceId = deviceId
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "customerId": customerId,
      "deviceId": deviceId
    ] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("customer", Customer.self, arguments: ["id": .variable("customerId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaGuestQRCodeQuery.Data.self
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
          .field("qrCode", QrCode?.self, arguments: ["deviceId": .variable("deviceId")]),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaGuestQRCodeQuery.Data.Customer.self
        ] }

        /// QR Code of user
        public var qrCode: QrCode? { __data["qrCode"] }

        /// Customer.QrCode
        ///
        /// Parent Type: `AccountQrCode`
        public struct QrCode: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.AccountQrCode }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("encryptedPayLoad", String?.self),
            .field("expireDateTime", LoyaltyUXLGraph.DateTime?.self),
            .field("frstn", String?.self),
            .field("lstn", String?.self),
            .field("lvlTypeId", String?.self),
            .field("refId", String?.self),
            .field("eliteLvl", String?.self),
            .field("acctStat", String?.self),
            .field("accountId", String?.self),
            .field("dateDTM", LoyaltyUXLGraph.DateTime?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestQRCodeQuery.Data.Customer.QrCode.self
          ] }

          /// Encrypted Payload
          public var encryptedPayLoad: String? { __data["encryptedPayLoad"] }
          /// Expire Date & Time
          public var expireDateTime: LoyaltyUXLGraph.DateTime? { __data["expireDateTime"] }
          /// First name of Customer
          public var frstn: String? { __data["frstn"] }
          /// Last name of Customer
          public var lstn: String? { __data["lstn"] }
          /// Rewards Level Type of Customer
          public var lvlTypeId: String? { __data["lvlTypeId"] }
          /// Reference Id
          public var refId: String? { __data["refId"] }
          /// Elite level of Customer
          public var eliteLvl: String? { __data["eliteLvl"] }
          /// Account status of the customer
          public var acctStat: String? { __data["acctStat"] }
          /// Account Id/Rewards Number of the customer
          public var accountId: String? { __data["accountId"] }
          /// Current date & time
          public var dateDTM: LoyaltyUXLGraph.DateTime? { __data["dateDTM"] }
        }
      }
    }
  }

}