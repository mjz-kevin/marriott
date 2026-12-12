// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input for application details
  struct HotelOpsApplicationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      name: GraphQLNullable<String> = nil,
      version: GraphQLNullable<String> = nil,
      status: GraphQLNullable<GraphQLEnum<HotelOpsApplicationStatus>> = nil
    ) {
      __data = InputDict([
        "name": name,
        "version": version,
        "status": status
      ])
    }

    /// Bonvoy app name
    public var name: GraphQLNullable<String> {
      get { __data["name"] }
      set { __data["name"] = newValue }
    }

    /// Bonvoy app version
    public var version: GraphQLNullable<String> {
      get { __data["version"] }
      set { __data["version"] = newValue }
    }

    /// Bonvoy app status whether it is active or inactive
    public var status: GraphQLNullable<GraphQLEnum<HotelOpsApplicationStatus>> {
      get { __data["status"] }
      set { __data["status"] = newValue }
    }
  }

}