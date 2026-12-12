//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 5/18/25.
//

import SwiftUI
import CommonUI

struct YourReservationPropertyHeaderView: View {
//    @Environment(FoundReservation.self) private var reservation
    @Environment(Trip.self) private var trip
    let contentType: ContentType
    
    enum ContentType {
        case contactInformation
        case tripInformation
    }
    
    var body: some View {
        HStack(alignment: .top, spacing: .space.large) {
            Group {
                // Property image
                if let image = trip.property.data?.portraitImage {
                    AsyncImageView(marriottURL: image) {
                        SkeletonImage()
                    }
                } else {
                    SkeletonImage()
                }
            }
            .frame(width: 103, height: 132)
            .cornerRadius(.borderRadius.large)


            VStack(alignment: .leading, spacing: .space.medium) {
                Text(trip.property.data?.name ?? "")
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
    }
    
    @ViewBuilder var contactInformationContent: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            if let contact = trip.property.data?.contact {
                if !contact.address.isEmpty {
                    Text(contact.address)
                }

                let cityStatePostal = [contact.city, contact.stateProvince, contact.postalCode]
                    .filter { !$0.isEmpty }
                    .joined(separator: ", ")
                if !cityStatePostal.isEmpty {
                    Text(cityStatePostal)
                }

                if !contact.country.isEmpty {
                    Text(contact.country)
                }

                if let phoneNumber = contact.phones.first {
                    PhoneNumberText(
                        phoneNumber,
                        countryCode: contact.countryCode
                    )
                    .tint(Color.theme.text.alternate)
                    .allowsHitTesting(false)
                }
            }
        }
        .textStyle(.labelSmall)
        .foregroundStyle(.theme.text.alternate)
        .frame(alignment: .leading)
    }

    @ViewBuilder var tripInformationContent: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            trip.localizations.stayDatesAndLengthText
            trip.localizations.roomAndGuestCountText

            // Room type and description
            if let roomName = trip.room.name {
                Text(roomName)
            }
        }
        .textStyle(.bodyExtraSmall)
        .foregroundStyle(.theme.text.alternate)
        .frame(alignment: .leading)
    }
}
