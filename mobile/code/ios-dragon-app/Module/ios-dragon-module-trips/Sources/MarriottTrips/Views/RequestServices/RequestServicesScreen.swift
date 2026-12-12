//
//  RequestServicesScreen.swift
//  MarriottTrips
//
//  Created by Paul Kim on 5/19/25.
//

import SwiftUI
import CommonUI

struct RequestServicesScreen: View {

    @Environment(DataStore.self) private var dataStore
    @Environment(Trip.self) private var trip
    @Environment(\.navControl) private var navControl
    @Environment(\.snackbar) var snackbar
    @UserPreferences(ServiceRequestsReadState.self) private var readState
    @State private var scrollOffset: CGFloat = 0
    @State private var showCallFrontDeskDialog = false

    var hasUnreadRequests: Bool {
        trip.services.requests.contains { request in
            readState.hasUnread(trip: trip.confirmationNumber, request: request)
        }
    }
    
    var body: some View {
        TrackableScrollView(title: Localizable.requestServicesTitle) {
            VStack(spacing: .space.xLarge) {
                ForEach(trip.sections) { section in
                    switch section {
                    case .myRequests:
                        myRequestsListItem
                    case .callFrontDesk(let url):
                        callFrontDeskView(phoneURL: url)
                    case .amenityCategories(let categories):
                        amenityCategoriesSection(categories)
                            .sectionStyle(.overlineHeader)
                            .sectionPadding(.all, 0)
                    case .hotelServices(let services):
                        hotelServicesSection(services)
                            .sectionStyle(.overlineHeader)
                            .sectionPadding(.all, 0)
                    }
                }
            }
            .padding(.horizontal, .spaceRole.appMargin)
        }
        .background(.theme.background.card)
        .buttonStyle(.scale)
        .scrollIndicators(.hidden)
        .snackbarContainer()
        .navigationDestination(for: RequestServicesDestination.self) { destination in
            Group {
                switch destination {
                case .amenitiesCategory(let category):
                    RequestAmenitiesScreen(category: category)
                case .service(let service):
                    RequestHotelServiceScreen(option: service)
                case .myRequests:
                    MyServiceRequestsScreen()
                }
            }
            .trip(trip)
        }
        .loadTask(id: trip.id) {
            try await dataStore.send(
                action: .updateTrip(
                    trip,
                    segments: .servicesScreen,
                    force: true
                ),
                requestId: "RequestServicesScreen - fetch - \(trip.confirmationNumber)"
            )
        }
        .onAppear {
            readState = ServiceRequestsReadState.loadStoredValue()
        }
        .trackViewAnalytics(for: .onAppear) {
            TripsAnalytics.TripsServiceRequest.screenViewed
        }
    }
    
    var myRequestsListItem: some View {
        VStack(spacing: 0) {
            HorizontalDivider()
            Button {
                navControl.push(RequestServicesDestination.myRequests)
            } label: {
                HStack(spacing: .space.medium) {
                    Text(Localizable.myRequestsSubtitle)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)

                    if hasUnreadRequests {
                        IndicatorBadge(size: .large)
                    }

                    Spacer()
                    
                    Image.icon(.system(type: .arrow_right), size: .medium)
                        .foregroundStyle(.theme.icon.default)
                }
                .padding(.vertical, .space.large)
            }
            HorizontalDivider()
        }
    }
    
    @ViewBuilder
    func callFrontDeskView(phoneURL: URL) -> some View {
        Button {
            showCallFrontDeskDialog = true
        } label: {
            HStack(spacing: .space.large) {
                Image.icon(.system(type: .phone), size: .medium)
                    .foregroundStyle(.brand.icon)

                Text(Localizable.callFrontDeskLabel)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(.spaceRole.cardMarginDefault)
            .background(.theme.background.card)
            .cornerRadius(.borderRadius.large)
            .shadow(type: .shadow04)
            .overlay(
                RoundedRectangle(cornerRadius: .borderRadius.large)
                    .inset(by: 0.5)
                    .stroke(.theme.border.card, lineWidth: 1)
            )
        }
        .confirmationDialog(
            Text(Localizable.callFrontDeskLabel),
            isPresented: $showCallFrontDeskDialog,
            titleVisibility: .visible
        ) {
            Button("呼叫 \(trip.property.phoneNumber ?? "前台")") {
                UIApplication.shared.open(phoneURL)
            }
        }
    }
    
    @ViewBuilder
    func amenityCategoriesSection(_ categories: [Lookup<GuestServiceCategoryCode>]) -> some View {
        Section(Localizable.requestAdditionalHeader) {
            ListStack {
                ForEach(categories, id: \.code) { category in
                    amenitiesCategoryListItem(for: category)
                }
            }
            .listStackStyle(.separatedList)
        }
    }
    
    @ViewBuilder
    func hotelServicesSection(_ services: [GuestServiceOption]) -> some View {
        Section(Localizable.requestServicesTitle) {
            ListStack {
                ForEach(services) { service in
                    serviceListItem(for: service)
                }
            }
            .listStackStyle(.separatedList)
        }
    }
    
    @ViewBuilder func amenitiesCategoryListItem(for category: Lookup<GuestServiceCategoryCode>) -> some View {
        ServiceListItem(
            icon: category.code.icon,
            text: Text(category.description ?? "")
        ) {
            navControl.push(RequestServicesDestination.amenitiesCategory(category: category))
        }
    }
    
    @ViewBuilder func serviceListItem(for service: GuestServiceOption) -> some View {
        ServiceListItem(
            icon: service.category?.code.icon ?? service.service.code.icon,
            text: Text(service.category?.description ?? service.service.description ?? "")
        ) {
            navControl.push(RequestServicesDestination.service(service: service))
        }
    }

}

