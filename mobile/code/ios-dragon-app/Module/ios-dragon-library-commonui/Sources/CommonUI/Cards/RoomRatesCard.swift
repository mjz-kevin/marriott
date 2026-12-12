//
//  RoomRatesCard.swift
//  CommonUI
//
//  Created by Paul Kim on 2/24/25.
//

import SwiftUI
import Common

/// Carousel item representation:  image url, overlay type
public struct HeroCarouselItem: Identifiable, Hashable {
    /// Carousel overlay type (favorite button etc)
    public enum Overlay {
        case disabled
        case enabled(image: Image, action: () -> Void)
    }
    
    public let id = UUID()
    let imageURL: String
    let fit: MarriottImageFitSize
    let overlay: Overlay
    let onTap: (() -> Void)?

    public init(
        imageUrl: String,
        fit: MarriottImageFitSize = .original,
        overlay: Overlay = .disabled,
        onTap: (() -> Void)? = nil
    ) {
        self.imageURL = imageUrl
        self.fit = fit
        self.overlay = overlay
        self.onTap = onTap
    }

    @MainActor
    @ViewBuilder var view: some View {
        AsyncImageView(
            marriottURL: imageURL,
            fit: fit
        )
        .aspectRatio(contentMode: .fill)
        .accessibilityIdentifier("carouselImage")
        .onTapGesture {
            onTap?()
        }
        .overlay {
            overlayView
        }
    }
    
    @MainActor
    @ViewBuilder var overlayView: some View {
        switch overlay {
        case .disabled:
            EmptyView()
        case .enabled(let image, let action):
            ZStack(alignment: .topTrailing) {
                image
                    .onTapGesture {
                        action()
                    }
            }
        }
    }
    
    public static func == (lhs: HeroCarouselItem, rhs: HeroCarouselItem) -> Bool {
        lhs.id == rhs.id
    }
    
    public func hash(into hasher: inout Hasher) {
        hasher.combine(id)
    }
}

@available(*, deprecated, message: "Use HeroCarousel instead. HeroCarousel supports built-in CDN optimizations and device caching using AsyncImageView.")
public struct HeroCarouselView: View {
    /// Carousel Size
    public enum Size {
        case `default`
        case tall
        case custom(ratio: CGFloat)
        
        var aspectRatio: CGFloat {
            switch self {
            case .default:
                return 375 / 160
            case .tall:
                return 311 / 223
            case .custom(let ratio):
                return ratio
            }
        }
    }
    
    var size: Size = .default
    var carouselItems: [HeroCarouselItem] = []
    var ignoreEdges: Edge.Set?
    var clip: Bool
    var indicatorPadding: CGFloat
    var isDisplayNumberIndicator: Bool
    
    public init(size: Size = .default, carouselItems: [HeroCarouselItem], ignoreEdges: Edge.Set? = nil, clip: Bool = true, indicatorPadding: CGFloat = SpaceToken.spaceLarge.size, isDisplayNumberIndicator: Bool = false) {
        self.size = size
        self.carouselItems = carouselItems
        self.ignoreEdges = ignoreEdges
        self.clip = clip
        self.indicatorPadding = indicatorPadding
        self.isDisplayNumberIndicator = isDisplayNumberIndicator
    }
    
    public var body: some View {
        CarouselView(carouselItems, ignoreEdges: ignoreEdges, clip: clip, indicatorPadding: indicatorPadding, isDisplayNumberIndicator: isDisplayNumberIndicator) { item in
            item.view
        }
        .aspectRatio(size.aspectRatio, contentMode: .fit)
        .accessibilityElement(children: .contain)
    }
}

fileprivate struct PreviewData {
    @MainActor private static let imageUrls: [String] = [
        AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/dm-static-renditions/wi/us-canada/hws/a/atlpl/en_us/photo/unlimited/assets/wi-atlpl-heavenly-beds-double-room-47951-classic-hor.jpg",
        AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/dm-static-renditions/wi/us-canada/hws/l/laxbw/en_us/photo/unlimited/assets/wi-laxbw-laxbw-kingroom-01-18760-classic-hor.jpg",
        AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/LAXBW/laxbw-queen-guestroom-8617-hor-clsc.jpg"
    ]
    
    private static let imageUris: [String] = [
        "/content/dam/marriott-renditions/dm-static-renditions/wi/us-canada/hws/a/atlpl/en_us/photo/unlimited/assets/wi-atlpl-heavenly-beds-double-room-47951-classic-hor.jpg",
        "/content/dam/marriott-renditions/dm-static-renditions/wi/us-canada/hws/l/laxbw/en_us/photo/unlimited/assets/wi-laxbw-laxbw-kingroom-01-18760-classic-hor.jpg",
        "/content/dam/marriott-renditions/LAXBW/laxbw-queen-guestroom-8617-hor-clsc.jpg"
    ]
    
    @MainActor static var carouselItems: [HeroCarouselItem] {
        imageUrls.map { HeroCarouselItem(imageUrl: $0) }
    }
    
    static var carouselItemsGalleryResolution: [HeroCarouselItem] {
        imageUris
            .map {
                HeroCarouselItem(imageUrl: $0, fit: .gallery)
            }
    }
}

//#Preview("default size") {
//    HeroCarouselView(
//        size: .default,
//        carouselItems: PreviewData.carouselItems
//    )
//}
//
//#Preview("tall size") {
//    HeroCarouselView(
//        size: .tall,
//        carouselItems: PreviewData.carouselItems
//    )
//}
//
//#Preview("custom ratio") {
//    HeroCarouselView(
//        size: .custom(ratio: 1),
//        carouselItems: PreviewData.carouselItemsGalleryResolution
//    )
//}

