//
//  TROwner.h
//  TRFramework
//
//  Created by Ryan DeVore on 4/1/16.
//  Copyright © 2016 UTC Fire & Security. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <UIKit/UIKit.h>

/**
 Represents an Owner in the DirectKey™ system.
 */
@interface TROwner : NSObject

/**
 The Owner ID
 */
@property (nonatomic, readonly, nonnull) NSNumber *identifier;

/**
 The Owner Name
 */
@property (nonatomic, readonly, nonnull) NSString *name;

/**
 The Owner System Code, in hex string format
 */
@property (nonatomic, readonly, nonnull) NSString *systemCode;

/**
 The Owner street address
 */
@property (nonatomic, readonly, nonnull) NSString *address;

/**
 The Owner contact phone number
 */
@property (nonatomic, readonly, nonnull) NSString *phone;

/**
 The Owner contact email
 */
@property (nonatomic, readonly, nonnull) NSString *email;

/**
 The Owner website URL
 */
@property (nonatomic, readonly, nonnull) NSString *webUrl;

/**
 Flag indicating if Metering is required to perform module installs
 */
@property (nonatomic, readonly, nonnull) NSNumber *meteringRequired;

/**
 Flag indicating if this is an Inventory Owner
 */
@property (nonatomic, readonly, nonnull) NSNumber *isInventoryOwner;

/**
 Flag indicating if Punch List is enabled for this owner
 */
@property (nonatomic, readonly, nonnull) NSNumber *punchListEnabled;

/**
 Flag indicating if Test Install is enabled for this owner
 */
@property (nonatomic, readonly, nonnull) NSNumber *testInstallEnabled;

/**
 @return List of image names associated with this Owner
 */
- (nonnull NSArray<NSString*>*)imageNames;

/**
 @return The Owner logo as a `UIImage`
 */
- (nullable UIImage*) logo;


/**
 @param name the image name to load
 @return a named Owner image as a `UIImage`
 */
- (nullable UIImage*) loadImage:(nonnull NSString*)name;



/**
 Marks the logo timestamp invalid so that on the next Credential sync the logo
 is re-downloaded from the server.
 */
- (void) invalidateLogo;

/**
 Deletes the logo file from disk
 */
- (void) deleteLogo;

/**
 Marks an image timestamp invalid so that on the next Credential sync the image
 is re-downloaded from the server.
 
 @param imageName the image name
 */
- (void) invalidateImage:(nonnull NSString*)imageName;

/**
 Deletes an image from disk.  It will be refreshed on the next Credential sync.
 
 @param imageName the image name
 */
- (void) deleteImage:(nonnull NSString*)imageName;

@end
