package com.marriott.lockframework.v2.util.VingPayloadHelper;

@SuppressWarnings({"java:S115"}) //needed to ignore some invalid sonarqube results
public enum DidNotUnlockReason {

    KeyIsOverridden (0x40),
    KeyIsNotValidYet (0x41),
    KeyHasExpired (0x42),
    KeyIsCancelled (0x43),
    KeyGroupIsBlocked (0x44),
    KeyHasNoAccessToThisRoom (0x45),
    KeyHasNoAccesstoThisFacility (0x46),
    KeyNotValidAtthisTimeOfDay (0x47),
    KeyBlockedBecauseOfDeadBolt (0x48),
    KeyBlockedBecauseOfRoomPrivacySetting (0x49),
    KeyBlockedBecauseOfDoorBatteryLevel (0x4a),
    KeyBlockedByAntiPassbackFunction (0x4b),
    KeyRefusedBecauseDoorIsNotLocked (0x4c),
    KeyRefusedDurToPINCode (0x4d),
    KeyBlockedByAccessRules (0x4e),
    NotApplicable (-1);

    private final int value;
    private DidNotUnlockReason(int value) {
        this.value = value;
    }

    public static DidNotUnlockReason fromInt(int id) {
        DidNotUnlockReason foundValue = NotApplicable;
        for (DidNotUnlockReason type : DidNotUnlockReason.values()) {
            if (type.value == id ) {
                foundValue = type;
                break;
            }
        }
        return foundValue;
    }
}
