// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaOfferFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaOfferFragment on Offer { __typename id title offerCategory bookingStartDate bookingEndDate numProperties media @include(if: $isMediaFromDac) { __typename primaryImage { __typename caption alternateDescription imageUrls { __typename classicHorizontal } } } photos @skip(if: $isMediaFromDac) { __typename images { __typename url } captions { __typename length caption } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Offer }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", UXLCommonGraph.ID.self),
      .field("title", String.self),
      .field("offerCategory", String?.self),
      .field("bookingStartDate", UXLCommonGraph.Date?.self),
      .field("bookingEndDate", UXLCommonGraph.Date?.self),
      .field("numProperties", Int?.self),
      .include(if: "isMediaFromDac", .field("media", Media?.self)),
      .include(if: !"isMediaFromDac", .field("photos", Photos?.self)),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaOfferFragment.self
    ] }

    /// Offer ID
    public var id: UXLCommonGraph.ID { __data["id"] }
    /// Short description of offer
    public var title: String { __data["title"] }
    /// Category of offer (example Hotel Offer)
    public var offerCategory: String? { __data["offerCategory"] }
    /// From which date can a user start booking this offer
    public var bookingStartDate: UXLCommonGraph.Date? { __data["bookingStartDate"] }
    /// Until which date can a user booking this offer
    public var bookingEndDate: UXLCommonGraph.Date? { __data["bookingEndDate"] }
    /// Number of properties participating in offer
    public var numProperties: Int? { __data["numProperties"] }
    /// DAC Images for offers
    public var media: Media? { __data["media"] }
    /// Pictures for this offer
    @available(*, deprecated, message: "Use media node instead.")
    public var photos: Photos? { __data["photos"] }

    /// Media
    ///
    /// Parent Type: `OfferMedia`
    public struct Media: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.OfferMedia }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("primaryImage", PrimaryImage?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaOfferFragment.Media.self
      ] }

      /// Primary Image
      public var primaryImage: PrimaryImage? { __data["primaryImage"] }

      /// Media.PrimaryImage
      ///
      /// Parent Type: `OfferImage`
      public struct PrimaryImage: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.OfferImage }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("caption", String?.self),
          .field("alternateDescription", String?.self),
          .field("imageUrls", ImageUrls?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaOfferFragment.Media.PrimaryImage.self
        ] }

        public var caption: String? { __data["caption"] }
        public var alternateDescription: String? { __data["alternateDescription"] }
        public var imageUrls: ImageUrls? { __data["imageUrls"] }

        /// Media.PrimaryImage.ImageUrls
        ///
        /// Parent Type: `ImageRendition`
        public struct ImageUrls: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ImageRendition }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("classicHorizontal", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaOfferFragment.Media.PrimaryImage.ImageUrls.self
          ] }

          public var classicHorizontal: String? { __data["classicHorizontal"] }
        }
      }
    }

    /// Photos
    ///
    /// Parent Type: `AdtImages`
    public struct Photos: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.AdtImages }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("images", [Image].self),
        .field("captions", [Caption?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaOfferFragment.Photos.self
      ] }

      /// metadata of the image
      public var images: [Image] { __data["images"] }
      /// captions associated with the image
      public var captions: [Caption?]? { __data["captions"] }

      /// Photos.Image
      ///
      /// Parent Type: `AdtImage`
      public struct Image: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.AdtImage }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("url", String.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaOfferFragment.Photos.Image.self
        ] }

        /// url where the image is located
        public var url: String { __data["url"] }
      }

      /// Photos.Caption
      ///
      /// Parent Type: `AdtImageCaption`
      public struct Caption: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.AdtImageCaption }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("length", String.self),
          .field("caption", String.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaOfferFragment.Photos.Caption.self
        ] }

        /// length of the image
        public var length: String { __data["length"] }
        /// caption of the image
        public var caption: String { __data["caption"] }
      }
    }
  }

}