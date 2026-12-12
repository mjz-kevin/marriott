//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/2/25.
//

import SwiftUI
import CoreMotion

public enum MobileKeyCardDownloadState {
    case downloaded
    case downloading
    case notDownloaded
}

public struct MobileKeyCardView: View {
    @Environment(\.colorTheme) var colorTheme: Theme
    
    var brandImage: Image
    var brandColor: Color.HotelBrand
    var downloadState: MobileKeyCardDownloadState = .notDownloaded
    
    @State private var angle: Double = 0
    let motionManager = CMMotionManager()
    @State private var yaw = Double.zero
    @State private var roll = Double.zero
    @State private var initialYaw: Double?
    @State private var initialRoll: Double?
    
    public init(brandImage: Image, brandColor: Color.HotelBrand, downloadState: MobileKeyCardDownloadState = .notDownloaded) {
        self.brandImage = brandImage
        self.brandColor = brandColor
        self.downloadState = downloadState
    }
    
    private var downloadText: LocalizedStringResource {
        switch downloadState {
        case .downloaded:
            return LocalizedStringResource("mobile_key_tap_to_unlock", bundle: .atURL(Bundle.module.bundleURL))
        case .downloading:
            return LocalizedStringResource("mobile_key_downloading", bundle: .atURL(Bundle.module.bundleURL))
        case .notDownloaded:
            return LocalizedStringResource("mobile_key_tap_to_download", bundle: .atURL(Bundle.module.bundleURL))
        }
    }
    
    @ViewBuilder
    func downloadImage() -> some View {
        switch downloadState {
        case .downloaded:
            Image(icon: .hospitality(type: .keyless_entry))
                .resizable()
        case .notDownloaded:
            Image(icon: .system(type: .download))
                .resizable()
        case .downloading:
            LoadingSpinner(size: 16)
        }
    }
    
    public var body: some View {
        StandardCard(cardType: .type4) {
            ZStack {
                VStack(alignment: .center, spacing: 0) {
                    brandImage
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(height: 81)
                        .padding(.top, with: .demiXLarge)
                    Spacer()
                    HStack(space: .spaceMedium) {
                        downloadImage()
                            .frame(width: 16, height: 16)
                        Text(downloadText)
                            .textStyle(.buttonSmall)
                    }
                    .padding(.bottom, 21)
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .background {
                    GradientCardBackground(colors: (brandColor.category(.brandBackground), brandColor.category(.brandBackground), brandColor.category(.brandBackground)))
                }
                .foregroundStyle(colorTheme.textColor.defaultTextInverse.colorValue)
                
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
}

private extension FloatingPoint {
    func clamped(to range: ClosedRange<Self>) -> Self {
        return max(min(self, range.upperBound), range.lowerBound)
    }
}

#Preview {
    MobileKeyCardView(brandImage: Image("MGMIcon", bundle: .module), brandColor: .mgmCollection, downloadState: .notDownloaded)
        .frame(width: 233, height: 147)
    MobileKeyCardView(brandImage: Image("MGMIcon", bundle: .module), brandColor: .mgmCollection, downloadState: .downloading)
            .frame(width: 233, height: 147)
    MobileKeyCardView(brandImage: Image("MGMIcon", bundle: .module), brandColor: .mgmCollection, downloadState: .downloaded)
            .frame(width: 233, height: 147)
}
