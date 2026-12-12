//
//  OnePageStickyRoomCoordinator.swift
//  MarriottBooking
//

import Observation
import SwiftUI

@MainActor
@Observable
final class OnePageStickyRoomCoordinator {
    enum Constants {
        static let revealDistance: CGFloat = 80
        static let collapsedCardTopInset: CGFloat = 16
        static let stickyHeaderHeight: CGFloat = 112
        static let boundaryEpsilon: CGFloat = 0.5
        static let animationDuration: TimeInterval = 0.3
    }

    private(set) var activeRoomType: String?
    private(set) var pageHeaderBottomY: CGFloat = 0
    private(set) var currentScrollOffsetY: CGFloat = 0

    // A navigation cover does not invalidate the room list geometry. Keeping
    // this frame valid preserves the sticky presentation when navigating back.
    private var hasPageHeaderFrame = false
    private var isCollapseSuppressed = false
    private var expandedRoomTypes: Set<String> = []
    private var roomFrames: [String: OnePageRoomCardFrames] = [:]

    func updatePageHeader(frame: CGRect) {
        pageHeaderBottomY = frame.maxY
        hasPageHeaderFrame = true
        updateActiveRoom()
    }

    func updateScrollOffset(_ offsetY: CGFloat) {
        currentScrollOffsetY = offsetY
    }

    func updateExpandedRoomTypes(_ roomTypes: Set<String>) {
        expandedRoomTypes = roomTypes
        updateActiveRoom()
    }

    func updateRoomFrames(_ frames: [String: OnePageRoomCardFrames]) {
        roomFrames = frames
        updateActiveRoom()
    }

    func beginStickyCollapse() {
        isCollapseSuppressed = true
        activeRoomType = nil
    }

    func endStickyCollapse() {
        isCollapseSuppressed = false
        updateActiveRoom()
    }

    func targetScrollOffset(for roomType: String) -> CGFloat? {
        guard let cardTopY = roomFrames[roomType]?.cardFrame?.minY else {
            return nil
        }

        let targetGlobalY = pageHeaderBottomY + Constants.collapsedCardTopInset
        return max(0, currentScrollOffsetY + cardTopY - targetGlobalY)
    }

    func reset() {
        activeRoomType = nil
        expandedRoomTypes.removeAll()
        roomFrames.removeAll()
        isCollapseSuppressed = false
    }

    private func updateActiveRoom() {
        guard hasPageHeaderFrame,
              !isCollapseSuppressed
        else {
            activeRoomType = nil
            return
        }

        let revealBoundary =
            pageHeaderBottomY
            + Constants.revealDistance
            + Constants.boundaryEpsilon
        let stickyBottomBoundary =
            pageHeaderBottomY
            + Constants.stickyHeaderHeight
            + Constants.boundaryEpsilon

        activeRoomType = expandedRoomTypes
            .compactMap { roomType -> (roomType: String, buttonMinY: CGFloat)? in
                guard let frames = roomFrames[roomType],
                      let collapseButtonFrame = frames.collapseButtonFrame,
                      let rateListBottomFrame = frames.rateListBottomFrame,
                      collapseButtonFrame.minY <= revealBoundary,
                      rateListBottomFrame.maxY > stickyBottomBoundary
                else {
                    return nil
                }

                return (roomType, collapseButtonFrame.minY)
            }
            .min { $0.buttonMinY < $1.buttonMinY }?
            .roomType
    }
}
