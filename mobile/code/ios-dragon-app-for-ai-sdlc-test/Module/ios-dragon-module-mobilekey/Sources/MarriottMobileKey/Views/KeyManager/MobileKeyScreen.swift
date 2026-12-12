//
//  MobileKeyScreen.swift
//  CommonUI
//
//  Created by John Suarez on 11/5/25.
//

import CommonUI
import SwiftUI

public struct MobileKeyScreen: View {
    @Environment(\.dismiss) var dismiss
    @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment

    @Namespace private var animationNamespace

    let confirmationNumber: String
    let propertyCode: String
    let brandLogo: Image
    let directions: String?  // Nil if no directions available

    // UI State variables (moved from MobileKeyViewModel)
    @State private var sheetContentHeight: CGFloat = 0.0
    @State private var showRoomDirections: Bool = false
    @State private var showWhereToUse: Bool = false
    @State private var showHowKeyWorks: Bool = false
    @State private var showUnlockScreen: Bool = false
    @State private var showShareKeyScreen: Bool = false
    @State private var roomVisible: Bool = false

    // Key data fetched asynchronously from MobileKeyEnvironment in .task
    @State private var keys: [MobileKey] = []
    @State private var roomNumber: String? = nil          // from keys.first.roomNumber
    @State private var keyLocations: [String] = []        // from keys.first.additionalAccess
    @State private var canShare: Bool = false             // from keys.first.sharedKeyInfo?.canShare
    @State private var downloadState: MobileKeyCardDownloadState = .notDownloaded  // derived from keys
    @State private var isDownloading: Bool = false        // set during download operations

    // Computed properties for conditional UI display
    private var hasDirections: Bool {
        guard let directions = directions else { return false }
        return !directions.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
    }

    private var hasKeyLocations: Bool {
        return !keyLocations.isEmpty
    }

    public init(
        confirmationNumber: String,
        propertyCode: String,
        brandLogo: Image = .bonvoyLogo,
        directions: String? = nil
    ) {
        self.confirmationNumber = confirmationNumber
        self.propertyCode = propertyCode
        self.brandLogo = brandLogo
        self.directions = directions
    }

    @ViewBuilder
    var primaryCta: some View {
        PrimaryButton(.MobileKey.mobileKeyShareYourKey) {
            showShareKeyScreen = true
        }
    }

    public var body: some View {
        ZStack {
            VStack(alignment: .leading, spacing: .space.large) {
                MobileKeyScreenContent(
                    confirmationNumber: confirmationNumber,
                    propertyCode: propertyCode,
                    namespace: animationNamespace,
                    roomNumber: roomNumber,
                    roomVisible: $roomVisible,
                    showUnlockScreen: $showUnlockScreen,
                    showRoomDirections: $showRoomDirections,
                    showWhereToUse: $showWhereToUse,
                    showHowKeyWorks: $showHowKeyWorks,
                    keyLocations: keyLocations,
                    keys: keys,
                    brandLogo: brandLogo,
                    downloadState: downloadState,
                    isDownloading: isDownloading,
                    hasDirections: hasDirections,
                    hasKeyLocations: hasKeyLocations
                )
                .background(.theme.background.content)
                .scaffold(
                    largeTitle: String(localized: .MobileKey.mobileKeyScreenTitle)
                )
                
                .safeAreaInset(edge: .bottom) {
                    if (canShare && !showUnlockScreen) {
                        primaryCta
                            .padding(.top, .space.large)
                            .safeAreaPadding(.horizontal, .spaceRole.appMargin)
                            .background(.theme.background.content)
                    }
                }
                .background(.theme.background.base)
            }
            .blur(radius: showUnlockScreen ? 8 : 0)
            .allowsHitTesting(!showUnlockScreen)

            if (showUnlockScreen) {
                MobileKeyUnlockingScreen(
                    confirmationNumber: confirmationNumber,
                    propertyCode: propertyCode,
                    namespace: animationNamespace,
                    roomNumber: roomNumber,
                    roomVisible: $roomVisible,
                    showUnlockScreen: $showUnlockScreen,
                    brandLogo: brandLogo
                )
            }
        }
        .sheetAdaptable(isPresented: $showRoomDirections) {
            // Only show sheet if we have directions
            if let directions = directions, !directions.isEmpty {
                RoomDirections(
                    roomNumber: roomNumber ?? "",
                    roomVisible: $roomVisible,
                    directions: directions,
                    sheetContentHeight: $sheetContentHeight
                )
            }
        }
        .sheetAdaptable(isPresented: $showWhereToUse) {
            // Only show sheet if we have key locations
            if !keyLocations.isEmpty {
                WhereMobileKeyWorks(
                    workingLocations: keyLocations,
                    sheetContentHeight: $sheetContentHeight
                )
            }
        }
        .sheet(isPresented: $showHowKeyWorks) {
            HowMobileKeyWorks()
                .presentationDragIndicator(.visible)
                .presentationCornerRadius(36.0)
                .background(.theme.background.content)
        }
        .snackbarContainer()
        .animation(.default, value: showUnlockScreen)
        .task {
            // Fetch keys from environment
            keys = await mobileKeyEnvironment.findKeys(
                confirmationNumber: confirmationNumber,
                propertyCode: propertyCode
            )

            // Extract room number and other key data from the first key
            if let firstKey = keys.first {
                roomNumber = firstKey.roomNumber
                keyLocations = firstKey.additionalAccess
                canShare = firstKey.sharedKeyInfo?.canShare ?? false
                downloadState = .downloaded // Key exists means it's downloaded
            } else {
                downloadState = isDownloading ? .downloading : .notDownloaded
            }
        }
    }
}

