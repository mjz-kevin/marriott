// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MBoxUXLGraph {
  struct DCADynamicContentInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      mboxes: [DCADynamicContentMboxInput],
      property: DCADynamicContentTargetPropertyInput,
      context: DCADynamicContentTargetContextInput,
      id: GraphQLNullable<DCADynamicContentTargetIdInput> = nil,
      experienceCloud: GraphQLNullable<DCADynamicContentTargetExperienceCloudInput> = nil,
      source: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "mboxes": mboxes,
        "property": property,
        "context": context,
        "id": id,
        "experienceCloud": experienceCloud,
        "source": source
      ])
    }

    public var mboxes: [DCADynamicContentMboxInput] {
      get { __data["mboxes"] }
      set { __data["mboxes"] = newValue }
    }

    public var property: DCADynamicContentTargetPropertyInput {
      get { __data["property"] }
      set { __data["property"] = newValue }
    }

    public var context: DCADynamicContentTargetContextInput {
      get { __data["context"] }
      set { __data["context"] = newValue }
    }

    public var id: GraphQLNullable<DCADynamicContentTargetIdInput> {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    public var experienceCloud: GraphQLNullable<DCADynamicContentTargetExperienceCloudInput> {
      get { __data["experienceCloud"] }
      set { __data["experienceCloud"] = newValue }
    }

    public var source: GraphQLNullable<String> {
      get { __data["source"] }
      set { __data["source"] = newValue }
    }
  }

}