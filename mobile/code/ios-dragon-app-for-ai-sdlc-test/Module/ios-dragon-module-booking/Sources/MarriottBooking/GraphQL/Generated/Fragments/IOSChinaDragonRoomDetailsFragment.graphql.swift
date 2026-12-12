// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaDragonRoomDetailsFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaDragonRoomDetailsFragment on HotelRoom { __typename descriptions { __typename name description details { __typename descriptions type { __typename ...iOSChinaLookupFragment } } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoom }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("descriptions", Descriptions?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaDragonRoomDetailsFragment.self
    ] }

    /// Hotel room descriptions
    public var descriptions: Descriptions? { __data["descriptions"] }

    public init(
      descriptions: Descriptions? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoom.typename,
        "descriptions": descriptions._fieldData,
      ])
    }

    /// Descriptions
    ///
    /// Parent Type: `HotelRoomDescriptions`
    public struct Descriptions: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomDescriptions }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("name", String?.self),
        .field("description", String?.self),
        .field("details", [Detail?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaDragonRoomDetailsFragment.Descriptions.self
      ] }

      /// Hotel room name
      public var name: String? { __data["name"] }
      /// Hotel room description
      public var description: String? { __data["description"] }
      /// Details for individual features of the hotel room
      public var details: [Detail?]? { __data["details"] }

      public init(
        name: String? = nil,
        description: String? = nil,
        details: [Detail?]? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomDescriptions.typename,
          "name": name,
          "description": description,
          "details": details._fieldData,
        ])
      }

      /// Descriptions.Detail
      ///
      /// Parent Type: `HotelRoomDescriptionDetails`
      public struct Detail: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomDescriptionDetails }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("descriptions", [String?]?.self),
          .field("type", Type_SelectionSet?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaDragonRoomDetailsFragment.Descriptions.Detail.self
        ] }

        /// Features included related to type, ex. ['Sofa', 'Alarm Clock', 'Safe, in room', 'Desk, writing / work', 'Iron and ironing board']
        public var descriptions: [String?]? { __data["descriptions"] }
        /// Type of feature detailed, i.e. Beds and bedding, bath and bathroom, food & beverage, etc.
        public var type: Type_SelectionSet? { __data["type"] }

        public init(
          descriptions: [String?]? = nil,
          type: Type_SelectionSet? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelRoomDescriptionDetails.typename,
            "descriptions": descriptions,
            "type": type._fieldData,
          ])
        }

        /// Descriptions.Detail.Type_SelectionSet
        ///
        /// Parent Type: `Lookup`
        public struct Type_SelectionSet: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaLookupFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaDragonRoomDetailsFragment.Descriptions.Detail.Type_SelectionSet.self,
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

}