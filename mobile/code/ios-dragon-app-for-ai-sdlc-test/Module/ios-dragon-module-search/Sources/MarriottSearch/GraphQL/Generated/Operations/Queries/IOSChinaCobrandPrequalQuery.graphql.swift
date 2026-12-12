// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension ShopUXLGraph {
  struct IOSChinaCobrandPrequalQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaCobrandPrequalQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaCobrandPrequalQuery($id: ID!, $input: PrequalInput!) { customer(id: $id) { __typename coBrand { __typename prequal(input: $input) { __typename modelOutputs { __typename parameter parameterValue } offerIdentifier placementGroup prequalMessageCode offers { __typename acquisitionSourceCode } firmOfferOfCreditComplete } } } }"#
      ))

    public var id: ID
    public var input: PrequalInput

    public init(
      id: ID,
      input: PrequalInput
    ) {
      self.id = id
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "id": id,
      "input": input
    ] }

    public struct Data: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("customer", Customer.self, arguments: ["id": .variable("id")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCobrandPrequalQuery.Data.self
      ] }

      /// Retrieve a single customer's full information by ID or from bearer token
      public var customer: Customer { __data["customer"] }

      public init(
        customer: Customer
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.Query.typename,
          "customer": customer._fieldData,
        ])
      }

      /// Customer
      ///
      /// Parent Type: `Customer`
      public struct Customer: ShopUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.Customer }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("coBrand", CoBrand.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCobrandPrequalQuery.Data.Customer.self
        ] }

        /// CoBrand information associated to this customer, providing relevant third-party credit card offers
        public var coBrand: CoBrand { __data["coBrand"] }

        public init(
          coBrand: CoBrand
        ) {
          self.init(unsafelyWithData: [
            "__typename": ShopUXLGraph.Objects.Customer.typename,
            "coBrand": coBrand._fieldData,
          ])
        }

        /// Customer.CoBrand
        ///
        /// Parent Type: `CoBrand`
        public struct CoBrand: ShopUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.CoBrand }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("prequal", Prequal?.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCobrandPrequalQuery.Data.Customer.CoBrand.self
          ] }

          /// Checks if the logged in customer is prequalified for offers from Chase, depending on user's preferences and consent
          public var prequal: Prequal? { __data["prequal"] }

          public init(
            prequal: Prequal? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": ShopUXLGraph.Objects.CoBrand.typename,
              "prequal": prequal._fieldData,
            ])
          }

          /// Customer.CoBrand.Prequal
          ///
          /// Parent Type: `Prequal`
          public struct Prequal: ShopUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.Prequal }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("modelOutputs", [ModelOutput?]?.self),
              .field("offerIdentifier", String?.self),
              .field("placementGroup", String?.self),
              .field("prequalMessageCode", String?.self),
              .field("offers", [Offer?]?.self),
              .field("firmOfferOfCreditComplete", Bool?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaCobrandPrequalQuery.Data.Customer.CoBrand.Prequal.self
            ] }

            /// List of parameter and it's values
            public var modelOutputs: [ModelOutput?]? { __data["modelOutputs"] }
            /// The offer identifier
            public var offerIdentifier: String? { __data["offerIdentifier"] }
            /// The placement group
            public var placementGroup: String? { __data["placementGroup"] }
            /// Message code when user is not prequalified
            public var prequalMessageCode: String? { __data["prequalMessageCode"] }
            /// List of offers
            public var offers: [Offer?]? { __data["offers"] }
            /// Whether an ad has been displayed to the user within the last 30 days. If relevant, call the FOC API when this returns false.
            public var firmOfferOfCreditComplete: Bool? { __data["firmOfferOfCreditComplete"] }

            public init(
              modelOutputs: [ModelOutput?]? = nil,
              offerIdentifier: String? = nil,
              placementGroup: String? = nil,
              prequalMessageCode: String? = nil,
              offers: [Offer?]? = nil,
              firmOfferOfCreditComplete: Bool? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": ShopUXLGraph.Objects.Prequal.typename,
                "modelOutputs": modelOutputs._fieldData,
                "offerIdentifier": offerIdentifier,
                "placementGroup": placementGroup,
                "prequalMessageCode": prequalMessageCode,
                "offers": offers._fieldData,
                "firmOfferOfCreditComplete": firmOfferOfCreditComplete,
              ])
            }

            /// Customer.CoBrand.Prequal.ModelOutput
            ///
            /// Parent Type: `ModelOutputs`
            public struct ModelOutput: ShopUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.ModelOutputs }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("parameter", String?.self),
                .field("parameterValue", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaCobrandPrequalQuery.Data.Customer.CoBrand.Prequal.ModelOutput.self
              ] }

              public var parameter: String? { __data["parameter"] }
              public var parameterValue: String? { __data["parameterValue"] }

              public init(
                parameter: String? = nil,
                parameterValue: String? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": ShopUXLGraph.Objects.ModelOutputs.typename,
                  "parameter": parameter,
                  "parameterValue": parameterValue,
                ])
              }
            }

            /// Customer.CoBrand.Prequal.Offer
            ///
            /// Parent Type: `OffersChase`
            public struct Offer: ShopUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.OffersChase }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("acquisitionSourceCode", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaCobrandPrequalQuery.Data.Customer.CoBrand.Prequal.Offer.self
              ] }

              /// Acquisition Source Code
              public var acquisitionSourceCode: String? { __data["acquisitionSourceCode"] }

              public init(
                acquisitionSourceCode: String? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": ShopUXLGraph.Objects.OffersChase.typename,
                  "acquisitionSourceCode": acquisitionSourceCode,
                ])
              }
            }
          }
        }
      }
    }
  }

}