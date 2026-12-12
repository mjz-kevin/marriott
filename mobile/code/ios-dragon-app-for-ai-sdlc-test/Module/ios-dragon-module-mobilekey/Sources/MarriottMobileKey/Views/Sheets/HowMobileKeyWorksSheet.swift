import CommonUI
import SwiftUI

public struct HowMobileKeyWorksSheet: View {
    public init() {}
    @Environment(\.dismiss) private var dismiss

    public var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: .space.large) {
                    ForEach(FAQItem.allFAQs) { item in
                        FAQRow(item: item)
                    }
                }
                .padding(.space.large)
            }
            .navigationTitle("How Mobile Key Works")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button("Done") {
                        dismiss()
                    }
                }
            }
        }
    }
}

// MARK: - FAQ Row Component
struct FAQRow: View {
    let item: FAQItem
    @State private var isExpanded: Bool = false

    var body: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Button(action: {
                withAnimation {
                    isExpanded.toggle()
                }
            }) {
                HStack(spacing: .space.medium) {
                    Text(item.question)
                        .textStyle(.bodyMedium)
                        .foregroundStyle(.theme.text.default)
                        .multilineTextAlignment(.leading)

                    Spacer()

                    Image(systemName: isExpanded ? "chevron.up" : "chevron.down")
                        .foregroundStyle(.theme.icon.alternate)
                }
            }

            if isExpanded {
                Text(item.answer)
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.alternate)
                    .transition(.opacity)
            }
        }
        .padding(.space.medium)
        .background(.theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
    }
}

// MARK: - FAQ Item Model
struct FAQItem: Identifiable {
    let id = UUID()
    let question: String
    let answer: String

    static let allFAQs: [FAQItem] = [
        FAQItem(
            question: "What is Mobile Key?",
            answer: "Mobile Key allows you to use your smartphone to unlock your hotel room door instead of a traditional key card. Simply open the app near your door and your room will unlock automatically."
        ),
        FAQItem(
            question: "How do I get my Mobile Key?",
            answer: "Your Mobile Key is automatically issued when you check in for your reservation. You'll need to enter your confirmation number and property code in the app to retrieve your key."
        ),
        FAQItem(
            question: "Why isn't my key working?",
            answer: "Make sure Bluetooth is enabled on your device and you have a device passcode set. Also ensure you're within range of your room door (about 3-6 feet). If issues persist, try syncing your keys again or contact the front desk."
        ),
        FAQItem(
            question: "Do I need internet to use Mobile Key?",
            answer: "You need internet to initially download your key, but once downloaded, you can unlock your door without an internet connection. The unlock happens via Bluetooth."
        ),
        FAQItem(
            question: "Can I share my Mobile Key?",
            answer: "Some hotels allow you to share your Mobile Key with other guests in your party. Check with your hotel to see if this feature is available for your reservation."
        ),
        FAQItem(
            question: "What if my phone dies?",
            answer: "If your phone battery dies, you won't be able to use Mobile Key. It's recommended to visit the front desk to get a physical key card as a backup, or keep your phone charged."
        ),
        FAQItem(
            question: "Is Mobile Key secure?",
            answer: "Yes, Mobile Key uses advanced encryption and requires your device to have a passcode enabled. The keys are securely stored on your device and cannot be accessed without unlocking your phone."
        ),
        FAQItem(
            question: "Which hotels support Mobile Key?",
            answer: "Mobile Key is available at participating Marriott hotels. Not all properties have the technology installed. Check with your specific hotel before your stay."
        )
    ]
}

#Preview {
    HowMobileKeyWorksSheet()
}
