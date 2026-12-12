//
//  SwiftUIView.swift
//  MarriottShop
//
//  Created by mai092 on 2025/5/28.
//

import SwiftUI

public struct TextInputSelect<V: Hashable>: View {
    @Environment(\.colorTheme) var colorTheme
    //TODO: Error handling
    enum InputState: Equatable {
        case normal(_ value: V?)
        case error
        case expanded
    }

    @State private var state: InputState = .normal(nil)
    private var showSheet: Binding<Bool> {
        Binding(
            get: {
                if case .expanded = state { return true }
                return false
            },
            set: { newValue in
                state = newValue ? .expanded : .normal(value)
            }
        )
    }

    @Binding var value: V?
    let options: [Option]
    let title: String

    public init(title: String, options: [Option], value: Binding<V?>) {
        self.title = title
        self._value = value
        self.options = options
    }

    public var body: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            selectionBox
            if case .error = state {
                errorContent
            }
        }
        .sheetAdaptable(isPresented: showSheet) {
            SelectionSheet(options: options, value: $value)
        }
    }

    private var selectionBox: some View {
        HStack(spacing: .space.medium) {
            selectionContent
            Image(icon: .system(type: isEditing ? .arrow_up : .arrow_down))
                .padding(.trailing, .space.large)
        }
        .frame(height: 56)
        .border(color: colorTheme.borderColor.actionBorder.colorValue, borderStyle: .borderStyleSolid, borderWidth: .borderWidthThin, borderRadius: .borderRadiusLarge)
        .contentShape(Rectangle())
        .onTapGesture {
            showSheet.wrappedValue = true
        }
    }

    private var selectionContent: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(title)
                .foregroundStyle(.theme.text.alternate)
                .textStyle(selectedOption == nil ? .bodySmall : .bodyExtraSmall)
                .lineLimit(1)
                .padding(.leading, .space.large)
                .animation(.easeInOut, value: selectedOption)
            if let selectedOption {
                Text(selectedOption.label)
                    .foregroundStyle(.theme.text.default)
                    .textStyle(.bodySmall)
                    .lineLimit(1)
                    .padding(.leading, .space.large)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var isEditing: Bool {
        state == .expanded
    }

    private var selectedOption: Option? {
        return options.first { $0.value == value }
    }

    private var errorContent: some View {
        HStack(spacing: .space.small) {
            Image(icon: .system(type: .information))
                .resizable()
                .frame(width: 16, height: 16)
            Text("Error message text")
        }
        .textStyle(.bodyExtraSmall)
        .foregroundStyle(.theme.text.error)
    }

    private struct SelectionSheet: View {
        @Environment(\.dismiss) private var dismiss
        let options: [Option]
        @State private var selectedOption: Option?
        @Binding var value: V?

        var body: some View {
            VStack(spacing: 0) {
                toolBar
                Picker("", selection: $selectedOption) {
                    ForEach(options) { option in
                        Text(option.label)
                            .tag(option)
                    }
                }
                .pickerStyle(.wheel)
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .onAppear {
                if let value = value {
                    selectedOption = options.first(where: { $0.value == value })
                } else {
                    selectedOption = options.first
                }
            }
        }

        var toolBar: some View {
            HStack(spacing: 28) {
                Spacer()

                Button {
                    value = selectedOption?.value
                    dismiss()
                } label: {
                    Text("完成")
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                }
            }
            .frame(height: 42)
        }
    }

    public struct Option: Hashable, Identifiable {
        public var id: V {
            value
        }

        let label: String
        let value: V

        public init(label: String, value: V) {
            self.label = label
            self.value = value
        }
    }
}

#Preview {
    @Previewable @State var value: Int? = nil

    TextInputSelect(
        title: "Child 1 age",
        options: [
            .init(label: "0-12 months", value: 1),
            .init(label: "1 month", value: 2),
            .init(label: "2 month", value: 3),
        ],
        value: $value
    )
    .padding(.space.large)
    .previewLocale()
}
