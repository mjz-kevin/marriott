//
//  AsyncImageView.swift
//  CommonUI
//
//  Created by Paul Kim on 7/2/25.
//

import SwiftUI
import Common

// MARK: - Load Animation Environment

private struct AsyncImageLoadAnimationKey: EnvironmentKey {
    static let defaultValue: @Sendable (ImageManager.ImageSource) -> Animation? = { source in
        source == .network ? .easeInOut(duration: 0.3) : nil
    }
}

extension EnvironmentValues {
    /// Controls the animation applied when images load based on their source
    /// Default behavior: Only images loaded from network will animate with an easeInOut of 0.3 seconds, otherwise immediate.
    public var asyncImageLoadAnimation: @Sendable (ImageManager.ImageSource) -> Animation? {
        get { self[AsyncImageLoadAnimationKey.self] }
        set { self[AsyncImageLoadAnimationKey.self] = newValue }
    }
}

// MARK: - AsyncImageView

public struct AsyncImageView: View {
    
    public enum SizingStrategy: Equatable {
        /// CDN image transformation based on best fit size buckets
        case responsive
        /// Use fixed point dimensions regardless of container
        case fixed(width: Int? = nil, height: Int? = nil)
        /// Use fixed size
        case fitSize(width: Int? = nil, height: Int? = nil)
        /// No url sizing
        case none
    }

    private let source: (any ImageURLProviding)?
    private let cachePolicy: ImageManager.CachePolicy
    private let sizingStrategy: SizingStrategy
    private let quality: Float
    private let loadingView: () -> AnyView
    private let failureView: (LoadError) -> AnyView
    
    @State private var containerSize: CGSize = .zero
    @State private var loadingState: LoadingState = .loading

    @Environment(\.imageManager) private var imageManager: ImageManager?
    @Environment(\.displayScale) private var displayScale
    @Environment(\.asyncImageLoadAnimation) private var imageLoadAnimation
    
    public init(
        source: (any ImageURLProviding)?,
        cachePolicy: ImageManager.CachePolicy = .disk,
        sizingStrategy: SizingStrategy = .responsive,
        quality: Float = 0.85,
        @ViewBuilder loading: @escaping () -> some View = { AsyncImageView.DefaultLoadingView() },
        @ViewBuilder failure: @escaping (LoadError) -> some View = { error in AsyncImageView.DefaultFailureView(error: error) }
    ) {
        self.source = source
        self.cachePolicy = cachePolicy
        self.sizingStrategy = sizingStrategy
        self.quality = quality
        self.loadingView = { AnyView(loading()) }
        self.failureView = { error in AnyView(failure(error)) }
    }
    
    public var body: some View {
        GeometryReader { geometry in
            Group {
                switch loadingState {
                case .loading:
                    loadingView()
                case .loaded(let uiImage, _):
                    Image(uiImage: uiImage)
                        .resizable()
                        .aspectRatio(uiImage.aspectRatio, contentMode: .fill)
                case .failed(let error):
                    failureView(error)
                }
            }
            .frame(width: geometry.size.width, height: geometry.size.height, alignment: .center)
        }
        .clipped()
        .animation(loadAnimation, value: loadingState)
        .onGeometryChange(for: CGSize.self) { geometry in
            geometry.size
        } action: { newSize in
            containerSize = newSize
        }
        
        .task(id: effectiveImageURL) {
            guard let imageURL = effectiveImageURL else {
                if source == nil {
                    loadingState = .failed(.missingURL)
                }
                return
            }

            await loadImage(url: imageURL)
        }
        .accessibilityIdentifier("imageView")
    }
    
    private var loadAnimation: Animation? {
        if case .loaded(_, let source) = loadingState {
            return imageLoadAnimation(source)
        }
        return nil
    }
    
