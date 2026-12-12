//
//  CollapsibleHeaderModifier.swift
//  CommonUI
//
//  Created by Paul Kim on 1/15/25.
//

import SwiftUI

public enum CollapsibleHeader {
    @MainActor static let titleContentSpace = CoordinateSpace.named("TitleContentSpace")
    @MainActor static let pinnedContentSpace = CoordinateSpace.named("PinnedContentSpace")
    @MainActor static let safeAreaInsetSpace = CoordinateSpace.named("SafeAreaInsetSpace")
    
    public enum DisplayMode {
        case expanded
        case collapsed
    }
}

extension CollapsibleHeader {
    
    struct Layout<TitleContent: View, PinnedContent: View, ToolbarTrailingContent: View>: ViewModifier {
        @Environment(\.colorTheme) var theme: Theme
        @State var displayMode: DisplayMode = .collapsed
        @State var safeAreaInsetFrame: CGRect = .zero
        @State var titleViewFrame: CGRect = .zero
        
        @Binding var scrollOffset: CGFloat
        
        @ViewBuilder var titleContent: (Binding<CGFloat>, Binding<CollapsibleHeader.DisplayMode>) -> TitleContent
        @ViewBuilder var pinnedContent: () -> PinnedContent
        @ViewBuilder var toolbarTrailingContent: () -> ToolbarTrailingContent
        
        var navigationTitle: String

        var headerOffset: CGFloat {
            max(min(-scrollOffset, 0), -titleViewFrame.height)
        }
        
        var navigationTitleOpacity: Double {
            displayMode == .collapsed ? 1 : 0
        }
        
        init(
            navigationTitle: String,
            @ViewBuilder titleContent: @escaping (Binding<CGFloat>, Binding<CollapsibleHeader.DisplayMode>) -> TitleContent,
            @ViewBuilder pinnedContent: @escaping () -> PinnedContent,
            @ViewBuilder toolbarTrailingContent: @escaping () -> ToolbarTrailingContent
        ) {
            self.navigationTitle = navigationTitle
            self.titleContent = titleContent
            self.pinnedContent = pinnedContent
            self.toolbarTrailingContent = toolbarTrailingContent
            self._scrollOffset = .constant(0)
        }
        
//        @available(iOS, deprecated: 18)
        init(
            navigationTitle: String,
            scrollOffset: Binding<CGFloat>,
            @ViewBuilder titleContent: @escaping (Binding<CGFloat>, Binding<CollapsibleHeader.DisplayMode>) -> TitleContent,
            @ViewBuilder pinnedContent: @escaping () -> PinnedContent,
            @ViewBuilder toolbarTrailingContent: @escaping () -> ToolbarTrailingContent
        ) {
            self.navigationTitle = navigationTitle
            self.titleContent = titleContent
            self.pinnedContent = pinnedContent
            self.toolbarTrailingContent = toolbarTrailingContent
            self._scrollOffset = scrollOffset
        }
        
        func body(content: Content) -> some View {
            content
                .safeAreaInset(edge: .top) {
                    VStack(spacing: 0) {
                        titleContent($scrollOffset, $displayMode)
                            .coordinateSpace(name: CollapsibleHeader.titleContentSpace)
                            .padding(.top, with: .spaceLarge)
                            .onFrameChange(coordinateSpace: .local) { titleViewFrame = $0 }
                            
                        pinnedContent()
                            .coordinateSpace(name: CollapsibleHeader.pinnedContentSpace)
                    }
                    .coordinateSpace(name: CollapsibleHeader.safeAreaInsetSpace)
                    .offset(y: headerOffset)
                }
                .scrollIndicators(.never)
                .navigationBarTitleDisplayMode(.inline)
                .toolbarRole(.editor)
                .toolbar {
                    ToolbarItemGroup(placement: .topBarTrailing) {
                        toolbarTrailingContent()
                    }
                    
                    ToolbarItem(placement: .principal) {
                        Text(navigationTitle)
                            .textStyle(.subtitleMedium)
                            .opacity(navigationTitleOpacity)
                    }
                }
        }

    }
    
}

