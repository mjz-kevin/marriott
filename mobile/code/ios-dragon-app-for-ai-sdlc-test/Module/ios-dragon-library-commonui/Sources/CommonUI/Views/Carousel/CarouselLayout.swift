//
//  CarouselLayout.swift
//  Carousel
//
//  Created by Tao on 2026/4/26.
//

import SwiftUI
import Synchronization



class CarouselCoordinator {
    struct PlacedSubviews {
        let proposedWidth: CGFloat?
        let proposedHeight: CGFloat?
        let bounds: CGRect
        let alignment: VerticalAlignment
        let spacing: CGFloat
        let frames: [(inSectionIndex: Int, id: CarouselItemID?, frame: CGRect)]
        var span: ClosedRange<CGFloat>? {
            guard let minX = frames.first?.frame.minX, let maxX = frames.last?.frame.maxX else {
                return nil
            }
            return ClosedRange(uncheckedBounds: (minX, maxX))
        }
        
        var identifier: Int {
            PlacedSubviews.identifier(
                proposedWidth: proposedWidth,
                proposedHeight: proposedHeight,
                bounds: bounds,
                alignment: alignment,
                spacing: spacing
            )
        }
        
        static func identifier(proposedWidth: CGFloat?, proposedHeight: CGFloat?, bounds: CGRect, alignment: VerticalAlignment, spacing: CGFloat) -> Int {
            var hasher = Hasher()
            hasher.combine(proposedWidth)
            hasher.combine(proposedHeight)
            hasher.combine(bounds)
            hasher.combine(alignment.key)
            hasher.combine(spacing)
            return hasher.finalize()
        }
    }
    
    var sectionWidth: CGFloat = 0
    var layout: PlacedSubviews?
    var inSectionBounds: [(id: CarouselItemID?, rect: CGRect)] = []
    var carouselPrelayoutMultiplier: CGFloat = 0.5

    var visibilityObservers: [CarouselItemID: @MainActor (CarouselVisibility) -> Void] = [:]
    var observing: [CarouselItemID: CarouselVisibility] = [:]
    var offset: CGFloat? = nil
    
    public func carouselIndex(_ subviewID: Subview.ID) -> CarouselIndex? {
        guard 0 < sectionWidth else { return nil }
        guard let (index, _, frame) = layout?.frames.first(where: { (_, id, _) in id == subviewID.carouselItemID }) else { return nil }
        let section = Int(frame.minX / sectionWidth)
        return CarouselIndex(section: section, item: index, count: inSectionBounds.count, coordinator: self)
    }
    
    public func carouselIndex(offsetX: CGFloat, spacing: CGFloat, containerWidth: CGFloat) -> CarouselIndex? {
        guard 0 < sectionWidth else { return nil }

        let halfContainerWidth = containerWidth * 0.5
        let sectionWidthAndSpacing = sectionWidth + spacing
        let section = Int(offsetX / sectionWidthAndSpacing)
        let inSectionOffset = offsetX - CGFloat(section) * sectionWidthAndSpacing
        let midScreenOffsetX = inSectionOffset + halfContainerWidth
        let midScreenIndex = inSectionBounds.firstIndex(where: { (_, rect) in rect.minX <= midScreenOffsetX && midScreenOffsetX <= rect.maxX }) ?? inSectionBounds.count
        var layout: [(inSectionIndex: Int, id: CarouselItemID?, frame: CGRect)] = []
        
        return CarouselIndex(
            section: section + (midScreenIndex == inSectionBounds.count ? 1 : 0),
            item: midScreenIndex % inSectionBounds.count,
            count: inSectionBounds.count,
            coordinator: self
        )
    }
}

struct CarouselLayout: Layout {
    let coordinator: CarouselCoordinator
    
    let scrollGeometry: ScrollGeometry
    let spacing: CGFloat
    let alignment: VerticalAlignment
    
    var containerWidth: CGFloat { scrollGeometry.containerSize.width }
    var offsetX: CGFloat { scrollGeometry.contentOffset.x }
    var halfContainerWidth: CGFloat { containerWidth * 0.5 }
    
