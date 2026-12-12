// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Comment details
  struct CommerceOrderCommentInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      comment: [String],
      index: GraphQLNullable<Int32> = nil,
      isGuestViewable: GraphQLNullable<Bool> = nil,
      type: GraphQLNullable<GraphQLEnum<CommerceOrderCommentType>> = nil
    ) {
      __data = InputDict([
        "comment": comment,
        "index": index,
        "isGuestViewable": isGuestViewable,
        "type": type
      ])
    }

    /// user-supplied string
    public var comment: [String] {
      get { __data["comment"] }
      set { __data["comment"] = newValue }
    }

    /// Index of the comment (for EAPI compatibility, defaulting to 1)
    public var index: GraphQLNullable<Int32> {
      get { __data["index"] }
      set { __data["index"] = newValue }
    }

    /// is GuestViewable? agent-entered string
    public var isGuestViewable: GraphQLNullable<Bool> {
      get { __data["isGuestViewable"] }
      set { __data["isGuestViewable"] = newValue }
    }

    /// type of comment
    public var type: GraphQLNullable<GraphQLEnum<CommerceOrderCommentType>> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }
  }

}