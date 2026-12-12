//
//  JSONValueView.swift
//  DragonApp
//

#if DEBUG

import SwiftUI

struct JSONValueRow: View {
    let key: String
    let value: JSONValue
    let path: String

    var body: some View {
        switch value {
        case .object(let dictionary):
            objectRow(dictionary)
        case .array(let values):
            arrayRow(values)
        case .string(let string):
            stringRow(string)
        case .number(let number):
            scalarRow(content: JSONValue.formatNumber(number))
        case .bool(let bool):
            boolRow(bool)
        case .null:
            scalarRow(content: nil)
        }
    }

    @ViewBuilder
    private func objectRow(_ dictionary: [String: JSONValue]) -> some View {
        DisclosureGroup {
            ForEach(dictionary.keys.sorted(), id: \.self) { childKey in
                JSONValueRow(
                    key: childKey,
                    value: dictionary[childKey] ?? .null,
                    path: "\(path).\(childKey)"
                )
            }
        } label: {
            Label {
                LabeledContent(key, value: dictionary.keys.count.formatted(.number))
            } icon: {
                Image(systemName: "ellipsis.curlybraces")
            }
        }
    }

    @ViewBuilder
    private func arrayRow(_ values: [JSONValue]) -> some View {
        DisclosureGroup {
            ForEach(Array(values.enumerated()), id: \.offset) { index, element in
                JSONValueRow(
                    key: "\(index)",
                    value: element,
                    path: "\(path)[\(index)]"
                )
            }
        } label: {
            Label {
                LabeledContent(key, value: values.count.formatted(.number))
            } icon: {
                Image(systemName: "list.bullet")
            }
        }
    }
    
    @ViewBuilder
    private func boolRow(_ flag: Bool) -> some View {
        Label {
            Toggle(key, isOn: .constant(flag))
                .disabled(true)
        } icon: {
            Image(systemName: "togglepower")
        }
    }
    
    @ViewBuilder
    private func stringRow(_ string: String) -> some View {
        Group {
            if let url = string.httpURL {
                Label {
                    LabeledContent(key) {
                        Link(string, destination: url)
                            .multilineTextAlignment(.trailing)
                    }
                } icon: {
                    Image(systemName: "link")
                }
            } else {
                scalarRow(content: string)
            }
        }
        .swipeActions {
            Button("复制") {
                UIPasteboard.general.string = string
            }
        }
    }

    @ViewBuilder
    private func scalarRow(
        content: String?
    ) -> some View {
        if let content {
            Label {
                LabeledContent(key, value: content)
            } icon: {
                Image(systemName: "character")
            }
        } else {
            Label {
                LabeledContent(key, value: "null")
            } icon: {
                Image(systemName: "nosign")
            }
        }
    }
}

private extension JSONValue {
    var isString: Bool {
        if case .string = self { return true }
        return false
    }

    var isScalar: Bool {
        switch self {
        case .string, .number, .bool, .null:
            return true
        case .array, .object:
            return false
        }
    }
}

#endif
