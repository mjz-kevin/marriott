//
//  AsyncImageView.swift
//  CommonUI
//
//  Created by Tao on 2025/11/6.
//  

import Foundation
import SwiftUI

extension AsyncImageView {
    public protocol ImageProvider: Sendable {
        associatedtype ImageID: Equatable
        var imageID: ImageID { get }
        @concurrent func loadImage(_ imageManger: ImageManager?) async throws -> Image
    }

    public struct BasicView<Provider: ImageProvider, Content: View>: View {
        @Environment(\.imageManager) var imageManager
        
        @State var phase: AsyncImagePhase = .empty
        
        let provider: Provider
        let buildContent: (AsyncImagePhase) -> Content
        
        public init(
            _ provider: Provider,
            @ViewBuilder buildContent: @escaping (AsyncImagePhase) -> Content = { phase in
                Group {
                    switch phase {
                    case .success(let image):
                        image.resizable().aspectRatio(contentMode: .fit)
                    default:
                        AsyncImageView.DefaultLoadingView()
                    }
                }
            }
        ) {
            self.provider = provider
            self.buildContent = buildContent
        }

        public var body: some View {
            buildContent(phase)
                .task(id: provider.imageID) {
                    do {
                        let image = try await provider.loadImage(imageManager)
                        phase = .success(image)
                    } catch {
                        phase = .failure(error)
                    }
                }
        }
    }
}

extension URL: AsyncImageView.ImageProvider {
    public var imageID: Self { self }
    
    public func loadImage(_ imageManger: ImageManager?) async throws -> Image {
        if let imageManger, let (uiImage, _) = try? await imageManger.loadImage(from: self) {
            return Image(uiImage: uiImage)
        }

        let (data, response) = try await URLSession.shared.data(from: self)
        guard let httpResponse = response as? HTTPURLResponse,
              (200...299).contains(httpResponse.statusCode) else {
            throw URLError(.badServerResponse)
        }

        guard let uiImage = UIImage(data: data) else {
            throw URLError(.cannotDecodeContentData)
        }
        return Image(uiImage: uiImage)
    }
}

extension Optional: AsyncImageView.ImageProvider where Wrapped: AsyncImageView.ImageProvider {
    public var imageID: Wrapped.ImageID? { self?.imageID }
    
    public func loadImage(_ imageManger: ImageManager?) async throws -> Image {
        guard let self else {
            throw URLError(.badURL)
        }
        return try await self.loadImage(imageManger)
    }
}
