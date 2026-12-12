// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct IOSChinaDynamicContentQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaDynamicContentQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaDynamicContentQuery($input: DCADynamicContentInput!) { dynamicContentByChannelAndMboxes(input: $input) { __typename mboxes { __typename bullet1 bullet2 bullet3 callToActionText1 callToActionText2 caption captionUrl descriptionLong descriptionMedium descriptionShort destinationUrl1 destinationUrl2 eyebrowText headerLong headerMedium headerShort image { __typename ...iOSChinaMBoxDacImageFragment } imageAssetId legalLong legalShort localeOfContent logo { __typename ...iOSChinaMBoxDacImageFragment } logoAssetId mathLabel1 mathLabel2 mathLabel3 mathTitle mathType mathValue mboxName metadata promotionalTag responseTokens } } }"#,
        fragments: [IOSChinaMBoxDacImageFragment.self]
      ))

    public var input: DCADynamicContentInput

    public init(input: DCADynamicContentInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: MBoxUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MBoxUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("dynamicContentByChannelAndMboxes", DynamicContentByChannelAndMboxes?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaDynamicContentQuery.Data.self
      ] }

      public var dynamicContentByChannelAndMboxes: DynamicContentByChannelAndMboxes? { __data["dynamicContentByChannelAndMboxes"] }

      /// DynamicContentByChannelAndMboxes
      ///
      /// Parent Type: `DCADynamicContentResponse`
      public struct DynamicContentByChannelAndMboxes: MBoxUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MBoxUXLGraph.Objects.DCADynamicContentResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("mboxes", [Mbox].self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaDynamicContentQuery.Data.DynamicContentByChannelAndMboxes.self
        ] }

        public var mboxes: [Mbox] { __data["mboxes"] }

        /// DynamicContentByChannelAndMboxes.Mbox
        ///
        /// Parent Type: `DCADynamicContentMbox`
        public struct Mbox: MBoxUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MBoxUXLGraph.Objects.DCADynamicContentMbox }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("bullet1", String?.self),
            .field("bullet2", String?.self),
            .field("bullet3", String?.self),
            .field("callToActionText1", String?.self),
            .field("callToActionText2", String?.self),
            .field("caption", String?.self),
            .field("captionUrl", String?.self),
            .field("descriptionLong", String?.self),
            .field("descriptionMedium", String?.self),
            .field("descriptionShort", String?.self),
            .field("destinationUrl1", String?.self),
            .field("destinationUrl2", String?.self),
            .field("eyebrowText", String?.self),
            .field("headerLong", String?.self),
            .field("headerMedium", String?.self),
            .field("headerShort", String?.self),
            .field("image", Image?.self),
            .field("imageAssetId", String?.self),
            .field("legalLong", String?.self),
            .field("legalShort", String?.self),
            .field("localeOfContent", String?.self),
            .field("logo", Logo?.self),
            .field("logoAssetId", String?.self),
            .field("mathLabel1", String?.self),
            .field("mathLabel2", String?.self),
            .field("mathLabel3", String?.self),
            .field("mathTitle", String?.self),
            .field("mathType", String?.self),
            .field("mathValue", String?.self),
            .field("mboxName", String?.self),
            .field("metadata", MBoxUXLGraph.JSON?.self),
            .field("promotionalTag", String?.self),
            .field("responseTokens", MBoxUXLGraph.JSON?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaDynamicContentQuery.Data.DynamicContentByChannelAndMboxes.Mbox.self
          ] }

          public var bullet1: String? { __data["bullet1"] }
          public var bullet2: String? { __data["bullet2"] }
          public var bullet3: String? { __data["bullet3"] }
          public var callToActionText1: String? { __data["callToActionText1"] }
          public var callToActionText2: String? { __data["callToActionText2"] }
          public var caption: String? { __data["caption"] }
          public var captionUrl: String? { __data["captionUrl"] }
          public var descriptionLong: String? { __data["descriptionLong"] }
          public var descriptionMedium: String? { __data["descriptionMedium"] }
          public var descriptionShort: String? { __data["descriptionShort"] }
          public var destinationUrl1: String? { __data["destinationUrl1"] }
          public var destinationUrl2: String? { __data["destinationUrl2"] }
          public var eyebrowText: String? { __data["eyebrowText"] }
          public var headerLong: String? { __data["headerLong"] }
          public var headerMedium: String? { __data["headerMedium"] }
          public var headerShort: String? { __data["headerShort"] }
          public var image: Image? { __data["image"] }
          public var imageAssetId: String? { __data["imageAssetId"] }
          public var legalLong: String? { __data["legalLong"] }
          public var legalShort: String? { __data["legalShort"] }
          public var localeOfContent: String? { __data["localeOfContent"] }
          public var logo: Logo? { __data["logo"] }
          public var logoAssetId: String? { __data["logoAssetId"] }
          public var mathLabel1: String? { __data["mathLabel1"] }
          public var mathLabel2: String? { __data["mathLabel2"] }
          public var mathLabel3: String? { __data["mathLabel3"] }
          public var mathTitle: String? { __data["mathTitle"] }
          public var mathType: String? { __data["mathType"] }
          public var mathValue: String? { __data["mathValue"] }
          public var mboxName: String? { __data["mboxName"] }
          public var metadata: MBoxUXLGraph.JSON? { __data["metadata"] }
          public var promotionalTag: String? { __data["promotionalTag"] }
          public var responseTokens: MBoxUXLGraph.JSON? { __data["responseTokens"] }

          /// DynamicContentByChannelAndMboxes.Mbox.Image
          ///
          /// Parent Type: `DCADacImage`
          public struct Image: MBoxUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MBoxUXLGraph.Objects.DCADacImage }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaMBoxDacImageFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaDynamicContentQuery.Data.DynamicContentByChannelAndMboxes.Mbox.Image.self,
              IOSChinaMBoxDacImageFragment.self
            ] }

            public var imageUrls: ImageUrls? { __data["imageUrls"] }
            public var imageSrc: String? { __data["imageSrc"] }
            public var defaultImage: Bool? { __data["defaultImage"] }
            public var title: String? { __data["title"] }
            public var alternateDescription: String? { __data["alternateDescription"] }
            public var caption: String? { __data["caption"] }
            public var marketingCaption: String? { __data["marketingCaption"] }
            public var isPrimary: Bool? { __data["isPrimary"] }
            public var isPrimaryArchitectural: Bool? { __data["isPrimaryArchitectural"] }
            public var isPrimaryServices: Bool? { __data["isPrimaryServices"] }
            public var isSecondaryArchitectural: Bool? { __data["isSecondaryArchitectural"] }
            public var isSecondaryServices: Bool? { __data["isSecondaryServices"] }
            /// An array containing the pool codes for this room.
            public var roomPoolCodes: [String] { __data["roomPoolCodes"] }
            /// An array containing the type codes for this room.
            public var roomTypeCodes: [String] { __data["roomTypeCodes"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaMBoxDacImageFragment: IOSChinaMBoxDacImageFragment { _toFragment() }
            }

            public typealias ImageUrls = IOSChinaMBoxDacImageFragment.ImageUrls
          }

          /// DynamicContentByChannelAndMboxes.Mbox.Logo
          ///
          /// Parent Type: `DCADacImage`
          public struct Logo: MBoxUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MBoxUXLGraph.Objects.DCADacImage }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaMBoxDacImageFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaDynamicContentQuery.Data.DynamicContentByChannelAndMboxes.Mbox.Logo.self,
              IOSChinaMBoxDacImageFragment.self
            ] }

            public var imageUrls: ImageUrls? { __data["imageUrls"] }
            public var imageSrc: String? { __data["imageSrc"] }
            public var defaultImage: Bool? { __data["defaultImage"] }
            public var title: String? { __data["title"] }
            public var alternateDescription: String? { __data["alternateDescription"] }
            public var caption: String? { __data["caption"] }
            public var marketingCaption: String? { __data["marketingCaption"] }
            public var isPrimary: Bool? { __data["isPrimary"] }
            public var isPrimaryArchitectural: Bool? { __data["isPrimaryArchitectural"] }
            public var isPrimaryServices: Bool? { __data["isPrimaryServices"] }
            public var isSecondaryArchitectural: Bool? { __data["isSecondaryArchitectural"] }
            public var isSecondaryServices: Bool? { __data["isSecondaryServices"] }
            /// An array containing the pool codes for this room.
            public var roomPoolCodes: [String] { __data["roomPoolCodes"] }
            /// An array containing the type codes for this room.
            public var roomTypeCodes: [String] { __data["roomTypeCodes"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaMBoxDacImageFragment: IOSChinaMBoxDacImageFragment { _toFragment() }
            }

            public typealias ImageUrls = IOSChinaMBoxDacImageFragment.ImageUrls
          }
        }
      }
    }
  }

}