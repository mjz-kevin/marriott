//
//  SearchResultsMapPinPresentation.swift
//  MarriottSearch
//

import CoreLocation
import SwiftUI
import CommonData

extension SearchResults.MapView.AnnotationView {
    enum MapPinPresentation {
        /// Programmatic standard-zoom camera distance (CNAPP-5518 1km level).
        static let standardZoomCameraDistanceThreshold: CLLocationDistance = 42_000
        /// Pin layout switches at `threshold + band` (43_000 m): standard at or below, minimized above.
        private static let standardZoomCameraDistanceHysteresis: CLLocationDistance = 1_000

        enum ZoomMode: Equatable, Sendable {
            case standard
            case minimized
        }

        enum Interaction: Equatable, Sendable {
            case unseen
            case seen
            case seeing
        }

        enum Layout: Equatable, Sendable {
            case compactX
            case minimized
            case standard
        }

        enum Badge: Equatable, Sendable {
            case none
            case wishlist
            case newOpening
        }

        enum BadgeStyle: Equatable, Sendable {
            case hidden
            case iconOnly
            case iconAndLabel
        }

        static func zoomMode(cameraDistance: CLLocationDistance) -> ZoomMode {
            cameraDistance > standardZoomCameraDistanceThreshold + standardZoomCameraDistanceHysteresis
                ? .minimized
                : .standard
        }

        static func interaction(
            propertyId: String,
            selectedPropertyId: String?,
            seenPropertyIds: Set<String>
        ) -> Interaction {
            if propertyId == selectedPropertyId {
                .seeing
            } else if seenPropertyIds.contains(propertyId) {
                .seen
            } else {
                .unseen
            }
        }

        static func isCompactXEligible(rateStatus: Rate.Status) -> Bool {
            switch rateStatus {
            case .closedDueToMaxOcc, .maxOccupancy, .unavailable, .notAvailable, .larFailed, .notBookable:
                true
            default:
                false
            }
        }

        static func layout(
            zoomMode: ZoomMode,
            interaction: Interaction,
            rateStatus: Rate.Status
        ) -> Layout {
            if isCompactXEligible(rateStatus: rateStatus) {
                return interaction == .seeing ? .standard : .compactX
            }
            return zoomMode == .standard ? .standard : .minimized
        }

        static func badge(
            isInWishlist: Bool,
            isNewProperty: Bool,
            layout: Layout
        ) -> Badge {
            if layout == .compactX {
                return .none
            }
            if isInWishlist {
                return .wishlist
            }
            if isNewProperty {
                return .newOpening
            }
            return .none
        }

        static func badgeStyle(badge: Badge, interaction: Interaction) -> BadgeStyle {
            guard badge != .none else { return .hidden }
            return interaction == .seeing ? .iconAndLabel : .iconOnly
        }

        /// Pin chrome overlay and stroke. Fill is `.theme.background.action` (unseen/seen)
        /// or `.actionReverse` (seeing) so appearance is resolved by the environment.
        struct ChromeStyle: Equatable, Sendable {
            /// Seen states layer a translucent wash on top of fill.
            let overlay: Color?
            /// White/Transparent-20 (or black 10% on light pins).
            let stroke: Color
        }

        static func chromeStyle(
            colorScheme: ColorScheme,
            interaction: Interaction
        ) -> ChromeStyle {
            switch (colorScheme, interaction) {
            case (.light, .unseen):
                return ChromeStyle(overlay: nil, stroke: Color.white.opacity(0.2))
            case (.light, .seen):
                return ChromeStyle(overlay: Color.white.opacity(0.2), stroke: Color.white.opacity(0.2))
            case (.light, .seeing):
                return ChromeStyle(overlay: nil, stroke: Color.black.opacity(0.1))
            case (.dark, .unseen):
                return ChromeStyle(overlay: nil, stroke: Color.black.opacity(0.1))
            case (.dark, .seen):
                return ChromeStyle(overlay: Color.black.opacity(0.1), stroke: Color.black.opacity(0.1))
            case (.dark, .seeing):
                return ChromeStyle(overlay: nil, stroke: Color.white.opacity(0.2))
            @unknown default:
                return ChromeStyle(overlay: nil, stroke: Color.white.opacity(0.2))
            }
        }
    }
}
