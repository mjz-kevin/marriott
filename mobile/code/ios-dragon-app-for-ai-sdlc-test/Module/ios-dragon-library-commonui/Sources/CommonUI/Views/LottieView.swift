//
//  LottieView.swift
//
//
//  Created by James Cicenia on 7/17/23.
//

import SwiftUI
//#if canImport(Lottie)
import Lottie


// NB: You must add refernces to your animation .json files into the Package.swift in Themes

public struct LottieView: UIViewRepresentable {
    @Environment(\.accessibilityReduceMotion) var reduceMotion

    private var name: String
    private var loopMode: LottieLoopMode = .playOnce
    private var contentMode: UIView.ContentMode?
    private var autoPlay: Bool = true
    private var tintColor: Color?
    private var useMainThread: Bool = false
    private var animationView = LottieAnimationView()

    /// LottieView initializer
    /// - Parameters:
    ///   - name: The bundled file name (required)
    ///   - loopMode: play once (default)
    ///   - contentMode: contect aspect. .scaleAspectFit (default)
    ///   - autoPlay: true (default)
    ///   - tintColor: tint to apply (optional)
    ///   - useMainThread: Use main thread for lottie animations not supported by Core Animations
    ///   - animationView: optional
    public init(
        name: String,
        loopMode: LottieLoopMode = .playOnce,
        contentMode: UIView.ContentMode? = .scaleAspectFit,
        autoplay: Bool = true,
        tintColor: Color? = nil,
        useMainThread: Bool = false,
        animationView: LottieAnimationView = LottieAnimationView()
    ) {
        self.name = name
        self.loopMode = loopMode
        self.contentMode = contentMode
        self.autoPlay = autoplay
        self.tintColor = tintColor
        self.useMainThread = useMainThread
        self.animationView = animationView
    }

    public func makeUIView(context: UIViewRepresentableContext<LottieView>) -> UIView {
        let view = UIView(frame: .zero)
        let keypath = AnimationKeypath(keys: ["**"])
        let colorValue = lottieColorValue(from: tintColor)
        let colorProvider: ColorValueProvider? = colorValue.map { ColorValueProvider($0) }
        let animationURL = configureLottieExtensionURL()
        let isURLEndingWithDotLottie = isDotLottieFile(urlString: animationURL?.absoluteString ?? "")
        
        if isURLEndingWithDotLottie {
            if let url = animationURL {
                DotLottieFile.loadedFrom(url: url) { result in
                    guard case .success(let dotLottieFile) = result else { return }
                    animationView.loadAnimation(from: dotLottieFile)
                    animationView.play()
                }
            }
        } else {
            animationView.animation = LottieAnimation.filepath(animationURL?.path ?? "")
        }

        animationView.contentMode = contentMode ?? .scaleAspectFit
        animationView.configuration.renderingEngine = useMainThread ? .mainThread : .automatic
        animationView.loopMode = loopMode
        animationView.translatesAutoresizingMaskIntoConstraints = false

        if let colorProvider {
            animationView.setValueProvider(colorProvider, keypath: keypath)
        }
        view.addSubview(animationView)

        NSLayoutConstraint.activate([
            animationView.heightAnchor.constraint(equalTo: view.heightAnchor),
            animationView.widthAnchor.constraint(equalTo: view.widthAnchor)
        ])

        return view
    }

    public func updateUIView(_ uiView: UIView, context: UIViewRepresentableContext<LottieView>) {
        if reduceMotion {
            animationView.currentProgress = 1
        } else {
            if autoPlay {
                context.coordinator.parent.animationView.play()
            } else {
                context.coordinator.parent.animationView.stop()
            }
        }
    }

    public func makeCoordinator() -> Coordinator {
        Coordinator(self)
    }

    public class Coordinator: NSObject {
        var parent: LottieView

        init(_ parent: LottieView) {
            self.parent = parent
        }
    }

    // UIKit access methods
    public func play() {
        animationView.play()
    }

    public func stop() {
        animationView.stop()
    }

    func lottieColorValue(from color: Color?) -> LottieColor? {
        guard let color else { return nil }
        let uiColor = UIColor(color)
        var red: CGFloat = 0
        var green: CGFloat = 0
        var blue: CGFloat = 0
        var alpha: CGFloat = 0

        uiColor.getRed(&red, green: &green, blue: &blue, alpha: &alpha)

        return LottieColor(r: Double(red), g: Double(green), b: Double(blue), a: Double(alpha))
    }
    
    // MARK: - Configuration
    private func configureLottieExtensionURL() -> URL? {
        let extensions = ["json", "lottie"]
        for fileExtension in extensions {
            if let url = Bundle.module.url(forResource: name, withExtension: fileExtension) {
                return url
            }
        }
        return nil
    }
    
    private func isDotLottieFile(urlString: String) -> Bool {
        urlString.lowercased().hasSuffix(".lottie")
    }
}

struct LottieAnimationContentView: View {

    @State private var autoPlay: Bool = true

    var body: some View {
        VStack{
            Text(/*@START_MENU_TOKEN@*/"Hello, World!"/*@END_MENU_TOKEN@*/)
            Button(action: {
                self.autoPlay.toggle()
            }, label: {
                Text(autoPlay ? "Pause" : "Play")
            })

            LottieView(name: "OnboardingSlide1v2", loopMode: .playOnce)
                .frame(width: 250, height: 250)
        }
    }
}

#Preview {
    LottieAnimationContentView()
}
//#endif
