//
//  ModalContainerView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/20/24.
//

import SwiftUI

struct ModalStructuredViewModifier: ViewModifier {
    @State var sheetContentHeight: CGFloat = 0
    
    func body(content: Content) -> some View {
        VStack {
            content
                .background {
                    GeometryReader { proxy in
                        Color.clear
                            .task {
                                sheetContentHeight = proxy.size.height
                            }
                    }
                }
                .fixedSize(horizontal: false, vertical: true)
        }
        .presentationDetents([.height(sheetContentHeight + 50.0)])
        .presentationDragIndicator(.visible)
        .presentationCornerRadius(36.0)

    }
}

public extension View {
    func presizedModalSheet<Item: Identifiable, Content: View>(item bindingItem: Binding<Item?>, content: @escaping (Item) -> Content) -> some View {
        self
            .sheet(item: bindingItem) { bindingItem in
                content(bindingItem)
                    .modifier(ModalStructuredViewModifier())
            }
    }
    
    func presizedModalSheet<Content: View>(isPresented: Binding<Bool>, content: @escaping () -> Content) -> some View {
        self
            .sheet(isPresented: isPresented) {
                content()
                    .modifier(ModalStructuredViewModifier())
            }
            
    }
}


