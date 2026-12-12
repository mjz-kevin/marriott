//
//  DKOwnerPermission.h
//  TRFramework
//
//  Created by Ryan DeVore on 10/12/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN

/**
 Represents a Key Owner Permission in the DirectKey™ system.  A Key Owner
 permission is a permission scoped at the owner level, meaning it allows
 operations to be performed on any module within that owner.
 */
@interface DKOwnerPermission : NSObject

/**
 The Owner ID of this permission
 */
@property (assign, readonly) UInt32 ownerId;

/**
 The System Code of this Owner.
 */
@property (assign, readonly) UInt32 systemCode;

/**
 Flag indicating if this permission has system wide access or not.
 */
@property (assign, readonly) BOOL isSystemWideAccess;

/**
 Flag indicating if this permission is for NextGen DirectKey™ modules.
 */
@property (assign, readonly) BOOL isNextGenCredential;

/**
 The Encryption Key Number of this permission.
 */
@property (assign, readonly) UInt16 encryptionKeyNumber;

@end

NS_ASSUME_NONNULL_END
