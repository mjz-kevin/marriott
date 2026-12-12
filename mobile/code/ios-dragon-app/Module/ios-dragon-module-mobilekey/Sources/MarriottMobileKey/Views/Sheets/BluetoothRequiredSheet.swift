import CommonUI
import SwiftUI

public struct BluetoothRequiredSheet: View {
    public init() {}

    public var body: some View {
        SystemRequirementSheet.bluetoothPermission {
            if let url = URL(string: UIApplication.openSettingsURLString) {
                UIApplication.shared.open(url)
            }
        }
    }
}

#Preview {
    BluetoothRequiredSheet()
}
