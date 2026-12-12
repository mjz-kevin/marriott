//
//  FilesScreen.swift
//  DragonApp
//
//  Created by Tao on 2026/6/9.
//  


#if DEBUG

import SwiftUI
import QuickLook
import UniformTypeIdentifiers

// MARK: - Model

struct FileBrowserItem: Identifiable, Hashable {
    let url: URL
    let isDirectory: Bool

    var id: URL { url }
    var name: String { url.lastPathComponent }

    var contentType: UTType? {
        if isDirectory { return .folder }
        return UTType(filenameExtension: url.pathExtension)
    }

    var iconName: String {
        if isDirectory { return "folder.fill" }
        guard let type = contentType else { return "doc.fill" }
        if type.conforms(to: .image) { return "photo.fill" }
        if type.conforms(to: .movie) || type.conforms(to: .video) { return "film.fill" }
        if type.conforms(to: .audio) { return "music.note" }
        if type.conforms(to: .pdf) { return "doc.richtext.fill" }
        if type.conforms(to: .json) || type.conforms(to: .xml) { return "curlybraces" }
        if type.conforms(to: .plainText) || type.conforms(to: .text) { return "doc.text.fill" }
        return "doc.fill"
    }

    var iconColor: Color {
        isDirectory ? .blue : .secondary
    }
}

// MARK: - Store

@MainActor
@Observable
final class FileBrowserStore {
    private(set) var items: [FileBrowserItem] = []
    private(set) var errorMessage: String?

    let directoryURL: URL
    private let fileManager = FileManager.default

    init(directoryURL: URL) {
        self.directoryURL = directoryURL
    }

    func load() {
        errorMessage = nil
        do {
            let urls = try fileManager.contentsOfDirectory(
                at: directoryURL,
                includingPropertiesForKeys: [.isDirectoryKey, .contentModificationDateKey, .fileSizeKey],
                options: []
            )

            items = try urls.map { url in
                let values = try url.resourceValues(forKeys: [.isDirectoryKey])
                return FileBrowserItem(url: url, isDirectory: values.isDirectory ?? false)
            }
            .sorted { lhs, rhs in
                if lhs.isDirectory != rhs.isDirectory {
                    return lhs.isDirectory && !rhs.isDirectory
                }
                return lhs.name.localizedStandardCompare(rhs.name) == .orderedAscending
            }
        } catch {
            items = []
            errorMessage = error.localizedDescription
        }
    }

    func formattedSize(for url: URL) -> String? {
        guard let values = try? url.resourceValues(forKeys: [.fileSizeKey]),
              let size = values.fileSize else { return nil }
        return ByteCountFormatter.string(fromByteCount: Int64(size), countStyle: .file)
    }

    func formattedDate(for url: URL) -> String? {
        guard let values = try? url.resourceValues(forKeys: [.contentModificationDateKey]),
              let date = values.contentModificationDate else { return nil }
        return date.formatted(date: .abbreviated, time: .shortened)
    }

    func delete(_ item: FileBrowserItem) {
        do {
            try fileManager.removeItem(at: item.url)
            load()
        } catch {
            errorMessage = error.localizedDescription
        }
    }
}

// MARK: - FilesScreen

struct FilesScreen: View {
    let directoryURL: URL

    @State private var store: FileBrowserStore
    @State private var previewItem: PreviewItem?
    @State private var itemPendingDeletion: FileBrowserItem?

    init(_ directoryURL: URL) {
        self.directoryURL = directoryURL
        _store = State(initialValue: FileBrowserStore(directoryURL: directoryURL))
    }

