//
//  DefaultTitleView.swift
//  CommonUI
//
//  Created by Paul Kim on 2/10/25.
//

import SwiftUI

extension CollapsibleHeader {
    
    struct DefaultTitleView<TrailingContent: View>: View {
        @Environment(\.colorTheme) var theme: Theme
        
        @State var titleTextFrame: CGRect = .zero
        @State var overlineTextFrame: CGRect = .zero
        @State var expandedTitleViewFrame: CGRect = .zero
        
        @Binding var scrollOffset: CGFloat
        @Binding var displayMode: CollapsibleHeader.DisplayMode
        
        @ViewBuilder var trailingContent: () -> TrailingContent
        
        var overline: String?
        var title: String
        
        var navigationTitle: String { overline ?? title }
        
        var navigationTitleIsVisible: Bool {
            if overline != nil {
                return !overlineTextIsVisible
            } else {
                return !titleTextIsVisible
            }
        }
        
        var overlineTextIsVisible: Bool {
            scrollOffset < overlineTextFrame.maxY
        }
        
        var titleTextIsVisible: Bool {
            scrollOffset < titleTextFrame.maxY
        }
        
        init(
            overline: String? = nil,
            title: String,
            scrollOffset: Binding<CGFloat>,
            displayMode: Binding<CollapsibleHeader.DisplayMode>,
            @ViewBuilder trailingContent: @escaping () -> TrailingContent = { EmptyView() }
        ) {
            self.overline = overline
            self.title = title
            self._scrollOffset = scrollOffset
            self._displayMode = displayMode
            self.trailingContent = trailingContent
        }
        
        var body: some View {
            VStack(alignment: .leading, spacing: SpaceToken.spaceMedium.size) {
                if let overline {
                    Text(overline)
                        .textCase(.uppercase)
                        .textStyle(.overline)
                        .foregroundStyle(theme.textColor.alternateText.colorValue)
                        .onFrameChange(coordinateSpace: CollapsibleHeader.titleContentSpace) { overlineTextFrame = $0 }
                        .accessibilityIdentifier("headerOverlineText")
                }
                
                HStack {
                    Text(title)
                        .textStyle(.titleSmall)
                        .foregroundStyle(theme.textColor.defaultText.colorValue)
                        .onFrameChange(coordinateSpace: CollapsibleHeader.titleContentSpace) { titleTextFrame = $0 }
                        .accessibilityIdentifier("headerDefaulText")
                    
                    Spacer()
                    
                    HStack {
                        trailingContent()
                    }
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .onChange(of: navigationTitleIsVisible) { _, isVisible in
                displayMode = isVisible ? .collapsed : .expanded
            }
        }
    }
    
}

public extension View {
   
