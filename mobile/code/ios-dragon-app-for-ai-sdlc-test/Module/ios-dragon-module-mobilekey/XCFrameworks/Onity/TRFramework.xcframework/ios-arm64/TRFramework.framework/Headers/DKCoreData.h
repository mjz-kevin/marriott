//
//  DKCoreData.h
//  TRFramework
//
//  Created by Ryan DeVore on 4/27/20.
//  Copyright © 2020 UTC Fire & Security. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <CoreData/CoreData.h>

NS_ASSUME_NONNULL_BEGIN

/**
 `DKCoreData` is a class that allows applications to use SQLCipher based core
 data database.
 */
@interface DKCoreData : NSObject

/**
 Makes the encrypted store coordinator.
 
 @param modelDefinitionBundle model definition bundle
 @param storeUrl location of store
 @param managedObjectModel managed object model
 @param password password
 @param autoMigrate flag indicating if it should auto migrate
 @param error error pointer to be filled when making store coordinator
 (if needed)
 @return the persistent store coordinator
 */
+ (nullable NSPersistentStoreCoordinator*) makeEncryptedStoreCoordinator:(nonnull NSBundle*)modelDefinitionBundle
                                                                storeUrl:(nonnull NSURL*)storeUrl
                                                      managedObjectModel:(nonnull NSManagedObjectModel*)managedObjectModel
                                                                password:(nonnull NSString*)password
                                                             autoMigrate:(BOOL)autoMigrate
                                                                   error:(NSError * _Nullable * _Nullable)error;

/**
 Reads the cipher version at the database url provided
 
 @param databaseUrl location of database
 @param password password 
 */
+ (nullable NSString*) readCipherVersion:(nonnull NSURL*)databaseUrl password:(nonnull NSString*)password;


@end

NS_ASSUME_NONNULL_END
