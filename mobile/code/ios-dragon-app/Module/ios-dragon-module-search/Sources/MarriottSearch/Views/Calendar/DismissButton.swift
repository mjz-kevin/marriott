//
//  DismissButton.swift
//  MarriottSearch
//
//  Created by Ethan on 2026/1/22.
//

import SwiftUI
import CommonUI

struct DismissButton: View {
    @Environment(\.dismiss) var dismiss
    
    var body: some View {
        Button { dismiss() } label: {
            Image.icon(.system(type: .clear), size: .medium, color: .default)
        }
    }
}
