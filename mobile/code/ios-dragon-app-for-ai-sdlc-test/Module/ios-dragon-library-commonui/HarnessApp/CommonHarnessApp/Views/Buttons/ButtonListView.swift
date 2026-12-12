//
//  ButtonList.swift
//  CommonHarnessApp
//
//  Created by Bain Kennedy on 10/28/24.
//

import SwiftUI

enum ButtonTypes: String, CaseIterable {
    case overlayButton = "Overlay Button"
    // add primary button for identifying
    case primaryButton = "Primary Button"
}

struct ButtonListView: View {
    
    var body: some View {
        List {
            ForEach(ButtonTypes.allCases, id: \.self) { buttonType in
                NavigationLink(value: buttonType, label: { Text(buttonType.rawValue)
                })
            }
            
        }
        .navigationTitle("Button List")
        .navigationDestination(for: ButtonTypes.self) { buttonType in
            switch buttonType {
            case .overlayButton:
                OverlayButtonView()
            case .primaryButton:
                PrimaryButtonView()
            }
        }
    }
}

#Preview {
    NavigationStack {
        ButtonListView()
    }
}
