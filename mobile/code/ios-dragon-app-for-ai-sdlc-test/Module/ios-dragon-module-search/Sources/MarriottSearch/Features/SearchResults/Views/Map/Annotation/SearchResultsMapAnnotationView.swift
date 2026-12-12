//
//  SearchResultsMapAnnotationView.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/19.
//

import SwiftUI
import MapKit
import CommonUI
import CommonData

extension SearchResults.MapView {
    struct AnnotationView: View {
        let item: SearchResults.Item
        let property: Property
        let zoomMode: MapPinPresentation.ZoomMode
        let interaction: MapPinPresentation.Interaction
        let isInWishlist: Bool
        let isUsePoints: Bool
        let includeTaxAndFees: Bool
        let checkInDate: Date

        @Environment(\.colorScheme) private var colorScheme

        var foregroundColor: ThemeStyle {
            interaction == .seeing ? .theme.text.default : .theme.text.defaultReverse
        }

        private var pinFill: ThemeStyle {
            interaction == .seeing ? .theme.background.actionReverse : .theme.background.action
        }

        private var chromeStyle: MapPinPresentation.ChromeStyle {
            MapPinPresentation.chromeStyle(
                colorScheme: colorScheme,
                interaction: interaction
            )
        }

        var targetRateStatus: Rate.Status {
            if let targetRate = item.lowestRates.targetRate(isUsePoints: isUsePoints),
               let openingDate = property.openingDate?.parsedDate,
               let isBookable = property.isBookable {
                // Ignore status code, shadow same logic as global iOS
                if checkInDate.compare(openingDate) == .orderedAscending {
                    return .openingSoon
                } else if !isBookable {
                    return .callToBook
                } else if [
                    .success,
                    .availableForSale,
                    .maxOccupancy,
                    .closedDueToMaxOcc,
                    .unavailable,
                    .notAvailable
                ].contains(targetRate.status) {
                    return targetRate.status
                }
            }
            return .soldOut
        }

        private var pinLayout: MapPinPresentation.Layout {
            MapPinPresentation.layout(
                zoomMode: zoomMode,
                interaction: interaction,
                rateStatus: targetRateStatus
            )
        }

        private var pinBadge: MapPinPresentation.Badge {
            MapPinPresentation.badge(
                isInWishlist: isInWishlist,
                isNewProperty: property.isNewProperty == true,
                layout: pinLayout
            )
        }

        private var pinBadgeStyle: MapPinPresentation.BadgeStyle {
            MapPinPresentation.badgeStyle(badge: pinBadge, interaction: interaction)
        }

        var body: some View {
            Group {
                switch pinLayout {
                case .compactX:
                    compactXPin
                case .minimized:
                    minimizedPin
                case .standard:
                    standardPin
                }
            }
            .zIndex(interaction == .seeing ? 1 : 0)
        }

        private var compactXPin: some View {
            pinBubble(
                leadingPadding: .space.medium,
                trailingPadding: .space.medium,
                verticalPadding: .space.medium,
                bubbleHeight: SearchResultsMapPinShape.bubbleHeight
            ) {
                Image.icon(.system(type: .clear), size: .small)
                    .foregroundStyle(foregroundColor)
            }
        }

        private var minimizedPin: some View {
            // Seeing: badge overlays the pin top edge (≈ half above / half on pin).
            // Unseen/seen: price only, or trailing icon-only chip.
            VStack(spacing: pinBadgeStyle == .iconAndLabel ? -MapPinBadge.chipHeight / 2 : 0) {
                if pinBadgeStyle == .iconAndLabel {
                    MapPinBadge(
                        badge: pinBadge,
                        style: .iconAndLabel,
                        colorScheme: colorScheme,
                        interaction: interaction
                    )
                    .zIndex(1)
                }
                // Seeing: space-small pin padding + 6pt spacer above price.
                // Otherwise: fixed layout bubble height.
                pinBubble(
                    leadingPadding: .space.medium,
                    // Reserve chip width; chip hangs past trailing by space-small.
                    trailingPadding: pinBadgeStyle == .iconOnly
                        ? MapPinBadge.chipWidth
                        : .space.medium,
                    verticalPadding: .space.small,
                    bubbleHeight: pinBadgeStyle == .iconAndLabel
                        ? nil
                        : SearchResultsMapPinShape.bubbleHeight
                ) {
                    if pinBadgeStyle == .iconAndLabel {
                        VStack(spacing: 0) {
                            Color.clear.frame(height: 6) // spacer above price (clears badge overlay)
                            rateStatusView
                        }
                    } else {
                        rateStatusView
                    }
                }
                .overlay(alignment: .trailing) {
                    if pinBadgeStyle == .iconOnly {
                        MapPinBadge(
                            badge: pinBadge,
                            style: .iconOnly,
                            colorScheme: colorScheme,
                            interaction: interaction,
                            height: MapPinBadge.chipHeight
                        )
                        // Sit in the bubble (above the pointer); hang past trailing by space-small.
                        .padding(.bottom, SearchResultsMapPinShape.pointerHeight)
                        .offset(x: .space.small)
                        .allowsHitTesting(false)
                    }
                }
            }
        }

