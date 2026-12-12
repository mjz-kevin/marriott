// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelRoomRuleFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelRoomRuleFragment on HotelRoomRule { __typename dateTime descriptions isModifiable nonRefundable ordinal type { __typename ...iOSChinaTripsLookupFragment } feeBasis { __typename type { __typename ...iOSChinaTripsLookupFragment } value } includesTax depositMethod { __typename ...iOSChinaTripsLookupFragment } mailPaymentTo stayPortion { __typename ...iOSChinaTripsLookupFragment } mustStay { __typename type { __typename ...iOSChinaTripsLookupFragment } value } mustArriveOnDaysOfWeek mustStayOverDaysOfWeek timeOffset { __typename ...iOSChinaHotelRoomTimeOffsetFragment } autocancel }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomRule }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("dateTime", TripsUXLGraph.DateTime?.self),
      .field("descriptions", [String?]?.self),
      .field("isModifiable", Bool?.self),
      .field("nonRefundable", Bool?.self),
      .field("ordinal", Int?.self),
      .field("type", Type_SelectionSet?.self),
      .field("feeBasis", FeeBasis?.self),
      .field("includesTax", Bool?.self),
      .field("depositMethod", DepositMethod?.self),
      .field("mailPaymentTo", String?.self),
      .field("stayPortion", StayPortion?.self),
      .field("mustStay", MustStay?.self),
      .field("mustArriveOnDaysOfWeek", [String?]?.self),
      .field("mustStayOverDaysOfWeek", [String?]?.self),
      .field("timeOffset", TimeOffset?.self),
      .field("autocancel", Bool?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelRoomRuleFragment.self
    ] }

    /// dateTime of end of timeOffset
    public var dateTime: TripsUXLGraph.DateTime? { __data["dateTime"] }
    /// Description of rule for user
    public var descriptions: [String?]? { __data["descriptions"] }
    /// Whether booking is modifiable
    public var isModifiable: Bool? { __data["isModifiable"] }
    /// Whether product is refundable
    public var nonRefundable: Bool? { __data["nonRefundable"] }
    /// ordinal number for ordering multi-tiered Cancel Policy and Cancel Fee
    public var ordinal: Int? { __data["ordinal"] }
    /// Rule type - 'Advance Purchase Policy' (AP), 'Cancellation Policy' (CP), 'Guarantee Policy' (GP), etc.
    public var type: Type_SelectionSet? { __data["type"] }
    /// How the fee is calculated, For rules.type=AD or CF ('Advance Deposit' / 'Cancellation Fee')
    public var feeBasis: FeeBasis? { __data["feeBasis"] }
    /// If product total includes tax, For rules.type=AD or CF ('Advance Deposit' / 'Cancellation Fee')
    public var includesTax: Bool? { __data["includesTax"] }
    /// Credit Card deposits only or No Credit Card deposits, For rules.type=DI ('Deposit Instructions')
    public var depositMethod: DepositMethod? { __data["depositMethod"] }
    /// Mailing address, For rules.type=DI ('Deposit Instructions')
    public var mailPaymentTo: String? { __data["mailPaymentTo"] }
    /// What portion of the stay the rule applies to, i.e. first-night, For rules.type=AD or CF ('Advance Deposit' / 'Cancellation Fee')
    public var stayPortion: StayPortion? { __data["stayPortion"] }
    /// Requirement for length of time customer must stay
    public var mustStay: MustStay? { __data["mustStay"] }
    /// Requirement for day of arrival, i.e. ['Sunday', 'Monday', 'Tuesday']
    public var mustArriveOnDaysOfWeek: [String?]? { __data["mustArriveOnDaysOfWeek"] }
    /// Requirement for days of stay, i.e. ['Sunday', 'Monday', 'Tuesday']
    public var mustStayOverDaysOfWeek: [String?]? { __data["mustStayOverDaysOfWeek"] }
    /// What time offset the rules applies; 'day of arrival,' 'days before arrival' & the corresponding time/number of days
    public var timeOffset: TimeOffset? { __data["timeOffset"] }
    /// Non-guaranteed late arrival will be auto-cancelled at specified time, For rules.type=GP
    public var autocancel: Bool? { __data["autocancel"] }

    /// Type_SelectionSet
    ///
    /// Parent Type: `Lookup`
    public struct Type_SelectionSet: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsLookupFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelRoomRuleFragment.Type_SelectionSet.self,
        IOSChinaTripsLookupFragment.self
      ] }

      /// Unique language-independent identifier
      public var code: String { __data["code"] }
      /// In-language  label
      public var label: String? { __data["label"] }
      /// In-language description
      public var description: String? { __data["description"] }
      /// The enumeration code for this lookup value
      public var enumCode: String? { __data["enumCode"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsLookupFragment: IOSChinaTripsLookupFragment { _toFragment() }
      }
    }

    /// FeeBasis
    ///
    /// Parent Type: `HotelRoomFeeBasis`
    public struct FeeBasis: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomFeeBasis }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("type", Type_SelectionSet?.self),
        .field("value", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelRoomRuleFragment.FeeBasis.self
      ] }

      /// Either number of nights or percent of stay
      public var type: Type_SelectionSet? { __data["type"] }
      /// Number value of nights/percentage
      public var value: String? { __data["value"] }

      /// FeeBasis.Type_SelectionSet
      ///
      /// Parent Type: `Lookup`
      public struct Type_SelectionSet: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsLookupFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelRoomRuleFragment.FeeBasis.Type_SelectionSet.self,
          IOSChinaTripsLookupFragment.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
        /// In-language  label
        public var label: String? { __data["label"] }
        /// In-language description
        public var description: String? { __data["description"] }
        /// The enumeration code for this lookup value
        public var enumCode: String? { __data["enumCode"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsLookupFragment: IOSChinaTripsLookupFragment { _toFragment() }
        }
      }
    }

    /// DepositMethod
    ///
    /// Parent Type: `Lookup`
    public struct DepositMethod: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsLookupFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelRoomRuleFragment.DepositMethod.self,
        IOSChinaTripsLookupFragment.self
      ] }

      /// Unique language-independent identifier
      public var code: String { __data["code"] }
      /// In-language  label
      public var label: String? { __data["label"] }
      /// In-language description
      public var description: String? { __data["description"] }
      /// The enumeration code for this lookup value
      public var enumCode: String? { __data["enumCode"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsLookupFragment: IOSChinaTripsLookupFragment { _toFragment() }
      }
    }

    /// StayPortion
    ///
    /// Parent Type: `Lookup`
    public struct StayPortion: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsLookupFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelRoomRuleFragment.StayPortion.self,
        IOSChinaTripsLookupFragment.self
      ] }

      /// Unique language-independent identifier
      public var code: String { __data["code"] }
      /// In-language  label
      public var label: String? { __data["label"] }
      /// In-language description
      public var description: String? { __data["description"] }
      /// The enumeration code for this lookup value
      public var enumCode: String? { __data["enumCode"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsLookupFragment: IOSChinaTripsLookupFragment { _toFragment() }
      }
    }

    /// MustStay
    ///
    /// Parent Type: `HotelRoomMustStay`
    public struct MustStay: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomMustStay }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("type", Type_SelectionSet?.self),
        .field("value", Int?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelRoomRuleFragment.MustStay.self
      ] }

      /// Unit of rule, i.e. nights-or-more= must stay for a given amount of nights or more
      public var type: Type_SelectionSet? { __data["type"] }
      /// Value of rule, i.e. number of nights or more required
      public var value: Int? { __data["value"] }

      /// MustStay.Type_SelectionSet
      ///
      /// Parent Type: `Lookup`
      public struct Type_SelectionSet: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsLookupFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelRoomRuleFragment.MustStay.Type_SelectionSet.self,
          IOSChinaTripsLookupFragment.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
        /// In-language  label
        public var label: String? { __data["label"] }
        /// In-language description
        public var description: String? { __data["description"] }
        /// The enumeration code for this lookup value
        public var enumCode: String? { __data["enumCode"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsLookupFragment: IOSChinaTripsLookupFragment { _toFragment() }
        }
      }
    }

    /// TimeOffset
    ///
    /// Parent Type: `HotelRoomTimeOffset`
    public struct TimeOffset: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTimeOffset }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaHotelRoomTimeOffsetFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelRoomRuleFragment.TimeOffset.self,
        IOSChinaHotelRoomTimeOffsetFragment.self
      ] }

      /// Time offset type
      public var offset: Offset? { __data["offset"] }
      /// Specific time for timeOffset
      public var time: String? { __data["time"] }
      /// Specific number of days for timeOffset
      public var days: Int? { __data["days"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaHotelRoomTimeOffsetFragment: IOSChinaHotelRoomTimeOffsetFragment { _toFragment() }
      }

      public typealias Offset = IOSChinaHotelRoomTimeOffsetFragment.Offset
    }
  }

}