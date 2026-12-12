import UXL

struct MockHighRiskTransaction: UXLMockable {
    typealias Query = LoyaltyUXLGraph.IOSChinaMutateGuestPersonalInformationMutation

    static var mockResultString: String {
    #"""
        {
          "data": {
            "highRiskTransaction": {
              "updateCustomerContactInformation": {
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
                      "original": "+18053763072",
                      "international": "+1 805 376 3072",
                      "national": "(805) 376-3072",
                      "display": "+1 805 376 3072",
                      "areaCityCode": null,
                      "extension": null,
                      "number": "+18053763072"
                    },
                    "type": {
                      "code": "HT"
                    }
                  },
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
                  },
                  {
                    "number": {
                      "countryCode": "+1",
                      "original": "+18053314738",
                      "international": "+1 805 331 4738",
                      "national": "(805) 331-4738",
                      "display": "+1 805 331 4738",
                      "areaCityCode": null,
                      "extension": null,
                      "number": "+18053314738"
                    },
                    "type": {
                      "code": "BT"
                    }
                  }
                ],
                "sessionId": "mockSessionId"
              }
            }
          }
        }
    """#
    }
}
