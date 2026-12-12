//
//  MockSignInUserData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 5/14/25.
//

import Foundation

public struct MockSignInUserData {
    
    public static func user() -> [String: Any] {
        return [
            "data": [
                "signInUser": [
                    "__typename": "AuthenticatedUser",
                    "customerId": "603696610",
                    "alternateCustomerId": "5D1D684C4A15C61D0D154F106B9EE3195.U1",
                    "idToken": "ey1770CK1D70K317",
                    "accessToken": "ey1770CK6Cc3570K317",
                    "refreshToken": "ey1770CK123f1235H70K317",
                    "scope": "admin:AUTHENTICATE_PHONE admin:READ_PROPERTIES READ_CONSUMERS READ_LOCATIONS openid admin:WRITE_QUERIS_TRIPS READ_TRIPS admin:READ_TRIPS admin:WRITE_CONSUMERS admin:WRITE_OTP MANAGE_ACCT_AUTH_E READ_STAYS INVOKE_GRAPH_QRY_B admin:READ_OTP WRITE_STAYS profile:consumer-relationships:reader WRITE_CONSUMERS profile:consumer-relationships:maintainer WRITE_TRIPS admin:READ_CONSUMERS admin:WRITE_TRIPS",
                    "tokenType": "Bearer",
                    "expiresIn": 1799,
                    "status": [
                            [
                              "__typename": "ResponseSuccess",
                              "code": "SUCCESS",
                              "httpStatus": 200,
                              "errors": nil,
                              "warnings": nil
                            ]
                    ]
                ]
            ]
        ]
    }
    
    public static func adaptiveSignIn() -> [String: Any] {
        return  [
            "data": [
              "signInUserAdaptive": [
                "__typename": "AuthenticatedUser",
                "customerId": "621176082",
                "alternateCustomerId": "5D1D684C4A15C61D0D154F106B9EE3195.U1",
                "accessToken": "ey1770CK6Cc3570K317",
                "idToken": "ey1770CK1D70K317",
                "refreshToken": "ey1770CK123f1235H70K317",
                "tokenType": "Bearer",
                "scope": "admin:AUTHENTICATE_PHONE READ_CONSUMERS admin:WRITE_QUERIS_TRIPS MANAGE_ACCT_POINTS_H READ_TRIPS admin:READ_TRIPS admin:WRITE_CONSUMERS admin:WRITE_OTP MANAGE_ACCT_PSWRD_H READ_STAYS admin:READ_OTP WRITE_STAYS profile:consumer-relationships:reader MANAGE_ACCT_SETTINGS_H WRITE_TRIPS admin:READ_PROPERTIES MANAGE_ACCT_CRDINFO_H READ_LOCATIONS openid MANAGE_ACCT_AUTH_E INVOKE_GRAPH_QRY_B MANAGE_ACCT_CTCTINFO_H WRITE_CONSUMERS profile:consumer-relationships:maintainer admin:READ_CONSUMERS admin:WRITE_TRIPS",
                "expiresIn": 1799,
                "status": [
                  [
                    "__typename": "ResponseSuccess",
                    "code": "SUCCESS",
                    "httpStatus": 200,
                    "errors": nil,
                    "warnings": nil
                  ]
                ]
              ]
            ]
          ]
    }
}

