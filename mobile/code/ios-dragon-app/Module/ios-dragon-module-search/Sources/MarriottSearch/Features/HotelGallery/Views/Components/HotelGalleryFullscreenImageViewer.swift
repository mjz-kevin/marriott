//
//  File 2.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/18.
//

import SwiftUI
import CommonUI
import CommonData

extension HotelGallery {
    struct FullscreenImageViewer: View {
        
        @Environment(\.verticalSizeClass) private var vSizeClass
        @Binding var selectedIndex: Int?

        @State private var currentIndex: Int = 0
        @State private var showOverlay: Bool = true
        
        let images: [Property.MediaImage]
        let startIndex: Int

        var body: some View {
            GeometryReader { geometry in
                ZStack {
                    Color.black.ignoresSafeArea()

                    TabView(selection: $currentIndex) {
                        ForEach(Array(images.enumerated()), id: \.offset) { (index, image) in
                            ZoomableImageView(
                                showOverlay: $showOverlay,
                                imageUrl: image.url.absoluteString,
                                isLandscape: vSizeClass == .compact
                            )
                            .tag(index)
                            .ignoresSafeArea()
                        }
                    }
                    .tabViewStyle(.page(indexDisplayMode: .never))

                    if showOverlay {
                        VStack {
                            HStack {
                                Spacer()
                                SquareButton(icon: .system(type: .clear)) {
                                    selectedIndex = nil
                                }
                                .accessibilityIdentifier("overlayIconButton")
                                .padding(.trailing, .space.xLarge)
                                .padding(.top, 20)
                            }
                            Spacer()
                            VStack {
                                Text("\(currentIndex + 1) / \(images.count)")
                                    .textStyle(.bodySmall)
                                    .foregroundColor(.white)
                                    .padding(.bottom, .space.medium)
                                Text(images[currentIndex].title ?? "")
                                    .textStyle(.bodySmall)
                                    .foregroundColor(.white)
                                    .padding(.bottom, .space.demiXLarge)
                            }
                        }
                        .transition(.opacity)
                        .safeAreaPadding(geometry.size.height > geometry.size.width ? .top : [], .spaceRole.appMargin)
                    }
                }
                .onAppear {
                    showOverlay = true
                }
            }
            .task(id: startIndex) {
                currentIndex = startIndex
            }
        }

        private func handleTap() {
            withAnimation {
                showOverlay.toggle()
            }
        }
    }
}
