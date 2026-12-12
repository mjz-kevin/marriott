package com.marriott.lockframework.v2.util.VingPayloadHelper;

@SuppressWarnings({"java:S115"}) //needed to ignore some invalid sonarqube results
public enum UnlockReason {

    OpenedByGuestKey (0x01),
    OpenedByStaffKey (0x10),
    OpenedbySpecialKey (0x20),
    NotApplicable (1);

    private final int value;
    private UnlockReason(int value) {
        this.value = value;
    }

    public static UnlockReason fromInt(int id) {
        UnlockReason foundValue = NotApplicable;
        for (UnlockReason type : UnlockReason.values()) {
            if (type.value == id ) {
                foundValue = type;
                break;
            }
        }
        return foundValue;
    }
}
