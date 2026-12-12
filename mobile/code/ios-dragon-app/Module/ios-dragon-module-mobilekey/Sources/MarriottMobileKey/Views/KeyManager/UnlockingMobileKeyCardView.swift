//
//  UnlockingMobileKeyCardView.swift
//  MarriottShop
//
//  Created by John Suarez on 12/2/25.
//

import SwiftUI
import CommonUI
import CoreMotion

public struct UnlockingMobileKeyCardView: View {
    @Environment(\.colorTheme) var colorTheme: Theme

    var brandColor: Color.HotelBrand
    var unlockingState: UnlockingMobileKeyCardState = .notConnected

    @State private var angle: Double = 0
    let motionManager = CMMotionManager()
    @State private var yaw = Double.zero
    @State private var roll = Double.zero
    @State private var initialYaw: Double?
    @State private var initialRoll: Double?
    
    public init(
        brandColor: Color.HotelBrand,
        unlockingState: UnlockingMobileKeyCardState = .notConnected
    ) {
        self.brandColor = brandColor
        self.unlockingState = unlockingState
    }
    
    public var body: some View {
        /// TODO - Change to .type11 once CommonUI updated
        StandardCard(cardType: .type10) {
            ZStack {
                VStack(alignment: .center, spacing: 0) {
                    
                    unlockingImage()
                    
                    Text(unlockingText)
                        .textStyle(.subtitleExtraLarge)
                        .fontWeight(.medium)
                        .foregroundStyle(.theme.text.defaultInverse)
                        .padding(.top, .space.demiXLarge)
                        .multilineTextAlignment(.center)
                    
                    if let subtitle = unlockingSubtitle {
                        Text(subtitle)
                            .textStyle(.subtitleSmall)
                            .fontWeight(.medium)
                            .foregroundStyle(.theme.text.defaultInverse)
                            .padding(.top, .space.medium)
                            .multilineTextAlignment(.center)
                    }
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .background {
                    let bgColor = unlockingState == .success ? colorTheme.iconColor.iconActionSuccess.colorValue : brandColor.category(.brandBackground)
                    
                    GradientCardBackground(
                        colors: (bgColor, bgColor, bgColor)
                    )
                }
                .foregroundStyle(
                    colorTheme.textColor.defaultTextInverse.colorValue
                )
                
                let gradient = Gradient(stops: [
                    Gradient.Stop(color: .clear, location: 0.0),
                    Gradient.Stop(color: .white.opacity(0.1), location: 0.2),
                    Gradient.Stop(color: .white.opacity(0.3), location: 0.45),
                    Gradient.Stop(color: .white, location: 0.5),
                    Gradient.Stop(color: .white.opacity(0.3), location: 0.55),
                    Gradient.Stop(color: .white.opacity(0.1), location: 0.8),
                    Gradient.Stop(color: .clear, location: 1.0)
                ])
                LinearGradient(gradient: gradient, startPoint: .leading, endPoint: .trailing)
                    .offset(x: (roll * 8))
                    .scaleEffect(x: 1, y: 4)
                    .rotationEffect(.degrees(yaw - (initialYaw ?? 0.0)))
                    .offset(x: (roll * 12))
            }
        }
        .clipped()
        .onAppear {
            self.motionManager.startDeviceMotionUpdates(to: OperationQueue.main) { (data: CMDeviceMotion?, error: Error?) in
                if let attitude = data?.attitude {
                    DispatchQueue.main.async {
                        self.yaw = attitude.yaw * (180 / Double.pi)
                        self.roll = attitude.roll * (180 / Double.pi)
                        if self.initialYaw == nil {
                            self.initialYaw = self.yaw
                        }
                        if self.initialRoll == nil {
                            self.initialRoll = self.roll
                        }
                    }
                }
            }
        }
    }

    private var unlockingText: LocalizedStringResource {
        switch unlockingState {
        case .notConnected, .connecting:
            return .MobileKey.unlockingScreenTapToUnlock
        case .connectingFailure, .unlockingFailure:
            return .MobileKey.unlockingScreenTapTryAgain
        case .unlocking:
            return .MobileKey.unlockingScreenUnlocking
        case .success:
            return .MobileKey.unlockingScreenSuccess
        }
    }
    
    private var unlockingSubtitle: LocalizedStringResource? {
        switch unlockingState {
        case .unlockingFailure:
            return .MobileKey.unlockingScreenUnlockFailure
        case .connectingFailure:
            return .MobileKey.unlockingScreenConnectFailure
        default:
            return nil
        }
    }

    @ViewBuilder
    func unlockingImage() -> some View {
        switch unlockingState {
        case .notConnected, .connecting:
            Image.icon(.hospitality(type: .keyless_entry), size: .large, color: .defaultInverse)
        case .unlocking:
            UnlockingLoadingSpinner(size: 32)
        case .connectingFailure, .unlockingFailure:
            Image.icon(.loyalty(type: .renew), size: .large, color: .defaultInverse)
        case .success:
            Image.icon(.system(type: .success), size: .large, color: .defaultInverse)
        }
    }
}

struct UnlockingInfiniteLoadingStyle: ProgressViewStyle {

    func makeBody(configuration: Configuration) -> some View {
        let fractionCompleted = configuration.fractionCompleted ?? 0

        return ZStack {
            Image(icon: .system(type: .spinner))
                .resizable()
                .rotationEffect(.degrees(360.0 * fractionCompleted))
        }
    }
}

struct UnlockingLoadingSpinner: View {
    var size: CGFloat = 24
    @State private var progress: Double = 0.0

    var body: some View {
        ProgressView(value: progress, total: 1.0)
            .progressViewStyle(UnlockingInfiniteLoadingStyle())
            .frame(width: size, height: size)
            .contentShape(Rectangle())
            .onAppear {
                withAnimation(
                    .linear(duration: 1.0).repeatForever(autoreverses: false)
                ) {
                    self.progress = 1.0
                }
            }
    }
}

#Preview("UnlockingMobileKeyCard") {
    ScrollView {
        UnlockingMobileKeyCardView(
            brandColor: .mgmCollection,
            unlockingState: .connecting
        )
        .frame(width: 311, height: 196)
        UnlockingMobileKeyCardView(
            brandColor: .mgmCollection,
            unlockingState: .unlocking
        )
        .frame(width: 311, height: 196)
        UnlockingMobileKeyCardView(
            brandColor: .mgmCollection,
            unlockingState: .unlockingFailure(count: 1)
        )
        .frame(width: 311, height: 196)
        UnlockingMobileKeyCardView(
            brandColor: .mgmCollection,
            unlockingState: .connectingFailure(count: 1)
        )
        .frame(width: 311, height: 196)
        UnlockingMobileKeyCardView(
            brandColor: .mgmCollection,
            unlockingState: .success
        )
        .frame(width: 311, height: 196)
    }
    .frame(maxWidth: .infinity)
    .background(.blue)
}
