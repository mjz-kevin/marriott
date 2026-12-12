//
//  DividedHStack.swift
//  CommonUI
//
//  Created by Ethan on 2026/2/28.
//

import SwiftUI

public struct DividedHStack<Content: View, Divider: View>: View {
    let spacing: CGFloat
    let content: Content
    let divider: Divider
    
    public init(spacing: CGFloat, @ViewBuilder content: () -> Content, @ViewBuilder divider: () -> Divider) {
        self.spacing = spacing
        self.content = content()
        self.divider = divider()
    }
    
    public var body: some View {
        _VariadicView.Tree(DividedHStackLayout(spacing: spacing, divider: divider)) {
            content
        }
    }
}

struct DividedHStackLayout<Divider: View>: _VariadicView_UnaryViewRoot {
    let spacing: CGFloat
    let divider: Divider
    
    @ViewBuilder
    func body(children: _VariadicView.Children) -> some View {
        HStack(spacing: spacing) {
            ForEach(Array(children.enumerated()), id: \.offset) { index, child in
                child
                if index < children.count - 1 {
                    divider
                }
            }
        }
    }
}

#Preview {
    DividedHStack(spacing: 10) {
        Text("1")
        Text("2")
        Text("3")
    } divider: {
        Color.red.frame(width: 2)
    }
    
    DividedHStack(spacing: 10) {
        Text("1")
        Text("2")
    } divider: {
        Color.red.frame(width: 2)
    }
    
    DividedHStack(spacing: 10) {
        Text("1")
    } divider: {
        Color.red.frame(width: 2)
    }
    
    DividedHStack(spacing: 10) {
        EmptyView()
    } divider: {
        Color.red.frame(width: 2)
    }
}
