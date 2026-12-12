//
//  RoomCardImageCarouselView.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/7/15.
//

import CommonData
import CommonUI
import SwiftUI

struct RoomCardImageCarouselView: View {
    let roomType: String
    var isDisplayNumberIndicator: Bool = false
    var indicatorPadding: CGFloat = SpaceToken.spaceLarge.size
    var onClick: (() -> Void)? = nil
    
    @Environment(DataStore.self) var dataStore
    @State private var showImageBrowser: Bool = false
    
    var body: some View {
        Group {
            if !contentUris.isEmpty {
                HeroCarousel(marriottImageURLs: contentUris)
            } else {
                SkeletonImage()
            }
        }
        .aspectRatio(343/193, contentMode: .fit)
        .onTapGesture {
            onClick?()
        }
    }
}

extension RoomCardImageCarouselView {
    var contentUris: [String] {
        dataStore.propertyMedia?
            .getImagesByRoomType(by: roomType)
            .compactMap {
                $0.contentUri
            } ?? []
    }
}

#Preview {
    @Previewable @State var dataStore = DataStore.mockStore()
    
    RoomCardImageCarouselView(roomType: "king")
        .previewLocale()
        .previewFontLoading()
        .environment(dataStore)
}
