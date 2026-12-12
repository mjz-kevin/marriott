//
//  MyServiceRequestsScreen.swift
//  MarriottTrips
//
//  Created by Paul Kim on 5/20/25.
//

import SwiftUI
import CommonUI

struct MyServiceRequestsScreen: View {

    @Environment(DataStore.self) private var dataStore
    @Environment(Trip.self) private var trip
    @UserPreferences(ServiceRequestsReadState.self) private var readState
    @State private var scrollOffset: CGFloat = 0
    @State private var showChat = false

    var body: some View {
        TrackableScrollView(title: Localizable.myServiceRequestTitle) {
            VStack(spacing: .space.xLarge) {
                Text(Localizable.contactFrontDesk)
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.default)
                    .frame(maxWidth: .infinity, alignment: .leading)
                
                ForEach(trip.myServiceRequestsSections) { section in
                    switch section {
                    case .message:
                        messageButton()
                    case .inProgress(let requests):
                        inProgressRequestsSection(requests: requests)
                            .sectionStyle(.overlineHeader)
                            .sectionPadding(.all, 0)
                    case .closed(let requests):
                        closedRequestsSection(requests: requests)
                            .sectionStyle(.overlineHeader)
                            .sectionPadding(.all, 0)
                    case .failed(let requests):
                        failedRequestsSection(requests: requests)
                            .sectionStyle(.overlineHeader)
                            .sectionPadding(.all, 0)
                    }
                }
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.bottom, .space.xLarge)
        }
        .background(.theme.background.card)
        .buttonStyle(.scale)
        .scrollIndicators(.hidden)
        .loadTask(id: trip.id) {
            try await dataStore.send(
                action: .updateTrip(
                    trip,
                    segments: .servicesScreen,
                    force: true
                ),
                requestId: "MyServiceRequestsScreen - fetch - \(trip.confirmationNumber)"
            )
        }
        .onAppear {
            readState = ServiceRequestsReadState.loadStoredValue()
        }
        .onDisappear {
            markAllRequestsAsRead()
        }
        .sheet(isPresented: $showChat) {
            ChatScreenContainerView()
        }
    }
    
    @ViewBuilder
    func messageButton() -> some View {
        Button {
            showChat = true
        } label: {
            HStack(spacing: .space.large) {
                Image.icon(.hospitality(type: .chat), size: .medium)
                    .foregroundStyle(.brand.icon)
                    .indicatorBadge(isVisible: false, size: .large) // TODO: Chat unread state
                
                Text(Localizable.messageButtonLabel)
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
    }
    
    @ViewBuilder
    func inProgressRequestsSection(requests: [GuestServiceRequest]) -> some View {
        Section(Localizable.currentRequestsLabel) {
            requestsList(requests: requests)
        }
    }
    
    @ViewBuilder
    func closedRequestsSection(requests: [GuestServiceRequest]) -> some View {
        Section(Localizable.completedRequestsLabel) {
            requestsList(requests: requests)
        }
    }
    
    @ViewBuilder
    func failedRequestsSection(requests: [GuestServiceRequest]) -> some View {
        Section(Localizable.tryAgainText) {
            errorMessageCard
                .padding(.vertical, .space.medium)
            
            requestsList(requests: requests)
        }
    }
    
    @ViewBuilder
    func requestsList(requests: [GuestServiceRequest]) -> some View {
        ListStack {
            ForEach(requests) { request in
                RequestListItem(request: request)
                    .indicatorBadge(
                        isVisible: readState.hasUnread(trip: trip.confirmationNumber, request: request),
                        size: .small,
                        placement: .insideCorner
                    )
            }
        }
        .listStackStyle(.separatedList)
    }
    
    var errorMessageCard: some View {
        HStack(alignment: .top, spacing: .space.large) {
            Image.icon(.system(type: .alert), size: .small)
            
            Text(Localizable.requestErrorMessage)
                .lineSpacing(2)
                .textStyle(.bodyExtraSmall)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
        .foregroundStyle(.theme.text.error)
        .padding(.all, .space.large)
        .background(.theme.background.card)
        .overlay(
            RoundedRectangle(cornerRadius: 14)
                .inset(by: 0.5)
                .stroke(.theme.errorAttentionSuccess.messageBorderError, lineWidth: 1)
        )

    }

    func markAllRequestsAsRead() {
        for request in trip.services.requests {
            readState.markAsRead(trip: trip.confirmationNumber, request: request)
        }
    }

}



extension Trip {
    
    enum MyServiceRequestsSection: Identifiable, Hashable {
        var id: Self { self }
        case message
        case inProgress([GuestServiceRequest])
        case closed([GuestServiceRequest])
        case failed([GuestServiceRequest])
    }
    
    private var isChatEnabled: Bool {
        true
    }
    
    private var guestRequests: [GuestServiceRequest] {
        services.requests.filter { ![.chat, .chatSalesforce].contains($0.service.code) }
    }
    
    private var inProgressRequests: [GuestServiceRequest] {
        guestRequests.filter { $0.status.code == .inProgress || $0.status.code == .open }
    }
    
    private var closedRequests: [GuestServiceRequest] {
        guestRequests.filter { $0.status.code == .closed }
    }
    
    private var failedRequests: [GuestServiceRequest] {
        guestRequests.filter { $0.status.code == .failed }
    }
    
    var myServiceRequestsSections: [MyServiceRequestsSection] {
        var sections: [MyServiceRequestsSection] = []
        if isChatEnabled { sections.append(.message) }
        if !inProgressRequests.isEmpty { sections.append(.inProgress(inProgressRequests)) }
        if !closedRequests.isEmpty { sections.append(.closed(closedRequests)) }
        if !failedRequests.isEmpty { sections.append(.failed(failedRequests)) }
        return sections
    }
    
}

extension MyServiceRequestsScreen {
    
    struct RequestListItem: View {
        
        var request: GuestServiceRequest
        
        var title: String {
            if request.category?.code.isAmenityCategory == true {
                guard let description = request.service.description else {
                    return ""
                }
                return description + (request.quantity.map { ": \($0)" } ?? "")
            } else {
                return request.category?.description ?? request.service.description ?? ""
            }
        }
        
        var requestDate: Date? {
            request.issuedAt
        }
        
        var statusDescription: String? {
            request.service.code == .wakeUpCall ? request.status.description : nil
        }
        
        var body: some View {
            ListItemLayout {
                HStack {
                    Text(title)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    if let requestDate {
                        Text(requestDate, format: .date.dateTime.monthDayTime)
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.alternate)
                    }
                }
            } bodyContent: {
                if let statusDescription {
                    Text(statusDescription)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                        .padding(.vertical, .space.small)
                }
                
            } headerContent: {
                EmptyView()
            } leadingContent: {
                if let icon = request.service.code.icon {
                    Image.icon(icon, size: .medium)
                        .foregroundStyle(.brand.icon)
                }
            } trailingContent: {
                EmptyView()
            } footerContent: { }
            .padding(.vertical, .space.large)
        }
    }
}

extension MyServiceRequestsScreen {
    struct Localizable {
        static var myServiceRequestTitle: LocalizedStringResource {
            return .init(
                "my_service_request_title",
                defaultValue: "My Requests",
                table: "My Service Requests",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "My Service Request title"
            )
        }
        
        static var contactFrontDesk: LocalizedStringResource {
            return .init(
                "contact_front_desk",
                defaultValue: "Contact the front desk to change your requests.",
                table: "My Service Requests",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "My Service Request contact front desk"
            )
        }
        
        static var messageButtonLabel: LocalizedStringResource {
            return .init(
                "message_button_label",
                defaultValue: "Message",
                table: "My Service Requests",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Message button label"
            )
        }
        
        static var currentRequestsLabel: LocalizedStringResource {
            return .init(
                "current_requests_label",
                defaultValue: "In the works",
                table: "My Service Requests",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Current Requests label"
            )
        }
        
        static var completedRequestsLabel: LocalizedStringResource {
            return .init(
                "completed_requests_label",
                defaultValue: "All done",
                table: "My Service Requests",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Completed requests label"
            )
        }
        
        static var tryAgainText: LocalizedStringResource {
            return .init(
                "try_again_text",
                defaultValue: "Please try again",
                table: "My Service Requests",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Try Again text"
            )
        }
        
        static var requestErrorMessage: LocalizedStringResource {
            return .init(
                "request_error_message",
                defaultValue: "The following requests were not delivered. Please resubmit.",
                table: "My Service Requests",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Request Error Message"
            )
        }
        
        static var inProgressLabel: LocalizedStringResource {
            return .init(
                "in_progress_label",
                defaultValue: "In Progress",
                table: "My Service Requests",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "In Progress label"
            )
        }
        
        static var closedLabel: LocalizedStringResource {
            return .init(
                "closed_label",
                defaultValue: "Closed",
                table: "My Service Requests",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Closed label"
            )
        }
        
        static var failedLabel: LocalizedStringResource {
            return .init(
                "failed_label",
                defaultValue: "Failed",
                table: "My Service Requests",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Failed label"
            )
        }
    }
}

// MARK: - Preview

#Preview("My Service Requests") {
    
    @Previewable @State var trip = TripBuilder.inStay
    
    MyServiceRequestsScreen()
        .environment(DataStore.mockStore())
        .previewLocale(Locale.current.identifier, showControl: true)
        .trip(trip)
        .task {
            trip.services.requests.append(contentsOf: TripBuilder.defaultInProgressRequests)
            trip.services.requests.append(contentsOf: TripBuilder.defaultClosedRequests)
            trip.services.requests.append(contentsOf: TripBuilder.defaultFailedRequests)
        }
}

