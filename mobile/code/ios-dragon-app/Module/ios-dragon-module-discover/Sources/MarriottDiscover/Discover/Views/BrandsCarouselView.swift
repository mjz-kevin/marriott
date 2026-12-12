//
//  BrandsCarouselView.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/10/9.
//  

import SwiftUI
import CommonUI

struct BrandsCarouselView: View {
    @Environment(\.discoverModule) var discoverModule
    @Environment(\.colorScheme) var colorScheme
    @Environment(\.openURL) var openURL
    @Environment(\.analytics) var tracker
    
    @State var viewModel = ViewModel()
    
    let logoSpacing: CGFloat = 12
    let sectionCount: Int
    
    let brands: [ExploringBrand]
    let leadingViewId: Int
    let trailingViewId: Int
    
    init(brands: [ExploringBrand]) {
        let brandsCount = brands.count
        let sectionCount = brandsCount < 10 ? 6 : 4
        let centralViewId = brandsCount * sectionCount / 2
        
        self.sectionCount = sectionCount
        self.leadingViewId = centralViewId - brandsCount / 2
        self.trailingViewId = centralViewId + brandsCount / 2
        self.brands = brands
    }
    
    var body: some View {
        LocationAuthReaderView { proxy in
            ScrollView(.horizontal) {
                LazyHStack(spacing: 0) {
                    ForEach(0..<sectionCount * brands.count, id: \.self) { index in
                        let brand = brands[index % brands.count]
                        BrandInfoView(
                            title: .BrandName.localized(brand.name),
                            bodyText: .BrandDescription.localized(brand.name),
                            primaryButtonText: .Discover.exploreTheBrand,
                            secondaryButtontext: brand.website.flatMap { _ in .Discover.moreAboutBrand },
                            image: Image(brand.image, bundle: .module),
                            primaryButtonAction: {
                                Task {
                                    let url = URL(string: brand.destinationURL)
                                    if let url, url.isHttpsURL {
                                        openURL(url)
                                    } else {
                                        _ = try await proxy.requestPermission()
                                        URL(string: "marriottcn://mobile?fid=sr&mb=\(brand.brandCode)")
                                            .map { openURL($0) }
                                    }
                                }
                                tracker.track(event: DiscoverAnalytics.Brands.exploreTheBrand(brandCode: brand.brandCode))
                            },
                            secondaryButtonAction: {
                                if let website = brand.website {
                                    openURL(website)
                                }
                                tracker.track(event: DiscoverAnalytics.Brands.moreAboutBrand(brandCode: brand.brandCode))
                            }
                        )
                        .aspectRatio(375.0 / 320, contentMode: .fill)
                        .containerRelativeFrame(.horizontal)
                    }
                }
                .scrollTargetLayout()
                .padding(.trailing, viewModel.width)
            }
        }
        .scrollPosition($viewModel.mainScrollPosition)
        .defaultScrollAnchor(.center)
        .scrollTargetBehavior(.paging)
        .ignoresSafeArea(edges: .horizontal)
        .onScrollPhaseChange { oldPhase, newPhase, context in
            let brandsCount = brands.count
            let containerWidth = context.geometry.containerSize.width
            
            guard !newPhase.isScrolling else { return }
            guard 0 < brandsCount else { return }
            guard 0 < containerWidth else { return }
            
            let viewId =  Int(context.geometry.visibleRect.midX / containerWidth)
            
            switch viewId {
            case ..<leadingViewId:
                withAnimation(nil) {
                    viewModel.mainScrollPosition.scrollTo(id: trailingViewId / brandsCount * brandsCount + viewId % brandsCount)
                }
            case trailingViewId...:
                withAnimation(nil) {
                    viewModel.mainScrollPosition.scrollTo(id: leadingViewId / brandsCount * brandsCount + viewId % brandsCount)
                }
            default: break
            }
        }
        .onScrollGeometryChange(for: ScrollGeometry.self, of: \.self, action: { _, newValue in
            viewModel.scrollGeometry = newValue
        })
        .onChange(of: viewModel.logoPositionFactors, { oldValue, newValue in
            viewModel.updateLogoPosition()
        })
        .safeAreaInset(edge: .top, spacing: 0) {
            brandsLogoView()
                .scrollDisabled(true)
        }
        .scrollIndicators(.never)
    }
    
