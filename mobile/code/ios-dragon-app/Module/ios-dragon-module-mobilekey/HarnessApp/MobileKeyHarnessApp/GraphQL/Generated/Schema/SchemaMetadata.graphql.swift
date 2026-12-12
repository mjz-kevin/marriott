// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public protocol HarnessAppGraph_SelectionSet: ApolloAPI.SelectionSet & ApolloAPI.RootSelectionSet
where Schema == HarnessAppGraph.SchemaMetadata {}

public protocol HarnessAppGraph_InlineFragment: ApolloAPI.SelectionSet & ApolloAPI.InlineFragment
where Schema == HarnessAppGraph.SchemaMetadata {}

public protocol HarnessAppGraph_MutableSelectionSet: ApolloAPI.MutableRootSelectionSet
where Schema == HarnessAppGraph.SchemaMetadata {}

public protocol HarnessAppGraph_MutableInlineFragment: ApolloAPI.MutableSelectionSet & ApolloAPI.InlineFragment
where Schema == HarnessAppGraph.SchemaMetadata {}

public extension HarnessAppGraph {
  typealias SelectionSet = HarnessAppGraph_SelectionSet

  typealias InlineFragment = HarnessAppGraph_InlineFragment

  typealias MutableSelectionSet = HarnessAppGraph_MutableSelectionSet

  typealias MutableInlineFragment = HarnessAppGraph_MutableInlineFragment

  enum SchemaMetadata: ApolloAPI.SchemaMetadata {
    public static let configuration: any ApolloAPI.SchemaConfiguration.Type = SchemaConfiguration.self

    @_spi(Execution) public static func objectType(forTypename typename: String) -> ApolloAPI.Object? {
      switch typename {
      case "AuthenticationError": return HarnessAppGraph.Objects.AuthenticationError
      case "BadRequest": return HarnessAppGraph.Objects.BadRequest
      case "CommerceOrder": return HarnessAppGraph.Objects.CommerceOrder
      case "CommerceOrderConnection": return HarnessAppGraph.Objects.CommerceOrderConnection
      case "CommerceOrderEdge": return HarnessAppGraph.Objects.CommerceOrderEdge
      case "CommerceOrderItem": return HarnessAppGraph.Objects.CommerceOrderItem
      case "CommerceOrderItemProductHotelOps": return HarnessAppGraph.Objects.CommerceOrderItemProductHotelOps
      case "CommerceOrderItemProductHotelOpsKey": return HarnessAppGraph.Objects.CommerceOrderItemProductHotelOpsKey
      case "CommerceOrderItemProductTypeHotelRoom": return HarnessAppGraph.Objects.CommerceOrderItemProductTypeHotelRoom
      case "Customer": return HarnessAppGraph.Objects.Customer
      case "ForbiddenError": return HarnessAppGraph.Objects.ForbiddenError
      case "GuestServicesMutation": return HarnessAppGraph.Objects.GuestServicesMutation
      case "HotelOperationsMutation": return HarnessAppGraph.Objects.HotelOperationsMutation
      case "HotelOpsAdditionalAccessInformation": return HarnessAppGraph.Objects.HotelOpsAdditionalAccessInformation
      case "HotelOpsApplication": return HarnessAppGraph.Objects.HotelOpsApplication
      case "HotelOpsCreateDigitalCheckIn": return HarnessAppGraph.Objects.HotelOpsCreateDigitalCheckIn
      case "HotelOpsCreateDigitalCheckInResponseErrors": return HarnessAppGraph.Objects.HotelOpsCreateDigitalCheckInResponseErrors
      case "HotelOpsDigitalGuestServiceDevice": return HarnessAppGraph.Objects.HotelOpsDigitalGuestServiceDevice
      case "HotelOpsDigitalGuestServiceDeviceDetail": return HarnessAppGraph.Objects.HotelOpsDigitalGuestServiceDeviceDetail
      case "HotelOpsDigitalKey": return HarnessAppGraph.Objects.HotelOpsDigitalKey
      case "HotelOpsDigitalKeyDetail": return HarnessAppGraph.Objects.HotelOpsDigitalKeyDetail
      case "HotelOpsDigitalKeyErrors": return HarnessAppGraph.Objects.HotelOpsDigitalKeyErrors
      case "HotelOpsDigitalKeyInfo": return HarnessAppGraph.Objects.HotelOpsDigitalKeyInfo
      case "HotelOpsDigitalRoom": return HarnessAppGraph.Objects.HotelOpsDigitalRoom
      case "HotelOpsStay": return HarnessAppGraph.Objects.HotelOpsStay
      case "HotelOpsStayResponseErrors": return HarnessAppGraph.Objects.HotelOpsStayResponseErrors
      case "HotelOpsStayStatus": return HarnessAppGraph.Objects.HotelOpsStayStatus
      case "InternalServerError": return HarnessAppGraph.Objects.InternalServerError
      case "Mutation": return HarnessAppGraph.Objects.Mutation
      case "NotFoundError": return HarnessAppGraph.Objects.NotFoundError
      case "PageInfo": return HarnessAppGraph.Objects.PageInfo
      case "Query": return HarnessAppGraph.Objects.Query
      case "ResponseError": return HarnessAppGraph.Objects.ResponseError
      case "ResponseStatusError": return HarnessAppGraph.Objects.ResponseStatusError
      case "ResponseStatusWarning": return HarnessAppGraph.Objects.ResponseStatusWarning
      case "UserInputError": return HarnessAppGraph.Objects.UserInputError
      default: return nil
      }
    }
  }

  enum Objects {}
  enum Interfaces {}
  enum Unions {}

}