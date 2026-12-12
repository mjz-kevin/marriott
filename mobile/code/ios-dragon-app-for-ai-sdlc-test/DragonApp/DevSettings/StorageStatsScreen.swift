//
//  StorageStatsScreen.swift
//  DragonApp
//
//  Created by Cursor on 2026/8/3.
//

#if DEBUG

import SwiftUI
import CommonUI

// MARK: - Model

struct StorageBreakdownItem: Identifiable, Sendable {
    let id: String
    let title: String
    let detail: String
    let size: Int64
    let percentage: Double
    let isPresent: Bool
}

struct StorageStatsSnapshot: Sendable {
    let totalSize: Int64
    let items: [StorageBreakdownItem]
    let imageManagerCache: ImageManager.CacheSnapshot?
    let scannedAt: Date
}

// MARK: - Calculator

enum StorageStatsCalculator {
    private static let byteFormatter: ByteCountFormatter = {
        let formatter = ByteCountFormatter()
        formatter.countStyle = .file
        return formatter
    }()

    static func formattedSize(_ size: Int64) -> String {
        byteFormatter.string(fromByteCount: size)
    }

    static func calculate() -> StorageStatsSnapshot {
        let home = URL(fileURLWithPath: NSHomeDirectory(), isDirectory: true)
        let caches = home.appendingPathComponent("Library/Caches", isDirectory: true)
        let appSupport = home.appendingPathComponent("Library/Application Support", isDirectory: true)
        let documents = home.appendingPathComponent("Documents", isDirectory: true)

        let apolloSize = fileGroupSize(
            in: caches,
            baseNames: ["apollo_cache.sqlite"]
        )
        let imageCacheSize = directorySize(at: caches.appendingPathComponent("ImageCache", isDirectory: true))
        let urlCacheSize = Int64(URLCache.shared.currentDiskUsage)
        let propertyDetailSize = fileGroupSize(
            in: appSupport,
            baseNames: ["default.store"]
        )
        let propertyListSize = fileGroupSize(
            in: documents,
            baseNames: ["Property.store"]
        )

        let cachesTotal = directorySize(at: caches)
        let otherCachesSize = max(0, cachesTotal - apolloSize - imageCacheSize - urlCacheSize)

        let appSupportTotal = directorySize(at: appSupport)
        let otherAppSupportSize = max(0, appSupportTotal - propertyDetailSize)

        let documentsTotal = directorySize(at: documents)
        let otherDocumentsSize = max(0, documentsTotal - propertyListSize)

        let libraryOtherSize = max(
            0,
            directorySize(at: home.appendingPathComponent("Library", isDirectory: true))
                - cachesTotal
                - appSupportTotal
        )

        let trackedTotal = apolloSize
            + imageCacheSize
            + urlCacheSize
            + propertyDetailSize
            + propertyListSize
            + otherCachesSize
            + otherAppSupportSize
            + otherDocumentsSize
            + libraryOtherSize

        let totalSize = max(trackedTotal, directorySize(at: home))

        let rawItems: [(id: String, title: String, detail: String, size: Int64, isPresent: Bool)] = [
            (
                "apollo",
                "Apollo GraphQL 缓存",
                "Caches/apollo_cache.sqlite",
                apolloSize,
                apolloSize > 0
            ),
            (
                "imageCache",
                "图片缓存 (ImageManager)",
                "Caches/ImageCache · 上限 \(ImageManager.defaultDiskLimitBytes / (1024 * 1024)) MB · TTL \(ImageManager.defaultTTLDays) 天",
                imageCacheSize,
                FileManager.default.fileExists(atPath: caches.appendingPathComponent("ImageCache").path)
            ),
            (
                "urlCache",
                "URLCache 共享缓存",
                "URLCache.shared · AsyncImageView 已禁用",
                urlCacheSize,
                urlCacheSize > 0
            ),
            (
                "propertyDetail",
                "酒店详情数据库",
                "Application Support/default.store",
                propertyDetailSize,
                propertyDetailSize > 0
            ),
            (
                "propertyList",
                "预置酒店库",
                "Documents/Property.store",
                propertyListSize,
                propertyListSize > 0
            ),
            (
                "otherCaches",
                "其他 Caches",
                "Caches/ 中除上述项外的内容",
                otherCachesSize,
                otherCachesSize > 0
            ),
            (
                "otherAppSupport",
                "其他 Application Support",
                "Application Support/ 中除上述项外的内容",
                otherAppSupportSize,
                otherAppSupportSize > 0
            ),
            (
                "otherDocuments",
                "其他 Documents",
                "Documents/ 中除上述项外的内容",
                otherDocumentsSize,
                otherDocumentsSize > 0
            ),
            (
                "libraryOther",
                "其他 Library",
                "Preferences、WebKit 等",
                libraryOtherSize,
                libraryOtherSize > 0
            ),
        ]

        let items = rawItems
            .filter { $0.size > 0 || $0.isPresent }
            .map { entry in
                StorageBreakdownItem(
                    id: entry.id,
                    title: entry.title,
                    detail: entry.detail,
                    size: entry.size,
                    percentage: totalSize > 0 ? Double(entry.size) / Double(totalSize) : 0,
                    isPresent: entry.isPresent
                )
            }
            .sorted { $0.size > $1.size }

        return StorageStatsSnapshot(
            totalSize: totalSize,
            items: items,
            imageManagerCache: nil,
            scannedAt: .now
        )
    }

