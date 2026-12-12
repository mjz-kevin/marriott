//
//  DailyPosterScreen.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/11.
//  

import SwiftUI
import CommonUI
import CommonData
import UXL
import MBoxes

struct DailyPosterScreen: View {
    @Environment(\.dismissAction) var dismissAction
    @Environment(\.imageManager) var imageManeger
    @Environment(\.discoverModule) var discoverModule
    @Environment(\.discoverModule.mainContentCoordinator.inspirationViewModel.dailyPosterViewModel) var viewModel
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(\.openURL) var openURL
    
    @State var image: UIImage = UIImage()
    
    var mashaCodeId: some Equatable {
        var hasher = Hasher()
        hasher.combine(ObjectIdentifier(viewModel))
        hasher.combine(viewModel.dailyPoster.mashaCode)
        return hasher.finalize()
    }
    
    var body: some View {
        @Bindable var bindableViewModel = viewModel
        
        VStack(alignment: .center, spacing: 0) {
            VStack(alignment: .trailing, spacing: 0) {
                Text(viewModel.dateString)
                    .textStyle(.subtitleExtraLarge)
                    .foregroundStyle(.theme.text.alternateInverse)
                    .padding(.bottom, with: .spaceSmall)
                
                if let description = viewModel.dailyPoster.description {
                    Text(description)
                        .multilineTextAlignment(.trailing)
                        .lineLimit(2)
                        .textStyle(.bodyMedium)
                        .foregroundStyle(.theme.text.defaultInverse)
                        .padding(.bottom, with: .spaceLarge)
                }
            }
            .frame(maxWidth: .infinity, alignment: .trailing)
            .padding(.top, 20)

            imageView().padding(.bottom, with: .spaceLarge)

            VStack(alignment: .leading, space: .spaceMedium) {
                if let hotelName = viewModel.dailyPoster.hotelName {
                    Text(hotelName)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.defaultInverse)
                }
                TertiaryButton(.Discover.presentHotel, type: .rightIcon(icon: .system(type: .arrow_forward)), verticalPadding: 0) {
                    if let destination = viewModel.dailyPoster.destination {
                        openURL(destination)
                    }
                }
                .foregroundStyle(.theme.text.toastButton)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .opacity(viewModel.isLoading ? 0 : 1)
        .overlay {
            if viewModel.isLoading {
                ProgressView()
                    .progressViewStyle(.circular)
                    .tint(.white)
                    .environment(\.colorScheme, .light)
            }
        }
        .animation(.linear, value: viewModel.isLoading)
        .safeAreaInset(edge: .bottom, content: {
            OverlayButton(.Discover.backToDiscover, icon: .system(type: .arrow_back)) {
                dismissAction()
            }
            .padding(.bottom, with: .spaceLarge)
        })
        .safeAreaPadding(.horizontal, .space.xLarge)
        .background(alignment: .bottomTrailing) {
            if bindableViewModel.dailyPoster.aiContent == true {
                Text(.DailyPoster.aiContent)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.defaultInverse)
                    .padding(.trailing, with: .spaceLarge)
                    .opacity(0.3)
            }
        }
        .background(alignment: .bottomLeading) {
            Image("image_connector", bundle: .module)
                .opacity(0.3)
        }
        .background(.theme.background.baseInverse)
        .wishlistFavorite(
            showWishlistModal: $bindableViewModel.showWishlistModal,
            isInWishlist: $bindableViewModel.isInWishlist,
            isCheckingWishlist: $bindableViewModel.isCheckingWishlist,
            manager: viewModel.wishlistManager,
            propertyId: viewModel.dailyPoster.mashaCode ?? ""
        )
        .task(id: mashaCodeId) {
            viewModel.recordPresentation()
            viewModel.wishlistManager = discoverModule.configuration.delegate?.propertyWishlistManager()
        }.trackViewAnalytics(for: .onAppear) {
            DiscoverAnalytics.DailyPoster.screenViewed
            DiscoverAnalytics.DailyPoster.merchandising(lane: Mbox.Name.CNAPP_DailyPoster_iOS.rawValue,
                                                        tracking: viewModel.dailyPoster.tracking,
                                                        position: 1,
                                                        type: .load)
        }
    }
        
    @ViewBuilder
    func imageView() -> some View {
        Color.clear
            .overlay {
                SkeletonImage()
            }
            .overlay {
                Image(uiImage: image)
                    .resizable()
                    .aspectRatio(contentMode: .fill)
            }
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
            .overlay(alignment: .topTrailing) {
                SquareButton(icon: .system(type: viewModel.isInWishlist ? .heart_filled : .heart_outline)) {
                    viewModel.showWishlistModal = true
                }
                .safeAreaPadding(.all, .space.demiLarge)
            }
            .overlay(alignment: .bottomLeading) {
                if let brandCode = viewModel.dailyPoster.brandCode {
                    BrandLogoImage(
                        brandCode: brandCode,
                        propertyCode: viewModel.dailyPoster.mashaCode,
                        layout: .fourByTwo,
                        alignment: .bottomLeading,
                        renderingMode: .template(AnyShapeStyle(.white))
                    )
                    .frame(
                        maxWidth: .infinity,
                        maxHeight: 60,
                        alignment: .leading
                    )
                    .padding(.space.large)
                    .background {
                        ThemeStyle.gradientOverlay.default
                    }
                }
            }
            .task(id: viewModel.dailyPoster.image) { @concurrent in
                guard let url = await viewModel.dailyPoster.image.map({ $0.appending(queryItems: [URLQueryItem(name: "imwidth", value: "800")]) }) else { return }
                
                var image: UIImage?
                guard !Task.isCancelled else { return }
                if url.isBundleImage {
                    if let urlComponents = URLComponents(url: url, resolvingAgainstBaseURL: false) {
                        image = UIImage(named: String(urlComponents.path.dropFirst(1)), in: .module, with: nil)
                    }
                } else if let (img, _) = try? await imageManeger?.loadImage(from: url) {
                    image = img
                }
                
                guard !Task.isCancelled else { return }
                await MainActor.run {
                    self.image = image ?? UIImage()
                }
            }
    }
}

#Preview {
    DailyPosterScreen()
        .environment(\.imageManager, ImageManager())
}
