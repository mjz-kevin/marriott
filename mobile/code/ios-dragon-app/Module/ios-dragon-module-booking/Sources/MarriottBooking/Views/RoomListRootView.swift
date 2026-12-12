//
//  RoomListRootView.swift
//  MarriottBooking
//

import CommonData
import CommonUI
import SwiftUI

struct RoomListRootView: View {
    @Environment(\.featureFlags) private var featureFlags
    let searchCriteria: SearchCriteria

    var body: some View {
        if featureFlags.mRTOnePageRLM {
            OnePageRoomListView(searchCriteria: searchCriteria)
        } else {
            RoomListView(searchCriteria: searchCriteria)
        }
    }
}
