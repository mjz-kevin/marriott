//
//  TRPayloadRequest.h
//  TRFramework
//
//  Created by Vineela Janjirala on 16/01/20.
//  Copyright © 2020 UTC Fire & Security. All rights reserved.
//

#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN

/**
 Request to update a credential users DKT Payload
 */
@interface TRPayloadRequest : NSObject

/**
 Hex payload string
 */
@property (nullable, nonatomic, copy, readwrite) NSString* payloadString;

/**
 Creates a payload request object
 
 @param payload a hex payload string
 @return a payload request object
 */
+ (nonnull instancetype) requestWithPayload:(nonnull NSString*)payload;

@end

NS_ASSUME_NONNULL_END
