import CommonUI
import OSLog
import SwiftUI

private let pickerLog = Logger(subsystem: "com.marriott.mobilekey.harness", category: "PropertyPicker")

/// Picker for selecting test properties in lower environments
struct TestPropertyPicker: View {
    @Binding var selectedProperty: TestProperty?
    let onSelect: (TestProperty) -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text("Test Properties (Non-Prod)")
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: .space.medium) {
                    ForEach(TestProperty.all) { property in
                        PropertyChip(
                            property: property,
                            isSelected: selectedProperty?.id == property.id,
                            onTap: {
                                selectedProperty = property
                                onSelect(property)
                            }
                        )
                    }
                }
                .padding(.space.small)
            }
            .background(.theme.background.card)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        }
    }
}

// MARK: - Property Chip

private struct PropertyChip: View {
    let property: TestProperty
    let isSelected: Bool
    let onTap: () -> Void

    var body: some View {
        Button(action: onTap) {
            Text(property.propertyCode)
                .textStyle(.bodyMedium)
                .foregroundStyle(isSelected ? Color.white : Color.primary)
                .padding(.horizontal, .space.large)
                .padding(.vertical, .space.medium)
                .background(isSelected ? vendorColor : Color.clear)
                .clipShape(Capsule())
                .overlay(
                    Capsule()
                        .strokeBorder(vendorColor, lineWidth: isSelected ? 0 : 1)
                )
        }
        .buttonStyle(.plain)
    }

    private var vendorColor: Color {
        switch property.vendor {
        case .onity:
            return .blue
        case .ving:
            return .green
        case .saflok:
            return .purple
        case .mock:
            return .orange
        }
    }
}

#Preview {
    @Previewable @State var selectedProperty: TestProperty? = TestProperty.all.first

    TestPropertyPicker(selectedProperty: $selectedProperty) { property in
        pickerLog.debug("Selected: \(property.propertyName)")
    }
    .padding()
}
