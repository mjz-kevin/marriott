//
//  SwiftUIView.swift
//  Common
//
//  Created by Alan Downs on 10/17/24.
//

import SwiftUI
import CommonUI

struct ViewShadowExampleView: View {
    @Environment(\.colorScheme) private var colorScheme
    @State var preferredColorScheme: ColorScheme = .light
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                Button("Switch to \(colorScheme == .dark ? "Light" : "Dark")") {
                    switch colorScheme {
                    case .dark:
                        preferredColorScheme = .light
                    case .light:
                        preferredColorScheme = .dark
                    @unknown default:
                        break
                    }
                }
                
                ForEach(ViewShadowModifier.ShadowType.allCases, id: \.name) { shadowType in
                    HStack {
                        Text(shadowType.name)
                        
                        Spacer()
                        
                        Color.white
                            .frame(width: 50, height: 50)
                            .shadow(type: shadowType)
                            .padding()
                    }
                }
                
                Spacer()
            }
        }
        .padding()
        .preferredColorScheme(preferredColorScheme)
    }
}

#Preview {
    ViewShadowExampleView()
}

// MARK: - Shadow Token Name Extension
fileprivate extension ViewShadowModifier.ShadowType {
    var name: String {
        switch self {
        case .shadow01:
            return "shadow-01"
        case .shadow02:
            return "shadow-02"
        case .shadow03:
            return "shadow-03"
        case .shadow04:
            return "shadow-04"
        case .shadow05:
            return "shadow-05"
        case .none:
            return "none"
        }
    }
}
