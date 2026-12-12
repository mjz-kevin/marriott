//
//  FilterChip.swift
//  CommonUI
//
//  figma-name: m-chip-filter
//  figma-type: molecule
//  figma-link: https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=21381-24501&m=dev
//  Created by Bain Kennedy on 10/23/24.
//
//

import SwiftUI


/// - Definition: Filter chips allow users to filter a returned dataset (e.g., a list of search results cards) or refine a search query before its run (e.g., flexible rates seach)
/// - Behavior: Tap a filter chip to open a selection modal where a user can select an option to filter results by (e.g. Points, Hightest to Lowest, etc.). When activated, the style of the filter chip updates to the active state and shows the user's selection within the chip.
///
///
public struct FilterChip: View {
    @Environment(\.colorTheme) var colorTheme
    
    var label: LocalizedStringResource
   
    var type: FilterChipType = .chip
    var state: FilterChipState = .active
    
    @Binding var toggle: Bool
    
//    @available(*, deprecated, message: "Use init(_ label: LocalizedStringResource, type: FilterChipType = .chip, state: FilterChipState = .inActive, toggle: Binding<Bool>) instead")
//    /// - Parameter label: The Text to display in the label
//    /// - Parameter type: (chip | dropdown) The type to display
//    /// - Parameter state: (inactive, active, or applied (with number)) State of the Chip
//    /// - Parameter toggle: Binding for toggling booleans (can be used to display a custom modal, or just turn something on)
//    public init(_ label: String, type: FilterChipType = .chip, state: FilterChipState = .inActive, toggle: Binding<Bool>) {
//        self.label = LocalizedStringResource(stringLiteral: label)
//        self.type = type
//        self.state = state
//        self._toggle = toggle
//    }
    
    /// - Parameter label: The Text to display in the label as a LocalizedStringResource
    /// - Parameter type: (chip | dropdown) The type to display
    /// - Parameter state: (inactive, active, or applied (with number)) State of the Chip
    /// - Parameter toggle: Binding for toggling booleans (can be used to display a custom modal, or just turn something on)
    public init(_ label: LocalizedStringResource, type: FilterChipType = .chip, state: FilterChipState = .inActive, toggle: Binding<Bool>) {
        self.label = label
        self.type = type
        self.state = state
        self._toggle = toggle
    }
        
    var borderColor: Color {
        isActive ? colorTheme.borderColor.actionBorder.colorValue : colorTheme.borderColor.borderDefault.colorValue
    }
    
    var backgroundColor: Color {
        isActive ? colorTheme.backgroundColor.actionTertiary.colorValue : .clear
    }
   
    
    var isActive: Bool {
        switch state {
        case .inActive: return false
        default: return true
        }
    }
    
    var isApplied: Bool {
        if case .applied = state {
            return true
        } else {
            return false
        }
    }
    
    var isDropdown: Bool {
        if case .dropdown = type {
            return true
        } else {
            return false
        }
    }
    
    public var body: some View {
        Button {
            self.toggle.toggle()
        } label: {
            HStack(spacing: 0) {
                if case .applied(let num) = state, let num {
                    Image(systemName: "\(num).circle.fill")
                        .font(.title3)
                        .padding(.leading, 4)
                }
                Text(label)
                    .padding(.vertical, isActive ? 9 : 10)
                    .padding(.leading, isApplied ? 4 : 12)
                    .padding(.trailing, isDropdown ? 2 : 12)
                if case .dropdown = type {
                    Image(icon: .system(type: .arrow_down))
                        .padding(.trailing, 6)
                }
            }

        }
        
        .textStyle(.buttonSmall)
        .tint(colorTheme.textColor.defaultText.colorValue)
        .background(isActive ? colorTheme.backgroundColor.actionTertiary.colorValue : .clear)
        .cornerRadius(BorderStyleModifier.BorderRadius.borderRadiusMedium.radius)
        .overlay {
            EmptyView()
                .border(color: borderColor, borderStyle: .borderStyleSolid, borderWidth: .borderWidthThin, borderRadius: .borderRadiusMedium)
        }
        
    }
    
    public enum FilterChipType {
        case chip
        case dropdown
    }
    
    public enum FilterChipState {
        case active
        case inActive
        case applied(number: Int?)
    }
}

#Preview {
    @Previewable @State var present: Bool = false
    @Previewable @State var bottomPresent: Bool = false
    
    @Previewable @State var stepperCount: Int = 3
    VStack(spacing: 20) {
        FilterChip(LocalizedStringResource(stringLiteral: "Filter"), type: .chip, state: .inActive, toggle: $present)
        FilterChip(LocalizedStringResource(stringLiteral: "Filter"), type: .chip, state: .active, toggle: $present)
        SelectionChip(LocalizedStringResource(stringLiteral: "Filter"), isSelected: .constant(true))
        FilterChip(LocalizedStringResource(stringLiteral: "Filter"), type: .dropdown, state: .inActive, toggle: $present)
        FilterChip(LocalizedStringResource(stringLiteral: "Filter"), type: .dropdown, state: .active, toggle: $present)
        FilterChip(LocalizedStringResource(stringLiteral: "Filter"), type: .dropdown, state: .applied(number: stepperCount), toggle: $present)
        
        ScrollView {
            HStack {
                FilterChip(LocalizedStringResource(stringLiteral: "Filter"), type: .chip, state: .inActive, toggle: $bottomPresent)
                FilterChip(LocalizedStringResource(stringLiteral: "Filter"), type: .chip, state: .active, toggle: $bottomPresent)
                FilterChip(LocalizedStringResource(stringLiteral: "Filter"), type: .dropdown, state: .inActive, toggle: $bottomPresent)
                FilterChip(LocalizedStringResource(stringLiteral: "Filter"), type: .dropdown, state: .active, toggle: $bottomPresent)
                FilterChip(LocalizedStringResource(stringLiteral: "Filter"), type: .dropdown, state: .applied(number: stepperCount), toggle: $present)
            }
        }
        .padding(.top, 50)
    }
    .fullScreenCover(isPresented: $present) {
        VStack {
            Button {
                present.toggle()
            } label: {
                Text("Remove Full Sheet")
            }
            
            Stepper("Stepper: \(stepperCount)", value: $stepperCount, in: 1...10)
        }
    }
    .sheet(isPresented: $bottomPresent) {
        Text("Bottom Present")
    }
    

}
