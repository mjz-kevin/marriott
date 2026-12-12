import Testing
@testable import MBoxes
import UXL

@Test("Service Connection Example")
func serviceConnectionExample() async throws {
    let apolloService = try ApolloGQLService(configuration: .tst1Environment, credentialManager: UXLCredentialManager(storage: nil))
    
    let targetService = UXLTargetService(uxlService: apolloService)
    
    let parameters: [String : String ] = [
        "a.PrevSessionLength": "345163",
        "mrt.isSMB": "false",
        "a.locale": "en-US",
        "mrt.memberNightsNextLevel": "94",
        "a.AppID": "Marriott-TST 10.82.0 (2000)",
        "mboxHost": "marriott.com",
        "a.Launches": "18",
        "mrt.iosAppVersion": "10.82",
        "mrt.memberCity": "HERNDON",
        "a.OSVersion": "iOS 18.2",
        "a.DaysSinceLastUse": "4",
        "mrt.memberPointsRange": "Points Range H",
        "mrt.memberRegisteredPromo": "FT25",
        "a.DaysSinceFirstUse": "57",
        "a.Resolution": "1179x2556",
        "mrt.appLocale": "en-US",
        "a.RunMode": "Application",
        "a.LaunchEvent": "LaunchEvent",
        "previousappid": "Marriott-TST 10.82.0 (2000)",
        "mrt.memberLevelCode": "PFR",
        "mrt.memberLevel": "Ambassador",
        "a.DeviceName": "arm64",
        "mrt.daysSinceJoining": "603",
        "mrt.recentlyViewedBrandCode": "LC",
        "a.DailyEngUserEvent": "DailyEngUserEvent",
        "a.DayOfWeek": "3",
        "systemlocale": "en-US",
        "mrt.memberLifetimeStays": "7",
        "mrt.memberCountry": "MX",
        "previousosversion": "iOS 18.2",
        "a.HourOfDay": "14",
        "mrt.memberPointsBalance": "99764621",
        "mrt.recentlyViewedPropertyCode": "SEZLC"
    ]
    
    let mboxName = "iOS_HVMB_Markets_Dev"
    let mboxRequest = try #require(await targetService.fetchMBox(with: mboxName, parameters: parameters))
    
    #expect(mboxRequest != nil)
}
