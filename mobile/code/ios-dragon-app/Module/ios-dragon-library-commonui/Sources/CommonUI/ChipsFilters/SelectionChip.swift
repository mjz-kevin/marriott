//
//  SelectionChip.swift
//  CommonUI
//
//  figma-name: m-chip-filter
//  figma-type: molecule
//  figma-link: https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=21381-24501&m=dev
//  Created by Bain Kennedy on 10/23/24.
//

import SwiftUI

///
public struct SelectionChip: View {
    @Environment(\.colorTheme) var colorTheme
    
    var label: LocalizedStringResource
    @Binding var isSelected: Bool
    
    var borderColor: Color {
        isSelected ? colorTheme.borderColor.actionBorder.colorValue : .clear
    }
    
//    @available(*, deprecated, message: "Use init(_ label: LocalizedStringResource, isSelected: Binding<Bool>) instead")
//    /// - Parameter label: The Text you want to display
//    /// - Parameter isSelected: Binding for Boolean
//    public init(_ label: String, isSelected: Binding<Bool>) {
//        self.label = LocalizedStringResource(stringLiteral: label)
//        self._isSelected = isSelected
//    }
    
    /// - Parameter label: The Text you want to display
    /// - Parameter isSelected: Binding for Boolean
    public init(_ label: LocalizedStringResource, isSelected: Binding<Bool>) {
        self.label = label
        self._isSelected = isSelected
    }
    
    public var body: some View {
        Button {
            withAnimation {
                isSelected.toggle()
            }
        } label: {
            HStack(spacing: 4) {
                if isSelected {
                    Image(icon: .system(type: .check))
                        .resizable()
                        .frame(width: 16, height: 16)

                }
                Text(label)
            }

        }
        .padding(.vertical, isSelected ? 9 : 10)
        .padding(.horizontal, isSelected ? 12 : 22)
        
        .textStyle(.buttonSmall)
        .tint(colorTheme.textColor.defaultText.colorValue)
        .background(colorTheme.backgroundColor.actionTertiary.colorValue)
        .cornerRadius(BorderStyleModifier.BorderRadius.borderRadiusMedium.radius)
        .overlay {
            EmptyView()
                .border(color: borderColor, borderStyle: .borderStyleSolid, borderWidth: .borderWidthThin, borderRadius: .borderRadiusMedium)
        }
        
    }
}


#Preview {
    @Previewable @State var isSelected1: Bool = false
    @Previewable @State var isSelected2: Bool = true
    
    
    
    VStack {
        SelectionChip(LocalizedStringResource(stringLiteral: "Selection Chip"), isSelected: $isSelected1)
        SelectionChip(LocalizedStringResource(stringLiteral: "Selection Chip"), isSelected: !$isSelected1)
        SelectionChip(LocalizedStringResource(stringLiteral: "Coffee - Regular"), isSelected: $isSelected2)
        SelectionChip(LocalizedStringResource(stringLiteral: "Coffee - Regular"), isSelected: !$isSelected2)
        Spacer()
        HStack {
            SelectionChip(LocalizedStringResource(stringLiteral: "Selection Chip"), isSelected: $isSelected1)
            SelectionChip(LocalizedStringResource(stringLiteral: "Coffee - Regular"), isSelected: $isSelected2)
        }
        Spacer()
    }
}


prefix func ! (value: Binding<Bool>) -> Binding<Bool> {
    Binding<Bool>(
        get: { !value.wrappedValue },
        set: { value.wrappedValue = !$0 }
    )
}
