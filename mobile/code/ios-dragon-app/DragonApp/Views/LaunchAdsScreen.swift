//
//  LaunchAdsScreen.swift
//  DragonApp
//
//  Created by Tao on 2025/12/15.
//  

import SwiftUI
import CommonUI
import MBoxes
import Common
import UXL
import Combine
import CommonData

private enum LaunchAdsModelResult: MboxComponent {
    case success(LaunchAdsModel)
    case failure
    
    var value: LaunchAdsModel? {
        switch self {
        case .success(let launchAdsModel):
            return launchAdsModel
        case .failure:
            return nil
        }
    }
    
    init(from decoder: any Decoder) throws {
        do {
            let model = try decoder.singleValueContainer().decode(LaunchAdsModel.self)
            self = .success(model)
        } catch {
            self = .failure
        }
    }
}

struct LaunchAdsModel: MboxComponent {
    enum LayoutHint: String, Codable {
        case logo
        case left
        case center
    }

    struct CallToAction: Codable {
        let copy: String?
        let destination: String?
    }
    
    let layoutHint: LayoutHint
    let image: URL?
    
    let headline: String?
    @Convert<EmptyToNil> var body: String?
    let callToAction: CallToAction?
    let logo: URL?
    let darkModeLogo: URL?
    let thirdPartyAds: Bool?
    let tracking: Tracking?
    let offerExpirationDate: Date?
    var isExpired: Bool {
        (offerExpirationDate ?? .distantFuture) < Date.now
    }
}

struct LaunchAdsScreen: View {
    @Environment(\.colorScheme) var colorScheme
    @Environment(\.analytics) var tracker
    let viewModel: ViewModel
    var isMainContentEmpty: Bool {
        viewModel.model?.headline == nil &&
        viewModel.model?.body == nil &&
        viewModel.model?.callToAction?.copy == nil
    }
    
    init(viewModel: ViewModel) {
        self.viewModel = viewModel
    }
    
    var body: some View {
        if let model = viewModel.model {
            content(model)
                .trackViewAnalytics(for: .onAppear, {
                    DragonAnalytics.LaunchAds.screenViewed
                    DragonAnalytics.LaunchAds.merchandising(lane: ViewModel.mbox,
                                                                                 tracking: model.tracking,
                                                                                 position: 1,
                                                                                 type: .load)
                })
        }
    }
    
