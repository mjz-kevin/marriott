//
//  RateListView.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/6/24.
//

import SwiftUI
import CommonUI
import CommonData
import Common

struct RateListView: View {
    @Environment(\.navControl) var navigation
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var bookingState
    @State private var backgroundHeight = 0.0
    @State private var scrollOffset: Double = 0.0
    @State private var isShowStickyHeader: Bool = false
    
    var room: Room? { bookingState.currentRoom }
    let searchCriteria: SearchCriteria
    
    var body: some View {
        CardOverlayScrollView {
            RateListHeroView(roomType: room?.type ?? "") {
                navigation.pop()
            }
        } content: {
            if let room {
                RateListContent(room: room, searchCriteria: searchCriteria)
            }
        } stickyHeader: {
            AppBar(
                title: room?.displayedDescription ?? "",
                leading: .back {
                    navigation.pop()
                },
                isShowDivider: true
            )
        }
        .toolbarVisibility(.hidden, for: .navigationBar)
        .task {
            bookingState.currentRate = nil
            try? await dataStore.deleteCart()
        }
        .trackViewAnalytics(for: .onAppear) {
            BookingAnalytics.RateList.screenViewed
        }
    }
}