    @ViewBuilder
    func brandsLogoView() -> some View {
        brandsLogoScrollView(
            logoRenderingMode: .template(AnyShapeStyle(.theme.text.alternate)),
            logoAlignment: .center
        ) { index in
            withAnimation {
                viewModel.mainScrollPosition.scrollTo(id: index)
            }
        }
        .overlay(alignment: .top) {
            brandsLogoScrollView(
                logoRenderingMode: colorScheme == .light ? .original : .template(AnyShapeStyle(Color.white)),
                logoAlignment: .center
            )
            .allowsHitTesting(false)
            .containerRelativeFrame(.horizontal)
            .frame(
                width: viewModel.logoSize.width + logoSpacing,
                height: viewModel.logoSize.height + logoSpacing,
                alignment: .center
            )
            .background(.theme.background.card)
            .clipShape(
                RoundedRectangle(cornerRadius: .borderRadius.medium)
            )
            .shadow(type: .shadow01)
        }
    }
    
    @ViewBuilder
    func brandsLogoScrollView(
        logoRenderingMode: BrandLogoImage.RenderingMode,
        logoAlignment: Alignment,
        onLogoClicked: @escaping (Int) -> Void = { _ in }
    ) -> some View {
        ScrollView(.horizontal) {
            HStack(spacing: 0) {
                ForEach(0..<sectionCount * brands.count, id: \.self) { index in
                    let brand = brands[index % brands.count]
                    Group {
                        if let logo = brand.logo.flatMap(Logo.init(rawValue:)) {
                            LogoImage(logo: logo).image
                                .renderingMode({
                                    switch logoRenderingMode {
                                    case .original: return .original
                                    case .template: return .template
                                    }
                                }())
                                .aspectRatio(contentMode: .fit)
                                .foregroundStyle({
                                    switch logoRenderingMode {
                                    case .original: return AnyShapeStyle(.theme.text.alternate)
                                    case .template(let style): return style
                                    }
                                }())
                        } else {
                            BrandLogoImage(
                                brandCode: brand.brandCode,
                                layout: .threeByTwo,
                                alignment: logoAlignment,
                                renderingMode: logoRenderingMode
                            )
                        }
                    }
                    .padding(.horizontal, logoSpacing * 0.5)
                    .frame(width: 90, height: 60)
                    .padding(.horizontal, logoSpacing * 0.5)
                    .onGeometryChange(for: CGSize.self, of: \.size) { newValue in
                        viewModel.logoSize = newValue
                    }
                    .onTapGesture {
                        onLogoClicked(index)
                    }
                }
            }
        }
        .scrollPosition($viewModel.logoScrollPostion)
    }
}

extension BrandsCarouselView {
    @Observable
    class ViewModel {
        struct LogoPositionFactors: Equatable {
            let contentOffsetX: CGFloat
            let logoWidth: CGFloat
        }
        
        var logoScrollPostion: ScrollPosition = ScrollPosition(x: 0)
        var width: CGFloat { scrollGeometry?.bounds.width ?? 0 }
        var logoPositionFactors: LogoPositionFactors? {
            guard let contentOffsetX = scrollGeometry?.contentOffset.x else { return nil }
            return LogoPositionFactors(contentOffsetX: contentOffsetX, logoWidth: logoSize.width)
        }
        var logoSize: CGSize = .zero
        var scrollGeometry: ScrollGeometry?
        var mainScrollPosition = ScrollPosition(idType: Int.self)
        
        func updateLogoPosition() {
            guard let scrollGeometry else { return }
            guard 0 < logoSize.width else { return }
            
            let offset = scrollGeometry.contentOffset.x / scrollGeometry.containerSize.width * CGFloat(logoSize.width)
            let x = offset - scrollGeometry.containerSize.width * 0.5 + logoSize.width * 0.5
            logoScrollPostion.scrollTo(x: x)
        }
    }
}

extension LocalizedStringResource.BrandName {
    static func localized(_ keyAndValue: String) -> LocalizedStringResource {
        LocalizedStringResource(String.LocalizationValue(stringLiteral: keyAndValue), table: "BrandName", bundle: .module)
    }
}

extension LocalizedStringResource.BrandDescription {
    static func localized(_ brandName: String) -> LocalizedStringResource {
        LocalizedStringResource(
            String.LocalizationValue(stringLiteral: brandName),
            table: "BrandDescription",
            bundle: .module
        )
    }
}
