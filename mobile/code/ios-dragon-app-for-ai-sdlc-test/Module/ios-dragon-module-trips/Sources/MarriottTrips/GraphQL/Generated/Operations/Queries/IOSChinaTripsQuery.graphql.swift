// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaTripsQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaTripsQuery($customerId: ID!, $statuses: [CommerceOrderSearchStatusInput!], $limit: Int, $offset: Int, $sortBy: CommerceOrderByStatusSortOrder, $filter: CommerceOrderByStatusFilterInput, $guestDeviceId: String, $stayRequestedBy: String, $hotelRoomPhotoGalleryLimit: Int! = 5, $propertyRoomTypePhotoGalleryLimit: Int = 5, $includeAddOns: Boolean! = false, $includeAwards: Boolean! = false, $includeCheckIn: Boolean! = false, $includeCheckOut: Boolean! = false, $includeCurrency: Boolean! = false, $includeDigitalKey: Boolean! = false, $includeDigitalRoom: Boolean! = false, $includeEligibilityInfo: Boolean! = false, $includeGuestInfo: Boolean! = false, $includeHotel: Boolean! = false, $includeHotelOperations: Boolean! = false, $includeHousekeeping: Boolean! = false, $includeParking: Boolean! = false, $includePaymentMethod: Boolean! = false, $includePricing: Boolean! = false, $includeProductType: Boolean! = false, $includeServices: Boolean! = false, $includeSleepingRoomSegment: Boolean! = false, $includeStay: Boolean! = false, $includeStayStatus: Boolean! = false) { customer(id: $customerId) { __typename ordersByStatus( statuses: $statuses limit: $limit offset: $offset sortBy: $sortBy filter: $filter ) { __typename ... on CommerceOrderConnection { ...iOSChinaTripsCommerceOrderConnectionFragment } ... on ResponseError { ...iOSChinaTripsResponseErrorFragment } } } }"#,
        fragments: [IOSChinaHotelRoomTimeOffsetFragment.self, IOSChinaTripsCommerceGuestAddressFragment.self, IOSChinaTripsCommerceGuestAddressLocalFragment.self, IOSChinaTripsCommerceGuestCountFragment.self, IOSChinaTripsCommerceGuestInfoFragment.self, IOSChinaTripsCommerceOrderAddOnFragment.self, IOSChinaTripsCommerceOrderAddOnsFragment.self, IOSChinaTripsCommerceOrderConnectionFragment.self, IOSChinaTripsCommerceOrderFragment.self, IOSChinaTripsCommerceOrderGuestListFragment.self, IOSChinaTripsCommerceOrderItemBasicInformationFragment.self, IOSChinaTripsCommerceOrderItemFragment.self, IOSChinaTripsCommerceOrderItemNuaInformationFragment.self, IOSChinaTripsCommerceOrderItemPaymentMethodFragment.self, IOSChinaTripsCommerceOrderItemPricingFragment.self, IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.self, IOSChinaTripsCommerceOrderItemProductHotelOpsKeyFragment.self, IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.self, IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.self, IOSChinaTripsCommerceOrderItemTotalPricingFragment.self, IOSChinaTripsCommerceOrderPricingFragment.self, IOSChinaTripsCommerceOrderProductHotelRoomBasicInformationFragment.self, IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.self, IOSChinaTripsCommerceOrderProductHotelRoomRateFragment.self, IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.self, IOSChinaTripsCommerceOrderProductHrrdRateFragment.self, IOSChinaTripsCommerceOrderTotalPricingFragment.self, IOSChinaTripsCommercePaymentCreditCardExpirationDateFragment.self, IOSChinaTripsCommercePaymentCreditCardFragment.self, IOSChinaTripsCommerceProductImageConnectionFragment.self, IOSChinaTripsCommerceProductImageFragment.self, IOSChinaTripsCommerceTaxAndFeeDetailFragment.self, IOSChinaTripsGuestInfoFragment.self, IOSChinaTripsHotelBasicInformationFragment.self, IOSChinaTripsHotelFragment.self, IOSChinaTripsHotelOpsActiveStayServiceRequestFragment.self, IOSChinaTripsHotelOpsCheckInFragment.self, IOSChinaTripsHotelOpsCheckOutFragment.self, IOSChinaTripsHotelOpsCurrencyOptionFragment.self, IOSChinaTripsHotelOpsDigitalKeyDetailFragment.self, IOSChinaTripsHotelOpsDigitalKeyFragment.self, IOSChinaTripsHotelOpsDigitalKeyInfoFragment.self, IOSChinaTripsHotelOpsDigitalRoomFragment.self, IOSChinaTripsHotelOpsEligibilityInfoFragment.self, IOSChinaTripsHotelOpsHouseKeepingFragment.self, IOSChinaTripsHotelOpsParkingOptionFragment.self, IOSChinaTripsHotelOpsServiceFragment.self, IOSChinaTripsHotelOpsSharedDigitalKeyFragment.self, IOSChinaTripsHotelOpsStayCheckInFragment.self, IOSChinaTripsHotelOpsStayCheckOutFragment.self, IOSChinaTripsHotelOpsStayCurrencyFragment.self, IOSChinaTripsHotelOpsStayDigitalKeyFragment.self, IOSChinaTripsHotelOpsStayDigitalRoomFragment.self, IOSChinaTripsHotelOpsStayEligibilityInfoFragment.self, IOSChinaTripsHotelOpsStayFragment.self, IOSChinaTripsHotelOpsStayGuestServicesFragment.self, IOSChinaTripsHotelOpsStayHousekeepingFragment.self, IOSChinaTripsHotelOpsStayParkingFragment.self, IOSChinaTripsHotelOpsStayStatusFragment.self, IOSChinaTripsHotelRoomRuleFragment.self, IOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment.self, IOSChinaTripsHotelRoomTermsAndConditionsFragment.self, IOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment.self, IOSChinaTripsIdValueFragment.self, IOSChinaTripsImageRenditionFragment.self, IOSChinaTripsLookupFragment.self, IOSChinaTripsMonetaryAmountFragment.self, IOSChinaTripsNUAPropertyRoomTypeFragment.self, IOSChinaTripsPageInfoFragment.self, IOSChinaTripsProductImageFragment.self, IOSChinaTripsRateAmountCashAndPointsFragment.self, IOSChinaTripsRateAmountCashFragment.self, IOSChinaTripsRateAmountPointsFragment.self, IOSChinaTripsResponseErrorFragment.self, IOSChinaTripsResponseStatusErrorFragment.self, IOSChinaTripsResponseStatusWarningFragment.self]
      ))

    public var customerId: ID
    public var statuses: GraphQLNullable<[GraphQLEnum<CommerceOrderSearchStatusInput>]>
    public var limit: GraphQLNullable<Int32>
    public var offset: GraphQLNullable<Int32>
    public var sortBy: GraphQLNullable<CommerceOrderByStatusSortOrder>
    public var filter: GraphQLNullable<CommerceOrderByStatusFilterInput>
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
      customerId: ID,
      statuses: GraphQLNullable<[GraphQLEnum<CommerceOrderSearchStatusInput>]>,
      limit: GraphQLNullable<Int32>,
      offset: GraphQLNullable<Int32>,
      sortBy: GraphQLNullable<CommerceOrderByStatusSortOrder>,
      filter: GraphQLNullable<CommerceOrderByStatusFilterInput>,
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
      self.customerId = customerId
      self.statuses = statuses
      self.limit = limit
      self.offset = offset
      self.sortBy = sortBy
      self.filter = filter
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
      "customerId": customerId,
      "statuses": statuses,
      "limit": limit,
      "offset": offset,
      "sortBy": sortBy,
      "filter": filter,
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
        .field("customer", Customer.self, arguments: ["id": .variable("customerId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsQuery.Data.self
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
          .field("ordersByStatus", OrdersByStatus?.self, arguments: [
            "statuses": .variable("statuses"),
            "limit": .variable("limit"),
            "offset": .variable("offset"),
            "sortBy": .variable("sortBy"),
            "filter": .variable("filter")
          ]),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsQuery.Data.Customer.self
        ] }

        /// Orders (trips) associated with this customer
        public var ordersByStatus: OrdersByStatus? { __data["ordersByStatus"] }

        /// Customer.OrdersByStatus
        ///
        /// Parent Type: `CustomerOrdersByStatusResponse`
        public struct OrdersByStatus: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.CustomerOrdersByStatusResponse }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsCommerceOrderConnection.self),
            .inlineFragment(AsResponseError.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsQuery.Data.Customer.OrdersByStatus.self
          ] }

          public var asCommerceOrderConnection: AsCommerceOrderConnection? { _asInlineFragment() }
          public var asResponseError: AsResponseError? { _asInlineFragment() }

          /// Customer.OrdersByStatus.AsCommerceOrderConnection
          ///
          /// Parent Type: `CommerceOrderConnection`
          public struct AsCommerceOrderConnection: TripsUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaTripsQuery.Data.Customer.OrdersByStatus
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderConnection }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaTripsCommerceOrderConnectionFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsQuery.Data.Customer.OrdersByStatus.self,
              IOSChinaTripsQuery.Data.Customer.OrdersByStatus.AsCommerceOrderConnection.self,
              IOSChinaTripsCommerceOrderConnectionFragment.self
            ] }

            /// Commerce order edge
            public var edges: [Edge?] { __data["edges"] }
            /// Pagination information
            public var pageInfo: PageInfo? { __data["pageInfo"] }
            /// Total number of orders found
            public var total: Int? { __data["total"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaTripsCommerceOrderConnectionFragment: IOSChinaTripsCommerceOrderConnectionFragment { _toFragment() }
            }

            public typealias Edge = IOSChinaTripsCommerceOrderConnectionFragment.Edge

            public typealias PageInfo = IOSChinaTripsCommerceOrderConnectionFragment.PageInfo
          }

          /// Customer.OrdersByStatus.AsResponseError
          ///
          /// Parent Type: `ResponseError`
          public struct AsResponseError: TripsUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaTripsQuery.Data.Customer.OrdersByStatus
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ResponseError }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaTripsResponseErrorFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsQuery.Data.Customer.OrdersByStatus.self,
              IOSChinaTripsQuery.Data.Customer.OrdersByStatus.AsResponseError.self,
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