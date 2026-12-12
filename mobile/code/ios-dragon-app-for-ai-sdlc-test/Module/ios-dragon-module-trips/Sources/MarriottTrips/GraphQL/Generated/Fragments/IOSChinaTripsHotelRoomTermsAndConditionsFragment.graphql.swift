// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelRoomTermsAndConditionsFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelRoomTermsAndConditionsFragment on HotelRoomTermsAndConditions { __typename cancelFee { __typename ...iOSChinaTripsRateAmountCashFragment } cancellationPolicy { __typename amountPercent { __typename amount { __typename ...iOSChinaTripsMonetaryAmountFragment } } deadline { __typename ...iOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment } isRefundable } certificationRequired depositPolicy { __typename amountPercent { __typename amount { __typename ...iOSChinaTripsMonetaryAmountFragment } } deadline { __typename ...iOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment } descriptions { __typename ...iOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment } isRequired } freeCancellationUntil guaranteePolicy { __typename deadline { __typename ...iOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment } descriptions { __typename ...iOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment } isRequired } maximumOccupancy mustAcceptTermsAndConditions rewardBenefit { __typename descriptions invoked } rules { __typename ...iOSChinaTripsHotelRoomRuleFragment } verificationRequired }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditions }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("cancelFee", CancelFee?.self),
      .field("cancellationPolicy", CancellationPolicy?.self),
      .field("certificationRequired", Bool?.self),
      .field("depositPolicy", DepositPolicy?.self),
      .field("freeCancellationUntil", TripsUXLGraph.DateTime?.self),
      .field("guaranteePolicy", GuaranteePolicy?.self),
      .field("maximumOccupancy", Int?.self),
      .field("mustAcceptTermsAndConditions", Bool?.self),
      .field("rewardBenefit", RewardBenefit?.self),
      .field("rules", [Rule?]?.self),
      .field("verificationRequired", Bool?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelRoomTermsAndConditionsFragment.self
    ] }

    /// Cancel fee, per quantity, all taxes and fees
    public var cancelFee: CancelFee? { __data["cancelFee"] }
    /// Policies related to cancellation
    public var cancellationPolicy: CancellationPolicy? { __data["cancellationPolicy"] }
    /// Certificates required at check-in
    public var certificationRequired: Bool? { __data["certificationRequired"] }
    /// Policies related to deposit
    public var depositPolicy: DepositPolicy? { __data["depositPolicy"] }
    /// Deadline by which the room can be cancelled without charges
    public var freeCancellationUntil: TripsUXLGraph.DateTime? { __data["freeCancellationUntil"] }
    /// Policies related to guarantee
    public var guaranteePolicy: GuaranteePolicy? { __data["guaranteePolicy"] }
    /// Hotel room maximum occupancy
    public var maximumOccupancy: Int? { __data["maximumOccupancy"] }
    /// If terms & conditions are required to be accepted
    public var mustAcceptTermsAndConditions: Bool? { __data["mustAcceptTermsAndConditions"] }
    /// rewardBenefit
    public var rewardBenefit: RewardBenefit? { __data["rewardBenefit"] }
    /// Container of rules
    public var rules: [Rule?]? { __data["rules"] }
    /// Id Required at check-in
    public var verificationRequired: Bool? { __data["verificationRequired"] }

    /// CancelFee
    ///
    /// Parent Type: `RateAmountCash`
    public struct CancelFee: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.RateAmountCash }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsRateAmountCashFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelRoomTermsAndConditionsFragment.CancelFee.self,
        IOSChinaTripsRateAmountCashFragment.self
      ] }

      /// Specific value amounts for this rate
      public var amount: Amount? { __data["amount"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsRateAmountCashFragment: IOSChinaTripsRateAmountCashFragment { _toFragment() }
      }

      public typealias Amount = IOSChinaTripsRateAmountCashFragment.Amount
    }

    /// CancellationPolicy
    ///
    /// Parent Type: `HotelRoomTermsAndConditionsCancellationPolicy`
    public struct CancellationPolicy: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditionsCancellationPolicy }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("amountPercent", AmountPercent?.self),
        .field("deadline", Deadline?.self),
        .field("isRefundable", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelRoomTermsAndConditionsFragment.CancellationPolicy.self
      ] }

      /// Details on what amount is required for the deposit
      public var amountPercent: AmountPercent? { __data["amountPercent"] }
      /// When is the deposit due
      public var deadline: Deadline? { __data["deadline"] }
      /// Whether the amount of the product is refundable
      public var isRefundable: Bool? { __data["isRefundable"] }

      /// CancellationPolicy.AmountPercent
      ///
      /// Parent Type: `HotelRoomTermsAndConditionsAmountPercent`
      public struct AmountPercent: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditionsAmountPercent }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("amount", Amount?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelRoomTermsAndConditionsFragment.CancellationPolicy.AmountPercent.self
        ] }

        /// Actual amount
        public var amount: Amount? { __data["amount"] }

        /// CancellationPolicy.AmountPercent.Amount
        ///
        /// Parent Type: `MonetaryAmount`
        public struct Amount: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmount }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaTripsMonetaryAmountFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsHotelRoomTermsAndConditionsFragment.CancellationPolicy.AmountPercent.Amount.self,
            IOSChinaTripsMonetaryAmountFragment.self
          ] }

          /// Big Value
          public var amount: TripsUXLGraph.BigInt? { __data["amount"] }
          /// Currency for the value
          public var currency: String { __data["currency"] }
          /// Number of decimal points to apply to the value
          public var decimalPoint: Int? { __data["decimalPoint"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsMonetaryAmountFragment: IOSChinaTripsMonetaryAmountFragment { _toFragment() }
          }
        }
      }

      /// CancellationPolicy.Deadline
      ///
      /// Parent Type: `HotelRoomTermsAndConditionsDeadline`
      public struct Deadline: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditionsDeadline }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelRoomTermsAndConditionsFragment.CancellationPolicy.Deadline.self,
          IOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment.self
        ] }

        /// Exact time of the deadline in UTC
        public var absoluteDateTime: TripsUXLGraph.DateTime? { __data["absoluteDateTime"] }
        /// Time of the deadline in property timezone
        public var time: TripsUXLGraph.DateTime? { __data["time"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment: IOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment { _toFragment() }
        }
      }
    }

    /// DepositPolicy
    ///
    /// Parent Type: `HotelRoomTermsAndConditionsDepositPolicy`
    public struct DepositPolicy: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditionsDepositPolicy }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("amountPercent", AmountPercent?.self),
        .field("deadline", Deadline?.self),
        .field("descriptions", Descriptions?.self),
        .field("isRequired", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelRoomTermsAndConditionsFragment.DepositPolicy.self
      ] }

      /// Details on what amount is required for the deposit
      public var amountPercent: AmountPercent? { __data["amountPercent"] }
      /// When is the deposit due
      public var deadline: Deadline? { __data["deadline"] }
      /// Textual description of the policy
      public var descriptions: Descriptions? { __data["descriptions"] }
      /// Whether a deposit is mandatory for this product
      public var isRequired: Bool? { __data["isRequired"] }

      /// DepositPolicy.AmountPercent
      ///
      /// Parent Type: `HotelRoomTermsAndConditionsAmountPercent`
      public struct AmountPercent: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditionsAmountPercent }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("amount", Amount?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelRoomTermsAndConditionsFragment.DepositPolicy.AmountPercent.self
        ] }

        /// Actual amount
        public var amount: Amount? { __data["amount"] }

        /// DepositPolicy.AmountPercent.Amount
        ///
        /// Parent Type: `MonetaryAmount`
        public struct Amount: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmount }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaTripsMonetaryAmountFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsHotelRoomTermsAndConditionsFragment.DepositPolicy.AmountPercent.Amount.self,
            IOSChinaTripsMonetaryAmountFragment.self
          ] }

          /// Big Value
          public var amount: TripsUXLGraph.BigInt? { __data["amount"] }
          /// Currency for the value
          public var currency: String { __data["currency"] }
          /// Number of decimal points to apply to the value
          public var decimalPoint: Int? { __data["decimalPoint"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsMonetaryAmountFragment: IOSChinaTripsMonetaryAmountFragment { _toFragment() }
          }
        }
      }

      /// DepositPolicy.Deadline
      ///
      /// Parent Type: `HotelRoomTermsAndConditionsDeadline`
      public struct Deadline: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditionsDeadline }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelRoomTermsAndConditionsFragment.DepositPolicy.Deadline.self,
          IOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment.self
        ] }

        /// Exact time of the deadline in UTC
        public var absoluteDateTime: TripsUXLGraph.DateTime? { __data["absoluteDateTime"] }
        /// Time of the deadline in property timezone
        public var time: TripsUXLGraph.DateTime? { __data["time"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment: IOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment { _toFragment() }
        }
      }

      /// DepositPolicy.Descriptions
      ///
      /// Parent Type: `HotelRoomTermsAndConditionsPolicyDescription`
      public struct Descriptions: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditionsPolicyDescription }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelRoomTermsAndConditionsFragment.DepositPolicy.Descriptions.self,
          IOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment.self
        ] }

        /// Country code and language of the description
        public var locale: Locale? { __data["locale"] }
        /// Multi-line description text
        public var text: [String] { __data["text"] }
        /// Type of description (for example: Overview)
        public var type: String? { __data["type"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment: IOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment { _toFragment() }
        }

        public typealias Locale = IOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment.Locale
      }
    }

    /// GuaranteePolicy
    ///
    /// Parent Type: `HotelRoomTermsAndConditionsGuaranteePolicy`
    public struct GuaranteePolicy: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditionsGuaranteePolicy }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("deadline", Deadline?.self),
        .field("descriptions", Descriptions?.self),
        .field("isRequired", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelRoomTermsAndConditionsFragment.GuaranteePolicy.self
      ] }

      /// When is the guarantee due
      public var deadline: Deadline? { __data["deadline"] }
      /// Textual description of the policy
      public var descriptions: Descriptions? { __data["descriptions"] }
      /// Whether a guarantee is mandatory for this product
      public var isRequired: Bool? { __data["isRequired"] }

      /// GuaranteePolicy.Deadline
      ///
      /// Parent Type: `HotelRoomTermsAndConditionsDeadline`
      public struct Deadline: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditionsDeadline }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelRoomTermsAndConditionsFragment.GuaranteePolicy.Deadline.self,
          IOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment.self
        ] }

        /// Exact time of the deadline in UTC
        public var absoluteDateTime: TripsUXLGraph.DateTime? { __data["absoluteDateTime"] }
        /// Time of the deadline in property timezone
        public var time: TripsUXLGraph.DateTime? { __data["time"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment: IOSChinaTripsHotelRoomTermsAndConditionsDeadlineFragment { _toFragment() }
        }
      }

      /// GuaranteePolicy.Descriptions
      ///
      /// Parent Type: `HotelRoomTermsAndConditionsPolicyDescription`
      public struct Descriptions: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditionsPolicyDescription }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelRoomTermsAndConditionsFragment.GuaranteePolicy.Descriptions.self,
          IOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment.self
        ] }

        /// Country code and language of the description
        public var locale: Locale? { __data["locale"] }
        /// Multi-line description text
        public var text: [String] { __data["text"] }
        /// Type of description (for example: Overview)
        public var type: String? { __data["type"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment: IOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment { _toFragment() }
        }

        public typealias Locale = IOSChinaTripsHotelRoomTermsAndConditionsPolicyDescriptionFragment.Locale
      }
    }

    /// RewardBenefit
    ///
    /// Parent Type: `HotelRoomTermsAndConditionsRewardBenefit`
    public struct RewardBenefit: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomTermsAndConditionsRewardBenefit }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("descriptions", [String?]?.self),
        .field("invoked", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelRoomTermsAndConditionsFragment.RewardBenefit.self
      ] }

      /// Description about reward benefit
      public var descriptions: [String?]? { __data["descriptions"] }
      /// is invoked
      public var invoked: Bool? { __data["invoked"] }
    }

    /// Rule
    ///
    /// Parent Type: `HotelRoomRule`
    public struct Rule: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelRoomRule }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsHotelRoomRuleFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelRoomTermsAndConditionsFragment.Rule.self,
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

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsHotelRoomRuleFragment: IOSChinaTripsHotelRoomRuleFragment { _toFragment() }
      }

      public typealias Type_SelectionSet = IOSChinaTripsHotelRoomRuleFragment.Type_SelectionSet

      public typealias FeeBasis = IOSChinaTripsHotelRoomRuleFragment.FeeBasis

      public typealias DepositMethod = IOSChinaTripsHotelRoomRuleFragment.DepositMethod

      public typealias StayPortion = IOSChinaTripsHotelRoomRuleFragment.StayPortion

      public typealias MustStay = IOSChinaTripsHotelRoomRuleFragment.MustStay

      public typealias TimeOffset = IOSChinaTripsHotelRoomRuleFragment.TimeOffset
    }
  }

}