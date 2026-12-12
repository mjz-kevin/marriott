//
//  HorizontalProgressView.swift
//  UXLHarnessApp
//
//  Created by James Kennedy on 2/11/25.
//

import SwiftUI

struct HorizontalProgressView: View {
    let dotCount: Int = 5
    
    var body: some View {
        
            
        PhaseAnimator([1, 2, 3, 4, 5]) { phase in
            HStack(spacing: 2) {
                ForEach(1...dotCount, id: \.self) { index in
                    Circle()
                        .frame(width: 10, height: 10)
                        .opacity(index == phase ? 0.5 : 0.25)
                        .scaleEffect(index == phase ? 0.6 : 0.4)
                        .animation(.linear, value: true)
                }
            }
            
        } animation: { _ in
            .bouncy(duration: 0.15)
        }
    }
    
    func delay(index: Int) -> Double {
        return 0.4 * Double(index)
    }
}

#Preview {
    HorizontalProgressView()
}
