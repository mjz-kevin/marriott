//
//  AutoScrollingCarousel.swift
//  CommonUI
//
//  Created by layne on 2026/4/22.
//

import SwiftUI
import Common

public struct AutoScrollingCarousel<Data: RandomAccessCollection, ID: Hashable, Content: View>: View where Data.Index == Int {
    
    private let data: Data
    let id: KeyPath<Data.Element, ID>
    let content: (Data.Element) -> Content
    let scrollBehavior: CarouselScrollBehavior
    let interval: Duration
    
    @State private var scrollPosition = ScrollPosition(idType: String.self)
    @State private var settledState: CarouselState?
    @State private var pendingJumpTarget: String?
    @State private var currentScrollPhase: ScrollPhase = .idle
    @State private var trackedVirtualIndex: Int
    @State private var isPerformingPhantomCorrection = false
    @State private var hasSetInitialPosition = false
    @State private var autoScrollTimerTrigger: Bool = false
    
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
    
    private var currentIndex: Int {
        let virtualIndex = normalizedVirtualIndex
        guard items.indices.contains(virtualIndex) else { return 0 }
   
        switch scrollBehavior {
        case .looping:
            let count = data.count
            guard count > 0 else { return 0 }
            return (virtualIndex - 1 + count) % count
        case .finite:
            return virtualIndex
        }
    }
    
    private var normalizedVirtualIndex: Int {
        if items.indices.contains(trackedVirtualIndex) {
            return trackedVirtualIndex
        }
        
        if let currentID = scrollPosition.viewID(type: String.self),
           let index = items.firstIndex(where: { $0.id == currentID }) {
            return index
        }
        
        return scrollBehavior == .looping ? 1 : 0
    }
    
    private var canAutoScroll: Bool {
        items.count > 1 && pendingJumpTarget == nil && currentScrollPhase == .idle
    }
    
    // MARK: - Initializer
    public init(
        _ data: Data,
        id: KeyPath<Data.Element, ID>,
        scrollBehavior: CarouselScrollBehavior = .looping,
        interval: Duration,
        @ViewBuilder content: @escaping (Data.Element) -> Content
    ) {
        self.data = data
        self.id = id
        self.scrollBehavior = data.count <= 1 ? .finite : scrollBehavior
        self.interval = interval
        self.content = content
        _trackedVirtualIndex = State(initialValue: self.scrollBehavior == .looping ? 1 : 0)
    }

