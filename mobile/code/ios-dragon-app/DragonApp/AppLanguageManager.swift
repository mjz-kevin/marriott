//
//  AppLanguageManager.swift
//  DragonApp
//
//  Created by mhou516 on 2025/12/17.
//

import Foundation

enum AppLanguage: String {
    case zhHans = "zh-Hans"
    case en = "en"
}

enum AppLanguageManager {

    private static let storageKey = "appLanguage"

    static var current: AppLanguage {
        if let raw = UserDefaults.standard.string(forKey: storageKey),
           let lang = AppLanguage(rawValue: raw) {
            return lang
        }
        return .zhHans
    }

    static func setupOnLaunch() {
        let lang = current
        // 保存用户选择
        UserDefaults.standard.set(lang.rawValue, forKey: storageKey)
        // 设置系统语言偏好
        UserDefaults.standard.set([lang.rawValue], forKey: "AppleLanguages")
        UserDefaults.standard.synchronize()
    }

    static func setLanguage(_ lang: AppLanguage) {
        UserDefaults.standard.set(lang.rawValue, forKey: storageKey)
        UserDefaults.standard.set([lang.rawValue], forKey: "AppleLanguages")
        UserDefaults.standard.synchronize()
    }
}
