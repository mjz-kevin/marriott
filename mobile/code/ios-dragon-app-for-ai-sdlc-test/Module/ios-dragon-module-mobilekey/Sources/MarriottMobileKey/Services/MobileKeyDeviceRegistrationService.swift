//
//  MobileKeyDeviceRegistrationService.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 12/3/25.
//

import Foundation

struct MobileKeyDeviceRegistrationResponse: Codable {
    let status: String
}

protocol MobileKeyDeviceRegistrationService {
    func registerDevice(for confirmationNumber: String, propertyCode: String, deviceId: String, vendor: String) async throws -> MobileKeyDeviceRegistrationResponse
}


/**
 - (void)fetchTokenAndRegisterForReservation:(id<MRTMobileKeyReservation>)reservation completion:(nonnull void (^)(NSError *error, NSString *verificationToken))completion
 {
     if (!reservation.lockVendor || [MRTKeyConstants vendorTypeFromString:reservation.lockVendor] == MRTLockVendorTypeNone) {
         NSError *error = [NSError mrt_errorWithDebugMessage:@"MRTKeyContainer fetchTokenAndRegisterForReservation invalid lock vendor: None"];
         MRTMKLog(self.reservation.roomInformation.lockVendorType, error, @"");

         MRTCallBlockMain(completion, error, nil);
         return;
     }
     
     MRTLockVendorType vendorType = [MRTKeyConstants vendorTypeFromString:reservation.lockVendor];
     NSString *vendorString = [[MRTKeyManager shared] stringFromVendorType:vendorType];

     __weak typeof(self) weakSelf = self;

     MRTRequestor *requestor = [MRTRequestor sharedInstance];
     [requestor startDeviceVerificationRequestWithConfirmationNumber:reservation.confirmationNumber propertyCode:reservation.propertyCode deviceId:[MRTAppContext guestServicesDeviceId] vendor:vendorString success:^(id responseObject, MRTResponseInfo *info)
      {
         MRTMKLog(weakSelf.reservation.roomInformation.lockVendorType, nil, @"Device verification: %@", responseObject);

         NSString *verificationToken = [responseObject valueForKeyPath:@"verificationToken"];
         NSArray *vendors = responseObject[@"vendors"];
         for (NSDictionary *vendor in vendors) {
             if ([vendor[@"name"] isEqualToString:vendorString]) {
                 verificationToken = vendor[@"registrationCode"];
             }
         }
         MRTCallBlockMain(completion, nil, verificationToken);

     } failure:^(NSError *error)
      {
         MRTCallBlockMain(completion, error, nil);
         MRTMKLog(weakSelf.reservation.roomInformation.lockVendorType, error, @"Device verification error");
     }];
 }
 
 - (void)registerDeviceWithVendor:(MRTLockVendorType)lockVendorType token:(NSString *)verificationToken
 {
     MRTMKLog(self.reservation.roomInformation.lockVendorType, nil, @"Registering device...");
     [[MRTKeyManager shared] registerDeviceForVendor:lockVendorType withVerificationToken:verificationToken];
     // Key Manager will post notifications to let us know what happened.
 }
 
 */
 