        private var standardPin: some View {
            VStack(spacing: pinBadgeStyle == .iconAndLabel ? -MapPinBadge.chipHeight / 2 : 0) {
                if pinBadgeStyle == .iconAndLabel {
                    MapPinBadge(
                        badge: pinBadge,
                        style: .iconAndLabel,
                        colorScheme: colorScheme,
                        interaction: interaction
                    )
                    .zIndex(1)
                }
                pinBubble(minWidth: SearchResultsMapPinShape.standardMinWidth) {
                    VStack(spacing: .space.small) {
                        if pinBadgeStyle == .iconAndLabel {
                            Color.clear.frame(height: 6)
                        }
                        if let brand = property.brand, BrandLogo(code: brand.id) != nil {
                            BrandLogoImage(
                                brandCode: brand.id,
                                propertyCode: property.id,
                                layout: .fourByTwo,
                                alignment: .center,
                                renderingMode: .template(AnyShapeStyle(foregroundColor))
                            )
                            .frame(height: SearchResultsMapPinShape.brandLogoHeight)
                        }
                        rateStatusView
                    }
                }
                .overlay(alignment: .topTrailing) {
                    if pinBadgeStyle == .iconOnly {
                        MapPinBadge(
                            badge: pinBadge,
                            style: .iconOnly,
                            colorScheme: colorScheme,
                            interaction: interaction
                        )
                        .offset(
                            x: SearchResultsMapPinShape.standardIconOnlyBadgeTrailingOffset,
                            y: -SearchResultsMapPinShape.standardIconOnlyBadgeTopOffset
                        )
                    }
                }
            }
        }

        private func pinBubble<Content: View>(
            leadingPadding: CGFloat = .space.medium,
            trailingPadding: CGFloat = .space.medium,
            verticalPadding: CGFloat = .space.small,
            bubbleHeight: CGFloat? = nil,
            minWidth: CGFloat? = nil,
            @ViewBuilder content: () -> Content
        ) -> some View {
            Group {
                if let bubbleHeight {
                    content()
                        .frame(height: bubbleHeight)
                        .padding(.leading, leadingPadding)
                        .padding(.trailing, trailingPadding)
                        .padding(.bottom, SearchResultsMapPinShape.pointerHeight)
                } else {
                    content()
                        .padding(.leading, leadingPadding)
                        .padding(.trailing, trailingPadding)
                        .padding(.top, verticalPadding)
                        .padding(.bottom, verticalPadding + SearchResultsMapPinShape.pointerHeight)
                }
            }
            .frame(minWidth: minWidth ?? 0)
            .background { pinChrome }
        }

        private var pinChrome: some View {
            let style = chromeStyle
            let shape = SearchResultsMapPinShape()
            return shape.fill(pinFill)
                .overlay {
                    if let overlay = style.overlay {
                        shape.fill(overlay)
                    }
                }
                .overlay {
                    shape.strokeBorder(style.stroke, lineWidth: SearchResultsMapPinShape.chromeStrokeLineWidth)
                }
        }

        @ViewBuilder
        private var rateStatusView: some View {
            Group {
                switch targetRateStatus {
                case .availableForSale, .success:
                    rateView
                case .openingSoon:
                    openingSoonText
                case .callToBook:
                    callToBookButton
                case .soldOut:
                    soldOutText
                case .closedDueToMaxOcc, .maxOccupancy:
                    maxOccupancyText
                case .larFailed, .unavailable, .notAvailable, .notBookable:
                    unavaliableRateText
                }
            }
            .textStyle(.labelExtraSmall)
            .foregroundStyle(foregroundColor)
        }

