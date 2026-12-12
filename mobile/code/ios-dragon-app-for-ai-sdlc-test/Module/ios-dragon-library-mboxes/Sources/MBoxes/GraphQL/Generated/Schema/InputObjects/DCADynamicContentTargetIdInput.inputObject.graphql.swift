// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentTargetIdInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      tntId: GraphQLNullable<String> = nil,
      thirdPartyId: GraphQLNullable<String> = nil,
      marketingCloudVisitorId: GraphQLNullable<String> = nil,
      customerIds: GraphQLNullable<[DCADynamicContentTargetCustomerIdsInput]> = nil,
      fpids: GraphQLNullable<[Fpid]> = nil
    ) {
      __data = InputDict([
        "tntId": tntId,
        "thirdPartyId": thirdPartyId,
        "marketingCloudVisitorId": marketingCloudVisitorId,
        "customerIds": customerIds,
        "fpids": fpids
      ])
    }

    public var tntId: GraphQLNullable<String> {
      get { __data["tntId"] }
      set { __data["tntId"] = newValue }
    }

    public var thirdPartyId: GraphQLNullable<String> {
      get { __data["thirdPartyId"] }
      set { __data["thirdPartyId"] = newValue }
    }

    public var marketingCloudVisitorId: GraphQLNullable<String> {
      get { __data["marketingCloudVisitorId"] }
      set { __data["marketingCloudVisitorId"] = newValue }
    }

    public var customerIds: GraphQLNullable<[DCADynamicContentTargetCustomerIdsInput]> {
      get { __data["customerIds"] }
      set { __data["customerIds"] = newValue }
    }

    public var fpids: GraphQLNullable<[Fpid]> {
      get { __data["fpids"] }
      set { __data["fpids"] = newValue }
    }
  }

}