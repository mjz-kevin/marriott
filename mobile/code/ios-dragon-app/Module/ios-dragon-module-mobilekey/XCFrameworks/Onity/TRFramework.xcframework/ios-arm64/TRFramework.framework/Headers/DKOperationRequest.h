//
//  DKOperationRequest.h
//  TRFramework
//
//  Created by Rhonda DeVore on 5/22/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>

@class TRDevice;
@class DKOperationAuthentication;

NS_ASSUME_NONNULL_BEGIN

/**
 Maximum length of `DKOperationRequest.intentType` string. Value is 15
 */
extern NSUInteger const kIntentTypeMaxLength;

/**
 Base class for all operations performed on a DirectKey™ module.
 */
@interface DKOperationRequest : NSObject

/**
 `TRDevice` on which the operation will be performed.
 */
@property (nonnull, nonatomic, readonly) TRDevice* device;

/**
 `DKOperationAuthentication` to be used for authentiation during operation.
 */
@property (nonnull, nonatomic, readonly) DKOperationAuthentication* authentication;

/**
 Unique GUID generated for this request.  When the frameork performs multiple
 operations under a single operation request from a caller, the correlationId
 will be passed to all request objects.
 
 The framework will generate a random GUID upon object creation.  However,
 calling applications are free to pass in any string they choose.
 
 Calling applications can use this to tie different operations together, such
 as retries of the same oepration by a user.
 */
@property (nonnull, strong, nonatomic, readwrite) NSString* correlationId;

/**
 Allows calling applications to control whether the framework will pause
 discovery while the operation is being performed.
 */
@property (nonatomic, readwrite) BOOL pauseDiscovery;

/**
 Intent Type string is a mechanism for the calling application to provide
 additional context for how an operation was triggered.
 
 @note Max length is `kIntentTypeMaxLength`
 */
@property (nullable, strong, nonatomic, readwrite) NSString* intentType;


/**
 Creates an operation request with device and authentication
 
 @param device a `TRDevice` obtained during BLE discovery
 @param authentication an instance of `DKOperationAuthentication`
 @return an instance of DKOperationRequest 
 */
- (instancetype) init:(nonnull TRDevice*)device
       authentication:(nonnull DKOperationAuthentication*)authentication;


/**
 * Performs pre-flight checks on this request. This method can be used by calling applications
 * to do a pre-flight check before calling an actual method.  Any errors returned from this
 * should be addressed before making the real method call.
 *
 * @return a {@link TRError} if any validations fail, null on success.
 *
 */
- (nullable NSError*) validate;

@end

NS_ASSUME_NONNULL_END