    static func makeSnapshot(imageManagerCache: ImageManager.CacheSnapshot?) -> StorageStatsSnapshot {
        let snapshot = calculate()
        return StorageStatsSnapshot(
            totalSize: snapshot.totalSize,
            items: snapshot.items,
            imageManagerCache: imageManagerCache,
            scannedAt: snapshot.scannedAt
        )
    }

    private static func fileGroupSize(in directory: URL, baseNames: [String]) -> Int64 {
        baseNames.reduce(0) { partial, baseName in
            partial + sqliteFileSize(in: directory, baseName: baseName)
        }
    }

    private static func sqliteFileSize(in directory: URL, baseName: String) -> Int64 {
        let suffixes = ["", "-wal", "-shm"]
        return suffixes.reduce(Int64(0)) { partial, suffix in
            partial + fileSize(at: directory.appendingPathComponent(baseName + suffix))
        }
    }

    private static func fileSize(at url: URL) -> Int64 {
        guard FileManager.default.fileExists(atPath: url.path),
              let values = try? url.resourceValues(forKeys: [.fileSizeKey]),
              let size = values.fileSize else {
            return 0
        }
        return Int64(size)
    }

    private static func directorySize(at url: URL) -> Int64 {
        let fileManager = FileManager.default
        guard fileManager.fileExists(atPath: url.path) else { return 0 }

        var isDirectory: ObjCBool = false
        guard fileManager.fileExists(atPath: url.path, isDirectory: &isDirectory) else { return 0 }

        if !isDirectory.boolValue {
            return fileSize(at: url)
        }

        guard let enumerator = fileManager.enumerator(
            at: url,
            includingPropertiesForKeys: [.fileSizeKey, .isDirectoryKey],
            options: [.skipsHiddenFiles]
        ) else {
            return 0
        }

        var total: Int64 = 0
        for case let fileURL as URL in enumerator {
            guard let values = try? fileURL.resourceValues(forKeys: [.fileSizeKey, .isDirectoryKey]),
                  values.isDirectory != true,
                  let size = values.fileSize else {
                continue
            }
            total += Int64(size)
        }
        return total
    }
}

// MARK: - Store

@MainActor
@Observable
final class StorageStatsStore {
    private(set) var snapshot: StorageStatsSnapshot?
    private(set) var isLoading = false
    private(set) var errorMessage: String?

    func refresh(imageManager: ImageManager?) async {
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        let imageManagerCache = await imageManager?.cacheSnapshot()
        let result = await Task.detached(priority: .utility) {
            StorageStatsCalculator.makeSnapshot(imageManagerCache: imageManagerCache)
        }.value

        snapshot = result
    }
}

// MARK: - Screen

struct StorageStatsScreen: View {
    @Environment(\.imageManager) private var imageManager
    @State private var store = StorageStatsStore()

