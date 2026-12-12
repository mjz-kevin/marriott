// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaPropertyBasicInfoFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaPropertyBasicInfoFragment on Hotel { __typename id basicInformation { __typename name brand { __typename id } hasFitness hasGolf hasSpa resort latitude longitude } policies { __typename petsAllowed } contactInformation { __typename address { __typename city stateProvince { __typename code } country { __typename code } } } reviews { __typename numberOfReviews { __typename count ratingSummary { __typename rating } } } media { __typename primaryImage { __typename edges { __typename node { __typename imageUrls { __typename classicHorizontal } imageSrc title caption isPrimary } } } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Hotel }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", LoyaltyUXLGraph.ID.self),
      .field("basicInformation", BasicInformation?.self),
      .field("policies", Policies?.self),
      .field("contactInformation", ContactInformation?.self),
      .field("reviews", Reviews?.self),
      .field("media", Media?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaPropertyBasicInfoFragment.self
    ] }

    /// Unique property code
    public var id: LoyaltyUXLGraph.ID { __data["id"] }
    /// Essential information about the property
    public var basicInformation: BasicInformation? { __data["basicInformation"] }
    /// Policies in place at the property
    public var policies: Policies? { __data["policies"] }
    /// Contact information for the property
    public var contactInformation: ContactInformation? { __data["contactInformation"] }
    /// Review of the property
    public var reviews: Reviews? { __data["reviews"] }
    /// Media content for the property
    public var media: Media? { __data["media"] }

    /// BasicInformation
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
        .field("hasFitness", Bool?.self),
        .field("hasGolf", Bool?.self),
        .field("hasSpa", Bool?.self),
        .field("resort", Bool?.self),
        .field("latitude", Double?.self),
        .field("longitude", Double?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyBasicInfoFragment.BasicInformation.self
      ] }

      /// Name of the property
      public var name: String { __data["name"] }
      /// Brand that the property is affiliated with
      public var brand: Brand { __data["brand"] }
      /// Whether this property has a fitness center?
      public var hasFitness: Bool? { __data["hasFitness"] }
      /// Whether this property has a golf course?
      public var hasGolf: Bool? { __data["hasGolf"] }
      /// Whether this property has a spa?
      public var hasSpa: Bool? { __data["hasSpa"] }
      /// Whether this property is a resort
      public var resort: Bool? { __data["resort"] }
      /// Latitude location of the property
      public var latitude: Double? { __data["latitude"] }
      /// Longitute location of the property
      public var longitude: Double? { __data["longitude"] }

      /// BasicInformation.Brand
      ///
      /// Parent Type: `Brand`
      public struct Brand: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Brand }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("id", LoyaltyUXLGraph.ID.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInfoFragment.BasicInformation.Brand.self
        ] }

        /// Brand identifier
        public var id: LoyaltyUXLGraph.ID { __data["id"] }
      }
    }

    /// Policies
    ///
    /// Parent Type: `PropertyPolicies`
    public struct Policies: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PropertyPolicies }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("petsAllowed", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyBasicInfoFragment.Policies.self
      ] }

      /// Are pets allowed on this property?
      public var petsAllowed: Bool? { __data["petsAllowed"] }
    }

    /// ContactInformation
    ///
    /// Parent Type: `PropertyContactInformation`
    public struct ContactInformation: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PropertyContactInformation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("address", Address?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyBasicInfoFragment.ContactInformation.self
      ] }

      /// Physical address of the property
      public var address: Address? { __data["address"] }

      /// ContactInformation.Address
      ///
      /// Parent Type: `PropertyAddress`
      public struct Address: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PropertyAddress }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("city", String?.self),
          .field("stateProvince", StateProvince?.self),
          .field("country", Country?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInfoFragment.ContactInformation.Address.self
        ] }

        /// City where property is located
        public var city: String? { __data["city"] }
        /// State or province where property is located
        public var stateProvince: StateProvince? { __data["stateProvince"] }
        /// Country where property is located
        public var country: Country? { __data["country"] }

        /// ContactInformation.Address.StateProvince
        ///
        /// Parent Type: `Lookup`
        public struct StateProvince: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInfoFragment.ContactInformation.Address.StateProvince.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
        }

        /// ContactInformation.Address.Country
        ///
        /// Parent Type: `Lookup`
        public struct Country: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInfoFragment.ContactInformation.Address.Country.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
        }
      }
    }

    /// Reviews
    ///
    /// Parent Type: `Reviews`
    public struct Reviews: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Reviews }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("numberOfReviews", NumberOfReviews?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyBasicInfoFragment.Reviews.self
      ] }

      /// Total number of reviews
      public var numberOfReviews: NumberOfReviews? { __data["numberOfReviews"] }

      /// Reviews.NumberOfReviews
      ///
      /// Parent Type: `ReviewContent`
      public struct NumberOfReviews: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ReviewContent }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("count", Double?.self),
          .field("ratingSummary", [RatingSummary?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInfoFragment.Reviews.NumberOfReviews.self
        ] }

        /// Total number of reviews, for example, '1290.0'
        public var count: Double? { __data["count"] }
        /// Summary of stars rated by guests for individual property features
        public var ratingSummary: [RatingSummary?]? { __data["ratingSummary"] }

        /// Reviews.NumberOfReviews.RatingSummary
        ///
        /// Parent Type: `PropertyFeatureRating`
        public struct RatingSummary: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PropertyFeatureRating }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("rating", Double?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInfoFragment.Reviews.NumberOfReviews.RatingSummary.self
          ] }

          /// Stars value of rating
          public var rating: Double? { __data["rating"] }
        }
      }
    }

    /// Media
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
        IOSChinaPropertyBasicInfoFragment.Media.self
      ] }

      /// The primary image of the property from DAC API
      public var primaryImage: PrimaryImage? { __data["primaryImage"] }

      /// Media.PrimaryImage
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
          IOSChinaPropertyBasicInfoFragment.Media.PrimaryImage.self
        ] }

        public var edges: [Edge?]? { __data["edges"] }

        /// Media.PrimaryImage.Edge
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
            IOSChinaPropertyBasicInfoFragment.Media.PrimaryImage.Edge.self
          ] }

          public var node: Node? { __data["node"] }

          /// Media.PrimaryImage.Edge.Node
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
              IOSChinaPropertyBasicInfoFragment.Media.PrimaryImage.Edge.Node.self
            ] }

            public var imageUrls: ImageUrls? { __data["imageUrls"] }
            public var imageSrc: String? { __data["imageSrc"] }
            public var title: String? { __data["title"] }
            public var caption: String? { __data["caption"] }
            public var isPrimary: Bool? { __data["isPrimary"] }

            /// Media.PrimaryImage.Edge.Node.ImageUrls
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
                IOSChinaPropertyBasicInfoFragment.Media.PrimaryImage.Edge.Node.ImageUrls.self
              ] }

              public var classicHorizontal: String? { __data["classicHorizontal"] }
            }
          }
        }
      }
    }
  }

}