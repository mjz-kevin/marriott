//
//  Carousel.swift
//  CommonUI
//
//  Created by Paul Kim on 8/12/25.
//

import SwiftUI

/// m-carousel
/// https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=18810-3298&m=dev
///
@available(*, deprecated, message: "Please use Carousel/AdaptiveCarousel instead")
public struct LegacyCarousel<Data: RandomAccessCollection, ID: Hashable, Content: View>: View where Data.Index == Int {
    
    private let data: Data
    let id: KeyPath<Data.Element, ID>
    let content: (Data.Element) -> Content
    let scrollBehavior: CarouselScrollBehavior
    
    @State private var scrollPosition = ScrollPosition(idType: String.self)
    @State private var pendingJumpTarget: String?
    
    private var items: [Item] {
        let itemsResult: [Item]
        switch scrollBehavior {
        case .looping:
            // If scrollBehavior is set to looping, phantom items are added to the bounds,
            // which are duplicates of the first last items placed at opposite ends.
            let realItems = data
                .map { Item(element: $0, itemID: $0[keyPath: id]) }
            let phantomItems = [data.first, data.last]
                .compactMap { $0 }
                .map { Item(element: $0, itemID: $0[keyPath: id], isPhantom: true) }
            
            guard let firstPhantomItem = phantomItems.first,
                  let lastPhantomItem = phantomItems.last else { 
                itemsResult = realItems
                return itemsResult
            }
            itemsResult = [lastPhantomItem] + realItems + [firstPhantomItem]
        case .finite:
            itemsResult = data.map { Item(element: $0, itemID: $0[keyPath: id]) }
        }
        return itemsResult
    }
    
    private struct Item: Identifiable {
        let id: String
        let element: Data.Element
        let isPhantom: Bool
        
        init(element: Data.Element, itemID: ID, isPhantom: Bool = false) {
            self.element = element
            self.isPhantom = isPhantom
            self.id = itemID.hashValue.description + (isPhantom ? "-phantom" : "")
        }
    }
    
    private var currentItem: Item? {
        guard let currentID = scrollPosition.viewID(type: String.self) else { return nil }
        return items.first(where: { $0.id == currentID })
    }
    
    private var currentIndex: Int {
        guard let item = currentItem,
              let virtualIndex = items.firstIndex(where: { $0.id == item.id }) else { return 0 }
   
        switch scrollBehavior {
        case .looping:
            let count = data.count
            guard count > 0 else { return 0 }
            return (virtualIndex - 1 + count) % count
        case .finite:
            return virtualIndex
        }
    }
    
    // MARK: Initializer
    
    public init(
        _ data: Data,
        id: KeyPath<Data.Element, ID>,
        scrollBehavior: CarouselScrollBehavior = .looping,
        @ViewBuilder content: @escaping (Data.Element) -> Content
    ) {
        self.data = data
        self.id = id
        self.scrollBehavior = data.count <= 1 ? .finite : scrollBehavior
        self.content = content
    }
    
    // MARK: View Body
    
    public var body: some View {
        // TabView had some quirks when wrapping
        // Use GeometryReader to get viewport size once and pass to children
        GeometryReader { geometry in
            ScrollView(.horizontal, showsIndicators: false) {
                LazyHStack(spacing: 0) {
                    ForEach(items) { virtualItem in
                        content(virtualItem.element)
                            .frame(width: geometry.size.width, height: geometry.size.height)
                            .clipped()
                            .id(virtualItem.id)
                    }
                }
                .scrollTargetLayout()
            }
            .scrollTargetBehavior(.viewAligned)
            .scrollPosition($scrollPosition)
            .scrollDisabled(items.count <= 1)
            .task {
                setInitialScrollPosition()
            }
            .onChange(of: scrollPosition) { _, newPosition in
                checkForPhantomItem(newPosition: newPosition)
            }
            .onScrollPhaseChange { oldPhase, newPhase in
                if newPhase == .idle, let target = pendingJumpTarget {
                    withAnimation(nil) {
                        scrollPosition.scrollTo(id: target, anchor: .center)
                    }
                    pendingJumpTarget = nil
                }
            }
            .preference(
                key: CarouselStatePreferenceKey.self,
                value: CarouselState(count: data.count, index: currentIndex)
            )
            .carouselIndicators(.dots)
            .accessibilityElement(children: .contain)
            .accessibilityIdentifier("carousel")
        }
    }
    
