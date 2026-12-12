//
//  SwiftUIView.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/6/26.
//

import SwiftUI

struct DashedLine: Shape {
    func path(in rect: CGRect) -> Path {
        var path = Path()
        let pointSize = CGSize(width: 1, height: 1)
        for i in 0..<Int(rect.width) / 6 {
            let pointOrigin = CGPoint(x: i * 6, y: 0)
            path.addEllipse(in: CGRect(origin: pointOrigin, size: pointSize))
        }
        return path
    }
}

#Preview {
    DashedLine()
        .fill(.black)
        .frame(height: 1)
        .frame(maxWidth: .infinity)
}
