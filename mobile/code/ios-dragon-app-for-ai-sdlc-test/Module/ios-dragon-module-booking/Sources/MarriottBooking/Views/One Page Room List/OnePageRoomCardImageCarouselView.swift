//
//  OnePageRoomCardImageCarouselView.swift
//  MarriottBooking
//

import Common
import CommonData
import CommonUI
import SwiftUI

struct OnePageRoomCardImageCarouselView: View {
    @Environment(DataStore.self) private var dataStore
    @Environment(\.analytics) private var analytics
    @State private var carouselIndex = 0
    @State private var imageBrowserItem: RoomImageBrowserItem?

    let roomType: String

    var body: some View {
        Group {
            if !contentUris.isEmpty {
                HeroCarousel(marriottImageURLs: contentUris)
                    .environment(\.carouselIndicatorsDisabled, contentUris.count <= 1)
            } else {
                SkeletonImage()
            }
        }
        .aspectRatio(358 / 160, contentMode: .fit)
        .onPreferenceChange(CarouselStatePreferenceKey.self) { state in
            if let state {
                carouselIndex = state.index
            }
        }
        .onTapGesture {
            analytics.track(event: BookingAnalytics.OnePageRoomList.enterRoomGalleryCTA)
            imageBrowserItem = RoomImageBrowserItem(startIndex: carouselIndex)
        }
        .fullScreenCover(item: $imageBrowserItem) { item in
            ImageBrowser(
                roomImages: dataStore.propertyMedia?
                    .getImagesByRoomType(by: roomType) ?? [],
                initialIndex: item.startIndex
            )
        }
    }
}

private extension OnePageRoomCardImageCarouselView {
    var contentUris: [String] {
        dataStore.propertyMedia?
            .getImagesByRoomType(by: roomType)
            .compactMap(\.contentUri) ?? []
    }
}

#Preview {
    @Previewable @State var dataStore = DataStore.mockStore()

    OnePageRoomCardImageCarouselView(roomType: "king")
        .previewLocale()
        .previewFontLoading()
        .environment(dataStore)
}
