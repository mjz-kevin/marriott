//
//  LegacyRLMStickyView.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/6/25.
//

import SwiftUI
import CommonUI
import CommonData

struct RoomListStickyHeaderView: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var state
    @Environment(\.navControl) var navigation
    @Bindable var filterModel: RoomListFilterModel
    @Binding var searchSheetType: SearchSheetType?
    
    let searchCriteria: SearchCriteria

    var body: some View {
        AppBar(
            height: 36,
            title: state.currentProperty?.name ?? "",
            leading: .back {
                let willExitBooking = navigation.pathCount - 1 <= (state.bookingFlowStartDepth ?? 0)
                if willExitBooking {
                    dataStore.resetStore()
                    state.reset()
                }
                navigation.pop()
            },
            bottom: AnyView(
                RoomListSearchView.FiltersView(filterModel: filterModel, searchSheetType: $searchSheetType, searchCriteria: searchCriteria)
                    .padding(.bottom, .space.large)
                    .padding(.top, .space.medium)
            )
        )
        .shadow(type: .shadow04)
    }
}

#Preview {
    @Previewable @State var state = BookingState()
    @Previewable @State var dataStore = DataStore.mockStore()
    @Previewable @State var searchSheetType: SearchSheetType?
    
    RoomListStickyHeaderView(filterModel: .init(), searchSheetType: $searchSheetType, searchCriteria: SearchCriteria())
        .previewLocale()
        .previewFontLoading()
        .environment(dataStore)
        .environment(state)
}