    private var imageURL: URL? {
        guard let source else { return nil }
        switch sizingStrategy {
        case .responsive:
            // Use container dimensions converted to pixels
            let width = ImageDimension.closest(to: containerSize.width).pointValue
            let height = ImageDimension.closest(to: containerSize.height).pointValue
            let pixelWidth = Int(CGFloat(width) * displayScale)
            let pixelHeight = Int(CGFloat(height) * displayScale)
            return source.url(pixelWidth: pixelWidth, pixelHeight: pixelHeight, quality: quality, sizeType: .downsize)
            
        case .fixed(let width, let height):
            // Use fixed dimensions converted to pixels
            let pixelWidth = width.map { Int(CGFloat($0) * displayScale) }
            let pixelHeight = height.map { Int(CGFloat($0) * displayScale) }
            return source.url(pixelWidth: pixelWidth, pixelHeight: pixelHeight, quality: quality, sizeType: .downsize)
            
        case .none:
            // Just use base image url without any size transformations
            return source.url
        case .fitSize(width: let width, height: let height):
            return source.url(pixelWidth: width, pixelHeight: height, quality: quality, sizeType: .around)
        }
    }

    private var effectiveImageURL: URL? {
        if sizingStrategy == .responsive {
            guard containerSize.width > 0, containerSize.height > 0 else { return nil }
        }
        return imageURL
    }
    
    private func loadImage(url: URL) async {
        do {
            loadingState = .loading

            if let imageManager {
                let (uiImage, source) = try await imageManager.loadImage(from: url, policy: cachePolicy)
                loadingState = .loaded(uiImage, source: source)
            } else {
                // Fallback to URLSession (treated as network source)
                let (data, response) = try await URLSession.shared.data(from: url)

                guard let httpResponse = response as? HTTPURLResponse,
                      (200...299).contains(httpResponse.statusCode) else {
                    throw URLError(.badServerResponse)
                }

                guard let uiImage = UIImage(data: data) else {
                    throw URLError(.cannotDecodeContentData)
                }

                loadingState = .loaded(uiImage, source: .network)
            }
        } catch {
            loadingState = .failed(.loadFailed(error))
        }
    }
    
}

// MARK: - Default Views

public extension AsyncImageView {
    struct DefaultLoadingView: View {
        @usableFromInline
        init() {}
        
        public var body: some View {
            SkeletonImage()
        }
    }
    
    struct DefaultFailureView: View {
        @usableFromInline
        let error: LoadError
        
        @usableFromInline
        init(error: LoadError) {
            self.error = error
        }
        
        public var body: some View {
//            Color.theme.background.base
            Color(red: 0.93, green: 0.93, blue: 0.93)
        }
    }
}

// MARK: - Loading State

extension AsyncImageView {
    
    public enum LoadingState: Equatable {
        public static func == (lhs: AsyncImageView.LoadingState, rhs: AsyncImageView.LoadingState) -> Bool {
            switch (lhs, rhs) {
            case (.loading, .loading):
                return true
            case (.loaded(let lhsImage, let lhsSource), .loaded(let rhsImage, let rhsSource)):
                return lhsImage === rhsImage && lhsSource == rhsSource
            case (.failed(let lhsError), .failed(let rhsError)):
                return lhsError.localizedDescription == rhsError.localizedDescription
            default:
                return false
            }
        }
        
        case loading
        case loaded(UIImage, source: ImageManager.ImageSource)
        case failed(LoadError)
        
        
    }
    
}

// MARK: - Load Error

extension AsyncImageView {
    
    public enum LoadError: Error {
        /// No URL available from the image source
        case missingURL
        /// Loading failed with an underlying error
        case loadFailed(Error)
    }
    
}

// MARK: - Convenience Initializers

extension AsyncImageView {
    
