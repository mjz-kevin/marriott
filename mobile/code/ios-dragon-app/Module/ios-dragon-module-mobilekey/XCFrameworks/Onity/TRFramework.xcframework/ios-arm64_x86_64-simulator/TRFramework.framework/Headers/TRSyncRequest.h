//
//  TRSyncRequest.h
//  TRFramework
//
//  Created by Ryan DeVore on 9/4/14.
//  Copyright (c) 2014 UTC Climate Controls & Security. All rights reserved.
//

#import <Foundation/Foundation.h>

/**
 TRSyncType is an enum defines what data is uploaded and/or downloaded during a
 sync with the server.
 
 Values include:
 + __TRSyncTypeActivity__ - _Tracking activity is uploaded during a sync_
 + __TRSyncTypeCredentials__ - _Device credentials are downloaded during a sync_
 + __TRSyncTypeFull__ - _All data is uploaded and downloaded_
 */
typedef enum
{
    /**
     Tracking activity is uploaded during a sync
     */
	TRSyncTypeActivity				= 0x0001,
    
    /**
     Device credentials are downloaded during a sync
     */
	TRSyncTypeCredentials			= 0x0010,
    
    /**
     All data is uploaded and downloaded
     */
    TRSyncTypeFull                  = 0xFFFF
} TRSyncType;


/**
 Key used for the `TRSyncRequest` value in userInfo dictionary of
 NSNotification when auto sync has ended.
 */
extern NSString * __nonnull const TRSyncNotificationKeySyncRequest;

/**
 Key used for the string representing where the sync was triggered from value
 in the userInfo dictionary of NSNotification when auto sync has ended
 */
extern NSString * __nonnull const TRSyncNotificationKeyTriggeredFrom;

@class TRSyncRequest;


/**
 TRSyncCompletedCallback is a block used to notify callers when a sync has
 completed.
 */
typedef void (^TRSyncCompletedCallback)(TRSyncRequest* _Nonnull request, BOOL syncCompleted, NSError* _Nullable error);

/**
 Encapsulates information about a sync, as well as a delegate for callbacks
 
 _Author Ryan DeVore_<br>
 _Since 1.0_
 */
@interface TRSyncRequest : NSObject

/**
 Creates a `TRSyncRequest` object
 
 @param syncType the type of sync to perform, `TRSyncType`
 @return a `TRSyncRequest` object that can be used to perform a sync
 */
+ (nonnull instancetype) requestWithSyncType:(TRSyncType)syncType;

/**
 A `TRSyncCompletedCallback` instance to receieve the sync completed callback.
 */
@property (nonatomic, copy, nullable) TRSyncCompletedCallback syncCompletedCallback;

/**
 The sync type of this request
 */
@property (nonatomic, readonly) TRSyncType	syncType;

/**
 Timestamp when the sync began
 */
@property (nonatomic, strong, readonly, nullable) NSDate*	syncBeginTime;

/**
 Timestamp when the sync ended
 */
@property (nonatomic, strong, readonly, nullable) NSDate*	syncEndTime;

/**
 The url of the request
 */
@property (nonatomic, strong, readonly, nonnull) NSString*	syncURL;

/**
 The last error of the sync
 */
@property (nonatomic, strong, readonly, nullable) NSError*	lastError;


/**
 @return the sync duration
 */
- (NSTimeInterval) syncDuration;

@end

