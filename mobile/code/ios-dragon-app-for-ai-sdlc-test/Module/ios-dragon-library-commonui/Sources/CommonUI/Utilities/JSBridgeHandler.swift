//
//  JSBridgeHandler.swift
//  CommonUI
//
//  Created by iwang632 on 2026/4/23.
//

import WebKit
import Common

// MARK: - JSBridgeHandler - used to bidirectional communication between WKWebview and native
public final class JSBridgeHandler: NSObject {
    static let jsBridgeChannel: String = "MarriottJSBridge"
    static let jsBridgeAction: String = "action"
    static let jsBridgeParams: String = "params"
    static let jsBridgeCallbackID: String = "callbackId"
    static let jsBridgeSuccess: String = "success"
    static let jsBridgeData: String = "data"
    static let jsBridgeError: String = "error"
    
    weak var webView: WKWebView?
    private var messageHandlers: [String: ([String: Any], @escaping (Result<[String: Any], Error>) -> Void) -> Void] = [:]
    private var tracker: AnalyticsProvider?
    
    /// Called when JS invokes `openWeb` to present an in-app WebView.
    public var onOpenWeb: ((URL) -> Void)?
    
    public init(webView: WKWebView, tracker: AnalyticsProvider?) {
        self.webView = webView
        self.tracker = tracker
        super.init()
        setupMessageHandler()
        registerDefaultHandlers()
    }
    
    deinit {
        webView?.configuration.userContentController.removeScriptMessageHandler(forName: Self.jsBridgeChannel)
    }
    
    // MARK: - Setup
    private func setupMessageHandler() {
        webView?.configuration.userContentController.add(
            WeakScriptMessageHandler(self), name: Self.jsBridgeChannel
        )
        injectJSBridgeScript()
    }
    
    private func injectJSBridgeScript() {
        guard let fileURL = Bundle.module.url(forResource: "jsbridge", withExtension: "js"),
              let bridgeJSCode = try? String(contentsOf: fileURL, encoding: .utf8)
        else { return }
        let userScript = WKUserScript(
            source: bridgeJSCode,
            injectionTime: .atDocumentStart,
            forMainFrameOnly: false
        )
        webView?.configuration.userContentController.addUserScript(userScript)
    }
    
    // MARK: - register default action handler
    private func registerDefaultHandlers() {
        // open Deeplink - this is the default open deeplink handler for webview action
        registerHandler("openDeepLink") { params, callback in
            if let linkPath: String = params["path"] as? String,
               let url = URL(string: linkPath), UIApplication.shared.canOpenURL(url) {
                UIApplication.shared.open(url)
            }
        }
        
        registerHandler("openWeb") { [weak self] params, callback in
            guard let urlString = params["url"] as? String,
                  let url = URL(string: urlString) else {
                callback(.failure(NSError(
                    domain: "JSBridge",
                    code: -2,
                    userInfo: [NSLocalizedDescriptionKey: "Invalid URL"]
                )))
                return
            }

            self?.onOpenWeb?(url)
            callback(.success([:]))
        }
        
        registerHandler("aaTracking") { [weak self] params, callback in
            do {
                let event = try WebAATrackingParser.parse(params)
                let trackingEvent = WebAATrackingEvent(
                    type: event.type,
                    pageName: event.pageName,
                    properties: event.properties
                )
                
                self?.tracker?.track(event: trackingEvent)
                callback(.success([:]))
            } catch {
                callback(.failure(error))
            }
        }
    }
    
    // MARK: - register action handler
    // register the default action handler inside this file, and also can register the action handler out side
    // of this file on a view to operate more complex cta action
    public func registerHandler(
        _ name: String,
        handler: @escaping ([String: Any], @escaping (Result<[String: Any], Error>) -> Void) -> Void
    ) {
        messageHandlers[name] = handler
    }
    
    // MARK: - send callback funtion to JS
    @MainActor
    private func sendCallback(callbackId: String, result: Result<[String: Any], Error>) {
        var response: [String: Any] = [
            Self.jsBridgeCallbackID: callbackId
        ]
        
        switch result {
        case .success(let data):
            response[Self.jsBridgeSuccess] = true
            response[Self.jsBridgeData] = data
        case .failure(let error):
            response[Self.jsBridgeSuccess] = false
            response[Self.jsBridgeError] = error.localizedDescription
        }
        
        sendMessageToJS(response)
    }
    
    // MARK: - direct execute JS funtion from native
    // and the message has the same style, should contains the keys: action, params and callback
    @MainActor
    public func sendMessageToJS(_ message: [String: Any]) {
        guard let jsonData = try? JSONSerialization.data(withJSONObject: message, options: []),
              let jsonString = String(data: jsonData, encoding: .utf8) else {
            return
        }
        let jsCode = "window.MarriottJSBridge._receiveFromNative(\(jsonString));"
        webView?.evaluateJavaScript(jsCode) { result, error in
            if let error = error {
                debugPrint("send message to JS failure: \(error)")
            } else {
                debugPrint("send message to JS Successfully")
            }
        }
    }
}

// MARK: - WKScriptMessageHandler
extension JSBridgeHandler: WKScriptMessageHandler {
    public func userContentController(
        _ userContentController: WKUserContentController,
        didReceive message: WKScriptMessage
    ) {
        guard message.name == Self.jsBridgeChannel,
              let body = message.body as? [String: Any],
              let action = body[Self.jsBridgeAction] as? String else {
            return
        }
        
        let params = body[Self.jsBridgeParams] as? [String: Any] ?? [:]
        let callbackId = body[Self.jsBridgeCallbackID] as? String
                
        // execute the handler
        if let handler = messageHandlers[action] {
            handler(params) { [weak self] result in
                if let callbackId = callbackId {
                    self?.sendCallback(callbackId: callbackId, result: result)
                }
            }
        } else {
            if let callbackId = callbackId {
                sendCallback(
                    callbackId: callbackId,
                    result: .failure(NSError(domain: "JSBridge",
                                             code: -1,
                                             userInfo: [NSLocalizedDescriptionKey: "no action found: \(action)"]))
                )
            }
        }
    }
}

// Use a weak-reference proxy to break the retain cycle.
// Add this class to the file:
private final class WeakScriptMessageHandler: NSObject, WKScriptMessageHandler {
    weak var delegate: WKScriptMessageHandler?
    init(_ delegate: WKScriptMessageHandler) {
        self.delegate = delegate
    }
    
    func userContentController(_ userContentController: WKUserContentController,
                                didReceive message: WKScriptMessage) {
        delegate?.userContentController(userContentController, didReceive: message)
    }
}