    /// Initialize with a Marriott CDN URL
    /// - Parameters:
    ///   - marriottURL: The Marriott CDN URL string. CDN transformations and rendition selection will be applied based on the sizing strategy.
    ///   - fit: Standard CDN fit preset (e.g. `.thumbnail`, `.gallery`)
    ///   - quality: Image quality (0.0 to 1.0). Lower values reduce file size but may affect visual quality
    ///   - cachePolicy: Caching policy to use (memory, disk, or none)
    ///   - loading: View to display while loading
    ///   - failure: View to display on error
    public init(
        marriottURL: String?,
        fit: MarriottImageFitSize,
        quality: Float = 0.85,
        cachePolicy: ImageManager.CachePolicy = .disk,
        @ViewBuilder loading: @escaping () -> some View = { AsyncImageView.DefaultLoadingView() },
        @ViewBuilder failure: @escaping (LoadError) -> some View = { error in AsyncImageView.DefaultFailureView(error: error) }
    ) {
        self.init(
            marriottURL: marriottURL,
            sizing: fit.sizingStrategy,
            quality: quality,
            cachePolicy: cachePolicy,
            loading: loading,
            failure: failure
        )
    }

    /// Initialize with a Marriott CDN URL
    /// - Parameters:
    ///   - marriottURL: The Marriott CDN URL string. CDN transformations and rendition selection will be applied based on the sizing strategy.
    ///   - sizing: Strategy for sizing the image. `.responsive` adapts to container size, `.fixed` uses specified dimensions, `.none` uses original size
    ///   - quality: Image quality (0.0 to 1.0). Lower values reduce file size but may affect visual quality
    ///   - cachePolicy: Caching policy to use (memory, disk, or none)
    ///   - loading: View to display while loading
    ///   - failure: View to display on error
    public init(
        marriottURL: String?,
        sizing: SizingStrategy = .responsive,
        quality: Float = 0.85,
        cachePolicy: ImageManager.CachePolicy = .disk,
        @ViewBuilder loading: @escaping () -> some View = { AsyncImageView.DefaultLoadingView() },
        @ViewBuilder failure: @escaping (LoadError) -> some View = { error in AsyncImageView.DefaultFailureView(error: error) }
    ) {
        self.init(
            source: MarriottImageSource(url: marriottURL),
            cachePolicy: cachePolicy,
            sizingStrategy: sizing,
            quality: quality,
            loading: loading,
            failure: failure
        )
    }
    
    /// Initialize with a direct URL that will be loaded without any CDN transformations
    /// - Parameters:
    ///   - url: The URL to load directly. No CDN transformations or rendition selection will be applied.
    ///   - cachePolicy: Caching policy to use
    ///   - loading: View to display while loading
    ///   - failure: View to display on error
    public init(
        url: URL?,
        cachePolicy: ImageManager.CachePolicy = .disk,
        @ViewBuilder loading: @escaping () -> some View = { AsyncImageView.DefaultLoadingView() },
        @ViewBuilder failure: @escaping (LoadError) -> some View = { error in AsyncImageView.DefaultFailureView(error: error) }
    ) {
        self.init(
            source: PlainImageURL(url: url),
            cachePolicy: cachePolicy,
            sizingStrategy: .none,
            loading: loading,
            failure: failure
        )
    }
    
    /// Initialize with a direct URL string that will be loaded without any CDN transformations
    /// - Parameters:
    ///   - url: The URL string to load directly. No CDN transformations or rendition selection will be applied.
    ///   - cachePolicy: Caching policy to use
    ///   - loading: View to display while loading
    ///   - failure: View to display on error
    public init(
        url: String?,
        cachePolicy: ImageManager.CachePolicy = .disk,
        @ViewBuilder loading: @escaping () -> some View = { AsyncImageView.DefaultLoadingView() },
        @ViewBuilder failure: @escaping (LoadError) -> some View = { error in AsyncImageView.DefaultFailureView(error: error) }
    ) {
        self.init(
            source: PlainImageURL(url: url),
            cachePolicy: cachePolicy,
            sizingStrategy: .none,
            loading: loading,
            failure: failure
        )
    }
    
}

extension UIImage {
    var aspectRatio: CGFloat? {
        guard size.width > 0, size.height > 0 else { return nil }
        return size.width / size.height
    }
}

// MARK: - Preview

