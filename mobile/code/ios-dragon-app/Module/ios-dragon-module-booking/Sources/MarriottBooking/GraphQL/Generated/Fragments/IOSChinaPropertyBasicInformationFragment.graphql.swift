// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaPropertyBasicInformationFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaPropertyBasicInformationFragment on Property { __typename id basicInformation { __typename bookable category currency gmtOffset hasSpa hasGolf hasFitness hasUniquePropertyLogo latitude longitude legalName maxNumberInRooms numberOfRooms name newProperty openingDate participateRewards resort isMax descriptions { __typename text type { __typename code description } } brand { __typename id name } } contactInformation { __typename address { __typename city country { __typename code description } line1 postalCode stateProvince { __typename code description } } contactNumbers { __typename phoneNumber { __typename original } type { __typename code description } } } reviews { __typename numberOfReviews { __typename count ratingSummary { __typename rating } } } acceptedPaymentMethods { __typename acceptedPaymentMethods { __typename asGuarantee asPayment type { __typename code description } } creditcards { __typename code description } } matchingSearchFacets { __typename dimension { __typename code } } ... on Hotel { media { __typename photoGallery { __typename ...iOSChinaMediaGalleryFragment } primaryImage { __typename ...iOSChinaProductImageFragment } } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.Property }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", BookingUXLGraph.ID.self),
      .field("basicInformation", BasicInformation?.self),
      .field("contactInformation", ContactInformation?.self),
      .field("reviews", Reviews?.self),
      .field("acceptedPaymentMethods", AcceptedPaymentMethods?.self),
      .field("matchingSearchFacets", [MatchingSearchFacet?]?.self),
      .inlineFragment(AsHotel.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaPropertyBasicInformationFragment.self
    ] }

    /// Unique property code
    public var id: BookingUXLGraph.ID { __data["id"] }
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

    public init(
      __typename: String,
      id: BookingUXLGraph.ID,
      basicInformation: BasicInformation? = nil,
      contactInformation: ContactInformation? = nil,
      reviews: Reviews? = nil,
      acceptedPaymentMethods: AcceptedPaymentMethods? = nil,
      matchingSearchFacets: [MatchingSearchFacet?]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": __typename,
        "id": id,
        "basicInformation": basicInformation._fieldData,
        "contactInformation": contactInformation._fieldData,
        "reviews": reviews._fieldData,
        "acceptedPaymentMethods": acceptedPaymentMethods._fieldData,
        "matchingSearchFacets": matchingSearchFacets._fieldData,
      ])
    }

    /// BasicInformation
    ///
    /// Parent Type: `PropertyBasicInformation`
    public struct BasicInformation: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.PropertyBasicInformation }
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
        .field("openingDate", BookingUXLGraph.Date?.self),
        .field("participateRewards", Bool?.self),
        .field("resort", Bool?.self),
        .field("isMax", Bool?.self),
        .field("descriptions", [Description?]?.self),
        .field("brand", Brand.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyBasicInformationFragment.BasicInformation.self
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
      public var openingDate: BookingUXLGraph.Date? { __data["openingDate"] }
      /// Whether this property participates in a rewards program
      public var participateRewards: Bool? { __data["participateRewards"] }
      /// Whether this property is a resort
      public var resort: Bool? { __data["resort"] }
      /// To identify if property is MAX
      public var isMax: Bool? { __data["isMax"] }
      /// Details that convey the appearance, characteristics, qualities, etc of the property
      public var descriptions: [Description?]? { __data["descriptions"] }
      /// Brand that the property is affiliated with
      public var brand: Brand { __data["brand"] }

      public init(
        __typename: String,
        bookable: Bool? = nil,
        category: Int? = nil,
        currency: String? = nil,
        gmtOffset: String? = nil,
        hasSpa: Bool? = nil,
        hasGolf: Bool? = nil,
        hasFitness: Bool? = nil,
        hasUniquePropertyLogo: Bool? = nil,
        latitude: Double? = nil,
        longitude: Double? = nil,
        legalName: String,
        maxNumberInRooms: Int? = nil,
        numberOfRooms: Int? = nil,
        name: String,
        newProperty: Bool? = nil,
        openingDate: BookingUXLGraph.Date? = nil,
        participateRewards: Bool? = nil,
        resort: Bool? = nil,
        isMax: Bool? = nil,
        descriptions: [Description?]? = nil,
        brand: Brand
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
          "bookable": bookable,
          "category": category,
          "currency": currency,
          "gmtOffset": gmtOffset,
          "hasSpa": hasSpa,
          "hasGolf": hasGolf,
          "hasFitness": hasFitness,
          "hasUniquePropertyLogo": hasUniquePropertyLogo,
          "latitude": latitude,
          "longitude": longitude,
          "legalName": legalName,
          "maxNumberInRooms": maxNumberInRooms,
          "numberOfRooms": numberOfRooms,
          "name": name,
          "newProperty": newProperty,
          "openingDate": openingDate,
          "participateRewards": participateRewards,
          "resort": resort,
          "isMax": isMax,
          "descriptions": descriptions._fieldData,
          "brand": brand._fieldData,
        ])
      }

      /// BasicInformation.Description
      ///
      /// Parent Type: `PropertyDescription`
      public struct Description: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.PropertyDescription }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("text", String?.self),
          .field("type", Type_SelectionSet?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInformationFragment.BasicInformation.Description.self
        ] }

        /// Words describing the property
        public var text: String? { __data["text"] }
        /// Kind of description, for example, 'shortDescription', 'longDescription'
        public var type: Type_SelectionSet? { __data["type"] }

        public init(
          text: String? = nil,
          type: Type_SelectionSet? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.PropertyDescription.typename,
            "text": text,
            "type": type._fieldData,
          ])
        }

        /// BasicInformation.Description.Type_SelectionSet
        ///
        /// Parent Type: `Lookup`
        public struct Type_SelectionSet: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("description", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInformationFragment.BasicInformation.Description.Type_SelectionSet.self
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
      }

      /// BasicInformation.Brand
      ///
      /// Parent Type: `Brand`
      public struct Brand: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Brand }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("id", BookingUXLGraph.ID.self),
          .field("name", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInformationFragment.BasicInformation.Brand.self
        ] }

        /// Brand identifier
        public var id: BookingUXLGraph.ID { __data["id"] }
        /// The name of the brand
        public var name: String? { __data["name"] }

        public init(
          id: BookingUXLGraph.ID,
          name: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.Brand.typename,
            "id": id,
            "name": name,
          ])
        }
      }
    }

    /// ContactInformation
    ///
    /// Parent Type: `PropertyContactInformation`
    public struct ContactInformation: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.PropertyContactInformation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("address", Address?.self),
        .field("contactNumbers", [ContactNumber?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyBasicInformationFragment.ContactInformation.self
      ] }

      /// Physical address of the property
      public var address: Address? { __data["address"] }
      /// Phone numbers to contact the property
      public var contactNumbers: [ContactNumber?]? { __data["contactNumbers"] }

      public init(
        address: Address? = nil,
        contactNumbers: [ContactNumber?]? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.PropertyContactInformation.typename,
          "address": address._fieldData,
          "contactNumbers": contactNumbers._fieldData,
        ])
      }

      /// ContactInformation.Address
      ///
      /// Parent Type: `PropertyAddress`
      public struct Address: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.PropertyAddress }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("city", String?.self),
          .field("country", Country?.self),
          .field("line1", String?.self),
          .field("postalCode", String?.self),
          .field("stateProvince", StateProvince?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInformationFragment.ContactInformation.Address.self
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

        public init(
          city: String? = nil,
          country: Country? = nil,
          line1: String? = nil,
          postalCode: String? = nil,
          stateProvince: StateProvince? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.PropertyAddress.typename,
            "city": city,
            "country": country._fieldData,
            "line1": line1,
            "postalCode": postalCode,
            "stateProvince": stateProvince._fieldData,
          ])
        }

        /// ContactInformation.Address.Country
        ///
        /// Parent Type: `Lookup`
        public struct Country: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("description", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInformationFragment.ContactInformation.Address.Country.self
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

        /// ContactInformation.Address.StateProvince
        ///
        /// Parent Type: `Lookup`
        public struct StateProvince: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("description", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInformationFragment.ContactInformation.Address.StateProvince.self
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
      }

      /// ContactInformation.ContactNumber
      ///
      /// Parent Type: `ContactNumber`
      public struct ContactNumber: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ContactNumber }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("phoneNumber", PhoneNumber?.self),
          .field("type", Type_SelectionSet?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInformationFragment.ContactInformation.ContactNumber.self
        ] }

        /// Phone number in different formats
        public var phoneNumber: PhoneNumber? { __data["phoneNumber"] }
        /// Phone type
        public var type: Type_SelectionSet? { __data["type"] }

        public init(
          phoneNumber: PhoneNumber? = nil,
          type: Type_SelectionSet? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.ContactNumber.typename,
            "phoneNumber": phoneNumber._fieldData,
            "type": type._fieldData,
          ])
        }

        /// ContactInformation.ContactNumber.PhoneNumber
        ///
        /// Parent Type: `PhoneNumber`
        public struct PhoneNumber: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.PhoneNumber }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("original", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInformationFragment.ContactInformation.ContactNumber.PhoneNumber.self
          ] }

          /// Original Phone number
          public var original: String? { __data["original"] }

          public init(
            original: String? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.PhoneNumber.typename,
              "original": original,
            ])
          }
        }

        /// ContactInformation.ContactNumber.Type_SelectionSet
        ///
        /// Parent Type: `Lookup`
        public struct Type_SelectionSet: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("description", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInformationFragment.ContactInformation.ContactNumber.Type_SelectionSet.self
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
      }
    }

    /// Reviews
    ///
    /// Parent Type: `Reviews`
    public struct Reviews: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Reviews }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("numberOfReviews", NumberOfReviews?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyBasicInformationFragment.Reviews.self
      ] }

      /// Total number of reviews
      public var numberOfReviews: NumberOfReviews? { __data["numberOfReviews"] }

      public init(
        numberOfReviews: NumberOfReviews? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.Reviews.typename,
          "numberOfReviews": numberOfReviews._fieldData,
        ])
      }

      /// Reviews.NumberOfReviews
      ///
      /// Parent Type: `ReviewContent`
      public struct NumberOfReviews: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ReviewContent }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("count", Double?.self),
          .field("ratingSummary", [RatingSummary?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInformationFragment.Reviews.NumberOfReviews.self
        ] }

        /// Total number of reviews, for example, '1290.0'
        public var count: Double? { __data["count"] }
        /// Summary of stars rated by guests for individual property features
        public var ratingSummary: [RatingSummary?]? { __data["ratingSummary"] }

        public init(
          count: Double? = nil,
          ratingSummary: [RatingSummary?]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.ReviewContent.typename,
            "count": count,
            "ratingSummary": ratingSummary._fieldData,
          ])
        }

        /// Reviews.NumberOfReviews.RatingSummary
        ///
        /// Parent Type: `PropertyFeatureRating`
        public struct RatingSummary: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.PropertyFeatureRating }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("rating", Double?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInformationFragment.Reviews.NumberOfReviews.RatingSummary.self
          ] }

          /// Stars value of rating
          public var rating: Double? { __data["rating"] }

          public init(
            rating: Double? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.PropertyFeatureRating.typename,
              "rating": rating,
            ])
          }
        }
      }
    }

    /// AcceptedPaymentMethods
    ///
    /// Parent Type: `PropertyAcceptedPaymentMethods`
    public struct AcceptedPaymentMethods: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.PropertyAcceptedPaymentMethods }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("acceptedPaymentMethods", [AcceptedPaymentMethod?]?.self),
        .field("creditcards", [Creditcard?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyBasicInformationFragment.AcceptedPaymentMethods.self
      ] }

      /// Accepted payment methods
      public var acceptedPaymentMethods: [AcceptedPaymentMethod?]? { __data["acceptedPaymentMethods"] }
      /// Accepted credit card brands
      public var creditcards: [Creditcard?]? { __data["creditcards"] }

      public init(
        acceptedPaymentMethods: [AcceptedPaymentMethod?]? = nil,
        creditcards: [Creditcard?]? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.PropertyAcceptedPaymentMethods.typename,
          "acceptedPaymentMethods": acceptedPaymentMethods._fieldData,
          "creditcards": creditcards._fieldData,
        ])
      }

      /// AcceptedPaymentMethods.AcceptedPaymentMethod
      ///
      /// Parent Type: `PropertyAcceptedPaymentMethod`
      public struct AcceptedPaymentMethod: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.PropertyAcceptedPaymentMethod }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("asGuarantee", Bool?.self),
          .field("asPayment", Bool?.self),
          .field("type", Type_SelectionSet?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInformationFragment.AcceptedPaymentMethods.AcceptedPaymentMethod.self
        ] }

        /// Method can be use as a guarantee for future payment
        public var asGuarantee: Bool? { __data["asGuarantee"] }
        /// Method can be used as payment
        public var asPayment: Bool? { __data["asPayment"] }
        /// Payment method type
        public var type: Type_SelectionSet? { __data["type"] }

        public init(
          asGuarantee: Bool? = nil,
          asPayment: Bool? = nil,
          type: Type_SelectionSet? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.PropertyAcceptedPaymentMethod.typename,
            "asGuarantee": asGuarantee,
            "asPayment": asPayment,
            "type": type._fieldData,
          ])
        }

        /// AcceptedPaymentMethods.AcceptedPaymentMethod.Type_SelectionSet
        ///
        /// Parent Type: `Lookup`
        public struct Type_SelectionSet: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("description", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInformationFragment.AcceptedPaymentMethods.AcceptedPaymentMethod.Type_SelectionSet.self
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
      }

      /// AcceptedPaymentMethods.Creditcard
      ///
      /// Parent Type: `Lookup`
      public struct Creditcard: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("code", String.self),
          .field("description", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInformationFragment.AcceptedPaymentMethods.Creditcard.self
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
    }

    /// MatchingSearchFacet
    ///
    /// Parent Type: `PropertySearchFacetMatch`
    public struct MatchingSearchFacet: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.PropertySearchFacetMatch }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("dimension", Dimension?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyBasicInformationFragment.MatchingSearchFacet.self
      ] }

      /// Dimension of property search facet match
      public var dimension: Dimension? { __data["dimension"] }

      public init(
        dimension: Dimension? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.PropertySearchFacetMatch.typename,
          "dimension": dimension._fieldData,
        ])
      }

      /// MatchingSearchFacet.Dimension
      ///
      /// Parent Type: `LocalizedLookup`
      public struct Dimension: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.LocalizedLookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("code", String.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInformationFragment.MatchingSearchFacet.Dimension.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }

        public init(
          code: String
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.LocalizedLookup.typename,
            "code": code,
          ])
        }
      }
    }

    /// AsHotel
    ///
    /// Parent Type: `Hotel`
    public struct AsHotel: BookingUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaPropertyBasicInformationFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Hotel }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("media", Media?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyBasicInformationFragment.self,
        IOSChinaPropertyBasicInformationFragment.AsHotel.self
      ] }

      /// Media content for the property
      public var media: Media? { __data["media"] }
      /// Unique property code
      public var id: BookingUXLGraph.ID { __data["id"] }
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

      public init(
        media: Media? = nil,
        id: BookingUXLGraph.ID,
        basicInformation: BasicInformation? = nil,
        contactInformation: ContactInformation? = nil,
        reviews: Reviews? = nil,
        acceptedPaymentMethods: AcceptedPaymentMethods? = nil,
        matchingSearchFacets: [MatchingSearchFacet?]? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.Hotel.typename,
          "media": media._fieldData,
          "id": id,
          "basicInformation": basicInformation._fieldData,
          "contactInformation": contactInformation._fieldData,
          "reviews": reviews._fieldData,
          "acceptedPaymentMethods": acceptedPaymentMethods._fieldData,
          "matchingSearchFacets": matchingSearchFacets._fieldData,
        ])
      }

      /// AsHotel.Media
      ///
      /// Parent Type: `HotelMediaContent`
      public struct Media: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelMediaContent }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("photoGallery", PhotoGallery?.self),
          .field("primaryImage", PrimaryImage?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInformationFragment.AsHotel.Media.self
        ] }

        /// Property Images from DAC API
        public var photoGallery: PhotoGallery? { __data["photoGallery"] }
        /// The primary image of the property from DAC API
        public var primaryImage: PrimaryImage? { __data["primaryImage"] }

        public init(
          photoGallery: PhotoGallery? = nil,
          primaryImage: PrimaryImage? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelMediaContent.typename,
            "photoGallery": photoGallery._fieldData,
            "primaryImage": primaryImage._fieldData,
          ])
        }

        /// AsHotel.Media.PhotoGallery
        ///
        /// Parent Type: `PhotoGalleryImageConnection`
        public struct PhotoGallery: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.PhotoGalleryImageConnection }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaMediaGalleryFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInformationFragment.AsHotel.Media.PhotoGallery.self,
            IOSChinaMediaGalleryFragment.self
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
          public var villas: Villas? { __data["villas"] }
          public var weddings: Weddings? { __data["weddings"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaMediaGalleryFragment: IOSChinaMediaGalleryFragment { _toFragment() }
          }

          public init(
            activities: Activities? = nil,
            dining: Dining? = nil,
            guestRoomFloorPlan: GuestRoomFloorPlan? = nil,
            guestRooms: GuestRooms? = nil,
            hotelView: HotelView? = nil,
            eventsAndMeetings: EventsAndMeetings? = nil,
            features: Features? = nil,
            golf: Golf? = nil,
            nearbyAttractions: NearbyAttractions? = nil,
            recreationAndFitness: RecreationAndFitness? = nil,
            services: Services? = nil,
            spa: Spa? = nil,
            suites: Suites? = nil,
            villas: Villas? = nil,
            weddings: Weddings? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.PhotoGalleryImageConnection.typename,
              "activities": activities._fieldData,
              "dining": dining._fieldData,
              "guestRoomFloorPlan": guestRoomFloorPlan._fieldData,
              "guestRooms": guestRooms._fieldData,
              "hotelView": hotelView._fieldData,
              "eventsAndMeetings": eventsAndMeetings._fieldData,
              "features": features._fieldData,
              "golf": golf._fieldData,
              "nearbyAttractions": nearbyAttractions._fieldData,
              "recreationAndFitness": recreationAndFitness._fieldData,
              "services": services._fieldData,
              "spa": spa._fieldData,
              "suites": suites._fieldData,
              "villas": villas._fieldData,
              "weddings": weddings._fieldData,
            ])
          }

          public typealias Activities = IOSChinaMediaGalleryFragment.Activities

          public typealias Dining = IOSChinaMediaGalleryFragment.Dining

          public typealias GuestRoomFloorPlan = IOSChinaMediaGalleryFragment.GuestRoomFloorPlan

          public typealias GuestRooms = IOSChinaMediaGalleryFragment.GuestRooms

          public typealias HotelView = IOSChinaMediaGalleryFragment.HotelView

          public typealias EventsAndMeetings = IOSChinaMediaGalleryFragment.EventsAndMeetings

          public typealias Features = IOSChinaMediaGalleryFragment.Features

          public typealias Golf = IOSChinaMediaGalleryFragment.Golf

          public typealias NearbyAttractions = IOSChinaMediaGalleryFragment.NearbyAttractions

          public typealias RecreationAndFitness = IOSChinaMediaGalleryFragment.RecreationAndFitness

          public typealias Services = IOSChinaMediaGalleryFragment.Services

          public typealias Spa = IOSChinaMediaGalleryFragment.Spa

          public typealias Suites = IOSChinaMediaGalleryFragment.Suites

          public typealias Villas = IOSChinaMediaGalleryFragment.Villas

          public typealias Weddings = IOSChinaMediaGalleryFragment.Weddings
        }

        /// AsHotel.Media.PrimaryImage
        ///
        /// Parent Type: `ProductImageConnection`
        public struct PrimaryImage: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ProductImageConnection }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaProductImageFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInformationFragment.AsHotel.Media.PrimaryImage.self,
            IOSChinaProductImageFragment.self
          ] }

          public var edges: [Edge?]? { __data["edges"] }
          /// Photo gallery lookup description
          public var description: String? { __data["description"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaProductImageFragment: IOSChinaProductImageFragment { _toFragment() }
          }

          public init(
            edges: [Edge?]? = nil,
            description: String? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.ProductImageConnection.typename,
              "edges": edges._fieldData,
              "description": description,
            ])
          }

          public typealias Edge = IOSChinaProductImageFragment.Edge
        }
      }

      public typealias BasicInformation = IOSChinaPropertyBasicInformationFragment.BasicInformation

      public typealias ContactInformation = IOSChinaPropertyBasicInformationFragment.ContactInformation

      public typealias Reviews = IOSChinaPropertyBasicInformationFragment.Reviews

      public typealias AcceptedPaymentMethods = IOSChinaPropertyBasicInformationFragment.AcceptedPaymentMethods

      public typealias MatchingSearchFacet = IOSChinaPropertyBasicInformationFragment.MatchingSearchFacet
    }
  }

}