//
//  TRDeviceFlashRequest.h
//  TRFramework
//
//  Created by Ryan DeVore on 11/2/18.
//  Copyright © 2018 UTC Fire & Security. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKOperationRequest.h>

@class TRDevice;
@class TRFirmwareSet;
@class TRFirmwareImage;

/**
 The minimum flashing start delay in minutes. A value of zero indicates an immediate flash.
 __Value: 0__
 */
extern UInt32 const kFlashStartDelayMin;

/**
 The minimum flashing start delay in minutes.
 __Value: 1440__
 */
extern UInt32 const kFlashStartDelayMax;

/**
 The minimum flashing start delay in minutes. A value of zero indicates an 
 immediate flash.
 __Value:__ 0
 */
extern UInt32 const kFlashNow;

/**
 Default post flash discovery delay. This is the number of seconds that the 
 Framework waits after discovering the device after a flash before it attempts
 to reconnect and read the versions to verify the flash.
 __Value:__ 20
 */
extern NSTimeInterval const kDefaultPostFlashDiscoveryDelay;

/**
 Number of seconds the flashing procedure will wait for the module to begin
 advertising again after issuing the flash command.
 
 __Value:__ 300 seconds
 */
extern NSTimeInterval const kDefaultPostFlashTimeout;

/**
 Enum describing the different stages of a flashing operation
 
 Values include:
 + __TRFlashStateNotStarted__ - _The Flashing operation has not started yet._
 + __TRFlashStatePrepare__ - _The framework is preparing to flash.  This
 involves reading configuration from the module and processing the firmware
 files._
 + __TRFlashStateFlashImages__ - _This is where the firmware image is
 transmitted to the module for flashing._
 + __TRFlashStateFinish__ - _The framework is finishing the operation by
 disconnecting and reconnecting to verify the images were flashed successfully._
 + __TRFlashStateComplete__ - _The flashing operation has completed._
 */
typedef enum 
{
    /**
     The Flashing operation has not started yet.
     */
    TRFlashStateNotStarted,
    
    /**
     The framework is preparing to flash.  This involves reading configuration
     from the module and processing the firmware files.
     */
    TRFlashStatePrepare,
    
    /**
     This is where the firmware image is transmitted to the module for flashing.
     */
    TRFlashStateFlashImages,
    
    /**
     The framework is finishing the operation by disconnecting and reconnecting
     to verify the images were flashed successfully.
     */
    TRFlashStateFinish,
    
    /**
     * The flashing operation has completed.
     */
    TRFlashStateComplete
    
} TRFlashState;

/**
 Enum describing the states that a single firmware image flash goes through.
 
 Values include:
 + __TRFlashImageStatePending__ - _The flashing has not yet begun_
 + __TRFlashImageStateTransmit__ - _The framework is transmitting the firmware
 image to the module_
 + __TRFlashImageStateWaitForReboot__ - _The framework has finished transmitting
 the firmware image and is waiting for the module to reboot._
 + __TRFlashImageStateVerify__ - _The framework is verifying that the image was
 flashed successfully._
 + __TRFlashImageStateComplete__ - _The image flash is complete._
 */
typedef enum
{
    /**
     The flashing has not yet begun
     */
    TRFlashImageStatePending,
    
    /**
     The framework is transmitting the firmware image to the module
     */
    TRFlashImageStateTransmit,
    
    /**
     The framework has finished transmitting the firmware image and is waiting
     for the module to reboot.
     */
    TRFlashImageStateWaitForReboot,
    
    /**
     The framework is verifying that the image was flashed successfully.
     */
    TRFlashImageStateVerify,
    
    /**
     The image flash is complete.
     */
    TRFlashImageStateComplete
    
} TRFlashImageState;

@class TRFlashImageProgress;
@class DKOperationAuthentication;

/**
 A request to perform a firmware flashing operation on a DirectKey™ Module
 */
@interface TRDeviceFlashRequest: DKOperationRequest


/**
 The `TRFirmwareSet` used for this flashing operation
 */
@property (nonnull, nonatomic, strong, readonly) TRFirmwareSet* firmwareSet;


