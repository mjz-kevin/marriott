//
//  RoomDetail.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/7/8.
//

import SwiftUI
import CommonUI
import CommonData
import Common

struct RoomDetailView: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) private var bookingState
    @Environment(\.dismiss) private var dismiss
    @State var room: Room
    var skipFetch: Bool = false

    var body: some View {
        VStack {
            ScrollView {
                VStack(alignment: .leading, spacing: .space.demiXLarge) {
                    roomInfo
                    HorizontalDivider()
                    roomDetail
                }
                .padding(.horizontal, .spaceRole.appMargin)
            }
        }
        .scaffold(largeTitle: LocalizedStringResource.roomDetails.toString())
        .task {
            guard !skipFetch else { return }
            if let propertyId = bookingState.currentProperty?.id {
                do {
                    room.details = try await dataStore.fetchRoomDetails(roomId: room.id)
                } catch {

                }
            }
        }
        .trackViewAnalytics(for: .onAppear) {
            BookingAnalytics.RoomDetails.screenViewed
        }
    }

    private var sheetHeader: some View {
        VStack {
            HStack {
                Spacer()
                Button {
                    dismiss()
                } label: {
                    Image(icon: .system(type: .clear))
                        .foregroundStyle(.theme.text.default)
                }
            }
            .frame(height: 40)
            .padding(.top, .space.demiLarge)
            .padding(.horizontal, .spaceRole.appMargin)
            .presentationDragIndicator(.visible)
        }
    }

    private var roomInfo: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            if let propertyData = bookingState.currentProperty {
                Text(propertyData.name)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
            }

            Text(room.description ?? "")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
        }
    }

    private var roomDetail: some View {
        VStack(spacing: .space.large) {
            if room.details.isEmpty {
                roomDetailSkeleton
            } else {
                ForEach(room.details, id: \.id) { roomDetail in
                    BookingListDrawerSection(title: roomDetail.title, items: roomDetail.descriptions)
                    HorizontalDivider()
                }
            }
        }
    }
    
    private var roomDetailSkeleton: some View {
        VStack(spacing: .space.demiLarge) {
            SkeletonText(size: .large, length: .full)
            HorizontalDivider()
            SkeletonText(size: .large, length: .full)
            HorizontalDivider()
            SkeletonText(size: .large, length: .full)
        }
        .background(.theme.background.card)
    }
}

#Preview {
    @Previewable @State var state = BookingState()
    @Previewable @State var dataStore = DataStore.mockStore()
    @Previewable @State var isPresented: Bool = true

    Color.clear
        .sheet(isPresented: $isPresented) {
            RoomDetailView(room: Room.mockRoom)
                .previewLocale()
                .previewFontLoading()
                .environment(dataStore)
                .environment(state)
        }
}
