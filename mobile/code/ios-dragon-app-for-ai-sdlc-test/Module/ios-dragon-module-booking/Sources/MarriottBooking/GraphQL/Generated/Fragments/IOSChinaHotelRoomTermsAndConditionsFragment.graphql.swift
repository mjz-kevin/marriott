// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomTermsAndConditionsFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomTermsAndConditionsFragment on HotelRoom { __typename termsAndConditions { __typename cancelFee { __typename ...iOSChinaRateAmountCashFragment } cancellationPolicy { __typename amountPercent { __typename ...iOSChinaHotelRoomTermsAndConditionsAmountPercentFragment } deadline { __typename ...iOSChinaHotelRoomTermsAndConditionsDeadlineFragment } isRefundable } certificationRequired depositPolicy { __typename amountPercent { __typename ...iOSChinaHotelRoomTermsAndConditionsAmountPercentFragment } descriptions { __typename ...iOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment } deadline { __typename ...iOSChinaHotelRoomTermsAndConditionsDeadlineFragment } isRequired } freeCancellationUntil guaranteePolicy { __typename deadline { __typename ...iOSChinaHotelRoomTermsAndConditionsDeadlineFragment } descriptions { __typename ...iOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment } isRequired } maximumOccupancy mustAcceptTermsAndConditions rewardBenefit { __typename descriptions invoked } rules { __typename dateTime descriptions isModifiable nonRefundable ordinal type { __typename ...iOSChinaLookupFragment } } verificationRequired } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoom }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("termsAndConditions", TermsAndConditions?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomTermsAndConditionsFragment.self
    ] }

    /// Hotel room terms & conditions. Not advised to be used with searchProductsByProperty query. Optionally pass in segment (for eapi), only if necessary as it's an expensive operation
    public var termsAndConditions: TermsAndConditions? { __data["termsAndConditions"] }

    public init(
      termsAndConditions: TermsAndConditions? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoom.typename,
        "termsAndConditions": termsAndConditions._fieldData,
      ])
    }

    /// TermsAndConditions
    ///
    /// Parent Type: `HotelRoomTermsAndConditions`
    public struct TermsAndConditions: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTermsAndConditions }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("cancelFee", CancelFee?.self),
        .field("cancellationPolicy", CancellationPolicy?.self),
        .field("certificationRequired", Bool?.self),
        .field("depositPolicy", DepositPolicy?.self),
        .field("freeCancellationUntil", BookingUXLGraph.DateTime?.self),
        .field("guaranteePolicy", GuaranteePolicy?.self),
        .field("maximumOccupancy", Int?.self),
        .field("mustAcceptTermsAndConditions", Bool?.self),
        .field("rewardBenefit", RewardBenefit?.self),
        .field("rules", [Rule?]?.self),
        .field("verificationRequired", Bool?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.self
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
      public var freeCancellationUntil: BookingUXLGraph.DateTime? { __data["freeCancellationUntil"] }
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

      public init(
        cancelFee: CancelFee? = nil,
        cancellationPolicy: CancellationPolicy? = nil,
        certificationRequired: Bool? = nil,
        depositPolicy: DepositPolicy? = nil,
        freeCancellationUntil: BookingUXLGraph.DateTime? = nil,
        guaranteePolicy: GuaranteePolicy? = nil,
        maximumOccupancy: Int? = nil,
        mustAcceptTermsAndConditions: Bool? = nil,
        rewardBenefit: RewardBenefit? = nil,
        rules: [Rule?]? = nil,
        verificationRequired: Bool? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.HotelRoomTermsAndConditions.typename,
          "cancelFee": cancelFee._fieldData,
          "cancellationPolicy": cancellationPolicy._fieldData,
          "certificationRequired": certificationRequired,
          "depositPolicy": depositPolicy._fieldData,
          "freeCancellationUntil": freeCancellationUntil,
          "guaranteePolicy": guaranteePolicy._fieldData,
          "maximumOccupancy": maximumOccupancy,
          "mustAcceptTermsAndConditions": mustAcceptTermsAndConditions,
          "rewardBenefit": rewardBenefit._fieldData,
          "rules": rules._fieldData,
          "verificationRequired": verificationRequired,
        ])
      }

      /// TermsAndConditions.CancelFee
      ///
      /// Parent Type: `RateAmountCash`
      public struct CancelFee: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCash }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaRateAmountCashFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.CancelFee.self,
          IOSChinaRateAmountCashFragment.self
        ] }

        /// Specific value amounts for this rate
        public var amount: Amount? { __data["amount"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaRateAmountCashFragment: IOSChinaRateAmountCashFragment { _toFragment() }
        }

        public init(
          amount: Amount? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.RateAmountCash.typename,
            "amount": amount._fieldData,
          ])
        }

        public typealias Amount = IOSChinaRateAmountCashFragment.Amount
      }

      /// TermsAndConditions.CancellationPolicy
      ///
      /// Parent Type: `HotelRoomTermsAndConditionsCancellationPolicy`
      public struct CancellationPolicy: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTermsAndConditionsCancellationPolicy }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("amountPercent", AmountPercent?.self),
          .field("deadline", Deadline?.self),
          .field("isRefundable", Bool?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.CancellationPolicy.self
        ] }

        /// Details on what amount is required for the deposit
        public var amountPercent: AmountPercent? { __data["amountPercent"] }
        /// When is the deposit due
        public var deadline: Deadline? { __data["deadline"] }
        /// Whether the amount of the product is refundable
        public var isRefundable: Bool? { __data["isRefundable"] }

        public init(
          amountPercent: AmountPercent? = nil,
          deadline: Deadline? = nil,
          isRefundable: Bool? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelRoomTermsAndConditionsCancellationPolicy.typename,
            "amountPercent": amountPercent._fieldData,
            "deadline": deadline._fieldData,
            "isRefundable": isRefundable,
          ])
        }

        /// TermsAndConditions.CancellationPolicy.AmountPercent
        ///
        /// Parent Type: `HotelRoomTermsAndConditionsAmountPercent`
        public struct AmountPercent: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTermsAndConditionsAmountPercent }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaHotelRoomTermsAndConditionsAmountPercentFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.CancellationPolicy.AmountPercent.self,
            IOSChinaHotelRoomTermsAndConditionsAmountPercentFragment.self
          ] }

          /// Actual amount
          public var amount: Amount? { __data["amount"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaHotelRoomTermsAndConditionsAmountPercentFragment: IOSChinaHotelRoomTermsAndConditionsAmountPercentFragment { _toFragment() }
          }

          public init(
            amount: Amount? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.HotelRoomTermsAndConditionsAmountPercent.typename,
              "amount": amount._fieldData,
            ])
          }

          public typealias Amount = IOSChinaHotelRoomTermsAndConditionsAmountPercentFragment.Amount
        }

        /// TermsAndConditions.CancellationPolicy.Deadline
        ///
        /// Parent Type: `HotelRoomTermsAndConditionsDeadline`
        public struct Deadline: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTermsAndConditionsDeadline }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaHotelRoomTermsAndConditionsDeadlineFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.CancellationPolicy.Deadline.self,
            IOSChinaHotelRoomTermsAndConditionsDeadlineFragment.self
          ] }

          /// Exact time of the deadline in UTC
          public var absoluteDateTime: BookingUXLGraph.DateTime? { __data["absoluteDateTime"] }
          /// Time of the deadline in property timezone
          public var time: BookingUXLGraph.DateTime? { __data["time"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaHotelRoomTermsAndConditionsDeadlineFragment: IOSChinaHotelRoomTermsAndConditionsDeadlineFragment { _toFragment() }
          }

          public init(
            absoluteDateTime: BookingUXLGraph.DateTime? = nil,
            time: BookingUXLGraph.DateTime? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.HotelRoomTermsAndConditionsDeadline.typename,
              "absoluteDateTime": absoluteDateTime,
              "time": time,
            ])
          }
        }
      }

      /// TermsAndConditions.DepositPolicy
      ///
      /// Parent Type: `HotelRoomTermsAndConditionsDepositPolicy`
      public struct DepositPolicy: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTermsAndConditionsDepositPolicy }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("amountPercent", AmountPercent?.self),
          .field("descriptions", Descriptions?.self),
          .field("deadline", Deadline?.self),
          .field("isRequired", Bool?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.DepositPolicy.self
        ] }

        /// Details on what amount is required for the deposit
        public var amountPercent: AmountPercent? { __data["amountPercent"] }
        /// Textual description of the policy
        public var descriptions: Descriptions? { __data["descriptions"] }
        /// When is the deposit due
        public var deadline: Deadline? { __data["deadline"] }
        /// Whether a deposit is mandatory for this product
        public var isRequired: Bool? { __data["isRequired"] }

        public init(
          amountPercent: AmountPercent? = nil,
          descriptions: Descriptions? = nil,
          deadline: Deadline? = nil,
          isRequired: Bool? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelRoomTermsAndConditionsDepositPolicy.typename,
            "amountPercent": amountPercent._fieldData,
            "descriptions": descriptions._fieldData,
            "deadline": deadline._fieldData,
            "isRequired": isRequired,
          ])
        }

        /// TermsAndConditions.DepositPolicy.AmountPercent
        ///
        /// Parent Type: `HotelRoomTermsAndConditionsAmountPercent`
        public struct AmountPercent: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTermsAndConditionsAmountPercent }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaHotelRoomTermsAndConditionsAmountPercentFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.DepositPolicy.AmountPercent.self,
            IOSChinaHotelRoomTermsAndConditionsAmountPercentFragment.self
          ] }

          /// Actual amount
          public var amount: Amount? { __data["amount"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaHotelRoomTermsAndConditionsAmountPercentFragment: IOSChinaHotelRoomTermsAndConditionsAmountPercentFragment { _toFragment() }
          }

          public init(
            amount: Amount? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.HotelRoomTermsAndConditionsAmountPercent.typename,
              "amount": amount._fieldData,
            ])
          }

          public typealias Amount = IOSChinaHotelRoomTermsAndConditionsAmountPercentFragment.Amount
        }

        /// TermsAndConditions.DepositPolicy.Descriptions
        ///
        /// Parent Type: `HotelRoomTermsAndConditionsPolicyDescription`
        public struct Descriptions: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTermsAndConditionsPolicyDescription }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.DepositPolicy.Descriptions.self,
            IOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment.self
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

            public var iOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment: IOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment { _toFragment() }
          }

          public init(
            locale: Locale? = nil,
            text: [String],
            type: String? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.HotelRoomTermsAndConditionsPolicyDescription.typename,
              "locale": locale._fieldData,
              "text": text,
              "type": type,
            ])
          }

          public typealias Locale = IOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment.Locale
        }

        /// TermsAndConditions.DepositPolicy.Deadline
        ///
        /// Parent Type: `HotelRoomTermsAndConditionsDeadline`
        public struct Deadline: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTermsAndConditionsDeadline }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaHotelRoomTermsAndConditionsDeadlineFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.DepositPolicy.Deadline.self,
            IOSChinaHotelRoomTermsAndConditionsDeadlineFragment.self
          ] }

          /// Exact time of the deadline in UTC
          public var absoluteDateTime: BookingUXLGraph.DateTime? { __data["absoluteDateTime"] }
          /// Time of the deadline in property timezone
          public var time: BookingUXLGraph.DateTime? { __data["time"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaHotelRoomTermsAndConditionsDeadlineFragment: IOSChinaHotelRoomTermsAndConditionsDeadlineFragment { _toFragment() }
          }

          public init(
            absoluteDateTime: BookingUXLGraph.DateTime? = nil,
            time: BookingUXLGraph.DateTime? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.HotelRoomTermsAndConditionsDeadline.typename,
              "absoluteDateTime": absoluteDateTime,
              "time": time,
            ])
          }
        }
      }

      /// TermsAndConditions.GuaranteePolicy
      ///
      /// Parent Type: `HotelRoomTermsAndConditionsGuaranteePolicy`
      public struct GuaranteePolicy: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTermsAndConditionsGuaranteePolicy }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("deadline", Deadline?.self),
          .field("descriptions", Descriptions?.self),
          .field("isRequired", Bool?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.GuaranteePolicy.self
        ] }

        /// When is the guarantee due
        public var deadline: Deadline? { __data["deadline"] }
        /// Textual description of the policy
        public var descriptions: Descriptions? { __data["descriptions"] }
        /// Whether a guarantee is mandatory for this product
        public var isRequired: Bool? { __data["isRequired"] }

        public init(
          deadline: Deadline? = nil,
          descriptions: Descriptions? = nil,
          isRequired: Bool? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelRoomTermsAndConditionsGuaranteePolicy.typename,
            "deadline": deadline._fieldData,
            "descriptions": descriptions._fieldData,
            "isRequired": isRequired,
          ])
        }

        /// TermsAndConditions.GuaranteePolicy.Deadline
        ///
        /// Parent Type: `HotelRoomTermsAndConditionsDeadline`
        public struct Deadline: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTermsAndConditionsDeadline }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaHotelRoomTermsAndConditionsDeadlineFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.GuaranteePolicy.Deadline.self,
            IOSChinaHotelRoomTermsAndConditionsDeadlineFragment.self
          ] }

          /// Exact time of the deadline in UTC
          public var absoluteDateTime: BookingUXLGraph.DateTime? { __data["absoluteDateTime"] }
          /// Time of the deadline in property timezone
          public var time: BookingUXLGraph.DateTime? { __data["time"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaHotelRoomTermsAndConditionsDeadlineFragment: IOSChinaHotelRoomTermsAndConditionsDeadlineFragment { _toFragment() }
          }

          public init(
            absoluteDateTime: BookingUXLGraph.DateTime? = nil,
            time: BookingUXLGraph.DateTime? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.HotelRoomTermsAndConditionsDeadline.typename,
              "absoluteDateTime": absoluteDateTime,
              "time": time,
            ])
          }
        }

        /// TermsAndConditions.GuaranteePolicy.Descriptions
        ///
        /// Parent Type: `HotelRoomTermsAndConditionsPolicyDescription`
        public struct Descriptions: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTermsAndConditionsPolicyDescription }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.GuaranteePolicy.Descriptions.self,
            IOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment.self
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

            public var iOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment: IOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment { _toFragment() }
          }

          public init(
            locale: Locale? = nil,
            text: [String],
            type: String? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.HotelRoomTermsAndConditionsPolicyDescription.typename,
              "locale": locale._fieldData,
              "text": text,
              "type": type,
            ])
          }

          public typealias Locale = IOSChinaHotelRoomTermsAndConditionsPolicyDescriptionFragment.Locale
        }
      }

      /// TermsAndConditions.RewardBenefit
      ///
      /// Parent Type: `HotelRoomTermsAndConditionsRewardBenefit`
      public struct RewardBenefit: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomTermsAndConditionsRewardBenefit }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("descriptions", [String?]?.self),
          .field("invoked", Bool?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.RewardBenefit.self
        ] }

        /// Description about reward benefit
        public var descriptions: [String?]? { __data["descriptions"] }
        /// is invoked
        public var invoked: Bool? { __data["invoked"] }

        public init(
          descriptions: [String?]? = nil,
          invoked: Bool? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelRoomTermsAndConditionsRewardBenefit.typename,
            "descriptions": descriptions,
            "invoked": invoked,
          ])
        }
      }

      /// TermsAndConditions.Rule
      ///
      /// Parent Type: `HotelRoomRule`
      public struct Rule: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRule }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("dateTime", BookingUXLGraph.DateTime?.self),
          .field("descriptions", [String?]?.self),
          .field("isModifiable", Bool?.self),
          .field("nonRefundable", Bool?.self),
          .field("ordinal", Int?.self),
          .field("type", Type_SelectionSet?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.Rule.self
        ] }

        /// dateTime of end of timeOffset
        public var dateTime: BookingUXLGraph.DateTime? { __data["dateTime"] }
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

        public init(
          dateTime: BookingUXLGraph.DateTime? = nil,
          descriptions: [String?]? = nil,
          isModifiable: Bool? = nil,
          nonRefundable: Bool? = nil,
          ordinal: Int? = nil,
          type: Type_SelectionSet? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.HotelRoomRule.typename,
            "dateTime": dateTime,
            "descriptions": descriptions,
            "isModifiable": isModifiable,
            "nonRefundable": nonRefundable,
            "ordinal": ordinal,
            "type": type._fieldData,
          ])
        }

        /// TermsAndConditions.Rule.Type_SelectionSet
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
            IOSChinaHotelRoomTermsAndConditionsFragment.TermsAndConditions.Rule.Type_SelectionSet.self,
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