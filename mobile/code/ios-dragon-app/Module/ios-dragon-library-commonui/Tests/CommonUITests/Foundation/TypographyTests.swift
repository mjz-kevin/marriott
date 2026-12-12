//
//  Test.swift
//  Common
//
//  Created by Alan Downs on 10/21/24.
//

import Testing
import SwiftUI
@testable import CommonUI

struct TypographyTests {
    
    @Suite("Text Style Tests")
    struct TextStyleTests {
        #expect(TextStyleModifier.Style.titleSmall.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 30),
            lineHeight: 33,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.subtitleSmall.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 14),
            lineHeight: 17.5,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.subtitleMedium.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 16),
            lineHeight: 20,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.subtitleLarge.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 18),
            lineHeight: 22.5,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.subtitleExtraLarge.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 22),
            lineHeight: 27.5,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.subtitleXLarge.values == TextStyleModifier.Style.subtitleExtraLarge.values)
        #expect(TextStyleModifier.Style.bodyXXSmall.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Regular, size: 11),
            lineHeight: 16.5,
            kerning: 0,
            paragraphSpacing: 8
        ))
        #expect(TextStyleModifier.Style.bodyExtraSmall.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Regular, size: 12),
            lineHeight: 18,
            kerning: 0,
            paragraphSpacing: 8
        ))
        #expect(TextStyleModifier.Style.bodySmall.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Regular, size: 14),
            lineHeight: 21,
            kerning: 0,
            paragraphSpacing: 8
        ))
        #expect(TextStyleModifier.Style.bodySmallUnderline.values == TextStyleModifier.Style.bodySmall.values)
        #expect(TextStyleModifier.Style.bodyMedium.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Regular, size: 16),
            lineHeight: 24,
            kerning: 0,
            paragraphSpacing: 8
        ))
        #expect(TextStyleModifier.Style.bodyMediumUnderline.values == TextStyleModifier.Style.bodyMedium.values)
        #expect(TextStyleModifier.Style.bodyLarge.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Regular, size: 18),
            lineHeight: 27,
            kerning: 0,
            paragraphSpacing: 8
        ))
        #expect(TextStyleModifier.Style.labelExtraSmall.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 12),
            lineHeight: 12,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.labelSmall.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 14),
            lineHeight: 14,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.overline.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 12),
            lineHeight: 12,
            kerning: 1.5,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.formLabel.values == TextStyleModifier.Style.overline.values)
        #expect(TextStyleModifier.Style.formInputLarge.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Regular, size: 18),
            lineHeight: 18,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.formInputExtraLarge.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Regular, size: 22),
            lineHeight: 22,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.formHintLarge.values == TextStyleModifier.Style.formInputLarge.values)
        #expect(TextStyleModifier.Style.formHintExtraLarge.values == TextStyleModifier.Style.formInputExtraLarge.values)
        #expect(TextStyleModifier.Style.errorExtraSmall.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 12),
            lineHeight: 18,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.errorSmall.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 14),
            lineHeight: 21,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.attentionExtraSmall.values == TextStyleModifier.Style.errorExtraSmall.values)
        #expect(TextStyleModifier.Style.attentionSmall.values == TextStyleModifier.Style.errorSmall.values)
        #expect(TextStyleModifier.Style.buttonSmall.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 13),
            lineHeight: 13,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.buttonMedium.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 16),
            lineHeight: 16,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.buttonLarge.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 18),
            lineHeight: 18,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.buttonNavBar.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 11),
            lineHeight: 16.5,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.numericExtraSmall.values == TypographyValues(
            font: Font.marriottUI(name: .swiss721BT_Bold, size: 10),
            lineHeight: 10,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.numericSmall.values == TypographyValues(
            font: Font.marriottUI(name: .swiss721BT_Medium, size: 30),
            lineHeight: 30,
            kerning: -0.5,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.numericMedium.values == TypographyValues(
            font: Font.marriottUI(name: .swiss721BT_BoldCondensed, size: 48),
            lineHeight: 48,
            kerning: -3,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.numericLarge.values == TypographyValues(
            font: Font.marriottUI(name: .swiss721BT_BoldCondensed, size: 90),
            lineHeight: 90,
            kerning: -3,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.priceActive.values == TypographyValues(
            font: Font.marriottUI(name: .swiss721BT_Medium, size: 22),
            lineHeight: 22,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.priceSmall.values == TypographyValues(
            font: Font.marriottUI(name: .swiss721BT_Medium, size: 14),
            lineHeight: 14,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.priceCurrencyActive.values == TypographyValues(
            font: Font.marriottUI(name: .swiss721BT_Medium, size: 16),
            lineHeight: 16,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.priceCurrencySmall.values == TypographyValues(
            font: Font.marriottUI(name: .swiss721BT_Medium, size: 12),
            lineHeight: 12,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.priceCurrencyActiveCN.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 16),
            lineHeight: 16,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.priceCurrencySmallCN.values == TypographyValues(
            font: Font.marriottUI(name: .notoSansSC_Medium, size: 12),
            lineHeight: 12,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.priceSavingsExtraLarge.values == TypographyValues(
            font: Font.marriottUI(name: .swiss721BT_Medium, size: 22),
            lineHeight: 26,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.priceSavingsLarge.values == TypographyValues(
            font: Font.marriottUI(name: .swiss721BT_Medium, size: 18),
            lineHeight: 18,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.priceSavingsMedium.values == TypographyValues(
            font: Font.marriottUI(name: .swiss721BT_Medium, size: 16),
            lineHeight: 16,
            kerning: 0,
            paragraphSpacing: 0
        ))
        #expect(TextStyleModifier.Style.priceSavingsSmall.values == TypographyValues(
            font: Font.marriottUI(name: .swiss721BT_Regular, size: 12),
            lineHeight: 12,
            kerning: 0,
            paragraphSpacing: 0
        ))
    }
    
    @Suite("Paragraph Style Tests")
    struct ParagraphStyleTests {
        @Test("Paragraph style pins lines to the applied line height")
        func paragraphStyleLineHeightTest() {
            let values = TextStyleModifier.Style.bodySmall.values
            let paragraphStyle = values.makeParagraphStyle()
            
            #expect(values.shouldApplyLineHeight)
            #expect(paragraphStyle.minimumLineHeight == values.appliedLineHeight)
            #expect(paragraphStyle.maximumLineHeight == values.appliedLineHeight)
            #expect(paragraphStyle.lineSpacing == 0)
        }
        
        @Test("Paragraph style leaves natural line height for compact styles")
        func paragraphStyleNaturalLineHeightTest() {
            let values = TextStyleModifier.Style.overline.values
            let paragraphStyle = values.makeParagraphStyle()
            
            #expect(!values.shouldApplyLineHeight)
            #expect(paragraphStyle.minimumLineHeight == 0)
            #expect(paragraphStyle.maximumLineHeight == 0)
        }
        
        @Test("Subtitle uses design line height when below font metrics")
        func subtitleAppliedLineHeightTest() {
            let values = TextStyleModifier.Style.subtitleSmall.values
            
            #expect(values.lineHeight == 17.5)
            #expect(values.appliedLineHeight == 17.5)
            #expect(values.shouldApplyLineHeight)
        }
        
        @Test("Compact button styles keep natural line height")
        func compactButtonAppliedLineHeightTest() {
            let values = TextStyleModifier.Style.buttonSmall.values
            
            #expect(values.appliedLineHeight == values.font.lineHeight)
            #expect(!values.shouldApplyLineHeight)
        }
    }
    
    @Suite("Text Style Modifier Tests")
    struct TextStyleModifierTests {
        @Test("Modifier init sets values correctly")
        @MainActor func textStyleModifierInitTest() {
            let modifier = TextStyleModifier(.attentionExtraSmall)
            
            #expect(modifier.style == TextStyleModifier.Style.attentionExtraSmall)
        }
        
        @Test("Underline styles are flagged correctly")
        func underlineStyleFlagsTest() {
            #expect(TextStyleModifier.Style.bodySmallUnderline.isUnderlined)
            #expect(TextStyleModifier.Style.bodyMediumUnderline.isUnderlined)
            #expect(!TextStyleModifier.Style.bodySmall.isUnderlined)
        }
        
        @Test("SwiftUI line spacing matches applied and font line heights")
        func swiftUILineSpacingTest() {
            let values = TextStyleModifier.Style.subtitleSmall.values
            
            #expect(values.swiftUILineSpacing == values.appliedLineHeight - values.font.lineHeight)
        }
    }
}
