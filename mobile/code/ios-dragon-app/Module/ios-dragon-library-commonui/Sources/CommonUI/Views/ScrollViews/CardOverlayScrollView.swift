//
//  CardOverlayScrollView.swift
//  CommonUI
//
//  Created by mai092 on 2025/7/30.
//

import SwiftUI

@MainActor
public struct CardOverlayConfig {
    let initialOverlap: CGFloat
    let cornerRadius: CGFloat

    public init(initialOverlap: CGFloat, cornerRadius: CGFloat) {
        self.initialOverlap = initialOverlap
        self.cornerRadius = cornerRadius
    }

    public static let `default` = CardOverlayConfig(
        initialOverlap: 24,
        cornerRadius: 24
    )
}

public struct CardOverlayScrollView<Background: View, Content: View, StickyHeader: View>: View {
    private let config: CardOverlayConfig
    @ViewBuilder private let background: () -> Background
    @ViewBuilder private let content: () -> Content
    @ViewBuilder private let stickyHeader: () -> StickyHeader
    private let scrollPosition: Binding<ScrollPosition>?
    private let onScrollOffsetChanged: ((CGFloat) -> Void)?

    @State private var scrollOffset: Double = 0.0
    @State private var backgroundHeight: CGFloat = 0
    @State private var showStickyHeader = false

    public init(
        config: CardOverlayConfig = .default,
        scrollPosition: Binding<ScrollPosition>? = nil,
        onScrollOffsetChanged: ((CGFloat) -> Void)? = nil,
        @ViewBuilder background: @escaping () -> Background,
        @ViewBuilder content: @escaping () -> Content,
        @ViewBuilder stickyHeader: @escaping () -> StickyHeader
    ) {
        self.config = config
        self.scrollPosition = scrollPosition
        self.onScrollOffsetChanged = onScrollOffsetChanged
        self.background = background
        self.content = content
        self.stickyHeader = stickyHeader
    }

    public var body: some View {
        GeometryReader { geometry in
            ZStack(alignment: .top) {
                ScrollView {
                    VStack(spacing: 0) {
                        background()
                            .environment(\.safeAreaInsets, EdgeInsets(
                                top: geometry.safeAreaInsets.top,
                                leading: geometry.safeAreaInsets.leading,
                                bottom: geometry.safeAreaInsets.bottom,
                                trailing: geometry.safeAreaInsets.trailing
                            ))
                            .onGeometryChange(for: CGFloat.self) { geometry in
                                geometry.size.height
                            } action: { _, height in
                                backgroundHeight = height
                            }
                            .offset(y: -scrollOffset)

                        content()
                            .frame(maxWidth: .infinity)
                            .background(.background, in: .rect(
                                topLeadingRadius: config.cornerRadius,
                                topTrailingRadius: config.cornerRadius
                            ))
                            .offset(y: -config.initialOverlap)
                    }
                }
                .cardOverlayScrollPosition(scrollPosition)
                .onScrollGeometryChange(for: CardOverlayScrollMetrics.self) { proxy in
                    CardOverlayScrollMetrics(
                        contentOffsetY: proxy.contentOffset.y,
                        contentInsetTop: proxy.contentInsets.top
                    )
                } action: { _, newValue in
                    scrollOffset = -newValue.contentOffsetY
                    let backgroundThreshold = backgroundHeight
                    let shouldShow = abs(scrollOffset) > backgroundThreshold

                    if shouldShow != showStickyHeader {
                        withAnimation(.easeInOut(duration: 0.3)) {
                            showStickyHeader = shouldShow
                        }
                    }
                    onScrollOffsetChanged?(
                        newValue.contentOffsetY + newValue.contentInsetTop
                    )
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .ignoresSafeArea(edges: .top)

                if showStickyHeader {
                    stickyHeader()
                        .transition(.move(edge: .top).combined(with: .opacity))
                }
            }
        }
    }
}

private struct CardOverlayScrollMetrics: Equatable {
    let contentOffsetY: CGFloat
    let contentInsetTop: CGFloat
}

private extension View {
    @ViewBuilder
    func cardOverlayScrollPosition(_ position: Binding<ScrollPosition>?) -> some View {
        if let position {
            scrollPosition(position)
        } else {
            self
        }
    }
}

struct SafeAreaInsetsKey: EnvironmentKey {
    static let defaultValue: EdgeInsets = EdgeInsets()
}

public extension EnvironmentValues {
    var safeAreaInsets: EdgeInsets {
        get { self[SafeAreaInsetsKey.self] }
        set { self[SafeAreaInsetsKey.self] = newValue }
    }
}

public extension CardOverlayScrollView where StickyHeader == EmptyView {
    init(
        config: CardOverlayConfig = .default,
        scrollPosition: Binding<ScrollPosition>? = nil,
        onScrollOffsetChanged: ((CGFloat) -> Void)? = nil,
        @ViewBuilder background: @escaping () -> Background,
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.init(
            config: config,
            scrollPosition: scrollPosition,
            onScrollOffsetChanged: onScrollOffsetChanged,
            background: background,
            content: content,
            stickyHeader: { EmptyView() }
        )
    }
}

#Preview("Card Overlay Demo") {
    CardOverlayScrollView {
        VStack {
            HStack {
                Button("Back") {
                    print("Back tapped")
                }
                .buttonStyle(.borderedProminent)

                Spacer()

                Button("Share") {
                    print("Share tapped")
                }
                .buttonStyle(.borderedProminent)
            }
            .padding(.top)
            .padding(.horizontal)

            Spacer()

            VStack(spacing: 8) {
                Text("Background with Safe Area")
                    .font(.largeTitle)
                    .foregroundStyle(.white)
                Text("scroll to view sticky header")
                    .font(.subheadline)
                    .foregroundStyle(.white.opacity(0.8))
            }

            Spacer()
        }
        .frame(height: 300)
        .frame(maxWidth: .infinity)
        .background(.blue.gradient)
    } content: {
        LazyVStack(spacing: 16) {
            ForEach(0..<50) { i in
                HStack {
                    Text("Content Item \(i)")
                    Spacer()
                    Image(systemName: "chevron.right")
                        .foregroundStyle(.secondary)
                }
                .padding()
                .background(.gray.opacity(0.1))
                .clipShape(RoundedRectangle(cornerRadius: 8))
            }
        }
        .padding()
    } stickyHeader: {
        HStack {
            Text("Sticky Navigation")
                .font(.headline)
            Spacer()
            Button("Action") {
                print("Header action tapped")
            }
            .buttonStyle(.borderedProminent)
        }
        .padding()
        .padding(.top)
        .background(.regularMaterial)
        .shadow(radius: 2)
    }
}
