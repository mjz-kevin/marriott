//
//  StickyHeader.swift
//  CommonUI
//
//  Created by mai092 on 2025/7/30.
//

import SwiftUI

public struct StickyMenuContainer<
    StickyContent: View,
    FloatingContent: View,
    Content: View
>: View {
    @ViewBuilder let stickyContent: () -> StickyContent
    @ViewBuilder let floatingContent: () -> FloatingContent
    @ViewBuilder let content: () -> Content

    @State var stickyHeaderState = StickyHeaderState()
    
    public init(
        floatingContent: @escaping () -> FloatingContent,
        stickyContent: @escaping () -> StickyContent,
        content: @escaping () -> Content
    ) {
        self.floatingContent = floatingContent
        self.stickyContent = stickyContent
        self.content = content
    }
    
    public var body: some View {
        ZStack(alignment: .top) {
            ScrollView {
                content()
                    .frame(maxWidth: .infinity)
            }
            .ignoresSafeArea(edges: .top)

            if stickyHeaderState.triggerVisible {
                floatingContent()
                    .transition(.opacity)
                    .zIndex(2)
            } else {
                stickyContent()
                    .transition(.move(edge: .top).combined(with: .opacity))
                    .zIndex(1)
            }
        }
        .environment(\.stickyHeaderState, stickyHeaderState)
    }
}




#Preview {
    
    
    
    StickyMenuContainer(floatingContent: {
        item()
    }, stickyContent: {
        HStack {
            Text("Sticky Navigation")
                .font(.headline)
            Spacer()
            Button("Action") {
                print("Header action tapped")
            }
            .buttonStyle(.borderedProminent)
        }
        .padding(.top)
        .background(.regularMaterial)
        .shadow(radius: 2)
    }, content: {
        VStack {
            VStack(spacing: 8) {
                Spacer()
                    .frame(height: 400)
                Text("Background")
                    .font(.largeTitle)
                    .foregroundStyle(.white)
                    .stickyTrigger(threshold: 0.5)
                
                Text("scroll to view sticky header")
                    .font(.subheadline)
                    .foregroundStyle(.white.opacity(0.8))
            }
            .frame(height: 700)
            .frame(maxWidth: .infinity)
            .background(.blue.gradient)
            
            LazyVStack(spacing: 16) {
                Text("Sample")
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
        }
    })
}

@Observable
public class StickyHeaderState {
    public var triggerVisible: Bool = true
    
    public init() {}
}

struct StickyTriggerViewModifier: ViewModifier {
    @Environment(\.stickyHeaderState) var headerState
    
    var threshold: CGFloat
    
    func body(content: Content) -> some View {
        content
            .onScrollVisibilityChange(threshold: threshold, { visible in
                @Bindable var state = headerState
                state.triggerVisible = visible
            })
    }
}

public extension View {
    func stickyTrigger(threshold: CGFloat = 0.3) -> some View {
        self
            .modifier(StickyTriggerViewModifier(threshold: threshold))
    }
}

public extension EnvironmentValues {
    @Entry var stickyHeaderState: StickyHeaderState = .init()
}


@ViewBuilder
func item() -> some View {
    HStack {}
}
