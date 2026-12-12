//
//  PhoneNumberFormatterTests.swift
//  Common
//
//  Created by Bain Kennedy on 1/28/25.
//

import Testing
import Common

struct PhoneNumberFormatterTests {
    
    @Test func formatsUSNumberWithCountry() async throws {
        let phoneFormatter = try PhoneNumberFormatter()
        let usPhone = phoneFormatter.format(number: "+18187062699", country: "us")
        
        #expect("\(usPhone)" == "+1 (818) 706-2699")
    }
    
    @Test func formatsCNMobileWithCountry() async throws {
        let phoneFormatter = try PhoneNumberFormatter()
        let chinaPhone = phoneFormatter.format(number: "+86 135 1234 5678", country: "cn")
        
        #expect("\(chinaPhone)" == "+86 135 1234 5678")
    }
    
    @Test func formatForDisplayInfersCountryFromPlusPrefix() async throws {
        #expect(PhoneNumberFormatter.formatForDisplay("+18187062699") == "+1 (818) 706-2699")
        #expect(PhoneNumberFormatter.formatForDisplay("+8613512345678") == "+86 135 1234 5678")
        #expect(PhoneNumberFormatter.formatForDisplay("+13405550100") == "+1 (340) 555-0100")
        #expect(PhoneNumberFormatter.formatForDisplay("+1 212 4656741") == "+1 (212) 465-6741")
    }
    
    @Test func formatForDisplayUsesProvidedCountryForNationalNumbers() async throws {
        #expect(PhoneNumberFormatter.formatForDisplay("13512345678", countryCode: "CN") == "+86 135 1234 5678")
        #expect(PhoneNumberFormatter.formatForDisplay("8187062699", countryCode: "US") == "+1 (818) 706-2699")
    }
    
    @Test func formatForDisplayFallsBackToOriginalWhenUnparseable() async throws {
        let raw = "not-a-phone"
        #expect(PhoneNumberFormatter.formatForDisplay(raw) == raw)
        #expect(PhoneNumberFormatter.formatForDisplay(nil) == "")
        #expect(PhoneNumberFormatter.formatForDisplay("") == "")
    }
    
    @Test func formatForDisplayReformatsExtension() async throws {
        #expect(PhoneNumberFormatter.formatForDisplay("+91 20 66411111; ext= 64") == "+91 20 6641 1111,64")
        #expect(PhoneNumberFormatter.formatForDisplay("+91 020 9545572295; ext= NA").contains("ext") == false)
    }
    
    @Test func numberForDialingStripsExtensionAndGrouping() async throws {
        #expect(PhoneNumberFormatter.numberForDialing("+91 20 66411111; ext= 64") == "+912066411111")
        #expect(PhoneNumberFormatter.numberForDialing("+86 135 1234 5678") == "+8613512345678")
        #expect(PhoneNumberFormatter.numberForDialing("++123++") == "+123")
        #expect(PhoneNumberFormatter.numberForDialing("13512345678") == "13512345678")
        #expect(PhoneNumberFormatter.numberForDialing("٨٦١٣٥") == nil)
        #expect(PhoneNumberFormatter.numberForDialing(nil) == nil)
        #expect(PhoneNumberFormatter.numberForDialing("") == nil)
    }
    
    @Test func telURLUsesTelScheme() async throws {
        #expect(PhoneNumberFormatter.telURL("+86 135 1234 5678") == URL(string: "tel://+8613512345678"))
        #expect(PhoneNumberFormatter.telURL("13512345678") == URL(string: "tel://13512345678"))
        #expect(PhoneNumberFormatter.telURL(nil) == nil)
    }
    
    @Test func phoneNumberFormatStyleMatchesFormatForDisplay() async throws {
        #expect("13512345678".formatted(.phoneNumber(countryCode: "CN")) == "+86 135 1234 5678")
        #expect("+18187062699".formatted(.phoneNumber) == "+1 (818) 706-2699")
        #expect("not-a-phone".formatted(.phoneNumber) == "not-a-phone")
    }
    
    @Test func markdownWrapsFormattedNumberInTelLink() async throws {
        #expect(
            PhoneNumberFormatter.markdown("+8613512345678")
            == "[+86 135 1234 5678](tel://%2B8613512345678)"
        )
        #expect(
            PhoneNumberFormatter.markdown("8187062699", countryCode: "US")
            == "[+1 (818) 706-2699](tel://%2B18187062699)"
        )
        #expect(PhoneNumberFormatter.markdown("not-a-phone") == "not-a-phone")
    }
    
    @Test func attributedForDisplayKeepsTelLinkWithoutExtraStyle() async throws {
        let attributed = PhoneNumberFormatter.attributedForDisplay("+8613512345678")
        #expect(String(attributed.characters) == "+86 135 1234 5678")
        let links = attributed.runs.compactMap(\.link)
        #expect(links.contains { $0.absoluteString.contains("8613512345678") })
    }
}
