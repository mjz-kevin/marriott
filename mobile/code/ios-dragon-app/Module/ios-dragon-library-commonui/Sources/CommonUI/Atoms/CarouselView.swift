//
//  CarouselView.swift
//  CommonUI
//
//  Created by Paul Kim on 4/8/25.
//

import SwiftUI

/// m-carousel
/// https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=18810-3298&m=dev
@available(*, deprecated, message: "Use Carousel instead. Carousel uses iOS 18 features for seamless infinite scrolling without async delays and respects parent layout constraints.")
public struct CarouselView<Data: RandomAccessCollection, Content: View>: View {
    
    private let data: Data
    private let content: (Data.Element) -> Content
    private let ignoreEdges: Edge.Set?
    private let clip: Bool?
    private let indicatorPadding: CGFloat
    private let isDisplayNumberIndicator: Bool
    
    private var items: [Data.Element] { Array(data) }
    
    @State private var selection: Int
    
    public init(_ data: Data, ignoreEdges: Edge.Set? = nil, clip: Bool? = true, indicatorPadding: CGFloat = SpaceToken.spaceLarge.size, isDisplayNumberIndicator: Bool = false, @ViewBuilder content: @escaping (Data.Element) -> Content) {
        self.data = data
        self.content = content
        self.ignoreEdges = ignoreEdges
        self.clip = clip
        self.indicatorPadding = indicatorPadding
        self.isDisplayNumberIndicator = isDisplayNumberIndicator
        self._selection = State(initialValue: 1)
    }
    
    private func wrappedIndex(for displayIndex: Int) -> Int {
        let count = items.count
        guard count > 0 else { return 0 }
        switch displayIndex {
        case 0:
            return count - 1
        case count + 1:
            return 0
        default:
            return displayIndex - 1
        }
    }
    
    public var body: some View {
        TabView(selection: $selection) {
            ForEach(0..<data.count + 2, id: \.self) { item in
                let index = wrappedIndex(for: item)
                if items.indices.contains(index) {
                    content(items[index])
                        .tag(item)
                        .ignoresSafeAreaIfNeeded(ignoreEdges)
                }
            }
        }
        .ignoresSafeAreaIfNeeded(ignoreEdges)
        .onChange(of: selection) {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                if (selection == 0) {
                    selection = data.count
                } else if selection == data.count + 1 {
                    selection = 1
                }
            }
        }
        .tabViewStyle(.page(indexDisplayMode: .never))
        .overlay(alignment: .bottom) {
            CarouselDotsIndicator(count: data.count, selection: selection - 1)
                .padding(.bottom, indicatorPadding)
                .allowsHitTesting(false)
        }
        .overlay(alignment: .bottomTrailing) {
            if isDisplayNumberIndicator {
                CarouselNumberIndicator(count: data.count, selection: selection - 1)
                    .padding(.bottom, indicatorPadding)
                    .padding(.trailing, .spaceRole.appMargin)
                    .allowsHitTesting(false)
            }
        }
        .accessibilityElement(children: .contain)
        .accessibilityIdentifier("carouselView")
    }
}

struct IgnoreSafeAreaIfNeeded: ViewModifier {
    let edges: Edge.Set?

    func body(content: Content) -> some View {
        if let edges {
            content.ignoresSafeArea(edges: edges)
        } else {
            content
        }
    }
}

struct ClipIfNeeded: ViewModifier {
    let clip: Bool?

    func body(content: Content) -> some View {
        if let clip, clip == true {
            content.clipped()
        } else {
            content
        }
    }
}

extension View {
    func ignoresSafeAreaIfNeeded(_ edges: Edge.Set?) -> some View {
        self.modifier(IgnoreSafeAreaIfNeeded(edges: edges))
    }
    
    func clipIfNeeded(_ clip: Bool = true) -> some View {
        self.modifier(ClipIfNeeded(clip: clip))
    }
}



/// The below preview is commented out because it's been deprecated
//
//#Preview {
//    
//    let imageNames = ["Preview/Cruise", "Preview/Family", "Preview/Golf"]
//    
//    VStack {
//        CarouselView(imageNames) { imageName in
//            Image(imageName, bundle: .module)
//                .constrain(aspectRatio: .imageAspectRatio.sixteenNine)
//                .overlay {
//                    GeometryReader { geometry in
//                        VStack(spacing: 0) {
//                            Spacer()
//                            ThemeStyle.gradientOverlay.default
//                                .frame(height: geometry.size.height * 0.6)
//                        }
//                    }
//                }
//                .background(.red)
//        }
//        .aspectRatio(.imageAspectRatio.sixteenNine, contentMode: .fit)
//        
//        CarouselView(imageNames) { imageName in
//            VStack {
//                Text(imageName)
//                    .textStyle(.titleSmall)
//                
//                Text("Lorem ipsum dolor sit amet consectetur adipiscing elit. Sit amet consectetur adipiscing elit quisque faucibus ex. Adipiscing elit quisque faucibus ex sapien vitae pellentesque.")
//                    .textStyle(.bodyMedium)
//            }
//        }
//        .aspectRatio(.imageAspectRatio.sixteenNine, contentMode: .fit)
//    }
//    
//}
