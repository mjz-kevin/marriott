//
//  DKDownloadType.h
//  TRFramework
//
//  Created by Rhonda DeVore on 6/26/20.
//  Copyright © 2020 Onity. All rights reserved.
//

#import <Foundation/Foundation.h>
/**
 Enum describing the download type
 
 @note To get a string representation, use `DKDownloadTypeToString`
*/
typedef NS_ENUM(NSUInteger, DKDownloadType)
{
    /**
    Type Tracking
    */
    DKDownloadTypeTracking = 0,
    
     /**
     Type Extra
     */
    DKDownloadTypeExtra = 1,
};

/**
 @return String representiation of `DKDownloadType`
 */
NSString* _Nonnull DKDownloadTypeToString(DKDownloadType downloadType);


