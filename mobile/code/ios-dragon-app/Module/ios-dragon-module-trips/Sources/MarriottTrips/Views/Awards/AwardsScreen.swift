//
//  AwardsScreen.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/13/2025.
//

import SwiftUI
import CommonUI
import Common
import CommonData

struct AwardsScreen: View {

    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(Trip.self) private var trip: Trip
    @Environment(\.dismiss) private var dismiss
    @Environment(\.navControl) private var navControl
    @Environment(\.snackbar) private var snackbar

    private var isFromNotificationScreen = false
    private var isFromBooking = false
    @State private var scrollOffset: CGFloat = 0
    @State private var selectedAwards: Set<String> = []
    @State private var showInfoSheet = false

    init(isFromNotificationScreen: Bool = false, isFromBooking: Bool = false) {
        self.isFromNotificationScreen = isFromNotificationScreen
        self.isFromBooking = isFromBooking
    }

    private var layout: Trip.AwardsScreenLayout {
        trip.awardsScreenLayout
    }

    private var hasEditChanges: Bool {
        selectedAwards != layout.previouslyRequestedRoomIds
    }

    var body: some View {
        ScrollView {
            currentRoomSection
            upgradeOptionsSection
        }
        .background(.theme.background.base)
        .onScrollOffsetChange { scrollOffset = $0 }
        .scaffold(largeTitle: String(localized: layout.headerTitle))
        .footerButton(
            layout.footerButtonTitle,
            action: submitRequest
        )
        .sheetAdaptable(isPresented: $showInfoSheet) {
            NightlyUpgradeAwardsInfoSheet()
        }
        .loadTask(id: trip.id) {
            try? await dataStore.send(
                action: .updateTrip(trip, segments: [.awards, .room], force: false),
                requestId: "AwardsScreen-\(trip.id)"
            )
            selectedAwards = layout.previouslyRequestedRoomIds
        }
    }
    
    // MARK: - Current Room Section
    
    var currentRoomSection: some View {
        GroupBox(layout.currentRoomSectionTitle) {
            YourRoomCard()
                .shadow(type: .shadow04)
        }
        .groupBoxStyle(.boxShadow)
    }

    // MARK: - Upgrade Options Section
    
    var upgradeOptionsSection: some View {
        GroupBox {
            VStack(spacing: .space.demiXLarge) {
                ForEach(trip.awards.options) { award in
                    AwardOptionCard(
                        isSelected: selectionBinding(for: award.id),
                        option: award
                    )
                }
            }
        } label: {
            VStack(alignment: .leading, spacing: .space.medium) {
                Text(layout.sectionTitle)
                    .textStyle(.subtitleLarge)
                    .foregroundStyle(.theme.text.default)

                Button {
                    showInfoSheet.toggle()
                } label: {
                    HStack {
                        Text(layout.upgradeOptionsInfoLabel)
                            .textStyle(.bodyExtraSmall)
                            .foregroundStyle(.theme.text.default)
                    }
                }
                .buttonStyle(.scale)
            }
        }
        .groupBoxStyle(.boxShadow)
    }

    // MARK: - Helpers

    private func selectionBinding(for id: String) -> Binding<Bool> {
        Binding(
            get: { selectedAwards.contains(id) },
            set: { isSelected in
                if isSelected {
                    selectedAwards.insert(id)
                } else {
                    selectedAwards.remove(id)
                }
            }
        )
    }

    private func submitRequest() async {
        guard !selectedAwards.isEmpty && hasEditChanges else {
            snackbar.show(
                message: String(localized: layout.submissionValidationMessage),
                style: .error,
                actions: [.dismiss]
            )
            return
        }

        let roomTypes = Array(selectedAwards)

        do {
            if layout.mode == .edit {
                try await dataStore.send(
                    action: .updateAwardRequest(trip, roomTypes: roomTypes),
                    requestId: "AwardsScreen - updateAwardRequest \(trip.confirmationNumber)"
                )
            } else {
                try await dataStore.send(
                    action: .createAwardRequest(trip, roomTypes: roomTypes),
                    requestId: "AwardsScreen - createAwardRequest \(trip.confirmationNumber)"
                )
            }

            Task {
                await refreshAwardStatus()
            }

            snackbar.show(
                message: String(localized: layout.submitSuccessMessage),
                style: .standard,
                actions: [.dismiss]
            )

            if isFromNotificationScreen || isFromBooking {
                navControl.pop()
            } else {
                navControl.push(TripDestination.notifications(isFromAward: true))
            }
        } catch {
            snackbar.show(
                message: String(localized: layout.submitErrorMessage),
                style: .error,
                actions: [.dismiss]
            )
        }
    }

    private func refreshAwardStatus() async {
        try? await dataStore.send(
            action: .updateTrip(trip, segments: [.awards], force: true),
            requestId: "AwardsScreen - refresh after request \(trip.confirmationNumber)"
        )
    }
}

fileprivate struct YourRoomCard: View {

    @Environment(Trip.self) var trip
    @Environment(\.viewFetcher) private var viewFetcher
    @Environment(\.navControl) private var navControl

    var roomName: String {
        trip.room.name ?? ""
    }

    var body: some View {
        Button {
            navControl.push(ExternalDestination.roomDetailsView(
                productId: trip.room.productId,
                roomName: trip.room.name,
                roomDescription: trip.room.description,
                property: trip.property
            ))
        } label: {
            VStack(spacing: 0) {
                HeroCarousel(sources: trip.room.images)
                    .aspectRatio(311/132, contentMode: .fit)

                HStack(spacing: .space.medium) {
                    Text(roomName)
                        .textStyle(.subtitleSmall)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    Image.icon(.system(type: .arrow_right))
                }
                .padding(.spaceRole.cardMarginDefault)
            }
        }
        .buttonStyle(.plain)
        .background(.theme.background.card)
        .cornerRadius(.borderRadius.large)
    }
}

fileprivate struct AwardOptionCard: View {

    @Environment(Trip.self) var trip
    @Environment(\.viewFetcher) private var viewFetcher
    @Environment(\.navControl) private var navControl

    @Binding var isSelected: Bool

    var option: AwardOption

    var body: some View {
        VStack(spacing: 0) {
            HeroCarousel(sources: option.images)
                .aspectRatio(311/132, contentMode: .fit)
            HStack(spacing: .space.medium) {
                
                HStack(spacing: .space.medium) {
                    Checkbox(isChecked: $isSelected)

                    VStack(alignment: .leading, spacing: .space.small) {
                        if let name = option.name {
                            Text(name)
                                .textStyle(.subtitleSmall)
                                .frame(maxWidth: .infinity, alignment: .leading)
                        }
                    }
                }
                .contentShape(Rectangle())
                .onTapGesture {
                    withAnimation {
                        isSelected.toggle()
                    }
                }

                Button {
                    navControl.push(ExternalDestination.awardRoomDetailsView(option: option, property: trip.property))
                } label: {
                    Image.icon(.system(type: .arrow_right))
                }
                .buttonStyle(.scale)
            }
            .padding(.spaceRole.cardMarginDefault)
        }
        .background(.theme.background.card)
        .cornerRadius(.borderRadius.large)
    }
}

// MARK: - Preview

#Preview {
    NavigationStack {
        AwardsScreen()
    }
    .environment(DataStore.mockStore())
    .trip(TripBuilder.preArrival)
    .previewLocale(Locale.current.identifier, showControl: true)
    .snackbarContainer()
}
