// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Guest info per cart line item
  struct CommerceCreateGuestInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cartId: ID,
      cartLineItemGroupId: GraphQLNullable<ID> = nil,
      cartLineItemId: ID,
      isPrimary: GraphQLNullable<Bool> = nil,
      rewardsNumber: GraphQLNullable<String> = nil,
      numberInParty: GraphQLNullable<Int32> = nil,
      childAges: GraphQLNullable<[Int32?]> = nil,
      name: CommerceGuestNameInput,
      addresses: GraphQLNullable<[CommerceGuestAddressInput?]> = nil,
      emails: GraphQLNullable<[CommerceGuestEmailInput]> = nil,
      phones: GraphQLNullable<[CommerceGuestPhoneInput?]> = nil
    ) {
      __data = InputDict([
        "cartId": cartId,
        "cartLineItemGroupId": cartLineItemGroupId,
        "cartLineItemId": cartLineItemId,
        "isPrimary": isPrimary,
        "rewardsNumber": rewardsNumber,
        "numberInParty": numberInParty,
        "childAges": childAges,
        "name": name,
        "addresses": addresses,
        "emails": emails,
        "phones": phones
      ])
    }

    /// Identifier of the cart to create a guest for
    public var cartId: ID {
      get { __data["cartId"] }
      set { __data["cartId"] = newValue }
    }

    /// Identifier for the cart line item group to create a guest for
    public var cartLineItemGroupId: GraphQLNullable<ID> {
      get { __data["cartLineItemGroupId"] }
      set { __data["cartLineItemGroupId"] = newValue }
    }

    /// Identifier for the cart line item to create a guest for
    public var cartLineItemId: ID {
      get { __data["cartLineItemId"] }
      set { __data["cartLineItemId"] = newValue }
    }

    /// Whether guest is the reservation owner
    public var isPrimary: GraphQLNullable<Bool> {
      get { __data["isPrimary"] }
      set { __data["isPrimary"] = newValue }
    }

    /// Rewards number
    public var rewardsNumber: GraphQLNullable<String> {
      get { __data["rewardsNumber"] }
      set { __data["rewardsNumber"] = newValue }
    }

    /// Total number of guests in a room
    public var numberInParty: GraphQLNullable<Int32> {
      get { __data["numberInParty"] }
      set { __data["numberInParty"] = newValue }
    }

    /// List of child ages, 0-17 inclusive
    public var childAges: GraphQLNullable<[Int32?]> {
      get { __data["childAges"] }
      set { __data["childAges"] = newValue }
    }

    /// Guest names
    public var name: CommerceGuestNameInput {
      get { __data["name"] }
      set { __data["name"] = newValue }
    }

    /// Guest addresses
    public var addresses: GraphQLNullable<[CommerceGuestAddressInput?]> {
      get { __data["addresses"] }
      set { __data["addresses"] = newValue }
    }

    /// Guest emails
    public var emails: GraphQLNullable<[CommerceGuestEmailInput]> {
      get { __data["emails"] }
      set { __data["emails"] = newValue }
    }

    /// Guest phone numbers
    public var phones: GraphQLNullable<[CommerceGuestPhoneInput?]> {
      get { __data["phones"] }
      set { __data["phones"] = newValue }
    }
  }

}