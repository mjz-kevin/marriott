//
//  SwiftUIView.swift
//  Common
//
//  Created by Alan Downs on 10/16/24.
//

import SwiftUI
import CommonUI

struct OpacityExampleView: View {
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 4) {
                ForEach(Color.Opacity.allCases, id: \.self) { opacity in
                    HStack {
                        Text("\(opacity.rawValue)")
                        
                        Spacer()
                        
                        Color.blue
                            .opacity(from: opacity)
                            .frame(width: 50, height: 50)
                    }
                }
            }
            .padding()
        }
    }
}

#Preview {
    OpacityExampleView()
}
