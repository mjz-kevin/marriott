#if DEBUG

import Common
import Foundation
import SwiftUI
import UIKit
import QTABTestSDK

struct ExperimentDebugScreen: View {
    private let repository = ExperimentRepository.shared as! DevExperimentRepository
    @State private var experiments: [AnyExperiment] = []

    var body: some View {
        List {
            Section {
                if experiments.isEmpty {
                    ContentUnavailableView(
                        "暂无 ABTest",
                        systemImage: "flask",
                        description: Text("已注册的 ABTest 将显示在这里。")
                    )
                } else {
                    ForEach(experiments, id: \.paramName) { abTest in
                        ExperimentValueEditor(experiment: abTest, repository: repository)
                    }
                }
            } header: {
                Text(
                    """
                    QT ABTest 配置: https://quickaplus-he-api-cn-shanghai.aliyuncs.com/abtest_results
                    左滑可【重置】为 QT 后台配置的值。
                    App 启动后每10分钟更新一次 QT 配置(含启动), 若需 QT 配置立即生效，请重启。
                    """
                )
                .textCase(nil)
            }
        }
        .navigationTitle("ABTest/Experiment")
        .onAppear {
            experiments = repository.registeredExperiments().values.sorted {
                $0.paramName.localizedStandardCompare($1.paramName) == .orderedAscending
            }
        }
    }
}

private struct ExperimentValueEditor: View {
    let experiment: AnyExperiment
    let repository: DevExperimentRepository

    @ViewBuilder
    var body: some View {
        let value = experiment.defaultValue.base

        if let value = value as? Bool {
            BoolExperimentEditor(
                paramName: experiment.paramName,
                initialValue: value,
                repository: repository
            )
        } else if let value = value as? Double {
            DoubleExperimentEditor(
                paramName: experiment.paramName,
                initialValue: value,
                repository: repository
            )
        } else if let value = value as? Int {
            IntExperimentEditor(
                paramName: experiment.paramName,
                initialValue: value,
                repository: repository
            )
        } else if let value = value as? String {
            StringExperimentEditor(
                paramName: experiment.paramName,
                initialValue: value,
                repository: repository
            )
        } else if Mirror(reflecting: value).displayStyle == .dictionary {
            DictionaryExperimentEditor(
                paramName: experiment.paramName,
                initialValue: value,
                repository: repository
            )
        } else {
            LabeledContent("Value") {
                Text("不支持的类型：\(String(reflecting: type(of: value)))")
                    .foregroundStyle(.secondary)
            }
        }
    }
}

private struct BoolExperimentEditor: View {
    let paramName: String
    let repository: DevExperimentRepository
    let initialValue: Bool
    
    @State private var value: Bool

    init(paramName: String, initialValue: Bool, repository: DevExperimentRepository) {
        self.paramName = paramName
        self.repository = repository
        self.initialValue = initialValue
        _value = State(initialValue: initialValue)
    }

    var body: some View {
        Toggle(paramName, isOn: Binding(
            get: { value },
            set: {
                value = $0
                repository.update(ExperimentEntry(paramName: paramName, defaultValue: $0))
            }
        ))
        .swipeActions(edge: .trailing, allowsFullSwipe: false) {
            Button("重置") {
                value = repository.reset(
                    ExperimentEntry(paramName: paramName, defaultValue: initialValue)
                )
            }
        }
    }
}

private struct IntExperimentEditor: View {
    let paramName: String
    let repository: DevExperimentRepository
    @State private var value: Int

    init(paramName: String, initialValue: Int, repository: DevExperimentRepository) {
        self.paramName = paramName
        self.repository = repository
        _value = State(initialValue: initialValue)
    }

    var body: some View {
        LabeledContent(paramName) {
            TextField("Value", value: Binding(
                get: { value },
                set: {
                    value = $0
                    repository.update(ExperimentEntry(paramName: paramName, defaultValue: $0))
                }
            ), format: .number)
            .multilineTextAlignment(.trailing)
            .keyboardType(.numberPad)
        }
        .swipeActions(edge: .trailing, allowsFullSwipe: false) {
            Button("重置") {
                value = repository.reset(
                    ExperimentEntry(paramName: paramName, defaultValue: value)
                )
            }
        }
    }
}

private struct DoubleExperimentEditor: View {
    let paramName: String
    let repository: DevExperimentRepository
    @State private var value: Double

