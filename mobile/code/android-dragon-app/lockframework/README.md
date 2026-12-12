# Mobile Key

## Introduction.

Mobile key is a feature that enables the guest's mobile device to act as a “virtual key”.  
An increasingly popular use case enables hotel guests to use their mobile devices to access their hotel rooms over using a plastic key card.  

## Vendor Information.

The Mobile Keys are provided by different vendors. The keys are created through the MPG (Marriott Property Gateway) and assigned to the user's device.

Some information regarding the points of contact:

| Lock Vendor      | Point of Contact | Documentation Website |
| ---------------- | ---------------- | --------------------- |
| Onity            | Robert Perez ( robert.perez@carrier.com)         | https://suprafs.suprakim.com |
| Assaabloy (Ving) | Ewan Dunlop( Ewan.Dunlop@assaabloy.com)          | https://partner.assaabloyglobalsolutions.com/ |
| Kaba (Saflok)    | Alian Morissette (alain.morissette@dormakaba.com)| https://www.dormakaba.com/us-en/login |

In order to create/assign mobile keys in the DEV/QA environment, follow these steps:

1.  Once a reservation is made and a key has been requested, create a key by using: http://207.158.136.169:7551/login. 
The credentials at the moment of writing this file are TempUser/TempPassword.
Once inside, just select the room number, number of days and property. The property you select will determine the vendor for which the key is created.
Currently:
* NYCEL - Kaba
* BOSLW - Ving
* WASSV - Onity

2.  Next, assign a key by using: https://pspqa4.marriott.com/marriott/rcd/superadmin/saHomePage.action#. 
Please contact Subir Kuila (MPG MK POC) for the updated credentials.
Once inside, select **Mobile Guest Services** and enter the Marsha code for the property you're trying to access. You'll see a list of reservations for the property.
Find the one that you're trying to assign a key. If the key was successfully requested, you'll see an 'Assign' button in the 'Key Status' column.
Press it, select all checkboxes and enter the room number for which you created a key for, and finish by pressing the 'Send key and room ready' button

## Flows.
From a codebase perspective, all of the Mobile Key flows are managed by the **MobileKeyRepository**, which serves as the app's entrypoint to Mobile Key.
In turn, the **MobileKeyRepository** serves as the point of communication with the **LockFramework** via the **KeyManager** class.  

In order for the device to hold a key, it needs to follow the following steps:

1. **Device Registration**.  

Registering the device with the Mobile key vendor cloud is the first step towards being able to receive and use a mobile key. The vendor needs to have a record of the device before it is capable of issuing and assigning keys to it. The registration process takes a number of steps:  
The vendor needs to be aware of the existence of the mobile device, a process called pre-registration; this process is initiated by the mobile device.  
Subsequently, the mobile device can request a verification token from the vendor, and the vendor will provide it if it recognizes the device.  
Lastly, the mobile device will use this verification token to register with the vendor cloud and become eligible for digital key functionality.  

Generally, this process will take place after booking the trip through the mobile app, since this will prompt fetching the Stay Details, and the response is the one dictating whether the device needs registration or not.  
If the reservation wasn't booked through mobile, then this process will execute the first time that the app is aware of the trip, by fetching the Stay Details response.  

The record of the device registration is stored in the **MobileKeyVendorRegistrationModel**. 

2. **Reservation binding**. 

After the device has been registered, we need to perform a binding request to MPG. This will indicate to MPG that this reservation is eligible to receive keys.  
This process is generally executed during Check In with a Mobile Key requested. If a physical check in was performed, it can be performed during the request of an In Stay key.

* In Stay key.
If for any reason, the guest is checked in without having requested a Mobile Key (Registration error, physical check in, etc) and the reservation is 'in stay' without having requested one, the stay is eligible to receive a MK.
This is reflected in the Stay Details response by the **inStayMobileKeyEligible** flag. If this flag is true, we need to show a message in the stay details screen (https://marriott.invisionapp.com/console/N.App-Redesign---Trips-ckqn0bqhh9qjz01xefb68xdqc/ckzijy9a8078b0110gwxfg9z6/play)
 that will prompt the guest to request a key while the stay is ongoing. After that the same mechanism applies; the key is assigned by the front desk and the device receives the push notification

3. **Key Issuing**.  

Once a device is eligible to receive keys, they can be issued by requesting them from the vendor. In this case, it is MPG the one in charge of communicating with the vendor and request the key creation and assignment to a particular device, identified through an instance ID.  
Once a key is assigned by following the steps above, a push notification will be sent to the device, which will trigger a refresh of the Stay Details, downloading the key automatically.  

4. **Key download**.  

Now the control goes back to the mobile device for the remainder of the mobile key workflow. Once the device is aware that there is a key ready for it, it needs to initiate the process to download the key to memory. This is performed through the vendor’s SDK.  
A record of the downloaded key is stored in the **MobileKeyDownloadedDao**. This will be useful for the app to determine if there is a key present to show to the user.  
One thing t note, is that even if we keep a record of the key in our model, it's only for display and logical purposes. The actual key object used to unlock will remain stored in the SDK objects within the **LockFramework**.  

5. **Key Use**.  

Once the key has been downloaded to the device, it can be used at any time to attempt to unlock a door. The way this works is through a scanning process:  
The key initiates a scanning process (through BLE) in order to actively search for a lock in range.  
Once the lock has been found, there is a communication process that depends on the lock’s and unlocking technology being used, in order to establish a secure connection.  
The device sends an unlock request to the lock, and after the lock processes that request, it will respond with the result of the operation. This process involves verifying that the key in the device is in fact a key to this lock, as well as verifying the timestamp listing the key’s expiration time.  

* Key Expiration.
When the key is created, the associate will introduce the start date and the end date. The **Key** class in the lock framework has this information once the key is downloaded, we just don't have a use for it on the app side right now since there is no use case for it.
Basically if you attempt to unlock with an expired key the lock will return an error. The error framework does know that the key is expired, and the error is returned to the app, currently it is just treated as a generic error.

A visual representation of the flows can be found here:  
https://confluence.marriott.com/display/DBU4/Mobile+Key#:~:text=the%20QA%20team.%C2%A0-,Mobile%20Key%20flows,-There%20are%20mainly

## Error Management.  

Throughout the entire flow, there can be a number of different errors at different levels.  
Since all vendors will have different error codes and messages, we needed to come up with a normalized list of errors, where we could map any vendor error to a common error and propagate it upwards, in order for the app to work with a single source normalized list of errors that it can handle.
This list can be found in the **ErrorListNormalized** class in the Lock Framework.  

## Lock Framework Library. 

The lock framework's main purpose is to abstract all of the different vendor's workflows in order for the app to communicate with a single point that is vendor agnostic.
In this case, that single point of entry is the **KeyManager**.  
The lock framework currently manages 3 vendors:  

1. Ving - Managed by the **VendorLockManagerAssaAbloy** class. 
2. Saflok - Managed by the **VendorLockManagerKaba** class.  
3. Onity - Managed by the **VendorLockManagerOnity** class.  


## KT recorded session. 

https://marriottonline-my.sharepoint.com/personal/pchau561_marriott_com/_layouts/15/onedrive.aspx?id=%2Fpersonal%2Fpchau561%5Fmarriott%5Fcom%2FDocuments%2FRecordings%2FMobile%20Key%20KT%20from%20JP%2D20220324%5F100450%2DMeeting%20Recording%2Emp4&parent=%2Fpersonal%2Fpchau561%5Fmarriott%5Fcom%2FDocuments%2FRecordings
