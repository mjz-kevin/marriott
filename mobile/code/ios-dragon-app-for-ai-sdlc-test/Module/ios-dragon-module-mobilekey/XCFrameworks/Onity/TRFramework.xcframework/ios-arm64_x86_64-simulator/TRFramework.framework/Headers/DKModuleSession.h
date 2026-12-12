//
//  DKModuleSession.h
//  DirectKeyFramework
//
//  Created by Ryan DeVore on 12/24/2022.
//  Copyright © 2022 Carrier. All rights reserved.
//

#import <Foundation/Foundation.h>

@class TRDevice;
@class DKOperationAuthentication;
@class DKModuleAccessHours;
@class TRBrokerConfig;
@class TRComponentVersion;

/**
 DKModuleSession class allows for greater control of the BLE communication with
 a DirectKey™ module. With a DKModuleSession, the caller determines when the
 BLE connection is made and when it ends.
 
 Once a session is established, the calling application has an authenticated
 link to send commands to the module.
 */
@interface DKModuleSession : NSObject


/**
 The `TRDevice` that this session is communicating with
 */
@property (nonatomic, strong, readonly, nonnull) TRDevice* device;


/**
 Flag indicating if the session is active, meaning a BLE connection is live or
 is being connected to
 */
@property (assign, readonly) BOOL isActive;

/**
 Creates a new instance of `DKModuleSession`
 
 @param device a `TRDevice` object obtained via BLE discovery
 */
- (nonnull instancetype) initWithDevice:(nonnull TRDevice*)device;

/**
 Block used to notify when the session has started.
 
 __session__ - _the session that was started_
 */
@property (nonatomic, copy, nullable, readwrite) void (^sessionStarted)(DKModuleSession* _Nonnull session);

/**
 Block used to notify when the session has ended.
 
 @note This may be called in response to a ``-[DKModuleSession start:]``
 command, or asynchronously after a session is started (for things like BTLE
 disconnect from the module side).
 
 __session__ - _the session that was ended_<br>
 __error__ - _the session error if any_
 */
@property (nonatomic, copy, nullable, readwrite) void (^sessionEnded)(DKModuleSession* _Nonnull session, NSError* _Nullable error);

/**
 Gets the current connection mode of the host session.
 
 @return an integer or nil.
 */
- (nullable NSNumber*) connectionMode;

/**
 Attempt to start a session.  BTLE connection is made, and session is
 authenticated.  Upon successful authentication, `sessionStarted` is invoked.
 If an error occurs for any reason, `sessionEnded` is invoked.
 
 _Since 4.0_
 
 @param authentication the authentication to use.
 */
- (void) start:(nonnull DKOperationAuthentication*)authentication;


/**
 End a session.
 
 @note Session is not ended immediately. `sessionEnded` will be invoked to
 signal that the session is really ended.
 */
- (void) endSession;

/**
 Transmits arbitrary data to the connected Host via the broker pass thru
 functionality
 
 @param data data to be transmitted
 @param callback block to be invoked upon completion
 <ul>
 <li><b>error</b> - <i>the error, if any</i></li>
 <li><b>response</b> - <i>the data sent from the DirectKey™ module</i></li>
 </ul>
 */
- (void) sendHostCommand:(nonnull NSData*)data
          completion:(nonnull void(^)(NSError* _Nullable error, NSData* _Nullable response))callback;

/**
 Send a raw command to the DirectKey™ module
 
 @param data data to be transmitted
 @param callback block to be invoked upon completion
 <ul>
 <li><b>error</b> - <i>the error, if any</i></li>
 <li><b>response</b> - <i>the data sent from the DirectKey™ module</i></li>
 </ul>
 */
- (void) sendRawCommand:(nonnull NSData*)data
             completion:(nonnull void(^)(NSError* _Nullable error, NSData* _Nullable response))callback;

/**
 Sends an open command to the DirectKey™ modeule
 
 @param callback block to be invoked upon completion
 <ul>
 <li><b>error</b> - <i>the error, if any</i></li>
 </ul>
 */
- (void) sendOpen:(nonnull void(^)(NSError* _Nullable error))callback;

/**
 Sends the Write RTC command to the DirectKey™ module.
 
 @note Does not automatically disconnect and end the session.
 
 @param date date to use. If nil, the framework will use the current phone time.
 @param callback block to be invoked upon completion
 <ul>
 <li><b>error</b> - <i>the error, if any</i></li>
 </ul>
 */
- (void) writeRtc:(nullable NSDate*)date completion:(nonnull void(^)(NSError* _Nullable error))callback;


/**
 Reads the access hours of the DirectKey™ module.
 
 @note Does not automatically disconnect and end the session.
 
 @param callback block to be invoked upon completion
 <ul>
 <li><b>accessHours</b> - <i>the access hours</i></li>
 <li><b>error</b> - <i>the error, if any</i></li>
 </ul>
 */
- (void) readAccessHours:(nonnull void(^)(DKModuleAccessHours* _Nullable accessHours, NSError* _Nullable error))callback;

/**
 Writes the access hours to the DirectKey™ module.
 
 @note Does not automatically disconnect and end the session.
 
 @param accessHours the hours to write
 @param callback block to be invoked upon completion
 <ul>
 <li><b>error</b> - <i>the error, if any</i></li>
 </ul>
 */
- (void) writeAccessHours:(nonnull DKModuleAccessHours*)accessHours completion:(nonnull void(^)(NSError* _Nullable error))callback;



/**
 Reads the configuration of the DirectKey™ module.
 
 @note Does not automatically disconnect and end the session.
 
 @param callback block to be invoked upon completion
 <ul>
 <li><b>config</b> - <i>the config</i></li>
 <li><b>error</b> - <i>the error, if any</i></li>
 </ul>
 */
- (void) readConfig:(nonnull void(^)(TRBrokerConfig* _Nullable config, NSError* _Nullable error))callback;



/**
 Reads the module versions of the DirectKey™ module.
 
 @note Does not automatically disconnect and end the session.
 
 @param callback block to be invoked upon completion
 <ul>
 <li><b>versions</b> - <i>the list of versions</i></li>
 <li><b>error</b> - <i>the error, if any</i></li>
 </ul>
 */
- (void) readVersions:(nonnull void(^)(NSArray<TRComponentVersion*>* _Nonnull versions, NSError* _Nullable error))callback;


/**
 Opens an L2CapChannel with the device
 @param callback block to be invoked upon completion
 <ul>
 <li><b>error</b> - <i>the error, if any</i></li>
 </ul>
 */
- (void) l2CapConnect:(nonnull void(^)(NSError* _Nullable error))callback;

/**
 Closes an L2CapChannel with the device
 */
- (void) l2CapDisconnect;


/**
 Sends a raw command over the L2Cap channel
 
 @param data the data to send
 @param expectedResponseSize the number of bytes expected in the response
 @param callback block to be invoked upon completion
 <ul>
 <li><b>response</b> - <i>the response, if any</i></li>
 <li><b>error</b> - <i>the error, if any</i></li>
 </ul>
 */
- (void) sendL2CapCommand:(nonnull NSData*)data expectedResponseSize:(NSUInteger)expectedResponseSize callback:(nonnull void(^)(NSData * _Nullable response, NSError* _Nullable error))callback;

@end
