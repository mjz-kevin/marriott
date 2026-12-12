//
//  DKOperationAuthentication.h
//  TRFramework
//
//  Created by Rhonda DeVore on 5/22/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN
/**
 DKOperationAuthentication encapsulates additional user input required to
 perform operations on DirectKey™ modules.

 There are two main types of authentication: __User Pin__ and __Module Code__
 + __User Pin__ - _A unique 4-12 digit number for each credential user_
 + __Module Code__ - _A unique 4 digit number for each module_
 
 @note Additionally, some operations require additional input, such as an access
 code. These are programmable seven digit codes.
 */
@interface DKOperationAuthentication : NSObject

/**
 The code used to create this object.
 */
@property (nonatomic, copy, readonly, nonnull) NSString *code;

/**
 The access code used when creating this object
 */
@property (nonatomic, copy, readonly, nullable) NSString *accessCode;

/**
 BOOL indicating if the code should be derived from the permission. Default is
 false.
 */
@property (assign, readonly) BOOL codeFromPermission;

/**
 Direct initialization unavailable. Use one of the three options available.
 
 > ``+[DKOperationAuthentication userPin:accessCode:]`` <br>
 > ``+[DKOperationAuthentication userPin:]`` <br>
 > ``+[DKOperationAuthentication module:]`` <br>
 */
- (instancetype)init NS_UNAVAILABLE;

/**
 Creates an operation authentication with user pin and optional access code
 
 @param code a user pin. 4-12 digits
 @param accessCode an access code. Exactly 7 digits
 @return an instance of DKOperationAuthentication that can be used in a
 `DKOperationRequest`
 */
+ (instancetype) userPin:(nonnull NSString*)code accessCode:(nullable NSString*)accessCode;

/**
 Creates an operation authentication with user pin
 
 @param code a user pin. 4-12 digits
 @return an instance of DKOperationAuthentication that can be used in a
 `DKOperationRequest`
 */
+ (instancetype) userPin:(nonnull NSString*)code;

/**
 Creates an operation authentication with a module code
 
 @param code a module code. Exactly 4 digits
 @return an instance of DKOperationAuthentication that can be used in a
 `DKOperationRequest`
 */
+ (instancetype) module:(nonnull NSString*)code;


/**
 Creates an operation authentication with a module code
 
 @return an instance of DKOperationAuthentication that can be used in `DKOperationRequest`
 */
+ (instancetype) fromPermission;

/**
 @return a string describing which kind of code was created. "Pin Code" or
 "Module Code"
 */
- (nonnull NSString*) type;

@end

NS_ASSUME_NONNULL_END
