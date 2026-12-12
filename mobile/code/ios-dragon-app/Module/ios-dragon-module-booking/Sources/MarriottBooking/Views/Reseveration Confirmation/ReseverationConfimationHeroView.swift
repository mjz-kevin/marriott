//
//  ReseverationConfimationHeroView.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/7/8.
//

import SwiftUI
import CommonUI
import Common
import CommonData

struct ReseverationConfimationHeroView: View {
    @Environment(\.deepLinkGenerator) var deepLinkGenerator
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) private var bookingState
    @Environment(\.safeAreaInsets) private var safeAreaInsets
    @Environment(\.openURL) var openURL
    @State var showShareSheet: Bool = false
    @State private var showGetDirectionsDialog: Bool = false
    let searchCriteria: SearchCriteria
    let backAction: () -> Void
    
    var body: some View {
        ZStack(alignment: .top) {
            VStack(spacing: .space.large) {
                Image(icon: .system(type: .check))
                    .resizable()
                    .foregroundStyle(.theme.icon.defaultInverse)
                    .frame(width: 24, height: 24)
                    .frame(width: 42, height: 42)
                    .background {
                        Circle()
                            .stroke(.theme.icon.defaultInverse, lineWidth: 2)
                    }
                Text(.youreAllSet)
                    .textStyle(.titleSmall)
                    .foregroundStyle(.theme.text.defaultInverse)
                VStack(spacing: 0) {
                    Text(.emailConfirmationText)
                    Text(verbatim: bookingState.effectiveGuestProfile.email)
                }
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.navDisabled)
                Text(bookingState.currentProperty?.name ?? "")
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.defaultInverse)
                HStack(spacing: .space.large) {
                    Button {
                        guard let number = bookingState.currentProperty?.contact?.phones.first,
                              let url = URL(string: "tel://\(number)") else { return }
                        openURL(url)
                    } label: {
                        Image(icon: .system(type: .phone))
                    }
                    .trackInteractionAnalytics(for: .onTap) {
                        BookingAnalytics.ReservationConfirmation.callPropertyCTA
                    }

                    Button {
                        showGetDirectionsDialog = true
                    } label: {
                        Image(icon: .hospitality(type: .directions))
                    }
                    .trackInteractionAnalytics(for: .onTap) {
                        BookingAnalytics.ReservationConfirmation.directionCTA
                    }
                }
            }
            .foregroundStyle(.theme.text.defaultInverse)
            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.bottom, .space.xLarge)
            .padding(.bottom, .space.xLarge)
            .padding(.top, safeAreaInsets.top)
            
        }
        .padding(.top, 20)
        .frame(maxWidth: .infinity)
        .background {
            PropertyHeroImageView()
                .aspectRatio(contentMode: .fill)
                .ignoresSafeArea(edges: .top)
                .overlay {
                    Rectangle()
                        .fill(.black.opacity(0.45))
                        .ignoresSafeArea(edges: .top)
                }
        }
        .shareSheet(isPresented: $showShareSheet, text: shareText)
        .modifier(OpenInMapsModifierWrapper(
            property: bookingState.currentProperty,
            isPresent: $showGetDirectionsDialog
        ))
    }
    
    private var shareText: String {
        let title = LocalizedStringResource.shareSheetReservationTitle.string + "\n"
        
        let guest = "\(bookingState.effectiveGuestProfile.familyName) \(bookingState.effectiveGuestProfile.givenName)"

        var formattedStayPeriod = ""
        if let checkinDate = searchCriteria.checkInDate, let checkoutDate = searchCriteria.checkOutDate, let stayPeriod = formatStayPeriod(start: checkinDate, end: checkoutDate) {
            formattedStayPeriod = "\n\(LocalizedStringResource.shareSheetDates.toString())\n\(stayPeriod)\n"
        }
        
        var formattedPropertyInfo: String = ""
        if let property = bookingState.currentProperty {
            formattedPropertyInfo = "\n\(property.name)\n"
            if let address = property.contact?.address {
                formattedPropertyInfo += "\(address)\n"
            }
            if let phone = property.contact?.phones.first {
                formattedPropertyInfo += "\(phone)\n"
            }
        }
        
        let message = [title, formattedPropertyInfo, formattedStayPeriod].joined(separator: "")
        let config = DeepLinkConfiguration(
            title: title,
            contentDescription: bookingState.currentProperty?.name,
            contentImageUrl: bookingState.currentProperty?.allImages().first?.squareImageUrl,
            linkType: .sharing, propertyCode: bookingState.currentProperty?.id,
            params: [.function: "hi"]
        )
        if let deepLink = deepLinkGenerator.generateDeepLink(for: config) {
            return "\(message)\n\(deepLink)"
        } else {
            return message
        }
    }
    
    private func formatStayPeriod(start: Date, end: Date) -> String? {
        let monthDayYearFormat = Date.FormatStyle
            .dateTime.weekday(.wide)
            .day(.defaultDigits)
            .month(.wide)
            .year(.defaultDigits)
        let monthDayFormat = Date.FormatStyle
            .dateTime.weekday(.wide)
            .day(.defaultDigits)
            .month(.wide)
        let dayFormat = Date.FormatStyle
            .dateTime.weekday(.wide)
            .day(.defaultDigits)
        
        var startDate = dayFormat.format(start)
        var endDate = monthDayYearFormat.format(end)
        let calendar = Calendar.current
        let startYear = calendar.component(.year, from: start)
        let startMonth = calendar.component(.month, from: start)
        let endYear = calendar.component(.year, from: end)
        let endMonth = calendar.component(.month, from: end)
        
        if (startYear != endYear) {
            startDate = monthDayYearFormat.format(start)
            endDate = monthDayYearFormat.format(end)
        } else if (startMonth != endMonth) {
            startDate = monthDayFormat.format(start)
            endDate = monthDayYearFormat.format(end)
        }
        
        return LocalizedStringResource.shareSheetStayPeriodDateSeparator(startDate: startDate, endDate: endDate).toString()
    }
}

#Preview {
    @Previewable @State var state = BookingState()
    @Previewable @State var dataStore = DataStore.mockStore()

    ReseverationConfimationHeroView(searchCriteria: SearchCriteria()) {}
        .previewLocale()
        .previewFontLoading()
        .environment(state)
        .environment(dataStore)
}

// MARK: - OpenInMapsModifierWrapper
/// A wrapper that adapts CommonUI's OpenInMapsModifier for the Booking module.
private struct OpenInMapsModifierWrapper: ViewModifier {
    let property: PropertyData?
    @Binding var isPresent: Bool
    @Environment(DataStore.self) var dataStore
    
    func body(content: Content) -> some View {
        if let property = property,
           let latitude = property.latitude,
           let longitude = property.longitude {
            content.openInMaps(
                isPresent: $isPresent,
                location: MapLocationInfo(
                    name: property.name,
                    latitude: latitude,
                    longitude: longitude,
                    fullAddress: property.fullAddress,
                    fetchLocalLanguageAddress: {
                        try await fetchLocalLanguageAddress(for: property)
                    }
                )
            )
        } else {
            content
        }
    }
    
    private func fetchLocalLanguageAddress(for property: PropertyData) async throws -> String? {
        guard let countryCode = property.contact?.countryCode else { return nil }
        
        return try await TaskLocal.$requestLocale.withValue(Locale(identifier: countryCode)) {
            let localProperty = try await dataStore.fetchProperty(for: property.id, cachePolicy: .networkOnly, writeResultsToCache: false)
            return localProperty.fullAddress
        }
    }
}
