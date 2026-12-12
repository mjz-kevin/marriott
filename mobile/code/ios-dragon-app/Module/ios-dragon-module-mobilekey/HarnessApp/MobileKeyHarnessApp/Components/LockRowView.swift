import CommonUI
import MarriottMobileKey
import SwiftUI

struct LockRowView: View {
    let lock: LockInfo

    var body: some View {
        HStack(spacing: .space.medium) {
            Image(systemName: "lock.fill")
                .foregroundStyle(.theme.icon.default)

            VStack(alignment: .leading, spacing: .space.small) {
                Text(lock.name)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)

                if let confirmationNumber = lock.confirmationNumber {
                    Text("Confirmation: \(confirmationNumber)")
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.alternate)
                }

                Text("RSSI: \(lock.rssi) dBm")
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
            }

            Spacer()

            DistanceBadge(distance: lock.distance)
        }
        .padding(.space.medium)
        .background(.theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
    }
}

struct DistanceBadge: View {
    let distance: LockDistance

    var body: some View {
        Text(distance.localizedStringResource)
            .textStyle(.bodySmall)
            .padding(.space.small)
            .background(backgroundColor)
            .foregroundStyle(.theme.text.defaultInverse)
            .clipShape(Capsule())
    }

    private var backgroundColor: Color {
        switch distance {
        case .immediate:
            return .green
        case .near:
            return .orange
        case .far:
            return .red
        }
    }
}

#Preview {
    VStack(spacing: .space.large) {
        LockRowView(lock: LockInfo(
            id: "1",
            name: "Room 101",
            rssi: -50,
            confirmationNumber: "ABC123"
        ))

        LockRowView(lock: LockInfo(
            id: "2",
            name: "Room 102",
            rssi: -70,
            confirmationNumber: nil
        ))

        LockRowView(lock: LockInfo(
            id: "3",
            name: "Room 103",
            rssi: -90,
            confirmationNumber: "XYZ789"
        ))
    }
    .padding()
}