    private func setInitialScrollPosition() {
        // Only set if position is not already initialized
        guard scrollPosition.viewID(type: String.self) == nil else { return }
        
        switch scrollBehavior {
        case .looping:
            if let firstRealItem = items.first(where: { !$0.isPhantom }) {
                scrollPosition.scrollTo(id: firstRealItem.id, anchor: .center)
            }
        case .finite:
            if let firstItem = items.first {
                scrollPosition.scrollTo(id: firstItem.id, anchor: .center)
            }
        }
    }
    
    private func checkForPhantomItem(newPosition: ScrollPosition) {
        guard scrollBehavior == .looping,
              let currentItem,
              currentItem.isPhantom,
              pendingJumpTarget == nil else { return }
        
        let items = items
        
        // Phantom at start (index 0) -> jump to last real item
        // Phantom at end -> jump to first real item
        let targetItem = (items.first?.id == currentItem.id)
            ? items.dropLast().last(where: { !$0.isPhantom })
            : items.first(where: { !$0.isPhantom })
        
        pendingJumpTarget = targetItem?.id
    }
}

// MARK: - Convenience Initializer for Identifiable

extension LegacyCarousel where ID == Data.Element.ID, Data.Element: Identifiable {
    public init(
        _ data: Data,
        scrollBehavior: CarouselScrollBehavior = .looping,
        @ViewBuilder content: @escaping (Data.Element) -> Content
    ) {
        self.init(data, id: \.id, scrollBehavior: scrollBehavior, content: content)
    }
}

// MARK: - Convenience Initializer for Hashable

extension LegacyCarousel where ID == Data.Element, Data.Element: Hashable {
    public init(
        _ data: Data,
        scrollBehavior: CarouselScrollBehavior = .looping,
        @ViewBuilder content: @escaping (Data.Element) -> Content
    ) {
        self.init(data, id: \.self, scrollBehavior: scrollBehavior, content: content)
    }
}

public enum CarouselScrollBehavior {
    case looping
    case finite
}

public enum CarouselIndicatorStyle {
    case dots
    case number
    case none
}

// MARK: Carousel Indicator Environment Keys

@MainActor
struct CarouselIndicatorStyleEnvironmentKey: @preconcurrency EnvironmentKey {
    static let defaultValue: CarouselIndicatorStyle? = nil
}

struct CarouselIndicatorsDisabledKey: EnvironmentKey {
    static let defaultValue: Bool = false
}

extension EnvironmentValues {
    var carouselIndicatorStyle: CarouselIndicatorStyle? {
        get { self[CarouselIndicatorStyleEnvironmentKey.self] }
        set { self[CarouselIndicatorStyleEnvironmentKey.self] = newValue }
    }
    public var carouselIndicatorsDisabled: Bool {
        get { self[CarouselIndicatorsDisabledKey.self] }
        set { self[CarouselIndicatorsDisabledKey.self] = newValue }
    }
}

// MARK: Carousel Indicator Preference Keys

@MainActor
public struct CarouselStatePreferenceKey: @preconcurrency PreferenceKey {
    public static var defaultValue: CarouselState? = nil
    public static func reduce(value: inout CarouselState?, nextValue: () -> CarouselState?) {
        value = nextValue() ?? value
    }
}

// Data the carousel exposes upward
public struct CarouselState: Equatable {
    public let count: Int
    public let index: Int
}

/// Preference for the carousel index after scrolling has settled (idle, phantom correction complete).
@MainActor
public struct CarouselSettledStatePreferenceKey: @preconcurrency PreferenceKey {
    public static var defaultValue: CarouselState? = nil
    public static func reduce(value: inout CarouselState?, nextValue: () -> CarouselState?) {
        value = nextValue() ?? value
    }
}

// MARK: Carousel Indicator View Modifier

struct CarouselIndicatorsModifier: ViewModifier {
    @Environment(\.carouselIndicatorsDisabled) private var indicatorsDisabled
    let style: CarouselIndicatorStyle
    let alignment: Alignment?
    let padding: EdgeInsets?
    
