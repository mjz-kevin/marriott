// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsOrderLineItemUpsellFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsOrderLineItemUpsellFragment on OrderLineItemUpsell { __typename productId basicInformation { __typename type { __typename id } name description } rates { __typename rateName rateAmountsByMode { __typename averageNightlyRatePerUnit { __typename ...iOSChinaTripsRateAmountFragment } } } roomType { __typename id roomTypeCode photoGallery(limit: 5) { __typename ... on HotelRoomProductImageConnection { edges { __typename node { __typename ...iOSChinaTripsProductImageFragment } } total } } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.OrderLineItemUpsell }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("productId", TripsUXLGraph.ID?.self),
      .field("basicInformation", BasicInformation?.self),
      .field("rates", Rates?.self),
      .field("roomType", RoomType?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsOrderLineItemUpsellFragment.self
    ] }

    /// Associated product id
    public var productId: TripsUXLGraph.ID? { __data["productId"] }
    /// Upsell basic information - comes from the underlying product
    public var basicInformation: BasicInformation? { __data["basicInformation"] }
    /// Upsell rate details - comes from the underlying product
    public var rates: Rates? { __data["rates"] }
    public var roomType: RoomType? { __data["roomType"] }

    /// BasicInformation
    ///
    /// Parent Type: `OrderLineItemUpsellBasicInformation`
    public struct BasicInformation: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.OrderLineItemUpsellBasicInformation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("type", Type_SelectionSet?.self),
        .field("name", String?.self),
        .field("description", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsOrderLineItemUpsellFragment.BasicInformation.self
      ] }

      /// Upsell Basic Information Type
      public var type: Type_SelectionSet? { __data["type"] }
      /// name
      public var name: String? { __data["name"] }
      /// description about room
      public var description: String? { __data["description"] }

      /// BasicInformation.Type_SelectionSet
      ///
      /// Parent Type: `OrderLineItemUpsellBasicInformationType`
      public struct Type_SelectionSet: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.OrderLineItemUpsellBasicInformationType }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("id", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsOrderLineItemUpsellFragment.BasicInformation.Type_SelectionSet.self
        ] }

        /// type id
        public var id: String? { __data["id"] }
      }
    }

    /// Rates
    ///
    /// Parent Type: `OrderLineItemUpsellRates`
    public struct Rates: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.OrderLineItemUpsellRates }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("rateName", String?.self),
        .field("rateAmountsByMode", RateAmountsByMode?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsOrderLineItemUpsellFragment.Rates.self
      ] }

      /// rate name
      public var rateName: String? { __data["rateName"] }
      /// Rate details broken down by modes
      public var rateAmountsByMode: RateAmountsByMode? { __data["rateAmountsByMode"] }

      /// Rates.RateAmountsByMode
      ///
      /// Parent Type: `OrderLineItemUpsellRatesRateAmountsByMode`
      public struct RateAmountsByMode: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.OrderLineItemUpsellRatesRateAmountsByMode }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("averageNightlyRatePerUnit", AverageNightlyRatePerUnit?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsOrderLineItemUpsellFragment.Rates.RateAmountsByMode.self
        ] }

        /// Average Nightly Rate Per Unit
        public var averageNightlyRatePerUnit: AverageNightlyRatePerUnit? { __data["averageNightlyRatePerUnit"] }

        /// Rates.RateAmountsByMode.AverageNightlyRatePerUnit
        ///
        /// Parent Type: `RateAmount`
        public struct AverageNightlyRatePerUnit: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.RateAmount }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaTripsRateAmountFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsOrderLineItemUpsellFragment.Rates.RateAmountsByMode.AverageNightlyRatePerUnit.self,
            IOSChinaTripsRateAmountFragment.self
          ] }

          /// Rate mode
          public var rateMode: RateMode? { __data["rateMode"] }
          /// Rate unit, either per night or per stay
          public var rateUnit: RateUnit? { __data["rateUnit"] }
          /// Specific value amounts for this rate
          public var amount: Amount? { __data["amount"] }
          /// Fees associated with this rate
          public var fees: Fees? { __data["fees"] }
          /// Taxes associated with this rate
          public var taxes: Taxes? { __data["taxes"] }
          /// Rate total amount
          public var totalAmount: TotalAmount? { __data["totalAmount"] }
          /// Points used for a redemption reservation
          public var points: Int? { __data["points"] }
          /// Number of points saved with this rate
          public var pointsSaved: Int? { __data["pointsSaved"] }
          /// How many free nights come with this rate
          public var freeNights: Int? { __data["freeNights"] }
          /// Number of points representing free nights
          public var freeNightsPoints: Int? { __data["freeNightsPoints"] }
          /// Whether rate is a seasonal redemption
          public var isSeasonalRedemption: Bool? { __data["isSeasonalRedemption"] }
          /// Points Purchase amount needed to complete the stay
          public var pointsToPurchase: Int? { __data["pointsToPurchase"] }
          /// Specific value amounts plus mandatory fees for this rate
          public var amountPlusMandatoryFees: AmountPlusMandatoryFees? { __data["amountPlusMandatoryFees"] }
          /// Mandatory fees associated with this rate
          public var mandatoryFees: MandatoryFees? { __data["mandatoryFees"] }
          /// How many non free night points come with this rate
          public var nonFreeNightPoints: TripsUXLGraph.BigInt? { __data["nonFreeNightPoints"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsRateAmountFragment: IOSChinaTripsRateAmountFragment { _toFragment() }
          }

          public typealias RateMode = IOSChinaTripsRateAmountFragment.RateMode

          public typealias RateUnit = IOSChinaTripsRateAmountFragment.RateUnit

          public typealias Amount = IOSChinaTripsRateAmountFragment.Amount

          public typealias Fees = IOSChinaTripsRateAmountFragment.Fees

          public typealias Taxes = IOSChinaTripsRateAmountFragment.Taxes

          public typealias TotalAmount = IOSChinaTripsRateAmountFragment.TotalAmount

          public typealias AmountPlusMandatoryFees = IOSChinaTripsRateAmountFragment.AmountPlusMandatoryFees

          public typealias MandatoryFees = IOSChinaTripsRateAmountFragment.MandatoryFees
        }
      }
    }

    /// RoomType
    ///
    /// Parent Type: `PropertyRoomType`
    public struct RoomType: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PropertyRoomType }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", TripsUXLGraph.ID.self),
        .field("roomTypeCode", String?.self),
        .field("photoGallery", PhotoGallery?.self, arguments: ["limit": 5]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsOrderLineItemUpsellFragment.RoomType.self
      ] }

      /// Room type identifier
      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Room type Code
      public var roomTypeCode: String? { __data["roomTypeCode"] }
      /// DAC Images
      public var photoGallery: PhotoGallery? { __data["photoGallery"] }

      /// RoomType.PhotoGallery
      ///
      /// Parent Type: `PropertyRoomTypePhotoGalleryResponse`
      public struct PhotoGallery: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.PropertyRoomTypePhotoGalleryResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsHotelRoomProductImageConnection.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsOrderLineItemUpsellFragment.RoomType.PhotoGallery.self
        ] }

        public var asHotelRoomProductImageConnection: AsHotelRoomProductImageConnection? { _asInlineFragment() }

        /// RoomType.PhotoGallery.AsHotelRoomProductImageConnection
        ///
        /// Parent Type: `HotelRoomProductImageConnection`
        public struct AsHotelRoomProductImageConnection: TripsUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaTripsOrderLineItemUpsellFragment.RoomType.PhotoGallery
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomProductImageConnection }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("edges", [Edge?]?.self),
            .field("total", Int?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsOrderLineItemUpsellFragment.RoomType.PhotoGallery.self,
            IOSChinaTripsOrderLineItemUpsellFragment.RoomType.PhotoGallery.AsHotelRoomProductImageConnection.self
          ] }

          /// Product images fetched from DAC
          public var edges: [Edge?]? { __data["edges"] }
          /// Total number of product images fetched from DAC
          public var total: Int? { __data["total"] }

          /// RoomType.PhotoGallery.AsHotelRoomProductImageConnection.Edge
          ///
          /// Parent Type: `ProductImageConnectionEdge`
          public struct Edge: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ProductImageConnectionEdge }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("node", Node?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsOrderLineItemUpsellFragment.RoomType.PhotoGallery.AsHotelRoomProductImageConnection.Edge.self
            ] }

            public var node: Node? { __data["node"] }

            /// RoomType.PhotoGallery.AsHotelRoomProductImageConnection.Edge.Node
            ///
            /// Parent Type: `ProductImage`
            public struct Node: TripsUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ProductImage }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaTripsProductImageFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsOrderLineItemUpsellFragment.RoomType.PhotoGallery.AsHotelRoomProductImageConnection.Edge.Node.self,
                IOSChinaTripsProductImageFragment.self
              ] }

              /// id of the asset in DAC (only returned by specific DAC apis)
              /// ex. L2NvbnRlbnQvZGFtL21hcnJpb3R0LWRpZ2l0YWwvbWMvZ2xvYmFsLXByb3BlcnR5LXNoYXJlZC9lbl91cy9waG90by91bmxpbWl0ZWQvYXNzZXRzL21jLXRyb3BpY2FsLXN1bnNldC0zMDc4Mi5qcGc=
              public var id: TripsUXLGraph.ID? { __data["id"] }
              public var imageSrc: String? { __data["imageSrc"] }
              public var imageUrls: ImageUrls? { __data["imageUrls"] }
              public var isPrimary: Bool? { __data["isPrimary"] }
              /// ex. 'SELMM'
              public var propertyId: String? { __data["propertyId"] }
              public var title: String? { __data["title"] }
              public var sortOrder: Int? { __data["sortOrder"] }
              public var caption: String? { __data["caption"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsProductImageFragment: IOSChinaTripsProductImageFragment { _toFragment() }
              }

              public typealias ImageUrls = IOSChinaTripsProductImageFragment.ImageUrls
            }
          }
        }
      }
    }
  }

}