    // TODO: handle buttons
    /// Trips is using this...
//    @available(iOS, deprecated: 18)
    func collapsibleHeaderSimple(overline: String? = nil, title: String, scrollOffset: Binding<CGFloat>) -> some View {
        collapsibleHeader(navigationTitle: overline ?? title, scrollOffset: scrollOffset) {
            CollapsibleHeader.DefaultTitleView(overline: overline, title: title, scrollOffset: $0, displayMode: $1)
                .padding(.horizontal, with: .spaceXLarge)
                .padding(.vertical, with: .spaceLarge)
        }
    }
    
}



#Preview("Default Large Header View", traits: .english) {
    Group {
            CollapsibleHeader.DefaultTitleView(
                overline: "Overline",
                title: "Title",
                scrollOffset: .constant(0),
                displayMode: .constant(.expanded),
                trailingContent: {
                    Button("Button") {
                        
                    }
                }
            )
    }
    .border(.black)
}



/// The below previews were commented out to avoid deprecation warnings, if they need to be used uncomment them.
/// 
//#Preview("With overline", traits: .english) {
//    @Previewable @State var fontsLoaded = false
//    @Previewable @State var scrollOffset: CGFloat = 0
//    
//    NavigationStack {
//        ScrollView {
//            VStack {
//                Text("Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus eu erat urna. Etiam consequat suscipit purus, ac ornare tortor rutrum ac. Nunc luctus magna vitae purus molestie, sit amet volutpat est sodales. Morbi in magna sed sapien fringilla consequat. Nunc id dictum nulla. Vestibulum magna elit, egestas eu lorem sed, finibus pharetra purus. Nulla pharetra consectetur augue, quis interdum quam rhoncus in. Sed laoreet viverra nisl id tristique. Nulla suscipit, urna sed laoreet placerat, felis eros elementum turpis, sit amet efficitur nibh ligula ac tellus. Proin in imperdiet felis, accumsan congue tortor. Vivamus mi enim, vulputate eget eleifend eu, dapibus at ligula. Aliquam pharetra condimentum sem, ac fringilla mauris tristique in. Quisque ac maximus nulla, a suscipit erat. Quisque turpis leo, gravida et sem ut, faucibus condimentum mauris.")
//                
//                Text("Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus eu erat urna. Etiam consequat suscipit purus, ac ornare tortor rutrum ac. Nunc luctus magna vitae purus molestie, sit amet volutpat est sodales. Morbi in magna sed sapien fringilla consequat. Nunc id dictum nulla. Vestibulum magna elit, egestas eu lorem sed, finibus pharetra purus. Nulla pharetra consectetur augue, quis interdum quam rhoncus in. Sed laoreet viverra nisl id tristique. Nulla suscipit, urna sed laoreet placerat, felis eros elementum turpis, sit amet efficitur nibh ligula ac tellus. Proin in imperdiet felis, accumsan congue tortor. Vivamus mi enim, vulputate eget eleifend eu, dapibus at ligula. Aliquam pharetra condimentum sem, ac fringilla mauris tristique in. Quisque ac maximus nulla, a suscipit erat. Quisque turpis leo, gravida et sem ut, faucibus condimentum mauris.")
//            }
//            .padding(.horizontal)
//        }
//        .onScrollOffsetChange { scrollOffset = $0 }
//        .collapsibleHeaderSimple(overline: "Overline", title: "Title", scrollOffset: $scrollOffset)
//    }
//}
//
//#Preview("Without overline", traits: .english) {
//    @Previewable @State var fontsLoaded = false
//    @Previewable @State var scrollOffset: CGFloat = 0
//    
//    NavigationStack {
//        ScrollView {
//            VStack {
//                Text("Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus eu erat urna. Etiam consequat suscipit purus, ac ornare tortor rutrum ac. Nunc luctus magna vitae purus molestie, sit amet volutpat est sodales. Morbi in magna sed sapien fringilla consequat. Nunc id dictum nulla. Vestibulum magna elit, egestas eu lorem sed, finibus pharetra purus. Nulla pharetra consectetur augue, quis interdum quam rhoncus in. Sed laoreet viverra nisl id tristique. Nulla suscipit, urna sed laoreet placerat, felis eros elementum turpis, sit amet efficitur nibh ligula ac tellus. Proin in imperdiet felis, accumsan congue tortor. Vivamus mi enim, vulputate eget eleifend eu, dapibus at ligula. Aliquam pharetra condimentum sem, ac fringilla mauris tristique in. Quisque ac maximus nulla, a suscipit erat. Quisque turpis leo, gravida et sem ut, faucibus condimentum mauris.")
//                
//                Text("Lorem ipsum dolor sit amet, consectetur adipiscing elit. Vivamus eu erat urna. Etiam consequat suscipit purus, ac ornare tortor rutrum ac. Nunc luctus magna vitae purus molestie, sit amet volutpat est sodales. Morbi in magna sed sapien fringilla consequat. Nunc id dictum nulla. Vestibulum magna elit, egestas eu lorem sed, finibus pharetra purus. Nulla pharetra consectetur augue, quis interdum quam rhoncus in. Sed laoreet viverra nisl id tristique. Nulla suscipit, urna sed laoreet placerat, felis eros elementum turpis, sit amet efficitur nibh ligula ac tellus. Proin in imperdiet felis, accumsan congue tortor. Vivamus mi enim, vulputate eget eleifend eu, dapibus at ligula. Aliquam pharetra condimentum sem, ac fringilla mauris tristique in. Quisque ac maximus nulla, a suscipit erat. Quisque turpis leo, gravida et sem ut, faucibus condimentum mauris.")
//            }
//            .padding(.horizontal)
//        }
//        .onScrollOffsetChange { scrollOffset = $0 }
//        .collapsibleHeaderSimple(title: "Title", scrollOffset: $scrollOffset)
//    }
//}