    @ViewBuilder
    func content(_ model: LaunchAdsModel) -> some View {
        VStack(spacing: 0) {
            VStack {
                HStack {
                    if model.thirdPartyAds ?? false {
                        Text(.LaunchAds.ad)
                            .foregroundStyle(.white)
                            .textStyle(.bodyExtraSmall)
                            .shadow(type: .shadow03)
                    }
                    Spacer()
                    if let countdown = viewModel.countdown {
                        OverlayButton(.LaunchAds.skip(seconds: countdown), action: {
                            tracker.track(event: DragonAnalytics.LaunchAds.skipCTA())
                            viewModel.onSkipClicked()
                        })
                        .alignmentGuide(VerticalAlignment.center) { d in d[.top] }
                    }
                }
                
                Spacer()
                
                var alignment: HorizontalAlignment {
                    switch model.layoutHint {
                    case .logo: return .leading
                    case .left: return .leading
                    case .center: return .center
                    }
                }
                
                var textAlignment: TextAlignment {
                    switch alignment {
                    case .center: return .center
                    case .leading: return .leading
                    default: return .center
                    }
                }
                
                VStack(alignment: alignment, spacing: 0) {
                    Color.clear.frame(height: 0)
                    
                    VStack(alignment: alignment, space: .spaceMedium) {
                        Group {
                            if let headline = model.headline {
                                Text(headline)
                                    .shadow(type: .shadow03)
                                    .foregroundStyle(.theme.text.defaultInverse)
                                    .textStyle(.titleSmall)
                            }
                            if let bodyText = model.body {
                                Text(bodyText)
                                    .shadow(type: .shadow03)
                                    .foregroundStyle(.theme.text.defaultInverse)
                                    .textStyle(.bodyMedium)
                            }
                        }
                    }
                    .multilineTextAlignment(textAlignment)
                    
                    if let cta = model.callToAction, let copy = cta.copy {
                        Button(action: {
                            tracker.track(event: DragonAnalytics.LaunchAds.merchandising(lane: ViewModel.mbox,
                                                                                         tracking: model.tracking,
                                                                                         position: 1,
                                                                                         type: .click))
                            viewModel.onCTAClicked(model)
                        }) {
                            if model.layoutHint == .logo {
                                HStack(space: .spaceSmall) {
                                    Text(copy)
                                        .textStyle(.buttonSmall)
                                    Image(icon: .system(type: .arrow_forward))
                                        .resizable()
                                        .frame(width: 16, height: 16)
                                }
                                .padding(.vertical, with: .spaceMedium)
                                .padding(.horizontal, with: .spaceLarge)
                            } else {
                                Text(copy)
                                    .textStyle(.buttonLarge)
                                    .padding(.vertical, with: .spaceLarge)
                                    .padding(.horizontal, with: .spaceMedium)
                                    .frame(maxWidth: .infinity)
                            }
                        }
                        .lineLimit(1)
                        .background { Blur(style: .light).clipShape(Capsule()) }
                        .foregroundStyle(.theme.text.defaultInverse)
                        .padding(.top, with: .demiXLarge)
                        .frame(maxWidth: .infinity, alignment: .center)
                    }
                }
                .frame(maxWidth: .infinity)
                .padding(.top, with: .spaceMedium)
                .background(.theme.gradientOverlay.default)
                .hiddenIf(isMainContentEmpty)
            }
            .background {
                let url = model.image.flatMap { $0.appending(queryItems: [ URLQueryItem(name: "imwidth", value: "800") ]) }
                AsyncImageView.BasicView(url) { phase in
                    switch phase {
                    case .success(let image):
                        GeometryReader { proxy in
                            image
                                .resizable()
                                .aspectRatio(contentMode: .fill)
                                .frame(
                                    width: proxy.size.width,
                                    height: proxy.size.height
                                )
                                .onAppear {
                                    viewModel.isReady = true
                                }
                        }
                    default:
                        SkeletonImage()
                    }
                }
                .ignoresSafeArea()
            }
            .safeAreaPadding([.horizontal, .bottom], .space.xLarge)
            
            
            if model.layoutHint == .logo {
                var logo: URL? {
                    switch colorScheme {
                    case .dark: return model.darkModeLogo
                    case .light: return model.logo
                    @unknown default: return nil
                    }
                }
                
                Group {
                    if let logo {
                        AsyncImageView.BasicView(logo) { phase in
                            switch phase {
                            case .success(let image):
                                image.resizable().aspectRatio(contentMode: .fit)
                            default:
                                Color.clear
                            }
                        }
                    } else {
                        Image.bonvoyLogo
                    }
                }
                .padding(.vertical, with: .demiXLarge)
                .frame(height: 107)
            }
        }
        .background(.theme.background.content)
    }
}


extension LaunchAdsScreen {
    @MainActor
    @Observable
    class ViewModel {
        static let LaunchAdsDataKey = "LaunchAdsDataKey"
#if DEBUG
        static let mbox = "CNAPP_LaunchAds_iOS_Dev"
#else
        static let mbox = "CNAPP_LaunchAds_iOS_Prod"
#endif
        
        var model: LaunchAdsModel?
        var countdown: Int? = 3
        var isReady: Bool = false
        var skipActionCalled: Bool = false
        
        let onCTAClicked: (LaunchAdsModel) -> Void
        let onSkipClicked: () -> Void
        
        let credentialManager = CredentialManagerActor.withKeychain
        
        init(onCTAClicked: @escaping (LaunchAdsModel) -> Void = { _ in }, onSkipClicked: @escaping () -> Void = { }) {
            self.onCTAClicked = onCTAClicked
            self.onSkipClicked = onSkipClicked
        }
        
        func startToCountdown() async {
            for value in stride(from: 3, to: 0, by: -1) {
                if Task.isCancelled { return }
                countdown = value
                try? await Task.sleep(for: .seconds(1))
            }
            onSkipClicked()
        }
        