#Preview {
    let images = [
        AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/ak-nycak-round-table-seating---16178:Classic-Hor",
        AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/ak-nycak-blue-bar-21304-81612:Classic-Hor",
        AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/ak-nycak-round-table-seating---16178:Classic-Ver"
    ]
    
    ScrollView {
        HeroCarousel(marriottImageURLs: images)
            .aspectRatio(1.5, contentMode: .fit)
        
        HeroCarousel(sources: images.map(PlainImageURL.init))
            .aspectRatio(2.35, contentMode: .fit)
        
        AsyncImageView(marriottURL: images.first!)
            .aspectRatio(1, contentMode: .fit)
    }
}


#Preview {
    ScrollView {
        VStack(alignment: .leading, spacing: 20) {
            VStack(alignment: .leading, spacing: 8) {
                Text("Progress Tracking Test") 
                    .font(.headline)
                AsyncImageView(url: "https://picsum.photos/seed/progress/4000/3000")
//                    .aspectRatio(3, contentMode: .fill)
                    .cornerRadius(12)
                    .shadow(radius: 4)
//                    .frame(width: 200)
            }
//            .aspectRatio(3, contentMode: .fill)
            .aspectRatio(1, contentMode: .fit)
//            .frame(height: 500)
            
            // Test different container widths to verify ImageWidth selection
            VStack(alignment: .leading, spacing: 8) {
                Text("Small (150pt container → 450px @3x)")
                    .font(.headline)
                Text("Should use ImageDimension.small")
                    .font(.caption)
                AsyncImageView(url: "https://picsum.photos/seed/small/600/400")
                    .frame(width: 150, height: 100)
                    .cornerRadius(12)
                    .shadow(radius: 4)
            }
            
            VStack(alignment: .leading, spacing: 8) {
                Text("Small (150pt container → 450px @3x)")
                    .font(.headline)
                Text("Should use ImageDimension.small")
                    .font(.caption)
                AsyncImageView(url: "https://picsum.photos/seed/small/600/400")
                    .cornerRadius(12)
                    .shadow(radius: 4)
            }
            
//            VStack(alignment: .leading, spacing: 8) {
//                Text("Small (150pt container → 450px @3x)")
//                    .font(.headline)
//                Text("Should use ImageDimension.small")
//                    .font(.caption)
//                AsyncImage(url: URL(string: "https://picsum.photos/seed/small/600/400"))
////                    .aspectRatio(contentMode: .fill)
//                    .frame(width: 150, height: 100)
////                    .cornerRadius(12)
//                    .shadow(radius: 4)
//            }
            
            VStack(alignment: .leading, spacing: 8) {
                Text("Medium (250pt container → 750px @3x)")
                    .font(.headline)
                Text("Should use ImageDimension.medium")
                    .font(.caption)
                AsyncImageView(url: "https://picsum.photos/seed/medium/900/600")
                    .frame(width: 300, height: 100)
                    .cornerRadius(12)
                    .shadow(radius: 4)
            }
            
            VStack(alignment: .leading, spacing: 8) {
                Text("Large/Trip Card (380pt container → 1140px @3x)")
                    .font(.headline)
                Text("Should use ImageDimension.large")
                    .font(.caption)
                AsyncImageView(url: "https://picsum.photos/seed/large/1600/900")
                    .frame(width: 380, height: 214)
                    .cornerRadius(12)
                    .shadow(radius: 4)
            }
            
            VStack(alignment: .leading, spacing: 8) {
                Text("Invalid URL Test")
                    .font(.headline)
                AsyncImageView(url: "https://invalid.url.test/image.jpg")
                    .frame(width: 200, height: 200)
                    .cornerRadius(12)
                    .shadow(radius: 4)
            }
        }
        .padding()
    }
}

// MARK: - View Modifiers for Image Load Animation

extension View {
    /// Set a custom animation function for image loading based on the source
    public func imageLoadAnimation(_ animation: @escaping @Sendable (ImageManager.ImageSource) -> Animation?) -> some View {
        environment(\.asyncImageLoadAnimation, animation)
    }
    
}

// MARK: - LoadingState CustomStringConvertible

//extension AsyncImageView.LoadingState: CustomStringConvertible {
//    public var description: String {
//        switch self {
//        case .pending:
//            return "pending"
//        case .loading:
//            return "loading"
//        case .loaded(_, let source):
//            return "loaded(source: \(source))"
//        case .failed(let err):
//            return "failed(\(err.localizedDescription))"
//        }
//    }
//}

