//
//  DKOperationResponse.h
//  TRFramework
//
//  Created by Rhonda DeVore on 5/22/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>

@class DKTracking;
@class DKOperationRequest;
@class TRDevice;

NS_ASSUME_NONNULL_BEGIN

/**
 Base class for operation response objects.
 */
@interface DKOperationResponse : NSObject

/**
 The `DKOperationRequest` used for this operation
 */
@property (nonnull, nonatomic, strong) DKOperationRequest* request;

/**
 The error that ended the operation
 
 
 The following table describes possible <code><a href="../Type%20Definitions/TRFrameworkError.html">TRFrameworkError</a></code>&lsquo;s that can be returned from any operation on a
 DirectKey™ Module. To get the <code><a href="../Type%20Definitions/TRFrameworkError.html">TRFrameworkError</a></code>, use <code><a href="../Categories/NSError%28TRFramework%29.html#/c:objc(cs)NSError%28TRFramework%29(py)trErrorCode">-[NSError trErrorCode]</a></code>
 <table class="striped">
 <tr>
 <th>Error</th>
 <th>Code</th>
 <th>Reason</th>
 <th>Resolution</th>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorApiNotInitialized">TRFrameworkErrorApiNotInitialized</a></code></td>
 <td>0x01</td>
 <td>Returned if an open operation is attempted prior to authorizing the framework.</td>
 <td>Verify that the framework has been authorized prior to attempting a module operation. Apps can call <code><a href="../Classes/TRFramework.html#/c:objc(cs)TRFramework(py)isAuthorized">TRFramework.isAuthorized</a></code>
 to check whether or not the framework has been authorized.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorDeviceActive">TRFrameworkErrorDeviceActive</a></code></td>
 <td>0x06</td>
 <td>
 Returned when an operation with a TRDevice is already in progress using a different permission.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x9A28 - The module session is already locked.</li>
 </ul>
 </td>
 <td>Wait until the other operation is complete and try again.  Or optionally cancel any ongoing operations with that <code><a href="../Classes/TRDevice.html">TRDevice</a></code> and try again.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorDeviceCommunicationFailure">TRFrameworkErrorDeviceCommunicationFailure</a></code></td>
 <td>0x08</td>
 <td>
 Returned when a recoverable error was returned by the DirectKey™ module or underlying BTLE implementation.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x9010 - The DirectKey™ module has rejected a command due to the packet counter not increasing.</li>
 <li>0x9011 - The DirectKey™ module has rejected a command due to the checksum being incorrect.</li>
 <li>0x9028 - The DirectKey™ module has rejected a command.</li>
 <li>0x9086 - The DirectKey™ module failed to communicate with the host lock.</li>
 <li>0x90FF - An unexpected error occurred between the DirectKey™ and the host lock.</li>
 <li>0x9A01 - The framework was unable to read the nonce to initiate a secure connection.</li>
 <li>0x9A02 - The framework did not receive the minimum number of bytes for a valid response from a DirectKey™ module.</li>
 <li>0x9A03 - A message response from the DirectKey™ module was rejected by the framework.</li>
 <li>0x9A06 - The framework failed to parse a response from a module.</li>
 <li>0x9A11 - The framework received an empty response from a module.</li>
 <li>0x9A12 - The DirectKey™ module did not respond to a command within 30 seconds.</li>
 <li>0x9A32 - The framework rejected a response from a module because a message checksum did not match.</li>
 <li>0x9A33 - The framework rejected a response from a module because the message packet counter was wrong.</li>
 <li>0x9A35 - A tethering request was made, but no tethering ID is returned.</li>
 </ul>
 </td>
 <td>There are multiple underlying causes that will result in this error, from things like BTLE communication errors from platform API’s, to Module-Host communication problems.    Retry the operation.  If the error persists, log and report.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorDeviceConnectionFailure">TRFrameworkErrorDeviceConnectionFailure</a></code></td>
 <td>0x11</td>
 <td>
 A failure occurred while making a BTLE connection or during service discovery or characteristic setup.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x9A21 - The BLE connection attempt timed out.</li>
 <li>0x9A2F - The BLE connection failed.</li>
 <li>0x9A2A - BLE service discovery failed.</li>
 <li>0x9A28 - BLE characteristic discovery completes with an error</li>
 <li>0x9A2D - BLE service not found.  Service discovery was successful but the DirectKey™ services were not available.</li>
 <li>0x9A2E - BLE characteristic not found.</li>
 <li>0x9A34 - A tethering timeout occurred.</li>
 <li>0x9A36 - The framework fails to encrypt a frame to send</li>
 <li>0x9A37 - The framework fails to decrypt a received frame</li>
 </ul>
 </td>
 <td>The framework automatically tries up to five times to make a connection before a timeout failure is triggered.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorDeviceCredentialsNotFound">TRFrameworkErrorDeviceCredentialsNotFound</a></code></td>
 <td>0x12</td>
 <td>
 The framework could not find credentials for a device in local storage.  This typically happens if a calling app holds onto a TRDevice object across a sync when a permission gets removed.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x9A13 - The credential could not be loaded from local storage.</li>
 <li>0x9A23 - The credential user's crypto secrets could not be loaded from local storage.</li>
 </ul>
 </td>
 <td>Re-sync and try the operation again.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorBTLENotSupported">TRFrameworkErrorBTLENotSupported</a></code></td>
 <td>0x14</td>
 <td>Returned if BTLE is not supported on the physical device.</td>
 <td>There is no recovery option, the app will not be able to use the BTLE related functionality of TRFramework.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorBTLEOff">TRFrameworkErrorBTLEOff</a></code></td>
 <td>0x15</td>
 <td>Returned if Bluetooth has been disabled by the user.</td>
 <td>Inform the user that Bluetooth needs to be enabled and try again.  If the platform allows (such as Android), calling apps can programmatically turn on Bluetooth.  On platforms like iOS, an actual user has to go into settings to enable it.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorBTLEDisconnected">TRFrameworkErrorBTLEDisconnected</a></code></td>
 <td>0x16</td>
 <td>
 The BTLE connection was lost during data transmission with the DirectKey™ module.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x9A17 - The BLE connection was lost.</li>
 </ul>
 </td>
 <td>Retry the operation.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorTimeValidationFailed">TRFrameworkErrorTimeValidationFailed</a></code></td>
 <td>0x17</td>
 <td>
 The DirectKey™ module enforces the key and permission validity.  When this error happens it is usually because the framework has not done a full or credential sync and the permissions have expired, or if a time based permission is used, the time for that permission has passed.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x9027 - The credential user is expired.</li>
 <li>0x9076 - The credential is expired.</li>
 <li>0x904B - The DirectKey™ module failed a time zone validation.</li>
 </ul>
 </td>
 <td>Perform a credential or full sync to refresh credentials and try again.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorInvalidParam">TRFrameworkErrorInvalidParam</a></code></td>
 <td>0x18</td>
 <td>
 The calling application has passed an invalid parameter to the method.  Inspect the userInfo property in
 the NSError object for additional information.
 Possible reasons for this error:<br>
 <ul>
 <li>If the request was created with a <code><a href="../Classes/TRDevice.html">TRDevice</a></code> object that did not come from discovery.</li>
 <li>If the request was created with null <code><a href="../Classes/DKOperationAuthentication.html">DKOperationAuthentication</a></code></li>
 <li>If there is no credential for the <code><a href="../Classes/TRDevice.html">TRDevice</a></code>.</li>
 <li>If the <code><a href="../Classes/DKOperationRequest.html#/c:objc(cs)DKOperationRequest(py)intentType">DKOperationRequest.intentType</a></code> field is longer than 12 characters.</li>
 <li>If the module does not accept module code, and module code is provided.</li>
 <li>If the module does not accept access code, and an access code is provided.</li>
 </ul>
 </td>
 <td>Address the underlying reason and try again.<br><br>NOTE: This class of error is something that should always be able to be addressed during dev time.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorAuthorizationInvalidated">TRFrameworkErrorAuthorizationInvalidated</a></code></td>
 <td>0x19</td>
 <td>
 Coming from a DirectKey™ module operation, this error should not happen as long as the permissions are setup properly on the server, but there are some underlying DirectKey™ module error codes that we map to this for safe coding.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x9042 - The DirectKey™ Module rejected the identification cookie.</li>
 <li>0x9043 - The DirectKey™ Module rejected the configuration cookie.</li>
 <li>0x9046 - There was a copy protection violation.</li>
 <li>0x9A07 - The framework was unable to find a credential cryptographic element in local storage.</li>
 <li>0x9A0B - The framework was unable to load the credential from local storage.</li>
 <li>0x9A30 - There were too many consecutive invalid frame ack responses.</li>
 <li>0x9A08 - The framework was unable to find a credential cryptographic element in local storage.</li>
 <li>0x9A09 - The framework was unable to find a credential cryptographic element in local storage.</li>
 <li>0x9025 - The DirectKey™ Module rejected the identification cookie signature.</li>
 <li>0x9A31 - (Only for NextGen modules) - The module signature was rejected.</li>
 </ul>
 </td>
 <td>Re-authorize the framework.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorIncorrectPinCode">TRFrameworkErrorIncorrectPinCode</a></code></td>
 <td>0x23</td>
 <td>
 An incorrect pin code was used.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x9071 - An incorrect PIN code was used.</li>
 <li>0x9073 - An incorrect Programming code was used.</li>
 </ul>
 </td>
 <td>Verify the correct pin code is used and try the operation again.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorBrokerLockout">TRFrameworkErrorBrokerLockout</a></code></td>
 <td>0x25</td>
 <td>
 Too many incorrect PIN codes have been tried.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x9041 - Wait 15 minutes and try again.</li>
 <li>0x9074 - Too many bad codes have been entered.</li>
 <li>0x9075 - Too many Obtain Key codes have been attempted.</li>
 *
 </ul>
 </td>
 <td>The DirectKey™ module is in a 15 minute locket. Wait 15 minutes and try again.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorBrokerMaintenanceRequired">TRFrameworkErrorBrokerMaintenanceRequired</a></code></td>
 <td>0x26</td>
 <td>
 The DirectKey™ module requires maintenance.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x9080 - Low battery.</li>
 <li>0x90F0 - The Card Dispenser (Host) is empty and can not issue a card.</li>
 <li>0x90F1 - The Card Dispenser (Host) is Jammed and needs attention.</li>
 <li>0x90F2 - The Card Dispenser (Host) Shutter has an error and a card can not be issued.</li>
 <li>0x90F3 - The Card Dispenser (Host) is rejecting commands or there is a programming error or internal error to the Dispenser.</li>
 <li>0x90F4 - The Card Dispenser (Host) has no Response.</li>
 <li>0x90F5 - The Card Dispenser (Host) has an error reading or writing to a card.</li>
 <li>0x90F6 - The Card Dispenser (Host) has an internal sensor error that makes it inoperable and requires diagnosis.</li>
 <li>0x90F7 - The Card Dispenser (Host) has a power supply problem.</li>
 <li>0x90F8 - The Card Dispenser (Host) has some other error than one of the above.</li>
 <li>0x90DC - The host lock is busy processing another command.</li>
 </ul>
 </td>
 <td>There are several underlying causes of this, but none that the TRFramework or apps using TRFramework can resolve. These errors require someone trained in the Direct Key Toolkit to diagnose and fix. Investigate with Direct Key Toolkit.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorUserCancelled">TRFrameworkErrorUserCancelled</a></code></td>
 <td>0x0B</td>
 <td>
 Returned when the user cancels a device operation.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x9AFE - The operation was cancelled.</li>
 </ul>
 </td>
 <td>Try again.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorUndefinedDeviceFailure">TRFrameworkErrorUndefinedDeviceFailure</a></code></td>
 <td>0x29</td>
 <td>Unmapped error codes from the DirectKey™ module resolve to this error. These are
 errors that should not happen during the normal course of operation. The underlying
 error will give a 0x90xx code that caused the error.</td>
 <td>Try again. If the error persists, log and report.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorIncorrectModuleCode">TRFrameworkErrorIncorrectModuleCode</a></code></td>
 <td>0x33</td>
 <td>
 An incorrect module code was used.
 The following underlying errors cause this:<br>
 <ul>
 <li>0x9072 - An incorrect module code was used.</li>
 </ul>
 </td>
 <td>Verify the correct module code is used and try the operation again.</td>
 </tr>
 <tr>
 <td><code><a href="../Enums/TRFrameworkError.html#/c:@EA@TRFrameworkError@TRFrameworkErrorUndefined">TRFrameworkErrorUndefined</a></code></td>
 <td>0xFFFF</td>
 <td>There are many internal checks while performing BTLE operations, and if any of these fail, this error is returned.  These are all considering ‘safety coding’ and should not be encountered by users of the framework.</td>
 <td>If this error is persistent, inspect the underlying error code and report the problem to Supra/Onity developer support.</td>
 </tr>
 </table>
 
 
 */
@property (nullable, nonatomic, strong) NSError* error;

/**
 The `DKTracking` record for this operation
 */
@property (nullable, nonatomic, strong, readonly) DKTracking* operationTracking;

/**
 A list of additional `DKTracking` that were read or generated during the operation
 */
@property (nullable, nonatomic, strong, readonly) NSArray<DKTracking*>* extraTrackings;

/**
 Direct initialization is unavailable.
 */
- (instancetype) init NS_UNAVAILABLE;

/**
 The `TRDevice` used for this operation
 */
- (nonnull TRDevice*) device;

@end

NS_ASSUME_NONNULL_END