    var body: some View {
        Group {
            if let errorMessage = store.errorMessage {
                ContentUnavailableView {
                    Label("无法读取目录", systemImage: "exclamationmark.triangle")
                } description: {
                    Text(errorMessage)
                } actions: {
                    Button("重试") { store.load() }
                }
            } else if store.items.isEmpty {
                ContentUnavailableView {
                    Label("文件夹为空", systemImage: "folder")
                } description: {
                    Text("当前目录没有文件")
                } actions: {
                    
                }
            } else {
                fileList
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .navigationTitle(navigationTitle)
        .toolbar { toolbarContent }
        .sheet(item: $previewItem) { item in
            FilePreviewSheet(url: item.url)
        }
        .alert("确认删除？", isPresented: deleteConfirmationPresented) {
            Button("删除", role: .destructive) {
                if let item = itemPendingDeletion {
                    store.delete(item)
                }
                itemPendingDeletion = nil
            }
            Button("取消", role: .cancel) {
                itemPendingDeletion = nil
            }
        } message: {
            if let item = itemPendingDeletion {
                if item.isDirectory {
                    Text("文件夹「\(item.name)」及其中的所有内容将被删除，此操作不可撤销。")
                } else {
                    Text("文件「\(item.name)」将被删除，此操作不可撤销。")
                }
            }
        }
        .task {
            store.load()
        }
    }

    private var navigationTitle: String {
        directoryURL.lastPathComponent
    }

    private var deleteConfirmationPresented: Binding<Bool> {
        Binding(
            get: { itemPendingDeletion != nil },
            set: { isPresented in
                if !isPresented {
                    itemPendingDeletion = nil
                }
            }
        )
    }

    private var fileList: some View {
        List {
            ForEach(store.items) { item in
                if item.isDirectory {
                    NavigationLink {
                        FilesScreen(item.url)
                    } label: {
                        FileBrowserRow(item: item, store: store)
                    }
                    .deleteActions(for: item, pendingDeletion: $itemPendingDeletion)
                } else {
                    FileBrowserRow(item: item, store: store)
                        .contentShape(Rectangle())
                        .onTapGesture {
                            previewItem = PreviewItem(url: item.url)
                        }
                        .fileActions(previewItem: $previewItem, pendingDeletion: $itemPendingDeletion, item: item)
                }
            }
        }
        .listStyle(.insetGrouped)
    }

    @ToolbarContentBuilder
    private var toolbarContent: some ToolbarContent {
        ToolbarItem(placement: .topBarTrailing) {
            Button {
                store.load()
            } label: {
                Image(systemName: "arrow.clockwise")
            }
            .accessibilityLabel("刷新")
        }
    }
}

// MARK: - Row

private struct FileBrowserRow: View {
    let item: FileBrowserItem
    let store: FileBrowserStore

    var body: some View {
        HStack(spacing: 12) {
            Image(systemName: item.iconName)
                .font(.title3)
                .foregroundStyle(item.iconColor)
                .frame(width: 28)

            VStack(alignment: .leading, spacing: 4) {
                Text(item.name)
                    .font(.body)
                    .lineLimit(2)

                if !item.isDirectory {
                    HStack(spacing: 8) {
                        if let size = store.formattedSize(for: item.url) {
                            Text(size)
                        }
                        if let date = store.formattedDate(for: item.url) {
                            Text(date)
                        }
                    }
                    .font(.caption)
                    .foregroundStyle(.secondary)
                }
            }

            Spacer(minLength: 0)
        }
        .padding(.vertical, 4)
    }
}

// MARK: - Item Actions

private extension View {
    func deleteActions(for item: FileBrowserItem, pendingDeletion: Binding<FileBrowserItem?>) -> some View {
        self
            .contextMenu {
                Button(role: .destructive) {
                    pendingDeletion.wrappedValue = item
                } label: {
                    Label("删除", systemImage: "trash")
                }
            }
            .swipeActions(edge: .leading, allowsFullSwipe: true) {
                Button(role: .destructive) {
                    pendingDeletion.wrappedValue = item
                } label: {
                    Label("删除", systemImage: "trash")
                }
            }
    }

    func fileActions(
        previewItem: Binding<PreviewItem?>,
        pendingDeletion: Binding<FileBrowserItem?>,
        item: FileBrowserItem
    ) -> some View {
        self
            .contextMenu {
            Button {
                previewItem.wrappedValue = PreviewItem(url: item.url)
            } label: {
                Label("预览", systemImage: "eye")
            }

            ShareLink(item: item.url) {
                Label("分享", systemImage: "square.and.arrow.up")
            }

            Divider()

            Button(role: .destructive) {
                pendingDeletion.wrappedValue = item
            } label: {
                Label("删除", systemImage: "trash")
            }
        }
        .swipeActions(edge: .leading, allowsFullSwipe: true) {
            Button(role: .destructive) {
                pendingDeletion.wrappedValue = item
            } label: {
                Label("删除", systemImage: "trash")
            }
        }
        .swipeActions(edge: .trailing, allowsFullSwipe: false) {
            ShareLink(item: item.url) {
                Label("分享", systemImage: "square.and.arrow.up")
            }
            .tint(.blue)

            Button {
                previewItem.wrappedValue = PreviewItem(url: item.url)
            } label: {
                Label("预览", systemImage: "eye")
            }
            .tint(.green)
        }
    }
}

// MARK: - Preview (Quick Look / UIKit)

private struct PreviewItem: Identifiable {
    let id = UUID()
    let url: URL
}

/// 预览容器：SwiftUI 导航栏 + Quick Look 内容区。
private struct FilePreviewSheet: View {
    let url: URL

    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            QuickLookPreview(url: url)
                .ignoresSafeArea(edges: .bottom)
                .navigationTitle(url.lastPathComponent)
                .navigationBarTitleDisplayMode(.inline)
                .toolbar {
                    ToolbarItem(placement: .cancellationAction) {
                        Button("关闭") { dismiss() }
                    }
                    ToolbarItem(placement: .primaryAction) {
                        ShareLink(item: url) {
                            Image(systemName: "square.and.arrow.up")
                        }
                    }
                }
        }
    }
}

private struct QuickLookPreview: UIViewControllerRepresentable {
    let url: URL

    func makeCoordinator() -> Coordinator {
        Coordinator(url: url)
    }

    func makeUIViewController(context: Context) -> QLPreviewController {
        let controller = QLPreviewController()
        controller.dataSource = context.coordinator
        return controller
    }

    func updateUIViewController(_ uiViewController: QLPreviewController, context: Context) {
        context.coordinator.url = url
        uiViewController.reloadData()
    }

    final class Coordinator: NSObject, QLPreviewControllerDataSource {
        var url: URL

        init(url: URL) {
            self.url = url
        }

        func numberOfPreviewItems(in controller: QLPreviewController) -> Int { 1 }

        func previewController(_ controller: QLPreviewController, previewItemAt index: Int) -> QLPreviewItem {
            url as NSURL
        }
    }
}

#endif
