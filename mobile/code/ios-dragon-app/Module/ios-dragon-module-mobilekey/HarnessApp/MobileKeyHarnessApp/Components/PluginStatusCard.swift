import CommonUI
import SwiftUI

struct PluginStatusCard: View {
    let vendor: String
    let initialized: Bool
    let registered: Bool

    var body: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text(vendor)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            VStack(alignment: .leading, spacing: .space.small) {
                StatusIndicator(isActive: initialized, label: "Initialized")
                StatusIndicator(isActive: registered, label: "Registered")
            }
        }
        .padding(.space.large)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(.theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
    }
}

#Preview {
    VStack(spacing: .space.large) {
        PluginStatusCard(vendor: "Onity", initialized: true, registered: true)
        PluginStatusCard(vendor: "Ving", initialized: true, registered: false)
        PluginStatusCard(vendor: "Mock", initialized: false, registered: false)
    }
    .padding()
}
