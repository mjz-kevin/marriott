//
//  CodeGuardsScreen.swift
//  DragonApp
//
//  Created by layne on 2026/4/1.
//

#if DEBUG

import Common
import CommonUI
import SwiftUI

struct CodeGuardsScreen: View {
    var body: some View {
        List {
            ForEach(CodeGuards.allCases, id: \.self) {
                Toggle($0.rawValue, isOn: binding(for: $0))
            }
        }
        .navigationTitle(DebugSettingsType.codeGuards.label)
    }
    
    private func binding(for item: CodeGuards) -> Binding<Bool> {
        Binding(
            get: { item.isEnabled },
            set: { newValue in
                UserDefaults.standard.set(newValue, forKey: item.key)
            }
        )
    }
}

#Preview {
    CodeGuardsScreen()
}

#endif
