//
//  OnityRssiThreshold.m
//  MRTLock
//
//  Created by W. Ryan Walker on 1/10/17.
//  Copyright © 2017 Marriott. All rights reserved.
//

#include "OnityRssiThreshold.h"
#include "UIDeviceHardware.h"

// Default Onity Rssi value for unaccounted device models
NSInteger const OnityDefaultRssiMark = -60;

@implementation OnityRssiThreshold

+ (NSNumber *)minimumRssiForCurrentDeviceType
{

    NSString *deviceType = [UIDeviceHardware platformString];
    if (deviceType && deviceType.length)
    {
        NSArray *allInstances = [deviceType componentsSeparatedByCharactersInSet:[NSCharacterSet whitespaceCharacterSet]];
        NSArray *segments     = [allInstances filteredArrayUsingPredicate:[NSPredicate predicateWithFormat:@"length > 0"]];

        // segment 0 -- model
        if ([(NSString *)[segments objectAtIndex:0] compare:@"iPhone"] == NSOrderedSame)
        {
            NSInteger deviceModel = [(NSString *)[segments objectAtIndex:1] integerValue];
            switch (deviceModel)
            {
                case 4: return [NSNumber numberWithInt:-60];
                case 5: return [NSNumber numberWithInt:-61];
                case 6: return [NSNumber numberWithInt:-57];
                case 7: return [NSNumber numberWithInt:-57];
                case 8: return [NSNumber numberWithInt:-60];
                case 10: return [NSNumber numberWithInt:-60];
            }
        }

        else if ([(NSString *)[segments objectAtIndex:0] compare:@"iPod"] == NSOrderedSame)
        {
            if ([segments count] == 3)
            {
                switch ([(NSString *)[segments objectAtIndex:2] characterAtIndex:0])
                {
                    case 1:
                    case 2:
                    case 3:
                        return [NSNumber numberWithInt:-50];

                    case 4:
                    default:
                        return [NSNumber numberWithInt:-55];
                }
            }
        }

        else if ([(NSString *)[segments objectAtIndex:0] compare:@"iPad"] == NSOrderedSame)
        {
            if ([(NSString *)[segments objectAtIndex:2] compare:@"Air"] == NSOrderedSame)
            {
                return [NSNumber numberWithInt:-60];
            }

            else if ([(NSString *)[segments objectAtIndex:2] compare:@"Mini"] == NSOrderedSame)
            {
                return [NSNumber numberWithInt:-55];
            }

            else if ([(NSString *)[segments objectAtIndex:2] compare:@"Pro"] == NSOrderedSame)
            {
                return [NSNumber numberWithInt:-65];
            }
        }

        // just default for anything else.
    }

    return [NSNumber numberWithInt:OnityDefaultRssiMark];
}

@end
