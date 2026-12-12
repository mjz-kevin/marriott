// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension ShopUXLGraph {
  struct IOSChinaCobrandFOCMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaCobrandFOCMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaCobrandFOCMutation($id: ID!, $offerId: String!) { coBrandFirmOfferOfCredit(customerId: $id, offerId: $offerId) { __typename offersIdentifier } }"#
      ))

    public var id: ID
    public var offerId: String

    public init(
      id: ID,
      offerId: String
    ) {
      self.id = id
      self.offerId = offerId
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "id": id,
      "offerId": offerId
    ] }

    public struct Data: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("coBrandFirmOfferOfCredit", CoBrandFirmOfferOfCredit?.self, arguments: [
          "customerId": .variable("id"),
          "offerId": .variable("offerId")
        ]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCobrandFOCMutation.Data.self
      ] }

      /// To make a confirmation call to chase for the offer delivery, Firm Offer of Credit (FOC)
      public var coBrandFirmOfferOfCredit: CoBrandFirmOfferOfCredit? { __data["coBrandFirmOfferOfCredit"] }

      public init(
        coBrandFirmOfferOfCredit: CoBrandFirmOfferOfCredit? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.Mutation.typename,
          "coBrandFirmOfferOfCredit": coBrandFirmOfferOfCredit._fieldData,
        ])
      }

      /// CoBrandFirmOfferOfCredit
      ///
      /// Parent Type: `CoBrandFirmOfferOfCredit`
      public struct CoBrandFirmOfferOfCredit: ShopUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.CoBrandFirmOfferOfCredit }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("offersIdentifier", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCobrandFOCMutation.Data.CoBrandFirmOfferOfCredit.self
        ] }

        /// Offer identifier
        public var offersIdentifier: String? { __data["offersIdentifier"] }

        public init(
          offersIdentifier: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": ShopUXLGraph.Objects.CoBrandFirmOfferOfCredit.typename,
            "offersIdentifier": offersIdentifier,
          ])
        }
      }
    }
  }

}