//
//  File.swift
//  CommonUI
//
//  Created by Alan Downs on 3/31/25.
//

import SwiftUI

public extension ContainerValues {
    @Entry var isAdaptableSheetEnabled: Bool = true
}

private enum Constants {
    static var initialHeight: CGFloat { UIScreen.main.bounds.height * 0.1 }
    static var initialDetent: PresentationDetent { .height(initialHeight) }
    static var maxHeight: CGFloat { UIScreen.main.bounds.height * 0.85 }
}

/// Sheet modifier which sets detent to content size
struct AdaptableSheetModifier<SheetContent: View>: ViewModifier {
    @Binding var isPresented: Bool
    var onDismiss: (() -> Void)? = nil
    
    @ViewBuilder var sheetContent: () -> SheetContent
    
    func body(content: Content) -> some View {
        content
            .sheet(isPresented: $isPresented, onDismiss: onDismiss) {
                AdaptableSheetContentView(content: sheetContent)
            }
    }
}

struct AdaptableSheetContentView<Content: View>: View {
    @State var height: CGFloat = UIScreen.main.bounds.height * 0.5
    @ViewBuilder let content: Content
    
    var body: some View {
        ForEach(subviews: content) { subview in
            let isAdaptableSheetEnabled = subview.containerValues[keyPath: \.isAdaptableSheetEnabled]
            if isAdaptableSheetEnabled {
                subview
                    .frame(maxHeight: Constants.maxHeight)
                    .fixedSize(horizontal: false, vertical: true)
                    .ignoresSafeArea(edges: .bottom)
                    .onGeometryChange(for: CGFloat.self, of: \.size.height) { contentHeight in
                        height = contentHeight
                    }
                    .presentationDetents([.height(height)])
                    .styledSheet()
            } else {
                subview
                    .styledSheet()
            }
        }
    }
}

/// Sheet modifier which sets detent to content size for item-based presentation
struct AdaptableSheetItemModifier<Item: Identifiable, SheetContent: View>: ViewModifier {
    @Binding var item: Item?
    var onDismiss: (() -> Void)? = nil
    @ViewBuilder var sheetContent: (Item) -> SheetContent

    func body(content: Content) -> some View {
        content
            .sheet(
                item: $item,
                onDismiss: onDismiss
            ) { item in
                AdaptableSheetContentView(content: { sheetContent(item) })
            }
    }
}

public extension View {
    /// Sheet modifier which utilizes AdaptableSheetModifier; will present sheet sized accordingly to the content
    /// Content height is managed internally and used to set the detent height
    /// - Parameters:
    ///   - isPresented: Binding to show/hide sheet
    ///   - onDismiss: Dismiss action
    ///   - content: Sheet view content
    func sheetAdaptable<Content: View>(isPresented: Binding<Bool>, onDismiss: (() -> Void)? = nil, @ViewBuilder content: @escaping () -> Content) -> some View {
        self.modifier(AdaptableSheetModifier(isPresented: isPresented, onDismiss: onDismiss, sheetContent: content))
    }
    
    /// Sheet modifier which utilizes AdaptableSheetItemModifier; will present sheet sized accordingly to the content
    /// Content height is managed internally and used to set the detent height
    /// - Parameters:
    ///   - item: Binding to optional item to present
    ///   - animated: Whether sheet height changes with animation when its content size changes
    ///   - onDismiss: Dismiss action
    ///   - content: Sheet view content that receives the item
    func sheetAdaptable<Item: Identifiable, Content: View>(item: Binding<Item?>, onDismiss: (() -> Void)? = nil, @ViewBuilder content: @escaping (Item) -> Content) -> some View {
        self.modifier(AdaptableSheetItemModifier(item: item, onDismiss: onDismiss, sheetContent: content))
    }
}
