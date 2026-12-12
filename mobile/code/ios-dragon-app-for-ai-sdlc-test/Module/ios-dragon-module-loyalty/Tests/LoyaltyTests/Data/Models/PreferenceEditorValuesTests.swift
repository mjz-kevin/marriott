//
//  PreferenceEditorValuesTests.swift
//  Loyalty
//
//  Created by James Kennedy on 5/27/25.
//

import Testing
import Foundation
@testable import Loyalty

@Suite("PreferenceEditorValuesTests")
struct PreferenceEditorValuesTests {
    @Test
    func editorValueTests() throws {
        // get the bundle json preferenceEditorValuesInterests.json and load it into data
        let data = try #require(MockResponse.preferenceEditorValuesInterests.data)
        
        let jsonDecoder = JSONDecoder()
        
        let prefEditorValues = try jsonDecoder.decode(PreferenceEditorValues.self, from: data)
        
        
        
        let golfPreferences = prefEditorValues.preferences(for: .golf)
        let spaPreferences = prefEditorValues.preferences(for: .spa)
        let fitnessPreferences = prefEditorValues.preferences(for: .fitness)
        let hobbiesPreferences = prefEditorValues.preferences(for: .hobbies)
        
        
        #expect(golfPreferences.first?.label == "Casual")
        #expect(spaPreferences.first?.label == "Enthusiast")
        #expect(fitnessPreferences.first?.label == "")
        #expect(hobbiesPreferences.first?.label == "Beach/Water Sports, Cooking, Live Music/Concerts, and Local Culture/Excursions")
    }
}



