//
//  PrivacyAccountManagementModel.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/19/25.
//

struct PrivacyAccountManagementModel {
    var navigationHeaderTitle: String
    var privacyStatementLabel: String
    var dataPrivacyCenterLabel: String
    var termsAndConditionsLabel: String
    var cancelOrDeleteAccountLabel: String
    var personalizedRecommendationLabel: String
}

struct TermsAndConditionsModel {
    var navigationHeaderTitle: String
    var termsContent: String
    var bulletPoint1: String
    var bulletPoint2: String
    var bulletPoint3: String
    var bulletPoint4: String
    var bulletPoint5: String
    var seeAllTermsLabel: String
    var seeOtherTermsLabel: String
    var termsCTALabel: String
}

struct CancelOrDeleteModel {
    var navigationHeaderTitle: String
    var cancelAccountText: String
    var deleteAccountText: String
    var additionalSupportTitle: String
    var customerSupportLabel: String
    var listTrailingIcon: String
}
