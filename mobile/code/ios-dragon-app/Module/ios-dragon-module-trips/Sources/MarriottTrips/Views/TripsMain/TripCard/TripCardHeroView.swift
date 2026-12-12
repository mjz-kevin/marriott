//
//  TripCardHeroView.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/16/2025.
//

import SwiftUI
import CommonUI

struct TripCardHeroView: View {
    @Environment(Trip.self) var trip
    @Environment(\.navControl) var navControl
    @Environment(DataStore.self) var dataStore
    @TripStorage(\.notificationReadState) var readState

    var hasUnreadNotifications: Bool {
        readState.hasUnread(in: trip.displayableNotifications)
    }
    
    var aspectRatio: CGFloat {
        switch trip.cardLayout.heroLayout {
        case .standard:
            return 311 / 176
        case .detailed:
            return 311 / 223
        case .compact:
            return 311 / 136
        case .none:
            return 100
        }
    }
    
    var notificationsButton: some View {
        Button {
            navControl.push(TripsDestination.tripContainer(rootDestination: .notifications(isFromAward: false), with: trip))
        } label: {
            Image.icon(.system(type: .bell), size: .small, color: .defaultInverse)
                .frame(width: 32, height: 32)
                .background(Color.theme.solidOverlay.blur, in: RoundedRectangle(cornerRadius: 8))
        }
        .buttonStyle(.scale)
        .indicatorBadge(isVisible: hasUnreadNotifications)
        .accessibilityIdentifier("notificationsButton")
    }
    
    var favoriteButton: some View {
        WishlistWrapperView(propertyId: trip.property.id ?? "") { isInWishlist, $showModal in
            Button {
                showModal = true
            } label: {
                Image.icon(isInWishlist ? .system(type: .heart_filled) : .system(type: .heart_outline), size: .small, color: .defaultInverse)
                    .frame(width: 32, height: 32)
                    .background(Color.theme.solidOverlay.blur, in: RoundedRectangle(cornerRadius: 8))
            }
            .buttonStyle(.scale)
            .accessibilityIdentifier("favoriteOverlayButton")
        }
    }

    var body: some View {
        switch trip.cardLayout.heroLayout {
        case .none:
            EmptyView()
        default:
            Button {
                navControl.push(TripsDestination.tripContainer(rootDestination: .details, with: trip))
            } label: {
                heroImageView
                    .aspectRatio(aspectRatio, contentMode: .fit)
            }
            .overlay {
                heroOverlayView
                    .padding(.spaceRole.cardMarginDefault)
            }
        }
    }

    var heroImageView: some View {
        GeometryReader { geometry in
            AsyncImageView(source: trip.property.primaryImage)
                .accessibilityElement(children: .contain)
                .frame(width: geometry.size.width,
                       height: geometry.size.width / aspectRatio)
                .clipped()
                .overlay {
                    LinearGradient(
                        stops: [
                            Gradient.Stop(color: .black.opacity(0), location: 0.00),
                            Gradient.Stop(color: .black.opacity(0.54), location: 1.00),
                        ],
                        startPoint: UnitPoint(x: 0.5, y: 0),
                        endPoint: UnitPoint(x: 0.5, y: 1)
                    )
                }
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("heroImage")
    }

    @ViewBuilder var heroOverlayView: some View {
        switch trip.cardLayout.heroLayout {
        case .detailed:
            VStack {
                HStack(alignment: .top) {
                    Spacer()
                    overlayButton
                }
                Spacer()
                HStack {
                    VStack(alignment: .leading, spacing: .space.small) {
                        Text(trip.property.name ?? "")
                            .textStyle(.subtitleMedium)
                            .accessibilityIdentifier("propertyName")
                        Text(trip.stayLocalDateRange, format: .localDate.interval.monthDay)
                            .textStyle(.bodyExtraSmall)
                            .accessibilityIdentifier("stayDurationText")
                        Text(trip.room.fullDisplayText ?? "")
                            .textStyle(.bodyExtraSmall)
                            .accessibilityIdentifier("roomText")
                    }

                    Spacer()

                    if let brandCode = trip.property.brand.id {
                        BrandLogoImage(brandCode: brandCode, alignment: .bottomLeading, renderingMode: .template(AnyShapeStyle(.white)))
                            .frame(height: 40)
                            .accessibilityIdentifier("brandLogoImage")
                    }
                }
                .foregroundStyle(.theme.text.defaultInverse)
            }
        case .standard, .compact:
            VStack {
                HStack(alignment: .top) {
                    Spacer()
                    overlayButton
                }
                Spacer()
                HStack {
                    if let brandCode = trip.property.brand.id {
                        BrandLogoImage(brandCode: brandCode, alignment: .bottomLeading, renderingMode: .template(AnyShapeStyle(.white)))
                            .frame(height: 80, alignment: .leading)
                            .accessibilityIdentifier("brandLogoImage")
                    }
                    Spacer()
                }
            }
        case .none:
            EmptyView()
        }
    }

    @ViewBuilder var overlayButton: some View {
        switch trip.cardLayout.overlayButton {
        case .notifications:
            notificationsButton
        case .favorite:
            favoriteButton
        case .none:
            EmptyView()
        }
    }
}

extension TripCardHeroView {
    struct Localizable {
        static var inStay: LocalizedStringResource {
            return .init(
                "in_stay",
                defaultValue: "In Stay",
                table: "Trip Card",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Status badge text for when guest is currently staying"
            )
        }
    }
}

#Preview("All Trip Phases") {
    ScrollView {
        VStack(spacing: .space.large) {
            ForEach(TripPhase.allCases) { phase in
                VStack(alignment: .leading, spacing: .space.small) {
                    Text(String(describing: phase))
                        .textStyle(.subtitleMedium)
                        .padding(.horizontal, .space.large)
                    TripCardHeroView()
                        .trip(TripBuilder().forPhase(phase).build())
                }
            }
        }
        .padding(.vertical, .space.large)
    }
    .environment(DataStore.mockStore())
    .previewLocale(Locale.current.identifier, showControl: true)
}

#Preview("Future Trip") {
    TripCardHeroView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .trip(TripBuilder.future)
}

#Preview("Pre-Arrival") {
    TripCardHeroView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .trip(TripBuilder.preArrival)
}

#Preview("Check-In Eligible") {
    TripCardHeroView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .trip(TripBuilder.checkInEligible)
}

#Preview("Check-In Modifiable") {
    TripCardHeroView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .trip(TripBuilder.checkInModifiable)
}

#Preview("Day of Arrival") {
    TripCardHeroView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .trip(TripBuilder.dayOfArrival)
}

#Preview("In Stay") {
    TripCardHeroView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .trip(TripBuilder.inStay)
}

#Preview("Check-Out Eligible") {
    TripCardHeroView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .trip(TripBuilder.checkOutEligible)
}

#Preview("Checked Out") {
    TripCardHeroView()
        .previewLocale(Locale.current.identifier, showControl: true)
        .environment(DataStore.mockStore())
        .trip(TripBuilder.checkedOut)
}

// MARK: - Trip.Card Extension (from CurrentTripCardView)

extension Trip.CardLayout {
    // Hero view properties are defined in CurrentTripCardView.swift
}

