//
//  DKReadAuditLogRequest.h
//  TRFramework
//
//  Created by Neil Ballard on 6/9/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKOperationAuthentication.h>
#import <TRFramework/DKOperationRequest.h>

NS_ASSUME_NONNULL_BEGIN

/**
 Progress block used in
 ``-[TRFramework readAuditLog:progressBlock:completionBlock:]`` to recieve
 updates during the operation of the total number of `DKAuditLogRecord` objects
 read from the DirectKey™ module.
 */
typedef void (^DKReadAuditLogProgressBlock)(NSNumber* _Nonnull totalRead);

/**
 A request to perform a Read Audit Log operation on a DirectKey™ module
 */
@interface DKReadAuditLogRequest : DKOperationRequest

/**
 Creates a DKReadAuditLogRequest
 
 @param device a `TRDevice` obtained during BLE discovery
 @param authentication the `DKOperationAuthentication` to use for the operation
 @param shouldReadConfig flag indicating that a read broker config should also be performed prior to operation
 */
- (instancetype) init:(nonnull TRDevice*)device
       authentication:(nonnull DKOperationAuthentication*)authentication
     shouldReadConfig:(BOOL)shouldReadConfig;

@end

NS_ASSUME_NONNULL_END
