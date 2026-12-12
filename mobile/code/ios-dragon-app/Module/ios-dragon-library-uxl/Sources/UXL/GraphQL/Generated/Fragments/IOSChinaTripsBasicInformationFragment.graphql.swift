// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaTripsBasicInformationFragment: UXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsBasicInformationFragment on LineItemBasicInformation { __typename cancellationNumber startDate endDate status { __typename ...iOSChinaCodeDescriptionFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.LineItemBasicInformation }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("cancellationNumber", String?.self),
      .field("startDate", UXLGraph.Date?.self),
      .field("endDate", UXLGraph.Date?.self),
      .field("status", Status?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsBasicInformationFragment.self
    ] }

    /// Cancellation number for cancelled items
    public var cancellationNumber: String? { __data["cancellationNumber"] }
    /// Start date
    public var startDate: UXLGraph.Date? { __data["startDate"] }
    /// End date
    public var endDate: UXLGraph.Date? { __data["endDate"] }
    /// Reserved, active, physical checked-in, mobile checked-in, etc.
    public var status: Status? { __data["status"] }

    public init(
      cancellationNumber: String? = nil,
      startDate: UXLGraph.Date? = nil,
      endDate: UXLGraph.Date? = nil,
      status: Status? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": UXLGraph.Objects.LineItemBasicInformation.typename,
        "cancellationNumber": cancellationNumber,
        "startDate": startDate,
        "endDate": endDate,
        "status": status._fieldData,
      ])
    }

    /// Status
    ///
    /// Parent Type: `Lookup`
    nonisolated public struct Status: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaCodeDescriptionFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsBasicInformationFragment.Status.self,
        IOSChinaCodeDescriptionFragment.self
      ] }

      /// Unique language-independent identifier
      public var code: String { __data["code"] }
      /// In-language description
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCodeDescriptionFragment: IOSChinaCodeDescriptionFragment { _toFragment() }
      }

      public init(
        code: String,
        description: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Lookup.typename,
          "code": code,
          "description": description,
        ])
      }
    }
  }

}