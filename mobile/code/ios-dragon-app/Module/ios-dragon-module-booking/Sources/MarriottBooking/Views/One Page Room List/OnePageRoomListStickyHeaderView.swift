//
//  OnePageRoomListStickyHeaderView.swift
//  MarriottBooking
//

import SwiftUI
import CommonUI
import CommonData

struct OnePageRoomListStickyHeaderView: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var state
    @Environment(\.navControl) var navigation
    @Environment(\.dismiss) var dismiss
    @Environment(\.groupBookingEnvironment) private var groupBookingEnvironment
    @Bindable var filterModel: RoomListFilterModel
    @Binding var searchSheetType: SearchSheetType?

    let searchCriteria: SearchCriteria

    var body: some View {
        AppBar(
            title: state.currentProperty?.name ?? "",
            leading: .back {
                popOrDismiss(
                    dataStore: dataStore,
                    state: state,
                    navigation: navigation,
                    dismiss: dismiss
                )
            },
            bottom: groupBookingEnvironment.isActiveGroupBooking ? nil : AnyView(
                OnePageRoomListSearchView.FiltersView(
                    filterModel: filterModel,
                    searchSheetType: $searchSheetType,
                    searchCriteria: searchCriteria
                )
                .padding(.bottom, .space.large)
            ),
            isShowDivider: true
        )
        .background {
            Rectangle()
                .fill(.theme.background.content)
                .ignoresSafeArea(edges: .top)
        }
    }
}

#Preview {
    @Previewable @State var state = BookingState()
    @Previewable @State var dataStore = DataStore.mockStore()
    @Previewable @State var searchSheetType: SearchSheetType?

    OnePageRoomListStickyHeaderView(
        filterModel: .init(),
        searchSheetType: $searchSheetType,
        searchCriteria: SearchCriteria()
    )
    .previewLocale()
    .previewFontLoading()
    .environment(dataStore)
    .environment(state)
}
