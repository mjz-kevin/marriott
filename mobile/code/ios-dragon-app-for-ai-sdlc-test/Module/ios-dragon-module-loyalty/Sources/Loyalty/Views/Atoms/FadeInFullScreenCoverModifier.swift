//
//  FadeInFullScreenCoverModifier.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/6/25.
//

import SwiftUI

struct FadeInFullScreenCoverModifier<V: View>: ViewModifier {
    @Binding var isPresented: Bool
    @ViewBuilder let view: () -> V

    @State var isPresentedInternal = false

    func body(content: Content) -> some View {
        content
            .fullScreenCover(isPresented: Binding<Bool>(
                get: { isPresented },
                set: { isPresentedInternal = $0 }
            )) {
                Group {
                    if isPresentedInternal {
                        view()
                            .transition(.opacity)
                            .onDisappear { isPresented = false }
                    }
                }
                .onAppear { isPresentedInternal = true }
                .presentationBackground(.clear)
            }
            .transaction { _ in
                // Disable default fullScreenCover animation
//                $0.disablesAnimations = true
//
//                // Add custom animation
//                $0.animation = .easeInOut
            }
    }
}

extension View {
    func fadeInFullScreenCover<V: View>(
        isPresented: Binding<Bool>,
        content: @escaping () -> V
    ) -> some View {
        modifier(FadeInFullScreenCoverModifier(
            isPresented: isPresented,
            view: content
        ))
    }
}
