// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  /// Input for Enrollment Privacy Consents
  nonisolated struct EnrollmentPrivacyConsents: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      optIn: GraphQLNullable<Bool> = nil,
      code: GraphQLNullable<GraphQLEnum<EnrollmentPrivacyConsentTypes>> = nil
    ) {
      __data = InputDict([
        "optIn": optIn,
        "code": code
      ])
    }

    @available(*, deprecated, message: "Argument 'type' is deprecated.")
    public init(
      type: GraphQLNullable<LookupInput> = nil,
      optIn: GraphQLNullable<Bool> = nil,
      code: GraphQLNullable<GraphQLEnum<EnrollmentPrivacyConsentTypes>> = nil
    ) {
      __data = InputDict([
        "type": type,
        "optIn": optIn,
        "code": code
      ])
    }

    @available(*, deprecated, message: "Use code field instead")
    public var type: GraphQLNullable<LookupInput> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    public var optIn: GraphQLNullable<Bool> {
      get { __data["optIn"] }
      set { __data["optIn"] = newValue }
    }

    public var code: GraphQLNullable<GraphQLEnum<EnrollmentPrivacyConsentTypes>> {
      get { __data["code"] }
      set { __data["code"] = newValue }
    }
  }

}