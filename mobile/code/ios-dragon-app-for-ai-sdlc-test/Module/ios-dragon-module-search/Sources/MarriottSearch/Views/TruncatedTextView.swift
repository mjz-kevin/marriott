//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/16.
//  

import CommonUI
import SwiftUI

struct TruncatedText: View {
    let content: String
    let lineLimit: Int
    @Binding var isNeedTruncated: Bool
    let isTruncated: Bool
    
    @State private var origionalHeight = 0.0
    @State private var limitedHeight = 0.0
    
    init(_ content: String, lineLimit: Int, isNeedTruncated: Binding<Bool>, isTruncated: Bool) {
        self.content = content
        self.lineLimit = lineLimit
        _isNeedTruncated = isNeedTruncated
        self.isTruncated = isTruncated
    }
    
    var body: some View {
        ZStack {
            Text(content)
                .lineLimit(isTruncated ? lineLimit : nil)
                .onGeometryChange(for: Double.self) { proxy in
                    proxy.size.height
                } action: { newValue in
                    limitedHeight = newValue
                }
                .layoutPriority(isNeedTruncated ? isTruncated ? 1 : 0 : 0)
            Text(content)
                .fixedSize(horizontal: false, vertical: true)
                .onGeometryChange(for: Double.self) { proxy in
                    proxy.size.height
                } action: { newValue in
                    origionalHeight = newValue
                }
                .hidden()
        }
        .onAppear {
            isNeedTruncated = origionalHeight > limitedHeight
        }
    }
}
