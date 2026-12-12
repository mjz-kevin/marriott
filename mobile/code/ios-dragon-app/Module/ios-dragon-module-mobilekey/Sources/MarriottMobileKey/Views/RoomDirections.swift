//
//  RoomDirections.swift
//  CommonUI
//
//  Created by John Suarez on 11/4/25.
//

import CommonUI
import SwiftUI

struct RoomDirections: View {
    @Environment(\.dismiss) var dismiss

    let roomNumber: String
    @Binding var roomVisible: Bool
    let directions: String
    @Binding var sheetContentHeight: CGFloat

    init(
        roomNumber: String,
        roomVisible: Binding<Bool>,
        directions: String,
        sheetContentHeight: Binding<CGFloat>
    ) {
        self.roomNumber = roomNumber
        self._roomVisible = roomVisible
        self.directions = directions
        self._sheetContentHeight = sheetContentHeight
    }

    var displayedRoomNumber: String {
        roomVisible ? roomNumber : "****"
    }

    var visibilityIcon: some View {
        roomVisible
            ? Image.icon(
                .system(type: .visability_off),
                size: .medium,
                color: .alternate
            )
            : Image.icon(
                .system(type: .visability),
                size: .medium,
                color: .alternate
            )
    }

    var body: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            HStack(spacing: 0) {
                Spacer()
                Button(
                    action: {
                        dismiss()
                    },
                    label: {
                        Image.icon(.system(type: .clear))
                            .foregroundStyle(.theme.icon.default)
                    }
                )
            }
            .padding(.top, .space.demiXLarge)

            Text(.MobileKey.roomDirectionsTitle)
                .textStyle(.titleSmall)
                .foregroundStyle(.theme.text.default)
                .padding(.top, .space.medium)
                .padding(.trailing, .space.xLarge)
                .accessibilityIdentifier("whereKeyWorksTitle")

            Button(action: {
                roomVisible.toggle()
            }) {
                HStack(alignment: .center) {
                    Text(
                        .MobileKey.roomNumber(roomNumber: displayedRoomNumber)
                    )
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                    .padding(.vertical, .space.large)
                    .accessibilityIdentifier("whereKeyWorksDescription")
                    Spacer()
                    visibilityIcon
                }
                .padding(.top, .space.large)
            }
            .buttonStyle(.plain)

            HorizontalDivider()

            Text(directions)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
                .padding(.top, .space.medium)
        }
        .fixedSize(horizontal: false, vertical: true)
        .padding([.horizontal, .bottom], .spaceRole.appMargin)
        .background(.theme.background.content)
    }
}

#Preview("Just View", traits: .english, .fixedLayout(width: 400, height: 400)) {
    RoomDirections(
        roomNumber: "100",
        roomVisible: .constant(true),
        directions: "Test Directions",
        sheetContentHeight: .constant(200)
    )
    .previewLocale()
}

#Preview("With Sheet", traits: .english) {
    @Previewable @State var showSheet: Bool = true
    @Previewable @State var sheetContentHeight: CGFloat = 0.0
    @Previewable @State var roomVisible: Bool = true

    NavigationStack {
        ZStack {
            Text("Dummy Text")
        }
        .sheetAdaptable(isPresented: $showSheet) {
            RoomDirections(
                roomNumber: "100",
                roomVisible: $roomVisible,
                directions: "Test Directions",
                sheetContentHeight: $sheetContentHeight
            )
        }
    }

}
