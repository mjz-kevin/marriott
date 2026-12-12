//
//  File.swift
//  MarriottShop
//
//  Created by Tao on 2025/10/15.
//

import SwiftUI
import CommonUI

extension SearchHome.HeroView {
    struct ContentView<ExtentContent: View>: View {
        @Environment(\.homeHeroTitleTextStyle) var titleTextStyle
        @Environment(\.homeHeroAlignment) var alignment
        @Environment(\.homeHeroTagAlignment) var tagAlignment
        
        let title: LocalizedStringResource?
        let primaryButtonText: LocalizedStringResource?
        let tertiaryButtonText: LocalizedStringResource?
        let tag: LocalizedStringResource?
        let image: URL?
        let extentContent: () -> ExtentContent
        
        let primaryAction: () -> Void
        let tertiaryAction: () -> Void
        let tagAction: () -> Void
        
        init(
            title: LocalizedStringResource? = nil,
            primaryButtonText: LocalizedStringResource? = nil,
            tertiaryButtonText: LocalizedStringResource? = nil,
            tag: LocalizedStringResource? = nil,
            image: URL? = nil,
            primaryAction: @escaping () -> Void = { },
            tertiaryAction: @escaping () -> Void = { },
            tagAction: @escaping () -> Void = { },
            @ViewBuilder extentContent: @escaping () -> ExtentContent = { EmptyView() }
        ) {
            self.title = title
            self.primaryButtonText = primaryButtonText
            self.tertiaryButtonText = tertiaryButtonText
            self.tag = tag
            self.image = image
            self.primaryAction = primaryAction
            self.tertiaryAction = tertiaryAction
            self.tagAction = tagAction
            self.extentContent = extentContent
        }
        
        var body: some View {
            ZStack(alignment: .bottom) {
                Color.clear.background {
                    ShopImageView(url: image)
                        .overlay(alignment: .top) {
                            /// https://www.figma.com/design/3NZ3NnbiD4LQm8VxhDDvp7/Shop---Book-CN-App?node-id=4222-76189&t=N06OviVEB8XrizG2-1
                            LinearGradient(
                                colors: [
                                    .black.opacity(0.6),
                                    .black.opacity(0.0)
                                ],
                                startPoint: .top,
                                endPoint: .bottom
                            )
                            .frame(height: 180)
                        }
                }
                
                VStack(alignment: alignment, space: .spaceMedium) {
                    Color.clear.frame(height: 0)
                    
                    if let title {
                        var textAlignment: TextAlignment {
                            switch alignment {
                            case .center: return .center
                            case .leading: return .leading
                            case .trailing: return .trailing
                            default: return .leading
                            }
                        }
                        
                        Text(title)
                            .multilineTextAlignment(textAlignment)
                            .shadow(radius: 2)
                            .textStyle(titleTextStyle)
                            .padding(.bottom, with: .spaceMedium)
                    }
                    if let primaryButtonText {
                        PrimaryButton(primaryButtonText, type: .small, inverse: true, action: primaryAction)
                    }
                    if let tertiaryButtonText {
                        TertiaryButton(
                            tertiaryButtonText,
                            type: .rightIcon(icon: .system(type: .arrow_right)),
                            verticalPadding: 2,
                            action: tertiaryAction
                        )
                    }
                    if let tag {
                        Button(
                            action: tagAction,
                            label: {
                                OverlayTagView(
                                    icon: .hospitality(type: .location),
                                    text: tag,
                                    isFullCornerRadius: true
                                )
                            }
                        )
                        .buttonStyle(.navStyle)
                        .frame(
                            maxWidth: .infinity,
                            alignment: Alignment(
                                horizontal: tagAlignment,
                                vertical: .center
                            )
                        )
                    }
                    
                    ForEach(subviews: extentContent()) { subview in
                        subview
                    }
                }
                .foregroundStyle(.theme.text.defaultInverse)
                .safeAreaPadding(.horizontal, .space.xLarge)
                .padding(.top, with: .spaceMedium)
                .padding(.bottom, with: .spaceXLarge)
                .padding(.bottom, with: .spaceLarge)
                .background {
                    /// https://www.figma.com/design/3NZ3NnbiD4LQm8VxhDDvp7/Shop---Book-CN-App?node-id=4222-76189&t=N06OviVEB8XrizG2-1
                    LinearGradient(
                        colors: [
                            .black.opacity(0.54),
                            .black.opacity(0.0)
                        ],
                        startPoint: .bottom,
                        endPoint: .top
                    )
                }
            }
        }
    }
}

extension EnvironmentValues {
    @Entry var homeHeroTitleTextStyle: TextStyleModifier.Style = .subtitleExtraLarge
    @Entry var homeHeroAlignment: HorizontalAlignment = .leading
    @Entry var homeHeroTagAlignment: HorizontalAlignment = .leading
}

extension View {
    @ViewBuilder
    func homeHeroViewStyle(_ style: HomeHeroViewStyle) -> some View {
        self
            .environment(\.homeHeroTitleTextStyle, style.titleTextStyle)
            .environment(\.homeHeroAlignment, style.alignment)
            .environment(\.homeHeroTagAlignment, style.tagAlignment)
    }
}

struct HomeHeroViewStyle {
    let titleTextStyle: TextStyleModifier.Style
    let alignment: HorizontalAlignment
    let tagAlignment: HorizontalAlignment
    
    static let largeTitle: HomeHeroViewStyle = HomeHeroViewStyle(
        titleTextStyle: .subtitleExtraLarge,
        alignment: .leading,
        tagAlignment: .leading
    )
    
    static let central: HomeHeroViewStyle = HomeHeroViewStyle(
        titleTextStyle: .subtitleLarge,
        alignment: .center,
        tagAlignment: .trailing
    )
}

struct ShopImageView: View {
    let url: URL?
    
    var body: some View {
        if let urlComponents = url.flatMap({ URLComponents(url: $0, resolvingAgainstBaseURL: false) }) {
            switch urlComponents.scheme?.lowercased() {
            case "bundleimage" where urlComponents.path.first == Character("/"):
                Image(String(urlComponents.path.dropFirst(1)), bundle: .module)
                        .resizable()
                        .aspectRatio(contentMode: .fill)
            case "https", "file":
                AsyncImageView(url: url)
            default:
                SkeletonImage()
            }
        } else {
            SkeletonImage()
        }
    }
}
