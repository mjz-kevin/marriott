//
//  BackNavigation.swift
//  MarriottBooking
//

import SwiftUI
import CommonData
import CommonUI

@MainActor
func popOrDismiss(
    dataStore: DataStore,
    state: BookingState,
    navigation: BonvoyNavigationControl,
    dismiss: DismissAction
) {
    let willExitBooking = navigation.pathCount - 1 <= (state.bookingFlowStartDepth ?? 0)
    if willExitBooking {
        dataStore.resetStore()
        state.reset()
    }
    if navigation.canPop {
        navigation.pop()
    } else {
        dismiss()
    }
}
