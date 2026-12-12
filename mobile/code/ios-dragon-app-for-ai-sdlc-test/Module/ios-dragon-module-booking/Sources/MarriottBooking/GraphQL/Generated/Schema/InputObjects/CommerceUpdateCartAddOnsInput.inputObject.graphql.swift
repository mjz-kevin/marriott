// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// The inputs required to be passed when updating add-ons or non room product add-ons to a cart
  struct CommerceUpdateCartAddOnsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cartId: ID,
      itemGroups: [CommerceUpdateCartAddOnsItemGroupInput]
    ) {
      __data = InputDict([
        "cartId": cartId,
        "itemGroups": itemGroups
      ])
    }

    @available(*, deprecated, message: "Arguments 'certificateOption, fnaTopOff' are deprecated.")
    public init(
      cartId: ID,
      itemGroups: [CommerceUpdateCartAddOnsItemGroupInput],
      certificateOption: GraphQLNullable<Bool> = nil,
      fnaTopOff: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "cartId": cartId,
        "itemGroups": itemGroups,
        "certificateOption": certificateOption,
        "fnaTopOff": fnaTopOff
      ])
    }

    /// The identifier of the cart
    public var cartId: ID {
      get { __data["cartId"] }
      set { __data["cartId"] = newValue }
    }

    /// Add-ons for each line item group to be updated
    public var itemGroups: [CommerceUpdateCartAddOnsItemGroupInput] {
      get { __data["itemGroups"] }
      set { __data["itemGroups"] = newValue }
    }

    /// If the existing cart has awards attached, pass the below as true to retain them. For eapi fork only.
    @available(*, deprecated, message: "Please use input.itemGroups[].isFreeNightAwardRequired instead")
    public var certificateOption: GraphQLNullable<Bool> {
      get { __data["certificateOption"] }
      set { __data["certificateOption"] = newValue }
    }

    /// If the existing cart has awards//topOff attached, pass the below as true to retain them. For eapi fork only.
    @available(*, deprecated, message: "Please use input.itemGroups[].isApplyFnaWithTopOff instead")
    public var fnaTopOff: GraphQLNullable<Bool> {
      get { __data["fnaTopOff"] }
      set { __data["fnaTopOff"] = newValue }
    }
  }

}