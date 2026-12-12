import CommonUI
import MarriottMobileKey
import SwiftUI
import OSLog

struct KeyRowView: View {
    let key: MobileKey
    let onUnlock: () -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            HStack {
                VStack(alignment: .leading, spacing: .space.small) {
                    Text("Confirmation: \(key.confirmationNumber)")
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(.theme.text.default)

                    if let roomNumber = key.roomNumber {
                        Text("Room: \(roomNumber)")
                            .textStyle(.bodySmall)
                            .foregroundStyle(.theme.text.alternate)
                    }
                }

                Spacer()

                Button(action: onUnlock) {
                    Label("Unlock", systemImage: "lock.open")
                }
                .buttonStyle(.borderedProminent)
                .disabled(key.isExpired)
            }

            HStack(spacing: .space.medium) {
                Text("Expires: \(key.expirationDate, style: .date)")
                    .textStyle(.bodySmall)
                    .foregroundStyle(key.isExpired ? .theme.text.error : .theme.text.alternate)

                if key.isExpired {
                    Image(systemName: "exclamationmark.triangle.fill")
                        .foregroundStyle(Color.red)
                }
            }
        }
        .padding(.space.medium)
        .background(.theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
    }
}

#Preview {
    VStack(spacing: .space.large) {
        KeyRowView(key: .mock, onUnlock: { Logger.mobileKey.debug("Unlock!") })
        KeyRowView(key: .mockExpired, onUnlock: { Logger.mobileKey.debug("Unlock!") })
    }
    .padding()
}
