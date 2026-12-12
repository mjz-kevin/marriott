//
//  SwiftUIView.swift
//  Common
//
//  Created by Alan Downs on 10/15/24.
//

import SwiftUI
import CommonUI

struct HotelBrandColorExampleView: View {
    @Environment(\.colorTheme) var theme: Theme
    @Environment(\.colorScheme) private var colorScheme
    @State var preferredColorScheme: ColorScheme = .light
    
    var body: some View {
        ScrollView(.vertical) {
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
                }.accessibilityIdentifier("switchColorSchemeButton")
                
                ForEach(Color.HotelBrand.allCases, id: \.self) { brand in
                    Text(brand.rawValue)
                    
                    ScrollView(.horizontal) {
                        HStack(spacing: 10) {
                            ForEach(Color.HotelBrand.BrandColor.allCases, id: \.self) { colorCategory in
                                brand.category(colorCategory)
                                    .frame(width: 50, height: 50)
                                    .cornerRadius(5)
                                    .overlay {
                                        RoundedRectangle(cornerRadius: 5)
                                            .stroke(theme.borderColor.borderDefault.colorValue, lineWidth: 1)
                                    }.accessibilityIdentifier("\(brand)-\(colorCategory)")
                            }
                            
                            Spacer()
                        }
                    }
                    
                    Divider()
                }
                
                Spacer()
            }
        }
        .padding()
        .preferredColorScheme(preferredColorScheme)
    }
}

#Preview {
    HotelBrandColorExampleView()
}