    init(paramName: String, initialValue: Double, repository: DevExperimentRepository) {
        self.paramName = paramName
        self.repository = repository
        _value = State(initialValue: initialValue)
    }

    var body: some View {
        LabeledContent(paramName) {
            TextField(paramName, value: Binding(
                get: { value },
                set: {
                    value = $0
                    repository.update(ExperimentEntry(paramName: paramName, defaultValue: $0))
                }
            ), format: .number.decimalSeparator(strategy: .automatic))
            .multilineTextAlignment(.trailing)
            .keyboardType(.decimalPad)
        }
        .swipeActions(edge: .trailing, allowsFullSwipe: false) {
            Button("重置") {
                value = repository.reset(
                    ExperimentEntry(paramName: paramName, defaultValue: value)
                )
            }
        }
    }
}

private struct StringExperimentEditor: View {
    let paramName: String
    let repository: DevExperimentRepository
    @State private var value: String

    init(paramName: String, initialValue: String, repository: DevExperimentRepository) {
        self.paramName = paramName
        self.repository = repository
        _value = State(initialValue: initialValue)
    }

    var body: some View {
        LabeledContent(paramName) {
            TextField(paramName, text: Binding(
                get: { value },
                set: {
                    value = $0
                    repository.update(ExperimentEntry(paramName: paramName, defaultValue: $0))
                }
            ))
            .multilineTextAlignment(.trailing)
        }
        .swipeActions(edge: .trailing, allowsFullSwipe: false) {
            Button("重置") {
                value = repository.reset(
                    ExperimentEntry(paramName: paramName, defaultValue: value)
                )
            }
        }
    }
}

private struct DictionaryExperimentEditor: View {
    let paramName: String
    let repository: DevExperimentRepository
    let initialValue: [AnyHashable: Any]
    @State private var json: String
    @State private var validationMessage: String?
    private let fallbackValue: [String: Any]

    init(paramName: String, initialValue: Any, repository: DevExperimentRepository) {
        self.paramName = paramName
        self.repository = repository
        self.initialValue = (initialValue as? [AnyHashable: Any]) ?? [:]

        let json = Self.formattedJSON(from: initialValue)
        
        
        fallbackValue = Self.dictionary(from: json) ?? [:]
        _json = State(initialValue: json ?? String(describing: initialValue))
        _validationMessage = State(
            initialValue: json == nil ? "当前 Dictionary 无法转换为 JSON。" : nil
        )
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(paramName)
            
            TextEditor(text: Binding(
                get: { json },
                set: {
                    json = $0
                    saveIfValid($0)
                }
            ))
            .fontDesign(.default)
            .frame(minHeight: 100)
            .autocorrectionDisabled()
            .textInputAutocapitalization(.never)
            .background(Color.gray.opacity(0.1))
        }
        .overlay(alignment: .bottomLeading, content: {
            if let validationMessage {
                Text(validationMessage)
                    .font(.caption)
                    .foregroundStyle(.red)
            }
        })
        .swipeActions(edge: .trailing, allowsFullSwipe: false) {
            Button("重置") {
                let dic = repository.reset(
                    ExperimentEntry(paramName: paramName, defaultValue: initialValue)
                )
                json = Self.formattedJSON(from: dic) ?? ""
            }
        }
    }

    private func saveIfValid(_ json: String) {
        guard let dictionary = Self.dictionary(from: json) else {
            validationMessage = "请输入有效的 JSON Object。"
            return
        }

        validationMessage = nil
        repository.update(ExperimentEntry(paramName: paramName, defaultValue: dictionary))
    }

    private static func formattedJSON(from value: Any) -> String? {
        guard
            JSONSerialization.isValidJSONObject(value),
            let data = try? JSONSerialization.data(
                withJSONObject: value,
                options: [.prettyPrinted, .sortedKeys]
            )
        else {
            return nil
        }

        return String(data: data, encoding: .utf8)
    }

    private static func dictionary(from json: String?) -> [String: Any]? {
        guard
            let json,
            let data = json.data(using: .utf8),
            let object = try? JSONSerialization.jsonObject(with: data)
        else {
            return nil
        }

        return object as? [String: Any]
    }
}

private extension DevExperimentRepository {
    func resetValue<Variant: ExperimentVariant>(
        _ value: Variant,
        paramName: String
    ) -> Variant {
        return reset(ExperimentEntry(paramName: paramName, defaultValue: value))
    }
}


