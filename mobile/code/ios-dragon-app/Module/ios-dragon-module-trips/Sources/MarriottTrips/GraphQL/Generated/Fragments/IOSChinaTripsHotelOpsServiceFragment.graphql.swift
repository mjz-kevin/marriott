// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelOpsServiceFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelOpsServiceFragment on HotelOpsService { __typename code description category { __typename code description } isGuestVisible isDueDateAllowed isRequestNoteRequired minCount maxCount }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsService }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String?.self),
      .field("description", String?.self),
      .field("category", Category?.self),
      .field("isGuestVisible", Bool?.self),
      .field("isDueDateAllowed", Bool?.self),
      .field("isRequestNoteRequired", Bool?.self),
      .field("minCount", Int?.self),
      .field("maxCount", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelOpsServiceFragment.self
    ] }

    /// Guest service code
    public var code: String? { __data["code"] }
    /// Service description
    public var description: String? { __data["description"] }
    /// Service category details
    public var category: Category? { __data["category"] }
    /// Whether the service request will be visible to the guest
    public var isGuestVisible: Bool? { __data["isGuestVisible"] }
    /// Indicator if due date is allowed
    public var isDueDateAllowed: Bool? { __data["isDueDateAllowed"] }
    /// Indicator if guest service request note/comment is required
    public var isRequestNoteRequired: Bool? { __data["isRequestNoteRequired"] }
    /// Minimum count of service request
    public var minCount: Int? { __data["minCount"] }
    /// Maximum count of service request
    public var maxCount: Int? { __data["maxCount"] }

    /// Category
    ///
    /// Parent Type: `HotelOpsServiceCategoryDetail`
    public struct Category: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsServiceCategoryDetail }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("code", String?.self),
        .field("description", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelOpsServiceFragment.Category.self
      ] }

      /// Category code
      public var code: String? { __data["code"] }
      /// Category description
      public var description: String? { __data["description"] }
    }
  }

}