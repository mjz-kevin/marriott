//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Sebastian Dombrowski on 11/11/25.
//

import SwiftUI
import CommonUI
import MapKit

fileprivate enum UpcomingTripState: Int, Comparable {
    case upcoming = 1
    case other = 4
    case checkInAvailable = 2
    case checkOutAvailable = 3
    
    static func < (lhs: UpcomingTripState, rhs: UpcomingTripState) -> Bool {
        lhs.rawValue < rhs.rawValue
    }
}

struct TripQuickAccessView: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    
    private func quickAccessTrips(from currentTrips: [Trip]) -> [Trip] {
        currentTrips.filter {
            (.preArrival ... .checkOutEligible).contains($0.phase)
        }
    }
    
    var body: some View {
        let trips = quickAccessTrips(from: dataStore.currentTrips)
        
        VStack(alignment: .leading, space: .spaceLarge) {
            if !trips.isEmpty {
                Text(.quickAccessSectionHeader)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                
                ScrollView(.horizontal) {
                    LazyHStack(spacing: .space.large) {
                        ForEach(trips, id: \.self) { trip in
                            UpcomingTripTile(trip: trip)
                                .containerRelativeFrame(.horizontal, count: 1, span: 1, spacing: SpaceToken.spaceLarge.size)
                        }
                    }
                    .scrollTargetLayout()
                }
                .scrollClipDisabled()
                .scrollTargetBehavior(.viewAligned)
                .scrollIndicators(.never)
            }
        }
        .padding(.top, trips.isEmpty ? 0 : .space.xLarge)
    }
}

struct UpcomingTripTile: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.navControl) var navControl
    
    var trip: Trip
    
    var body: some View {
        VStack(alignment: .leading, space: .spaceLarge) {
            HStack(alignment: .top, space: .spaceLarge) {
                AsyncImageView(source: trip.property.primaryImage)
                    .frame(width: 60, height: 60)
                    .clipShape(RoundedRectangle(cornerRadius: .borderRadius.xSmall))
                VStack(alignment: .leading, space: .spaceSmall) {
                    if showUpcoming {
                        Text(.quickAccessUpcomingOverline)
                            .textStyle(.bodyExtraSmall)
                    }
                    Text(localTimezoneFormattedDates)
                        .textStyle(.bodyExtraSmall)
                    if let propertyName = trip.property.name {
                        Text(propertyName)
                            .textStyle(.subtitleMedium)
                            .foregroundStyle(.theme.text.default)
                    }
                }
                .foregroundStyle(.theme.text.alternate)
            }
            ActionChip(ctaText, image: Image(icon: ctaIcon), stretch: true) {
                ctaTriggered(trip: trip)
            }
        }
        .padding(with: .spaceLarge)
        .frame(height: 148)
        .frame(maxWidth: .infinity)
        .background(.theme.background.card, in: RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        .border(color:  colorTheme.borderColor.cardBorderDefault.colorValue, borderStyle: .borderStyleSolid, borderWidth: .borderWidthStandard, borderRadius: .borderRadiusCardDefault)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        .shadow(type: .shadow04)
    }
    
    func ctaTriggered(trip: Trip) {
        switch trip.quickAccessState {
            
        case .upcoming:
            navControl.push(TripsDestination.tripContainer(rootDestination: .details, with: trip))
        case .other:
            startMapsNavigation(trip: trip)
        case .checkInAvailable:
            navControl.startSubpath(tag: "TripDetailsWillCheckin")
            navControl.push(TripsDestination.tripContainer(rootDestination: .checkIn, with: trip))
        case .checkOutAvailable:
            navControl.push(TripsDestination.tripContainer(rootDestination: .checkOut, with: trip))
        }
    }
    
    func startMapsNavigation(trip: Trip) {
        guard let lat = trip.property.latitude, let long = trip.property.longitude else { return }
        
        let coordinate = CLLocationCoordinate2D(latitude: lat, longitude: long)

        let destination = MKMapItem(placemark: MKPlacemark(coordinate: coordinate))
        destination.name = trip.property.name

        destination.openInMaps(launchOptions: [
            MKLaunchOptionsDirectionsModeKey: MKLaunchOptionsDirectionsModeDriving
        ])
    }
    
    var showUpcoming: Bool {
        return trip.quickAccessState == .upcoming
    }
    
    var ctaIcon: Icon {
        switch trip.quickAccessState {
        case .upcoming:
            .hospitality(type: .trips)
        case .other:
            .hospitality(type: .directions)
        case .checkInAvailable:
            .hospitality(type: .checkin)
        case .checkOutAvailable:
            .hospitality(type: .checkout)
        }
    }
    
    var ctaText: LocalizedStringResource {
        switch trip.quickAccessState {
        case .upcoming:
            .quickAccessCtaUpcoming
        case .other:
            .quickAccessCtaGetDirections
        case .checkInAvailable:
            .quickAccessCtaCheckIn
        case .checkOutAvailable:
            .quickAccessCtaCheckOut
        }
    }

    var localTimezoneFormattedDates: String {
        let startDate = trip.arrivalDate.startDate(in: .current)
        let endDate = trip.departureDate.startDate(in: .current)

        let dateFormatter = Date.FormatStyle().month(.abbreviated).day()
        let formattedStart = startDate.formatted(dateFormatter)
        let formattedEnd = endDate.formatted(dateFormatter)

        return "\(formattedStart) - \(formattedEnd)"
    }

}
    
extension Trip {
    fileprivate var quickAccessState: UpcomingTripState {
        if self.stay.checkInStatus == .eligible {
            return .checkInAvailable
        } else if self.stay.checkOutStatus == .eligible {
            return .checkOutAvailable
        } else if self.phase == .future || self.phase == .preArrival || self.phase == .dayOfArrival {
            return .upcoming
        } else {
            return .other
        }
    }
}

#Preview {
    ScrollView(.horizontal) {
        LazyHStack(spacing: .space.large) {
            UpcomingTripTile(trip: TripBuilder()
                .build())
                .containerRelativeFrame(.horizontal, count: 1, span: 1, spacing: SpaceToken.spaceLarge.size)
            
            UpcomingTripTile(trip: TripBuilder()
                .withCheckInStatus(.eligible)
                .withDates(
                    arrival: LocalDate(from: Date.now.addingTimeInterval(24 * 60 * 60), timeZone: .current),
                    departure: LocalDate(from: Date.now.addingTimeInterval(48 * 60 * 60), timeZone: .current)
                )
                .build()
            )
            .containerRelativeFrame(.horizontal, count: 1, span: 1, spacing: SpaceToken.spaceLarge.size)
        }
        .scrollTargetLayout()
    }
    .scrollTargetBehavior(.viewAligned)
    .safeAreaPadding(.horizontal, .space.xLarge)
}
