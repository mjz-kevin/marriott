//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 9/22/25.
//

import SwiftUI
import LinkPresentation

public struct ShareSheet: UIViewControllerRepresentable {
    let content: [Any]
    let previewImageURL: URL?
    let previewTitle: String?

    public init(text: String, previewTitle: String? = nil, previewImageURL: URL? = nil) {
        self.content = [text]
        self.previewTitle = previewTitle
        self.previewImageURL = previewImageURL
    }

    public init(content: [Any], previewTitle: String? = nil, previewImageURL: URL? = nil) {
        self.content = content
        self.previewTitle = previewTitle
        self.previewImageURL = previewImageURL
    }

    public func makeUIViewController(context: Context) -> UIActivityViewController {
        let activityViewController = UIActivityViewController(
            activityItems: content.map { item in
                if previewImageURL != nil || previewTitle != nil {
                    return ShareActivityItemSource(
                        item: item,
                        previewTitle: previewTitle,
                        previewImageURL: previewImageURL
                    )
                } else {
                    return item
                }
            },
            applicationActivities: nil
        )

        return activityViewController
    }

    public func updateUIViewController(_ uiViewController: UIActivityViewController, context: Context) {
    }
}

class ShareActivityItemSource: NSObject, UIActivityItemSource {
    private let item: Any
    private let previewTitle: String?
    private let previewImageURL: URL?

    init(item: Any, previewTitle: String?, previewImageURL: URL?) {
        self.item = item
        self.previewImageURL = previewImageURL
        self.previewTitle = previewTitle
        super.init()
    }

    func activityViewControllerPlaceholderItem(_ activityViewController: UIActivityViewController) -> Any {
        return item
    }

    func activityViewController(_ activityViewController: UIActivityViewController, itemForActivityType activityType: UIActivity.ActivityType?) -> Any? {
        return item
    }

    func activityViewControllerLinkMetadata(_ activityViewController: UIActivityViewController) -> LPLinkMetadata? {
        let metadata = LPLinkMetadata()
        metadata.title = previewTitle

        if let imageURL = previewImageURL {
            let provider = NSItemProvider()
            provider.registerObject(ofClass: UIImage.self, visibility: .all) { completion in
                URLSession.shared.dataTask(with: imageURL) { data, response, error in
                    DispatchQueue.main.async {
                        if let data = data, let image = UIImage(data: data) {
                            completion(image, nil)
                        } else {
                            // Use a simple fallback image
                            let fallbackImage = UIImage(systemName: "photo") ?? UIImage()
                            completion(fallbackImage, nil)
                        }
                    }
                }.resume()
                return nil
            }
            metadata.imageProvider = provider
        }

        return metadata
    }
}

extension View {
    public func shareSheet(
        isPresented: Binding<Bool>,
        text: String,
        previewTitle: String? = nil,
        previewImageURL: URL? = nil
    ) -> some View {
        sheet(isPresented: isPresented) {
            ShareSheet(
                text: text,
                previewTitle: previewTitle,
                previewImageURL: previewImageURL
            )
        }
    }

    public func shareSheet(
        isPresented: Binding<Bool>,
        content: [Any],
        previewTitle: String? = nil,
        previewImageURL: URL? = nil
    ) -> some View {
        sheet(isPresented: isPresented) {
            ShareSheet(
                content: content,
                previewTitle: previewTitle,
                previewImageURL: previewImageURL
            )
        }
    }
}


#Preview {
    ShareSheet(text: "Hello, World!", previewTitle: "District LA", previewImageURL: URL(string: "/is/image/marriotts7prod/ak-nycak-round-table-seating---16178:Classic-Hor"))
}