/**
 List of flags indicating whether each image is selected to flash or not.
 */
@property (nonnull, nonatomic, strong, readonly) NSArray<NSNumber*>* imagesToFlash;

/**
 Creates a flash request
 
 @param firmwareSet the `TRFirmwareSet` to flash with
 @param device the `TRDevice` to flash
 @return a `TRDeviceFlashRequest`
 */
+ (nonnull instancetype) requestWithFirmwareSet:(nonnull TRFirmwareSet*)firmwareSet device:(nonnull TRDevice*)device DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.0. Use ``+[TRDeviceFlashRequest requestWithFirmwareSet:device:authentication:]``");

/**
 * Creates a flash request
 *
 * @param firmwareSet `TRFirmwareSet` to flash with
 * @param device the `TRDevice` to flash
 * @param authentication the `DKOperationAuthentication` to authenticate to the
 *  module with
 * @return a TRDeviceFlashRequest
 */
+ (nonnull instancetype) requestWithFirmwareSet:(nonnull TRFirmwareSet*)firmwareSet device:(nonnull TRDevice*)device authentication:(nonnull DKOperationAuthentication*)authentication;

/**
 Toggle's whether a specific image is selected to flash or not.
 
 @param index the image index
 @param selected whether the image is selected to flash or not.
 */
- (void) toggleImageSelection:(NSUInteger)index selected:(BOOL)selected;

/**
 * Resets the flashing state to NotStarted
 */
- (void) prepareForRetry;


/**
 Toggles whether L2Cap flashing will be used if the module supports it.
 */
@property (nonatomic, assign) BOOL useL2Cap;

/**
 Flashing start delay in minutes. Nil or zero indicates an immediate flash.
 */
@property (nonatomic, assign) UInt32 flashStartDelay;


/**
 This is the number of seconds that the Framework waits after discovering the
 device after a flash before it attempts to reconnect and read the versions
 to verify the flash.
 
 __Default:__ - 20 seconds
 */
@property (nonatomic, assign) NSTimeInterval postFlashDiscoveryDelay;

/**
 Number in seconds the flashing procedure will wait for the module to begin
 advertising again after issueing the flsah command
 
 __Default__ - 300 seconds
 */
@property (nonatomic, assign) NSTimeInterval postFlashTimeout;


@end

/**
 Category for progress information on a `TRDeviceFlashRequest`.
 */
@interface TRDeviceFlashRequest (Progress)

/**
 Current state of the flashing operation.
 */
@property (nonatomic, assign, readonly) TRFlashState state;

/**
 List of `TRFlashImageProgress` objects, one for each image selected to flash
 */
@property (nonatomic, strong, nonnull, readonly) NSArray<TRFlashImageProgress*>* imageProgress;

/**
 The operation start time
 */
@property (nonatomic, strong, nullable, readonly) NSDate* startTime;

/**
 The operation end time
 */
@property (nonatomic, strong, nullable, readonly) NSDate* endTime;

/**
 Error that ended the operation
 */
@property (nonatomic, strong, nullable, readonly) NSError* completionError;

@end


/**
 TRFlashImageProgress holds progress information about a single firmware image
 flashing operation.
 */
@interface TRFlashImageProgress : NSObject

/**
 The `TRFirmwareImage` being flashed
 */
@property (nonatomic, strong, nonnull, readonly) TRFirmwareImage* image;

/**
 The current images flash state
 */
@property (nonatomic, assign, readonly) TRFlashImageState state;

/**
 The total time it took to transmit the firmware image to the module
 */
@property (nonatomic, assign, readonly) NSTimeInterval transmitTime;

/**
 The total time taken for the module to reboot and the framework to discover it
 again
 */
@property (nonatomic, assign, readonly) NSTimeInterval rebootTime;

/**
 The total time it took to verify the flash.
 */
@property (nonatomic, assign, readonly) NSTimeInterval verifyTime;

/**
 The total time to flash this image.
 */
@property (nonatomic, assign, readonly) NSTimeInterval totalTime;

/**
 Percentage progress describing how much of the firmware image has been
 transmitted to the module
 */
@property (nonatomic, assign, readonly) float transmitProgress;

@end
