// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomAvailabilityAttributesFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomAvailabilityAttributesFragment on HotelRoomAvailabilityAttributes { __typename isNearSellout isPlatinumPrivilege productRateCategory { __typename typeCode value } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomAvailabilityAttributes }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("isNearSellout", Bool?.self),
      .field("isPlatinumPrivilege", Bool?.self),
      .field("productRateCategory", ProductRateCategory?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomAvailabilityAttributesFragment.self
    ] }

    /// If room is in low quantity available
    public var isNearSellout: Bool? { __data["isNearSellout"] }
    /// If room requires platinum membership privilege to book
    public var isPlatinumPrivilege: Bool? { __data["isPlatinumPrivilege"] }
    /// Category of rate
    public var productRateCategory: ProductRateCategory? { __data["productRateCategory"] }

    public init(
      isNearSellout: Bool? = nil,
      isPlatinumPrivilege: Bool? = nil,
      productRateCategory: ProductRateCategory? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoomAvailabilityAttributes.typename,
        "isNearSellout": isNearSellout,
        "isPlatinumPrivilege": isPlatinumPrivilege,
        "productRateCategory": productRateCategory._fieldData,
      ])
    }

    /// ProductRateCategory
    ///
    /// Parent Type: `HotelRoomAvailabilityAttributesRateCategory`
    public struct ProductRateCategory: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomAvailabilityAttributesRateCategory }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("typeCode", String?.self),
        .field("value", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomAvailabilityAttributesFragment.ProductRateCategory.self
      ] }

      /// Rate category- packages, standard, etc. (note: this may get changed into an enum)
      public var typeCode: String? { __data["typeCode"] }
      /// User-entered rate type code
      public var value: String? { __data["value"] }

      public init(
        typeCode: String? = nil,
        value: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomAvailabilityAttributesRateCategory.typename,
          "typeCode": typeCode,
          "value": value,
        ])
      }
    }
  }

}