struct MobileKeyScreenContent: View {
    @Environment(\.snackbar) var snackbar
    @Environment(\.hotelBrand) var brandColor
    @Environment(\.colorTheme) var colorTheme
    @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment

    let confirmationNumber: String
    let propertyCode: String
    let namespace: Namespace.ID

    // Passed from parent
    let roomNumber: String?
    @Binding var roomVisible: Bool
    @Binding var showUnlockScreen: Bool
    @Binding var showRoomDirections: Bool
    @Binding var showWhereToUse: Bool
    @Binding var showHowKeyWorks: Bool
    let keyLocations: [String]
    let keys: [MobileKey]
    let brandLogo: Image
    let downloadState: MobileKeyCardDownloadState
    let isDownloading: Bool
    let hasDirections: Bool
    let hasKeyLocations: Bool

    var displayedRoomNumber: String {
        guard let roomNumber = roomNumber else { return "****" }
        return roomVisible ? roomNumber : "****"
    }

    @ViewBuilder
    var roomNumberCard: some View {
        HStack(alignment: .center, spacing: 0) {
            Text(
                .MobileKey.roomNumber(roomNumber: displayedRoomNumber)
            )
            .textStyle(.subtitleMedium)
            .fontWeight(.medium)
            .padding(.vertical, .space.large)

            Spacer()

            roomVisible ? Image.icon(.system(type: .visability_off), size: .medium, color: .alternate) : Image.icon(.system(type: .visability), size: .medium, color: .alternate)
        }
        .padding(.horizontal, .space.large)
        .background(
            .theme.background.base,
            in: RoundedRectangle(cornerRadius: 6)
        )
        .border(
            color: colorTheme.borderColor.cardBorderDefault.colorValue,
            borderStyle: .borderStyleSolid,
            borderWidth: .borderWidthThin,
            borderRadius: .borderRadiusSmall
        )
        .matchedGeometryEffect(id: "mobileKeyRoom", in: namespace)
        .contentShape(Rectangle())
        .opacity(showUnlockScreen ? 0 : 1.0)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            VStack(alignment: .center, spacing: .space.large) {
                Button(
                    action: { roomVisible.toggle() },
                    label: {
                        roomNumberCard
                    }
                )
                .buttonStyle(.plain)

                Button(
                    action: {
                        withAnimation {
                            showUnlockScreen = true
                        }
                    },
                    label: {
                        MobileKeyCardView(
                            brandImage: brandLogo,
                            brandColor: brandColor ?? .marriottHotels,
                            downloadState: downloadState
                        )
                        .frame(height: 196)
                        .frame(maxWidth: .infinity)
                        .matchedGeometryEffect(id: "mobileKeyCard", in: namespace)
                    }
                )

                // Only show room directions button if directions are available
                if hasDirections {
                    Button(
                        action: {
                            showRoomDirections = true
                        },
                        label: {
                            StandardCard(cardType: .type2) {
                                HStack(spacing: .space.large) {
                                    Image.icon(
                                        .hospitality(type: .room_ready),
                                        size: .medium
                                    )
                                    .foregroundColor(brandColor?.category(.brandIcon))
                                    Text(.MobileKey.roomDirectionsTitle)
                                        .textStyle(.subtitleMedium)
                                        .fontWeight(.medium)
                                        .padding(.vertical, .space.large)
                                    Spacer()
                                }
                                .padding(.horizontal, .space.large)
                            }
                        }
                    )
                    .buttonStyle(.plain)
                    .padding(.vertical, .space.medium)
                }
            }
            .padding(.horizontal, .spaceRole.appMargin)

            VStack(alignment: .center, spacing: .space.medium) {
                // Only show "Where to Use" button if key locations are available
                if hasKeyLocations {
                    Button(action: {
                        showWhereToUse = true
                    }) {
                        LinkListItem(
                            type: .large,
                            headline: .MobileKey.whereToUseKey,
                            showNavLink: true
                        )
                    }
                }
                Button(action: {
                    showHowKeyWorks = true
                }) {
                    LinkListItem(
                        type: .large,
                        headline: .MobileKey.howKeyWorksTitle,
                        showNavLink: true,
                        noDivider: true  // Always last item, no divider
                    )
                }
            }
            .padding(.top, .space.medium)
            .padding(.bottom, .space.xLarge)
            .padding(.horizontal, .space.xLarge)
            .background(.theme.background.base)
        }
        .background(.theme.background.content)
        .onChange(of: isDownloading) {
            if isDownloading == true {
                snackbar.dismissAll()
                snackbar.show(
                    message: String(
                        localized: .MobileKey.mobileKeyDownloadError
                    ),
                    style: .error,
                    actions: [
                        .dismiss
                    ]
                )
            }
        }
    }
}

