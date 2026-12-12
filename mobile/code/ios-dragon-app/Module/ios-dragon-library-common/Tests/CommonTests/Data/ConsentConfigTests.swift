//
//  ConsentConfigTests.swift
//  Common
//
//  Created by Bai Kennedy on 1/31/25.
//

import Testing
@testable import Common
import Foundation

@Suite(.serialized)
struct ConsentConfigTests {

    @Test("JSON Parsing Tests", .tags(.currentWorkSet))
    func parsingTests() async throws {
        let _ = try openRuleSet()
    }
    
    @Test("Consent Precedent Tests", .tags(.currentWorkSet))
    func precedentTests() async throws {
        let configConsent = try openRuleSet()
        
        #expect(configConsent.validPrecedents(ruleCountry: "US", locale: "zh").count == 4)
        #expect(configConsent.validPrecedents(ruleCountry: "US", locale: "en").count == 2)
        #expect(configConsent.validPrecedents(ruleCountry: "AU", locale: "en").count == 1)
        #expect(configConsent.validPrecedents(ruleCountry: "AU", locale: "zh").count == 3)
        #expect(configConsent.validPrecedents(ruleCountry: "CA", locale: "zh").count == 2)
    }
    
    
    
    
    @Test("Checks to make sure proper consent is found", .tags(.currentWorkSet))
    func properConsentGroupTest() async throws {
        
        let consentConfig = try openRuleSet()
        
        let rule = try #require(consentConfig.findBestRule(for: "join", country: "CA", locale: "zh"))
        
        #expect(rule.country == "*")
        #expect(rule.locale == "zh")
        #expect(rule.context == "join")
    }
    
    @Test("Check to See if MRTCommon decodes properly", .tags(.currentWorkSet))
    func decodeMRTCommonTests() throws {
        let consentConfig = try openRuleSet()
        
        let node = try #require(consentConfig.mrtCommon["terms-and-use-join"])
        
        if case .dataSection(let dataSection) = node {
            #expect(dataSection.sectionType == "terms")
            #expect(dataSection.isRequired == false)
            #expect(dataSection.needsAllOrNone == false)
        } else {
            #expect(Bool(false), "Did not decode correctly")
        }
        
        // Looking for Random Nested Value
        let globalStatement = "Global Privacy Statement"
        let globalStatementZH = "全球隐私声明"
        let url = "/marriott/privacy-modal.mi"
        
        let gsNode = try #require(consentConfig.mrtCommon["terms-type"])
        
        if case .container(let nodeContainer) = gsNode {
            let globalStatementNode = try #require(nodeContainer["global-statement"])
                
            switch globalStatementNode {
            case .data(let data):
                #expect(data.localizedTitles["en"] == globalStatement)
                #expect(data.localizedTitles["zh"] == globalStatementZH)
                #expect(data.url == url)
            default:
                #expect(Bool(false), "Did not decode properly")
            }
        } else {
            #expect(Bool(false), "Did not decode properly")
        }
        
    }
    
    
    @Test("Get China rule for Join", .tags(.currentWorkSet))
    func chinaJoinBestRuleTest() async throws {
        let consentConfig = try openRuleSet()
        
        let rule = try #require(consentConfig.findBestRule(for: "join", country: "CN", locale: "zh"))
        
        #expect(rule.country == "CN")
        #expect(rule.locale == "*")
        #expect(rule.context == "join")
        #expect(rule.localizedTitles["en"] == "Don’t miss account updates, program news and exclusive savings offers")
        #expect(rule.localizedTitles["zh"] == "请勿错过账户动态、会员计划资讯和专属优惠信息")
        
        let sections = rule.sections
        
        #expect(sections.count == 2)
        if case .section(let marketingSection) = try #require(sections.first) {
            #expect(marketingSection.title == "Marketing")
            #expect(marketingSection.sectionType == "marketing")
            #expect(!marketingSection.isRequired)
            #expect(!marketingSection.needsAllOrNone)
            
            
        } else {
            #expect(Bool(false), "Did not properly get marketing info")
        }
        
        
        if case .section(let privacySection) = try #require(sections.last) {
            #expect(privacySection.title == "Privacy")
            #expect(privacySection.sectionType == "privacy")
            #expect(privacySection.isRequired)
            #expect(!privacySection.needsAllOrNone)
            
            let agreeTerms = try #require(privacySection.items?.first)
            
            if case .mrtCommonItem(let commonItem) = agreeTerms {
                #expect(commonItem.type == "DeviceBOOL")
                #expect(commonItem.url == "")
                #expect(commonItem.localizedTitles["en"] == "By signing up, I agree to the Marriott Group’s Terms of Use and Loyalty Program Terms and Conditions, and to the Marriott Group’s processing of my personal data in accordance with the Mainland China Privacy Statement.")
                #expect(commonItem.localizedTitles["zh"] == "通过注册，我同意万豪集团的《使用条款》和万豪旅享家《常客计划细则及条款》，并同意万豪集团根据《中国大陆隐私声明》处理我的个人信息。")
                
                
                #expect(commonItem.links == [
                    "$$MRTCommon.terms-of-use-join",
                    "$$MRTCommon.terms-and-conds-join",
                    "$$MRTCommon.cross-border.china-statement"
                  ])
            } else {
                #expect(Bool(false), "Did not get correct section items: \(agreeTerms)")
            }
            
        } else {
            #expect(Bool(false), "Did not properly get privacy info")
        }
    }
    
    @Test func smallerItem() throws {
        let bundleURL = try #require(Bundle.module.url(forResource: "sectionItem2", withExtension: "json"))
        let jsonData = try Data(contentsOf: bundleURL)
        let json = try #require(String(data: jsonData, encoding: .utf8))
        
        let decoder = JSONDecoder()
        
        let data = json.data(using: .utf8)!
        
        do {
            let refernce = try decoder.decode(SectionItem.self, from: data)
            
            switch refernce {
            case .mrtCommonItem(let commonItem):
                print("Section: \(commonItem.localizedTitles["en"] ?? "No Title")")
            default:
                print("What do we have here: \(refernce)")
            }
        } catch {
            print("Error: \(error)")
            throw error
        }
        
        
    }
    
    
    enum TestError: Error {
        case notExpected
    }

}