        func fetchLaunchAds() async {
            let publisher = PassthroughSubject<LaunchAdsModel?, Never>()
            let cachedModel = await self.loadCachedModel()
            
            Task.detached(priority: .high) {
                let base: ContentBaseModel<LaunchAdsModelResult>? = try? await Mbox.shared.fetchMBox(
                    with: .init(name: .init(stringLiteral: Self.mbox))
                )
                
                if let base {
                    if let result = base.lineupItems?.first?.sourceContent?.first {
                        if let model = result.value {
                            Task.detached { await self.storeModel(model) }
                            publisher.send(model)
                        } else {
                            publisher.send(cachedModel)
                        }
                    } else {
                        Task.detached { await self.storeModel(nil) }
                        publisher.send(nil)
                    }
                } else {
                    publisher.send(cachedModel)
                }
                publisher.send(completion: .finished)
            }
            Task.detached {
                try? await Task.sleep(for: .seconds(3))
                
                publisher.send(cachedModel)
                publisher.send(completion: .finished)
            }
            
            let model = await publisher.values.compactMap(\.self).first(where: { _ in true })
            
            guard let model, model.isExpired == false
            else {
                self.isReady = false
                return
            }
            self.model = model
        }
        
        func presentCachedModel() async -> Bool {
            let cachedModel = await self.loadCachedModel()
            guard cachedModel?.isExpired == false else {
                return false
            }
            self.model = cachedModel
            self.isReady = true
            return true
        }
        
        func loadCachedModel() async -> LaunchAdsModel? {
            guard let data = await userDefaults().data(forKey: Self.LaunchAdsDataKey) else { return nil }
            
            let decoder = JSONDecoder()
            guard let model = try? decoder.decode(LaunchAdsModel.self, from: data), model.isExpired == false else {
                return nil
            }
            return model
        }
        
        nonisolated func storeModel(_ model: LaunchAdsModel?) async {
            if let model {
                let encoder = JSONEncoder()
                guard let data = try? encoder.encode(model) else { return }
                await userDefaults().set(data, forKey: Self.LaunchAdsDataKey)
            } else {
                await userDefaults().set(nil, forKey: Self.LaunchAdsDataKey)
            }
        }
        
        nonisolated func userDefaults() async -> UserDefaults {
            try? await credentialManager.checkKeychain()
            
            let isLogedIn = (try? await credentialManager.getAccessToken())?.isEmpty == false
            let alternateCustomerId = try? await credentialManager.getCredentialCodable()?.alternateCustomerId
            
            if isLogedIn {
                return UserDefaults.forUser(altCustomerId: alternateCustomerId)
            } else {
                return UserDefaults.forUser(altCustomerId: nil)
            }
        }
    }
}


#Preview {
    @Previewable @State var layoutHint = LaunchAdsModel.LayoutHint.center
    @Previewable @State var viewModel = LaunchAdsScreen.ViewModel()
    
    ZStack {
        LaunchAdsScreen(
            viewModel: viewModel
        )
        Picker("", selection: $layoutHint) {
            Text("left")
                .tag(LaunchAdsModel.LayoutHint.left)
            Text("center")
                .tag(LaunchAdsModel.LayoutHint.center)
            Text("logo")
                .tag(LaunchAdsModel.LayoutHint.logo)
        }
        .pickerStyle(.segmented)
        .background(.regularMaterial)
        .onChange(of: layoutHint, initial: true) { oldValue, newValue in
            viewModel.model = LaunchAdsModel(
                layoutHint: newValue,
                image: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429"),
                headline: "为追求品质的旅行者",
                body: "盛大开幕，共享喜悦；每晚额外3000点奖励积分，累积无上限",
                callToAction: LaunchAdsModel.CallToAction(
                    copy: "立即前往",
                    destination: nil
                ),
                logo: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg?imwidth=429"),
                darkModeLogo: URL(cachePath:"/marriottassets/Mobile/Native_Apps/BookingOffers/mbv1072884_TwoWomenWalking_final_4000x2250.jpg"),
                thirdPartyAds: true,
                tracking: nil,
                offerExpirationDate: .distantFuture
            )
        }
    }
}
