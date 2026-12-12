//
//  Dropdown.swift
//  CommonUI
//
//  figma-name: a-control-dropdown
//  figma-type: molecule
//  figma-link: https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=8319-3936&node-type=rounded_rectangle&m=dev
//  Created by Bain Kennedy on 10/24/24.
//

import SwiftUI

/// A Dropdown, that exposes a Picker below it
///
public struct Dropdown<T: Hashable & CustomStringConvertible>: View {
    let label: String
    let items: [T]
    
    @Binding var selection: T
    
    @State private var isActive: Bool = false
    
    /// - Parameter label: The string to show for the dropdown component
    public init(_ label: String = "", items: [T], selection: Binding<T>) {
        self.label = label
        self.items = items
        self._selection = selection
    }
    
    public var body: some View {
        VStack(spacing: 15) {
            HStack {
                if !label.isEmpty {
                    Text(label)
                    Spacer()
                }
                Button {
                    withAnimation { isActive.toggle() }
                } label: {
                    HStack {
                        Text(selection.description)
                            .lineLimit(1)
                        Image(systemName: "chevron.down")
                            .rotationEffect(.degrees(isActive ? 180 : 0))
                    }
                }
            }
            .zIndex(0)
             
            if isActive {
                VStack {
                    Divider()
                    Picker(label, selection: $selection) {
                        ForEach(items, id: \.self) { item in
                            Text(item.description)
                                .tag(item)
                        }
                    }
                    .labelsHidden()
                    .pickerStyle(.wheel)
                }
                .scaleEffect(1.0)
                .zIndex(1)

            }
        }
    }
}

#Preview {
    @Previewable @Environment(\.colorTheme) var colorTheme
    @Previewable @State var hotelBrandColors: Color.HotelBrand = .acHotels
    @Previewable @State var icon: Icon.Hospitality = .accessibility
    
    VStack {
        Dropdown("Brand Colors", items: Color.HotelBrand.allCases, selection: $hotelBrandColors)
            .padding()
            .background(colorTheme.backgroundColor.baseBackground.colorValue)
            .clipShape(RoundedRectangle(cornerRadius: 10))
            .textStyle(.bodySmall)
        HStack(alignment: .top, spacing: 10) {
            Image(icon: .hospitality(type: icon))
                .frame(width: 16, height: 16)
            Dropdown("Hospitality Icons", items: Icon.Hospitality.allCases.sorted(by: { $0.rawValue < $1.rawValue }), selection: $icon)
                
                
        }
        .padding()
        .background(colorTheme.backgroundColor.baseBackground.colorValue)
        .clipShape(RoundedRectangle(cornerRadius: 10))
        .textStyle(.bodySmall)
        
        
        Spacer()
    }
    
    .padding()
    .background(colorTheme.backgroundColor.cardBackground.colorValue)
    
}

extension Color.HotelBrand: Hashable, CustomStringConvertible {
    public var description: String {
        return self.rawValue
    }
}

extension Icon.Hospitality: Hashable, CustomStringConvertible {
    public var description: String {
        return self.rawValue
    }
}