// MARK: - Mock Data for Preview

//extension Stay {
//    static func mockStayWithServiceRequests() -> Stay {
//        let mockDate = try! LocalDate(year: 2024, month: 6, day: 30)
//        
//        let inProgressRequests = [
//            ServiceRequest(
//                requestID: "1",
//                category: .dentalKit,
//                description: nil,
//                status: .init(code: .inProgress, description: String(localized: MyServiceRequestsScreen.Localizable.inProgressLabel)),
//                quantity: 1,
//                issuedAt: mockDate,
//                dueDate: nil
//            ),
//            ServiceRequest(
//                requestID: "2", 
//                category: .bodyWash,
//                description: nil,
//                status: .init(code: .inProgress, description: String(localized: MyServiceRequestsScreen.Localizable.inProgressLabel)),
//                quantity: 1,
//                issuedAt: mockDate,
//                dueDate: nil
//            ),
//            ServiceRequest(
//                requestID: "3",
//                category: .comb,
//                description: nil,
//                status: .init(code: .inProgress, description: String(localized: MyServiceRequestsScreen.Localizable.inProgressLabel)),
//                quantity: 1,
//                issuedAt: mockDate,
//                dueDate: nil
//            )
//        ]
//        
//        let completedRequests = [
//            ServiceRequest(
//                requestID: "4",
//                category: .blanket,
//                description: nil,
//                status: .init(code: .closed, description: String(localized: MyServiceRequestsScreen.Localizable.closedLabel)),
//                quantity: 1,
//                issuedAt: mockDate,
//                dueDate: nil
//            ),
//            ServiceRequest(
//                requestID: "5",
//                category: .wakeUpCall,
//                description: "9:00 AM",
//                status: .init(code: .closed, description: String(localized: MyServiceRequestsScreen.Localizable.closedLabel)),
//                quantity: nil,
//                issuedAt: mockDate,
//                dueDate: nil
//            )
//        ]
//        
//        let errorRequests = [
//            ServiceRequest(
//                requestID: "6",
//                category: .shavingKit,
//                description: nil,
//                status: .init(code: .failed, description: String(localized: MyServiceRequestsScreen.Localizable.failedLabel)),
//                quantity: 1,
//                issuedAt: mockDate,
//                dueDate: nil
//            ),
//            ServiceRequest(
//                requestID: "7",
//                category: .shoeShine,
//                description: nil,
//                status: .init(code: .failed, description: String(localized: MyServiceRequestsScreen.Localizable.failedLabel)),
//                quantity: nil,
//                issuedAt: mockDate,
//                dueDate: nil
//            )
//        ]
//        
//        let allServiceRequests = inProgressRequests + completedRequests + errorRequests
//        
//        return Stay(
//            tripID: "mock-trip",
//            checkIn: nil,
//            checkOut: nil,
//            stayStatus: .checkInEligible,
//            reservationStatus: nil,
////            skipTheDeskStatus: nil,
//            mobileKeyStatus: .none,
//            eligibilityInfo: nil,
//            houseKeeping: nil,
//            currency: nil,
//            serviceRequests: allServiceRequests,
//            rooms: [],
//            propertyFeatures: [],
//            mobileKeyLockVendor: nil
//        )
//    }
//}
