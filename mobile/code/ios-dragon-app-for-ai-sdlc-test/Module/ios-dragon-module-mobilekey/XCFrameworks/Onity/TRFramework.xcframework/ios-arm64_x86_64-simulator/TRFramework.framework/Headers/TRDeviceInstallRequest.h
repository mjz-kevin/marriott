//
//  TRDeviceInstallRequest.h
//  TRFramework
//
//  Created by Ryan DeVore on 10/29/18.
//  Copyright © 2018 UTC Fire & Security. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <TRFramework/DKOperationRequest.h>

@class TRDevice;
@class TROwner;
@class TRDeviceName;
@class TRBrokerConfig;

////////////////////////////////////////////////////////////////////////////////
#pragma mark - Enums
////////////////////////////////////////////////////////////////////////////////

/**
 Enum that describes the different state's that a module installation goes through
 
 + __TRInstallStateNotStarted__ - _The installation is not started yet._
 + __TRInstallStateProgramBroker__ - _This is a BLE operation. This step writes
 a `TRBrokerConfig` object which has configuration settings such as BLE
 advertisement rate and power._
 + __TRInstallStateTransferInventory__ - _This is an online operation where the
 module inventory is transferred from the Inventory system into the destination
 system._
 + __TRInstallStateAssignRoomOnServer__ - _This is an online operation where a
 DeviceName record is created and associated with this module._
 + __TRInstallStateAssignModuleToProperty__ - _This is a BLE operation where
 the module system code is transferred from the Inventory Owner into the
 destination Owner_
 + __TRInstallStateConfirmAssignmentOnServer__ - _This is an online step where
 the framework performs a sync to fetch new permissions and verify that they
 can be used to communicate with the module._
 + __TRInstallStateOpenLock__ - _This is an optional step where a Primary Open
 is performed.  This step can only succeed if the credential user has a valid
 DKT Payload._
 + __TRInstallStateFinalizeInstall__ - _This finishes the operation and uploads
 confirmation and/or error information to the server._
 */
typedef enum
{
    /**
     The installation is not started yet.
     */
    TRInstallStateNotStarted,
    
    /**
     This is a BLE operation. This step writes a {@link TRBrokerConfig} object
     which has configuration settings such as BLE advertisement rate and power.
     */
    TRInstallStateProgramBroker,
    
    /**
     This is an online operation where the module inventory is transferred from
     the Inventory system into the destination system.
     */
    TRInstallStateTransferInventory,
    
    /**
     This is an online operation where a DeviceName record is created and
     associated with this module.
     */
    TRInstallStateAssignRoomOnServer,
    
    /**
     This is a BLE operation where the module system code is transferred from
     the Inventory Owner into the destination Owner
     */
    TRInstallStateAssignModuleToProperty,
    
    /**
     This is an online step where the framework performs a sync to fetch new
     permissions and verify that they can be used to communicate with the
     module.
     */
    TRInstallStateConfirmAssignmentOnServer,
    
    /**
     This is an optional step where a Primary Open is performed.  This step can
     only succeed if the credential user has a valid DKT Payload.
     */
    TRInstallStateOpenLock,
    
    /**
     This finishes the operation and uploads confirmation and/or error
     information to the server.
     */
    TRInstallStateFinalizeInstall
    
} TRInstallState;

/**
 * @enum DKInstallOpenType
 * @brief An enumeration that defines the different types of installation open modes.
 *
 * This enum is used to represent the type of operation for opening an installation.
 * The values specify whether the installation is in a normal mode, a test mode, or no mode at all.
 */
typedef enum
{
    /**
     * @brief Represents the normal installation open mode.
     *
     * Use this value when the install should use the normal open permission.  The normal open permission
     * uses the system defined InstallerPermission that contains the key's payload.
     */
    DKInstallOpenTypeNormal = 0,

    /**
     * @brief Represents the test installation open mode.
     *
     * Use this value when the install should use the test open permission.  The test open permission
     * uses the system defined InstallerTestsPermission that contains an invalid payload.  This will result in a
     * TRFrameworkErrorOpenDeviceCardDataNotAccepted error for the primary open attempt, which is
     * considered a success for the overall installation.
     */
    DKInstallOpenTypeTest = 1,

    /**
     * @brief Represents a state where no installation open mode is specified.
     *
     * Use this value to indicate that no post install open should be attempted.
     */
    DKInstallOpenTypeNone = 2

} DKInstallOpenType;

/**
 A request to perform a DirectKey™ Module Installation operation.
 */
@interface TRDeviceInstallRequest : DKOperationRequest

/**
 The Owner object used to create this request
 */
@property (nonnull, nonatomic, strong, readonly) TROwner* owner;

/**
 The Device Name object used to create this reqeust.
 */
