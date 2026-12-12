// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsAddOrderToProfileMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaTripsAddOrderToProfileMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaTripsAddOrderToProfileMutation($commerceInput: CommerceAddOrderToProfileInput!, $guestDeviceId: String = null, $stayRequestedBy: String = null, $hotelRoomPhotoGalleryLimit: Int! = 0, $propertyRoomTypePhotoGalleryLimit: Int = 0, $includeAddOns: Boolean! = false, $includeAwards: Boolean! = false, $includeCheckIn: Boolean! = false, $includeCheckOut: Boolean! = false, $includeCurrency: Boolean! = false, $includeDigitalKey: Boolean! = false, $includeDigitalRoom: Boolean! = false, $includeEligibilityInfo: Boolean! = false, $includeGuestInfo: Boolean! = false, $includeHotel: Boolean! = false, $includeHotelOperations: Boolean! = false, $includeHousekeeping: Boolean! = false, $includeParking: Boolean! = false, $includePaymentMethod: Boolean! = false, $includePricing: Boolean! = false, $includeProductType: Boolean! = false, $includeServices: Boolean! = false, $includeSleepingRoomSegment: Boolean! = false, $includeStay: Boolean! = false, $includeStayStatus: Boolean! = false) { commerce { __typename order { __typename addOrderToProfile(input: $commerceInput) { __typename ... on CommerceOrder { ...iOSChinaTripsCommerceOrderFragment } ... on ResponseStatus { ...iOSChinaTripsResponseStatusFragment } } } } }"#,
        fragments: [IOSChinaHotelRoomTimeOffsetFragment.self, IOSChinaTripsCommerceGuestAddressFragment.self, IOSChinaTripsCommerceGuestAddressLocalFragment.self, IOSChinaTripsCommerceGuestCountFragment.self, IOSChinaTripsCommerceGuestInfoFragment.self, IOSChinaTripsCommerceOrderAddOnFragment.self, IOSChinaTripsCommerceOrderAddOnsFragment.self, IOSChinaTripsCommerceOrderFragment.self, IOSChinaTripsCommerceOrderGuestListFragment.self, IOSChinaTripsCommerceOrderItemBasicInformationFragment.self, IOSChinaTripsCommerceOrderItemFragment.self, IOSChinaTripsCommerceOrderItemNuaInformationFragment.self, IOSChinaTripsCommerceOrderItemPaymentMethodFragment.self, IOSChinaTripsCommerceOrderItemPricingFragment.self, IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.self, IOSChinaTripsCommerceOrderItemProductHotelOpsKeyFragment.self, IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.self, IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.self, IOSChinaTripsCommerceOrderItemTotalPricingFragment.self, IOSChinaTripsCommerceOrderPricingFragment.self, IOSChinaTripsCommerceOrderProductHotelRoomBasicInformationFragment.self, IOSChinaTripsCommerceOrderProductHotelRoomRateDetailsFragment.self, IOSChinaTripsCommerceOrderProductHotelRoomRateFragment.self, IOSChinaTripsCommerceOrderProductHotelRoomTotalPricingFragment.self, IOSChinaTripsCommerceOrderProductHrrdRateFragment.self, IOSChinaTripsCommerceOrderTotalPricingFragment.self, IOSChinaTripsCommercePaymentCreditCardExpirationDateFragment.self, IOSChinaTripsCommercePaymentCreditCardFragment.self, IOSChinaTripsCommerceProductImageConnectionFragment.self, IOSChinaTripsCommerceProductImageFragment.self, IOSChinaTripsCommerceTaxAndFeeDetailFragment.self, IOSChinaTripsGuestInfoFragment.self, IOSChinaTripsHotelBasicInformationFragment.self, IOSChinaTripsHotelFragment.self, IOSChinaTripsHotelOpsActiveStayServiceRequestFragment.self, IOSChinaTripsHotelOpsCheckInFragment.self, IOSChinaTripsHotelOpsCheckOutFragment.self, IOSChinaTripsHotelOpsCurrencyOptionFragment.self, IOSChinaTripsHotelOpsDigitalKeyDetailFragment.self, IOSChinaTripsHotelOpsDigitalKeyFragment.self, IOSChinaTripsHotelOpsDigitalKeyInfoFragment.self, IOSChinaTripsHotelOpsDigitalRoomFragment.self, IOSChinaTripsHotelOpsEligibilityInfoFragment.self, IOSChinaTripsHotelOpsHouseKeepingFragment.self, IOSChinaTripsHotelOpsParkingOptionFragment.self, IOSChinaTripsHotelOpsServiceFragment.self, IOSChinaTripsHotelOpsSharedDigitalKeyFragment.self, IOSChinaTripsHotelOpsStayCheckInFragment.self, IOSChinaTripsHotelOpsStayCheckOutFragment.self, IOSChinaTripsHotelOpsStayCurrencyFragment.self, IOSChinaTripsHotelOpsStayDigitalKeyFragment.self, IOSChinaTripsHotelOpsStayDigitalRoomFragment.self, IOSChinaTripsHotelOpsStayEligibilityInfoFragment.self, IOSChinaTripsHotelOpsStayFragment.self, IOSChinaTripsHotelOpsStayGuestServicesFragment.self, IOSChinaTripsHotelOpsStayHousekeepingFragment.self, IOSChinaTripsHotelOpsStayParkingFragment.self, IOSChinaTripsHotelOpsStayStatusFragment.self, IOSChinaTripsHotelRoomRuleFragment.self, IOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment.self, IOSChinaTripsHotelRoomTermsAndConditionsFragment.self, IOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment.self, IOSChinaTripsIdValueFragment.self, IOSChinaTripsImageRenditionFragment.self, IOSChinaTripsLookupFragment.self, IOSChinaTripsMonetaryAmountFragment.self, IOSChinaTripsNUAPropertyRoomTypeFragment.self, IOSChinaTripsProductImageFragment.self, IOSChinaTripsRateAmountCashAndPointsFragment.self, IOSChinaTripsRateAmountCashFragment.self, IOSChinaTripsRateAmountPointsFragment.self, IOSChinaTripsResponseStatusErrorFragment.self, IOSChinaTripsResponseStatusFragment.self, IOSChinaTripsResponseStatusWarningFragment.self]
      ))

    public var commerceInput: CommerceAddOrderToProfileInput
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
      commerceInput: CommerceAddOrderToProfileInput,
      guestDeviceId: GraphQLNullable<String> = .null,
      stayRequestedBy: GraphQLNullable<String> = .null,
      hotelRoomPhotoGalleryLimit: Int32 = 0,
      propertyRoomTypePhotoGalleryLimit: GraphQLNullable<Int32> = 0,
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
      self.commerceInput = commerceInput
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
      "commerceInput": commerceInput,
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

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("commerce", Commerce.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsAddOrderToProfileMutation.Data.self
      ] }

      /// Commerce related mutations
      public var commerce: Commerce { __data["commerce"] }

      /// Commerce
      ///
      /// Parent Type: `CommerceMutation`
      public struct Commerce: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceMutation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("order", Order.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsAddOrderToProfileMutation.Data.Commerce.self
        ] }

        /// Commerce cart related mutations
        public var order: Order { __data["order"] }

        /// Commerce.Order
        ///
        /// Parent Type: `CommerceOrderMutation`
        public struct Order: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderMutation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("addOrderToProfile", AddOrderToProfile.self, arguments: ["input": .variable("commerceInput")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsAddOrderToProfileMutation.Data.Commerce.Order.self
          ] }

          /// Associates an order to a member's profile
          public var addOrderToProfile: AddOrderToProfile { __data["addOrderToProfile"] }

          /// Commerce.Order.AddOrderToProfile
          ///
          /// Parent Type: `CommerceAddOrderToProfileResponse`
          public struct AddOrderToProfile: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.CommerceAddOrderToProfileResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsCommerceOrder.self),
              .inlineFragment(AsResponseStatus.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsAddOrderToProfileMutation.Data.Commerce.Order.AddOrderToProfile.self
            ] }

            public var asCommerceOrder: AsCommerceOrder? { _asInlineFragment() }
            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            /// Commerce.Order.AddOrderToProfile.AsCommerceOrder
            ///
            /// Parent Type: `CommerceOrder`
            public struct AsCommerceOrder: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsAddOrderToProfileMutation.Data.Commerce.Order.AddOrderToProfile
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrder }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaTripsCommerceOrderFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsAddOrderToProfileMutation.Data.Commerce.Order.AddOrderToProfile.self,
                IOSChinaTripsAddOrderToProfileMutation.Data.Commerce.Order.AddOrderToProfile.AsCommerceOrder.self,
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

            /// Commerce.Order.AddOrderToProfile.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsAddOrderToProfileMutation.Data.Commerce.Order.AddOrderToProfile
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaTripsResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsAddOrderToProfileMutation.Data.Commerce.Order.AddOrderToProfile.self,
                IOSChinaTripsAddOrderToProfileMutation.Data.Commerce.Order.AddOrderToProfile.AsResponseStatus.self,
                IOSChinaTripsResponseStatusFragment.self
              ] }

              /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
              public var code: String { __data["code"] }
              /// Errors from MGP domain services
              public var errors: [Error_SelectionSet]? { __data["errors"] }
              /// httpStatus code like 422
              public var httpStatus: Int? { __data["httpStatus"] }
              /// DTT warnings
              public var warnings: [Warning]? { __data["warnings"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsResponseStatusFragment: IOSChinaTripsResponseStatusFragment { _toFragment() }
              }

              public typealias Error_SelectionSet = IOSChinaTripsResponseStatusFragment.Error_SelectionSet

              public typealias Warning = IOSChinaTripsResponseStatusFragment.Warning
            }
          }
        }
      }
    }
  }

}