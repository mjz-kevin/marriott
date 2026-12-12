//
//  StyledSheetModifier.swift
//  CommonUI
//
//  Created by Nobel on 2025/8/18.
//

import SwiftUI

private struct StyledSheetIndicatorBackgroundClearPreferenceKey: PreferenceKey {
    static let defaultValue: Bool = false
    static func reduce(value: inout Bool, nextValue: () -> Bool) {
        value = value || nextValue()
    }
}

public extension View {
    func styledSheetIndicatorBackgroundClear(_ isClear: Bool) -> some View {
        preference(key: StyledSheetIndicatorBackgroundClearPreferenceKey.self, value: isClear)
    }
}

struct StyledSheetModifier: ViewModifier {
    let indicatorStyle: ThemeStyle
    @State private var indicatorBackgroundClear: Bool = false
    
    func body(content: Content) -> some View {
        content
            .onPreferenceChange(StyledSheetIndicatorBackgroundClearPreferenceKey.self) { newValue in
                indicatorBackgroundClear = newValue
            }
            .presentationDragIndicator(.hidden)
            .presentationCornerRadius(.borderRadius.xLarge)
            .overlay(alignment: .top) {
                Capsule()
                    .frame(width: 42, height: 4)
                    .foregroundStyle(.theme.icon.alternate)
                    .frame(height: 12, alignment: .bottom)
                    .frame(maxWidth: .infinity)
                    .background(indicatorBackgroundClear ? .theme.background.clear : indicatorStyle)
            }
    }
}

extension View {
    public func styledSheet(indicatorStyle: ThemeStyle = .theme.background.content) -> some View {
        modifier(StyledSheetModifier(indicatorStyle: indicatorStyle))
    }
}

#Preview {
    @Previewable @State var isPresented = false
    Button("Toggle") {
        isPresented.toggle()
    }
    .sheet(isPresented: $isPresented) {
        ScrollView {
            Image(systemName: "arrow.up")
                .imageScale(.large)
                .symbolEffect(.wiggle.byLayer, options: .repeat(.continuous))
                .padding(.top, 32)
        }
        .styledSheet()
    }
}