@property (nullable, nonatomic, strong, readonly) TRDeviceName* deviceName;

/**
 Informational string describing why a module is being replaced.
 */
@property (nullable, nonatomic, copy, readwrite) NSString* replacementReason;

/**
 * @property openType
 * @brief The type of installation open mode.
 *
 * This property specifies the current installation open mode, which determines the behavior of the installation process.
 *
 * @discussion The `openType` property can be set to one of the values defined in the `DKInstallOpenType` enum:
 * - `DKInstallOpenTypeNormal`: Indicates a normal installation process.
 * - `DKInstallOpenTypeTest`: Indicates a test mode installation process.
 * - `DKInstallOpenTypeNone`: Indicates no installation operation is specified.
 *
 * The property is read-write and uses the `assign` attribute as it is a primitive type.
 */
@property (assign, readwrite) DKInstallOpenType openType;

/**
 Creates a TRDeviceInstallRequest
 
 @param owner the `TROwner` to use
 @param device the `TRDevice` to install. Obtained from discovery.
 @return a `TRDeviceInstallRequest` that can be used to perform an install
 operation
 */
+ (nonnull instancetype) requestWithOwner:(nonnull TROwner*)owner device:(nonnull TRDevice*)device DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.0. Use ``+[TRDeviceInstallRequest requestWithOwner:device:authentication:]``");

/**
 Creates a TRDeviceInstallRequest
 
 @param deviceName the `TRDeviceName` to use
 @param device the `TRDevice` to install. Obtained from discovery.
 @return a `TRDeviceInstallRequest` that can be used to perform an install
 operation
 */
+ (nonnull instancetype) requestWithDeviceName:(nonnull TRDeviceName*)deviceName device:(nonnull TRDevice*)device DEPRECATED_MSG_ATTRIBUTE("Deprecated in 4.0. Use ``+[TRDeviceInstallRequest requestWithDeviceName:device:authentication:]``");

/**
 Creates a module install request with a nil DeviceName.  This is used to
 'Uninstall' a module.
 
 @param owner the `TROwner` to use
 @param device the `TRDevice` to install. Obtained from discovery.
 @param authentication the `DKOperationAuthentication` to use.
 @return a `TRDeviceInstallRequest` that can be used to perform an install
 operation
 */
+ (nonnull instancetype) requestWithOwner:(nonnull TROwner*)owner device:(nonnull TRDevice*)device authentication:(nonnull DKOperationAuthentication*)authentication;

/**
 Creates a module install request
 
 @param deviceName the `TRDeviceName` to use
 @param device the `TRDevice` to install. Obtained from discovery.
 @param authentication the `DKOperationAuthentication` to use.
 @return a `TRDeviceInstallRequest` that can be used to perform an install
 operation
 */
+ (nonnull instancetype) requestWithDeviceName:(nonnull TRDeviceName*)deviceName device:(nonnull TRDevice*)device authentication:(nonnull DKOperationAuthentication*)authentication;

@end

/**
 TRDeviceInstallRequest Progress Category
 */
@interface TRDeviceInstallRequest (Progress)

/**
 Current state of the installation
 */
@property (nonatomic, assign, readonly) TRInstallState state;


/**
 After the `TRInstallStateProgramBroker` step finishes successfully, this is
 filled with a snapshot of the broker settings that were just programmed.
 */
@property (nullable, nonatomic, strong, readonly) TRBrokerConfig* configAfterProgram;


/**
 After `TRInstallStateTransferInventory`, this flag is set indicating whether
 or not the inventory transfer was done.  If false, it does not necessarily
 indicate an error.  The device could be in inventory already.
 */
@property (nonatomic, assign, readonly) BOOL didTransferInventory;


/**
 After `TRInstallStateAssignModuleToProperty`, this flag is set indicating
 whether or not a remote programming operation was completed.
 */
@property (nonatomic, assign, readonly) BOOL didRemoteProgram;


/**
 After `TRInstallStateConfirmAssignmentOnServer`, this value is filled with the
 number of Key Device permissions that were downloaded from the server.
 */
@property (nonatomic, assign, readonly) int permissionsDownloaded;


/**
 After `TRInstallStateOpenLock`, this flag is set indicating whether or not an
 open lock was attempted.  When false, it means there was not an available key
 device permission to use.
 */
@property (nonatomic, assign, readonly) BOOL didAttemptOpenLock;

/**
 Flag indicating the install operation has completed.
 */
@property (nonatomic, assign, readonly) BOOL installCompleted;

/**
 Post install primary open error result.
 */
@property (nonatomic, strong, nullable, readonly) NSError* verifyInstallError;

/**
 Error that ended the operation
 */
@property (nonatomic, strong, nullable, readonly) NSError* completionError;

@end
