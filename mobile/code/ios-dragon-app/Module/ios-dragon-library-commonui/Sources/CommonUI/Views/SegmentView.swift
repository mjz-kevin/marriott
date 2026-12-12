//
//  SegmentView.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/11.
//  

import SwiftUI

public struct SegmentView: View {
    private enum Constants {
        static let iconSize: CGFloat = 20
    }

    let type: `Type`
    private let textStyle: ThemeStyle
    private let selectedTextStyle: ThemeStyle
    @Environment(\.isEnabled) var isEnabled
    @Namespace var segmentViewNamespace
    
    public init(
        type: Type,
        textStyle: ThemeStyle = .theme.text.alternate,
        selectedTextStyle: ThemeStyle = .theme.text.default
    ) {
        self.type = type
        self.textStyle = textStyle
        self.selectedTextStyle = selectedTextStyle
    }
    
    private var foregroundStyle: ThemeStyle {
        isEnabled ? selectedTextStyle : textStyle
    }
    
    public var body: some View {
        HStack(space: .spaceSmall) {
            switch type {
            case .styled(let icon, let text):
                styledView(icon: icon, text: text)
                    .padding(.bottom, with: .spaceDemiLarge)
                
            case .simple(let text):
                simpleView(text: text)
            }
        }
    }
    
    @ViewBuilder
    private func styledView(icon: Image, text: LocalizedStringResource) -> some View {
        HStack(space: .spaceSmall) {
            if isEnabled {
                icon
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(width: Constants.iconSize, height: Constants.iconSize)
                    .transition(.scale.combined(with: .opacity))
            }

            Text(text)
                .foregroundStyle(foregroundStyle)
                .lineLimit(1)
                .fixedSize(horizontal: true, vertical: false)
                .matchedGeometryEffect(
                    id: "Text",
                    in: segmentViewNamespace
                )
        }
        .fixedSize(horizontal: true, vertical: false)
    }
    
    @ViewBuilder
    private func simpleView(text: String) -> some View {
        Text(text)
            .foregroundStyle(foregroundStyle)
            .lineLimit(1)
            .fixedSize(horizontal: true, vertical: false)
            .matchedGeometryEffect(
                id: "Text",
                in: segmentViewNamespace
            )
    }
}

extension SegmentView {
    public enum `Type` {
        case styled(icon: Image, text: LocalizedStringResource)
        case simple(text: String)
    }
}

#Preview {
    SegmentView(
        type: .styled(
            icon: Image(systemName: "paperplane.circle.fill"),
            text: "Travelling Inspiration")
    )
    .disabled(false)
}
