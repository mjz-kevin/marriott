//
//  TabTitleView.swift
//  CommonUI
//
//  Created by Paul Kim on 2/10/25.
//

import SwiftUI

public protocol NavigationTabItem: Hashable, Identifiable {
    var title: LocalizedStringResource { get }
    var label: LocalizedStringResource? { get }
}

// o-navigation-tab
public struct NavigationTabView<Tab: NavigationTabItem>: View {
    
    @Environment(\.colorTheme) var theme: Theme
    
    @Binding var selectedTab: Tab
    var tabs: [Tab]
    
    public init(selectedTab: Binding<Tab>, tabs: [Tab]) {
        self._selectedTab = selectedTab
        self.tabs = tabs
    }
    
    public init(selectedTab: Binding<Tab>) where Tab: CaseIterable, Tab.AllCases == Array<Tab> {
        self._selectedTab = selectedTab
        self.tabs = Tab.allCases
    }
    
    public var body: some View {
        VStack(spacing: 0) {
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: SpaceToken.demiXLarge.size) {
                    ForEach(tabs) { tab in
                        NavigationTabItemView(
                            item: tab,
                            isSelected: selectedTab == tab,
                            action: {
                                selectedTab = tab
                            }
                        )
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("\(tab)Segment")
                    }
                }
//                .padding(.horizontal, with: .spaceXLarge)
            }
            .scrollBounceBehavior(.basedOnSize, axes: .horizontal)
            
//            Divider()
//                .frame(height: 1)
//                .foregroundStyle(theme.uiElementsColor.divider.colorValue)
        }
    }
    
    struct NavigationTabItemView: View {
        
        @Environment(\.colorTheme) var theme: Theme
        
        var item: Tab
        var isSelected: Bool
        var action: () -> Void
        
        var nameColor: Color {
            isSelected ? theme.textColor.defaultText.colorValue : theme.textColor.alternateText.colorValue
        }
        
        var body: some View {
            VStack(alignment: .leading, spacing: SpaceToken.spaceMedium.size) {
                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(item.title)
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(nameColor)
                        .accessibilityIdentifier("\(item)Title")
                    if let label = item.label {
                        Text(label)
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(theme.textColor.alternateText.colorValue)
                    }
                }
                .frame(minHeight: 34, alignment: .top)
                
                HalfCapsule()
                    .frame(maxWidth: .infinity, maxHeight: 3)
                    .foregroundStyle(theme.iconColor.iconDecorative.colorValue)
                    .opacity(isSelected ? 1 : 0)
                    .accessibilityIdentifier("\(isSelected ? "isSelected" : "")")
            }
            .padding(.top, .space.large)
            .onTapGesture {
                action()
            }
        }
        
        struct HalfCapsule: View {
            var body: some View {
                GeometryReader { geometry in
                    Capsule()
                        .frame(width: geometry.size.width, height: geometry.size.height * 2)
                        .offset(y: geometry.size.height / 2)
                        .frame(height: geometry.size.height)
                        .clipped()
                }
            }
        }
    }
    
}

extension View {
    
    func collapsibleHeaderTab<Tab: NavigationTabItem>(
        title: String,
        scrollOffset: Binding<CGFloat>,
        selectedTab: Binding<Tab>,
        tabs: [Tab]
    ) -> some View {
        collapsibleHeader(
            navigationTitle: title,
            scrollOffset: scrollOffset,
            titleContent: {
                CollapsibleHeader.DefaultTitleView(title: title, scrollOffset: $0, displayMode: $1)
                    .padding(.bottom, with: .spaceMedium)
                    .padding(.horizontal, with: .spaceXLarge)
                    .padding(.top, with: .spaceLarge)
            },
            pinnedContent: {
                NavigationTabView(selectedTab: selectedTab, tabs: tabs)
                    .padding(.top, with: .spaceLarge)
//                    .padding(.horizontal, with: .spaceXLarge)
//                    .contentMargins(.horizontal, SpaceToken.spaceXLarge.size, for: .scrollContent)
                    .background(.white) // TODO: ??
//                    .border(width: 1, edges: [.bottom], color: .gray)
//                Divider()
//                    .frame(height: 1)
//                    .foregroundStyle(theme.uiElementsColor.divider.colorValue)

            },
            toolbarTrailingContent: {
                EmptyView()
            }
        )
    }
    
