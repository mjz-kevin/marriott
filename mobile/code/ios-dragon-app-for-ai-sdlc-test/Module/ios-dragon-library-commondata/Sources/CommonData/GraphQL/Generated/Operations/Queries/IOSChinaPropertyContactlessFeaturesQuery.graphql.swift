// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaPropertyContactlessFeaturesQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaPropertyContactlessFeaturesQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaPropertyContactlessFeaturesQuery($propertyIds: [ID]!) { contactlessFeatures(propertyIds: $propertyIds) { __typename propertyCode mobileKeyEnabled } }"#
      ))

    public var propertyIds: [ID?]

    public init(propertyIds: [ID?]) {
      self.propertyIds = propertyIds
    }

    @_spi(Unsafe) public var __variables: Variables? { ["propertyIds": propertyIds] }

    public struct Data: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("contactlessFeatures", [ContactlessFeature?]?.self, arguments: ["propertyIds": .variable("propertyIds")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyContactlessFeaturesQuery.Data.self
      ] }

      public var contactlessFeatures: [ContactlessFeature?]? { __data["contactlessFeatures"] }

      /// ContactlessFeature
      ///
      /// Parent Type: `PropertyContactlessFeatures`
      public struct ContactlessFeature: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyContactlessFeatures }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("propertyCode", String?.self),
          .field("mobileKeyEnabled", Bool?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyContactlessFeaturesQuery.Data.ContactlessFeature.self
        ] }

        /// MARSHA/DSP Code
        public var propertyCode: String? { __data["propertyCode"] }
        /// Whether mobile key is enabled
        public var mobileKeyEnabled: Bool? { __data["mobileKeyEnabled"] }
      }
    }
  }

}