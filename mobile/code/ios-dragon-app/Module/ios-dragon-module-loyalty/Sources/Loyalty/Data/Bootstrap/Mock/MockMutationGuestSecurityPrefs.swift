//
//  MockMutationGuestSecurityPrefs.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/15/25.
//
import UXL

struct MockMutationGuestSecurityPrefs: UXLMockable   {
    typealias Query = LoyaltyUXLGraph.IOSChinaLoyaltyMutateGuestAuthPreferencesMutation
    
    static var mockResultString: String {
        mockHighRiskTransaction
    }
    
    static var mockHighRiskTransaction: String {
        """
        {
          "data": {
            "highRiskTransaction": {
              "updateCustomerAuthPreference": {
                "__typename": "ElevatedTokenRequiredError",
                "emailAddress": "JMKEN093@MARRIOTT.COM",
                "mfaOptions": [
                  "OOB_SMS",
                  "OTP_EMAIL"
                ],
                "phones": [
                  {
                    "number": {
                      "countryCode": "+1",
                      "original": "+18053311803",
                      "international": "+1 805 331 1803",
                      "national": "(805) 331-1803",
                      "display": "+1 805 331 1803",
                      "areaCityCode": null,
                      "extension": null,
                      "number": "+18053311803"
                    },
                    "type": {
                      "code": "MT"
                    }
                  }
                ],
                "sessionId": "mockSessionId"
              }
            }
          }
        }
        """
    }
}
    
