package com.marriott.lockframework.v2.util.VingPayloadHelper;

@SuppressWarnings({"java:S115"}) //needed to ignore some invalid sonarqube results
public enum ReaderResultDataFormat {

    Standard (0x01),
    Unknown (-1);

    private final int value;
    private ReaderResultDataFormat(int value) {
        this.value = value;
    }

    public static ReaderResultDataFormat fromInt(int id) {
        ReaderResultDataFormat foundValue = Unknown;
        for (ReaderResultDataFormat type : ReaderResultDataFormat.values()) {
            if (type.value == id ) {
                foundValue = type;
                break;
            }
        }
        return foundValue;
    }
}