private struct RemoteExperimentResultsScreen: View {
    private static let endpoint = URL(
        string: "https://quickaplus-he-api-cn-shanghai.aliyuncs.com/abtest_results?appkey=0jedz6kk8vninqa6jbwbgqsu"
    )!

    @State private var formattedJSON: String?
    @State private var errorMessage: String?
    @State private var isLoading = true

    var body: some View {
        Group {
            if isLoading {
                ProgressView("正在加载…")
            } else if let errorMessage, formattedJSON == nil {
                ContentUnavailableView {
                    Label("加载失败", systemImage: "exclamationmark.triangle")
                } description: {
                    Text(errorMessage)
                } actions: {
                    Button("重试") {
                        Task {
                            await loadResults()
                        }
                    }
                }
            } else if let formattedJSON {
                VStack {
                    Text("⚠️ 仅查看,【不更新】App的QT配置")
                    ScrollView {
                        Text(formattedJSON)
                            .font(.system(.body, design: .monospaced))
                            .textSelection(.enabled)
                            .padding()
                            .frame(maxWidth: .infinity, alignment: .leading)
                    }
                }
            }
        }
        .navigationTitle("查看 QT 后台配置")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button {
                    Task {
                        await loadResults()
                    }
                } label: {
                    if isLoading {
                        ProgressView()
                    } else {
                        Label("刷新", systemImage: "arrow.clockwise")
                    }
                }
                .disabled(isLoading)
            }
        }
        .task {
            await loadResults()
        }
    }

    @MainActor
    private func loadResults() async {
        isLoading = true
        errorMessage = nil
        defer {
            isLoading = false
        }

        do {
            let request = try Self.makeRequest()
            let (data, response) = try await URLSession.shared.data(for: request)
            guard
                let httpResponse = response as? HTTPURLResponse,
                (200..<300).contains(httpResponse.statusCode)
            else {
                throw RemoteExperimentResultsError.invalidResponse
            }

            let object = try JSONSerialization.jsonObject(
                with: data,
                options: [.fragmentsAllowed]
            )
            let formattedData = try JSONSerialization.data(
                withJSONObject: object,
                options: [.prettyPrinted, .sortedKeys, .fragmentsAllowed]
            )
            guard let formattedJSON = String(data: formattedData, encoding: .utf8) else {
                throw RemoteExperimentResultsError.invalidEncoding
            }

            self.formattedJSON = formattedJSON
        } catch is CancellationError {
            return
        } catch {
            errorMessage = error.localizedDescription
        }
    }

    @MainActor
    private static func makeRequest() throws -> URLRequest {
        var request = URLRequest(url: endpoint)
        request.httpMethod = "POST"
        request.setValue("*/*", forHTTPHeaderField: "Accept")
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        let screenBounds = UIScreen.main.nativeBounds
        
        let bodyString = """
            {
              "puid": "",
              "umid": "6f91d941cff5979d182840257b533fdf",
              "sp": {
                "tzone": "\(TimeZone.current.secondsFromGMT() / 3_600)",
                "app_version": "\(appVersion)",
                "os_version": "\(UIDevice.current.systemVersion)",
                "screenHeight": "\(Int(screenBounds.height))",
                "screenWidth": "\(Int(screenBounds.width))",
                "device_brand": "Apple",
                "device_model": "arm64",
                "channel": "Dev",
                "sdk_version": "1.9.0",
                "os": "iOS",
                "package_name": "com.marriott.china.ios.dev",
                "display_name": "万豪旅享家",
                "language": "zh-Hans",
                "country": "CN",
                "carrier": ""
              },
              "ak": "0jedz6kk8vninqa6jbwbgqsu",
              "pm": "iOS",
              "abv": "1.4.5"
            }
            """
        request.httpBody = bodyString.data(using: .utf8)
        return request
    }

    private static var appVersion: String {
        Bundle.main.object(
            forInfoDictionaryKey: "CFBundleShortVersionString"
        ) as? String ?? ""
    }
}

private enum RemoteExperimentResultsError: LocalizedError {
    case invalidResponse
    case invalidEncoding

    var errorDescription: String? {
        switch self {
        case .invalidResponse:
            "服务器返回了无效响应。"
        case .invalidEncoding:
            "无法读取服务器返回的 JSON。"
        }
    }
}


#endif
