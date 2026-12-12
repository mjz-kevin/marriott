// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaTripQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaTripQuery($input: CommerceOrderByConfirmationNumberInput!, $guestDeviceId: String, $stayRequestedBy: String, $hotelRoomPhotoGalleryLimit: Int! = 5, $propertyRoomTypePhotoGalleryLimit: Int = 5, $includeAddOns: Boolean! = false, $includeAwards: Boolean! = false, $includeCheckIn: Boolean! = false, $includeCheckOut: Boolean! = false, $includeCurrency: Boolean! = false, $includeDigitalKey: Boolean! = false, $includeDigitalRoom: Boolean! = false, $includeEligibilityInfo: Boolean! = false, $includeGuestInfo: Boolean! = false, $includeHotel: Boolean! = false, $includeHotelOperations: Boolean! = false, $includeHousekeeping: Boolean! = false, $includeParking: Boolean! = false, $includePaymentMethod: Boolean! = false, $includePricing: Boolean! = false, $includeProductType: Boolean! = false, $includeServices: Boolean! = false, $includeSleepingRoomSegment: Boolean! = false, $includeStay: Boolean! = false, $includeStayStatus: Boolean! = false) { commerce { __typename order { __typename orderByConfirmationNumber(input: $input) { __typename ... on CommerceOrder { ...iOSChinaTripsCommerceOrderFragment } ... on ResponseError { ...iOSChinaTripsResponseErrorFragment } } } } }"#,
        fragments: [IOSChinaHotelRoomTimeOffsetFragment.self, IOSChinaTripsCommerceGuestAddressFragment.self, IOSChinaTripsCommerceGuestAddressLocalFragment.self, IOSChinaTripsCommerceGuestCountFragment.self, IOSChinaTripsCommerceGuestInfoFragment.self, IOSChinaTripsCommerceOrderAddOnFragment.self, IOSChinaTripsCommerceOrderAddOnsFragment.self, IOSChinaTripsCommerceOrderFragment.self, IOSChinaTripsCommerceOrderGuestListFragment.self, IOSChinaTripsCommerceOrderItemBasicInformationFragment.self, IOSChinaTripsCommerceOrderItemFragment.self, IOSChinaTripsCommerceOrderItemNuaInformationFragment.self, IOSChinaTripsCommerceOrderItemPaymentMethodFragment.self, IOSChinaTripsCommerceOrderItemPricingFragment.self, IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.self, IOSChinaTripsCommerceOrderItemProductHotelOpsKeyFragment.self, IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.self, IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.self, IOSChinaTripsCommerceOrderItemTotalPricingFragment.self, IOSChinaTripsCommerceOrderPricingFragment.self, IOSChinaTripsCommerceOrderProductHotelRoomBasicInformationFragment.self, IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.self, IOSChinaTripsCommerceOrderProductHotelRoomRateFragment.self, IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.self, IOSChinaTripsCommerceOrderProductHrrdRateFragment.self, IOSChinaTripsCommerceOrderTotalPricingFragment.self, IOSChinaTripsCommercePaymentCreditCardExpirationDateFragment.self, IOSChinaTripsCommercePaymentCreditCardFragment.self, IOSChinaTripsCommerceProductImageConnectionFragment.self, IOSChinaTripsCommerceProductImageFragment.self, IOSChinaTripsCommerceTaxAndFeeDetailFragment.self, IOSChinaTripsGuestInfoFragment.self, IOSChinaTripsHotelBasicInformationFragment.self, IOSChinaTripsHotelFragment.self, IOSChinaTripsHotelOpsActiveStayServiceRequestFragment.self, IOSChinaTripsHotelOpsCheckInFragment.self, IOSChinaTripsHotelOpsCheckOutFragment.self, IOSChinaTripsHotelOpsCurrencyOptionFragment.self, IOSChinaTripsHotelOpsDigitalKeyDetailFragment.self, IOSChinaTripsHotelOpsDigitalKeyFragment.self, IOSChinaTripsHotelOpsDigitalKeyInfoFragment.self, IOSChinaTripsHotelOpsDigitalRoomFragment.self, IOSChinaTripsHotelOpsEligibilityInfoFragment.self, IOSChinaTripsHotelOpsHouseKeepingFragment.self, IOSChinaTripsHotelOpsParkingOptionFragment.self, IOSChinaTripsHotelOpsServiceFragment.self, IOSChinaTripsHotelOpsSharedDigitalKeyFragment.self, IOSChinaTripsHotelOpsStayCheckInFragment.self, IOSChinaTripsHotelOpsStayCheckOutFragment.self, IOSChinaTripsHotelOpsStayCurrencyFragment.self, IOSChinaTripsHotelOpsStayDigitalKeyFragment.self, IOSChinaTripsHotelOpsStayDigitalRoomFragment.self, IOSChinaTripsHotelOpsStayEligibilityInfoFragment.self, IOSChinaTripsHotelOpsStayFragment.self, IOSChinaTripsHotelOpsStayGuestServicesFragment.self, IOSChinaTripsHotelOpsStayHousekeepingFragment.self, IOSChinaTripsHotelOpsStayParkingFragment.self, IOSChinaTripsHotelOpsStayStatusFragment.self, IOSChinaTripsHotelRoomRuleFragment.self, IOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment.self, IOSChinaTripsHotelRoomTermsAndConditionsFragment.self, IOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment.self, IOSChinaTripsIdValueFragment.self, IOSChinaTripsImageRenditionFragment.self, IOSChinaTripsLookupFragment.self, IOSChinaTripsMonetaryAmountFragment.self, IOSChinaTripsNUAPropertyRoomTypeFragment.self, IOSChinaTripsProductImageFragment.self, IOSChinaTripsRateAmountCashAndPointsFragment.self, IOSChinaTripsRateAmountCashFragment.self, IOSChinaTripsRateAmountPointsFragment.self, IOSChinaTripsResponseErrorFragment.self, IOSChinaTripsResponseStatusErrorFragment.self, IOSChinaTripsResponseStatusWarningFragment.self]
      ))

    public var input: CommerceOrderByConfirmationNumberInput
    public var guestDeviceId: GraphQLNullable<String>
    public var stayRequestedBy: GraphQLNullable<String>
    public var hotelRoomPhotoGalleryLimit: Int32
    public var propertyRoomTypePhotoGalleryLimit: GraphQLNullable<Int32>
    public var includeAddOns: Bool
    public var includeAwards: Bool
    public var includeCheckIn: Bool
    public var includeCheckOut: Bool
    public var includeCurrency: Bool
    public var includeDigitalKey: Bool
    public var includeDigitalRoom: Bool
    public var includeEligibilityInfo: Bool
    public var includeGuestInfo: Bool
    public var includeHotel: Bool
    public var includeHotelOperations: Bool
    public var includeHousekeeping: Bool
    public var includeParking: Bool
    public var includePaymentMethod: Bool
    public var includePricing: Bool
    public var includeProductType: Bool
    public var includeServices: Bool
    public var includeSleepingRoomSegment: Bool
    public var includeStay: Bool
    public var includeStayStatus: Bool

    public init(
      input: CommerceOrderByConfirmationNumberInput,
      guestDeviceId: GraphQLNullable<String>,
      stayRequestedBy: GraphQLNullable<String>,
      hotelRoomPhotoGalleryLimit: Int32 = 5,
      propertyRoomTypePhotoGalleryLimit: GraphQLNullable<Int32> = 5,
      includeAddOns: Bool = false,
      includeAwards: Bool = false,
      includeCheckIn: Bool = false,
      includeCheckOut: Bool = false,
      includeCurrency: Bool = false,
      includeDigitalKey: Bool = false,
      includeDigitalRoom: Bool = false,
      includeEligibilityInfo: Bool = false,
      includeGuestInfo: Bool = false,
      includeHotel: Bool = false,
      includeHotelOperations: Bool = false,
      includeHousekeeping: Bool = false,
      includeParking: Bool = false,
      includePaymentMethod: Bool = false,
      includePricing: Bool = false,
      includeProductType: Bool = false,
      includeServices: Bool = false,
      includeSleepingRoomSegment: Bool = false,
      includeStay: Bool = false,
      includeStayStatus: Bool = false
    ) {
      self.input = input
      self.guestDeviceId = guestDeviceId
      self.stayRequestedBy = stayRequestedBy
      self.hotelRoomPhotoGalleryLimit = hotelRoomPhotoGalleryLimit
      self.propertyRoomTypePhotoGalleryLimit = propertyRoomTypePhotoGalleryLimit
      self.includeAddOns = includeAddOns
      self.includeAwards = includeAwards
      self.includeCheckIn = includeCheckIn
      self.includeCheckOut = includeCheckOut
      self.includeCurrency = includeCurrency
      self.includeDigitalKey = includeDigitalKey
      self.includeDigitalRoom = includeDigitalRoom
      self.includeEligibilityInfo = includeEligibilityInfo
      self.includeGuestInfo = includeGuestInfo
      self.includeHotel = includeHotel
      self.includeHotelOperations = includeHotelOperations
      self.includeHousekeeping = includeHousekeeping
      self.includeParking = includeParking
      self.includePaymentMethod = includePaymentMethod
      self.includePricing = includePricing
      self.includeProductType = includeProductType
      self.includeServices = includeServices
      self.includeSleepingRoomSegment = includeSleepingRoomSegment
      self.includeStay = includeStay
      self.includeStayStatus = includeStayStatus
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "input": input,
      "guestDeviceId": guestDeviceId,
      "stayRequestedBy": stayRequestedBy,
      "hotelRoomPhotoGalleryLimit": hotelRoomPhotoGalleryLimit,
      "propertyRoomTypePhotoGalleryLimit": propertyRoomTypePhotoGalleryLimit,
      "includeAddOns": includeAddOns,
      "includeAwards": includeAwards,
      "includeCheckIn": includeCheckIn,
      "includeCheckOut": includeCheckOut,
      "includeCurrency": includeCurrency,
      "includeDigitalKey": includeDigitalKey,
      "includeDigitalRoom": includeDigitalRoom,
      "includeEligibilityInfo": includeEligibilityInfo,
      "includeGuestInfo": includeGuestInfo,
      "includeHotel": includeHotel,
      "includeHotelOperations": includeHotelOperations,
      "includeHousekeeping": includeHousekeeping,
      "includeParking": includeParking,
      "includePaymentMethod": includePaymentMethod,
      "includePricing": includePricing,
      "includeProductType": includeProductType,
      "includeServices": includeServices,
      "includeSleepingRoomSegment": includeSleepingRoomSegment,
      "includeStay": includeStay,
      "includeStayStatus": includeStayStatus
    ] }

    public struct Data: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("commerce", Commerce.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripQuery.Data.self
      ] }

      /// Commerce related queries
      public var commerce: Commerce { __data["commerce"] }

      /// Commerce
      ///
      /// Parent Type: `CommerceQuery`
      public struct Commerce: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceQuery }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("order", Order.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripQuery.Data.Commerce.self
        ] }

        /// Commerce order related queries
        public var order: Order { __data["order"] }

        /// Commerce.Order
        ///
        /// Parent Type: `CommerceOrderQuery`
        public struct Order: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderQuery }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("orderByConfirmationNumber", OrderByConfirmationNumber?.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripQuery.Data.Commerce.Order.self
          ] }

          /// Retrieve an order by confirmation number
          public var orderByConfirmationNumber: OrderByConfirmationNumber? { __data["orderByConfirmationNumber"] }

          /// Commerce.Order.OrderByConfirmationNumber
          ///
          /// Parent Type: `CommerceOrderByConfirmationNumberResponse`
          public struct OrderByConfirmationNumber: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.CommerceOrderByConfirmationNumberResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsCommerceOrder.self),
              .inlineFragment(AsResponseError.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripQuery.Data.Commerce.Order.OrderByConfirmationNumber.self
            ] }

            public var asCommerceOrder: AsCommerceOrder? { _asInlineFragment() }
            public var asResponseError: AsResponseError? { _asInlineFragment() }

            /// Commerce.Order.OrderByConfirmationNumber.AsCommerceOrder
            ///
            /// Parent Type: `CommerceOrder`
            public struct AsCommerceOrder: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripQuery.Data.Commerce.Order.OrderByConfirmationNumber
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrder }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaTripsCommerceOrderFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripQuery.Data.Commerce.Order.OrderByConfirmationNumber.self,
                IOSChinaTripQuery.Data.Commerce.Order.OrderByConfirmationNumber.AsCommerceOrder.self,
                IOSChinaTripsCommerceOrderFragment.self
              ] }

              /// Order ID
              public var id: TripsUXLGraph.ID { __data["id"] }
              /// Identifier of the cart associated with this order
              public var cartId: TripsUXLGraph.ID? { __data["cartId"] }
              /// Line items in the order
              public var items: [Item?]? { __data["items"] }
              /// Property gmtOffset for Amex fraud check
              public var gmtOffset: String? { __data["gmtOffset"] }
              /// Nickname for this order
              public var name: String? { __data["name"] }
              /// This field shows how many times the order has been updated, starts with 1, this has to be provided in update order request, so that order can validate if modification is being done on latest data
              public var orderRevisionNumber: Int? { __data["orderRevisionNumber"] }
              /// Status of the order
              public var status: GraphQLEnum<TripsUXLGraph.CommerceOrderStatus>? { __data["status"] }
              /// Total number of room line items that do not have a 'Cancelled' status (e.g., Active, Fulfilled)
              public var numberOfRooms: Int? { __data["numberOfRooms"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceOrderFragment: IOSChinaTripsCommerceOrderFragment { _toFragment() }
              }

              public typealias Item = IOSChinaTripsCommerceOrderFragment.Item
            }

            /// Commerce.Order.OrderByConfirmationNumber.AsResponseError
            ///
            /// Parent Type: `ResponseError`
            public struct AsResponseError: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripQuery.Data.Commerce.Order.OrderByConfirmationNumber
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ResponseError }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaTripsResponseErrorFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripQuery.Data.Commerce.Order.OrderByConfirmationNumber.self,
                IOSChinaTripQuery.Data.Commerce.Order.OrderByConfirmationNumber.AsResponseError.self,
                IOSChinaTripsResponseErrorFragment.self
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

                public var iOSChinaTripsResponseErrorFragment: IOSChinaTripsResponseErrorFragment { _toFragment() }
              }

              public typealias Error_SelectionSet = IOSChinaTripsResponseErrorFragment.Error_SelectionSet

              public typealias Warning = IOSChinaTripsResponseErrorFragment.Warning
            }
          }
        }
      }
    }
  }

}