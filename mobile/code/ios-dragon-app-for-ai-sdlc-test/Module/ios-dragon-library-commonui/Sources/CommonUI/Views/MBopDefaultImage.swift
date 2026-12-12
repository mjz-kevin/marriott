//
//  MBopDefaultImage.swift
//  CommonUI
//
//  Created by John Suarez on 9/29/25.
//
import SwiftUI

public struct MBopDefaultImage: View {
    let index: Int
    
    public init(index: Int) {
        self.index = index
    }
    
    public var body: some View {
        Image("DefaultImages/mbop_default_\(index < 4 ? index + 1 : 4)", bundle: .module)
            .resizable()
    }
}

#Preview {
    List {
        ForEach(0..<5, id: \.self) { i in
            Section("\(i)") {
                MBopDefaultImage(index: i)
                    .aspectRatio(contentMode: .fit)
                    .listRowInsets(.init())
            }
        }
    }
}
