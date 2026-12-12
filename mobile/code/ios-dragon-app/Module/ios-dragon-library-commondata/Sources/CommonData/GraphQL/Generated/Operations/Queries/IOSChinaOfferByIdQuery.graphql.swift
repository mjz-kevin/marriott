// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaOfferByIdQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaOfferByIdQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaOfferByIdQuery($offerId: String!, $limit: Int, $isMediaFromDac: Boolean!, $facets: OffersSearchFacetInput, $offset: Int!) { offerById(id: $offerId) { __typename ... on Offer { ...iOSChinaOfferFragment url offerType parentOfferType descriptionTeaser termsAndConditions additionalTerms needToKnow description minimumStay stayStartDate stayEndDate clusterCode participatingProperties(limit: $limit, facets: $facets, offset: $offset) { __typename properties { __typename id basicInformation { __typename brand { __typename id } } } } } ... on CustomerNotEligibleError { code httpStatus } ... on CustomerSignInRequiredError { code httpStatus } } }"#,
        fragments: [IOSChinaOfferFragment.self]
      ))

    public var offerId: String
    public var limit: GraphQLNullable<Int32>
    public var isMediaFromDac: Bool
    public var facets: GraphQLNullable<OffersSearchFacetInput>
    public var offset: Int32

    public init(
      offerId: String,
      limit: GraphQLNullable<Int32>,
      isMediaFromDac: Bool,
      facets: GraphQLNullable<OffersSearchFacetInput>,
      offset: Int32
    ) {
      self.offerId = offerId
      self.limit = limit
      self.isMediaFromDac = isMediaFromDac
      self.facets = facets
      self.offset = offset
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "offerId": offerId,
      "limit": limit,
      "isMediaFromDac": isMediaFromDac,
      "facets": facets,
      "offset": offset
    ] }

    public struct Data: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("offerById", OfferById?.self, arguments: ["id": .variable("offerId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaOfferByIdQuery.Data.self
      ] }

      /// Retrieve a single promotional offer by offer ID (includes support for gated offers)
      @available(*, deprecated, message: "Use marketing.offers.offersFromMbopLightning instead")
      public var offerById: OfferById? { __data["offerById"] }

      /// OfferById
      ///
      /// Parent Type: `OfferByIdResponse`
      public struct OfferById: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Unions.OfferByIdResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsOffer.self),
          .inlineFragment(AsCustomerNotEligibleError.self),
          .inlineFragment(AsCustomerSignInRequiredError.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaOfferByIdQuery.Data.OfferById.self
        ] }

        public var asOffer: AsOffer? { _asInlineFragment() }
        public var asCustomerNotEligibleError: AsCustomerNotEligibleError? { _asInlineFragment() }
        public var asCustomerSignInRequiredError: AsCustomerSignInRequiredError? { _asInlineFragment() }

        /// OfferById.AsOffer
        ///
        /// Parent Type: `Offer`
        public struct AsOffer: UXLCommonGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaOfferByIdQuery.Data.OfferById
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Offer }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("url", String.self),
            .field("offerType", String?.self),
            .field("parentOfferType", String?.self),
            .field("descriptionTeaser", String?.self),
            .field("termsAndConditions", String?.self),
            .field("additionalTerms", String?.self),
            .field("needToKnow", [String]?.self),
            .field("description", String?.self),
            .field("minimumStay", Int?.self),
            .field("stayStartDate", UXLCommonGraph.Date?.self),
            .field("stayEndDate", UXLCommonGraph.Date?.self),
            .field("clusterCode", String?.self),
            .field("participatingProperties", ParticipatingProperties?.self, arguments: [
              "limit": .variable("limit"),
              "facets": .variable("facets"),
              "offset": .variable("offset")
            ]),
            .fragment(IOSChinaOfferFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaOfferByIdQuery.Data.OfferById.self,
            IOSChinaOfferByIdQuery.Data.OfferById.AsOffer.self,
            IOSChinaOfferFragment.self
          ] }

          /// Webpage where the offer can be found
          public var url: String { __data["url"] }
          /// Offer Type
          public var offerType: String? { __data["offerType"] }
          /// Parent offer type, like stay bases, non stay based
          public var parentOfferType: String? { __data["parentOfferType"] }
          /// Short summary of offer
          public var descriptionTeaser: String? { __data["descriptionTeaser"] }
          /// Terms and Conditions of offer
          public var termsAndConditions: String? { __data["termsAndConditions"] }
          /// More Terms and Conditions
          public var additionalTerms: String? { __data["additionalTerms"] }
          /// Important things to note about offer
          public var needToKnow: [String]? { __data["needToKnow"] }
          /// Textual explanation of the what the offer is
          public var description: String? { __data["description"] }
          /// Shortest number of nights the reservation can be
          public var minimumStay: Int? { __data["minimumStay"] }
          /// From which date a reservation be made for
          public var stayStartDate: UXLCommonGraph.Date? { __data["stayStartDate"] }
          /// Until which date can a reservation be made for
          public var stayEndDate: UXLCommonGraph.Date? { __data["stayEndDate"] }
          /// Promotional Code for the offer, used when speaking with Customer Engagement Center
          public var clusterCode: String? { __data["clusterCode"] }
          /// Properties participating in offer
          @available(*, deprecated, message: "Use associatedPropertiesAndRates instead.")
          public var participatingProperties: ParticipatingProperties? { __data["participatingProperties"] }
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

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaOfferFragment: IOSChinaOfferFragment { _toFragment() }
          }

          /// OfferById.AsOffer.ParticipatingProperties
          ///
          /// Parent Type: `ParticipatingProperties`
          public struct ParticipatingProperties: UXLCommonGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ParticipatingProperties }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("properties", [Property]?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaOfferByIdQuery.Data.OfferById.AsOffer.ParticipatingProperties.self
            ] }

            /// the property being extended from 'property' domain
            public var properties: [Property]? { __data["properties"] }

            /// OfferById.AsOffer.ParticipatingProperties.Property
            ///
            /// Parent Type: `Property`
            public struct Property: UXLCommonGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("id", UXLCommonGraph.ID.self),
                .field("basicInformation", BasicInformation?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaOfferByIdQuery.Data.OfferById.AsOffer.ParticipatingProperties.Property.self
              ] }

              /// Unique property code
              public var id: UXLCommonGraph.ID { __data["id"] }
              /// Essential information about the property
              public var basicInformation: BasicInformation? { __data["basicInformation"] }

              /// OfferById.AsOffer.ParticipatingProperties.Property.BasicInformation
              ///
              /// Parent Type: `PropertyBasicInformation`
              public struct BasicInformation: UXLCommonGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.PropertyBasicInformation }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("brand", Brand.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaOfferByIdQuery.Data.OfferById.AsOffer.ParticipatingProperties.Property.BasicInformation.self
                ] }

                /// Brand that the property is affiliated with
                public var brand: Brand { __data["brand"] }

                /// OfferById.AsOffer.ParticipatingProperties.Property.BasicInformation.Brand
                ///
                /// Parent Type: `Brand`
                public struct Brand: UXLCommonGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Brand }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("id", UXLCommonGraph.ID.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaOfferByIdQuery.Data.OfferById.AsOffer.ParticipatingProperties.Property.BasicInformation.Brand.self
                  ] }

                  /// Brand identifier
                  public var id: UXLCommonGraph.ID { __data["id"] }
                }
              }
            }
          }

          public typealias Media = IOSChinaOfferFragment.Media

          public typealias Photos = IOSChinaOfferFragment.Photos
        }

        /// OfferById.AsCustomerNotEligibleError
        ///
        /// Parent Type: `CustomerNotEligibleError`
        public struct AsCustomerNotEligibleError: UXLCommonGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaOfferByIdQuery.Data.OfferById
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.CustomerNotEligibleError }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("code", String.self),
            .field("httpStatus", Int?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaOfferByIdQuery.Data.OfferById.self,
            IOSChinaOfferByIdQuery.Data.OfferById.AsCustomerNotEligibleError.self
          ] }

          public var code: String { __data["code"] }
          public var httpStatus: Int? { __data["httpStatus"] }
        }

        /// OfferById.AsCustomerSignInRequiredError
        ///
        /// Parent Type: `CustomerSignInRequiredError`
        public struct AsCustomerSignInRequiredError: UXLCommonGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaOfferByIdQuery.Data.OfferById
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.CustomerSignInRequiredError }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("code", String.self),
            .field("httpStatus", Int?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaOfferByIdQuery.Data.OfferById.self,
            IOSChinaOfferByIdQuery.Data.OfferById.AsCustomerSignInRequiredError.self
          ] }

          public var code: String { __data["code"] }
          public var httpStatus: Int? { __data["httpStatus"] }
        }
      }
    }
  }

}