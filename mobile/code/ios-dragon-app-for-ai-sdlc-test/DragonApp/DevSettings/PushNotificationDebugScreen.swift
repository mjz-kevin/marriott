//
//  PushNotificationDebugScreen.swift
//  DragonApp
//

#if DEBUG

import Common
import SwiftUI
import UniformTypeIdentifiers

struct PushNotificationDebugScreen: View {
    @Bindable private var recorder = PushNotificationDebugRecorder.shared
    @State private var deviceToken = PushNotificationService.shared.deviceToken

    var body: some View {
        List {
            deviceTokenSection

            if recorder.records.isEmpty {
                Section {
                    ContentUnavailableView {
                        Label("暂无推送记录", systemImage: "bell.slash")
                    } description: {
                        Text("点击系统通知打开 App 后，完整 payload 会显示在这里。")
                    }
                }
            } else {
                Section("推送记录") {
                    ForEach(recorder.records) { record in
                        NavigationLink {
                            PushNotificationDebugDetailScreen(record: record)
                        } label: {
                            PushNotificationDebugRow(record: record)
                        }
                    }
                    .onDelete { indexSet in
                        indexSet
                            .map { recorder.records[$0] }
                            .forEach { recorder.delete($0) }
                    }
                }
            }
        }
        .listStyle(.insetGrouped)
        .navigationTitle(DebugSettingsType.pushNotifications.label)
        .toolbar {
            if !recorder.records.isEmpty {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("清空", role: .destructive) {
                        recorder.clearAll()
                    }
                }
            }
        }
        .onAppear {
            refreshDeviceToken()
        }
    }

    private var deviceTokenSection: some View {
        Section("Device Token") {
            if let deviceToken {
                Text(deviceToken)
                    .font(.system(.caption, design: .monospaced))
                    .textSelection(.enabled)

                Button("复制 Device Token") {
                    UIPasteboard.general.string = deviceToken
                }
            } else {
                Text("尚未获取，请确认已授权推送通知。")
                    .foregroundStyle(.secondary)

                Button("刷新") {
                    refreshDeviceToken()
                }
            }
        }
    }

    private func refreshDeviceToken() {
        deviceToken = PushNotificationService.shared.deviceToken
    }
}

private struct PushNotificationDebugRow: View {
    let record: PushNotificationDebugRecord

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack {
                Text(record.title ?? "（无标题）")
                    .font(.headline)
                    .lineLimit(1)

                Spacer(minLength: 8)

                Text(record.trigger.label)
                    .font(.caption)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 2)
                    .background(.quaternary, in: Capsule())
            }

            if let body = record.body {
                Text(body)
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                    .lineLimit(2)
            }

            Text(record.receivedAt.formatted(date: .abbreviated, time: .standard))
                .font(.caption)
                .foregroundStyle(.tertiary)
        }
        .padding(.vertical, 4)
    }
}

private struct PushNotificationDebugDetailScreen: View {
    let record: PushNotificationDebugRecord

    @Bindable private var recorder = PushNotificationDebugRecorder.shared
    @State private var parsedRoot: [String: JSONValue]?
    @State private var parseError: String?
    @State private var savedFileURL: URL?
    @State private var saveError: String?
    @State private var isExporting = false

    var body: some View {
        List {
            summarySection

            if let parsedRoot {
                Section("Payload") {
                    ForEach(parsedRoot.keys.sorted(), id: \.self) { key in
                        JSONValueRow(
                            key: key,
                            value: parsedRoot[key] ?? .null,
                            path: key
                        )
                    }
                    .font(.system(size: 13, design: .monospaced))
                }
            } else if let parseError {
                Section {
                    Text(parseError)
                        .foregroundStyle(.red)
                }
            }

            Section("原始 JSON") {
                Text(record.formattedJSON)
                    .font(.system(size: 12, design: .monospaced))
                    .textSelection(.enabled)
            }

            if let savedFileURL {
                Section("已保存") {
                    LabeledContent("文件名", value: savedFileURL.lastPathComponent)
                    LabeledContent("路径", value: savedFileURL.path(percentEncoded: false))
                        .font(.caption)
                }
            }

            if let saveError {
                Section {
                    Text(saveError)
                        .foregroundStyle(.red)
                }
            }
        }
        .navigationTitle("推送详情")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItemGroup(placement: .topBarTrailing) {
                Button("复制 JSON") {
                    UIPasteboard.general.string = record.formattedJSON
                }

                ShareLink(item: shareFileURL()) {
                    Image(systemName: "square.and.arrow.up")
                }

                Button("保存到文件库") {
                    saveJSON()
                }
            }
        }
        .fileExporter(
            isPresented: $isExporting,
            document: PushNotificationJSONFile(data: record.payloadJSON),
            contentType: .json,
            defaultFilename: record.exportFilename
        ) { result in
            switch result {
            case .success:
                saveError = nil
            case .failure(let error):
                saveError = error.localizedDescription
            }
        }
        .task {
            parsePayload()
        }
    }

    @ViewBuilder
    private var summarySection: some View {
        Section("摘要") {
            LabeledContent("触发方式", value: record.trigger.label)
            LabeledContent("时间", value: record.receivedAt.formatted(date: .abbreviated, time: .standard))
            if let title = record.title {
                LabeledContent("标题", value: title)
            }
            if let body = record.body {
                LabeledContent("内容", value: body)
            }
        }
    }

    private func parsePayload() {
        do {
            parsedRoot = try JSONValue.parseRootObject(from: record.payloadJSON)
            parseError = nil
        } catch {
            parsedRoot = nil
            parseError = error.localizedDescription
        }
    }

    private func saveJSON() {
        do {
            savedFileURL = try recorder.saveToDocuments(record)
            saveError = nil
            isExporting = true
        } catch {
            saveError = error.localizedDescription
        }
    }

    private func shareFileURL() -> URL {
        if let savedFileURL {
            return savedFileURL
        }

        let temporaryURL = FileManager.default.temporaryDirectory
            .appending(path: record.exportFilename)
        try? record.payloadJSON.write(to: temporaryURL, options: .atomic)
        return temporaryURL
    }
}

private struct PushNotificationJSONFile: FileDocument {
    static var readableContentTypes: [UTType] { [.json] }

    var data: Data

    init(data: Data) {
        self.data = data
    }

    init(configuration: ReadConfiguration) throws {
        data = configuration.file.regularFileContents ?? Data()
    }

    func fileWrapper(configuration: WriteConfiguration) throws -> FileWrapper {
        FileWrapper(regularFileWithContents: data)
    }
}

#endif
