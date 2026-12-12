//
//  LoyaltyGradientExampleView.swift
//  CommonHarnessApp
//

import Common
import CommonUI
import SwiftUI

struct LoyaltyGradientExampleView: View {
    @State private var selectedRatio: LoyaltyGradientRatio = .fourToOne
    @State private var animationEnabled = true
    @State private var previewWidth: CGFloat = 400

    private let previewWidths: [CGFloat] = [400, 320, 200]

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                Picker("Aspect Ratio", selection: $selectedRatio) {
                    Text("1:1").tag(LoyaltyGradientRatio.oneToOne)
                    Text("1:2.5").tag(LoyaltyGradientRatio.oneToTwoPointFive)
                    Text("2:1").tag(LoyaltyGradientRatio.twoToOne)
                    Text("4:1").tag(LoyaltyGradientRatio.fourToOne)
                }
                .pickerStyle(.segmented)

                Toggle("Idle Animation", isOn: $animationEnabled)

                Picker("Preview Width", selection: $previewWidth) {
                    ForEach(previewWidths, id: \.self) { width in
                        Text("\(Int(width))pt").tag(width)
                    }
                }
                .pickerStyle(.segmented)

                ForEach(LoyaltyTier.allCases, id: \.self) { tier in
                    VStack(alignment: .leading, spacing: 8) {
                        Text(tier.localizedName)
                            .font(.caption)
                            .foregroundStyle(.secondary)

                        LoyaltyGradientView(
                            tier: tier,
                            ratio: selectedRatio,
                            animationEnabled: animationEnabled
                        )
                        .frame(width: previewWidth, height: previewHeight(for: selectedRatio, width: previewWidth))
                        .clipShape(RoundedRectangle(cornerRadius: 8))
                        .overlay {
                            RoundedRectangle(cornerRadius: 8)
                                .strokeBorder(Color.primary.opacity(0.1), lineWidth: 1)
                        }
                    }
                }
            }
            .padding()
        }
        .navigationTitle("Loyalty Gradient")
    }

    private func previewHeight(for ratio: LoyaltyGradientRatio, width: CGFloat) -> CGFloat {
        ratio.height(forWidth: width)
    }
}

#Preview {
    NavigationStack {
        LoyaltyGradientExampleView()
    }
}
