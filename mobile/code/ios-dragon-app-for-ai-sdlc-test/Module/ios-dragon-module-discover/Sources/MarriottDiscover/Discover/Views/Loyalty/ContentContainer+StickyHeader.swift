//
//  ContentContainer+StickyHeader.swift
//  MarriottDiscover
//
//  Created by layne on 2026/4/14.
//

import Foundation
import SwiftUI
import Common
import CommonData

extension ContentContainer {
    struct StickyHeader: View {
        private enum Constants {
            static let pointsViewIconSize: CGFloat = 16
            static let titleScrollAnimationDuration: Double = 0.25
        }
        
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(\.loyaltyTier) var loyaltyTier
        private var userTier: LoyaltyTier {
            loyaltyTier ?? LoyaltyTier.member
        }
        private var pointsBalance: Int? {
            sharedEnvironment.loyaltyInfo?.currentPointsBalance
        }
        let titles: [String]
        @Binding var selectedIndex: Int
        var onTapTitle: ((Int) -> Void)? = nil

        var body: some View {
            ScrollViewReader { proxy in
                ScrollView(.horizontal) {
                    LazyHStack(alignment: .center, spacing: .space.demiXLarge) {
                        ForEach(titles.indices, id: \.self) { index in
                            Text(titles[index])
                                .textStyle(.buttonSmall)
                                .foregroundStyle(
                                    selectedIndex == index ? .theme.solidOverlay.solid : .theme.text.defaultInverse
                                )
                                .frame(height: LoyaltyView.Constants.stickyHeaderTitleHeight)
                                .padding(
                                    .horizontal,
                                    selectedIndex == index ? .space.large : 0
                                )
                                .background(
                                    selectedIndex == index ? .theme.background.actionInverse : .theme.background.clear
                                )
                                .clipShape(
                                    RoundedRectangle(cornerRadius: LoyaltyView.Constants.stickyHeaderTitleHeight / 2)
                                )
                                .id(index)
                                .onTapGesture {
                                    selectedIndex = index
                                    onTapTitle?(selectedIndex)
                                }
                        }
                    }
                    .frame(height: LoyaltyView.Constants.stickyHeaderHeight)
                }
                .onAppear {
                    proxy.scrollTo(selectedIndex, anchor: .center)
                }
                .onChange(of: selectedIndex) { _, newIndex in
                    guard titles.indices.contains(newIndex) else { return }
                    withAnimation(.easeInOut(duration: Constants.titleScrollAnimationDuration)) {
                        proxy.scrollTo(newIndex, anchor: .center)
                    }
                }
            }
            .scrollIndicators(.hidden)
            .safeAreaPadding(.horizontal, .space.xLarge)
            .background(userTier.tintColor())
            .safeAreaInset(edge: .trailing, spacing: 0) {
                if let pointsBalance {
                    pointsView(pointsBalance).leadingShadow()
                }
            }
            .overlay(alignment: .bottom) {
                Rectangle()
                    .fill(.theme.uiElement.divider)
                    .frame(height: 1)
            }
            .suppressParentPagingWhileDragging()
        }
        
        private func pointsView(_ balance: Int) -> some View {
            HStack(spacing: .space.small) {
                Image(icon: .system(type: .star_outline))
                    .resizable()
                    .frame(width: Constants.pointsViewIconSize, height: Constants.pointsViewIconSize)
                
                Text(balance.formatted())
                    .textStyle(.priceCurrencySmall)
            }
            .frame(height: LoyaltyView.Constants.stickyHeaderHeight)
            .foregroundStyle(.theme.text.defaultInverse)
            .padding(.horizontal, .space.large)
            .background(userTier.tintColor())
        }
    }
}

// MARK: - Suppress Parent Paging While Dragging
private struct SuppressParentPagingOnDragModifier: ViewModifier {
    @State private var isScrollPhaseActive = false
    @GestureState private var isTouching = false

    private var suppressParentPaging: Bool { isTouching || isScrollPhaseActive }

    func body(content: Content) -> some View {
        content
            .background {
                ParentPagingSuppressor(isActive: suppressParentPaging)
            }
            .simultaneousGesture(
                DragGesture(minimumDistance: 0)
                    .updating($isTouching) { _, state, _ in
                        state = true
                    },
                including: .all
            )
            .onScrollPhaseChange { _, newPhase in
                // Keep parent paging disabled for the whole scroll lifecycle,
                // including deceleration/spring-back (bounce) after finger release.
                isScrollPhaseActive = newPhase.isScrolling
            }
            .onDisappear {
                isScrollPhaseActive = false
            }
    }
}

private extension View {
    func suppressParentPagingWhileDragging() -> some View {
        modifier(SuppressParentPagingOnDragModifier())
    }
    
    func leadingShadow() -> some View {
        shadow(type: .shadow01)
            .mask(alignment: .trailing) {
                Rectangle().padding(.leading, -.space.xxLarge)
            }
    }
}

private struct ParentPagingSuppressor: UIViewRepresentable {
    let isActive: Bool
    
    func makeUIView(context: Context) -> UIView {
        UIView()
    }
    
    func updateUIView(_ uiView: UIView, context: Context) {
        context.coordinator.update(isActive: isActive, from: uiView)
    }
    
    func makeCoordinator() -> Coordinator {
        Coordinator()
    }
    
    final class Coordinator {
        private let trackedScrollViews = NSHashTable<UIScrollView>.weakObjects()
        private var originalScrollEnabledStates: [ObjectIdentifier: Bool] = [:]
        private var hasResolvedAncestors = false

        func update(isActive: Bool, from view: UIView) {
            resolveAncestorsIfNeeded(from: view)

            for scrollView in trackedScrollViews.allObjects {
                let key = ObjectIdentifier(scrollView)
                if originalScrollEnabledStates[key] == nil {
                    originalScrollEnabledStates[key] = scrollView.isScrollEnabled
                }
                if isActive {
                    scrollView.isScrollEnabled = false
                } else if let original = originalScrollEnabledStates[key] {
                    scrollView.isScrollEnabled = original
                }
            }
        }

        private func resolveAncestorsIfNeeded(from view: UIView) {
            guard !hasResolvedAncestors else { return }
            guard view.superview != nil else { return }

            var foundPagingAncestor = false
            var current = view.superview
            while let ancestor = current {
                if let scrollView = ancestor as? UIScrollView, scrollView.isPagingEnabled {
                    trackedScrollViews.add(scrollView)
                    foundPagingAncestor = true
                }
                current = ancestor.superview
            }

            // Mark as resolved only after the view is in hierarchy and paging ancestors are discovered.
            // If not found yet, allow future updateUIView passes to retry resolution.
            hasResolvedAncestors = foundPagingAncestor
        }
    }
}

#Preview(traits: .discover) {
    @Previewable @State var index: Int = 0
    
    ContentContainer.StickyHeader(
        titles: ["酒店", "万豪旅享家Moments", "旅游出行", "金融", "购物"],
        selectedIndex: $index
    )
}
