//
//  DKKeychain.h
//  DKFramework
//
//  Created by Ryan DeVore on 11/5/14.
//  Copyright (c) 2014 UTC Climate Controls & Security. All rights reserved.
//

#import <Foundation/Foundation.h>

/**
 Domain used when returning `DKKeychain` Errors
 */
extern NSString * const kDKKeychainErrorDomain;


/**
 Class used to save and retrieve values from the Keychain.
 
 @note Any errors from an operation in this class will use the domain
 `kDKKeychainErrorDomain`
 */
@interface DKKeychain : NSObject

/**
 Retrieves NSData from the keychain.
 
 @param key key of the item to be retrieved
 @param error Error pointer to fill (if needed) during the retreival process
 @return NSData value from the keychain
 */
+ (NSData*) dataFromKeychain:(NSString*)key error:(NSError**)error;

/**
 Saves NSData to the keychain.
 
 @param val value to be saved
 @param key key to save the value under
 @param accessLevel Keychain access level
 @param error error pointer to fill (if needed) during the save process
 */
+ (void) saveDataToKeychain:(NSData*)val key:(NSString*)key accessLevel:(CFTypeRef)accessLevel error:(NSError**)error;

/**
 Retrieves NSString from the keychain.
 
 @param key key of the item to be retrieved
 @param error error pointer to fill (if needed) during the retreival process
 @return NSString value from the keychain
 */
+ (NSString*) stringFromKeychain:(NSString*)key error:(NSError**)error;

/**
 Saves NSString to the keychain.
 
 @param val value to be saved
 @param key key to save the value under
 @param accessLevel Keychain access level
 @param error error pointer to fill (if needed) during the save process
 */
+ (void) saveStringToKeychain:(NSString*)val key:(NSString*)key accessLevel:(CFTypeRef)accessLevel error:(NSError**)error;

/**
 Retrieves NSNumber from the keychain.
 
 @param key key of the item to be retrieved
 @param error error pointer to fill (if needed) during the retreival process
 @return NSNumber value from the keychain
 */
+ (NSNumber*) numberFromKeychain:(NSString*)key error:(NSError**)error;

/**
 Saves NSNumber to the keychain.
 
 @param val Value to be saved
 @param key Key to save the value under
 @param accessLevel Keychain access level
 @param error error pointer to fill (if needed) during the save process
 */
+ (void) saveNumberToKeychain:(NSNumber*)val key:(NSString*)key accessLevel:(CFTypeRef)accessLevel error:(NSError**)error;

/**
 Removes a value from the keychain.
 
 @param key key of the item to lookup
 @param error error pointer to fill (if needed) during the removal process
 */
+ (void) removeFromKeychain:(NSString*)key error:(NSError**)error;

/**
 @param key key of the item to lookup
 @param error error pointer to fill (if needed) during the lookup process
 @return NSDictionary of attributes for the provided key
 */
+ (NSDictionary*) attributesFromKeychain:(NSString*)key error:(NSError**)error;

/**
 @param key key of the item to lookup
 @param error error pointer to fill (if needed) during the lookup process
 @return NSString of the access level for the provided key
 */
+ (NSString*) accessLevelForKeychainItem:(NSString*)key error:(NSError**)error;

@end
