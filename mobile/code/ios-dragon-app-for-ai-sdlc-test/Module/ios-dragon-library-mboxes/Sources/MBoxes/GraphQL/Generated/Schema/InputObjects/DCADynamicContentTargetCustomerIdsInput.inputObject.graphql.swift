// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentTargetCustomerIdsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: String,
      integrationCode: String,
      authenticatedState: GraphQLEnum<DCADynamicContentTargetCustomerIdAuthenticatedStateInput>
    ) {
      __data = InputDict([
        "id": id,
        "integrationCode": integrationCode,
        "authenticatedState": authenticatedState
      ])
    }

    public var id: String {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    public var integrationCode: String {
      get { __data["integrationCode"] }
      set { __data["integrationCode"] = newValue }
    }

    public var authenticatedState: GraphQLEnum<DCADynamicContentTargetCustomerIdAuthenticatedStateInput> {
      get { __data["authenticatedState"] }
      set { __data["authenticatedState"] = newValue }
    }
  }

}