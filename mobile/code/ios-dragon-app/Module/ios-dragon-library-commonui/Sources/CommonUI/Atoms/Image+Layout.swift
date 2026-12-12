//
//  Image+Layout.swift
//  CommonUI
//
//  Created by Paul Kim on 2/13/25.
//

import SwiftUI

public extension Image {

    enum Layout: Hashable {
        /// 1:1
        case square
        /// 2.35:1
        case wide
        /// 5:4
        case fiveFour
        /// 16:9
        case sixteenNine
        /// 1:2
        case oneTwo
        /// Custom aspect ratio
        case custom(aspectRatio: CGFloat)

        public var aspectRatio: CGFloat {
            switch self {
            case .square:
                return .imageAspectRatio.square
            case .wide:
                return .imageAspectRatio.extraWide
            case .fiveFour:
                return .imageAspectRatio.fiveFour
            case .sixteenNine:
                return .imageAspectRatio.sixteenNine
            case .oneTwo:
                return .imageAspectRatio.oneTwo
            case .custom(let aspectRatio):
                return aspectRatio
            }
        }
    }

    @MainActor
    func layout(_ layout: Layout, contentMode: ContentMode = .fill) -> some View {
        self
            .constrain(aspectRatio: layout.aspectRatio, contentMode: contentMode)
    }

    @MainActor
    func constrain(aspectRatio: CGFloat, contentMode: ContentMode = .fill) -> some View {
        self
            .resizable()
            .aspectRatio(aspectRatio, contentMode: contentMode)
            .clipShape(Rectangle())
    }

    @MainActor
    func constrain(
        width: CGFloat? = nil,
        height: CGFloat? = nil,
        contentMode: ContentMode = .fill
    ) -> some View {
        self
            .resizable()
            .aspectRatio(contentMode: contentMode)
            .frame(width: width, height: height)
            .clipShape(Rectangle())
    }

    @MainActor
    func constrain(
        minWidth: CGFloat? = nil,
        idealWidth: CGFloat? = nil,
        maxWidth: CGFloat? = nil,
        minHeight: CGFloat? = nil,
        idealHeight: CGFloat? = nil,
        maxHeight: CGFloat? = nil,
        aspectRatio: CGFloat? = nil,
        contentMode: ContentMode = .fill
    ) -> some View {
        self
            .resizable()
            .aspectRatio(aspectRatio, contentMode: contentMode)
            .frame(
                minWidth: minWidth,
                idealWidth: idealWidth,
                maxWidth: maxWidth,
                minHeight: minHeight,
                idealHeight: idealHeight,
                maxHeight: maxHeight,
                alignment: .center
            )
            .clipShape(Rectangle())
    }

}

