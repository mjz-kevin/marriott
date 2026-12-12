// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCommerceCartProductTypeHotelRoomFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommerceCartProductTypeHotelRoomFragment on CommerceCartProductTypeHotelRoom { __typename startDate endDate segments { __typename id isSleepingRoom addOns { __typename requestCode startDate endDate description status category { __typename code } } availableAddOns { __typename ... on HotelRoomAvailableAddOns { id addOns { __typename id description category { __typename code description } startDate endDate status { __typename code } } } } product { __typename ...iOSChinaCommerceCartProductHotelRoomFragment ...iOSChinaHotelRoomNrpAddOnsFragment } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartProductTypeHotelRoom }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("startDate", BookingUXLGraph.Date.self),
      .field("endDate", BookingUXLGraph.Date.self),
      .field("segments", [Segment?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCommerceCartProductTypeHotelRoomFragment.self
    ] }

    /// When the reservation begins
    public var startDate: BookingUXLGraph.Date { __data["startDate"] }
    /// When the reservation ends
    public var endDate: BookingUXLGraph.Date { __data["endDate"] }
    /// Segment information consisting of offer details
    public var segments: [Segment?]? { __data["segments"] }

    public init(
      startDate: BookingUXLGraph.Date,
      endDate: BookingUXLGraph.Date,
      segments: [Segment?]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.CommerceCartProductTypeHotelRoom.typename,
        "startDate": startDate,
        "endDate": endDate,
        "segments": segments._fieldData,
      ])
    }

    /// Segment
    ///
    /// Parent Type: `CommerceCartProductHotelRoomSegment`
    public struct Segment: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartProductHotelRoomSegment }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", BookingUXLGraph.ID.self),
        .field("isSleepingRoom", Bool?.self),
        .field("addOns", [AddOn?]?.self),
        .field("availableAddOns", AvailableAddOns?.self),
        .field("product", Product?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.self
      ] }

      /// Identifies the segment inside the reservation all along the reservation life
      public var id: BookingUXLGraph.ID { __data["id"] }
      /// Indicates segment with sleeping room product use or not
      public var isSleepingRoom: Bool? { __data["isSleepingRoom"] }
      /// Details regarding the add-ons (guaranteed or non guaranteed for Marsha/DSP, non guaranteed for ACRS), also called as special requests
      public var addOns: [AddOn?]? { __data["addOns"] }
      /// Hotel room available add-ons on the product tied to the cart item room segment which can be updated to be included with the cart
      public var availableAddOns: AvailableAddOns? { __data["availableAddOns"] }
      /// Product for this segment such as a hotel room or roll-away bed
      public var product: Product? { __data["product"] }

      public init(
        id: BookingUXLGraph.ID,
        isSleepingRoom: Bool? = nil,
        addOns: [AddOn?]? = nil,
        availableAddOns: AvailableAddOns? = nil,
        product: Product? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceCartProductHotelRoomSegment.typename,
          "id": id,
          "isSleepingRoom": isSleepingRoom,
          "addOns": addOns._fieldData,
          "availableAddOns": availableAddOns._fieldData,
          "product": product._fieldData,
        ])
      }

      /// Segment.AddOn
      ///
      /// Parent Type: `CommerceCartAddOn`
      public struct AddOn: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartAddOn }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("requestCode", String?.self),
          .field("startDate", BookingUXLGraph.Date?.self),
          .field("endDate", BookingUXLGraph.Date?.self),
          .field("description", String?.self),
          .field("status", GraphQLEnum<BookingUXLGraph.ProductAddOnRequestStatus>?.self),
          .field("category", Category?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.AddOn.self
        ] }

        /// Request code of special request preference or add-on
        public var requestCode: String? { __data["requestCode"] }
        /// Start date for add-on request, YYYY-MM-DD
        public var startDate: BookingUXLGraph.Date? { __data["startDate"] }
        /// End date for add-on request, YYYY-MM-DD
        public var endDate: BookingUXLGraph.Date? { __data["endDate"] }
        /// Description of add-on
        public var description: String? { __data["description"] }
        /// Status of add-on request, i.e. guaranteed, denied, requested, etc.
        public var status: GraphQLEnum<BookingUXLGraph.ProductAddOnRequestStatus>? { __data["status"] }
        /// Add-on category, i.e. kitchen type, bed type, accessibility, etc.
        public var category: Category? { __data["category"] }

        public init(
          requestCode: String? = nil,
          startDate: BookingUXLGraph.Date? = nil,
          endDate: BookingUXLGraph.Date? = nil,
          description: String? = nil,
          status: GraphQLEnum<BookingUXLGraph.ProductAddOnRequestStatus>? = nil,
          category: Category? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.CommerceCartAddOn.typename,
            "requestCode": requestCode,
            "startDate": startDate,
            "endDate": endDate,
            "description": description,
            "status": status,
            "category": category._fieldData,
          ])
        }

        /// Segment.AddOn.Category
        ///
        /// Parent Type: `Lookup`
        public struct Category: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.AddOn.Category.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }

          public init(
            code: String
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.Lookup.typename,
              "code": code,
            ])
          }
        }
      }

      /// Segment.AvailableAddOns
      ///
      /// Parent Type: `HotelRoomAvailableAddOnsRelationship`
      public struct AvailableAddOns: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.HotelRoomAvailableAddOnsRelationship }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsHotelRoomAvailableAddOns.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.AvailableAddOns.self
        ] }

        public var asHotelRoomAvailableAddOns: AsHotelRoomAvailableAddOns? { _asInlineFragment() }

        public init(
          __typename: String
        ) {
          self.init(unsafelyWithData: [
            "__typename": __typename,
          ])
        }

        /// Segment.AvailableAddOns.AsHotelRoomAvailableAddOns
        ///
        /// Parent Type: `HotelRoomAvailableAddOns`
        public struct AsHotelRoomAvailableAddOns: BookingUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.AvailableAddOns
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomAvailableAddOns }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("id", BookingUXLGraph.ID.self),
            .field("addOns", [AddOn?]?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.AvailableAddOns.self,
            IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.AvailableAddOns.AsHotelRoomAvailableAddOns.self
          ] }

          /// Hotel room product id or offer id
          public var id: BookingUXLGraph.ID { __data["id"] }
          /// Requested add-ons
          public var addOns: [AddOn?]? { __data["addOns"] }

          public init(
            id: BookingUXLGraph.ID,
            addOns: [AddOn?]? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.HotelRoomAvailableAddOns.typename,
              "id": id,
              "addOns": addOns._fieldData,
            ])
          }

          /// Segment.AvailableAddOns.AsHotelRoomAvailableAddOns.AddOn
          ///
          /// Parent Type: `HotelRoomAddOn`
          public struct AddOn: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomAddOn }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("id", String?.self),
              .field("description", String?.self),
              .field("category", Category?.self),
              .field("startDate", BookingUXLGraph.Date?.self),
              .field("endDate", BookingUXLGraph.Date?.self),
              .field("status", Status?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.AvailableAddOns.AsHotelRoomAvailableAddOns.AddOn.self
            ] }

            /// String id for add-on
            public var id: String? { __data["id"] }
            /// Description of add-on
            public var description: String? { __data["description"] }
            /// Add-on category, i.e. kitchen type, bed type, accessibility, etc.
            public var category: Category? { __data["category"] }
            /// Start date for add-on request, YYYY-MM-DD
            public var startDate: BookingUXLGraph.Date? { __data["startDate"] }
            /// End date for add-on request, YYYY-MM-DD
            public var endDate: BookingUXLGraph.Date? { __data["endDate"] }
            /// Status of add-on request, i.e. guaranteed, denied, requested, etc.
            public var status: Status? { __data["status"] }

            public init(
              id: String? = nil,
              description: String? = nil,
              category: Category? = nil,
              startDate: BookingUXLGraph.Date? = nil,
              endDate: BookingUXLGraph.Date? = nil,
              status: Status? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": BookingUXLGraph.Objects.HotelRoomAddOn.typename,
                "id": id,
                "description": description,
                "category": category._fieldData,
                "startDate": startDate,
                "endDate": endDate,
                "status": status._fieldData,
              ])
            }

            /// Segment.AvailableAddOns.AsHotelRoomAvailableAddOns.AddOn.Category
            ///
            /// Parent Type: `Lookup`
            public struct Category: BookingUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String.self),
                .field("description", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.AvailableAddOns.AsHotelRoomAvailableAddOns.AddOn.Category.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }

              public init(
                code: String,
                description: String? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.Lookup.typename,
                  "code": code,
                  "description": description,
                ])
              }
            }

            /// Segment.AvailableAddOns.AsHotelRoomAvailableAddOns.AddOn.Status
            ///
            /// Parent Type: `Lookup`
            public struct Status: BookingUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.AvailableAddOns.AsHotelRoomAvailableAddOns.AddOn.Status.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }

              public init(
                code: String
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.Lookup.typename,
                  "code": code,
                ])
              }
            }
          }
        }
      }

      /// Segment.Product
      ///
      /// Parent Type: `CommerceCartProduct`
      public struct Product: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.CommerceCartProduct }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsCommerceCartProductHotelRoom.self),
          .inlineFragment(AsHotelRoomNrpAddOns.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.Product.self
        ] }

        public var asCommerceCartProductHotelRoom: AsCommerceCartProductHotelRoom? { _asInlineFragment() }
        public var asHotelRoomNrpAddOns: AsHotelRoomNrpAddOns? { _asInlineFragment() }

        public init(
          __typename: String
        ) {
          self.init(unsafelyWithData: [
            "__typename": __typename,
          ])
        }

        /// Segment.Product.AsCommerceCartProductHotelRoom
        ///
        /// Parent Type: `CommerceCartProductHotelRoom`
        public struct AsCommerceCartProductHotelRoom: BookingUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.Product
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceCartProductHotelRoom }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaCommerceCartProductHotelRoomFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.Product.self,
            IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.Product.AsCommerceCartProductHotelRoom.self,
            IOSChinaCommerceCartProductHotelRoomFragment.self
          ] }

          /// Hotel room accepted payment methods
          public var acceptedPaymentMethods: AcceptedPaymentMethods? { __data["acceptedPaymentMethods"] }
          /// Details about the cost of the product including a nightly breakdown
          public var rateDetails: [RateDetail?]? { __data["rateDetails"] }
          /// Cost of the hotel room
          public var totalPricing: TotalPricing? { __data["totalPricing"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaCommerceCartProductHotelRoomFragment: IOSChinaCommerceCartProductHotelRoomFragment { _toFragment() }
          }

          public init(
            acceptedPaymentMethods: AcceptedPaymentMethods? = nil,
            rateDetails: [RateDetail?]? = nil,
            totalPricing: TotalPricing? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.CommerceCartProductHotelRoom.typename,
              "acceptedPaymentMethods": acceptedPaymentMethods._fieldData,
              "rateDetails": rateDetails._fieldData,
              "totalPricing": totalPricing._fieldData,
            ])
          }

          public typealias AcceptedPaymentMethods = IOSChinaCommerceCartProductHotelRoomFragment.AcceptedPaymentMethods

          public typealias RateDetail = IOSChinaCommerceCartProductHotelRoomFragment.RateDetail

          public typealias TotalPricing = IOSChinaCommerceCartProductHotelRoomFragment.TotalPricing
        }

        /// Segment.Product.AsHotelRoomNrpAddOns
        ///
        /// Parent Type: `HotelRoomNrpAddOns`
        public struct AsHotelRoomNrpAddOns: BookingUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.Product
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomNrpAddOns }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaHotelRoomNrpAddOnsFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.Product.self,
            IOSChinaCommerceCartProductTypeHotelRoomFragment.Segment.Product.AsHotelRoomNrpAddOns.self,
            IOSChinaHotelRoomNrpAddOnsFragment.self
          ] }

          /// Product or Offer Id for the non-room product add-on or offer
          public var id: BookingUXLGraph.ID { __data["id"] }
          /// Descriptions of the non room product
          public var descriptions: [String] { __data["descriptions"] }
          /// Number of request slots available for the add-on for the entire stay
          public var minimumQuantityAvailable: Int? { __data["minimumQuantityAvailable"] }
          /// Name of the non room product
          public var name: String? { __data["name"] }
          /// Type of non room product add on or non room offer
          public var nonRoomProductType: GraphQLEnum<BookingUXLGraph.CommerceNrpAddOnType> { __data["nonRoomProductType"] }
          /// Terms and conditions for the non-room product add-on
          public var termsAndConditions: TermsAndConditions? { __data["termsAndConditions"] }
          /// Total cost of the add-on
          public var totalPricing: TotalPricing? { __data["totalPricing"] }
          /// Applicable end date for each product
          public var endDate: BookingUXLGraph.Date? { __data["endDate"] }
          /// Applicable start date for each product
          public var startDate: BookingUXLGraph.Date? { __data["startDate"] }
          /// Rate plan code
          public var ratePlanCode: String? { __data["ratePlanCode"] }
          /// Business code representing an inventory type
          public var inventoryTypeCode: String? { __data["inventoryTypeCode"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaHotelRoomNrpAddOnsFragment: IOSChinaHotelRoomNrpAddOnsFragment { _toFragment() }
          }

          public init(
            id: BookingUXLGraph.ID,
            descriptions: [String],
            minimumQuantityAvailable: Int? = nil,
            name: String? = nil,
            nonRoomProductType: GraphQLEnum<BookingUXLGraph.CommerceNrpAddOnType>,
            termsAndConditions: TermsAndConditions? = nil,
            totalPricing: TotalPricing? = nil,
            endDate: BookingUXLGraph.Date? = nil,
            startDate: BookingUXLGraph.Date? = nil,
            ratePlanCode: String? = nil,
            inventoryTypeCode: String? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.HotelRoomNrpAddOns.typename,
              "id": id,
              "descriptions": descriptions,
              "minimumQuantityAvailable": minimumQuantityAvailable,
              "name": name,
              "nonRoomProductType": nonRoomProductType,
              "termsAndConditions": termsAndConditions._fieldData,
              "totalPricing": totalPricing._fieldData,
              "endDate": endDate,
              "startDate": startDate,
              "ratePlanCode": ratePlanCode,
              "inventoryTypeCode": inventoryTypeCode,
            ])
          }

          public typealias TermsAndConditions = IOSChinaHotelRoomNrpAddOnsFragment.TermsAndConditions

          public typealias TotalPricing = IOSChinaHotelRoomNrpAddOnsFragment.TotalPricing
        }
      }
    }
  }

}