// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public protocol MBoxUXLGraph_SelectionSet: ApolloAPI.SelectionSet & ApolloAPI.RootSelectionSet
where Schema == MBoxUXLGraph.SchemaMetadata {}

public protocol MBoxUXLGraph_InlineFragment: ApolloAPI.SelectionSet & ApolloAPI.InlineFragment
where Schema == MBoxUXLGraph.SchemaMetadata {}

public protocol MBoxUXLGraph_MutableSelectionSet: ApolloAPI.MutableRootSelectionSet
where Schema == MBoxUXLGraph.SchemaMetadata {}

public protocol MBoxUXLGraph_MutableInlineFragment: ApolloAPI.MutableSelectionSet & ApolloAPI.InlineFragment
where Schema == MBoxUXLGraph.SchemaMetadata {}

public extension MBoxUXLGraph {
  typealias SelectionSet = MBoxUXLGraph_SelectionSet

  typealias InlineFragment = MBoxUXLGraph_InlineFragment

  typealias MutableSelectionSet = MBoxUXLGraph_MutableSelectionSet

  typealias MutableInlineFragment = MBoxUXLGraph_MutableInlineFragment

  enum SchemaMetadata: ApolloAPI.SchemaMetadata {
    public static let configuration: any ApolloAPI.SchemaConfiguration.Type = SchemaConfiguration.self

    @_spi(Execution) public static func objectType(forTypename typename: String) -> ApolloAPI.Object? {
      switch typename {
      case "DCADacImage": return MBoxUXLGraph.Objects.DCADacImage
      case "DCADacImageRendition": return MBoxUXLGraph.Objects.DCADacImageRendition
      case "DCADynamicContentMbox": return MBoxUXLGraph.Objects.DCADynamicContentMbox
      case "DCADynamicContentResponse": return MBoxUXLGraph.Objects.DCADynamicContentResponse
      case "Query": return MBoxUXLGraph.Objects.Query
      default: return nil
      }
    }
  }

  enum Objects {}
  enum Interfaces {}
  enum Unions {}

}