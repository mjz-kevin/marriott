//
//  BVProgressiveSubmitRequest.h
//  BVSDK
//
//  Copyright © 2019 Bazaarvoice. All rights reserved.
// 

#import <Foundation/Foundation.h>
#import <BVSDK/BVSubmission.h>
#import <BVSDK/BVConversations.h>
#import <BVSDK/BVSubmissionResponse.h>
#import <BVSDK/BVProgressiveSubmitResponseData.h>

NS_ASSUME_NONNULL_BEGIN 

@interface BVProgressiveSubmitRequest : BVSubmission <BVProgressiveSubmitResponseData *>

- (nonnull instancetype)initWithProductId:(nonnull NSString *)productId;
@property(nonnull, readwrite) NSString *productId;
@property(nullable, readwrite) NSString *userToken;
@property(nullable, readwrite) NSString *userId;
@property(nullable, readwrite) NSString *userEmail;
@property(nonnull, readwrite)  NSDictionary *submissionFields;
@property(nullable, readwrite) NSString *submissionSessionToken;
@property(nullable) NSString *locale;
@property(nullable) NSString *fingerPrint;
@property(nullable) NSString *campaignId;
@property BOOL extendedResponse;
@property BOOL includeFields;
@property BOOL isPreview;
@property BOOL hostedauth;

@end

NS_ASSUME_NONNULL_END
