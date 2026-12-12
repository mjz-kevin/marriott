//
//  LanguageService.swift
//  UXL
//
//  Created by Bain Kennedy on 1/14/25.
//
import NaturalLanguage


public enum TransliterateLanguage: String {
    case chinese = "CHINESE"
    case arabic = "ARABIC"
    case japanese = "JAPANESE"
    case korean = "KOREAN"
    case russian = "RUSSIAN"
    case english = "ENGLISH"
    
    var sourceLanguage: GraphQLEnum<UXLGraph.TransliterateSourceLanguage> {
        return .init(rawValue: rawValue)
    }
    
    var targetLanguage: GraphQLEnum<UXLGraph.TransliterateTargetLanguage> {
        return .init(rawValue: rawValue)
    }
}

enum LanguageServiceError: Error {
    case multipleLanguagesDetected
    case transliterationFailed
}

protocol LanguageServices {
    func transliterationRequired(for text: [String]) throws -> TransliterateLanguage?
    func provideTransliteration(for text: [String]) async throws -> [String]
}


class UXLLanguageServices: LanguageServices {
    let languageCodesThatNeedTransliteration: [String] = ["zh", "ar", "ja", "ko", "ru"]
    let apolloService: ApolloGQLService
    
    init(apolloService: ApolloGQLService) {
        self.apolloService = apolloService
    }
    
    private func getRootLanguage(_ language: String) -> String {
        return String(language.prefix(2))
    }
    
    private func detectRootLanguages(in texts: [String]) -> [String: [String]] {
        var languageMap: [String: [String]] = [:]
        
        
        let recognizer = NLLanguageRecognizer()
        
        for text in texts {
            recognizer.reset()
            recognizer.processString(text)
            if let detectedLanguage = recognizer.dominantLanguage?.rawValue {
                let rootLanguage = getRootLanguage(detectedLanguage)
                languageMap[rootLanguage, default: []].append(text)
                
            } else {
                languageMap["unknown", default: []].append(text)
            }
        }
        
        return languageMap
    }
    
    func transliterationRequired(for texts: [String]) throws -> TransliterateLanguage? {
        let languageMap = detectRootLanguages(in: texts)
        
        if languageMap.keys.filter(languageCodesThatNeedTransliteration.contains(_:)).count > 1 {
            throw LanguageServiceError.multipleLanguagesDetected
        }
        
        let language = languageMap.keys.first ?? "unknown"
        
        switch language {
        case "zh": return .chinese
        case "ar": return .arabic
        case "ja": return .japanese
        case "ko": return .korean
        case "ru": return .russian
        default: return .none
        }
    }
    
    func provideTransliteration(for text: [String]) async throws -> [String] {
        return []
    }
}