    var defaultPadding: EdgeInsets {
        .init(
            top: .spaceRole.cardMarginDefault,
            leading: .spaceRole.cardMarginDefault,
            bottom: .spaceRole.cardMarginDefault,
            trailing: .spaceRole.cardMarginDefault
        )
    }
    
    var defaultAlignment: Alignment {
        switch style {
        case .dots: .bottom
        case .number: .bottomTrailing
        case .none: .bottom
        }
    }
    
    @ViewBuilder
    func indicatorOverlay(state: CarouselState) -> some View {
        Group {
            switch style {
            case .dots:
                CarouselDotsIndicator(count: state.count, selection: state.index)
            case .number:
                CarouselNumberIndicator(count: state.count, selection: state.index)
            case .none:
                EmptyView()
            }
        }
    }

    func body(content: Content) -> some View {
        // If indicators are disabled by a parent, don't render
        if indicatorsDisabled {
            content
        } else {
            content
                // Suppress all inner indicators
                .environment(\.carouselIndicatorsDisabled, true)
                .overlayPreferenceValue(CarouselStatePreferenceKey.self, alignment: alignment ?? defaultAlignment) { state in
                    if let state {
                        indicatorOverlay(state: state)
                            .allowsHitTesting(false)
                            .padding(padding ?? defaultPadding)
                    }
                }
        }
    }
}

extension View {
    public func carouselIndicators(_ style: CarouselIndicatorStyle, alignment: Alignment? = nil, padding: EdgeInsets? = nil) -> some View {
        modifier(CarouselIndicatorsModifier(style: style, alignment: alignment, padding: padding))
    }
}

// MARK: Preview

#Preview {
    
    let items = [
        (title: "Item 1", subtitle: "First carousel item", color: Color.blue),
        (title: "Item 2", subtitle: "Second carousel item", color: .green),
        (title: "Item 3", subtitle: "Third carousel item", color: .orange),
        (title: "Item 4", subtitle: "Fourth carousel item", color: .purple),
    ]
    
    let urls = [
        "https://picsum.photos/seed/medium/900/600",
        "https://picsum.photos/seed/small/600/400",
        "https://picsum.photos/seed/large/1600/900"
    ]

    let cardView = { (item: (String, String, Color)) -> AnyView in
        AnyView(
            ZStack {
                RoundedRectangle(cornerRadius: .borderRadius.large)
                    .fill(item.2.opacity(0.3))
                
                VStack(spacing: .space.medium) {
                    Text(item.0)
                        .textStyle(.titleSmall)
                    Text(item.1)
                        .textStyle(.bodyMedium)
                }
            }
        )
    }
    
    ScrollView {
        Section("Looping w/ Dot Indicator") {
            LegacyCarousel(items, id: \.0, scrollBehavior: .looping) { item in
                cardView(item)
            }
            .aspectRatio(3, contentMode: .fit)
            .border(.red)
        }
//        .sectionStyle(.boxShadow)
        
        GroupBox("Looping w/ Dot Indicator") {
            LegacyCarousel(items, id: \.0) { item in
                cardView(item)
            }
            .aspectRatio(3, contentMode: .fit)
        }
        
        GroupBox("Finite w/ Number Indicator") {
            LegacyCarousel(items, id: \.0, scrollBehavior: .finite) { item in
                cardView(item)
            }
            .carouselIndicators(.number, padding: EdgeInsets(top: 0, leading: 0, bottom: 20, trailing: 0))
            .aspectRatio(3, contentMode: .fit)
        }
        
        GroupBox("Single Item") {
            LegacyCarousel([items.first!], id: \.0) { item in
                cardView(item)
            }
            .aspectRatio(3, contentMode: .fit)
        }
        
        GroupBox("Async Images") {
            LegacyCarousel(urls) { url in
                AsyncImageView(url: url)
            }
            .aspectRatio(2, contentMode: .fit)
        }
        
        GroupBox("Async Images w/ explicit container frame") {
            LegacyCarousel(urls) { url in
                AsyncImageView(url: url)
            }
            .frame(width: 150, height: 100)
        }
    }
    
}

