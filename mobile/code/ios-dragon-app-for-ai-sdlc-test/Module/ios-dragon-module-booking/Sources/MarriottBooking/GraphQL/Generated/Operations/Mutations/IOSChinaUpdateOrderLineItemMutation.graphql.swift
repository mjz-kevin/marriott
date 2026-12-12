// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaUpdateOrderLineItemMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaUpdateOrderLineItemMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaUpdateOrderLineItemMutation($input: CommerceUpdateOrderLineItemInput!) { commerce { __typename order { __typename updateOrderLineItem(input: $input) { __typename ...iOSChinaCommerceOrderFragment ...iOSChinaDttResponseStatusFragment } } } }"#,
        fragments: [IOSChinaCommerceOrderFragment.self, IOSChinaDttMonetaryAmountFragment.self, IOSChinaDttResponseStatusFragment.self, IOSChinaLookupFragment.self]
      ))

    public var input: CommerceUpdateOrderLineItemInput

    public init(input: CommerceUpdateOrderLineItemInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("commerce", Commerce.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaUpdateOrderLineItemMutation.Data.self
      ] }

      /// Commerce related mutations
      public var commerce: Commerce { __data["commerce"] }

      public init(
        commerce: Commerce
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.Mutation.typename,
          "commerce": commerce._fieldData,
        ])
      }

      /// Commerce
      ///
      /// Parent Type: `CommerceMutation`
      public struct Commerce: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceMutation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("order", Order.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaUpdateOrderLineItemMutation.Data.Commerce.self
        ] }

        /// Commerce cart related mutations
        public var order: Order { __data["order"] }

        public init(
          order: Order
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceMutation.typename,
            "order": order._fieldData,
          ])
        }

        /// Commerce.Order
        ///
        /// Parent Type: `CommerceOrderMutation`
        public struct Order: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceOrderMutation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("updateOrderLineItem", UpdateOrderLineItem.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaUpdateOrderLineItemMutation.Data.Commerce.Order.self
          ] }

          /// Update an order line item
          public var updateOrderLineItem: UpdateOrderLineItem { __data["updateOrderLineItem"] }

          public init(
            updateOrderLineItem: UpdateOrderLineItem
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.CommerceOrderMutation.typename,
              "updateOrderLineItem": updateOrderLineItem._fieldData,
            ])
          }

          /// Commerce.Order.UpdateOrderLineItem
          ///
          /// Parent Type: `CommerceUpdateOrderLineItemResponse`
          public struct UpdateOrderLineItem: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.CommerceUpdateOrderLineItemResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsCommerceOrder.self),
              .inlineFragment(AsResponseStatus.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaUpdateOrderLineItemMutation.Data.Commerce.Order.UpdateOrderLineItem.self
            ] }

            public var asCommerceOrder: AsCommerceOrder? { _asInlineFragment() }
            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// Commerce.Order.UpdateOrderLineItem.AsCommerceOrder
            ///
            /// Parent Type: `CommerceOrder`
            public struct AsCommerceOrder: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaUpdateOrderLineItemMutation.Data.Commerce.Order.UpdateOrderLineItem
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceOrder }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaCommerceOrderFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaUpdateOrderLineItemMutation.Data.Commerce.Order.UpdateOrderLineItem.self,
                IOSChinaUpdateOrderLineItemMutation.Data.Commerce.Order.UpdateOrderLineItem.AsCommerceOrder.self,
                IOSChinaCommerceOrderFragment.self
              ] }

              /// Order ID
              public var id: BookingUXLGraph.ID { __data["id"] }
              /// This field shows how many times the order has been updated, starts with 1, this has to be provided in update order request, so that order can validate if modification is being done on latest data
              public var orderRevisionNumber: Int? { __data["orderRevisionNumber"] }
              /// Total pricing of order
              public var totalPricing: TotalPricing? { __data["totalPricing"] }
              /// Redemption information for a points transaction
              public var redemptionDetail: RedemptionDetail? { __data["redemptionDetail"] }
              /// Line items in the order
              public var items: [Item?]? { __data["items"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaCommerceOrderFragment: IOSChinaCommerceOrderFragment { _toFragment() }
              }

              public init(
                id: BookingUXLGraph.ID,
                orderRevisionNumber: Int? = nil,
                totalPricing: TotalPricing? = nil,
                redemptionDetail: RedemptionDetail? = nil,
                items: [Item?]? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.CommerceOrder.typename,
                  "id": id,
                  "orderRevisionNumber": orderRevisionNumber,
                  "totalPricing": totalPricing._fieldData,
                  "redemptionDetail": redemptionDetail._fieldData,
                  "items": items._fieldData,
                ])
              }

              public typealias TotalPricing = IOSChinaCommerceOrderFragment.TotalPricing

              public typealias RedemptionDetail = IOSChinaCommerceOrderFragment.RedemptionDetail

              public typealias Item = IOSChinaCommerceOrderFragment.Item
            }

            /// Commerce.Order.UpdateOrderLineItem.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: BookingUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaUpdateOrderLineItemMutation.Data.Commerce.Order.UpdateOrderLineItem
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaDttResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaUpdateOrderLineItemMutation.Data.Commerce.Order.UpdateOrderLineItem.self,
                IOSChinaUpdateOrderLineItemMutation.Data.Commerce.Order.UpdateOrderLineItem.AsResponseStatus.self,
                IOSChinaDttResponseStatusFragment.self
              ] }

              /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
              public var code: String { __data["code"] }
              /// httpStatus code like 422
              public var httpStatus: Int? { __data["httpStatus"] }
              /// Errors from MGP domain services
              public var errors: [Error_SelectionSet]? { __data["errors"] }
              /// DTT warnings
              public var warnings: [Warning]? { __data["warnings"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaDttResponseStatusFragment: IOSChinaDttResponseStatusFragment { _toFragment() }
              }

              public init(
                __typename: String,
                code: String,
                httpStatus: Int? = nil,
                errors: [Error_SelectionSet]? = nil,
                warnings: [Warning]? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": __typename,
                  "code": code,
                  "httpStatus": httpStatus,
                  "errors": errors._fieldData,
                  "warnings": warnings._fieldData,
                ])
              }

              public typealias Error_SelectionSet = IOSChinaDttResponseStatusFragment.Error_SelectionSet

              public typealias Warning = IOSChinaDttResponseStatusFragment.Warning
            }
          }
        }
      }
    }
  }

}