// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension ShopUXLGraph {
  /// input to retrieve a reslink event by id
  struct GroupsGetReslinkEventByIdInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      eventId: ID,
      activeStatus: GraphQLNullable<GraphQLEnum<GroupStatusEnum>> = nil,
      groupBlockCodeExactMatch: GraphQLNullable<Bool> = nil,
      reslinkType: GraphQLEnum<GroupsReslinkEventType>
    ) {
      __data = InputDict([
        "eventId": eventId,
        "activeStatus": activeStatus,
        "groupBlockCodeExactMatch": groupBlockCodeExactMatch,
        "reslinkType": reslinkType
      ])
    }

    /// reslink event id in couchbase
    public var eventId: ID {
      get { __data["eventId"] }
      set { __data["eventId"] = newValue }
    }

    /// Indicates whether to include cancelled group blocks or active group blocks in the search
    public var activeStatus: GraphQLNullable<GraphQLEnum<GroupStatusEnum>> {
      get { __data["activeStatus"] }
      set { __data["activeStatus"] = newValue }
    }

    /// In case of true, search group block for exact group block code
    public var groupBlockCodeExactMatch: GraphQLNullable<Bool> {
      get { __data["groupBlockCodeExactMatch"] }
      set { __data["groupBlockCodeExactMatch"] = newValue }
    }

    /// reslink type - GRP/CORP
    public var reslinkType: GraphQLEnum<GroupsReslinkEventType> {
      get { __data["reslinkType"] }
      set { __data["reslinkType"] = newValue }
    }
  }

}