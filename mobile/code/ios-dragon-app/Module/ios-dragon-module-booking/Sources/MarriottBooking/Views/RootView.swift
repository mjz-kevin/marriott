////
////  ContentView.swift
////  MarriottBooking
////
////  Created by lyang008 on 2025/6/24.
////
//
//import SwiftUI
//import UXL
//import CommonUI
//import CommonData
//
//struct RootView: View {
//    private let configuration: BookingModuleConfiguration
//    private let property: PropertyData
//    @State private var navigation = Navigation()
//    @State var roomStore: RoomStore
//    @State var propertyStore: PropertyStore
//    
//    init(
//        property: PropertyData,
//        configuration: BookingModuleConfiguration
//    ) {
//        self.property = property
//        self.configuration = configuration
//        self.roomStore = RoomStore(
//            uxlClient: configuration.uxlClient,
//            propertyId: property.id
//        )
//        self.propertyStore = configuration.propertyStore
//    }
//    
//    var body: some View {
//        NavigationStack(path: $navigation.path) {
//            RoomListView(
//                property: property,
//                delegate: configuration.delegate
//            )
//            .navigationDestination(for: Destination.self) { destination in
//                Group {
//                    switch destination {
//                    case .rateList(let room):
//                        RateListView(room: room)
//                    case .reviewReseveration:
//                        ReviewReservationView(
//                            configuration: configuration,
//                            propertyId: property.id
//                        )
//                    case .reseverationConfimation:
//                        ReseverationConfimationView()
//                    case .hotelDetail(let propertyData):
//                        AnyView(
//                            configuration
//                                .delegate
//                                .requestHotelDetail(for: propertyData, searchCriteria: nil)
//                        )
//                    case .addPaymentMethod(let id, let payment):
//                        PaymentMethodEditScreen(
//                            propertyId: id,
//                            payment: payment,
//                            configuration: configuration,
//                            totalCardCount: 0
//                        )
//                    case .editGuestInformation(let guestProfile, let commerceCart):
//                        EditGuestInformationView(guestProfile: guestProfile, configuration: configuration, commerceCart: commerceCart)
//                    }
//                }
//            }
//        }
//        .environment(roomStore)
//        .environment(propertyStore)
//        .environment(navigation)
//        .environment(configuration.authEnvironment)
//        .hotelBrand(from: property.brandCode)
//    }
//}