    func collapsibleHeaderTab<Tab: NavigationTabItem>(
        title: String,
        scrollOffset: Binding<CGFloat>,
        selectedTab: Binding<Tab>
    ) -> some View where Tab: CaseIterable, Tab.AllCases == Array<Tab> {
        collapsibleHeaderTab(title: title, scrollOffset: scrollOffset, selectedTab: selectedTab, tabs: Tab.allCases)
    }
}


//#if DEBUG
//enum PreviewTab: NavigationTabItem, CaseIterable {
//    var id: Self { self }
//    
//    case tabA
//    case tabB
//    case tabC
//    case tabD
//    
//    var title: LocalizedStringResource {
//        switch self {
//        case .tabA: return "Tab Name"
//        case .tabB: return "Tab Name"
//        case .tabC: return "Tab Name"
//        case .tabD: return "Tab Name"
//        }
//    }
//    
//    var label: LocalizedStringResource? {
//        switch self {
//        case .tabA: return "Label"
//        case .tabB: return "Label"
//        case .tabC: return "Label"
//        case .tabD: return "Label"
//        }
//    }
//}
//#endif
//
//
//#Preview("Tab Header View") {
//
//    @Previewable @State var scrollOffset: CGFloat = 0
//    @Previewable @State var selectedTab = PreviewTab.tabA
//    
//    NavigationStack {
//        ScrollView {
//            VStack {
//                Text("Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus eu erat urna. Etiam consequat suscipit purus, ac ornare tortor rutrum ac. Nunc luctus magna vitae purus molestie, sit amet volutpat est sodales. Morbi in magna sed sapien fringilla consequat. Nunc id dictum nulla. Vestibulum magna elit, egestas eu lorem sed, finibus pharetra purus. Nulla pharetra consectetur augue, quis interdum quam rhoncus in. Sed laoreet viverra nisl id tristique. Nulla suscipit, urna sed laoreet placerat, felis eros elementum turpis, sit amet efficitur nibh ligula ac tellus. Proin in imperdiet felis, accumsan congue tortor. Vivamus mi enim, vulputate eget eleifend eu, dapibus at ligula. Aliquam pharetra condimentum sem, ac fringilla mauris tristique in. Quisque ac maximus nulla, a suscipit erat. Quisque turpis leo, gravida et sem ut, faucibus condimentum mauris.")
//                
//                Text("Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus eu erat urna. Etiam consequat suscipit purus, ac ornare tortor rutrum ac. Nunc luctus magna vitae purus molestie, sit amet volutpat est sodales. Morbi in magna sed sapien fringilla consequat. Nunc id dictum nulla. Vestibulum magna elit, egestas eu lorem sed, finibus pharetra purus. Nulla pharetra consectetur augue, quis interdum quam rhoncus in. Sed laoreet viverra nisl id tristique. Nulla suscipit, urna sed laoreet placerat, felis eros elementum turpis, sit amet efficitur nibh ligula ac tellus. Proin in imperdiet felis, accumsan congue tortor. Vivamus mi enim, vulputate eget eleifend eu, dapibus at ligula. Aliquam pharetra condimentum sem, ac fringilla mauris tristique in. Quisque ac maximus nulla, a suscipit erat. Quisque turpis leo, gravida et sem ut, faucibus condimentum mauris.")
//            }
////            .padding(.horizontal)
//        }
//        .onScrollOffsetChange { scrollOffset = $0 }
//        .collapsibleHeaderTab(title: "Title", scrollOffset: $scrollOffset, selectedTab: $selectedTab)
//        .toolbar {
//            ToolbarItemGroup(placement: .topBarLeading) {
//                Image(systemName: "arrow.left")
//                    .padding(.leading, 12)
//            }
//        }
//    }
////    .contentMargins(.horizontal, SpaceToken.spaceXLarge.size, for: .scrollContent)
//    .contentMargins(.horizontal, SpaceToken.spaceXLarge.size, for: .automatic)
//    .safeAreaPadding(.horizontal, 32)
//    .previewLocale()
//
//}
//
//#Preview("Navigation Tab View") {
//
//    @Previewable @State var selectedTab = PreviewTab.tabA
//    
//    NavigationTabView(selectedTab: $selectedTab, tabs: PreviewTab.allCases)
//        .border(.black)
//        .previewLocale()
//    
//}