#Preview("With Directions (English)", traits: .english) {
    MobileKeyScreen(
        confirmationNumber: "1234",
        propertyCode: "SFO",
        brandLogo: .bonvoyLogo,
        directions: "Head left from lobby, then a right at the fountain."
    )
    .environment(\.hotelBrand, Color.HotelBrand.jwMarriott)
    .environment(MobileKeyEnvironment.mock(
        isBluetoothEnabled: true,
        bluetoothAuthorized: true,
        hasPasscode: false,
        has2FA: false
    ))
}

#Preview("Without Directions (English)", traits: .english) {
    MobileKeyScreen(
        confirmationNumber: "1234",
        propertyCode: "SFO",
        brandLogo: .bonvoyLogo,
        directions: nil
    )
    .environment(\.hotelBrand, Color.HotelBrand.jwMarriott)
    .environment(MobileKeyEnvironment.mock(
        isBluetoothEnabled: true,
        bluetoothAuthorized: true,
        hasPasscode: false,
        has2FA: false
    ))
}

#Preview("Default (Chinese)", traits: .chinese) {
    MobileKeyScreen(
        confirmationNumber: "1234",
        propertyCode: "SFO",
        brandLogo: .bonvoyLogo,
        directions: "Head left from lobby, then a right at the fountain."
    )
    .environment(\.hotelBrand, Color.HotelBrand.jwMarriott)
    .environment(MobileKeyEnvironment.mock(
        isBluetoothEnabled: true,
        bluetoothAuthorized: true,
        hasPasscode: false,
        has2FA: false
    ))
}
