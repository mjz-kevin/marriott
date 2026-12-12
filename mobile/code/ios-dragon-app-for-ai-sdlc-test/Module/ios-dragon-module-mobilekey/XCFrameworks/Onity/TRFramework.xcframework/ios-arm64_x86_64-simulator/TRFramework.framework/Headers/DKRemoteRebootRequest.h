//
//  DKRemoteRebootRequest.h
//  TRFramework
//
//  Created by Ryan DeVore on 2/6/25.
//  Copyright © 2025 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKOperationRequest.h>

NS_ASSUME_NONNULL_BEGIN

/**
 A request to perform a Remote Reboot operation on a DirectKey™ module
 */
@interface DKRemoteRebootRequest : DKOperationRequest

/**
 * Creates a DKRemoteRebootRequest.  The TRDevice object must be obtained via scanning.
 *
 * @param device a TRDevice object obtained via BLE discovery.
 */
- (instancetype) init:(nonnull TRDevice*)device;

/**
 Creation with `DKOperationAuthentication` unavailable.
 
 Use the following to create the object:
 + ``-[DKReturnModuleRequest init:]``
 */
- (instancetype) init:(nonnull TRDevice*)device
       authentication:(nonnull DKOperationAuthentication*)authentication NS_UNAVAILABLE;

@end

NS_ASSUME_NONNULL_END
