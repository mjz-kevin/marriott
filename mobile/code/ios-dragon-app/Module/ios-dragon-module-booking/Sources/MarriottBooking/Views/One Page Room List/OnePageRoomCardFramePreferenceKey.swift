//
//  OnePageRoomCardFramePreferenceKey.swift
//  MarriottBooking
//

import SwiftUI

struct OnePageRoomCardFrames: Equatable {
    var cardFrame: CGRect?
    var collapseButtonFrame: CGRect?
    var rateListBottomFrame: CGRect?

    mutating func merge(_ other: Self) {
        cardFrame = other.cardFrame ?? cardFrame
        collapseButtonFrame = other.collapseButtonFrame ?? collapseButtonFrame
        rateListBottomFrame = other.rateListBottomFrame ?? rateListBottomFrame
    }
}

struct OnePageRoomCardFramePreferenceKey: PreferenceKey {
    static let defaultValue: [String: OnePageRoomCardFrames] = [:]

    static func reduce(
        value: inout [String: OnePageRoomCardFrames],
        nextValue: () -> [String: OnePageRoomCardFrames]
    ) {
        for (roomType, newFrames) in nextValue() {
            value[roomType, default: OnePageRoomCardFrames()].merge(newFrames)
        }
    }
}

private enum OnePageRoomCardFrameElement {
    case card
    case collapseButton
    case rateListBottom

    func frames(for frame: CGRect) -> OnePageRoomCardFrames {
        switch self {
        case .card:
            OnePageRoomCardFrames(cardFrame: frame)
        case .collapseButton:
            OnePageRoomCardFrames(collapseButtonFrame: frame)
        case .rateListBottom:
            OnePageRoomCardFrames(rateListBottomFrame: frame)
        }
    }
}

private struct OnePageRoomCardFrameModifier: ViewModifier {
    let roomType: String
    let element: OnePageRoomCardFrameElement

    func body(content: Content) -> some View {
        content.background {
            GeometryReader { geometry in
                Color.clear.preference(
                    key: OnePageRoomCardFramePreferenceKey.self,
                    value: [
                        roomType: element.frames(
                            for: geometry.frame(in: .global)
                        )
                    ]
                )
            }
        }
    }
}

extension View {
    func reportOnePageRoomCardFrame(roomType: String) -> some View {
        modifier(OnePageRoomCardFrameModifier(
            roomType: roomType,
            element: .card
        ))
    }

    func reportOnePageRoomCollapseButtonFrame(roomType: String) -> some View {
        modifier(OnePageRoomCardFrameModifier(
            roomType: roomType,
            element: .collapseButton
        ))
    }

    func reportOnePageRateListBottomFrame(roomType: String) -> some View {
        modifier(OnePageRoomCardFrameModifier(
            roomType: roomType,
            element: .rateListBottom
        ))
    }
}
