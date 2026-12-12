//
//  OnePageStickyRoomCard.swift
//  MarriottBooking
//

import CommonData
import CommonUI
import SwiftUI

struct OnePageRoomListStickyRoomCard: View {
    @Environment(DataStore.self) private var dataStore

    let room: Room
    let onCollapse: () -> Void

    var body: some View {
        HStack(alignment: .top, spacing: .space.large) {
            AsyncImageView(marriottURL: firstRoomImageURL)
                .frame(
                    width: Constants.thumbnailSize,
                    height: Constants.thumbnailSize
                )
                .clipShape(
                    RoundedRectangle(
                        cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusSmall.radius
                    )
                )

            VStack(alignment: .trailing, spacing: 0) {
                Text(room.displayedDescription)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                    .lineLimit(2)
                    .truncationMode(.tail)
                    .multilineTextAlignment(.leading)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .fixedSize(horizontal: false, vertical: true)

                Spacer(minLength: 8)

                Button(action: {
                    onCollapse()
                }, label: {
                    OnePageRoomCollapseIcon(isExpanded: true)
                })
            }
            .frame(maxWidth: .infinity)
            .frame(height: Constants.thumbnailSize)
        }
        .padding(Constants.contentPadding)
        .frame(maxWidth: .infinity)
        .frame(height: OnePageStickyRoomCoordinator.Constants.stickyHeaderHeight)
        .overlay(alignment: .bottom) {
            HorizontalDivider()
        }
        .accessibilityElement(children: .contain)
    }

    private enum Constants {
        static let thumbnailSize: CGFloat = 80
        static let contentPadding: CGFloat = .space.large
    }

    private var firstRoomImageURL: String? {
        dataStore.propertyMedia?
            .getImagesByRoomType(by: room.type)
            .first?
            .contentUri
    }
}

#if DEBUG
#Preview {
    @Previewable @State var dataStore = DataStore.mockStore()
    let room = Room(
        id: "preview-room",
        type: "king",
        description: "1 King Bed, River View, Guest Room",
        name: "King Room",
        rates: []
    )

    OnePageRoomListStickyRoomCard(room: room) {}
        .background(.theme.background.content)
        .previewLocale()
        .previewFontLoading()
        .environment(dataStore)
}
#endif
