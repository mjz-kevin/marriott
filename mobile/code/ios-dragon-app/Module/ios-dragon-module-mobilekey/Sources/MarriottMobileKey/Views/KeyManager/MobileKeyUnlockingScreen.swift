////
////  MobileKeyUnlockingScreen.swift
////  MarriottShop
////
////  Created by John Suarez on 11/19/25.
////

import SwiftUI
import CommonUI
import OSLog

private let unlockLog = Logger(subsystem: "com.marriott.mobilekey", category: "Unlock")

struct MobileKeyUnlockingScreen: View {
    @Environment(\.hotelBrand) var brandColor
    @Environment(MobileKeyEnvironment.self) private var mobileKeyEnvironment

    let confirmationNumber: String
    let propertyCode: String
    let namespace: Namespace.ID
    let roomNumber: String?
    @Binding var roomVisible: Bool
    @Binding var showUnlockScreen: Bool
    let brandLogo: Image

    // Local state for unlocking
    @State private var unlockingState: UnlockingMobileKeyCardState = .notConnected
    @State private var showHowKeyWorksUnlock: Bool = false
    @State private var hotelPhone: String = "18001231234"  // TODO: Get from environment/property data

    @State private var count = 0
    
    var displayedRoomNumber: String {
        guard let roomNumber = roomNumber else { return "****" }
        return roomVisible ? roomNumber : "****"
    }

    var body: some View {
        ZStack {
            if ([.notConnected, .connecting].contains(unlockingState)) {
                MobileKeyUnlockRipple()
                    .padding(.bottom, 180)
            }

            VStack(alignment: .center, spacing: .space.large) {
                Button(
                    action: {
                        roomVisible.toggle()
                    },
                    label: {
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
                        .matchedGeometryEffect(id: "mobileKeyRoom", in: namespace, isSource: false)
                        .contentShape(Rectangle())
                    }
                )
                .buttonStyle(.plain)

                Button(
                    action: {
                        cycleState()
                    },
                    label: {
                        UnlockingMobileKeyCardView(
                            brandColor: brandColor ?? .marriottHotels,
                            unlockingState: unlockingState
                        )
                        .frame(height: 196)
                        .frame(maxWidth: .infinity)
                        .matchedGeometryEffect(id: "mobileKeyCard", in: namespace, isSource: false)
                    }
                )

                Spacer()

                UnlockingScreenFooter(
                    unlockingState: unlockingState,
                    hotelPhone: hotelPhone,
                    cancelAction: { cancelUnlock() },
                    showHowKeyWorks: $showHowKeyWorksUnlock
                )
            }
            .padding(.top, 130)
            .padding(.horizontal, .spaceRole.appMargin)
        }
        .sheet(isPresented: $showHowKeyWorksUnlock) {
            HowMobileKeyWorks()
                .presentationDragIndicator(.visible)
                .presentationCornerRadius(36.0)
                .background(.theme.background.content)
        }
        .task {
            // TODO: Start actual unlock process when this view appears
            do {
                let result = try await mobileKeyEnvironment.unlockNearestDoor(confirmationNumber: confirmationNumber, propertyCode: propertyCode)
                
                unlockLog.info("Unlock result: \(String(describing: result))")
                if result.success {
                    await MainActor.run {
                        self.unlockingState = .success
                    }
                    
                    try? await Task.sleep(for: .seconds(2))
                    self.showUnlockScreen = false
                } else {
                    self.count += 1
                    self.unlockingState = .unlockingFailure(count: count)
                }
            } catch {
                unlockLog.error("Error unlocking: \(error.localizedDescription)")
            }
            
        }
    }

    // MARK: - Helper Methods

    func cancelUnlock() {
        unlockingState = .notConnected
        showUnlockScreen = false
    }

    /// TEMP FUNCTIONALITY FOR DEV/TESTING UI
    func cycleState() {
        unlockingState = nextUnlockingState()
    }

    func nextUnlockingState() -> UnlockingMobileKeyCardState {
        switch unlockingState {
        case .notConnected:
            return .connecting
        case .connecting:
            return .connectingFailure(count: 1)
        case .connectingFailure(let count):
            if count < 2 {
                return .connectingFailure(count: 2)
            } else {
                return .unlocking
            }
        case .unlocking:
            return .unlockingFailure(count: 1)
        case .unlockingFailure(let count):
            if count < 2 {
                return .unlockingFailure(count: 2)
            } else {
                return .success
            }
        case .success:
            return .notConnected
        }
    }
}

public struct UnlockingScreenFooter : View {
    @Environment(\.openURL) var openURL

    let unlockingState: UnlockingMobileKeyCardState
    let hotelPhone: String
    let cancelAction: () -> Void
    @Binding var showHowKeyWorks: Bool

    var hotelPhoneNumber: URL? {
        var cleanPhone = hotelPhone.replacingOccurrences(of: " ", with: "")
        cleanPhone = cleanPhone.replacingOccurrences(of: ";", with: "")
        cleanPhone = cleanPhone.replacingOccurrences(of: "ext=", with: ";")
        let phoneUrlString = "tel://\(cleanPhone)"
        guard let phoneUrl = URL(string: phoneUrlString) else { return nil }
        return phoneUrl
    }

    public var body: some View {
        VStack(alignment: .center) {
            if let failCount = unlockingState.failureCount,
               failCount > 1 {
                Button(action: {
                    showHowKeyWorks = true
                }, label: {
                    HStack(space: .spaceSmall) {
                        Text(.MobileKey.howKeyWorksTitle)
                            .textStyle(.buttonSmall)
                            .fontWeight(.medium)
                        Image.icon(.system(type: .arrow_forward), size: .small)
                    }
                })
                .padding(.bottom, .space.demiXLarge)
                .buttonStyle(.plain)

                SecondaryButton(.MobileKey.unlockingScreenCallFrontDesk, action: {
                    if let phoneUrl = hotelPhoneNumber, UIApplication.shared.canOpenURL(phoneUrl) {
                        UIApplication.shared.open(phoneUrl)
                    } else {
                        unlockLog.warning("Unable to open phone URL: \(hotelPhone, privacy: .private)")
                        return
                    }
                })
                .padding(.bottom, .space.large)
            }

            if (![.unlocking, .success].contains(unlockingState)) {
                PrimaryButton(.MobileKey.cancel, action: {
                    cancelAction()
                })
            }
        }
    }
}


#Preview("Default (English)", traits: .english) {
    @Previewable @Namespace var namespace

    MobileKeyUnlockingScreen(
        confirmationNumber: "1234",
        propertyCode: "SFO",
        namespace: namespace,
        roomNumber: "1048",
        roomVisible: .constant(true),
        showUnlockScreen: .constant(true),
        brandLogo: .bonvoyLogo
    )
    .environment(\.hotelBrand, Color.HotelBrand.jwMarriott)
}

#Preview("Default (Chinese)", traits: .chinese) {
    @Previewable @Namespace var namespace

    MobileKeyUnlockingScreen(
        confirmationNumber: "1234",
        propertyCode: "SFO",
        namespace: namespace,
        roomNumber: "1048",
        roomVisible: .constant(true),
        showUnlockScreen: .constant(true),
        brandLogo: .bonvoyLogo
    )
    .environment(\.hotelBrand, Color.HotelBrand.jwMarriott)
}