    init(
        coordinator: CarouselCoordinator,
        scrollGeometry: ScrollGeometry,
        spacing: CGFloat,
        alignment: VerticalAlignment
    ) {
        self.coordinator = coordinator
        self.scrollGeometry = scrollGeometry
        self.spacing = spacing
        self.alignment = alignment
    }
    
    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout CarouselCoordinator) -> CGSize {
        var rects: [(CarouselItemID?, CGRect)] = []
        var sectionWidth: CGFloat = CGFloat(subviews.count - 1) * spacing
        var maxX = -spacing
        var top: CGFloat = 0
        var bottom: CGFloat = 0
        
        for subview in subviews {
            let dimension = subview.dimensions(in: proposal)
            let rect = CGRect(
                x: maxX + spacing,
                y: -dimension[alignment],
                width: dimension.width,
                height: dimension.height
            )
            rects.append((subview.containerValues.id, rect))
            
            sectionWidth += dimension.width
            maxX = rect.maxX
            top = min(top, rect.minY)
            bottom = max(bottom, rect.maxY)
        }
        
        cache.sectionWidth = sectionWidth
        cache.inSectionBounds = rects.map { (id, rect) in
            (id, CGRect(origin: CGPoint(x: rect.origin.x, y: rect.origin.y - top), size: rect.size))
        }
        
        let resultHeight = abs(bottom - top)
        let section: CGFloat = 20000
        
        let extra: CGFloat = (rects.first?.1.size.width ?? 0) + spacing
        return CGSize(
            width: section * sectionWidth + (section - 1) * spacing + extra,
            height: resultHeight
        )
    }
    
    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout CarouselCoordinator) {
        defer {
            notifyIfNeeded()
        }
        
        let layoutIdentifier = CarouselCoordinator.PlacedSubviews.identifier(
            proposedWidth: proposal.width,
            proposedHeight: proposal.height,
            bounds: bounds,
            alignment: alignment,
            spacing: spacing
        )
        
        let span = ClosedRange(
            uncheckedBounds: (
                offsetX - containerWidth * coordinator.carouselPrelayoutMultiplier,
                offsetX + containerWidth * (1 + coordinator.carouselPrelayoutMultiplier)
            )
        )
        if let cachedLayout = cache.layout,
           layoutIdentifier == cachedLayout.identifier,
            let cachedSpan = cachedLayout.span, span.clamped(to: cachedSpan) == span {
            for (inSectionIndex, _, rect) in cachedLayout.frames {
                let subview = subviews[inSectionIndex]
                subview.place(at: rect.origin, proposal: ProposedViewSize.init(rect.size))
            }
            return
        }
        
        let sectionWidthAndSpacing = cache.sectionWidth + spacing
        guard sectionWidthAndSpacing != 0 else { return }
        guard !subviews.isEmpty, subviews.count == cache.inSectionBounds.count else { return }
        guard let carouselIndex = coordinator.carouselIndex(offsetX: offsetX, spacing: spacing, containerWidth: containerWidth) else {
            return
        }
                
        var layout: [(inSectionIndex: Int, id: CarouselItemID?, frame: CGRect)] = []
        for index in stride(from: carouselIndex.advanced(by: -subviews.count / 2), to: carouselIndex.advanced(by: -subviews.count / 2 + subviews.count), by: 1) {
            let sectionIndex = index.section
            let inSectionIndex = index.item
            let (_, rect) = cache.inSectionBounds[inSectionIndex]
            let subview = subviews[inSectionIndex]
            
            let frame = CGRect(
                origin: CGPoint(
                    x: CGFloat(sectionIndex) * sectionWidthAndSpacing + rect.minX,
                    y: bounds.minY + rect.minY
                ),
                size: rect.size
            )
            
            subview.place(at: frame.origin, proposal: ProposedViewSize(frame.size))
            layout.append((inSectionIndex, subview.containerValues.id, frame))
        }
        
        cache.layout = CarouselCoordinator.PlacedSubviews(
            proposedWidth: proposal.width,
            proposedHeight: proposal.height,
            bounds: bounds,
            alignment: alignment,
            spacing: spacing,
            frames: layout
        )
    }
    
    func notifyIfNeeded() {
        guard coordinator.offset != scrollGeometry.contentOffset.x else { return }
        guard !coordinator.visibilityObservers.isEmpty,
              let layoutedFrames = coordinator.layout?.frames, !layoutedFrames.isEmpty else {
            return
        }
        
        let scrollGeometry = self.scrollGeometry
        let visibilityObservers = coordinator.visibilityObservers
        let cachedObserving: [CarouselItemID: CarouselVisibility] = coordinator.observing
        
        Task.detached {
            var observing: [CarouselItemID: CarouselVisibility] = [:]
            var actions: [@MainActor () -> Void] = []
            for (_, id, frame) in layoutedFrames {
                guard let id, let action = visibilityObservers[id] else {
                    continue
                }
                let isVisible = frame.intersects(scrollGeometry.visibleRect)
                let visibility = CarouselVisibility(scrollGeometry: scrollGeometry, frame: frame)
                let cached = cachedObserving[id]
                
                switch (cached?.isVisible, visibility.isVisible) {
                case (_, true), (true, false):
                    observing[id] = visibility
                    actions.append { action(visibility) }
                default: break
                }
            }
            
            await MainActor.run {
                for action in actions { action() }
                coordinator.observing = observing
                coordinator.offset = scrollGeometry.contentOffset.x
            }
        }
    }
    
    func makeCache(subviews: Subviews) -> CarouselCoordinator {
        coordinator
    }
}

struct CarouselItemID: Hashable, Sendable {
    let id: Int
    
    init(id: Int) {
        self.id = id
    }
    
    init(subviewID: Subview.ID) {
        self.init(id: subviewID.hashValue)
    }
}

extension Subview.ID {
    var carouselItemID: CarouselItemID {
        CarouselItemID(subviewID: self)
    }
}

public struct CarouselIndex: Strideable {
    public typealias Stride = Int
    
    class CoordinatorWrapper {
        weak var raw: CarouselCoordinator?
        
        init(raw: CarouselCoordinator? = nil) {
            self.raw = raw
        }
    }
    
    
    let section: Int
    let coordinator: CoordinatorWrapper
    var id: CarouselItemID? {
        guard let coordinator = coordinator.raw, item < coordinator.inSectionBounds.count else { return nil }
        return coordinator.inSectionBounds[item].id
    }
    
    public let item: Int
    public let count: Int

    var flat: Int { section * Int(count) + Int(item) }
    
    init(section: Int, item: Int, count: Int, coordinator: CarouselCoordinator?) {
        self.section = section
        self.item = item
        self.count = count
        self.coordinator = CoordinatorWrapper(raw: coordinator)
    }
    
    init(flat: Int, count: Int, coordinator: CarouselCoordinator?) {
        let section = Int(floor(Double(flat) / Double(count)))
        self.init(section: section, item: flat - section * count, count: count, coordinator: coordinator)
    }
    
    public func distance(to other: CarouselIndex) -> Int {
        other.flat - self.flat
    }
    
    public func advanced(by n: Int) -> CarouselIndex {
        CarouselIndex(flat: flat + n, count: count, coordinator: coordinator.raw)
    }
}
