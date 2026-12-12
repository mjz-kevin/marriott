//
//  UXLGraph+Extensions.swift
//  UXL
//
//  Created by iwang632 on 2026/7/27.
//

import Foundation
import Common

extension UXLGraph.IOSChinaSignInUserQuery.Data.SignInUser.AsAuthenticatedUser.Status {
    var isSuccess: Bool {
        self.asResponseStatus?.code == "SUCCESS" || self.asResponseStatus?.httpStatus == 200
    }
    
    var displayedMessage: String? {
        self.asResponseStatus?.messages.first?.user?.message?.messageWithoutHTMLTags
    }
}

extension UXLGraph.IOSChinaCompleteCustomerPasswordResetMutation.Data.CompleteCustomerPasswordReset.Status.AsResponseStatus {
    var isSuccess: Bool {
        self.code == "SUCCESS" || self.httpStatus == 200
    }
    
    var displayedMessage: String? {
        switch code {
        case "TRANSACTION_ID_EXPIRED":
            return LocalizedStringResource.ResetPassword.otpcodeErrorVerificationCodeExpired.toString()
        case "INVALID_ONE_TIME_PASSWORD":
            return LocalizedStringResource.ResetPassword.otpcodeErrorVerificationCodeIncorrect.toString()
        default:
            return self.messages.first?.user?.message?.messageWithoutHTMLTags
        }
    }
}

extension UXLGraph.IOSChinaResetCustomerPasswordMutation.Data.ResetCustomerPassword.Status.AsResponseStatus {
    var isSuccess: Bool {
        self.code == "SUCCESS" || self.httpStatus == 200
    }
    
    var displayedMessage: String? {
        self.messages.first?.user?.message?.messageWithoutHTMLTags
    }
}

extension UXLGraph.IOSChinaLookupCustomerQuery.Data.LookupCustomerProfiles.AsResponseStatus {
    var isSuccess: Bool {
        self.code == "SUCCESS" || self.httpStatus == 204
    }
    
    var displayedMessage: String? {
        self.messages.first?.user?.message?.messageWithoutHTMLTags
    }
}

extension UXLGraph.IOSChinaCustomerActivationReadinessQuery.Data.CustomerActivationReadiness.Status {
    var isSuccess: Bool {
        self.code == "SUCCESS" || self.httpStatus == 200
    }
    
    var displayedMessage: String? {
        self.messages.first?.user?.message?.messageWithoutHTMLTags
    }
}

extension UXLGraph.IOSChinaActivateCustomerMutation.Data.ActivateCustomer.Status.AsResponseStatus {
    var isSuccess: Bool {
        self.code == "SUCCESS" || self.httpStatus == 200
    }
    
    var displayedMessage: String? {
        self.messages.first?.user?.message?.messageWithoutHTMLTags
    }
}

extension UXLGraph.IOSChinaRegisterMobilePhoneMutation.Data.RegisterMobilePhone.Status.AsResponseStatus {
    var isSuccess: Bool {
        self.code == "SUCCESS" || self.httpStatus == 200
    }
    
    var displayedMessage: String? {
        self.messages.first?.user?.message?.messageWithoutHTMLTags
    }
}

extension UXLGraph.IOSChinaEnrollGuestMutation.Data.EnrollCustomerInline.AsResponseStatus {
    var displayedCode: String? {
        messages.first?.user?.field
    }
    
    var displayedMessage: String? {
        messages.first?.user?.message?.messageWithoutHTMLTags
    }
}

extension UXLGraph.IOSChinaGenerateAccountOTPQuery.Data.GenerateAccountOneTimePassword.AsResponseStatus {
    var displayedCode: String? {
        messages.first?.user?.field
    }
    
    var displayedMessage: String? {
        messages.first?.user?.message?.messageWithoutHTMLTags
    }
}

extension UXLGraph.IOSChinaChallengeUserAdaptiveQuery.Data.ChallengeUserAdaptive.Status.AsResponseStatus {
    var displayedMessage: String? {
        messages.first?.user?.message?.messageWithoutHTMLTags
    }
}
