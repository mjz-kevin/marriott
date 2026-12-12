//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 5/18/25.
//

import SwiftUI
import CommonUI

struct PropertyInformationHeader: View {
    @Environment(Trip.self) private var trip
    let contentType: ContentType
    
    enum ContentType {
        case contactInformation
        case tripInformation
    }
    
    var body: some View {
        HStack(alignment: .center, spacing: .space.large) {
            // Property image
            AsyncImageView(source: trip.property.primaryImage) {
                Color.gray
            }
            .frame(width: 103, height: 132)
            .cornerRadius(.borderRadius.large)
            
            VStack(alignment: .leading, spacing: .space.medium) {
                Spacer()
                Text(trip.property.name ?? "")
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                
                switch contentType {
                case .contactInformation:
                    contactInformationContent
                case .tripInformation:
                    tripInformationContent
                }
                
                Spacer()
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        
//        HStack {
//            AsyncImageView(marriottURL: trip.property?.portraitImage)
//                .frame(width: 103, height: 132)
//                .cornerRadius(14)
//            
//            VStack(alignment: .leading, space: .spaceMedium) {
//                Text(trip.property?.name ?? "")
//                    .textStyle(.subtitleMedium)
//                    .foregroundStyle(theme.textColor.defaultText.colorValue)
//                
//                switch contentType {
//                case .contactInformation:
//                    contactInformationContent
//                case .tripInformation:
//                    tripInformationContent
//                }
//                
//                Spacer()
//            }
//            .frame(maxWidth: .infinity, alignment: .leading)
//            .padding(.leading, SpaceToken.spaceLarge.size)
//        }
    }
    
    @ViewBuilder var contactInformationContent: some View {
//        if let contactData = trip.property?.contact {
//            VStack(alignment: .leading, spacing: .space.small) {
//                Text(contactData.address)
//                Text(contactData.city)
//                Text(contactData.stateProvince)
//                Text(contactData.phones.first ?? "")
//            }
//            .textStyle(.labelSmall)
//            .foregroundStyle(theme.textColor.alternateText.colorValue)
//            .frame(alignment: .leading)
//        } else {
//            EmptyView()
//        }
        VStack(alignment: .leading, spacing: .space.small) {
            if let line1 = trip.property.address.line1, !line1.isEmpty {
                Text(line1)
            }
            if let city = trip.property.address.city, !city.isEmpty {
                Text(city)
            }
            if let stateProvince = trip.property.address.stateProvince?.description {
                Text(stateProvince)
            }
            if let phoneNumber = trip.property.phoneNumber {
                PhoneNumberText(
                    phoneNumber,
                    countryCode: trip.property.phoneCountryCode
                )
                .tint(Color.theme.text.alternate)
                .allowsHitTesting(false)
            }
        }
        .textStyle(.labelSmall)
        .foregroundStyle(.theme.text.alternate)
        .frame(alignment: .leading)
    }
    
//    var lengthOfStayLabel: LocalizedStringResource {
//        TripDetailsScreen.Localizable.lengthOfStayLabel(trip.lengthOfStay)
//    }
//    
//    var numberOfRoomsLabel: LocalizedStringResource {
//        TripDetailsScreen.Localizable.numberOfRoomsLabel(trip.room.quantity)
//    }
//    
//    var numberOfGuestsLabel: LocalizedStringResource {
//        TripDetailsScreen.Localizable.numberOfGuestsLabel(trip.reservation.party.size)
//    }
    
    
    @ViewBuilder var tripInformationContent: some View {
//        VStack(alignment: .leading, spacing: .space.medium) {
//            Text("\(trip.formattedStayDates ?? "") ^[(\(trip.lengthOfStay ?? 0) \(TripDetailsScreen.Localizable.tripDurationNightsLabel))](inflect: true)")
//            Text("^[\(trip.reservation?.numberOfRooms ?? 1) \(CheckInScreen.Localizable.roomNumberLabel)](inflect: true), ^[\(trip.reservation?.primaryRoom?.guestInfo?.numberInParty ?? 1) \(CheckInScreen.Localizable.checkInTripInfoGuests)](inflect: true)")
//            Text(trip.roomName ?? "")
//        }
//        .textStyle(.bodyExtraSmall)
//        .foregroundStyle(theme.textColor.alternateText.colorValue)
//        .frame(alignment: .leading)
        
        VStack(alignment: .leading, spacing: .space.medium) {
            trip.localizations.stayDatesAndLengthText
            trip.localizations.roomAndGuestCountText
            
            // Room name
            if let roomName = trip.room.longDescription, !roomName.isEmpty {
                Text(roomName)
            }
        }
        .textStyle(.bodyExtraSmall)
        .foregroundStyle(.theme.text.alternate)
        .frame(alignment: .leading)
    }
}

#Preview {
    VStack {
        PropertyInformationHeader(contentType: .contactInformation)
            .previewFontLoading()
            .environment(TripBuilder.preArrival)
        Spacer()
    }
}

#Preview {
    VStack {
        PropertyInformationHeader(contentType: .tripInformation)
            .previewFontLoading()
            .environment(TripBuilder.preArrival)
        Spacer()
    }
}
