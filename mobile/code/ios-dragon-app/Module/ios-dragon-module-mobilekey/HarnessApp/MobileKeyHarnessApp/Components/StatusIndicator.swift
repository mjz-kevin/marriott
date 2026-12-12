import CommonUI
import SwiftUI

struct StatusIndicator: View {
    let isActive: Bool
    let label: String

    var body: some View {
        HStack(spacing: .space.medium) {
            Text(label)
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.default)

            Spacer()

            Image(systemName: isActive ? "checkmark.circle.fill" : "circle")
                .foregroundStyle(isActive ? .theme.icon.actionSuccess : .theme.icon.alternate)
        }
    }
}

#Preview {
    VStack(spacing: .space.large) {
        StatusIndicator(isActive: true, label: "Initialized")
        StatusIndicator(isActive: false, label: "Registered")
    }
    .padding()
}
