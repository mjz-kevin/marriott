//
//  RateListHeroView.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/7/1.
//

import SwiftUI
import CommonUI

struct RateListHeroView: View {
    @Environment(DataStore.self) var dataStore
    @Environment(\.safeAreaInsets) var safeAreaInsets
    @State private var carouselIndex = 0
    @State private var imageBrowserItem: RoomImageBrowserItem?

    let roomType: String
    let backAction: () -> Void

    var body: some View {
        RoomCardImageCarouselView(
            roomType: roomType,
            isDisplayNumberIndicator: true,
            indicatorPadding: .space.large + 24
        ) {
            imageBrowserItem = RoomImageBrowserItem(startIndex: carouselIndex)
        }
        .onPreferenceChange(CarouselStatePreferenceKey.self) { state in
            if let state {
                carouselIndex = state.index
            }
        }
        .carouselIndicators(.number,
                            padding: .init(top: 0,
                                           leading: 0,
                                           bottom: DesignToken.Spacing.medium + DesignToken.Spacing.xLarge,
                                           trailing: DesignToken.Spacing.large))
        .background {
            Color.gray
                .ignoresSafeArea(edges: .vertical)
        }
        .overlay(alignment: .top) {
            navigationBarView
                .padding(.top, safeAreaInsets.top)
        }
        .fullScreenCover(item: $imageBrowserItem) { item in
            ImageBrowser(
                roomImages: dataStore.propertyMedia?
                    .getImagesByRoomType(by: roomType) ?? [],
                initialIndex: item.startIndex
            )
        }
    }

    var navigationBarView: some View {
        HStack {
            SquareButton(icon: .system(type: .arrow_back), action: backAction)
            Spacer()
        }
        .padding(.top, 20)
        .padding(.horizontal, .spaceRole.appMargin)
    }
}

#Preview {
    @Previewable @State var dataStore = DataStore.mockStore()

    RateListHeroView(roomType: "king") {}
        .previewLocale()
        .previewFontLoading()
        .environment(dataStore)
}
