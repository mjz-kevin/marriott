import CommonUI
import SwiftUI

struct PluginPicker: View {
    @Binding var selectedPlugin: PluginType

    var body: some View {
        Picker("Plugin", selection: $selectedPlugin) {
            ForEach(PluginType.allCases) { plugin in
                Text(plugin.rawValue)
                    .tag(plugin)
            }
        }
        .pickerStyle(.segmented)
    }
}

#Preview {
    @Previewable @State var selected: PluginType = .onity

    VStack(spacing: .space.large) {
        PluginPicker(selectedPlugin: $selected)

        Text("Selected: \(selected.rawValue)")
            .textStyle(.bodyMedium)
            .foregroundStyle(.theme.text.default)
    }
    .padding()
}
