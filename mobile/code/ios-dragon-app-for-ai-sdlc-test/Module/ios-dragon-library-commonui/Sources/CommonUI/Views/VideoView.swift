//
//  VideoView.swift
//  CommonUI
//
//  Created by Bain Kennedy on 12/12/24.
//


import SwiftUI
import AVFoundation

public struct VideoView: View {
    let videoUrl: URL
    
    @State private var player: AVPlayer?
    
    public init(url: URL) {
        self.videoUrl = url
    }
    
    public var body: some View {
        PlayerView(player: $player)
            .onAppear {
                if let player, !player.isPlaying {
                    player.play()
                }
            }
            .task {
                let playerItem = AVPlayerItem(url: videoUrl)
                player = AVPlayer(playerItem: playerItem)
                player?.play()
            }
    }
}

extension AVPlayer {
    var isPlaying: Bool {
        return rate != 0 && error == nil
    }
}

// MARK: - PlayerView

/// View representable for PlayerUIView
fileprivate struct PlayerView: UIViewRepresentable {
    
    @Binding var player: AVPlayer?
    
    func makeUIView(context: Context) -> PlayerUIView {
        return PlayerUIView(player: player)
    }

    func updateUIView(_ playerView: PlayerUIView, context: UIViewRepresentableContext<PlayerView>) {
        playerView.playerLayer.player = player
    }

}


// MARK: - PlayerUIView

/// A custom UIView that draws an AVPlayer layer for the purpose of removing player control elements.
fileprivate class PlayerUIView: UIView {
    
    let playerLayer = AVPlayerLayer()

    init(player: AVPlayer?) {
        super.init(frame: .zero)
        playerLayer.player = player
        
        // set the appropriate gravity to fill the view with the video, either .resizeAspectFill or .resize
        playerLayer.videoGravity = .resizeAspectFill
        
        layer.addSublayer(playerLayer)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        playerLayer.frame = bounds
    }
    
}


// MARK: - Previews

//#Preview {
//    NavigationStack {
//        VStack {
//            VideoView(url: Bundle.module.url(forResource: "animation_account_video", withExtension: "mp4")!)
//                .frame(height: 500)
//                .ignoresSafeArea()
//            Spacer()
//            NavigationLink("Next", destination: Text("Sample"))
//        }
//    }
//}
