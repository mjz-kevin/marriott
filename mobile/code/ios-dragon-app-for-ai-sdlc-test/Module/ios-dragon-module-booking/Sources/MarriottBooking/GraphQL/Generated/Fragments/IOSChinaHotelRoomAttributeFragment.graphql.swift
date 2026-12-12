// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomAttributeFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomAttributeFragment on HotelRoomAttribute { __typename id attributes { __typename accommodationCategory { __typename ...iOSChinaLookupFragment } category { __typename ...iOSChinaLookupFragment } description id } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomAttribute }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", String?.self),
      .field("attributes", [Attribute?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomAttributeFragment.self
    ] }

    /// Room Id
    public var id: String? { __data["id"] }
    /// Room sub-attributes
    public var attributes: [Attribute?]? { __data["attributes"] }

    public init(
      id: String? = nil,
      attributes: [Attribute?]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoomAttribute.typename,
        "id": id,
        "attributes": attributes._fieldData,
      ])
    }

    /// Attribute
    ///
    /// Parent Type: `HotelRoomSubAttribute`
    public struct Attribute: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomSubAttribute }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("accommodationCategory", AccommodationCategory?.self),
        .field("category", Category?.self),
        .field("description", String?.self),
        .field("id", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomAttributeFragment.Attribute.self
      ] }

      /// If category is 'Accomodation Type', accomodation category is returned, i.e. room, suite, bungalow, etc.
      public var accommodationCategory: AccommodationCategory? { __data["accommodationCategory"] }
      /// Attribute category, i.e. room type, view type, proximity type, bed type, etc.
      public var category: Category? { __data["category"] }
      /// Sub-attribute description, i.e. club lounge access, deluxe room
      public var description: String? { __data["description"] }
      /// Sub-attribute Id
      public var id: String? { __data["id"] }

      public init(
        accommodationCategory: AccommodationCategory? = nil,
        category: Category? = nil,
        description: String? = nil,
        id: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomSubAttribute.typename,
          "accommodationCategory": accommodationCategory._fieldData,
          "category": category._fieldData,
          "description": description,
          "id": id,
        ])
      }

      /// Attribute.AccommodationCategory
      ///
      /// Parent Type: `Lookup`
      public struct AccommodationCategory: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaLookupFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomAttributeFragment.Attribute.AccommodationCategory.self,
          IOSChinaLookupFragment.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
        /// In-language description
        public var description: String? { __data["description"] }
        /// The enumeration code for this lookup value
        public var enumCode: String? { __data["enumCode"] }
        /// In-language  label
        public var label: String? { __data["label"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaLookupFragment: IOSChinaLookupFragment { _toFragment() }
        }

        public init(
          code: String,
          description: String? = nil,
          enumCode: String? = nil,
          label: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.Lookup.typename,
            "code": code,
            "description": description,
            "enumCode": enumCode,
            "label": label,
          ])
        }
      }

      /// Attribute.Category
      ///
      /// Parent Type: `Lookup`
      public struct Category: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaLookupFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomAttributeFragment.Attribute.Category.self,
          IOSChinaLookupFragment.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
        /// In-language description
        public var description: String? { __data["description"] }
        /// The enumeration code for this lookup value
        public var enumCode: String? { __data["enumCode"] }
        /// In-language  label
        public var label: String? { __data["label"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaLookupFragment: IOSChinaLookupFragment { _toFragment() }
        }

        public init(
          code: String,
          description: String? = nil,
          enumCode: String? = nil,
          label: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.Lookup.typename,
            "code": code,
            "description": description,
            "enumCode": enumCode,
            "label": label,
          ])
        }
      }
    }
  }

}