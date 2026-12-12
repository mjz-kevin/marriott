//
//  ImageGallaryView.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/7/17.
//

import SwiftUI
import CommonUI

struct ImageBrowser: View {
    let roomImages: [RoomImage]
    private let initialIndex: Int
    @State private var scrollPosition: Int?
    @Environment(\.dismiss) var dismiss
    
    private let totalVirtualItems = 1000
    private let startOffset: Int
    
    init(roomImages: [RoomImage], initialIndex: Int = 0) {
        self.roomImages = roomImages
        self.startOffset = totalVirtualItems / 2
        if roomImages.isEmpty {
            self.initialIndex = 0
        } else {
            self.initialIndex = min(max(initialIndex, 0), roomImages.count - 1)
        }
    }
    
    var body: some View {
        ZStack {
            Color.black.ignoresSafeArea()
            if !roomImages.isEmpty {
                imageContent
                titleView
            }
            
        }
        .overlay(alignment: .topTrailing) {
            SquareButton(icon: .system(type: .clear), inverse: true) {
                dismiss()
            }
            .padding(.trailing, .spaceRole.appMargin)
            .safeAreaPadding(.top, .space.large)
        }
    }
    
    private var imageContent: some View {
        ScrollView(.horizontal) {
            LazyHStack(spacing: 0) {
                ForEach(0..<totalVirtualItems, id: \.self) { virtualIndex in
                    AsyncImageView(marriottURL: roomImages[currentImageIndex(for: virtualIndex)].contentUri)
                        .aspectRatio(contentMode: .fit)
                        .containerRelativeFrame(.horizontal)
                        .id(virtualIndex)
                }
            }
            .scrollTargetLayout()
        }
        .scrollTargetBehavior(.paging)
        .scrollIndicators(.hidden)
        .scrollPosition(id: $scrollPosition)
        .onAppear {
            scrollPosition = startOffset + initialIndex
        }
    }
    
    private var titleView: some View {
        VStack(spacing: .space.medium) {
            Spacer()
            Text("\(currentPageNumber) / \(roomImages.count)")
            Text(roomImages[currentIndex].caption ?? "")
        }
        .textStyle(.subtitleLarge)
        .foregroundStyle(.theme.text.defaultInverse)
    }
    
    private func currentImageIndex(for virtualIndex: Int) -> Int {
        let offset = virtualIndex - startOffset
        let index = offset % roomImages.count
        return index >= 0 ? index : index + roomImages.count
    }
    
    private var currentIndex: Int {
        guard let position = scrollPosition else { return 0 }
        return currentImageIndex(for: position)
    }
    
    private var currentPageNumber: Int {
        currentIndex + 1
    }
}

/// Presentation token for `ImageBrowser`. Prefer `fullScreenCover(item:)` over
/// `isPresented` + live index: `isPresented` may build `ImageBrowser` upon source
/// view's content building process with the default index of 0 and reuse that
/// instance on present despite the index has changed.
struct RoomImageBrowserItem: Identifiable {
    let id = UUID()
    let startIndex: Int
}

#Preview {
    ImageBrowser(
        roomImages: [
            .init(
                roomType: "large",
                contentUri: "/content/dam/marriott-renditions/dm-static-renditions/wi/us-canada/hws/a/atlpl/en_us/photo/unlimited/assets/wi-atlpl-heavenly-beds-double-room-47951-classic-hor.jpg",
                caption: "大床房"
            ),
            .init(
                roomType: "large",
                contentUri:  "/content/dam/marriott-renditions/dm-static-renditions/wi/us-canada/hws/l/laxbw/en_us/photo/unlimited/assets/wi-laxbw-laxbw-kingroom-01-18760-classic-hor.jpg",
                caption: "中床房"
            ),
            .init(
                roomType: "large",
                contentUri: "/content/dam/marriott-renditions/LAXBW/laxbw-queen-guestroom-8617-hor-clsc.jpg",
                caption: "小床房"
            )
        ]
    )
}
