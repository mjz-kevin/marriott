// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public protocol MobileKeyUXLGraph_SelectionSet: ApolloAPI.SelectionSet & ApolloAPI.RootSelectionSet
where Schema == MobileKeyUXLGraph.SchemaMetadata {}

public protocol MobileKeyUXLGraph_InlineFragment: ApolloAPI.SelectionSet & ApolloAPI.InlineFragment
where Schema == MobileKeyUXLGraph.SchemaMetadata {}

public protocol MobileKeyUXLGraph_MutableSelectionSet: ApolloAPI.MutableRootSelectionSet
where Schema == MobileKeyUXLGraph.SchemaMetadata {}

public protocol MobileKeyUXLGraph_MutableInlineFragment: ApolloAPI.MutableSelectionSet & ApolloAPI.InlineFragment
where Schema == MobileKeyUXLGraph.SchemaMetadata {}

public extension MobileKeyUXLGraph {
  typealias SelectionSet = MobileKeyUXLGraph_SelectionSet

  typealias InlineFragment = MobileKeyUXLGraph_InlineFragment

  typealias MutableSelectionSet = MobileKeyUXLGraph_MutableSelectionSet

  typealias MutableInlineFragment = MobileKeyUXLGraph_MutableInlineFragment

  enum SchemaMetadata: ApolloAPI.SchemaMetadata {
    public static let configuration: any ApolloAPI.SchemaConfiguration.Type = SchemaConfiguration.self

    @_spi(Execution) public static func objectType(forTypename typename: String) -> ApolloAPI.Object? {
      switch typename {
      case "GuestServicesMutation": return MobileKeyUXLGraph.Objects.GuestServicesMutation
      case "GuestServicesQuery": return MobileKeyUXLGraph.Objects.GuestServicesQuery
      case "HotelOperationsMutation": return MobileKeyUXLGraph.Objects.HotelOperationsMutation
      case "HotelOperationsQuery": return MobileKeyUXLGraph.Objects.HotelOperationsQuery
      case "HotelOpsConfirmDeviceRegistration": return MobileKeyUXLGraph.Objects.HotelOpsConfirmDeviceRegistration
      case "HotelOpsConfirmDeviceRegistrationErrors": return MobileKeyUXLGraph.Objects.HotelOpsConfirmDeviceRegistrationErrors
      case "HotelOpsCreateDigitalCheckIn": return MobileKeyUXLGraph.Objects.HotelOpsCreateDigitalCheckIn
      case "HotelOpsCreateDigitalCheckInResponseErrors": return MobileKeyUXLGraph.Objects.HotelOpsCreateDigitalCheckInResponseErrors
      case "HotelOpsCreateDigitalKeyErrors": return MobileKeyUXLGraph.Objects.HotelOpsCreateDigitalKeyErrors
      case "HotelOpsDeviceRegistrationToken": return MobileKeyUXLGraph.Objects.HotelOpsDeviceRegistrationToken
      case "HotelOpsDeviceRegistrationTokenErrors": return MobileKeyUXLGraph.Objects.HotelOpsDeviceRegistrationTokenErrors
      case "HotelOpsUpdateDigitalKeyDownloadErrors": return MobileKeyUXLGraph.Objects.HotelOpsUpdateDigitalKeyDownloadErrors
      case "HotelOpsUpdateDigitalKeyUsedErrors": return MobileKeyUXLGraph.Objects.HotelOpsUpdateDigitalKeyUsedErrors
      case "HotelOpsVendorRegistrationToken": return MobileKeyUXLGraph.Objects.HotelOpsVendorRegistrationToken
      case "Mutation": return MobileKeyUXLGraph.Objects.Mutation
      case "Query": return MobileKeyUXLGraph.Objects.Query
      case "ResponseError": return MobileKeyUXLGraph.Objects.ResponseError
      case "ResponseStatusError": return MobileKeyUXLGraph.Objects.ResponseStatusError
      case "ResponseSuccess": return MobileKeyUXLGraph.Objects.ResponseSuccess
      default: return nil
      }
    }
  }

  enum Objects {}
  enum Interfaces {}
  enum Unions {}

}