        func view(for monetary: Rate.Cash.MonetaryAmount) -> some View {
            HStack(spacing: 0) {
                Text(ExchangeableCurrency(code: monetary.currency).symbol)
                Text(.searchResultsMapAnnotationCashPerNight(value: monetary.amount.roundedIntValue.formatted(.wanStyleRate), currency: monetary.currency))
            }
            .textStyle(.labelExtraSmall)
            .foregroundStyle(foregroundColor)
        }

        func view(for points: Rate.Points) -> some View {
            Text(.searchResultsMapAnnotationPointsPerNight(value: points.amount.formatted(.wanStyleRate)))
                .textStyle(.labelExtraSmall)
                .foregroundStyle(foregroundColor)
        }

        @ViewBuilder
        var rateView: some View {
            if isUsePoints, let points = item.lowestRates.lowestPoints {
                view(for: points)
            } else if let cash = item.lowestRates.lowestCash {
                view(for: includeTaxAndFees ? cash.total : cash.net)
            }
        }

        @ViewBuilder
        var openingSoonText: some View {
            if let openingDate = property.openingDate?.parsedDate {
                Text(.searchResultsOpeningSoon(openingDate: openingDate.formatted(.dateTime.year().month())))
            }
        }

        @ViewBuilder
        var maxOccupancyText: some View {
            if let maxNumberInRooms = property.maxNumberInRooms {
                Text(.searchResultsMaxGuestCount(count: maxNumberInRooms))
            }
        }

        var callToBookButton: some View {
            Text(.searchResultsCallToBook)
        }

        var soldOutText: some View {
            Text(.searchResultsSoldOut)
        }
        
        var unavaliableRateText: some View {
            Text(.searchResultsRateUnavailable)
        }
    }
}

extension SearchResults.MapView.AnnotationView {
    struct MapPinBadge: View {
        let badge: MapPinPresentation.Badge
        let style: MapPinPresentation.BadgeStyle
        let colorScheme: ColorScheme
        let interaction: MapPinPresentation.Interaction
        var height: CGFloat = chipHeight

        private static let iconSize: CGFloat = 12
        static let chipWidth: CGFloat = 28
        static let chipHeight: CGFloat = 20

        var body: some View {
            if style != .hidden, badge != .none {
                HStack(spacing: .space.small) {
                    badgeIcon
                    if style == .iconAndLabel {
                        Text(label)
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(labelColor)
                    }
                }
                .padding(.horizontal, .space.medium)
                .frame(
                    width: style == .iconOnly ? Self.chipWidth : nil,
                    height: height
                )
                .background {
                    Capsule()
                        .fill(badgeBackground)
                        .strokeBorder(
                            Color.black.opacity(0.1),
                            lineWidth: SearchResultsMapPinShape.chromeStrokeLineWidth
                        )
                }
            }
        }

        private var badgeBackground: Color {
            switch (colorScheme, interaction) {
            case (.light, .unseen), (.light, .seen):
                ColorPaletteToken.Standard.neutral50.colorValue
            case (.light, .seeing):
                ColorPaletteToken.Standard.bonvoyWhiteLight.colorValue
            case (.dark, .unseen), (.dark, .seen):
                ColorPaletteToken.Standard.bonvoyWhiteLight.colorValue
            case (.dark, .seeing):
                ColorPaletteToken.Standard.bonvoyWhiteDark.colorValue
            @unknown default:
                ColorPaletteToken.Standard.neutral50.colorValue
            }
        }

        @ViewBuilder
        private var badgeIcon: some View {
            switch badge {
            case .none:
                EmptyView()
            case .wishlist:
                Image(icon: .system(type: .heart_filled))
                    .resizable()
                    .renderingMode(.template)
                    .foregroundStyle(.theme.icon.decorative)
                    .frame(width: Self.iconSize, height: Self.iconSize)
            case .newOpening:
                Image(icon: .system(type: .newProperty))
                    .resizable()
                    .frame(width: Self.iconSize, height: Self.iconSize)
            }
        }

        private var label: LocalizedStringResource {
            switch badge {
            case .wishlist:
                .searchResultsMapPinWishlisted
            case .newOpening:
                .searchResultsNewOpening
            case .none:
                .searchResultsNewOpening
            }
        }

        private var labelColor: ThemeStyle {
            switch badge {
            case .wishlist:
                .theme.icon.decorative
            case .newOpening:
                .theme.text.success
            case .none:
                .theme.text.default
            }
        }
    }
}
