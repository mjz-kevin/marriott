// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaGuestWishlistsQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaGuestWishlistsQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaGuestWishlistsQuery($customerId: ID!) { customerWishlist(customerId: $customerId) { __typename ... on WishlistResponse { lastModifiedDate wishlists { __typename name id startDate endDate numberOfRooms numberOfGuests properties { __typename id basicInformation { __typename name brand { __typename id code } hasSpa hasGolf hasFitness hasUniquePropertyLogo newProperty resort latitude longitude } ... on Hotel { reviews { __typename numberOfReviews { __typename count description } stars { __typename count description } } media { __typename primaryImage { __typename edges { __typename node { __typename imageUrls { __typename classicHorizontal } imageSrc title caption isPrimary } } } } } } } } ... on WishlistNotInitialized { ...iOSChinaStatusFragment } } }"#,
        fragments: [IOSChinaErrorMessageFragment.self, IOSChinaMessageContainerFragment.self, IOSChinaMessageFragment.self, IOSChinaStatusFragment.self, IOSChinaWarningFieldsFragment.self, IOSChinaWarningMessageFragment.self]
      ))

    public var customerId: ID

    public init(customerId: ID) {
      self.customerId = customerId
    }

    @_spi(Unsafe) public var __variables: Variables? { ["customerId": customerId] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("customerWishlist", CustomerWishlist?.self, arguments: ["customerId": .variable("customerId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaGuestWishlistsQuery.Data.self
      ] }

      /// Get Customer Wishlist
      public var customerWishlist: CustomerWishlist? { __data["customerWishlist"] }

      /// CustomerWishlist
      ///
      /// Parent Type: `CustomerWishlistResponse`
      public struct CustomerWishlist: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.CustomerWishlistResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsWishlistResponse.self),
          .inlineFragment(AsWishlistNotInitialized.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.self
        ] }

        public var asWishlistResponse: AsWishlistResponse? { _asInlineFragment() }
        public var asWishlistNotInitialized: AsWishlistNotInitialized? { _asInlineFragment() }

        /// CustomerWishlist.AsWishlistResponse
        ///
        /// Parent Type: `WishlistResponse`
        public struct AsWishlistResponse: LoyaltyUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaGuestWishlistsQuery.Data.CustomerWishlist
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.WishlistResponse }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("lastModifiedDate", LoyaltyUXLGraph.DateTime?.self),
            .field("wishlists", [Wishlist?]?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.self,
            IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.self
          ] }

          /// Last updated timestamp
          public var lastModifiedDate: LoyaltyUXLGraph.DateTime? { __data["lastModifiedDate"] }
          /// List of wishlists
          public var wishlists: [Wishlist?]? { __data["wishlists"] }

          /// CustomerWishlist.AsWishlistResponse.Wishlist
          ///
          /// Parent Type: `CustomerWishlist`
          public struct Wishlist: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerWishlist }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("name", String?.self),
              .field("id", String?.self),
              .field("startDate", LoyaltyUXLGraph.Date?.self),
              .field("endDate", LoyaltyUXLGraph.Date?.self),
              .field("numberOfRooms", Int?.self),
              .field("numberOfGuests", Int?.self),
              .field("properties", [Property?]?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.self
            ] }

            /// name of the wishlist
            public var name: String? { __data["name"] }
            /// unique identifier
            public var id: String? { __data["id"] }
            /// start date of the trip ISO 8601
            public var startDate: LoyaltyUXLGraph.Date? { __data["startDate"] }
            /// end date of the trip ISO 8601
            public var endDate: LoyaltyUXLGraph.Date? { __data["endDate"] }
            /// number of rooms
            public var numberOfRooms: Int? { __data["numberOfRooms"] }
            /// number of guests (incl children)
            public var numberOfGuests: Int? { __data["numberOfGuests"] }
            /// properties associated with wishlist
            public var properties: [Property?]? { __data["properties"] }

            /// CustomerWishlist.AsWishlistResponse.Wishlist.Property
            ///
            /// Parent Type: `Property`
            public struct Property: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.Property }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("id", LoyaltyUXLGraph.ID.self),
                .field("basicInformation", BasicInformation?.self),
                .inlineFragment(AsHotel.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property.self
              ] }

              /// Unique property code
              public var id: LoyaltyUXLGraph.ID { __data["id"] }
              /// Essential information about the property
              public var basicInformation: BasicInformation? { __data["basicInformation"] }

              public var asHotel: AsHotel? { _asInlineFragment() }

              /// CustomerWishlist.AsWishlistResponse.Wishlist.Property.BasicInformation
              ///
              /// Parent Type: `PropertyBasicInformation`
              public struct BasicInformation: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.PropertyBasicInformation }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("name", String.self),
                  .field("brand", Brand.self),
                  .field("hasSpa", Bool?.self),
                  .field("hasGolf", Bool?.self),
                  .field("hasFitness", Bool?.self),
                  .field("hasUniquePropertyLogo", Bool?.self),
                  .field("newProperty", Bool?.self),
                  .field("resort", Bool?.self),
                  .field("latitude", Double?.self),
                  .field("longitude", Double?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property.BasicInformation.self
                ] }

                /// Name of the property
                public var name: String { __data["name"] }
                /// Brand that the property is affiliated with
                public var brand: Brand { __data["brand"] }
                /// Whether this property has a spa?
                public var hasSpa: Bool? { __data["hasSpa"] }
                /// Whether this property has a golf course?
                public var hasGolf: Bool? { __data["hasGolf"] }
                /// Whether this property has a fitness center?
                public var hasFitness: Bool? { __data["hasFitness"] }
                /// Whether the property has it's own logo
                public var hasUniquePropertyLogo: Bool? { __data["hasUniquePropertyLogo"] }
                /// Whether the property recently started operations
                public var newProperty: Bool? { __data["newProperty"] }
                /// Whether this property is a resort
                public var resort: Bool? { __data["resort"] }
                /// Latitude location of the property
                public var latitude: Double? { __data["latitude"] }
                /// Longitute location of the property
                public var longitude: Double? { __data["longitude"] }

                /// CustomerWishlist.AsWishlistResponse.Wishlist.Property.BasicInformation.Brand
                ///
                /// Parent Type: `Brand`
                public struct Brand: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Brand }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("id", LoyaltyUXLGraph.ID.self),
                    .field("code", String?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property.BasicInformation.Brand.self
                  ] }

                  /// Brand identifier
                  public var id: LoyaltyUXLGraph.ID { __data["id"] }
                  /// four letter code of Brand
                  public var code: String? { __data["code"] }
                }
              }

              /// CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel
              ///
              /// Parent Type: `Hotel`
              public struct AsHotel: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Hotel }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("reviews", Reviews?.self),
                  .field("media", Media?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property.self,
                  IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.self
                ] }

                /// Review of the property
                public var reviews: Reviews? { __data["reviews"] }
                /// Media content for the property
                public var media: Media? { __data["media"] }
                /// Unique property code
                public var id: LoyaltyUXLGraph.ID { __data["id"] }
                /// Essential information about the property
                public var basicInformation: BasicInformation? { __data["basicInformation"] }

                /// CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Reviews
                ///
                /// Parent Type: `Reviews`
                public struct Reviews: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Reviews }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("numberOfReviews", NumberOfReviews?.self),
                    .field("stars", Stars?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Reviews.self
                  ] }

                  /// Total number of reviews
                  public var numberOfReviews: NumberOfReviews? { __data["numberOfReviews"] }
                  /// Total number of stars
                  public var stars: Stars? { __data["stars"] }

                  /// CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Reviews.NumberOfReviews
                  ///
                  /// Parent Type: `ReviewContent`
                  public struct NumberOfReviews: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ReviewContent }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("count", Double?.self),
                      .field("description", String?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Reviews.NumberOfReviews.self
                    ] }

                    /// Total number of reviews, for example, '1290.0'
                    public var count: Double? { __data["count"] }
                    /// Textual explanation of the number
                    public var description: String? { __data["description"] }
                  }

                  /// CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Reviews.Stars
                  ///
                  /// Parent Type: `StarsContent`
                  public struct Stars: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.StarsContent }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("count", Double?.self),
                      .field("description", String?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Reviews.Stars.self
                    ] }

                    /// Total number of stars, for example 3.8
                    public var count: Double? { __data["count"] }
                    /// Textual representation of the number of stars
                    public var description: String? { __data["description"] }
                  }
                }

                /// CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Media
                ///
                /// Parent Type: `HotelMediaContent`
                public struct Media: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.HotelMediaContent }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("primaryImage", PrimaryImage?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Media.self
                  ] }

                  /// The primary image of the property from DAC API
                  public var primaryImage: PrimaryImage? { __data["primaryImage"] }

                  /// CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Media.PrimaryImage
                  ///
                  /// Parent Type: `ProductImageConnection`
                  public struct PrimaryImage: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnection }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("edges", [Edge?]?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Media.PrimaryImage.self
                    ] }

                    public var edges: [Edge?]? { __data["edges"] }

                    /// CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Media.PrimaryImage.Edge
                    ///
                    /// Parent Type: `ProductImageConnectionEdge`
                    public struct Edge: LoyaltyUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImageConnectionEdge }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("node", Node?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Media.PrimaryImage.Edge.self
                      ] }

                      public var node: Node? { __data["node"] }

                      /// CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Media.PrimaryImage.Edge.Node
                      ///
                      /// Parent Type: `ProductImage`
                      public struct Node: LoyaltyUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ProductImage }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .field("imageUrls", ImageUrls?.self),
                          .field("imageSrc", String?.self),
                          .field("title", String?.self),
                          .field("caption", String?.self),
                          .field("isPrimary", Bool?.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Media.PrimaryImage.Edge.Node.self
                        ] }

                        public var imageUrls: ImageUrls? { __data["imageUrls"] }
                        public var imageSrc: String? { __data["imageSrc"] }
                        public var title: String? { __data["title"] }
                        public var caption: String? { __data["caption"] }
                        public var isPrimary: Bool? { __data["isPrimary"] }

                        /// CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Media.PrimaryImage.Edge.Node.ImageUrls
                        ///
                        /// Parent Type: `ImageRendition`
                        public struct ImageUrls: LoyaltyUXLGraph.SelectionSet {
                          @_spi(Unsafe) public let __data: DataDict
                          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ImageRendition }
                          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                            .field("__typename", String.self),
                            .field("classicHorizontal", String?.self),
                          ] }
                          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                            IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist.Property.AsHotel.Media.PrimaryImage.Edge.Node.ImageUrls.self
                          ] }

                          public var classicHorizontal: String? { __data["classicHorizontal"] }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }

        /// CustomerWishlist.AsWishlistNotInitialized
        ///
        /// Parent Type: `WishlistNotInitialized`
        public struct AsWishlistNotInitialized: LoyaltyUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaGuestWishlistsQuery.Data.CustomerWishlist
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.WishlistNotInitialized }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaStatusFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.self,
            IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistNotInitialized.self,
            IOSChinaStatusFragment.self
          ] }

          /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
          public var code: String { __data["code"] }
          /// httpStatus code like 422
          public var httpStatus: Int? { __data["httpStatus"] }
          /// Response message from API response
          public var messages: [Message] { __data["messages"] }
          /// Errors from MGP domain services
          public var errors: [Error_SelectionSet]? { __data["errors"] }
          /// DTT warnings
          public var warnings: [Warning]? { __data["warnings"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaStatusFragment: IOSChinaStatusFragment { _toFragment() }
          }

          public typealias Message = IOSChinaStatusFragment.Message

          public typealias Error_SelectionSet = IOSChinaStatusFragment.Error_SelectionSet

          public typealias Warning = IOSChinaStatusFragment.Warning
        }
      }
    }
  }

}