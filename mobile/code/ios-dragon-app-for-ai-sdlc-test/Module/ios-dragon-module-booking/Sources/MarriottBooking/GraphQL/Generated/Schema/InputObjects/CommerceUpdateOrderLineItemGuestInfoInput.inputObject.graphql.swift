// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Guests' basic information such as name and contact info
  struct CommerceUpdateOrderLineItemGuestInfoInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      addresses: GraphQLNullable<[CommerceGuestAddressInput]> = nil,
      emails: GraphQLNullable<[CommerceGuestEmailInput]> = nil,
      name: CommerceGuestNameInput,
      phones: GraphQLNullable<[CommerceUpdateOrderLineItemGuestPhoneInput]> = nil,
      arrivalInfo: GraphQLNullable<CommerceUpdateOrderLineItemArrivalDepartureInput> = nil,
      numberInParty: GraphQLNullable<Int32> = nil,
      childAges: GraphQLNullable<[Int32?]> = nil
    ) {
      __data = InputDict([
        "addresses": addresses,
        "emails": emails,
        "name": name,
        "phones": phones,
        "arrivalInfo": arrivalInfo,
        "numberInParty": numberInParty,
        "childAges": childAges
      ])
    }

    /// Guest addresses
    public var addresses: GraphQLNullable<[CommerceGuestAddressInput]> {
      get { __data["addresses"] }
      set { __data["addresses"] = newValue }
    }

    /// Guest emails
    public var emails: GraphQLNullable<[CommerceGuestEmailInput]> {
      get { __data["emails"] }
      set { __data["emails"] = newValue }
    }

    /// Guest names
    public var name: CommerceGuestNameInput {
      get { __data["name"] }
      set { __data["name"] = newValue }
    }

    /// Guest phone numbers
    public var phones: GraphQLNullable<[CommerceUpdateOrderLineItemGuestPhoneInput]> {
      get { __data["phones"] }
      set { __data["phones"] = newValue }
    }

    /// Information about when the guest is estimated to check-in to the property
    public var arrivalInfo: GraphQLNullable<CommerceUpdateOrderLineItemArrivalDepartureInput> {
      get { __data["arrivalInfo"] }
      set { __data["arrivalInfo"] = newValue }
    }

    /// Total number of guests in a room
    public var numberInParty: GraphQLNullable<Int32> {
      get { __data["numberInParty"] }
      set { __data["numberInParty"] = newValue }
    }

    /// Child Ages
    public var childAges: GraphQLNullable<[Int32?]> {
      get { __data["childAges"] }
      set { __data["childAges"] = newValue }
    }
  }

}