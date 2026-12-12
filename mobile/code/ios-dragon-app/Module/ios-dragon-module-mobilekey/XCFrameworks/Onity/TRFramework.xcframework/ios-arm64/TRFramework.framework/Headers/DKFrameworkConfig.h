//
//  DKFrameworkConfig.h
//  TRFramework
//
//  Created by Ryan DeVore on 12/13/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>

/**
 `DKFrameworkConfig` key for ble comm setup timeout.
 */
extern NSString * __nonnull const DKFrameworkConfigKeyBleCommSetupTimeout;

/**
 `DKFrameworkConfig` key for ble connect timeout.
 */
extern NSString * __nonnull const DKFrameworkConfigKeyBleConnectTimeout;

/**
 `DKFrameworkConfig` key for ble connect attempts.
 */
extern NSString * __nonnull const DKFrameworkConfigKeyBleConnectAttempts;

/**
 `DKFrameworkConfig` key for ble message timeout.
 */
extern NSString * __nonnull const DKFrameworkConfigKeyBleMessageTimeout;

/**
 `DKFrameworkConfig` key for server comm timeout.
 */
extern NSString * __nonnull const DKFrameworkConfigKeyServerCommTimeout;


NS_ASSUME_NONNULL_BEGIN

/**
 Container for framework wide configuration settings
 
 Use the available keys below:
 + `DKFrameworkConfigKeyBleCommSetupTimeout`
 + `DKFrameworkConfigKeyBleConnectTimeout`
 + `DKFrameworkConfigKeyBleConnectAttempts`
 + `DKFrameworkConfigKeyBleMessageTimeout`
 + `DKFrameworkConfigKeyServerCommTimeout`
 */
@interface DKFrameworkConfig : NSObject

/**
 Sets a framework config item
 
 @param key name of the config item
 @param value value of the config item
 */
+ (void) setConfig:(nonnull NSString*)key value:(nullable NSString*)value;

/**
 Sets a framework config item from an NSNumber.  This is a convenience wrapper
 that takes value.stringValue
 
 @param key name of the config item
 @param value value of the config item
 */
+ (void) setNumberConfig:(nonnull NSString*)key value:(nullable NSNumber*)value;

/**
 Gets a framework config item
 
 @param key name of the config item
 @return value of the config item
 */
+ (nullable NSString*) getConfig:(nonnull NSString*)key;

/**
 * Gets a framework config item
 *
 * @param key name of the config item
 * @return value of the config item, defaults to NO
 */
+ (BOOL) getBoolConfig:(nonnull NSString*)key;


/**
 Removes a framework config item
 
 @param key name of the config item
 */
+ (void) clearConfig:(nonnull NSString*)key;

/**
 Gets all framework configs
 
 @return dictionary of configs
 */
+ (nonnull NSDictionary<NSString*, NSString*>*) getConfigs;

@end

NS_ASSUME_NONNULL_END
