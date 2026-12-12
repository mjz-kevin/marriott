import Testing
@testable import UXL


let user = "jmken093@marriott.com"
let pass = "Secret1#"

let clientId = "marriott_ios"
let clientSecret = "We1THVeH2keikRKtb3pJTTYbSnSfomzAHTO3ho0aNqqdIuEP9Bw7EL7rS5C6pson"

let config = ApolloGQLServiceConfiguration(url: "https://gatewaydsaptst1.marriott.com/v1/graph", clientId: clientId, clientSecret: clientSecret)

let credentialService = UXLCredentialManager()

let customerId = "558456812"
let alternateCustomerId = "896B6B17BC863871AC7FB434B4334D5D6.U1"
let accessToken = "eyJ0eXAiOiJKV1QiLCJraWQiOiJPL1RqMlFoZkpudWY0NUs0MVg3bG5CYW9OOVE9IiwiYWxnIjoiUlMyNTYifQ.eyJzdWIiOiI1NTg0NTY4MTIiLCJjdHMiOiJPQVVUSDJfU1RBVEVMRVNTX0dSQU5UIiwiYXV0aF9sZXZlbCI6MCwiYXVkaXRUcmFja2luZ0lkIjoiNTVkZDU3MjQtYjM5ZS00MGU4LWE2OTgtNDdmZDk3ZGFmOGQ3LTk3ODU2NzEiLCJzdWJuYW1lIjoiNTU4NDU2ODEyIiwiaXNzIjoiaWRwLm1hcnJpb3R0LmNvbSIsInRva2VuTmFtZSI6ImFjY2Vzc190b2tlbiIsInRva2VuX3R5cGUiOiJCZWFyZXIiLCJhdXRoR3JhbnRJZCI6InZUM0VlOGNVdklVY0g5NDFPUTFKSHVCcVRpayIsIm5vbmNlIjoibnVsbCIsImF1ZCI6WyJtYXJyaW90dF9pb3MiLCJhcGkubWFycmlvdHQuY29tIl0sIm5iZiI6MTczNjk3OTk1OSwiZ3JhbnRfdHlwZSI6ImF1dGhvcml6YXRpb25fY29kZSIsInNjb3BlIjpbImFkbWluOkFVVEhFTlRJQ0FURV9QSE9ORSIsIlJFQURfQ09OU1VNRVJTIiwiYWRtaW46V1JJVEVfUVVFUklTX1RSSVBTIiwiUkVBRF9UUklQUyIsImFkbWluOlJFQURfVFJJUFMiLCJhZG1pbjpXUklURV9DT05TVU1FUlMiLCJhZG1pbjpXUklURV9PVFAiLCJSRUFEX1NUQVlTIiwiYWRtaW46UkVBRF9PVFAiLCJXUklURV9TVEFZUyIsInByb2ZpbGU6Y29uc3VtZXItcmVsYXRpb25zaGlwczpyZWFkZXIiLCJhZG1pbjpXUklURV9RVUVSSUVTX1RSSVBTIiwiV1JJVEVfVFJJUFMiLCJhZG1pbjpSRUFEX1BST1BFUlRJRVMiLCJSRUFEX0xPQ0FUSU9OUyIsIm9wZW5pZCIsIk1BTkFHRV9BQ0NUX0FVVEhfRSIsIklOVk9LRV9HUkFQSF9RUllfQiIsIldSSVRFX0NPTlNVTUVSUyIsInByb2ZpbGU6Y29uc3VtZXItcmVsYXRpb25zaGlwczptYWludGFpbmVyIiwiYWRtaW46UkVBRF9DT05TVU1FUlMiLCJhZG1pbjpXUklURV9UUklQUyJdLCJhdXRoX3RpbWUiOjE3MzY5Nzk5NTksInJlYWxtIjoiL2N1c3RvbWVyc21mYSIsImV4cCI6MTczNjk4MTc1OSwiaWF0IjoxNzM2OTc5OTU5LCJleHBpcmVzX2luIjoxODAwLCJqdGkiOiJXX1A0Z21ERWlKRDluRkMtWG5USUJRRW4yZTgiLCJjbGllbnRfaWQiOiJtYXJyaW90dF9pb3MiLCJhenAiOiJtYXJyaW90dF9pb3MiLCJBbHRDdXN0SUQiOiI4OTZCNkIxN0JDODYzODcxQUM3RkI0MzRCNDMzNEQ1RDYuVTEifQ.IqQtIqoISVM2CSIboptHyOU4bTtpoYhR5Jp84WVQJY4RZc7yrXV65hXWfRqeJXpvJ3oRpN69Wv-6Uw1sZDWoYWlvx8GGI5uqvhrDXNXJjfQgpY6b0xwZtOoRmAATz9tYCgE7JjKdpK25F26oWqa2-X2nxM3nSL2zc60Om3kgLwjHPqpkpXjc0wvhrA6PRFRmHKhEmU2w-sVpiyGf88jnpvqZwLADyCVlzUPSlzXfr-pm--mlLBiMcYmqZK7tDp35DE2YempakFmfUy7d3HPCIGvqTT1g7VsIQqN2aP-3OZkOi7HjTKagN_Vvy6de3NohwtlK2FJq3SZ16Pqux6bu7g"
let refreshToken = "eyJ0eXAiOiJKV1QiLCJraWQiOiJPL1RqMlFoZkpudWY0NUs0MVg3bG5CYW9OOVE9IiwiYWxnIjoiUlMyNTYifQ.eyJzdWIiOiI1NTg0NTY4MTIiLCJjdHMiOiJPQVVUSDJfU1RBVEVMRVNTX0dSQU5UIiwiYXV0aF9sZXZlbCI6MCwiYXVkaXRUcmFja2luZ0lkIjoiNTVkZDU3MjQtYjM5ZS00MGU4LWE2OTgtNDdmZDk3ZGFmOGQ3LTk3ODU2NzIiLCJzdWJuYW1lIjoiNTU4NDU2ODEyIiwiaXNzIjoiaHR0cHM6Ly9pZHAubWFycmlvdHQuY29tL3Nzby9vYXV0aDIvY3VzdG9tZXJzbWZhIiwidG9rZW5OYW1lIjoicmVmcmVzaF90b2tlbiIsInRva2VuX3R5cGUiOiJCZWFyZXIiLCJhdXRoR3JhbnRJZCI6InZUM0VlOGNVdklVY0g5NDFPUTFKSHVCcVRpayIsInNpZCI6IkVZNnNzS0lWMk4yZTlpOGEzcDA1M2VmcTVqdkx0S20vTk9pMGRlT2xoMGM9IiwiYXVkIjoibWFycmlvdHRfaW9zIiwiYWNyIjoiMCIsIm5iZiI6MTczNjk3OTk1OSwib3BzIjoiUXpmMlV2cmlFLTh4cTdndi1QeDhFLTQ4OGlJIiwiZ3JhbnRfdHlwZSI6ImF1dGhvcml6YXRpb25fY29kZSIsInNjb3BlIjpbImFkbWluOkFVVEhFTlRJQ0FURV9QSE9ORSIsImFkbWluOlJFQURfUFJPUEVSVElFUyIsIlJFQURfQ09OU1VNRVJTIiwiUkVBRF9MT0NBVElPTlMiLCJvcGVuaWQiLCJhZG1pbjpXUklURV9RVUVSSVNfVFJJUFMiLCJSRUFEX1RSSVBTIiwiYWRtaW46UkVBRF9UUklQUyIsImFkbWluOldSSVRFX0NPTlNVTUVSUyIsImFkbWluOldSSVRFX09UUCIsIk1BTkFHRV9BQ0NUX0FVVEhfRSIsIlJFQURfU1RBWVMiLCJJTlZPS0VfR1JBUEhfUVJZX0IiLCJhZG1pbjpSRUFEX09UUCIsIldSSVRFX1NUQVlTIiwicHJvZmlsZTpjb25zdW1lci1yZWxhdGlvbnNoaXBzOnJlYWRlciIsIldSSVRFX0NPTlNVTUVSUyIsImFkbWluOldSSVRFX1FVRVJJRVNfVFJJUFMiLCJwcm9maWxlOmNvbnN1bWVyLXJlbGF0aW9uc2hpcHM6bWFpbnRhaW5lciIsIldSSVRFX1RSSVBTIiwiYWRtaW46UkVBRF9DT05TVU1FUlMiLCJhZG1pbjpXUklURV9UUklQUyJdLCJhdXRoX3RpbWUiOjE3MzY5Nzk5NTksInJlYWxtIjoiL2N1c3RvbWVyc21mYSIsImV4cCI6MTc0MDg2Nzk1OSwiaWF0IjoxNzM2OTc5OTU5LCJleHBpcmVzX2luIjozODg4MDAwLCJqdGkiOiItLW9iQ0tBV2gtdFEzYmtuNTF2LTRXRnp6NTgifQ.fIUVVFZFjicLsyPh_qCw07mf8kQCZia3VGNabqzDxt-eJw1xusjqgdcI1egTZL3BjNg-NTn49mxUrOXFUe4nREOFUTa79iqUScpVj4a382FtT1lRpokPSPRh7BeCofXqrpWzO7RoVxMc4wQ0-z239wKvE1ghf7d-truMNjShNUK2sQQb4ClJZ-2ByyvnnK1lDJoP0-n8Oi6VqRj7VZtynPS6FSCzjuG76R7N9LNCDImcpM2HmKXLId0rBcKzzkWXMB4L2cTI4fmMayRymvNq85RRW11DKIm7u-QztGm-r3544H0SkYqJqTlwpZvGscg6ZTM2ZeE7kPzEA2JEgUsmtg"


