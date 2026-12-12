//
//  Visibility.swift
//  Carousel
//
//  Created by Tao on 2026/4/26.
//

import SwiftUI

public struct Carousel<Content: View>: View {
    @Environment(\.carouselPrelayoutMultiplier) var carouselPrelayoutMultiplier
    @Environment(\.isCarouselViewAligned) var isCarouselViewAligned
    @Environment(\.isCarouselIndicatorShowing) var isCarouselIndicatorShowing
    
    @State var coordinator = CarouselCoordinator()
    @State var selection: CarouselIndex?
    @State var scrollGeometry: ScrollGeometry = ScrollGeometry(
        contentOffset: .zero,
        contentSize: .zero,
        contentInsets: EdgeInsets(),
        containerSize: .zero
    )
    
    let alignment: VerticalAlignment
    let spacing: CGFloat
    let content: Content
    
    public init(
        alignment: VerticalAlignment = .center,
        spacing: CGFloat = .space.medium,
        @ViewBuilder content: () -> Content
    ) {
        self.alignment = alignment
        self.spacing = spacing
        self.content = content()
    }
    
    public var body: some View {
        ScrollView(.horizontal) {
            CarouselLayout(
                coordinator: coordinator,
                scrollGeometry: scrollGeometry,
                spacing: spacing,
                alignment: alignment
            ) {
                ForEach(subviews: content) { subview in
                    let id = subview.id.carouselItemID
                    let _ = coordinator.visibilityObservers[id] = subview.containerValues.carouselVisibilityObserver
                    
                    subview
                        .containerValue(\.id, id)
                        .id(id)
                }
            }
            .scrollTargetLayout()
        }
        .task {
            coordinator.carouselPrelayoutMultiplier = carouselPrelayoutMultiplier
        }
        .scrollIndicators(.never)
        .defaultScrollAnchor(.center)
        .scrollTargetBehavior(
            CarouselScrollTargetBehavior(
                coordinator: coordinator,
                spacing: spacing,
                isViewAligned: isCarouselViewAligned
            )
        )
        .onScrollGeometryChange(for: ScrollGeometry.self, of: \.self) { _, scrollGeometry in
            self.scrollGeometry = scrollGeometry
        }
        .onScrollPhaseChange { _, newPhase in
            guard !newPhase.isScrolling else { return }
            selection = coordinator.carouselIndex(
                offsetX: scrollGeometry.contentOffset.x,
                spacing: spacing,
                containerWidth: scrollGeometry.containerSize.width
            )
        }
        .overlay(alignment: .bottom) {
            if isCarouselIndicatorShowing, let selection {
                CarouselDotsIndicator(count: selection.count, selection: selection.item)
                    .padding(.bottom, .space.medium)
            }
        }
        .preference(key: CarouselSelectionPreference.self, value: selection)
    }
}

extension EnvironmentValues {
    @Entry var carouselPrelayoutMultiplier: CGFloat = 0.5
    @Entry var isCarouselViewAligned: Bool = true
    @Entry var isCarouselIndicatorShowing: Bool = false
}

private enum CarouselAlignment: Hashable {
    case top
    case center
    case bottom
}

#Preview {
    @Previewable @State var alignment: CarouselAlignment = .center
    @Previewable @State var spacing: CGFloat = 10
    @Previewable @State var safeAreaPadding: CGFloat = 10
    @Previewable @State var scrollPosition = ScrollPosition()
    @Previewable @State var isShowingIndex = 0
    @Previewable @State var progress: [Int: Double] = [:]
    var carouselalignment: VerticalAlignment {
        switch alignment {
        case .top: return .top
        case .center: return .center
        case .bottom: return .bottom
        }
    }
    
    ScrollView {
        Text(
            progress.sorted(by: { $0.key < $1.key }).map({ "\($0.key) - \($0.value)" }).joined(separator: "\n")
        )
        .frame(height: 80)
        
        Carousel(alignment: carouselalignment, spacing: spacing) {
            ForEach(0..<10) { index in
                Text("\(index)")
                    .frame(height: 200 + 20 * CGFloat(index))
                    .containerRelativeFrame(.horizontal)
                    .background(.gray)
                    .id(index)
                    .onScrollVisibilityChange(threshold: 0.9) { isVisiable in
                        if isVisiable {
                            isShowingIndex = index
                        }
                    }
                    .onScrollVisibilityChange { visibility in
                        if visibility.isVisible {
                            progress[index] = visibility.visiblePercentage
                        } else {
                            progress[index] = nil
                        }
                    }
            }
        }
        .carouselScrolled(2)
        .scrollIndicators(.never)
        .scrollPosition($scrollPosition, anchor: .leading)
        .safeAreaPadding(.horizontal, safeAreaPadding)
        .background(.orange)
    }
    
    VStack {
        HStack {
            Button("Previous") {
                withAnimation(.smooth) {
                    scrollPosition.scrollTo(id: (isShowingIndex - 1 + 10) % 10)
                }
            }
            
            Button("Next") {
                withAnimation(.smooth) {
                    scrollPosition.scrollTo(id: (isShowingIndex + 1) % 10)
                }
            }
        }
        
        Picker("", selection: $alignment) {
            Text("top").tag(CarouselAlignment.top)
            Text("center").tag(CarouselAlignment.center)
            Text("bottom").tag(CarouselAlignment.bottom)
        }
        .pickerStyle(.segmented)
        
        LabeledContent {
            Slider(value: $spacing, in: 0...40)
        } label: {
            Text("spacing")
        }

        LabeledContent {
            Slider(value: $safeAreaPadding, in: 0...40)
        } label: {
            Text("safeAreaPadding")
        }
    }
}