enum RequestServicesDestination: NavigationDestination {
    case amenitiesCategory(category: Lookup<GuestServiceCategoryCode>)
    case service(service: GuestServiceOption)
    case myRequests
}

extension RequestServicesScreen {
    
    struct ServiceListItem: View {
        
        var icon: Icon?
        var text: Text
        var action: () -> Void
        
        var body: some View {
            Button {
                action()
            } label: {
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
                    
                    Image.icon(.system(type: .arrow_right), size: .medium)
                        .foregroundStyle(.theme.icon.default)
                }
                .padding(.vertical, .space.large)
            }
        }
    }
    
}


public struct OverlineHeaderSectionStyle: SectionStyle {
    
    public func makeBody(configuration: Configuration) -> some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            configuration.section.header
                .textStyle(.overline)
                .textCase(.uppercase)
                .foregroundStyle(.theme.text.alternate)
            configuration.section.content
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
            configuration.section.footer
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
    
}


public extension SectionStyle where Self == OverlineHeaderSectionStyle {
    static var overlineHeader: Self { .init() }
}


fileprivate extension Trip {
    
    enum Section: Identifiable, Hashable {
        var id: Self { self }
        case myRequests
        case callFrontDesk(URL)
        case amenityCategories([Lookup<GuestServiceCategoryCode>])
        case hotelServices([GuestServiceOption])
    }
    
    var sections: [Section] {
        var sections: [Section] = []
        
        if !services.requests.isEmpty {
            sections.append(.myRequests)
        }
        if let frontDeskPhoneNumberURL { sections.append(.callFrontDesk(frontDeskPhoneNumberURL)) }
        if !availableAmenityCategories.isEmpty { sections.append(.amenityCategories(availableAmenityCategories))}
        if !availableHotelServices.isEmpty { sections.append(.hotelServices(availableHotelServices)) }
        return sections
    }
    
    private var serviceOptions: [GuestServiceOption] {
        services.options
    }

    private var availableAmenityCategories: [Lookup<GuestServiceCategoryCode>] {
        GuestServiceCategoryCode.amenityCategories
            .compactMap { category in
                serviceOptions.first { $0.category?.code == category }?.category
            }
    }

    private var availableHotelServices: [GuestServiceOption] {
        let categorizedServices = GuestServiceCategoryCode.hotelServiceCategories.flatMap { categoryCode in
            serviceOptions.filter { $0.category?.code == categoryCode }
        }
        let uncategorizedServices = serviceOptions.filter { $0.category == nil }
        return categorizedServices + uncategorizedServices
    }
    
    private var frontDeskPhoneNumberURL: URL? {
        guard let phoneNumber = property.phoneNumber else { return nil }
        return URL(string: "tel://\(phoneNumber)")
    }
    
}


extension RequestServicesScreen {
    struct Localizable {
        
        static var requestServicesTitle: LocalizedStringResource {
            return .init(
                "request_services_title",
                defaultValue: "Request Services",
                table: "Request Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Request Services title"
            )
        }
        
        static var requestAdditionalHeader: LocalizedStringResource {
            return .init(
                "request_additional_header",
                defaultValue: "Request Additional",
                table: "Request Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Request Additional header"
            )
        }
        
        static var myRequestsSubtitle: LocalizedStringResource {
            return .init(
                "my_requests_subtitle",
                defaultValue: "My Requests",
                table: "Request Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "My Requests subtitle"
            )
        }
        
        static var callFrontDeskLabel: LocalizedStringResource {
            return .init(
                "call_front_desk_label",
                defaultValue: "Call Front Desk",
                table: "Request Services",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Call Front Desk subtitle"
            )
        }
    }
}


#Preview("Request Services") {
    BonvoyNavigationStack {
        RequestServicesScreen()
            .previewLocale(Locale.current.identifier, showControl: true)
            .trip(TripBuilder.inStay)
            .environment(DataStore.mockStore())
            .hotelBrand(.sheraton)
    }
}