//struct SearchPriceView: View {
//    enum Variant {
//        case `default`
//        case promo
//        case pointsCash
//        case unavailable
//        case informationIcon
//    }
//
//    var variant: Variant = .default
//
//    var body: some View {
//        switch variant {
//        case .default:
//            HStack(space: .spaceSmall) {
//                RateLabel(
//                    rateAmount: "$500",
//                    rateUnit: "USD / Night",
//                    disclaimer: "Taxes & Fees Included"
//                )
//                Spacer()
//                selectRoomButton
//            }
//        case .promo:
//            VStack(space: .spaceLarge) {
//                HStack(space: .spaceSmall) {
//                    RateLabel(
//                        rateAmount: "$500",
//                        rateUnit: "USD / Night",
//                        disclaimer: "Taxes & Fees Included"
//                    )
//                    Spacer()
//                    selectRoomButton
//                }
//
//                HStack(space: .spaceSmall) {
//                    Image(icon: .hospitality(type: .tag))
//                        .renderingMode(.template)
//                        .constrain(width: 16, height: 16)
//                    Text("Promo Name")
//                        .textStyle(.labelExtraSmall)
//                }
//                .textColor(.attention)
//            }
//        case .pointsCash:
//            VStack(space: .spaceLarge) {
//                HStack(space: .spaceSmall) {
//                    RateLabel(
//                        rateAmount: "4,000",
//                        rateUnit: "Points / Stay"
//                    )
//                    Spacer()
//                    selectRoomButton
//                }
//
//                VStack(space: .spaceMedium) {
//                    HStack(alignment: .lastTextBaseline, space: .spaceSmall) {
//                        Text("$500")
//                            .textStyle(.priceCurrencyActive)
//                        Text("USD / Night")
//                            .textStyle(.labelExtraSmall)
//                    }
//                    Text("Includes 60 USD Resort Fee")
//                }
//            }
//        case .unavailable:
//            HStack(space: .spaceSmall) {
//                Text("Unavailable Copy")
//                    .textStyle(.labelSmall)
//                    .textColor(.alternate)
//                Spacer()
//                selectRoomButton
//            }
//        case .informationIcon:
//            HStack(space: .spaceSmall) {
//                RateLabel(
//                    rateAmount: "$500",
//                    rateUnit: "USD / Night"
//                )
//                Spacer()
//                selectRoomButton
//            }
//        }
//    }
//
//    var selectRoomButton: some View {
//        PrimaryButton("Select Room", type: .small) {
//
//        }
//    }
//
//    var activePriceView: some View {
//        HStack(alignment: .lastTextBaseline) {
//            Text("$500")
//                .textStyle(.priceActive)
//            Text("USD / Night")
//                .textStyle(.labelExtraSmall)
//        }
//    }
//
//    var activePointsView: some View {
//        HStack(alignment: .lastTextBaseline) {
//            Text("4,000")
//                .textStyle(.priceActive)
//            Text("Points / Stay")
//                .textStyle(.labelExtraSmall)
//        }
//    }
//
//    struct RateLabel: View {
//        var rateAmount: String
//        var rateUnit: String
//        var disclaimer: String?
//
//        init(rateAmount: String, rateUnit: String, disclaimer: String? = nil) {
//            self.rateAmount = rateAmount
//            self.rateUnit = rateUnit
//            self.disclaimer = disclaimer
//        }
//
//        var body: some View {
//            VStack(alignment: .leading, space: .spaceMedium) {
//                HStack(alignment: .lastTextBaseline, space: .spaceSmall) {
//                    Text(rateAmount)
//                        .textStyle(.priceActive)
//                    Text(rateUnit)
//                        .textStyle(.labelExtraSmall)
//                }
//                .textColor(.default)
//
//                if let disclaimer {
//                    Text(disclaimer)
//                        .textStyle(.bodyExtraSmall)
//                        .textColor(.alternate)
//                }
//            }
//        }
//    }
//}

//public struct RoomRatesCard: View {
//    public enum Variant {
//        case standard
//        case short
//
//        var heroCarouselSize: HeroCarouselView.Size {
//            switch self {
//            case .standard:
//                return .tall
//            case .short:
//                return .default
//            }
//        }
//    }
//
//    var variant: Variant
//
//    public init(variant: Variant = .standard) {
//        self.variant = variant
//    }
//
//    public var body: some View {
//        VStack(alignment: .leading, spacing: 0) {
//            HeroCarouselView(size: variant.heroCarouselSize)
//
//            VStack(alignment: .leading, space: .spaceLarge) {
//                informationView
//
//                Divider()
//
//                SearchPriceView(variant: .default)
//            }
//            .padding()
//        }
//        .backgroundColor(.card)
//        .cornerRadius(14)
//        .shadow(color: .black.opacity(0.07), radius: 10, x: 0, y: 4)
//    }
//
//    var informationView: some View {
//        VStack(alignment: .leading, space: .spaceMedium) {
//            Text("1 Bedroom Penthouse Suite, 1 King, City View, Terrace Level")
//                .textStyle(.subtitleMedium)
//                .textColor(.default)
//                .multilineTextAlignment(.leading)
//
//            TertiaryButton("Room Details") {
//                // TertiaryButton has internal padding. remove
//            }
//        }
//    }
//}

//#Preview {
//    RoomRatesCard()
//        .padding()
//        .previewLocale()
//        .previewFontLoading()
//}
