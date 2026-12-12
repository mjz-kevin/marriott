//
//  TRHostSession.h
//  TRFramework
//
//  Created by Ryan DeVore on 10/23/16.
//  Copyright © 2016 UTC Fire & Security. All rights reserved.
//

#import <Foundation/Foundation.h>

@class TRDevice;
@class DKOperationAuthentication;

#import <TRFramework/DKModuleSession.h>

/**
 TRHostSession class allows for control of the BLE communication with a
 DirectKey™ module.
 
 @note This class is deprecated. Use `DKModuleSession`
 */
__deprecated @interface TRHostSession : DKModuleSession

/**
 Session Started block is called when the broker has been connected and
 authorized successfully.
 */
@property (nonatomic, copy, nullable, readwrite) void (^sessionStartedCallback)(TRHostSession* _Nonnull session) DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.2.0. Use ``DKModuleSession``");

/**
 Session Ended block is called when the session has ended.
 */
@property (nonatomic, copy, nullable, readwrite) void (^sessionEndedCallback)(TRHostSession* _Nonnull session, NSError* _Nullable error) DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.2.0. Use ``DKModuleSession``");


/**
 Attempt to start a session. This is deprecated use ``-[DKModuleSession start:]``
 */
- (void) startSession:(nonnull NSString*)pinCode DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.0. Use ``-[DKModuleSession start:]``");

/**
 Sends a command to the module. This is deprecated use ``-[DKModuleSession sendHostCommand:completion:]``
 */
- (void) sendCommand:(nonnull NSData*)data
          completion:(nonnull void(^)(NSError* _Nullable error, NSData* _Nullable response))completion DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.2.0. Use ``-[DKModuleSession sendHostCommand:completion:]``");

@end
