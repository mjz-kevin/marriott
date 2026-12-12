//
//  TripDetailByConfirmationNumberView.swift
//  Common
//
//  Created by mhou516 on 2026/2/24.
//

import SwiftUI
import CommonUI

struct TripDetailByConfirmationNumberView: View {

    let confirmationNumber: String

    @Environment(DataStore.self) private var dataStore
    @Environment(\.dismiss) private var dismiss

    @State private var trip: Trip?
    @State private var isLoading = true
    @State private var loadError: Error?

    var body: some View {
        Group {
            if let trip {
                TripContainerView(trip: trip, rootDestination: .details)
            } else {
                skeletonView
            }
        }
        .hideBonvoyTabBar()
        .navigationBarBackButtonHidden()
        .oneTimeTask {
            await fetchTrip()
        }
    }

    // MARK: - Skeleton Loading

    private var skeletonView: some View {
        ZStack(alignment: .top) {
            Color.theme.solidOverlay.solid
                .opacity(0.85)
                .frame(height: 240)
                .frame(maxWidth: .infinity)
                .ignoresSafeArea(edges: .top)

            VStack(spacing: 0) {
                VStack(spacing: .space.large) {
                    SkeletonText(size: .custom(height: 24), length: .half, alignment: .center)
                    SkeletonText(size: .large, length: .threeQuarters, alignment: .center)
                }
                .padding(.top, .space.xLarge)
                .padding(.horizontal, .space.xLarge)

                Spacer().frame(height: 40)

                VStack(spacing: .space.demiXLarge) {
                    skeletonCard {
                        SkeletonText(size: .large, length: .half)
                        SkeletonText(size: .medium, length: .full)
                        SkeletonText(size: .medium, length: .threeQuarters)
                    }

                    skeletonCard {
                        SkeletonText(size: .large, length: .half)
                        SkeletonText(size: .medium, length: .full)
                        SkeletonText(size: .medium, length: .threeQuarters)
                        SkeletonText(size: .medium, length: .half)
                    }

                    skeletonCard {
                        SkeletonText(size: .large, length: .quarter)
                        SkeletonImage()
                            .frame(height: 160)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                }
                .padding(.horizontal, .spaceRole.appMargin)
                .padding(.top, .space.xLarge)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)
                .background(.theme.background.base)
                .clipShape(UnevenRoundedRectangle(
                    cornerRadii: .init(topLeading: 32, bottomLeading: 0, bottomTrailing: 0, topTrailing: 32),
                    style: .circular
                ))
            }

            HStack {
                Button { dismiss() } label: {
                    Image.icon(.system(type: .arrow_back), size: .medium, color: .defaultInverse)
                        .padding(11)
                        .frame(width: 46, height: 46)
                        .background(Color.theme.solidOverlay.blur)
                        .cornerRadius(8)
                }
                Spacer()
            }
            .padding(.horizontal, .spaceRole.appMargin)
        }
        .background(.theme.background.base)
    }

    private func skeletonCard<Content: View>(@ViewBuilder content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: .space.demiLarge) {
            content()
        }
        .padding(.space.large)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(.theme.background.content)
        .clipShape(RoundedRectangle(cornerRadius: 12))
    }

    // MARK: - Data

    private func fetchTrip() async {
        isLoading = true
        loadError = nil
        do {
            let fetched = try await dataStore.processNewBookingEvent(
                confirmationNumber: confirmationNumber
            )
            self.trip = fetched
            dataStore.refreshCurrentTripsInBackground()
        } catch {
            self.loadError = error
        }
        isLoading = false
    }
}
