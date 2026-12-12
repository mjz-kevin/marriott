//
//  DKReturnModuleRequest.h
//  TRFramework
//
//  Created by Rhonda DeVore on 1/30/24.
//  Copyright © 2024 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKOperationRequest.h>


NS_ASSUME_NONNULL_BEGIN

/**
 Describes the different state's that a module return goes through
 
 @note To get a string representation, use `DKReturnModuleRequestStateToString`
 */
typedef NS_ENUM(NSUInteger, DKReturnModuleRequestState)
{
    /**
     The installation is not started yet.
     */
    DKReturnModuleRequestStateNotStarted,
    
    /**
     This is an online operation. This step initiates the return process in the
     system forthis module.
     */
    DKReturnModuleRequestStatePrepare,
    
    /**
     This is a BLE operation. This step connects to the NG device and reads out
     configuration information
     */
    DKReturnModuleRequestStateReadConfiguration,
    
    /**
     This is an online operation where the module inventory is transferred from 
     the Inventory system into the destination system and a secure programming
     payload is downloaded.
     */
    DKReturnModuleRequestStateDownloadRemotePayload,
    
    /**
     This is a BLE programming operation where the encrypted remote payload
     from the server is delivered to the broker
     */
    DKReturnModuleRequestStateProgramModule,
    
    /**
     * This is an online operation where the Key Device activity records are uploaded to the server.
     */
    DKReturnModuleRequestStateUploadActivity
};


/**
 @param state a `DKReturnModuleRequestState`
 @return string value representing the connection state
 */
NSString* _Nonnull DKReturnModuleRequestStateToString(DKReturnModuleRequestState state);


/**
 A request to perform a Return Module operation on a DirectKey™ module
 */
@interface DKReturnModuleRequest : DKOperationRequest

/**
 Flag indicating if the operation has been cancelled.
 */
@property (nonatomic, assign, readonly) BOOL cancelled;

/**
 `DKReturnModuleRequestState` is the state of the request.
 */
@property (nonatomic, readonly) DKReturnModuleRequestState state;

/**
 Flag indicating if the operation is prepare only.
 */
@property (nonatomic, assign, readwrite) BOOL prepareOnly;



/**
 * Creates a DKReturnModuleRequest.  The TRDevice object must be obtained via scanning AND
 * have its isUnclaimed property be true for a claim operation to be attempted.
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
