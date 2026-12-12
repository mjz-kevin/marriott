// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderItemFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderItemFragment on CommerceOrderItem { __typename id orderId quantity requestedBy reserverCustomerId reservationRevisionNumber basicInformation { __typename ...iOSChinaTripsCommerceOrderItemBasicInformationFragment } ... @include(if: $includeAwards) { nuaInformation { __typename ...iOSChinaTripsCommerceOrderItemNuaInformationFragment } } ... @include(if: $includeGuestInfo) { ...iOSChinaTripsGuestInfoFragment } ... @include(if: $includeHotel) { property { __typename ... on Hotel { ...iOSChinaTripsHotelFragment } } } ... @include(if: $includeProductType) { productType { __typename ... on CommerceOrderItemProductTypeHotelRoom { ...iOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment } } } ... @include(if: $includePaymentMethod) { paymentMethods { __typename ...iOSChinaTripsCommerceOrderItemPaymentMethodFragment } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID.self),
      .field("orderId", TripsUXLGraph.ID?.self),
      .field("quantity", Int?.self),
      .field("requestedBy", String?.self),
      .field("reserverCustomerId", TripsUXLGraph.ID?.self),
      .field("reservationRevisionNumber", Int?.self),
      .field("basicInformation", BasicInformation?.self),
      .include(if: "includeAwards", .inlineFragment(IfIncludeAwards.self)),
      .include(if: "includeGuestInfo", .inlineFragment(IfIncludeGuestInfo.self)),
      .include(if: "includeHotel", .inlineFragment(IfIncludeHotel.self)),
      .include(if: "includeProductType", .inlineFragment(IfIncludeProductType.self)),
      .include(if: "includePaymentMethod", .inlineFragment(IfIncludePaymentMethod.self)),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderItemFragment.self
    ] }

    /// Identifier for this order line item
    public var id: TripsUXLGraph.ID { __data["id"] }
    /// Order ID
    public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
    /// Item quantity
    public var quantity: Int? { __data["quantity"] }
    /// Encoded token that represents a valid non-signed-in user.
    /// This is usually retrieved as part of the four factor lookup.
    /// Will be sent to backend as x-requested-by header
    public var requestedBy: String? { __data["requestedBy"] }
    /// CustomerID
    public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
    /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
    public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
    /// Basic Information for item
    public var basicInformation: BasicInformation? { __data["basicInformation"] }

    public var ifIncludeAwards: IfIncludeAwards? { _asInlineFragment() }
    public var ifIncludeGuestInfo: IfIncludeGuestInfo? { _asInlineFragment() }
    public var ifIncludeHotel: IfIncludeHotel? { _asInlineFragment() }
    public var ifIncludeProductType: IfIncludeProductType? { _asInlineFragment() }
    public var ifIncludePaymentMethod: IfIncludePaymentMethod? { _asInlineFragment() }

    /// BasicInformation
    ///
    /// Parent Type: `CommerceOrderItemBasicInformation`
    public struct BasicInformation: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemBasicInformation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsCommerceOrderItemBasicInformationFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemFragment.BasicInformation.self,
        IOSChinaTripsCommerceOrderItemBasicInformationFragment.self
      ] }

      /// Order line item identifier
      public var id: TripsUXLGraph.ID? { __data["id"] }
      /// Marriott confirmation number for room reservation
      public var confirmationNumber: String? { __data["confirmationNumber"] }
      /// Cancellation number for cancelled items
      public var cancellationNumber: String? { __data["cancellationNumber"] }
      /// Start date (check in date)
      public var startDate: TripsUXLGraph.Date? { __data["startDate"] }
      /// End date (check out date)
      public var endDate: TripsUXLGraph.Date? { __data["endDate"] }
      /// Order item creation date
      public var creationDate: TripsUXLGraph.DateTime? { __data["creationDate"] }
      /// Id of the party that created the booking
      public var creatorChannelId: String? { __data["creatorChannelId"] }
      /// Booking language of the trip
      public var bookingLanguage: String? { __data["bookingLanguage"] }
      /// Reserved, active, physical checked-in, mobile checked-in, etc.
      public var status: Status? { __data["status"] }
      /// Whether item can be cancelled
      public var isCancellable: Bool? { __data["isCancellable"] }
      /// Whether item used certificate
      public var isCertificateAttached: Bool? { __data["isCertificateAttached"] }
      /// In house
      public var isInHouse: Bool? { __data["isInHouse"] }
      /// Whether item can be changed
      public var isModifiable: Bool? { __data["isModifiable"] }
      /// Whether booking is Online Travel Agent reservation
      public var isOta: Bool? { __data["isOta"] }
      /// Override for platinum
      public var isPlatinumOverride: Bool? { __data["isPlatinumOverride"] }
      /// Whether item is redemption
      public var isRedemption: Bool? { __data["isRedemption"] }
      /// For Vistana properties, if reservation is owner's week
      public var isSvoOwner: Bool? { __data["isSvoOwner"] }
      /// Length of stay
      public var lengthOfStay: Int? { __data["lengthOfStay"] }
      /// Number of nights of stay
      public var numberOfNights: Int? { __data["numberOfNights"] }
      /// Indicates whether the rate is a MARSHA, DSP or ACRS rate
      public var sourceOfRate: GraphQLEnum<TripsUXLGraph.CommerceProductRateSource>? { __data["sourceOfRate"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsCommerceOrderItemBasicInformationFragment: IOSChinaTripsCommerceOrderItemBasicInformationFragment { _toFragment() }
      }

      public typealias Status = IOSChinaTripsCommerceOrderItemBasicInformationFragment.Status
    }

    /// IfIncludeAwards
    ///
    /// Parent Type: `CommerceOrderItem`
    public struct IfIncludeAwards: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsCommerceOrderItemFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("nuaInformation", NuaInformation?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemFragment.self,
        IOSChinaTripsCommerceOrderItemFragment.IfIncludeAwards.self
      ] }

      /// NUA Information for this confirmation number
      public var nuaInformation: NuaInformation? { __data["nuaInformation"] }
      /// Identifier for this order line item
      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Order ID
      public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
      /// Item quantity
      public var quantity: Int? { __data["quantity"] }
      /// Encoded token that represents a valid non-signed-in user.
      /// This is usually retrieved as part of the four factor lookup.
      /// Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// CustomerID
      public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
      /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
      public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
      /// Basic Information for item
      public var basicInformation: BasicInformation? { __data["basicInformation"] }

      /// IfIncludeAwards.NuaInformation
      ///
      /// Parent Type: `CommerceOrderItemNuaInformation`
      public struct NuaInformation: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemNuaInformation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsCommerceOrderItemNuaInformationFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemFragment.IfIncludeAwards.NuaInformation.self,
          IOSChinaTripsCommerceOrderItemNuaInformationFragment.self
        ] }

        /// NUA confirmation number
        public var confirmationNumber: String? { __data["confirmationNumber"] }
        /// NUA Eligibility Status for this confirmation number
        public var nuaEligibilityStatus: NuaEligibilityStatus? { __data["nuaEligibilityStatus"] }
        /// NUA Request status for this confirmation number
        public var nuaRequestStatus: NuaRequestStatus? { __data["nuaRequestStatus"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsCommerceOrderItemNuaInformationFragment: IOSChinaTripsCommerceOrderItemNuaInformationFragment { _toFragment() }
        }

        public typealias NuaEligibilityStatus = IOSChinaTripsCommerceOrderItemNuaInformationFragment.NuaEligibilityStatus

        public typealias NuaRequestStatus = IOSChinaTripsCommerceOrderItemNuaInformationFragment.NuaRequestStatus
      }

      public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation
    }

    /// IfIncludeGuestInfo
    ///
    /// Parent Type: `CommerceOrderItem`
    public struct IfIncludeGuestInfo: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsCommerceOrderItemFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaTripsGuestInfoFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemFragment.self,
        IOSChinaTripsCommerceOrderItemFragment.IfIncludeGuestInfo.self,
        IOSChinaTripsGuestInfoFragment.self
      ] }

      /// Identifier for this order line item
      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Order ID
      public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
      /// Item quantity
      public var quantity: Int? { __data["quantity"] }
      /// Encoded token that represents a valid non-signed-in user.
      /// This is usually retrieved as part of the four factor lookup.
      /// Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// CustomerID
      public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
      /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
      public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
      /// Basic Information for item
      public var basicInformation: BasicInformation? { __data["basicInformation"] }
      /// Guest information for this line item
      public var guestList: GuestList? { __data["guestList"] }
      /// Number of guests and child ages
      public var guestCount: GuestCount? { __data["guestCount"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsGuestInfoFragment: IOSChinaTripsGuestInfoFragment { _toFragment() }
      }

      public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation

      public typealias GuestList = IOSChinaTripsGuestInfoFragment.GuestList

      public typealias GuestCount = IOSChinaTripsGuestInfoFragment.GuestCount
    }

    /// IfIncludeHotel
    ///
    /// Parent Type: `CommerceOrderItem`
    public struct IfIncludeHotel: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsCommerceOrderItemFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("property", Property?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemFragment.self,
        IOSChinaTripsCommerceOrderItemFragment.IfIncludeHotel.self
      ] }

      /// Property related to this product such as a hotel
      public var property: Property? { __data["property"] }
      /// Identifier for this order line item
      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Order ID
      public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
      /// Item quantity
      public var quantity: Int? { __data["quantity"] }
      /// Encoded token that represents a valid non-signed-in user.
      /// This is usually retrieved as part of the four factor lookup.
      /// Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// CustomerID
      public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
      /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
      public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
      /// Basic Information for item
      public var basicInformation: BasicInformation? { __data["basicInformation"] }

      /// IfIncludeHotel.Property
      ///
      /// Parent Type: `PropertyByIdResponse`
      public struct Property: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.PropertyByIdResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsHotel.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemFragment.IfIncludeHotel.Property.self
        ] }

        public var asHotel: AsHotel? { _asInlineFragment() }

        /// IfIncludeHotel.Property.AsHotel
        ///
        /// Parent Type: `Hotel`
        public struct AsHotel: TripsUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaTripsCommerceOrderItemFragment.IfIncludeHotel.Property
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Hotel }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaTripsHotelFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderItemFragment.IfIncludeHotel.Property.self,
            IOSChinaTripsCommerceOrderItemFragment.IfIncludeHotel.Property.AsHotel.self,
            IOSChinaTripsHotelFragment.self
          ] }

          /// Unique property code
          public var id: TripsUXLGraph.ID { __data["id"] }
          /// Essential information about the property
          public var basicInformation: BasicInformation? { __data["basicInformation"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsHotelFragment: IOSChinaTripsHotelFragment { _toFragment() }
          }

          public typealias BasicInformation = IOSChinaTripsHotelFragment.BasicInformation
        }
      }

      public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation
    }

    /// IfIncludeProductType
    ///
    /// Parent Type: `CommerceOrderItem`
    public struct IfIncludeProductType: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsCommerceOrderItemFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("productType", ProductType?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemFragment.self,
        IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.self
      ] }

      /// The type of product whether room reservation, insurance, etc
      public var productType: ProductType? { __data["productType"] }
      /// Identifier for this order line item
      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Order ID
      public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
      /// Item quantity
      public var quantity: Int? { __data["quantity"] }
      /// Encoded token that represents a valid non-signed-in user.
      /// This is usually retrieved as part of the four factor lookup.
      /// Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// CustomerID
      public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
      /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
      public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
      /// Basic Information for item
      public var basicInformation: BasicInformation? { __data["basicInformation"] }

      /// IfIncludeProductType.ProductType
      ///
      /// Parent Type: `CommerceOrderItemProductType`
      public struct ProductType: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.CommerceOrderItemProductType }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsCommerceOrderItemProductTypeHotelRoom.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.ProductType.self
        ] }

        public var asCommerceOrderItemProductTypeHotelRoom: AsCommerceOrderItemProductTypeHotelRoom? { _asInlineFragment() }

        /// IfIncludeProductType.ProductType.AsCommerceOrderItemProductTypeHotelRoom
        ///
        /// Parent Type: `CommerceOrderItemProductTypeHotelRoom`
        public struct AsCommerceOrderItemProductTypeHotelRoom: TripsUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.ProductType
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductTypeHotelRoom }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.ProductType.self,
            IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.ProductType.AsCommerceOrderItemProductTypeHotelRoom.self,
            IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.self
          ] }

          /// What kind of reservation this is, for example "GROUP" or "INDIVIDUAL"
          public var reservationType: String? { __data["reservationType"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment: IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment { _toFragment() }
          }
        }
      }

      public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation
    }

    /// IfIncludePaymentMethod
    ///
    /// Parent Type: `CommerceOrderItem`
    public struct IfIncludePaymentMethod: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsCommerceOrderItemFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("paymentMethods", [PaymentMethod?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemFragment.self,
        IOSChinaTripsCommerceOrderItemFragment.IfIncludePaymentMethod.self
      ] }

      /// Order line item payment methods
      public var paymentMethods: [PaymentMethod?]? { __data["paymentMethods"] }
      /// Identifier for this order line item
      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Order ID
      public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
      /// Item quantity
      public var quantity: Int? { __data["quantity"] }
      /// Encoded token that represents a valid non-signed-in user.
      /// This is usually retrieved as part of the four factor lookup.
      /// Will be sent to backend as x-requested-by header
      public var requestedBy: String? { __data["requestedBy"] }
      /// CustomerID
      public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
      /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
      public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
      /// Basic Information for item
      public var basicInformation: BasicInformation? { __data["basicInformation"] }

      /// IfIncludePaymentMethod.PaymentMethod
      ///
      /// Parent Type: `CommerceOrderItemPaymentMethod`
      public struct PaymentMethod: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemPaymentMethod }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsCommerceOrderItemPaymentMethodFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemFragment.IfIncludePaymentMethod.PaymentMethod.self,
          IOSChinaTripsCommerceOrderItemPaymentMethodFragment.self
        ] }

        /// Unique Payment Method Identifier
        public var id: TripsUXLGraph.ID { __data["id"] }
        /// To indicate whether it is a pre-payment or guaranteed one
        public var asPayment: Bool? { __data["asPayment"] }
        /// List of Credit Cards used as part of this payment method
        public var creditCards: [CreditCard?]? { __data["creditCards"] }
        /// Description for the payment method
        public var description: String? { __data["description"] }
        /// End Date when payment method was applied
        public var endDate: TripsUXLGraph.Date? { __data["endDate"] }
        /// Start Date when payment method was applied
        public var startDate: TripsUXLGraph.Date? { __data["startDate"] }
        /// Payment Method Types
        public var type: Type_SelectionSet? { __data["type"] }
        /// Payment method type code
        public var typeCode: String? { __data["typeCode"] }
        /// Payment method type Enum
        public var typeEnum: GraphQLEnum<TripsUXLGraph.CommercePaymentMethodTypeEnum>? { __data["typeEnum"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsCommerceOrderItemPaymentMethodFragment: IOSChinaTripsCommerceOrderItemPaymentMethodFragment { _toFragment() }
        }

        public typealias CreditCard = IOSChinaTripsCommerceOrderItemPaymentMethodFragment.CreditCard

        public typealias Type_SelectionSet = IOSChinaTripsCommerceOrderItemPaymentMethodFragment.Type_SelectionSet
      }

      public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation
    }
  }

}