    var body: some View {
        Group {
            if let errorMessage = store.errorMessage {
                ContentUnavailableView {
                    Label("扫描失败", systemImage: "exclamationmark.triangle")
                } description: {
                    Text(errorMessage)
                } actions: {
                    Button("重试") {
                        Task { await store.refresh(imageManager: imageManager) }
                    }
                }
            } else if store.isLoading && store.snapshot == nil {
                ProgressView("正在扫描本地存储…")
            } else if let snapshot = store.snapshot {
                statsList(snapshot)
            } else {
                ContentUnavailableView {
                    Label("暂无数据", systemImage: "internaldrive")
                } description: {
                    Text("点击刷新开始扫描")
                } actions: {
                    Button("扫描") {
                        Task { await store.refresh(imageManager: imageManager) }
                    }
                }
            }
        }
        .navigationTitle("存储统计")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button {
                    Task { await store.refresh(imageManager: imageManager) }
                } label: {
                    Image(systemName: "arrow.clockwise")
                }
                .disabled(store.isLoading)
                .accessibilityLabel("刷新")
            }
        }
        .task {
            await store.refresh(imageManager: imageManager)
        }
    }

    @ViewBuilder
    private func statsList(_ snapshot: StorageStatsSnapshot) -> some View {
        List {
            Section {
                VStack(alignment: .leading, spacing: 8) {
                    Text("应用本地存储总计")
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                    Text(StorageStatsCalculator.formattedSize(snapshot.totalSize))
                        .font(.system(.largeTitle, design: .rounded, weight: .semibold))
                    Text("扫描于 \(snapshot.scannedAt.formatted(date: .abbreviated, time: .shortened))")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                .padding(.vertical, 4)
            }

            Section("分类占比") {
                if snapshot.items.isEmpty {
                    Text("未发现可统计的存储项")
                        .foregroundStyle(.secondary)
                } else {
                    ForEach(snapshot.items) { item in
                        StorageBreakdownRow(item: item)
                    }
                }
            }

            if let cache = snapshot.imageManagerCache {
                Section("ImageManager 缓存状态") {
                    LabeledContent("磁盘占用") {
                        Text(StorageStatsCalculator.formattedSize(cache.diskUsageBytes))
                            .monospacedDigit()
                    }
                    LabeledContent("磁盘上限") {
                        Text(StorageStatsCalculator.formattedSize(cache.diskLimitBytes))
                            .monospacedDigit()
                    }
                    LabeledContent("缓存条目") {
                        Text("\(cache.diskEntryCount)")
                            .monospacedDigit()
                    }
                    LabeledContent("内存上限") {
                        Text(StorageStatsCalculator.formattedSize(Int64(cache.memoryLimitBytes)))
                            .monospacedDigit()
                    }
                    LabeledContent("TTL") {
                        Text("\(cache.defaultTTLDays) 天")
                    }
                }
            }
        }
        .listStyle(.insetGrouped)
        .overlay {
            if store.isLoading {
                ProgressView()
                    .padding()
                    .background(.regularMaterial, in: RoundedRectangle(cornerRadius: 12))
            }
        }
    }
}

// MARK: - Row

private struct StorageBreakdownRow: View {
    let item: StorageBreakdownItem

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(alignment: .firstTextBaseline) {
                VStack(alignment: .leading, spacing: 2) {
                    Text(item.title)
                        .font(.body)
                    Text(item.detail)
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }

                Spacer(minLength: 12)

                VStack(alignment: .trailing, spacing: 2) {
                    Text(StorageStatsCalculator.formattedSize(item.size))
                        .font(.body.monospacedDigit())
                    Text(item.percentage.formatted(.percent.precision(.fractionLength(1))))
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
            }

            GeometryReader { geometry in
                ZStack(alignment: .leading) {
                    Capsule()
                        .fill(Color.secondary.opacity(0.15))
                    Capsule()
                        .fill(Color.accentColor)
                        .frame(width: geometry.size.width * item.percentage)
                }
            }
            .frame(height: 6)
        }
        .padding(.vertical, 4)
    }
}

#endif
