import Testing
@testable import Common

@Suite("RewardsLevel")
struct RewardsLevelTests {

    @Test("Parses Bonvoy level codes including Ambassador staying on P")
    func parsesLevelCodes() {
        #expect(RewardsLevel(code: "G") == .gold)
        #expect(RewardsLevel(code: "P") == .platinum)
        #expect(RewardsLevel(code: "S") == .silver)
        #expect(RewardsLevel(code: "R") == .member)
        #expect(RewardsLevel(code: "M") == .member)
        #expect(RewardsLevel(code: "PFR") == nil)
        #expect(RewardsLevel.platinum.welcomeGiftTierToken == "Platinum")
        #expect(RewardsLevel.gold.welcomeGiftTierToken == "Gold")
        #expect(RewardsLevel.silver.welcomeGiftTierToken == nil)
    }
}
