//
//  MobileKeyUnlockRipple.swift
//  MarriottShop
//
//  Created by John Suarez on 12/2/25.
//

import SwiftUI
import CommonUI

struct MobileKeyUnlockRipple: View {
    @Environment(\.colorTheme) var colorTheme
    @State private var ripples: [RippleModel] = []

    let rippleInterval: TimeInterval = 1.2
    let animationDuration: TimeInterval = 6.0
    let maxConcurrentRipples: Int = 6

    var body: some View {
        ZStack {
            ForEach(ripples) { ripple in
                RippleCircle(
                    color: colorTheme.iconColor.iconAltInverse.colorValue,
                    animationDuration: animationDuration
                )
            }
        }
        .ignoresSafeArea()
        .task {
            await withTaskGroup(of: Void.self) { group in
                while !Task.isCancelled {
                    guard ripples.count < maxConcurrentRipples else {
                        try? await Task.sleep(for: .seconds(0.1))
                        continue
                    }

                    let newRipple = RippleModel()
                    ripples.append(newRipple)

                    group.addTask {
                        do {
                            try await Task.sleep(for: .seconds(animationDuration))
                            guard !Task.isCancelled else { return }
                            await MainActor.run {
                                ripples.removeAll { $0.id == newRipple.id }
                            }
                        } catch {
                            await MainActor.run {
                                ripples.removeAll { $0.id == newRipple.id }
                            }
                        }
                    }

                    do {
                        try await Task.sleep(for: .seconds(rippleInterval))
                    } catch {
                        break
                    }
                }

                ripples.removeAll()
            }
        }
    }

    struct RippleModel: Identifiable {
        let id = UUID()
    }

    struct RippleCircle: View {
        let color: Color
        let animationDuration: TimeInterval

        @State private var scale: CGFloat = 0.0

        var body: some View {
            Circle()
                .fill(color)
                .scaleEffect(scale)
                .opacity(0.15)
                .onAppear {
                    withAnimation(.linear(duration: animationDuration)) {
                        scale = 3.5
                    }
                }
        }
    }
}

#Preview("Ripple") {
    MobileKeyUnlockRipple()
}
