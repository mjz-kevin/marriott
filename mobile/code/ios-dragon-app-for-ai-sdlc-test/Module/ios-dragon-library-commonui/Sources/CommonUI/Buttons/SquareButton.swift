//
//  SquareButton.swift
//  CommonUI
//
//  figma-name: a-button-square
//  figma-type: atom
//  figma-link: https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=20909-7138&node-type=frame&m=dev

//  Created by Bain Kennedy on 10/29/24.
//

import SwiftUI

/// Square Button
/// Definition: Square buttons are typically used when multiple buttons are displayed side-by-side in a row or arranged in a column within a molecule or organism component.
/// Behavior: On tap, square buttons initiate app-specific actions that include the following:
/// * Open a new screen/page
/// * Open a modal
/// * Display a picker
/// * Display an action sheet
/// * Toggle a state (e.g., favorite hotel)
/// * Open native operating system functionality (e.g. Messaging app)
public struct SquareButton: View {
    @Environment(\.colorTheme) var colorTheme
   
    var icon: Icon
    var isSizeSmall: Bool = false
    var inverse: Bool = false
    
    var iconSize: CGFloat {
        isSizeSmall ? 16 : 24
    }
    
    var paddingSize: CGFloat {
        isSizeSmall ? 8 : 11
    }
    
    var action: () -> Void
    
    /// - Parameter icon: The Icon to use
    /// - Parameter isSizeSmall: Toggle between default size and small size
    /// - Parameter inverse: Show inverse background
    /// - Parameter action: What to do when button is pressed
    public init(icon: Icon, isSizeSmall: Bool = false, inverse: Bool = false, action: @escaping () -> Void) {
        self.icon = icon
        self.isSizeSmall = isSizeSmall
        self.inverse = inverse
        self.action = action
    }
    
    public var body: some View {
        Button {
            action()
        } label: {
            icon.image
                .resizable()
                .frame(width: iconSize, height: iconSize)
                .padding(paddingSize)
                .foregroundStyle(colorTheme.iconColor.iconDefaultInverse.colorValue)
                .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: .borderRadius.medium))
                .environment(\.colorScheme, inverse ? .light : .dark)
        }
    }
}


#Preview {
    @Previewable @Environment(\.colorScheme) var colorScheme
    @Previewable @State var favorited: Bool = false
    
    VStack {
        HStack(spacing: 20) {
            SquareButton(icon: .system(type: .arrow_back)) {
                print("Square Button")
            }
            
            SquareButton(icon: .system(type: .arrow_back), inverse: true) {
                print("Square Button")
            }
        }
        
        Divider()
        
        HStack(spacing: 20) {
            SquareButton(icon: .system(type: favorited ? .heart_filled : .heart_outline), isSizeSmall: true) {
                print("Heart Button")
                favorited.toggle()
            }
            
            SquareButton(icon: .system(type:  favorited ? .heart_filled : .heart_outline), isSizeSmall: true, inverse: true) {
                print("Heart Button")
                favorited.toggle()
            }
            
        }
    }
    .frame(maxWidth: .infinity, maxHeight: .infinity)
    .background(colorScheme == .dark ? Color(uiColor: .secondarySystemBackground) : Color(uiColor: .secondarySystemBackground))
    .ignoresSafeArea()
}