    public var body: some View {
        GeometryReader { geometry in
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 0) {
                    carouselItems(in: geometry.size)
                }
                .scrollTargetLayout()
            }
            .scrollTargetBehavior(.paging)
            .scrollPosition($scrollPosition)
            .onScrollGeometryChange(for: CGFloat.self) { geometryProxy in
                geometryProxy.contentOffset.x
            } action: { _, newOffsetX in
                updateTrackedVirtualIndex(offsetX: newOffsetX, pageWidth: geometry.size.width)
            }
            .scrollDisabled(items.count <= 1)
            .task {
                setInitialScrollPosition()
            }
            .task(id: autoScrollTimerTrigger) {
                guard hasSetInitialPosition else { return }
                await runAutoScroll()
            }
            .onChange(of: scrollPosition) { _, _ in
                checkForPhantomItem()
            }
            .onScrollPhaseChange { oldPhase, newPhase in
                currentScrollPhase = newPhase
                
                // reset timer when dragging stops
                if oldPhase.isScrolling, !newPhase.isScrolling, oldPhase != .animating {
                    autoScrollTimerTrigger.toggle()
                }
                
                guard newPhase == .idle else { return }
                checkForPhantomItem()
                if let target = pendingJumpTarget {
                    performPhantomCorrectionIfNeeded(targetID: target)
                } else {
                    notifySettledIndexChange()
                }
            }
            .preference(
                key: CarouselStatePreferenceKey.self,
                value: CarouselState(count: data.count, index: currentIndex)
            )
            .preference(key: CarouselSettledStatePreferenceKey.self, value: settledState)
            .carouselIndicators(.dots)
        }
    }
    
    private func setInitialScrollPosition() {
        guard !hasSetInitialPosition else { return }
        hasSetInitialPosition = true
        
        switch scrollBehavior {
        case .looping:
            if let firstRealItem = items[safe: 1] {
                trackedVirtualIndex = 1
                scrollPosition.scrollTo(id: firstRealItem.id, anchor: .center)
            }
        case .finite:
            if let firstItem = items.first {
                trackedVirtualIndex = 0
                scrollPosition.scrollTo(id: firstItem.id, anchor: .center)
            }
        }

        notifySettledIndexChange()
        autoScrollTimerTrigger.toggle()
    }
    
    private func checkForPhantomItem() {
        guard scrollBehavior == .looping, pendingJumpTarget == nil else { return }
        let virtualIndex = normalizedVirtualIndex
        guard items.indices.contains(virtualIndex), items[virtualIndex].isPhantom else { return }
        
        let items = items
        
        // Phantom at start (index 0) -> jump to last real item
        // Phantom at end -> jump to first real item
        let targetItem = (virtualIndex == 0)
            ? items.dropLast().last(where: { !$0.isPhantom })
            : items.first(where: { !$0.isPhantom })
        
        guard let targetID = targetItem?.id else { return }
        pendingJumpTarget = targetID
    }
    
    private func runAutoScroll() async {
        guard interval > .zero else { return }
        
        let timer = AsyncTimerSequence.repeating(every: interval)
        for await _ in timer {
            if Task.isCancelled { return }
            guard canAutoScroll else { continue }
            scrollToNextItem()
        }
    }
    
    private func scrollToNextItem() {
        if let target = pendingJumpTarget {
            performPhantomCorrectionIfNeeded(targetID: target)
            return
        }
        
        let currentVirtualIndex = normalizedVirtualIndex
        guard items.indices.contains(currentVirtualIndex) else {
            setInitialScrollPosition()
            return
        }
        
        let nextVirtualIndex = currentVirtualIndex + 1
        
        if nextVirtualIndex >= items.count {
            // Finite carousels stop at the end instead of wrapping.
            return
        }
        
        let targetID = items[nextVirtualIndex].id
        withAnimation(.easeInOut(duration: 0.25)) {
            scrollPosition.scrollTo(id: targetID, anchor: .center)
        }
        trackedVirtualIndex = nextVirtualIndex
    }
    
    @ViewBuilder
    private func carouselItems(in size: CGSize) -> some View {
        ForEach(items) { virtualItem in
            content(virtualItem.element)
                .frame(width: size.width, height: size.height)
                .clipped()
                .id(virtualItem.id)
        }
    }
    
    private func updateTrackedVirtualIndex(offsetX: CGFloat, pageWidth: CGFloat) {
        guard pageWidth > 0, !items.isEmpty else { return }
        let computedIndex = Int((offsetX / pageWidth).rounded())
        trackedVirtualIndex = min(max(computedIndex, 0), items.count - 1)
    }
    
    private func performPhantomCorrectionIfNeeded(targetID: String) {
        guard !isPerformingPhantomCorrection else { return }
        isPerformingPhantomCorrection = true
        
        Task { @MainActor in
            withAnimation(nil) {
                scrollPosition.scrollTo(id: targetID, anchor: .center)
            }
            if let correctedIndex = items.firstIndex(where: { $0.id == targetID }) {
                trackedVirtualIndex = correctedIndex
            }
            pendingJumpTarget = nil
            isPerformingPhantomCorrection = false
            notifySettledIndexChange()
        }
    }

    private func notifySettledIndexChange() {
        let newState = CarouselState(count: data.count, index: currentIndex)
        guard settledState != newState else { return }
        settledState = newState
    }
}

// MARK: - Convenience Initializer for Identifiable / Hashable
extension AutoScrollingCarousel {
    
    public init(
        _ data: Data,
        scrollBehavior: CarouselScrollBehavior = .looping,
        interval: Duration,
        @ViewBuilder content: @escaping (Data.Element) -> Content) where ID == Data.Element.ID, Data.Element: Identifiable
    {
        self.init(data, id: \.id, scrollBehavior: scrollBehavior, interval: interval, content: content)
    }
    
    public init(
        _ data: Data,
        scrollBehavior: CarouselScrollBehavior = .looping,
        interval: Duration,
        @ViewBuilder content: @escaping (Data.Element) -> Content) where ID == Data.Element, Data.Element: Hashable
    {
        self.init(data, id: \.self, scrollBehavior: scrollBehavior, interval: interval, content: content)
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
            AutoScrollingCarousel(items, id: \.0, scrollBehavior: .looping, interval: .seconds(2)) { item in
                cardView(item)
            }
            .aspectRatio(3, contentMode: .fit)
            .border(.red)
        }
        
        GroupBox("Looping w/ Dot Indicator") {
            AutoScrollingCarousel(items, id: \.0, interval: .seconds(2)) { item in
                cardView(item)
            }
            .aspectRatio(3, contentMode: .fit)
        }
        
        GroupBox("Finite w/ Number Indicator") {
            AutoScrollingCarousel(items, id: \.0, scrollBehavior: .finite, interval: .seconds(2)) { item in
                cardView(item)
            }
            .carouselIndicators(.number, padding: EdgeInsets(top: 0, leading: 0, bottom: 20, trailing: 0))
            .aspectRatio(3, contentMode: .fit)
        }
        
        GroupBox("Single Item") {
            AutoScrollingCarousel([items.first!], id: \.0, interval: .seconds(2)) { item in
                cardView(item)
            }
            .aspectRatio(3, contentMode: .fit)
        }
        
        GroupBox("Async Images") {
            AutoScrollingCarousel(urls, interval: .seconds(2)) { url in
                AsyncImageView(url: url)
            }
            .aspectRatio(2, contentMode: .fit)
        }
        
        GroupBox("Async Images w/ explicit container frame") {
            AutoScrollingCarousel(urls, interval: .seconds(2)) { url in
                AsyncImageView(url: url)
            }
            .frame(width: 150, height: 100)
        }
    }
    
}
