// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderAddOnFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderAddOnFragment on CommerceOrderAddOn { __typename id category { __typename ...iOSChinaTripsLookupFragment } description endDate guestRoomType isGuestViewable maxAllowableRequests numberOfRequestSlots requestCode startDate status }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderAddOn }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", String?.self),
      .field("category", Category?.self),
      .field("description", String?.self),
      .field("endDate", TripsUXLGraph.Date?.self),
      .field("guestRoomType", GraphQLEnum<TripsUXLGraph.CommerceGuestRoomTypeAttribute>?.self),
      .field("isGuestViewable", Bool?.self),
      .field("maxAllowableRequests", Int?.self),
      .field("numberOfRequestSlots", Int?.self),
      .field("requestCode", String?.self),
      .field("startDate", TripsUXLGraph.Date?.self),
      .field("status", GraphQLEnum<TripsUXLGraph.ProductAddOnRequestStatus>?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderAddOnFragment.self
    ] }

    /// Sequence number representing id of this object, example: SPR001
    public var id: String? { __data["id"] }
    /// Add-on category, i.e. kitchen type, bed type, accessibility, etc.
    public var category: Category? { __data["category"] }
    /// Description of add-on
    public var description: String? { __data["description"] }
    /// End date for add-on request, YYYY-MM-DD
    public var endDate: TripsUXLGraph.Date? { __data["endDate"] }
    /// Guest room type, i.e. suites, king bed rooms, villa, etc.
    public var guestRoomType: GraphQLEnum<TripsUXLGraph.CommerceGuestRoomTypeAttribute>? { __data["guestRoomType"] }
    /// Set to true for guest viewable
    public var isGuestViewable: Bool? { __data["isGuestViewable"] }
    /// Maximum number of preferences that can be specified
    public var maxAllowableRequests: Int? { __data["maxAllowableRequests"] }
    /// Number of units of the add-on requested
    public var numberOfRequestSlots: Int? { __data["numberOfRequestSlots"] }
    /// Request code of special request preference or add-on
    public var requestCode: String? { __data["requestCode"] }
    /// Start date for add-on request, YYYY-MM-DD
    public var startDate: TripsUXLGraph.Date? { __data["startDate"] }
    /// Status of add-on request, i.e. guaranteed, denied, requested, etc.
    public var status: GraphQLEnum<TripsUXLGraph.ProductAddOnRequestStatus>? { __data["status"] }

    /// Category
    ///
    /// Parent Type: `Lookup`
    public struct Category: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsLookupFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderAddOnFragment.Category.self,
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

}