public extension View {
    
    // Still used by Trips View
//    @available(iOS, deprecated: 18)
    func collapsibleHeader<TitleContent: View, PinnedContent: View, ToolbarTrailingContent: View>(
        navigationTitle: String,
        scrollOffset: Binding<CGFloat>,
        @ViewBuilder titleContent: @escaping (Binding<CGFloat>, Binding<CollapsibleHeader.DisplayMode>) -> TitleContent,
        @ViewBuilder pinnedContent: @escaping () -> PinnedContent = { EmptyView() },
        @ViewBuilder toolbarTrailingContent: @escaping () -> ToolbarTrailingContent = { EmptyView() }
    ) -> some View {
        modifier(CollapsibleHeader.Layout(
            navigationTitle: navigationTitle,
            scrollOffset: scrollOffset,
            titleContent: titleContent,
            pinnedContent: pinnedContent,
            toolbarTrailingContent: toolbarTrailingContent
        ))
    }
    
}

//#Preview("With pinned content") {
//    
//    @Previewable @State var scrollOffset: CGFloat = 0
//    @Previewable @State var fontsLoaded = false
//    
//    NavigationStack {
//        if fontsLoaded {
//            ScrollView {
//                VStack {
//                    Text("Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus eu erat urna. Etiam consequat suscipit purus, ac ornare tortor rutrum ac. Nunc luctus magna vitae purus molestie, sit amet volutpat est sodales. Morbi in magna sed sapien fringilla consequat. Nunc id dictum nulla. Vestibulum magna elit, egestas eu lorem sed, finibus pharetra purus. Nulla pharetra consectetur augue, quis interdum quam rhoncus in. Sed laoreet viverra nisl id tristique. Nulla suscipit, urna sed laoreet placerat, felis eros elementum turpis, sit amet efficitur nibh ligula ac tellus. Proin in imperdiet felis, accumsan congue tortor. Vivamus mi enim, vulputate eget eleifend eu, dapibus at ligula. Aliquam pharetra condimentum sem, ac fringilla mauris tristique in. Quisque ac maximus nulla, a suscipit erat. Quisque turpis leo, gravida et sem ut, faucibus condimentum mauris.")
//                    
//                    Text("Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus eu erat urna. Etiam consequat suscipit purus, ac ornare tortor rutrum ac. Nunc luctus magna vitae purus molestie, sit amet volutpat est sodales. Morbi in magna sed sapien fringilla consequat. Nunc id dictum nulla. Vestibulum magna elit, egestas eu lorem sed, finibus pharetra purus. Nulla pharetra consectetur augue, quis interdum quam rhoncus in. Sed laoreet viverra nisl id tristique. Nulla suscipit, urna sed laoreet placerat, felis eros elementum turpis, sit amet efficitur nibh ligula ac tellus. Proin in imperdiet felis, accumsan congue tortor. Vivamus mi enim, vulputate eget eleifend eu, dapibus at ligula. Aliquam pharetra condimentum sem, ac fringilla mauris tristique in. Quisque ac maximus nulla, a suscipit erat. Quisque turpis leo, gravida et sem ut, faucibus condimentum mauris.")
//                }
//                .padding(.horizontal)
//            }
//                
//            .collapsibleHeader(
//                navigationTitle: "Title",
//                scrollOffset: $scrollOffset,
//                titleContent: { _, displayMode in
//                    Text("Title Content")
//                        .font(.title)
//                        .frame(maxWidth: .infinity)
//                        .padding()
//                        .background(.red)
//                },
//                pinnedContent: {
//                    Text("Pinned Content")
//                        .font(.headline)
//                        .frame(maxWidth: .infinity)
//                        .padding()
//                        .background(.blue)
//                },
//                toolbarTrailingContent: {
//                    Button("Button") { }
//                }
//            )
//        }
//    }
//    .task {
//        Font.registerMarriottFonts()
//        fontsLoaded = true
//    }
//    
//}
//
