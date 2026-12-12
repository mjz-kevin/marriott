//
//  CompactGeometryReader.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/8/29.
//  

import SwiftUI
import CommonUI

struct CompactGeometryReader<Content> : View where Content : View {
    @State var size: CGSize? = nil
    let content: (GeometryProxy) -> Content
    
    init(@ViewBuilder content: @escaping (GeometryProxy) -> Content) {
        self.content = content
    }
    
    var body: some View {
        GeometryReader { proxy in
            content(proxy)
                .onFrameChange(coordinateSpace: .local) { rect in
                    size = rect.size
                }
        }
        .frame(width: size?.width, height: size?.height)
    }
}
