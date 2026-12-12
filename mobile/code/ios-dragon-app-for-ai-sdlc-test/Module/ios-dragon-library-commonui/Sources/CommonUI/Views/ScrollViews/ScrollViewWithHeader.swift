//
//  NavScrollViewWithHeader.swift
//  CommonUI
//
//  Created by Bain Kennedy on 12/16/24.
//

import SwiftUI

public struct NavScrollViewWithHeader<Header: View, StickyHeader: View, Content: View>: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    
    var titleString: String? = nil
    let header: Header
    let stickyHeader: StickyHeader
    let content: Content
    
    @Namespace private var animation
    
    @State private var scrollOffset: CGFloat = 0.0
    @State private var headerHeight: CGFloat = 0.0
    
    
    public init(_ navigationTitle: String? = nil, header: Header = EmptyView(), @ViewBuilder stickyHeader: () -> StickyHeader = { EmptyView() }, @ViewBuilder content: () -> Content) {
        self.titleString = navigationTitle
        self.header = header
        self.stickyHeader = stickyHeader()
        self.content = content()
    }
    
    
    @ViewBuilder
    var navigationHeader: some View {
        if let titleString {
            VStack {
                if largeTitleVisible {
                    Text(titleString)
                        .textStyle(.titleSmall)
                        .opacity(largeTitleVisible ? 1.0 : 0.0)
                        .matchedGeometryEffect(id: "navigationTitle", in: animation)
                }
                
                header
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .safeAreaPadding(.horizontal)
            
            .padding(.bottom)
            .background(colorTheme.backgroundColor.contentBackground.colorValue)
            .offset(y: min(-scrollOffset, 0))
        }
    }
    
    public var body: some View {
        GeometryReader { geo in
            ZStack(alignment: .topLeading) {
                
                ScrollView {
                    LazyVStack(alignment: .leading, pinnedViews: .sectionHeaders) {
                        Section {
                            content
                        } header: {
                            stickyHeader
                        }
                    }
                    .frame(maxWidth: .infinity)
                    .safeAreaPadding(.horizontal)
                    .safeAreaPadding(.top, headerHeight)
                    .scrollViewOffset(forCoordinateSpace: "ScrollView")
                    .background(colorTheme.backgroundColor.contentBackground.colorValue)
                }
                .scrollIndicators(.hidden)
                .coordinateSpace(name: "ScrollView")

                navigationHeader
                    .calcViewHeight($headerHeight)
                
            }
            .toolbar {
                ToolbarItem(placement: .navigation) {
                    Button {
                        dismiss()
                    } label: {
                        Image(icon: .system(type: .arrow_back))
                    }
                    .tint(colorTheme.textColor.defaultText.colorValue)
                }
                
                ToolbarItemGroup(placement: .principal) {
                    if !largeTitleVisible {
                        Text(titleString ?? "")
                            .textStyle(.subtitleMedium)
                            .transition(.move(edge: .bottom))
                            .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                            .transition(.move(edge: .bottom))
                        
                    }
                }
            }
            .onPreferenceChange(ViewOffsetKey.self) { newOffset in
                Task {
                    await MainActor.run {
                        self.scrollOffset = newOffset
                    }
                }
            }
            .navigationBarTitleDisplayMode(.inline)
            .background(colorTheme.backgroundColor.baseBackground.colorValue)
        }
    }
    
    
    var largeTitleVisible: Bool {
        scrollOffset < 44.0
    }
}




struct CalculateHeightModifier: ViewModifier {
    @Binding var calculatedHeight: CGFloat
    
    func body(content: Content) -> some View {
        content
            .background {
                GeometryReader { proxy in
                    Color.clear
                        .task {
                            calculatedHeight = proxy.size.height
                        }
                }
            }
            .fixedSize(horizontal: false, vertical: true)
    }
}



public extension View {
    func calcViewHeight(_ binding: Binding<CGFloat>) -> some View {
        self.modifier(CalculateHeightModifier(calculatedHeight: binding))
    }
    
    func scrollViewOffset(forCoordinateSpace space: String = "ScrollView") -> some View {
        background {
            GeometryReader { proxy in
                Color.clear.preference(key: ViewOffsetKey.self,
                                       value: -proxy.frame(in: .named(space)).origin.y)
            }
        }
    }
}


struct ViewOffsetKey: PreferenceKey {
    nonisolated(unsafe) static var defaultValue: CGFloat = 0

    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) {
        value += nextValue()
    }
}






#Preview {
    @Previewable @State var fontsLoaded = false
    NavigationStack {
        if fontsLoaded {
            NavScrollViewWithHeader("Navigation Title", stickyHeader: {
                Text("Sticky Sample Header")
                    .padding(.vertical)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .foregroundStyle(.white)
                    .background(Color.red)
                
            }) {
                ForEach(0..<100) { index in
                    Text("Row \(index)")
                    
                }
            }
        }
    }
    .task {
        Font.registerMarriottFonts()
        fontsLoaded = true
    }
}
