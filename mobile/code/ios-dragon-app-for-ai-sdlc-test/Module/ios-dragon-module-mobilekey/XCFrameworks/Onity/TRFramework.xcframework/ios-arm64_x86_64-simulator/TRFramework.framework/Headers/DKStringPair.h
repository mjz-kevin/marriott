//
//  DKStringPair.h
//  TRFramework
//
//  Created by Ryan DeVore on 1/14/21.
//  Copyright © 2021 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN

/**
 Object used for storing a key-value property
 */
@interface DKStringPair: NSObject

/**
 Represents the key of the object
 */
@property (nonatomic, strong, readonly) NSString* key;

/**
 Represents the value associated with the key
 */
@property (nonatomic, strong, readonly) NSString* value;

@end

NS_ASSUME_NONNULL_END
