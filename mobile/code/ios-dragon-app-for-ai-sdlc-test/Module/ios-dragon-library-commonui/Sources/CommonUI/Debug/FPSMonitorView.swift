//
//  FPSMonitorView.swift
//  MarriottShop
//
//  Created by Ethan on 12/23/25.
//

#if DEBUG
import SwiftUI

public struct FPSMonitorView: View {
    @State private var fps: Double = 0
    @State private var displayLink: CADisplayLink?
    @State private var lastTimestamp: CFTimeInterval = 0
    @State private var frameCount: Int = 0
    
    public var body: some View {
        HStack(spacing: 4) {
            Image(systemName: "speedometer")
                .font(.system(size: 10, weight: .medium))
            Text(verbatim: "\(Int(fps)) FPS")
                .font(.system(size: 11, weight: .semibold))
                .monospacedDigit()
        }
        .foregroundStyle(fpsColor)
        .padding(.horizontal, 8)
        .padding(.vertical, 4)
        .background {
            RoundedRectangle(cornerRadius: 6)
                .fill(.ultraThinMaterial)
        }
        .overlay {
            RoundedRectangle(cornerRadius: 6)
                .strokeBorder(fpsColor.opacity(0.3), lineWidth: 1)
        }
        .shadow(color: .black.opacity(0.2), radius: 4, x: 0, y: 2)
        .onAppear {
            startMonitoring()
        }
        .onDisappear {
            stopMonitoring()
        }
    }
    
    private var fpsColor: Color {
        switch fps {
        case 50...120:
            return .green
        case 30..<50:
            return .yellow
        default:
            return .red
        }
    }
    
    private func startMonitoring() {
        let displayLink = CADisplayLink(target: DisplayLinkTarget { timestamp in
            updateFPS(timestamp: timestamp)
        }, selector: #selector(DisplayLinkTarget.update(displayLink:)))
        
        displayLink.add(to: .main, forMode: .common)
        self.displayLink = displayLink
    }
    
    private func stopMonitoring() {
        displayLink?.invalidate()
        displayLink = nil
    }
    
    private func updateFPS(timestamp: CFTimeInterval) {
        if lastTimestamp == 0 {
            lastTimestamp = timestamp
            return
        }
        
        frameCount += 1
        let elapsed = timestamp - lastTimestamp
        
        // 每 0.5 秒更新一次 FPS 显示
        if elapsed >= 0.5 {
            fps = Double(frameCount) / elapsed
            frameCount = 0
            lastTimestamp = timestamp
        }
    }
    
    public init() { }
}

private class DisplayLinkTarget: NSObject {
    private let callback: (CFTimeInterval) -> Void
    
    init(callback: @escaping (CFTimeInterval) -> Void) {
        self.callback = callback
        super.init()
    }
    
    @objc func update(displayLink: CADisplayLink) {
        callback(displayLink.timestamp)
    }
}

#Preview {
    ZStack {
        Color.gray.opacity(0.1)
            .ignoresSafeArea()
        
        VStack {
            FPSMonitorView()
            
            ScrollView {
                LazyVStack(spacing: 16) {
                    ForEach(0..<50) { index in
                        RoundedRectangle(cornerRadius: 12)
                            .fill(.blue.gradient)
                            .frame(height: 100)
                            .padding(.horizontal)
                    }
                }
            }
        }
    }
}

public struct DismissibleOnTapModifier: ViewModifier {
    @State private var isVisible = true
    
    public func body(content: Content) -> some View {
        if isVisible {
            content
                .onTapGesture {
                    withAnimation(.easeInOut(duration: 0.2)) {
                        isVisible = false
                    }
                }
                .transition(.opacity.combined(with: .scale))
        }
    }
}

public extension View {
    func dismissibleOnTap() -> some View {
        modifier(DismissibleOnTapModifier())
    }
}
#endif
