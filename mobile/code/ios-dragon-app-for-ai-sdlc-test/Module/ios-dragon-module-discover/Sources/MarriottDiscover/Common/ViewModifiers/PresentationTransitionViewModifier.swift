//
//  PresentationTransitionViewModifier.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/15.
//  

import SwiftUI
import CommonUI

extension EnvironmentValues {
    @Entry var dismissAction: () -> Void = { }
}

extension View {
    @ViewBuilder
    func presentationTransition(_ transition: AnyTransition) -> some View {
        modifier(PresentationTransitionViewModifier(transition: transition))
    }
}

struct PresentationTransitionViewModifier: ViewModifier {
    @Environment(\.dismiss) var dismiss
    @State var isContentShowing: Bool = false
    
    let transition: AnyTransition
    
    func body(content: Content) -> some View {
        Color.clear
            .overlay {
                if isContentShowing {
                    content
                        .transition(transition)
                        .environment(\.dismissAction, {
                            withAnimation {
                                isContentShowing = false
                            } completion: {
                                var transaction = Transaction()
                                transaction.disablesAnimations = true
                                withTransaction(transaction) {
                                    dismiss()
                                }
                            }
                        })
                }
            }
            .task {
                try? await Task.sleep(for: .seconds(0.2))
                withAnimation(.default) {
                    isContentShowing = true
                }
            }
            .presentationBackground(.clear)
    }
}