// MARK: - All States Preview

#Preview("All Loading States") {
    ScrollView {
        VStack(alignment: .leading, spacing: 24) {
            Text("AsyncImageView - All States")
                .font(.largeTitle)
                .padding(.horizontal)
            
            // Pending State - Using DefaultPendingView directly
            VStack(alignment: .leading, spacing: 8) {
                Text("Pending State")
                    .font(.headline)
                    .padding(.horizontal)
                Text("Initial state before loading starts")
                    .font(.caption)
                    .foregroundStyle(.secondary)
                    .padding(.horizontal)
            }
            
            // Loading State - Using DefaultLoadingView directly
            VStack(alignment: .leading, spacing: 8) {
                Text("Loading State")
                    .font(.headline)
                    .padding(.horizontal)
                Text("Shows skeleton shimmer while loading")
                    .font(.caption)
                    .foregroundStyle(.secondary)
                    .padding(.horizontal)
                
                AsyncImageView.DefaultLoadingView()
                    .frame(height: 200)
                    .overlay(alignment: .bottomTrailing) {
                        Text("Loading: AsyncImageView.DefaultLoadingView()")
                            .font(.caption2)
                            .padding(4)
                            .background(.regularMaterial)
                            .cornerRadius(4)
                            .padding(8)
                    }
            }
            
            // Loaded State - Valid URL
            VStack(alignment: .leading, spacing: 8) {
                Text("Loaded State")
                    .font(.headline)
                    .padding(.horizontal)
                Text("Successfully loaded image")
                    .font(.caption)
                    .foregroundStyle(.secondary)
                    .padding(.horizontal)
                
                AsyncImageView(url: "https://picsum.photos/seed/loaded/800/600")
                    .frame(height: 200)
                    .overlay(alignment: .bottomTrailing) {
                        Text("Loaded from network")
                            .font(.caption2)
                            .padding(4)
                            .background(.regularMaterial)
                            .cornerRadius(4)
                            .padding(8)
                    }
            }
            
            // Failed State (Default) - Using DefaultFailureView directly
            VStack(alignment: .leading, spacing: 8) {
                Text("Failed State (Default)")
                    .font(.headline)
                    .padding(.horizontal)
                Text("Default failure view")
                    .font(.caption)
                    .foregroundStyle(.secondary)
                    .padding(.horizontal)
                
                AsyncImageView.DefaultFailureView(error: .missingURL)
                    .frame(height: 200)
                    .overlay(alignment: .bottomTrailing) {
                        Text("Failed: AsyncImageView.DefaultFailureView()")
                            .font(.caption2)
                            .padding(4)
                            .background(.regularMaterial)
                            .cornerRadius(4)
                            .padding(8)
                    }
            }
            
            // Failed State (Custom) - Invalid URL with custom failure view
            VStack(alignment: .leading, spacing: 8) {
                Text("Failed State (Custom Example)")
                    .font(.headline)
                    .padding(.horizontal)
                Text("Example of a custom failure view")
                    .font(.caption)
                    .foregroundStyle(.secondary)
                    .padding(.horizontal)
                
                AsyncImageView(
                    url: "https://invalid.url.test/image.jpg",
                    failure: { _ in
                        ZStack {
                            Color.gray.opacity(0.2)
                            VStack(spacing: 8) {
                                Image(systemName: "photo")
                                    .font(.largeTitle)
                                    .foregroundStyle(.secondary)
                                Text("Failed to load")
                                    .font(.caption)
                                    .foregroundStyle(.secondary)
                            }
                        }
                    }
                )
                .frame(height: 200)
                .overlay(alignment: .bottomTrailing) {
                    Text("Custom failure view")
                        .font(.caption2)
                        .padding(4)
                        .background(.regularMaterial)
                        .cornerRadius(4)
                        .padding(8)
                    }
            }
        }
        .padding(.vertical)
    }
}
