package com.marriott.lockframework.v2.util.VingPayloadHelper;

@SuppressWarnings({"java:S115"}) //needed to ignore some invalid sonarqube results
public enum AccessControlSystem {
    Visionline (0x01),
    Vostio (0x02),
    SystemUnknown (-1);

    private final int value;
    private AccessControlSystem(int value) {
        this.value = value;
    }

    public static AccessControlSystem fromInt(int id) {
        AccessControlSystem foundValue = SystemUnknown;
        for (AccessControlSystem type : AccessControlSystem.values()) {
            if (type.value == id ) {
                foundValue = type;
                break;
            }
        }
        return foundValue;
    }
}
