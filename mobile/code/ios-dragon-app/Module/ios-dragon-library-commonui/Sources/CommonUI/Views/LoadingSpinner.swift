//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 3/25/25.
//

import SwiftUI

struct InfiniteLoadingStyle: ProgressViewStyle {

    func makeBody(configuration: Configuration) -> some View {
        let fractionCompleted = configuration.fractionCompleted ?? 0

        return ZStack {
            Image(icon: .system(type: .spinner))
                .resizable()
                .rotationEffect(.degrees(360.0 * fractionCompleted))
        }
    }
}

public struct LoadingSpinner: View {
    private let size: CGFloat
    @State private var progress: Double = 0.0

    public init(size: CGFloat = 24) {
        self.size = size
    }
    
    public var body: some View {
        ProgressView(value: progress, total: 1.0)
            .progressViewStyle(InfiniteLoadingStyle())
            .frame(width: size, height: size)
            .contentShape(Rectangle())
            .onAppear {
                withAnimation(.linear(duration: 1.0).repeatForever(autoreverses: false)) {
                    self.progress = 1.0
                }
            }
    }
}

#Preview {
    LoadingSpinner()
}
