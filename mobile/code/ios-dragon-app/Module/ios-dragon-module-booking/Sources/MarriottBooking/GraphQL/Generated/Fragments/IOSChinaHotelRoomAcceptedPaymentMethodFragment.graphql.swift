// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomAcceptedPaymentMethodFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomAcceptedPaymentMethodFragment on HotelRoomAcceptedPaymentMethod { __typename acceptedPaymentMethods { __typename asGuarantee asPayment typeCode typeEnum } creditCards { __typename ...iOSChinaLookupFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomAcceptedPaymentMethod }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("acceptedPaymentMethods", [AcceptedPaymentMethod?]?.self),
      .field("creditCards", [CreditCard?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomAcceptedPaymentMethodFragment.self
    ] }

    /// Accepted payment methods
    public var acceptedPaymentMethods: [AcceptedPaymentMethod?]? { __data["acceptedPaymentMethods"] }
    /// Accepted credit card brands
    public var creditCards: [CreditCard?]? { __data["creditCards"] }

    public init(
      acceptedPaymentMethods: [AcceptedPaymentMethod?]? = nil,
      creditCards: [CreditCard?]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoomAcceptedPaymentMethod.typename,
        "acceptedPaymentMethods": acceptedPaymentMethods._fieldData,
        "creditCards": creditCards._fieldData,
      ])
    }

    /// AcceptedPaymentMethod
    ///
    /// Parent Type: `HotelRoomPaymentMethod`
    public struct AcceptedPaymentMethod: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomPaymentMethod }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("asGuarantee", Bool?.self),
        .field("asPayment", Bool?.self),
        .field("typeCode", String?.self),
        .field("typeEnum", GraphQLEnum<BookingUXLGraph.CommercePaymentMethodTypeEnum>?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomAcceptedPaymentMethodFragment.AcceptedPaymentMethod.self
      ] }

      /// Method can be use as a guarantee for future payment
      public var asGuarantee: Bool? { __data["asGuarantee"] }
      /// Method can be used as a payment
      public var asPayment: Bool? { __data["asPayment"] }
      /// Payment method type code
      public var typeCode: String? { __data["typeCode"] }
      /// TypeEnum
      public var typeEnum: GraphQLEnum<BookingUXLGraph.CommercePaymentMethodTypeEnum>? { __data["typeEnum"] }

      public init(
        asGuarantee: Bool? = nil,
        asPayment: Bool? = nil,
        typeCode: String? = nil,
        typeEnum: GraphQLEnum<BookingUXLGraph.CommercePaymentMethodTypeEnum>? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomPaymentMethod.typename,
          "asGuarantee": asGuarantee,
          "asPayment": asPayment,
          "typeCode": typeCode,
          "typeEnum": typeEnum,
        ])
      }
    }

    /// CreditCard
    ///
    /// Parent Type: `Lookup`
    public struct CreditCard: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaLookupFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomAcceptedPaymentMethodFragment.CreditCard.self,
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