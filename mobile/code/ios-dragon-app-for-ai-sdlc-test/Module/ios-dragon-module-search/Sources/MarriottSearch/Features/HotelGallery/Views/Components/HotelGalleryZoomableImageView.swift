//
//  File 2.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/18.
//  

import SwiftUI
import CommonUI

extension HotelGallery {
    /// A zoomable image with pinch & drag gestures
    struct ZoomableImageView: View {
        @Environment(\.verticalSizeClass) private var vSizeClass

        @Binding var showOverlay: Bool
        @State private var scale: CGFloat = 1.0
        @State private var lastScale: CGFloat = 1.0
        @State private var offset: CGSize = .zero
        @State private var lastOffset: CGSize = .zero

        let imageUrl: String
        let isLandscape: Bool
        
        var body: some View {
            let image = AsyncImageView(marriottURL: imageUrl)
                .aspectRatio(contentMode: isLandscape ? .fill : .fit)
                .scaleEffect(scale)
                .offset(offset)
                .ignoresSafeArea()

            let magnification = MagnificationGesture()
                .onChanged { value in
                    scale = max(lastScale * value, 1.0)
                    withAnimation { showOverlay = false }
                }
                .onEnded { _ in
                    lastScale = max(scale, 1.0)
                    if lastScale == 1.0 { resetPosition() }
                }

            let drag = DragGesture()
                .onChanged { gesture in
                    if scale > 1 {
                        offset = CGSize(
                            width: lastOffset.width + gesture.translation.width,
                            height: lastOffset.height + gesture.translation.height
                        )
                    }
                }
                .onEnded { _ in
                    if scale > 1 {
                        lastOffset = offset
                    } else {
                        resetPosition()
                    }
                }

            let doubleTap = TapGesture(count: 2).onEnded {
                withAnimation {
                    if scale > 1 {
                        scale = 1
                        resetPosition()
                        showOverlay = true
                    } else {
                        scale = 2
                        showOverlay = false
                    }
                }
            }

            let singleTap = TapGesture().onEnded {
                withAnimation {
                    showOverlay.toggle()
                }
            }

            let tapGestures = ExclusiveGesture(doubleTap, singleTap)


            return image.gesture(
                magnification
                    .simultaneously(with: scale > 1 ? drag : nil)
            )
            .gesture(tapGestures)
            .onChange(of: vSizeClass) { _, _ in
                resetAll()
                showOverlay = true
            }
            .animation(.spring(), value: scale)
            .animation(.spring(), value: offset)
        }

        private func resetAll() {
            scale = 1.0
            lastScale = 1.0
            resetPosition()
        }

        private func resetPosition() {
            offset = .zero
            lastOffset = .zero
        }
    }
}
