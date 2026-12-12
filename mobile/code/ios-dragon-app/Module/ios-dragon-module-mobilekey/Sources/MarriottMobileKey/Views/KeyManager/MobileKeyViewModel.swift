//
//  MobileKeyViewModel.swift
//  CommonUI
//
//  Created by John Suarez on 11/10/25.
//

import Foundation
import CommonData
import CommonUI
import SwiftUI

@MainActor
@Observable
final class MobileKeyViewModel {
    
    // MARK: - Properties
    let brandLogo: Image
    var room: AssignedRoom
    let keyService: TripKeyService
    
    let hotelPhone: String = "18001231234"  // maybe from environment property data?
    
    // Screen State Properties
    var sheetContentHeight: CGFloat = 0.0
    var showRoomDirections: Bool = false
    var showWhereToUse: Bool = false
    var showHowKeyWorks: Bool = false
    var showUnlockScreen: Bool = false
    var showHowKeyWorksUnlock: Bool = false
    var showShareKeyScreen: Bool = false
    var showShareSheet: Bool = false
    var showShareError: Bool = false
    
    // Downloading state
    var isDownloading: Bool = false
    var downloadError: Error? = nil
    
    // Unlocking state
    var unlockingState: UnlockingMobileKeyCardState = .notConnected
    
    // MARK: - Initialization
    init(brandLogo: Image, room: AssignedRoom, keyService: TripKeyService) {
        self.brandLogo = brandLogo
        self.room = room
        self.keyService = keyService
    }
    
    func resetState() {
        sheetContentHeight = 0.0
        showRoomDirections = false
        showWhereToUse = false
        showHowKeyWorks = false
        showUnlockScreen = false
        showHowKeyWorksUnlock = false
        showShareKeyScreen = false
        showShareSheet = false
        showShareError = false
        isDownloading = false
        downloadError = nil
        unlockingState = .notConnected
    }
        
    var visibilityIcon: some View {
        room.isVisible ? Image.icon(.system(type: .visability_off), size: .medium, color: .alternate) : Image.icon(.system(type: .visability), size: .medium, color: .alternate)
    }
    
    var displayedRoomNumber: String {
        return room.isVisible ? room.number : "****"
    }
    
    var hotelPhoneNumber: URL? {
        var cleanPhone = hotelPhone.replacingOccurrences(of: " ", with: "")
        cleanPhone = cleanPhone.replacingOccurrences(of: ";", with: "")
        cleanPhone = cleanPhone.replacingOccurrences(of: "ext=", with: ";")
        let phoneUrlString = "tel://\(cleanPhone)"
        guard let phoneUrl = URL(string: phoneUrlString) else { return nil }
        return phoneUrl
    }
    
    func toggleRoomVisibility() {
        room.isVisible.toggle()
    }
    
    func initializeKeys() {
        // TBD
    }
    
    var downloadState: MobileKeyCardDownloadState {
        return keyService.issuedKey != nil ? .downloaded : isDownloading ? .downloading : .notDownloaded
    }
    
    var keyLocations: [String] {
        return keyService.issuedKey?.additionalAccess ?? []
    }
    
    func clearDownloadError() {
        downloadError = nil
    }
    
    func startDownloading() {
        isDownloading = true
        downloadError = nil
    }
    
    func stopDownloading() {
        isDownloading = false
    }
    
    var canShare: Bool {
        // temp
        return true
        //return keyService.issuedKey?.canShare == true
    }
    
    func startUnlock() -> Void {
        showUnlockScreen = true
    }
    
    func cancelUnlock() -> Void {
        resetState()
    }
    
    func showWhereToUseScreen() -> Void {
        showWhereToUse = true
    }
    
    func showHowKeyWorksScreen() -> Void {
        showHowKeyWorks = true
    }
    
    func showHowKeyWorksUnlockScreen() -> Void {
        showHowKeyWorksUnlock = true
    }
    
    func showRoomDirectionsScreen() -> Void {
        showRoomDirections = true
    }
    
    func startSharing() -> Void {
        showShareKeyScreen = true
    }
    
    func createSharedKey() -> Void {
        // TEMP CYCLING FOR UI
        if (!showShareError) {
            showShareError = true
            showShareSheet = false
        }
        else {
            showShareError = false
            showShareSheet = true
        }
    }
 
    /// TEMP FUNCTIONALITY FOR DEV/TESTING UI

    func cycleState() -> Void {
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
            }
            else {
                return .unlocking
            }
        case .unlocking:
            return .unlockingFailure(count: 1)
        case .unlockingFailure(let count):
            if count < 2 {
                return .unlockingFailure(count: 2)
            }
            else {
                return .success
            }
        case .success:
            return .notConnected
        }
    }
    
    
}
