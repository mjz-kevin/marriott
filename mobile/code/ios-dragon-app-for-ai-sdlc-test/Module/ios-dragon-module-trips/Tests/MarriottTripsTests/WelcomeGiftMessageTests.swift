import Testing
import Foundation
import Common
import CommonData
@testable import MarriottTrips

@Suite("WelcomeGiftMessage")
@MainActor
struct WelcomeGiftMessageTests {

    private static let platinumWelcomeGiftZH =
        "获享1,000点积分欢迎礼品、伴手好物或餐饮优惠。如果您选择伴手好物或餐饮优惠，请在抵达时告知我们。"
    private static let goldWelcomeGiftZH = "尊享 500 点积分欢迎赠礼。"

    private static let welcomeGiftV2JSON = """
    {
        "Mobile_Native_App_Links": {},
        "Mobile_Native_App_Phone_Numbers": {},
        "Mobile_Password_Rules": {
            "validationregexs": {}
        },
        "Mobile_Native_App_Elite_Benefit_CheckIn_V2": {
            "Welcome_Gift_Message_Keys": {
                "LC_Platinum_NonResort": "Benefits1000AFB",
                "AK_Gold_NonResort": "Benefits500",
                "LC_Gold_NonResort": "Benefits500"
            },
            "Welcome_Gift_Message_Strings": {
                "Benefits1000AFB": "Enjoy a welcome gift of 1,000 points, an amenity, or a food and beverage offering. If you prefer the amenity or food and beverage offering, let us know when you arrive.",
                "Benefits1000AFB_zh": "获享1,000点积分欢迎礼品、伴手好物或餐饮优惠。如果您选择伴手好物或餐饮优惠，请在抵达时告知我们。",
                "Benefits500": "Enjoy a welcome gift of 500 points",
                "Benefits500_zh": "尊享 500 点积分欢迎赠礼。"
            }
        }
    }
    """

    private func v2Config() throws -> AppConfiguration {
        try JSONDecoder().decode(AppConfiguration.self, from: Data(Self.welcomeGiftV2JSON.utf8))
    }

    private func luxuryCollectionProperty(participateRewards: Bool) -> PropertyData {
        PropertyData(
            id: "NYCMQ",
            name: "New York Marriott Marquis",
            contact: nil,
            brandCode: "LC",
            brandName: "The Luxury Collection",
            gmtOffset: "America/New_York",
            currency: "USD",
            openingDate: "1985-09-03",
            participateRewards: participateRewards,
            newProperty: false,
            latitude: 40.758854999999997,
            longitude: -73.985868999999994,
            maxNumberInRooms: 4,
            mobileKeyEnabled: true,
            bookable: true,
            hasSpa: true,
            hasGolf: false,
            hasFitness: true,
            isResort: false,
            matchingSearchFacets: [],
            descriptions: [],
            acceptedPaymentMethods: nil
        )
    }

    private func eligibleTrip(participateRewards: Bool = true, isOnlineTravelAgent: Bool = false) -> Trip {
        let trip = TripBuilder().build()
        trip.property.data = luxuryCollectionProperty(participateRewards: participateRewards)
        trip.reservation.isOnlineTravelAgent = isOnlineTravelAgent
        return trip
    }

    @Test("V2 content maps LC Platinum NonResort zh copy")
    func appConfigurationResolvesLocalizedCopy() throws {
        let config = try v2Config()
        #expect(
            config.welcomeGiftMessage(brand: "LC", rewardsLevel: .platinum, isResort: false, locale: "zh")
            == Self.platinumWelcomeGiftZH
        )
        #expect(
            config.welcomeGiftMessage(brand: "AK", rewardsLevel: .gold, isResort: false, locale: "zh")
            == Self.goldWelcomeGiftZH
        )
        #expect(config.welcomeGiftMessage(brand: "ZZ", rewardsLevel: .platinum, isResort: false, locale: "zh") == nil)
        #expect(
            config.welcomeGiftMessage(brand: "LC", rewardsLevel: .platinum, isResort: false, locale: "fr")
            == "Enjoy a welcome gift of 1,000 points, an amenity, or a food and beverage offering. If you prefer the amenity or food and beverage offering, let us know when you arrive."
        )
        #expect(config.welcomeGiftMessage(brand: "", rewardsLevel: .platinum, isResort: false, locale: "zh") == nil)
        #expect(config.welcomeGiftMessage(brand: "LC", rewardsLevel: .member, isResort: false, locale: "zh") == nil)
        #expect(config.welcomeGiftMessage(brand: "LC", rewardsLevel: .silver, isResort: false, locale: "zh") == nil)
    }

    @Test("Eligible platinum returns the LC NonResort zh string")
    func eligiblePlatinumReturnsMappedString() throws {
        let message = CheckInWelcomeGift.message(
            for: eligibleTrip(),
            rewardsLevel: .platinum,
            appConfig: try v2Config(),
            mobileConfig: MobileConfiguration()
        )
        #expect(message == Self.platinumWelcomeGiftZH)
    }

    @Test("Eligible gold returns the LC NonResort zh string")
    func eligibleGoldReturnsMappedString() throws {
        let message = CheckInWelcomeGift.message(
            for: eligibleTrip(),
            rewardsLevel: .gold,
            appConfig: try v2Config(),
            mobileConfig: MobileConfiguration()
        )
        #expect(message == Self.goldWelcomeGiftZH)
    }

    @Test("OTA trip is ineligible even when config has keys")
    func otaReturnsNil() throws {
        let message = CheckInWelcomeGift.message(
            for: eligibleTrip(isOnlineTravelAgent: true),
            rewardsLevel: .platinum,
            appConfig: try v2Config(),
            mobileConfig: MobileConfiguration()
        )
        #expect(message == nil)
    }

    @Test("Silver tier is ineligible even when config has keys")
    func silverReturnsNil() throws {
        let message = CheckInWelcomeGift.message(
            for: eligibleTrip(),
            rewardsLevel: .silver,
            appConfig: try v2Config(),
            mobileConfig: MobileConfiguration()
        )
        #expect(message == nil)
    }

    @Test("Property that does not participate in rewards is ineligible even when config has keys")
    func nonParticipatingPropertyReturnsNil() throws {
        let message = CheckInWelcomeGift.message(
            for: eligibleTrip(participateRewards: false),
            rewardsLevel: .platinum,
            appConfig: try v2Config(),
            mobileConfig: MobileConfiguration()
        )
        #expect(message == nil)
    }

    @Test("Ambassador display still uses Platinum rewardsLevel P for V2 lookup")
    func ambassadorRewardsLevelUsesPlatinumBucket() throws {
        let message = CheckInWelcomeGift.message(
            for: eligibleTrip(),
            rewardsLevel: .platinum,
            appConfig: try v2Config(),
            mobileConfig: MobileConfiguration()
        )
        #expect(message == Self.platinumWelcomeGiftZH)
    }
}
