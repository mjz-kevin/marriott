//
//  HolidayManager.swift
//  MarriottShop
//
//  Created by lyang008 on 2025/9/4.
//

import Foundation

struct HolidayRule {
    let component: HolidayComponent
    let isHoliday: Bool
    let extra: HolidayExtra
    
    struct HolidayComponent {
        let year: Int?
        let month: Int?
        let day: Int?
        
        public init(parameters: [String: Int?]) {
            year = parameters["year"] ?? nil
            month = parameters["month"] ?? nil
            day = parameters["day"] ?? nil
        }
    }
    
    struct HolidayExtra {
        var title: String = ""
        var shouldHighlight: Bool = false
        
        public init(parameters: [String: Any]) {
            title = parameters["title_zh"] as? String ?? ""
            shouldHighlight = parameters["highlight_zh"] as? Bool ?? false
        }
    }
    
    init(parameters: [String: Any]) {
        component = HolidayComponent(parameters: parameters["component"] as? [String: Int?] ?? ["": 0])
        isHoliday = parameters["isHoliday"] as? Bool ?? false
        extra = HolidayExtra(parameters: parameters["extra"] as? [String: Any] ?? ["": ""])
    }
}


@MainActor
@Observable
public final class HolidayManager {
    private var holidayRules: [HolidayRule] = []
    private var holidayRulesOverrides: [HolidayRule] = []
    
    func load()  {
        guard holidayRules.isEmpty || holidayRulesOverrides.isEmpty else {
            return
        }
        
        Task {
            let jsonFileName = "cn_holiday_config"
            guard let url = Bundle.module.url(
                forResource: jsonFileName,
                withExtension: "json"
            ) else { return }
            
            if let data = try? Data(contentsOf: url) {
                initModel(data: data as NSData)
            }
        }
    }
    
    func findMatchingRule(by day: Calendar.Day) -> HolidayRule? {
        if let override = holidayRulesOverrides.first(where: {
            $0.component.day == day.dayComponent && $0.component.month == day.monthComponent && $0.component.year == day.yearComponent
        }) {
            return override
        } else if let rule = holidayRules.first(where: {
            $0.component.day == day.dayComponent && $0.component.month == day.monthComponent
        }) {
            return rule
        }
        
        return nil
    }
}

// Private functions
extension HolidayManager {
    private func initModel(data: NSData) {
        guard let dict = try? JSONSerialization.jsonObject(with: data as Data, options: []) as? [String: Any] ?? ["BAD": "JSON"] else { return }
        
        if let rules = dict["RULES"] as? [[String: Any]] {
            handleRules(rules)
        }
        
        if let overrides = dict["OVERRIDES"] as? [[String: Any]]{
            handleOverrides(overrides)
        }
    }
    
    private func handleRules(_ arr: [[String: Any]]) {
        for item in arr {
            let rules = HolidayRule(parameters: item)
            holidayRules.append(rules)
        }
    }
    
    private func handleOverrides(_ arr: [[String: Any]]) {
        for item in arr {
            let overrides = HolidayRule(parameters: item)
            holidayRulesOverrides.append(overrides)
        }
    }
}
