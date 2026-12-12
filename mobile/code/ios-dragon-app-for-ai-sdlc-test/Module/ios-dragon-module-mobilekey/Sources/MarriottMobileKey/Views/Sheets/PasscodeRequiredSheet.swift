import CommonUI
import SwiftUI

public struct PasscodeRequiredSheet: View {
    public init() {}

    public var body: some View {
        SystemRequirementSheet.passcode {
            // User acknowledges they need to set a passcode
            // They will navigate to Settings manually
        }
    }
}

#Preview {
    PasscodeRequiredSheet()
}
