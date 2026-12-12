// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaPropertyInformationFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaPropertyInformationFragment on Property { __typename id basicInformation { __typename bookable category currency gmtOffset hasSpa hasGolf hasFitness hasUniquePropertyLogo latitude longitude legalName maxNumberInRooms numberOfRooms name newProperty openingDate participateRewards resort isMax roomRenovation descriptions { __typename text type { __typename code description } } brand { __typename id name } } contactInformation { __typename address { __typename city country { __typename code description } line1 postalCode stateProvince { __typename code description } } contactNumbers { __typename phoneNumber { __typename original } type { __typename code description } } } reviews { __typename numberOfReviews { __typename count ratingSummary { __typename rating } } } acceptedPaymentMethods { __typename acceptedPaymentMethods { __typename asGuarantee asPayment type { __typename code description } } creditcards { __typename code description } } matchingSearchFacets { __typename dimension { __typename code } } ... on Hotel { media { __typename photoGallery { __typename ...iOSChinaCommonDataMediaGalleryFragment } primaryImage { __typename ...iOSChinaCommonDataProductImageFragment } } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", UXLCommonGraph.ID.self),
      .field("basicInformation", BasicInformation?.self),
      .field("contactInformation", ContactInformation?.self),
      .field("reviews", Reviews?.self),
      .field("acceptedPaymentMethods", AcceptedPaymentMethods?.self),
      .field("matchingSearchFacets", [MatchingSearchFacet?]?.self),
      .inlineFragment(AsHotel.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaPropertyInformationFragment.self
    ] }

    /// Unique property code
    public var id: UXLCommonGraph.ID { __data["id"] }
    /// Essential information about the property
    public var basicInformation: BasicInformation? { __data["basicInformation"] }
    /// Contact information for the property
    public var contactInformation: ContactInformation? { __data["contactInformation"] }
    /// Review of the property
    public var reviews: Reviews? { __data["reviews"] }
    /// Types of payment methods that can be used to pay at this property, for example credit cards.
    public var acceptedPaymentMethods: AcceptedPaymentMethods? { __data["acceptedPaymentMethods"] }
    /// Search facets tagged to the property
    public var matchingSearchFacets: [MatchingSearchFacet?]? { __data["matchingSearchFacets"] }

    public var asHotel: AsHotel? { _asInlineFragment() }

    /// BasicInformation
    ///
    /// Parent Type: `PropertyBasicInformation`
    public struct BasicInformation: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.PropertyBasicInformation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("bookable", Bool?.self),
        .field("category", Int?.self),
        .field("currency", String?.self),
        .field("gmtOffset", String?.self),
        .field("hasSpa", Bool?.self),
        .field("hasGolf", Bool?.self),
        .field("hasFitness", Bool?.self),
        .field("hasUniquePropertyLogo", Bool?.self),
        .field("latitude", Double?.self),
        .field("longitude", Double?.self),
        .field("legalName", String.self),
        .field("maxNumberInRooms", Int?.self),
        .field("numberOfRooms", Int?.self),
        .field("name", String.self),
        .field("newProperty", Bool?.self),
        .field("openingDate", UXLCommonGraph.Date?.self),
        .field("participateRewards", Bool?.self),
        .field("resort", Bool?.self),
        .field("isMax", Bool?.self),
        .field("roomRenovation", String?.self),
        .field("descriptions", [Description?]?.self),
        .field("brand", Brand.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyInformationFragment.BasicInformation.self
      ] }

      /// Whether the property is accepting reservations
      public var bookable: Bool? { __data["bookable"] }
      /// Level of the property's classification
      public var category: Int? { __data["category"] }
      /// Primary currency the property accepts
      public var currency: String? { __data["currency"] }
      /// GMT time offset of the property
      public var gmtOffset: String? { __data["gmtOffset"] }
      /// Whether this property has a spa?
      public var hasSpa: Bool? { __data["hasSpa"] }
      /// Whether this property has a golf course?
      public var hasGolf: Bool? { __data["hasGolf"] }
      /// Whether this property has a fitness center?
      public var hasFitness: Bool? { __data["hasFitness"] }
      /// Whether the property has it's own logo
      public var hasUniquePropertyLogo: Bool? { __data["hasUniquePropertyLogo"] }
      /// Latitude location of the property
      public var latitude: Double? { __data["latitude"] }
      /// Longitute location of the property
      public var longitude: Double? { __data["longitude"] }
      /// Legal Name of the property
      public var legalName: String { __data["legalName"] }
      /// Maximum number of occupants in a room
      public var maxNumberInRooms: Int? { __data["maxNumberInRooms"] }
      /// Number of rooms the property supports
      public var numberOfRooms: Int? { __data["numberOfRooms"] }
      /// Name of the property
      public var name: String { __data["name"] }
      /// Whether the property recently started operations
      public var newProperty: Bool? { __data["newProperty"] }
      /// Date the property officially opened for business
      public var openingDate: UXLCommonGraph.Date? { __data["openingDate"] }
      /// Whether this property participates in a rewards program
      public var participateRewards: Bool? { __data["participateRewards"] }
      /// Whether this property is a resort
      public var resort: Bool? { __data["resort"] }
      /// To identify if property is MAX
      public var isMax: Bool? { __data["isMax"] }
      /// Room renovation details
      public var roomRenovation: String? { __data["roomRenovation"] }
      /// Details that convey the appearance, characteristics, qualities, etc of the property
      public var descriptions: [Description?]? { __data["descriptions"] }
      /// Brand that the property is affiliated with
      public var brand: Brand { __data["brand"] }

      /// BasicInformation.Description
      ///
      /// Parent Type: `PropertyDescription`
      public struct Description: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyDescription }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("text", String?.self),
          .field("type", Type_SelectionSet?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyInformationFragment.BasicInformation.Description.self
        ] }

        /// Words describing the property
        public var text: String? { __data["text"] }
        /// Kind of description, for example, 'shortDescription', 'longDescription'
        public var type: Type_SelectionSet? { __data["type"] }

        /// BasicInformation.Description.Type_SelectionSet
        ///
        /// Parent Type: `Lookup`
        public struct Type_SelectionSet: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("description", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyInformationFragment.BasicInformation.Description.Type_SelectionSet.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
          /// In-language description
          public var description: String? { __data["description"] }
        }
      }

      /// BasicInformation.Brand
      ///
      /// Parent Type: `Brand`
      public struct Brand: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Brand }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("id", UXLCommonGraph.ID.self),
          .field("name", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyInformationFragment.BasicInformation.Brand.self
        ] }

        /// Brand identifier
        public var id: UXLCommonGraph.ID { __data["id"] }
        /// The name of the brand
        public var name: String? { __data["name"] }
      }
    }

    /// ContactInformation
    ///
    /// Parent Type: `PropertyContactInformation`
    public struct ContactInformation: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyContactInformation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("address", Address?.self),
        .field("contactNumbers", [ContactNumber?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyInformationFragment.ContactInformation.self
      ] }

      /// Physical address of the property
      public var address: Address? { __data["address"] }
      /// Phone numbers to contact the property
      public var contactNumbers: [ContactNumber?]? { __data["contactNumbers"] }

      /// ContactInformation.Address
      ///
      /// Parent Type: `PropertyAddress`
      public struct Address: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyAddress }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("city", String?.self),
          .field("country", Country?.self),
          .field("line1", String?.self),
          .field("postalCode", String?.self),
          .field("stateProvince", StateProvince?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyInformationFragment.ContactInformation.Address.self
        ] }

        /// City where property is located
        public var city: String? { __data["city"] }
        /// Country where property is located
        public var country: Country? { __data["country"] }
        /// First part of the address, for example, '10400 Fernwood Road'
        public var line1: String? { __data["line1"] }
        /// Postal (Zip) Code of property
        public var postalCode: String? { __data["postalCode"] }
        /// State or province where property is located
        public var stateProvince: StateProvince? { __data["stateProvince"] }

        /// ContactInformation.Address.Country
        ///
        /// Parent Type: `Lookup`
        public struct Country: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("description", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyInformationFragment.ContactInformation.Address.Country.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
          /// In-language description
          public var description: String? { __data["description"] }
        }

        /// ContactInformation.Address.StateProvince
        ///
        /// Parent Type: `Lookup`
        public struct StateProvince: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("description", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyInformationFragment.ContactInformation.Address.StateProvince.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
          /// In-language description
          public var description: String? { __data["description"] }
        }
      }

      /// ContactInformation.ContactNumber
      ///
      /// Parent Type: `ContactNumber`
      public struct ContactNumber: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ContactNumber }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("phoneNumber", PhoneNumber?.self),
          .field("type", Type_SelectionSet?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyInformationFragment.ContactInformation.ContactNumber.self
        ] }

        /// Phone number in different formats
        public var phoneNumber: PhoneNumber? { __data["phoneNumber"] }
        /// Phone type
        public var type: Type_SelectionSet? { __data["type"] }

        /// ContactInformation.ContactNumber.PhoneNumber
        ///
        /// Parent Type: `PhoneNumber`
        public struct PhoneNumber: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PhoneNumber }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("original", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyInformationFragment.ContactInformation.ContactNumber.PhoneNumber.self
          ] }

          /// Original Phone number
          public var original: String? { __data["original"] }
        }

        /// ContactInformation.ContactNumber.Type_SelectionSet
        ///
        /// Parent Type: `Lookup`
        public struct Type_SelectionSet: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("description", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyInformationFragment.ContactInformation.ContactNumber.Type_SelectionSet.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
          /// In-language description
          public var description: String? { __data["description"] }
        }
      }
    }

    /// Reviews
    ///
    /// Parent Type: `Reviews`
    public struct Reviews: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Reviews }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("numberOfReviews", NumberOfReviews?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyInformationFragment.Reviews.self
      ] }

      /// Total number of reviews
      public var numberOfReviews: NumberOfReviews? { __data["numberOfReviews"] }

      /// Reviews.NumberOfReviews
      ///
      /// Parent Type: `ReviewContent`
      public struct NumberOfReviews: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ReviewContent }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("count", Double?.self),
          .field("ratingSummary", [RatingSummary?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyInformationFragment.Reviews.NumberOfReviews.self
        ] }

        /// Total number of reviews, for example, '1290.0'
        public var count: Double? { __data["count"] }
        /// Summary of stars rated by guests for individual property features
        public var ratingSummary: [RatingSummary?]? { __data["ratingSummary"] }

        /// Reviews.NumberOfReviews.RatingSummary
        ///
        /// Parent Type: `PropertyFeatureRating`
        public struct RatingSummary: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyFeatureRating }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("rating", Double?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyInformationFragment.Reviews.NumberOfReviews.RatingSummary.self
          ] }

          /// Stars value of rating
          public var rating: Double? { __data["rating"] }
        }
      }
    }

    /// AcceptedPaymentMethods
    ///
    /// Parent Type: `PropertyAcceptedPaymentMethods`
    public struct AcceptedPaymentMethods: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyAcceptedPaymentMethods }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("acceptedPaymentMethods", [AcceptedPaymentMethod?]?.self),
        .field("creditcards", [Creditcard?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyInformationFragment.AcceptedPaymentMethods.self
      ] }

      /// Accepted payment methods
      public var acceptedPaymentMethods: [AcceptedPaymentMethod?]? { __data["acceptedPaymentMethods"] }
      /// Accepted credit card brands
      public var creditcards: [Creditcard?]? { __data["creditcards"] }

      /// AcceptedPaymentMethods.AcceptedPaymentMethod
      ///
      /// Parent Type: `PropertyAcceptedPaymentMethod`
      public struct AcceptedPaymentMethod: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyAcceptedPaymentMethod }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("asGuarantee", Bool?.self),
          .field("asPayment", Bool?.self),
          .field("type", Type_SelectionSet?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyInformationFragment.AcceptedPaymentMethods.AcceptedPaymentMethod.self
        ] }

        /// Method can be use as a guarantee for future payment
        public var asGuarantee: Bool? { __data["asGuarantee"] }
        /// Method can be used as payment
        public var asPayment: Bool? { __data["asPayment"] }
        /// Payment method type
        public var type: Type_SelectionSet? { __data["type"] }

        /// AcceptedPaymentMethods.AcceptedPaymentMethod.Type_SelectionSet
        ///
        /// Parent Type: `Lookup`
        public struct Type_SelectionSet: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("description", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyInformationFragment.AcceptedPaymentMethods.AcceptedPaymentMethod.Type_SelectionSet.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
          /// In-language description
          public var description: String? { __data["description"] }
        }
      }

      /// AcceptedPaymentMethods.Creditcard
      ///
      /// Parent Type: `Lookup`
      public struct Creditcard: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("code", String.self),
          .field("description", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyInformationFragment.AcceptedPaymentMethods.Creditcard.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
        /// In-language description
        public var description: String? { __data["description"] }
      }
    }

    /// MatchingSearchFacet
    ///
    /// Parent Type: `PropertySearchFacetMatch`
    public struct MatchingSearchFacet: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertySearchFacetMatch }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("dimension", Dimension?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyInformationFragment.MatchingSearchFacet.self
      ] }

      /// Dimension of property search facet match
      public var dimension: Dimension? { __data["dimension"] }

      /// MatchingSearchFacet.Dimension
      ///
      /// Parent Type: `LocalizedLookup`
      public struct Dimension: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.LocalizedLookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("code", String.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyInformationFragment.MatchingSearchFacet.Dimension.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
      }
    }

    /// AsHotel
    ///
    /// Parent Type: `Hotel`
    public struct AsHotel: UXLCommonGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaPropertyInformationFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Hotel }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("media", Media?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyInformationFragment.self,
        IOSChinaPropertyInformationFragment.AsHotel.self
      ] }

      /// Media content for the property
      public var media: Media? { __data["media"] }
      /// Unique property code
      public var id: UXLCommonGraph.ID { __data["id"] }
      /// Essential information about the property
      public var basicInformation: BasicInformation? { __data["basicInformation"] }
      /// Contact information for the property
      public var contactInformation: ContactInformation? { __data["contactInformation"] }
      /// Review of the property
      public var reviews: Reviews? { __data["reviews"] }
      /// Types of payment methods that can be used to pay at this property, for example credit cards.
      public var acceptedPaymentMethods: AcceptedPaymentMethods? { __data["acceptedPaymentMethods"] }
      /// Search facets tagged to the property
      public var matchingSearchFacets: [MatchingSearchFacet?]? { __data["matchingSearchFacets"] }

      /// AsHotel.Media
      ///
      /// Parent Type: `HotelMediaContent`
      public struct Media: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.HotelMediaContent }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("photoGallery", PhotoGallery?.self),
          .field("primaryImage", PrimaryImage?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyInformationFragment.AsHotel.Media.self
        ] }

        /// Property Images from DAC API
        public var photoGallery: PhotoGallery? { __data["photoGallery"] }
        /// The primary image of the property from DAC API
        public var primaryImage: PrimaryImage? { __data["primaryImage"] }

        /// AsHotel.Media.PhotoGallery
        ///
        /// Parent Type: `PhotoGalleryImageConnection`
        public struct PhotoGallery: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PhotoGalleryImageConnection }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaCommonDataMediaGalleryFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyInformationFragment.AsHotel.Media.PhotoGallery.self,
            IOSChinaCommonDataMediaGalleryFragment.self
          ] }

          public var activities: Activities? { __data["activities"] }
          public var dining: Dining? { __data["dining"] }
          public var guestRoomFloorPlan: GuestRoomFloorPlan? { __data["guestRoomFloorPlan"] }
          public var guestRooms: GuestRooms? { __data["guestRooms"] }
          public var hotelView: HotelView? { __data["hotelView"] }
          public var eventsAndMeetings: EventsAndMeetings? { __data["eventsAndMeetings"] }
          public var features: Features? { __data["features"] }
          public var golf: Golf? { __data["golf"] }
          public var nearbyAttractions: NearbyAttractions? { __data["nearbyAttractions"] }
          public var recreationAndFitness: RecreationAndFitness? { __data["recreationAndFitness"] }
          public var services: Services? { __data["services"] }
          public var spa: Spa? { __data["spa"] }
          public var suites: Suites? { __data["suites"] }
          public var videoTour: VideoTour? { __data["videoTour"] }
          public var villas: Villas? { __data["villas"] }
          public var weddings: Weddings? { __data["weddings"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaCommonDataMediaGalleryFragment: IOSChinaCommonDataMediaGalleryFragment { _toFragment() }
          }

          public typealias Activities = IOSChinaCommonDataMediaGalleryFragment.Activities

          public typealias Dining = IOSChinaCommonDataMediaGalleryFragment.Dining

          public typealias GuestRoomFloorPlan = IOSChinaCommonDataMediaGalleryFragment.GuestRoomFloorPlan

          public typealias GuestRooms = IOSChinaCommonDataMediaGalleryFragment.GuestRooms

          public typealias HotelView = IOSChinaCommonDataMediaGalleryFragment.HotelView

          public typealias EventsAndMeetings = IOSChinaCommonDataMediaGalleryFragment.EventsAndMeetings

          public typealias Features = IOSChinaCommonDataMediaGalleryFragment.Features

          public typealias Golf = IOSChinaCommonDataMediaGalleryFragment.Golf

          public typealias NearbyAttractions = IOSChinaCommonDataMediaGalleryFragment.NearbyAttractions

          public typealias RecreationAndFitness = IOSChinaCommonDataMediaGalleryFragment.RecreationAndFitness

          public typealias Services = IOSChinaCommonDataMediaGalleryFragment.Services

          public typealias Spa = IOSChinaCommonDataMediaGalleryFragment.Spa

          public typealias Suites = IOSChinaCommonDataMediaGalleryFragment.Suites

          public typealias VideoTour = IOSChinaCommonDataMediaGalleryFragment.VideoTour

          public typealias Villas = IOSChinaCommonDataMediaGalleryFragment.Villas

          public typealias Weddings = IOSChinaCommonDataMediaGalleryFragment.Weddings
        }

        /// AsHotel.Media.PrimaryImage
        ///
        /// Parent Type: `ProductImageConnection`
        public struct PrimaryImage: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ProductImageConnection }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaCommonDataProductImageFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyInformationFragment.AsHotel.Media.PrimaryImage.self,
            IOSChinaCommonDataProductImageFragment.self
          ] }

          public var edges: [Edge?]? { __data["edges"] }
          /// Photo gallery lookup description
          public var description: String? { __data["description"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaCommonDataProductImageFragment: IOSChinaCommonDataProductImageFragment { _toFragment() }
          }

          public typealias Edge = IOSChinaCommonDataProductImageFragment.Edge
        }
      }

      public typealias BasicInformation = IOSChinaPropertyInformationFragment.BasicInformation

      public typealias ContactInformation = IOSChinaPropertyInformationFragment.ContactInformation

      public typealias Reviews = IOSChinaPropertyInformationFragment.Reviews

      public typealias AcceptedPaymentMethods = IOSChinaPropertyInformationFragment.AcceptedPaymentMethods

      public typealias MatchingSearchFacet = IOSChinaPropertyInformationFragment.MatchingSearchFacet
    }
  }

}