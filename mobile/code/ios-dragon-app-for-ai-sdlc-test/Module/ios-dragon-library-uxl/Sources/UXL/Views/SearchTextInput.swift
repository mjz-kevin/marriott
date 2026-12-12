//
//  SearchTextInput.swift
//  UXL
//
//  Created by iwang632 on 2026/1/19.
//

import SwiftUI
import CommonUI

struct SearchTextInput: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss

    let searchIcon: Image
    @Binding var searchText: String
    
    init(searchIcon: Image = Image(systemName: "magnifyingglass"), searchText: Binding<String>) {
        self.searchIcon = searchIcon
        self._searchText = searchText
    }
    
    var body: some View {
        InputWrapper(title: .init(stringLiteral: ""), input: {
            HStack(space: .spaceMedium) {
                searchIcon
                    .resizable()
                    .frame(width: SpaceToken.spaceLarge.size, height: SpaceToken.spaceLarge.size)
                TextField("", text: $searchText)
                    .autocorrectionDisabled()
                    .tint(colorTheme.iconColor.iconDecorative.colorValue)
                    .accessibilityIdentifier("searchField")
                Spacer()
                cancelButton
            }
        })
    }
    
    @ViewBuilder
    var cancelButton: some View {
        Button {
            dismiss()
        } label: {
            Text(.LookupPickerInput.cancelText)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
        }
        .accessibilityIdentifier("cancelButton")
    }
}

#Preview(traits: .chinese) {
    @Previewable @State var searchText: String = "sn"
    VStack {
        SearchTextInput(
            searchText: $searchText
        )
    }
    .appMargin()
}