class UXLTestEnvironment {
    let credentialManager: CredentialManager
    let apolloService: ApolloGQLService
    
    
    init() throws {
        credentialManager = UXLCredentialManager()
        
        apolloService = try ApolloGQLService(configuration: config, credentialManager: credentialManager)
        
        
    }
    
    
    
    @Test("Logged Out Scenario")
    func makeLoggedOutProfileCall() async throws {
        
        
        
        let query = UXLGraph.IOSChinaGuestInformationQuery(id: alternateCustomerId)
        
        let result = try await apolloService.fetch(query: query)
        
        print("Result: \(result)")
        
    }
    
    @Test("Lookups By Type Query")
    func lookupsByTypeQuery() async throws {
        let query = UXLGraph.IOSChinaLookupsByTypeQuery(types: [.case(.chinaStateOptions)])
        
        let results = try apolloService.fetchStream(query: query)
        
        do {
            for try await result in results {
                print("Result from (\(result.source)): \(result)")
            }
        }
    }
    
    
    @Test("Logged In First Scenario")
    func makeLoggedInProfileCall() async throws {
        let loginResult = try await apolloService.guestSignIn(userName: user, password: pass)
        
        if case .authenticatedUser(let credentialCodable) = loginResult {
            await credentialManager.setCredential(credentialCodable)
            let alternateCustomerId = credentialCodable.alternateCustomerId
            let query = UXLGraph.IOSChinaGuestInformationQuery(id: alternateCustomerId)
            
            let result = try await apolloService.fetch(query: query)
            
            print("Result: \(result.data)")
           
            
        } else {
            #expect(Bool(false), "Did not get authenticated user.")
        }
    }
    
    
    @Test("Expired credential call", .timeLimit(.minutes(1)))
    func expiredCredentialCall() async throws {
        
        let expiredCredential = CredentialCodable(
            customerId: customerId,
            alternateCustomerId: alternateCustomerId,
            maskedSecuredCode: "".encryptionSecuredCode,
            accessToken: accessToken,
            refreshToken: refreshToken,
            expireTime: -1800
        )
        
        await credentialManager.setCredential(expiredCredential)
        
        let query = UXLGraph.IOSChinaGuestInformationQuery(id: alternateCustomerId)
        let result = try await apolloService.fetch(query: query)
        
        
        print("Finished Finished with result: \(result)")
    }
    
}

enum AsyncTestingError: Error {
    case taskTookTooLong
}
