//
//  DKClaimModuleRequest.h
//  TRFramework
//
//  Created by Rhonda DeVore on 8/17/23.
//  Copyright © 2023 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKOperationRequest.h>

@class DKModulePublicKeys;
@class DKModuleClaimProfile;

NS_ASSUME_NONNULL_BEGIN

/**
 Enum describing the different states that a module claim goes through
 
 @note To get a string representation, use `DKClaimModuleRequestStateToString`
 */
typedef NS_ENUM(NSUInteger, DKClaimModuleRequestState)
{
    /**
     The installation is not started yet.
     */
    DKClaimModuleRequestStateNotStarted,
    
    /**
     This is a BLE operation. This step connects to the NG device and reads out 
     configuration information
     */
    DKClaimModuleRequestStateReadConfiguration,
    
    /**
     This is an online operation where the module inventory is transferred from 
     the Inventorysystem into the destination system.
     */
    DKClaimModuleRequestStateDownloadRemotePayload,
    
    /**
     This is a BLE programming operation where the encrypted remote payload 
     from the server is delivered to the broker
     */
    DKClaimModuleRequestStateProgramModule,
    
    /**
     * This is an online operation where the Key Device activity records are uploaded to the server.
     */
    DKClaimModuleRequestStateUploadActivity
};


/**
 @param state a `DKClaimModuleRequestState`
 @return string value representing the connection state
 */
NSString* _Nonnull DKClaimModuleRequestStateToString(DKClaimModuleRequestState state);


/**
 A request to perform a Claim Module operation on a DirectKey™ module
 */
@interface DKClaimModuleRequest : DKOperationRequest

/**
 Flag indicating if the operation has been cancelled.
 */
@property (nonatomic, assign, readonly) BOOL cancelled;

/**
 `DKClaimModuleRequestState` is the state of the request.
 */
@property (nonatomic, readonly) DKClaimModuleRequestState state;

/**
 `DKCLaimModuleProfile` is the profile to be set during the claim request.
 */
@property (nullable, nonatomic, readwrite) DKModuleClaimProfile* profile;


/**
 * Creates a DKClaimModuleRequest.  The TRDevice object must be obtained via scanning AND
 * have its isUnclaimed property be true for a claim operation to be attempted.
 *
 * @param device a TRDevice object obtained via BLE discovery.
 */
- (instancetype) init:(nonnull TRDevice*)device;

/**
 Creation with `DKOperationAuthentication` unavailable.
 
 Use the following to create the object:
 + ``-[DKClaimModuleRequest init:]``
 */
- (instancetype) init:(nonnull TRDevice*)device
       authentication:(nonnull DKOperationAuthentication*)authentication NS_UNAVAILABLE;

@end

NS_ASSUME_NONNULL_END
