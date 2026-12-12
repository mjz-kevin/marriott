//
//  DKModuleAdvertisement.h
//  TRFramework
//
//  Created by Ryan DeVore on 1/14/21.
//  Copyright © 2021 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN

@class DKStringPair;

/**
 Holds data contained in a single DirectKey™ Module Advertisement
 
 _Since 4.0.0_
 */

@interface DKModuleAdvertisement : NSObject

/**
 The serial number of the DirectKey™ module.
 */
@property (assign, readonly) UInt32 serialNumber;

/**
 The system code of the DirectKey™ module.
 */
@property (assign, readonly) UInt32 systemCode;

/**
 The raw status flags of the DirectKey™ module.
 */
@property (assign, readonly) UInt8 statusFlags;

/**
 The most recent battery reading from the DirectKey™ module.
 */
@property (assign, readonly) UInt8 batteryCapacity;

/**
 The manufacturing code of the DirectKey™ module.
 */
@property (nonatomic, strong, readonly) NSString*  manufacturingCode;

/**
 The BLE friendly of the DirectKey™ module.
 */
@property (nonatomic, strong, readonly) NSString* friendlyName;

/**
 The raw capability bits of the DirectKey™ module.
 */
@property (nonatomic, strong, readonly) NSString* capabilityBits;

/**
 The capability bits version of the DirectKey™ module.
 */
@property (assign, readonly) UInt8 capabilityBitsVersion;

/**
 The product code of the DirectKey™ module.
 */
@property (assign, readonly) UInt16 productCode;

/**
 The capabilities reference identifier of the DirectKey™ module.
 */
@property (assign, readonly) UInt8 capabilitiesReferenceId;

/**
 The raw capability flags of the DirectKey™ module.
 */
@property (assign, readonly) UInt8 capabilityFlags;

/**
 Flag indicating whether the door is locked or unlocked
 */
@property (assign, readonly) BOOL isDoorUnlocked;

/**
 Flag indicating whether the door is open or closed
 */
@property (assign, readonly) BOOL isDoorOpen;

/**
 Flag indicating whether the privacy dead bolt is engaged or not
 */
@property (assign, readonly) BOOL isPrivacyDeadboltSet;

/**
 Flag indicating whether a Real Time Clock (RTC) update might be required.
 
 @note This value doesn't indicate that the clock is necessarily wrong. It
 means that the DirectKey™ module has previously lost power, so its clock
 should be inspected and possibly adjusted.
 */
@property (assign, readonly) BOOL isRtcResetRequired;

/**
 Flag indicating whether this DirectKey™ supports the communication mode 4.
 */
@property (assign, readonly) BOOL supportsCredentialingMode4;

/**
 Flag indicating whether this DirectKey™ supports the communication mode 6.
 
 @note This is the standard communication mode for all DirectKey™ 2.x modules
 */
@property (assign, readonly) BOOL supportsCredentialingMode6;

/**
 Flag indicating whether this DirectKey™ supports the communication mode 7.
 
 @note This is the standard communication mode for all DirectKey™ 3.x modules
 */
@property (assign, readonly) BOOL supportsCredentialingMode7;

/**
 Flag indicating whether this DirectKey™ supports the communication mode 8.
 
 @note This is the standard communication mode for all NextGen DirectKey™
 modules
 */
@property (assign, readonly) BOOL supportsCredentialingMode8;

/**
 Flag indicating if One Way RMS (Room Messaging Service) is currently enabled.
 
 @note One Way RMS is a feature where the BLE advertisement can contain extra
 information after a door open. This information is publicly viewable by
 anything that can scan for BLE.
*/
@property (assign, readonly) BOOL isOneWayRmsEnabled;

/**
 Flag indicating if One Way RMS  (Room Messaging Service) with Encryption is
 currently enabled
 
 @note One Way RMS is a feature where the BLE advertisement can contain extra
 information after a door open. This information is publicly viewable by
 anything that can scan for BLE.
 
 @note One Way RMS with encryption provides additional data that is encrypted in the
 host lock system.
 */
@property (assign, readonly) BOOL isOneWayRmsEncryptionEnabled;

/**
 Flag indicating whether the iBeacon functionality is currently enabled in this
 module.
 
 @note When iBeacon is enabled, a DirectKey™ module will advertise both its
 normal DirectKey™ BLE advertisements, as well as iBeacon advertisements.
 */
@property (assign, readonly) BOOL isIBeaconEnabled;

/**
 Flag indicating if Two Way ORMS (Room Messaging Service) is enabled

 Two Way RMS is an evolution of One Way RMS. ORMS consists of two services.
 + The first is the Event Service that allows bi-directional events to be
 shared between the lock and the room management system. Door open events, etc.
 going to the room management system, and lock control events such as do not
 disturb coming from the room management system to the lock.
 + The second is the Message Service. The message service uses the RMS system
 as a communications pipeline for our data between the Lock and OnPortal.
 */
@property (assign, readonly) BOOL isTwoWayOrmsEnabled;

/**
 Flag indicating if OPL (Onity Protocol for Lock communication) is enabled
 */
@property (assign, readonly) BOOL isOplEnabled;

/**
 The RMS event counter value
 */
@property (nonatomic, strong, readonly, nullable) NSNumber* eventCounter;

/**
 The encrypted RMS event data
 */
@property (nonatomic, strong, readonly, nullable) NSData* encryptedEventData;

/**
 An array of `DKStringPair` objects representing capability pairs
 */
@property (nonatomic, strong, readonly) NSArray<DKStringPair*>* capabilities;


/**
 Module additional flags raw
 */
@property (assign, readonly) UInt8 additionalFlags;


/**
 Flag indicating if a flash is currently pending
 */
@property (assign, readonly) BOOL isFlashPending;

@end

NS_ASSUME_NONNULL_END
