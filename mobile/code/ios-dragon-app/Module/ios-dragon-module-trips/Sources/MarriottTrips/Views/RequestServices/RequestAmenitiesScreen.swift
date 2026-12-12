//
//  RequestAmenitiesScreen.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/13/2025.
//

import SwiftUI
import CommonUI

struct RequestAmenitiesScreen: View {
    
    @Environment(Trip.self) var trip
    @Environment(DataStore.self) var dataStore
    @Environment(\.navControl) var navControl
    @Environment(\.snackbar) var snackbar

    @State private var scrollOffset: CGFloat = 0
    @State private var isLoading = false
    @State private var serviceQuantities: [String: Int] = [:]
    var category: Lookup<GuestServiceCategoryCode>
    
    var amenityServices: [GuestServiceOption] {
        trip.services.options.filter { service in
            service.category?.code == category.code
        }
    }
    
    var categoryDescription: String {
        category.description ?? ""
    }
    
    @ViewBuilder func amenityListItem(for service: GuestServiceOption) -> some View {
        AmenityListStepper(
            value: Binding(
                get: { serviceQuantities[service.service.code.rawValue] ?? 0 },
                set: { serviceQuantities[service.service.code.rawValue] = $0 }
            ),
            range: service.minCount...service.maxCount, icon: service.service.code.icon,
            text: Text(service.service.description ?? "")
        )
    }
    
    var body: some View {
        TrackableScrollView(title: .init(stringLiteral: categoryDescription)) {
            Section {
                ListStack {
                    ForEach(amenityServices, id: \.service.code) { service in
                        amenityListItem(for: service)
                    }
                }
                .listStackStyle(.separatedList)
            }
            .sectionStyle(.overlineHeader)
            .sectionPadding(.all, 0)
            .padding(.horizontal, .spaceRole.appMargin)
        }
        .background(.theme.background.card)
        .scrollIndicators(.hidden)
        .loadTask(id: trip.id) {
            try await dataStore.send(
                action: .updateTrip(trip, segments: .servicesScreen),
                requestId: "update guest services for trip with confirmation number \(trip.confirmationNumber)"
            )
        }
        .footerButton(RequestServicesScreen.Localizable.requestServicesTitle) {
            // Collect all service requests with quantity > 0
            var serviceRequests: [ServiceRequestInput] = []
            for (serviceCode, quantity) in serviceQuantities where quantity > 0 {
                guard let service = amenityServices.first(where: { $0.service.code.rawValue == serviceCode }) else {
                    continue
                }
                
                let request = ServiceRequestInput(
                    service: service,
                    quantity: quantity,
                    requestNote: nil,
                    maxWaitTime: nil,
                    dueDate: nil
                )
                serviceRequests.append(request)
            }
            
            // Send all requests at once
            if !serviceRequests.isEmpty {
                do {
                    let status = try await dataStore.send(
                        action: .requestServices(trip, inputs: serviceRequests),
                        requestId: "RequestAmenitiesScreen - requestServices \(trip.confirmationNumber)"
                    )

                    snackbar.defaultBottomPadding += 16
                    switch status {
                    case .success:
                        snackbar.show(
                            message: LocalizedStringResource.GuestServices.submitSuccess.toString(),
                            style: .standard,
                            actions: [.dismiss]
                        )
                        navControl.pop()
                    case .partial:
                        snackbar.show(
                            message: "Something's gone wrong. Check \"My Requests\" for info.",
                            style: .standard,
                            actions: [.dismiss]
                        )
                        navControl.pop()
                    case .failure:
                        snackbar.show(
                            message: "We're having trouble submitting your request. Please contact the front desk.",
                            style: .error,
                            actions: [.dismiss]
                        )
                    }
                } catch {
                    snackbar.show(
                        message: "We're having trouble submitting your request. Please contact the front desk.",
                        style: .error,
                        actions: [.dismiss]
                    )
                }
            }
        }
    }
}

extension RequestAmenitiesScreen {
    
    struct AmenityListStepper: View {
        
        @Binding var value: Int
        var range: ClosedRange<Int> = 0...3
        
        var icon: Icon?
        var text: Text
        var step: Int = 1
        
        var body: some View {
            HStack {
                if let icon {
                    Image.icon(icon, size: .medium)
                        .foregroundStyle(.brand.icon)
                }
                
                Spacer()
                    .frame(width: .space.large)
                
                text
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(.theme.text.default)
                    .frame(maxWidth: .infinity, alignment: .leading)
                
                Spacer()
                    .frame(width: .space.medium)
                
                stepperControl
                    .foregroundStyle(.theme.icon.default)
                
            }
            .frame(height: 32)
            .padding(.vertical, .space.large)
        }
        
        @ViewBuilder var stepperControl: some View {
            HStack {
                StepperControlButton(symbol: .minus) {
                    let newValue = value - step
                    value = max(0, newValue)
                }
                .disabled(value <= 0)
                
                Spacer()
                
                Text("\(value)")
                    .textStyle(.subtitleExtraLarge)
                
                Spacer()
                
                StepperControlButton(symbol: .plus) {
                    let newValue = value + step
                    value = min(range.upperBound, newValue)
                }
                .disabled(value >= range.upperBound)
            }
            .frame(width: 118)
        }
    }
    
    struct StepperControlButton: View {
        enum Symbol {
            case plus
            case minus
        }
        var symbol: Symbol
        var action: () -> Void
        
        @Environment(\.isEnabled) private var isEnabled
        
        var foregroundStyle: ThemeStyle {
            if isEnabled {
                return .icon.default
            } else {
                return .icon.disabled
            }
        }
         
        var body: some View {
            Button {
                action()
            } label: {
                GeometryReader { geometry in
                    ZStack {
                        Circle()
                            .strokeBorder(lineWidth: 1)
                        Rectangle()
                            .frame(width: geometry.size.width / 3, height: 1.5)
                        if symbol == .plus {
                            Rectangle()
                                .frame(width: geometry.size.width / 3, height: 1.5)
                                .rotationEffect(.degrees(90))
                        }
                       
                    }
                }
            }
            .aspectRatio(1, contentMode: .fit)
            .foregroundStyle(foregroundStyle)

        }
    }
}

#Preview("Request Amenities") {
    let trip = TripBuilder.inStay
    var amenityCategory: Lookup<GuestServiceCategoryCode> {
        trip.services.options.compactMap(\.category).first { $0.code == .towels }!
    }

    BonvoyNavigationStack {
        RequestAmenitiesScreen(category: amenityCategory)
            .previewLocale(Locale.current.identifier, showControl: true)
            .trip(trip)
            .environment(DataStore.mockStore())
            .hotelBrand(.sheraton)
    }
}