#Preview("Image Constraint") {

    @Previewable @State var useWidth = false
    @Previewable @State var useHeight = false
    @Previewable @State var useMinWidth = false
    @Previewable @State var useMaxWidth = false
    @Previewable @State var useMinHeight = false
    @Previewable @State var useMaxHeight = false
    @Previewable @State var width: CGFloat = 200
    @Previewable @State var height: CGFloat = 200
    @Previewable @State var minWidth: CGFloat = 200
    @Previewable @State var maxWidth: CGFloat = 200
    @Previewable @State var minHeight: CGFloat = 200
    @Previewable @State var maxHeight: CGFloat = 200
    @Previewable @State var contentMode: ContentMode = .fill
    @Previewable @State var useContainerWidth = false
    @Previewable @State var useContainerHeight = false
    @Previewable @State var containerWidth: CGFloat = 200
    @Previewable @State var containerHeight: CGFloat = 200

    @Previewable @State var constraintType: String = "Fixed"
    @Previewable @State var layout: Image.Layout = .square

    let range: ClosedRange<CGFloat> = 50...300

    VStack {
        List {
            Section("Container Frame") {
                HStack {
                    Toggle("Width", isOn: $useContainerWidth)
                    Slider(value: $containerWidth, in: range)
                        .disabled(!useContainerWidth)
                }

                HStack {
                    Toggle("Height", isOn: $useContainerHeight)
                    Slider(value: $containerHeight, in: range)
                        .disabled(!useContainerHeight)
                }
            }

            Section("Image Constraint") {
                Picker("Type", selection: $constraintType) {
                    Text("Fixed").tag("Fixed")
                    Text("Flexible").tag("Flexible")
                    Text("Layout").tag("Layout")
                }
                Picker("Content Mode", selection: $contentMode) {
                    Text("Fill").tag(ContentMode.fill)
                    Text("Fit").tag(ContentMode.fit)
                }

                switch constraintType {
                case "Fixed":
                    HStack {
                        Toggle("Width", isOn: $useWidth)
                        Slider(value: $width, in: range)
                            .disabled(!useWidth)
                    }

                    HStack {
                        Toggle("Height", isOn: $useHeight)
                        Slider(value: $height, in: range)
                            .disabled(!useHeight)
                    }
                case "Flexible":
                    HStack {
                        Toggle("Min Width", isOn: $useMinWidth)
                        Slider(value: $minWidth, in: range)
                            .disabled(!useMinWidth)
                    }

                    HStack {
                        Toggle("Max Width", isOn: $useMaxWidth)
                        Slider(value: $maxWidth, in: range)
                            .disabled(!useMaxWidth)
                    }

                    HStack {
                        Toggle("Min Height", isOn: $useMinHeight)
                        Slider(value: $minHeight, in: range)
                            .disabled(!useMinHeight)
                    }

                    HStack {
                        Toggle("Max Height", isOn: $useMaxHeight)
                        Slider(value: $maxHeight, in: range)
                            .disabled(!useMaxHeight)
                    }
                case "Layout":
                    Picker("Layout", selection: $layout) {
                        Text(".square (1:1)")
                            .tag(Image.Layout.square)
                        Text(".wide (2.35:1)")
                            .tag(Image.Layout.wide)
                        Text(".fiveFour (5:4)")
                            .tag(Image.Layout.fiveFour)
                        Text(".sixteenNine (16:9)")
                            .tag(Image.Layout.sixteenNine)
                        Text(".oneTwo (1:2)")
                            .tag(Image.Layout.oneTwo)
                    }
                default:
                    EmptyView()
                }
            }
        }

        VStack {
            ZStack {
                switch constraintType {
                case "Fixed":
                    Image("Preview/Cruise", bundle: .module)
                        .constrain(
                            width: useWidth ? width : nil,
                            height: useHeight ? height : nil,
                            contentMode: contentMode
                        )
                        .border(.blue)
                case "Flexible":
                    Image("Preview/Cruise", bundle: .module)
                        .constrain(
                            minWidth: useMinWidth ? minWidth : nil,
                            maxWidth: useMaxWidth ? maxWidth : nil,
                            minHeight: useMinHeight ? minHeight : nil,
                            maxHeight: useMaxHeight ? maxHeight : nil,
                            contentMode: contentMode
                        )
                        .border(.blue)

                        .overlay {
                            if useMaxWidth {
                                HStack(spacing: 0) {
                                    Rectangle()
                                        .fill(.green)
                                        .frame(width: maxWidth/2, height: 2)
                                    Rectangle()
                                        .fill(.green)
                                        .frame(width: maxWidth/2, height: 2)
                                }
                            }
                            if useMaxHeight {
                                VStack(spacing: 0) {
                                    Rectangle()
                                        .fill(.green)
                                        .frame(width: 2, height: maxHeight/2)
                                    Rectangle()
                                        .fill(.green)
                                        .frame(width: 2, height: maxHeight/2)
                                }
                            }
                            if useMinWidth {
                                HStack(spacing: 0) {
                                    Rectangle()
                                        .fill(.red)
                                        .frame(width: minWidth/2, height: 2)
                                    Rectangle()
                                        .fill(.red)
                                        .frame(width: minWidth/2, height: 2)
                                }
                            }
                            if useMinHeight {
                                VStack(spacing: 0) {
                                    Rectangle()
                                        .fill(.red)
                                        .frame(width: 2, height: minHeight/2)
                                    Rectangle()
                                        .fill(.red)
                                        .frame(width: 2, height: minHeight/2)
                                }
                            }
                        }
                case "Layout":
                    Image("Preview/Cruise", bundle: .module)
                        .layout(layout)
                        .border(.blue)
                default:
                    EmptyView()
                }

            }
            .frame(
                width: useContainerWidth ? containerWidth : nil,
                height: useContainerHeight ? containerHeight : nil
            )
            .border(.yellow)
        }
        .padding()
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}
