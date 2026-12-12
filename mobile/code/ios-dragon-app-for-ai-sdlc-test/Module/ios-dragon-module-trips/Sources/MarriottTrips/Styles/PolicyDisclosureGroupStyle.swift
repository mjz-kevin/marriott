//
//  PolicyDisclosureGroupStyle.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/22/25.
//

import SwiftUI
import CommonUI

struct PolicyDisclosureGroupStyle: DisclosureGroupStyle {
    let defaultLineLimit: Int
    @State private var expandedHeight: CGFloat = 0
    @State private var collapsedHeight: CGFloat = 0

    init(defaultLineLimit: Int = 2) {
        self.defaultLineLimit = defaultLineLimit
    }

    private var contentExceedsLineLimit: Bool {
        expandedHeight > collapsedHeight + 1
    }

    @ViewBuilder
    private func expandedContent<S: RandomAccessCollection>(_ subviews: S) -> some View where S.Element == Subview {
        ForEach(subviews) { subview in
            subview
        }
    }

    @ViewBuilder
    private func collapsedContent<S: RandomAccessCollection>(_ subviews: S) -> some View where S.Element == Subview {
        let anchorIndex = subviews.firstIndex { $0.containerValues.disclosureGroupAnchor }

        if let anchorIndex {
            ForEach(Array(subviews.prefix(through: anchorIndex))) { subview in
                if subview.containerValues.disclosureGroupAnchor {
                    let lineLimit = subview.containerValues.disclosureLineLimit
                        ?? defaultLineLimit
                    subview
                        .lineLimit(lineLimit)
                        .truncationMode(.tail)
                } else {
                    subview
                }
            }
        } else {
            // Otherwise, first view is the anchor
            if let first = subviews.first {
                let lineLimit = first.containerValues.disclosureLineLimit ?? defaultLineLimit
                first
                    .lineLimit(lineLimit)
                    .truncationMode(.tail)
            }
        }
    }

    func makeBody(configuration: Configuration) -> some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            VStack(alignment: .leading, spacing: .space.demiLarge) {
                configuration.label
                    .textStyle(.subtitleLarge)

                Group(subviews: configuration.content) { subviews in
                    if configuration.isExpanded {
                        expandedContent(subviews)
                    } else {
                        collapsedContent(subviews)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .geometryGroup()
            .clipped()

            if configuration.isExpanded || contentExceedsLineLimit {
                Button {
                    withAnimation(.smooth(duration: 0.2)) {
                        configuration.isExpanded.toggle()
                    }
                } label: {
                    Text(configuration.isExpanded ? collapseButtonLabel : expandButtonLabel)
                        .textStyle(.bodyExtraSmall)
                        .padding(.bottom, 2)
                        .border(width: 1, edges: [.bottom], color: .black)
                }
                .geometryGroup()
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .foregroundStyle(.theme.text.default)
        .background {
            Group(subviews: configuration.content) { subviews in
                VStack(alignment: .leading, spacing: .space.demiLarge) {
                    expandedContent(subviews)
                }
                .opacity(0)
                .onGeometryChange(for: CGFloat.self) { proxy in
                    proxy.size.height
                } action: { newHeight in
                    expandedHeight = newHeight
                }

                VStack(alignment: .leading, spacing: .space.demiLarge) {
                    collapsedContent(subviews)
                }
                .opacity(0)
                .onGeometryChange(for: CGFloat.self) { proxy in
                    proxy.size.height
                } action: { newHeight in
                    collapsedHeight = newHeight
                }
            }
        }
    }
    
    var expandButtonLabel: LocalizedStringResource {
        Localizable.expandButtonLabel
    }
    
    var collapseButtonLabel: LocalizedStringResource {
        Localizable.collapseButtonLabel
    }
}

extension DisclosureGroupStyle where Self == PolicyDisclosureGroupStyle {
    static var policy: Self { .init() }
    
    static func policy(lineLimit: Int) -> Self { .init(defaultLineLimit: lineLimit) }
}

extension ContainerValues {
    @Entry var disclosureGroupAnchor: Bool = false
    @Entry var disclosureLineLimit: Int? = nil
}

extension View {
    func disclosureAnchor(lineLimit: Int? = nil) -> some View {
        self
            .containerValue(\.disclosureGroupAnchor, true)
            .containerValue(\.disclosureLineLimit, lineLimit)
    }
}

extension PolicyDisclosureGroupStyle {
    
    struct Localizable {
        
        static var expandButtonLabel: LocalizedStringResource {
            return .init(
                "disclosure_group_style_expand_button_label",
                defaultValue: "More",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Disclosure group expand button label"
            )
        }
        
        static var collapseButtonLabel: LocalizedStringResource {
            return .init(
                "disclosure_group_style__collapse_button_label",
                defaultValue: "Less",
                table: "Reservation Details",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Disclosure group collapse button label"
            )
        }
    }

}


#Preview {
    ScrollView {
        VStack(spacing: 20) {
            // Long content - button shows
            DisclosureGroup("Hotel Message") {
                Text("Offer includes daily self-parking and a late checkout based on availability. Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.")
                Text("Additional information that will be hidden when collapsed.")
            }

            Divider()

            // Multiple items with anchor - button shows
            DisclosureGroup("Preferences & Accessibility") {
                Text("Room 1")
                Text("Guaranteed:")
                Text("• Mobility Accessible Room with Roll-in-shower\n• King Bed\n• Ocean View")
                    .disclosureAnchor()
                Text("Not Guaranteed:")
                Text("• Feather free room\n• Near elevator\n• Crib or pack and play")
            }
            
            Divider()

            // Custom line limit (3) - button shows
            DisclosureGroup("Rate Details") {
                Text("Summer Special Rate")
                Text("This rate includes complimentary breakfast, late checkout, and resort credits. Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.")
                    .disclosureAnchor()
                Text("Additional terms and conditions apply.")
            }
            .disclosureGroupStyle(.policy(lineLimit: 3))

            Divider()

            // Custom anchor line limit (4) - button shows
            DisclosureGroup("Terms & Conditions") {
                Text("Important Notice")
                Text("By booking this rate, you agree to all terms and conditions. This is a very long text that contains important information about your reservation, cancellation policies, and other important details that guests should be aware of before confirming their booking.")
                    .disclosureAnchor(lineLimit: 4)
                Text("See full terms on our website.")
            }

            Divider()

            // Short content - NO button
            DisclosureGroup("Short Notice") {
                Text("This is a short message that fits in 2 lines.")
                    .disclosureAnchor()
            }
        }
    }
    .disclosureGroupStyle(.policy)
    .scrollIndicators(.hidden)
    .padding()
    .previewLocale()
}


